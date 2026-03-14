/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;
import android.util.Log;
import android.util.Pair;

import com.mitsubishielectric.ahu.lib.TestUtil;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerTestUtil;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImplTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.nio.charset.Charset;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

@RunWith(AndroidJUnit4.class)
public class SoftwareTest_ScanOrderTest {
    private static final String TAG = SoftwareTest_ScanOrderTest.class.getSimpleName();

    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath(), "ROOT").toString();
    private ContentManagerImpl mContentManager;
    private StorageScannerImpl mStorageScanner;
    private StorageDeviceReceiverImpl mReceiver;

    private static StorageVolumeInfo.Id newStorageVolumeInfoId(String uuid) {
        return ContentManagerTestUtil.newStorageVolumeInfoId(uuid);
    }

    private static StorageVolumeInfo newStorageVolumeInfo(String uuid, @MediaKind int mediaKind, @NonNull String volumeName, @NonNull String mountPath) {
        return ContentManagerTestUtil.newStorageVolumeInfo(uuid, mediaKind, volumeName, mountPath);
    }

    private static ContentInfo newContentInfo(@ContentKind int contentKind, boolean isExistScannedContent, boolean isExistUnScannedContent) {
        return ContentManagerTestUtil.newContentInfo(contentKind, isExistScannedContent, isExistUnScannedContent);
    }

    private static ScanInfo newScanInfo(@ScanStatus int scanStatus, boolean isMddbSizeLimitReached, boolean isContentNumLimitReached, boolean isMddbError) {
        return ContentManagerTestUtil.newScanInfo(scanStatus, isMddbSizeLimitReached, isContentNumLimitReached, isMddbError);
    }

    @Before
    public void setUp() {
        try {
            // 初期化
            mReceiver = (StorageDeviceReceiverImpl) MddbModule.getStorageReceiver();
        }catch (ExceptionInInitializerError e) {
            e.getCause().printStackTrace();
        }
        mContentManager = (ContentManagerImpl) MddbModule.getContentManager();
        mStorageScanner = (StorageScannerImpl) MddbModule.getStorageScanner();

        // PC試験環境でUSBデバイス名取得できるようにする("usb1"固定)
        StorageDeviceReceiverImpl.StorageManagerWrapper storageManager =
                spy(new StorageDeviceReceiverImpl.StorageManagerWrapper());
        doReturn("usb1").when(storageManager).findVolumeDescriptionByUuid((Context) any(), anyString());
        mReceiver.setStorageManagerWrapper(storageManager);

        // USBマウントパスを試験用に書き換える
        StorageDeviceReceiverImplTest.setUsbMountPath(mReceiver, mMountPathBase);
    }

    @After
    public void tearDown() {
        MddbModule.stop();
        mContentManager.systemReset();
    }

    private void mountUsb(Path mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, mountPath.toString(), uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    private void unmountUsb(Path mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_UNMOUNTED, mountPath.toString(), uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    /**
     * フォルダファイルスキャン試験1.
     * ・全階層のフォルダ/ファイルリスト件数取得.
     * ・全階層のフォルダ/ファイルリスト取得.
     * ・全階層のフォルダ/ファイルリストのファイルパス取得.
     * ・全階層の全曲リスト件数取得.
     * ・全階層の全曲リスト取得.
     * ・全階層の全曲リストのファイルパス取得.
     *
     * @throws Exception
     */
    @Test
    public void scanOrderTest_normal_001() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ScanOrderTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        subscriber.mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");
        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());
    }

    /**
     * フォルダファイル試験2.
     * ・複数デバイスのフォルダファイルリスト取得
     * ・スキャン対象USBの最大数チェック
     * ・No Content USB
     *
     * @throws Exception
     */
    @Test
    public void scanOrderTest_normal_002() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ScanOrderTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        subscriber.mountWait("UUID1", mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait("UUID1", folderFileScanWait)
                .folderFileContentAvailableWait("UUID1", folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();
//
//        mStorageScanner.setCurrentPlayingStorageVolume(newStorageVolumeInfoId("UUID2"));
//
//        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        // シャットダウン
        MddbModule.stop();
        Thread.sleep(1000);

        setUp();

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        CountDownLatch mountCounter1 = new CountDownLatch(1);
        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter1 = new CountDownLatch(1);
        CountDownLatch initContentCounter1 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait1 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait1 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait1 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);
        ContentManagerSubscriber subscriber2 = new ContentManagerSubscriber(mContentManager);
        subscriber2.mountWait("UUID2", mountCounter2)
                .mountWait("UUID1", mountCounter1)
                .unmountWait(unmountCounter1)
                .initContentWait(initContentCounter1)
                .folderFileScanWait("UUID1", folderFileScanWait1)
                .folderFileScanWait("UUID2", folderFileScanWait2)
                .folderFileContentAvailableWait("UUID1", folderFileContentAvailableWait1)
                .folderFileContentAllWait(folderFileContentWait1)
                .metaDataScanWait(metaDataScanWait1)
                .metaDataContentAvailableWait(metaDataContentAvailableWait1)
                .metaDataContentWait(metaDataContentWait1)
                .coverArtScanWait(coverArtScanWait1)
                .coverArtContentAvailableWait(coverArtContentAvailableWait1)
                .coverArtContentWait(coverArtContentWait1)
                .scanCompleteWait("UUID1", scanCompleteWait1)
                .scanCompleteWait("UUID2", scanCompleteWait2)
                .subscribe();

        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        mountCounter2.await();
        mountCounter1.await();

        folderFileScanWait1.await();
        scanCompleteWait1.await();

        folderFileScanWait2.await();
        scanCompleteWait2.await();
    }

    /**
     * フォルダファイル試験3.
     * ・成長リスト
     * ・スキャン中のアンマウント
     *
     * @throws Exception
     */
    @Test
    public void scanOrderTest_normal_003() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ScanOrderTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        subscriber.mountWait("UUID1", mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait("UUID1", folderFileScanWait)
                .folderFileContentAvailableWait("UUID1", folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();
//
//        mStorageScanner.setCurrentPlayingStorageVolume(newStorageVolumeInfoId("UUID2"));
//
//        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        // シャットダウン
        MddbModule.stop();
        Thread.sleep(1000);

        setUp();

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        CountDownLatch mountCounter1 = new CountDownLatch(1);
        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter1 = new CountDownLatch(1);
        CountDownLatch initContentCounter1 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait1 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2_2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait1 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait1 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);
        ContentManagerSubscriber subscriber2 = new ContentManagerSubscriber(mContentManager);
        subscriber2.mountWait("UUID2", mountCounter2)
                .mountWait("UUID1", mountCounter1)
                .unmountWait(unmountCounter1)
                .initContentWait(initContentCounter1)
                .folderFileScanWait("UUID2", folderFileScanWait2)
                .folderFileScanWait("UUID1", folderFileScanWait1)
                .folderFileScanWait("UUID2", folderFileScanWait2_2)
                .folderFileContentAvailableWait("UUID2", folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait1)
                .metaDataScanWait(metaDataScanWait1)
                .metaDataContentAvailableWait(metaDataContentAvailableWait1)
                .metaDataContentWait(metaDataContentWait1)
                .coverArtScanWait(coverArtScanWait1)
                .coverArtContentAvailableWait(coverArtContentAvailableWait1)
                .coverArtContentWait(coverArtContentWait1)
                .scanCompleteWait("UUID1", scanCompleteWait1)
                .scanCompleteWait("UUID2", scanCompleteWait2)
                .subscribe();

        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountCounter2.await();
        folderFileScanWait2.await();
        folderFileContentAvailableWait2.await();

        mountUsb(rootPath.resolve("UUID1"), "UUID1");
        mountCounter1.await();
        folderFileScanWait1.await();
        scanCompleteWait1.await();

        folderFileScanWait2_2.await();
        scanCompleteWait2.await();

    }

    /**
     * フォルダファイル試験3.
     * ・成長リスト
     * ・スキャン中のアンマウント
     *
     * @throws Exception
     */
    @Test
    public void scanOrderTest_normal_004() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ScanOrderTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        subscriber.mountWait("UUID1", mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait("UUID1", folderFileScanWait)
                .folderFileContentAvailableWait("UUID1", folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();
//
//        mStorageScanner.setCurrentPlayingStorageVolume(newStorageVolumeInfoId("UUID2"));
//
//        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        // シャットダウン
        MddbModule.stop();
        Thread.sleep(1000);

        setUp();

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        CountDownLatch mountCounter1 = new CountDownLatch(1);
        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter1 = new CountDownLatch(1);
        CountDownLatch initContentCounter1 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait1 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2_2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait1 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait1 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);
        ContentManagerSubscriber subscriber2 = new ContentManagerSubscriber(mContentManager);
        subscriber2.mountWait("UUID2", mountCounter2)
                .mountWait("UUID1", mountCounter1)
                .unmountWait(unmountCounter1)
                .initContentWait(initContentCounter1)
                .folderFileScanWait("UUID2", folderFileScanWait2)
                .folderFileScanWait("UUID1", folderFileScanWait1)
                .folderFileContentAvailableWait("UUID2", folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait1)
                .metaDataScanWait(metaDataScanWait1)
                .metaDataContentAvailableWait(metaDataContentAvailableWait1)
                .metaDataContentWait(metaDataContentWait1)
                .coverArtScanWait(coverArtScanWait1)
                .coverArtContentAvailableWait(coverArtContentAvailableWait1)
                .coverArtContentWait(coverArtContentWait1)
                .scanCompleteWait("UUID2", scanCompleteWait2)
                .scanCompleteWait("UUID1", scanCompleteWait1)
                .subscribe();

        Thread.sleep(10000);
        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountCounter2.await();
        folderFileScanWait2.await();
        folderFileContentAvailableWait2.await();

        mountUsb(rootPath.resolve("UUID1"), "UUID1");
        mountCounter1.await();
        scanCompleteWait2.await();
        folderFileScanWait1.await();
        scanCompleteWait1.await();
    }

    /**
     * フォルダファイル試験3.
     * ・成長リスト
     * ・スキャン中のアンマウント
     *
     * @throws Exception
     */
    @Test
    public void scanOrderTest_normal_005() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ScanOrderTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        subscriber.mountWait("UUID1", mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait("UUID1", folderFileScanWait)
                .folderFileContentAvailableWait("UUID1", folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();
//
//        mStorageScanner.setCurrentPlayingStorageVolume(newStorageVolumeInfoId("UUID2"));
//
//        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        // シャットダウン
        MddbModule.stop();
        Thread.sleep(1000);

        setUp();

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        CountDownLatch mountCounter1 = new CountDownLatch(1);
        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter1 = new CountDownLatch(1);
        CountDownLatch initContentCounter1 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait1 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2_2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait1 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait1 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);
        ContentManagerSubscriber subscriber2 = new ContentManagerSubscriber(mContentManager);
        subscriber2
                .mountWait("UUID1", mountCounter1)
                .mountWait("UUID2", mountCounter2)
                .unmountWait(unmountCounter1)
                .initContentWait(initContentCounter1)
                .folderFileScanWait("UUID2", folderFileScanWait2)
                .folderFileScanWait("UUID1", folderFileScanWait1)
                .folderFileContentAvailableWait("UUID2", folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait1)
                .metaDataScanWait(metaDataScanWait1)
                .metaDataContentAvailableWait(metaDataContentAvailableWait1)
                .metaDataContentWait(metaDataContentWait1)
                .coverArtScanWait(coverArtScanWait1)
                .coverArtContentAvailableWait(coverArtContentAvailableWait1)
                .coverArtContentWait(coverArtContentWait1)
                .scanCompleteWait("UUID2", scanCompleteWait2)
                .scanCompleteWait("UUID1", scanCompleteWait1)
                .subscribe();

        mStorageScanner.setCurrentPlayingStorageVolume(newStorageVolumeInfoId("UUID2"));
        mountUsb(rootPath.resolve("UUID1"), "UUID1");
        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountCounter2.await();
        mountCounter1.await();

        folderFileScanWait2.await();
        scanCompleteWait2.await();

        folderFileScanWait1.await();
        scanCompleteWait1.await();
    }

    /**
     * フォルダファイル試験3.
     * ・成長リスト
     * ・スキャン中のアンマウント
     *
     * @throws Exception
     */
    @Test
    public void scanOrderTest_normal_006() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ScanOrderTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        subscriber.mountWait("UUID1", mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait("UUID1", folderFileScanWait)
                .folderFileContentAvailableWait("UUID1", folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();
//
//        mStorageScanner.setCurrentPlayingStorageVolume(newStorageVolumeInfoId("UUID2"));
//
//        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        // シャットダウン
        MddbModule.stop();
        Thread.sleep(1000);

        setUp();

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        CountDownLatch mountCounter1 = new CountDownLatch(1);
        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter1 = new CountDownLatch(1);
        CountDownLatch initContentCounter1 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait1 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2_2 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait1_2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait1 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait1 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);
        ContentManagerSubscriber subscriber2 = new ContentManagerSubscriber(mContentManager);
        subscriber2.mountWait("UUID2", mountCounter2)
                .mountWait("UUID1", mountCounter1)
                .unmountWait(unmountCounter1)
                .initContentWait(initContentCounter1)
                .folderFileScanWait("UUID2", folderFileScanWait2)
                .folderFileScanWait("UUID1", folderFileScanWait1)
                .folderFileScanWait("UUID2", folderFileScanWait2_2)
                .folderFileScanWait("UUID1", folderFileScanWait1_2)
                .folderFileContentAvailableWait("UUID2", folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait1)
                .metaDataScanWait(metaDataScanWait1)
                .metaDataContentAvailableWait(metaDataContentAvailableWait1)
                .metaDataContentWait(metaDataContentWait1)
                .coverArtScanWait(coverArtScanWait1)
                .coverArtContentAvailableWait(coverArtContentAvailableWait1)
                .coverArtContentWait(coverArtContentWait1)
                .scanCompleteWait("UUID2", scanCompleteWait2)
                .scanCompleteWait("UUID1", scanCompleteWait1)
                .subscribe();

        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountCounter2.await();
        folderFileScanWait2.await();
        folderFileContentAvailableWait2.await();

        mountUsb(rootPath.resolve("UUID1"), "UUID1");
        mountCounter1.await();
        folderFileScanWait1.await();

        mStorageScanner.setCurrentPlayingStorageVolume(newStorageVolumeInfoId("UUID2"));

        folderFileScanWait2_2.await();
        scanCompleteWait2.await();

        folderFileScanWait1_2.await();
        scanCompleteWait1.await();
    }

    /**
     * フォルダファイル試験3.
     * ・成長リスト
     * ・スキャン中のアンマウント
     *
     * @throws Exception
     */
    @Test
    public void scanOrderTest_normal_007() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ScanOrderTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        CountDownLatch mountCounter1 = new CountDownLatch(1);
        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter1 = new CountDownLatch(1);
        CountDownLatch initContentCounter1 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait1 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait2_2 = new CountDownLatch(1);
        CountDownLatch folderFileScanWait1_2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait1 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait1 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait1 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);
        ContentManagerSubscriber subscriber2 = new ContentManagerSubscriber(mContentManager);
        subscriber2.mountWait("UUID2", mountCounter2)
                .mountWait("UUID1", mountCounter1)
                .unmountWait(unmountCounter1)
                .initContentWait(initContentCounter1)
                .folderFileScanWait("UUID2", folderFileScanWait2)
                .folderFileScanWait("UUID1", folderFileScanWait1)
                .folderFileScanWait("UUID2", folderFileScanWait2_2)
                .folderFileContentAvailableWait("UUID2", folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait1)
                .metaDataScanWait(metaDataScanWait1)
                .metaDataContentAvailableWait(metaDataContentAvailableWait1)
                .metaDataContentWait(metaDataContentWait1)
                .coverArtScanWait(coverArtScanWait1)
                .coverArtContentAvailableWait(coverArtContentAvailableWait1)
                .coverArtContentWait(coverArtContentWait1)
                .scanCompleteWait("UUID1", scanCompleteWait1)
                .scanCompleteWait("UUID2", scanCompleteWait2)
                .subscribe();

        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        mountCounter2.await();
        mountCounter1.await();

        folderFileScanWait2.await();

        mStorageScanner.setCurrentPlayingStorageVolume(newStorageVolumeInfoId("UUID1"));

        folderFileScanWait1.await();
        scanCompleteWait1.await();

        folderFileScanWait2_2.await();
        scanCompleteWait2.await();
    }

}
