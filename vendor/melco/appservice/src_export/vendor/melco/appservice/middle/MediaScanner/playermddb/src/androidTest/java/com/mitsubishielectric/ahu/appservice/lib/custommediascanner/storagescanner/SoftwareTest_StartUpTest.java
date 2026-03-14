/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;
import android.util.Log;
import android.util.Pair;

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
public class SoftwareTest_StartUpTest {
    private static final String TAG = SoftwareTest_StartUpTest.class.getSimpleName();

    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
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

        // PC試験環境でUSBデバイス名取得できるようにする("usb1"固定)
//        StorageDeviceReceiverImpl.StorageManagerWrapper storageManager =
//                spy(new StorageDeviceReceiverImpl.StorageManagerWrapper());
//        doReturn("usb1").when(storageManager).findVolumeDescriptionByUuid((Context) any(), anyString());
//        mReceiver.setStorageManagerWrapper(storageManager);

        // USBマウントパスを試験用に書き換える
//        StorageDeviceReceiverImplTest.setUsbMountPath(mReceiver, mMountPathBase);
    }

    @After
    public void tearDown() {
//        MddbModule.stop();
    }

    private void mountUsb(Path mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, mountPath.toString(), uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    private void unmountUsb(Path mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_UNMOUNTED, mountPath.toString(), uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    @Test
    public void dummy() {

    }

    /**
     * 起動試験1.
     * ・USB未挿入状態で起動。各種通知を上げないことを確認。
     *
     * @throws Exception
     */
    // @Test
    public void startUpTest_normal_001() throws Exception {
        // インメモリDBに変更する
        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");
        ContentManagerTestUtil.setDatabaseFactory(mContentManager, context, locale);
        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, context, locale);

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        Thread.sleep(5000);
    }

    /**
     * 起動試験2.
     * ・最大数のUSB挿入状態で起動。各種通知を上げスキャン開始することを確認
     *
     * @throws Exception
     */
    // @Test
    public void startUpTest_normal_002() throws Exception {
//        // インメモリDBに変更する
        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");
//        ContentManagerTestUtil.setDatabaseFactory(mContentManager, context, locale);
//        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, context, locale);
//
//        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
//        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
//        List<Path> folderPaths = new ArrayList<>();
//        List<Path> otherFilePaths = new ArrayList<>();
//        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
//                "SoftwareTest/MultiDeviceTest.csv",
//                mediaFilePathsWithMetaData,
//                playlistFilePathsWithContentPaths,
//                folderPaths,
//                otherFilePaths);
//
//        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
//        MediaFactory.createFolderFiles(
//                rootPath,
//                mediaFilePathsWithMetaData,
//                playlistFilePathsWithContentPaths,
//                folderPaths,
//                otherFilePaths
//        );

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
        CountDownLatch scanCompleteWait = new CountDownLatch(8);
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

//        mountUsb(rootPath.resolve("UUID1"), "UUID1");
//        mountUsb(rootPath.resolve("UUID2"), "UUID2");
//        mountUsb(rootPath.resolve("UUID3"), "UUID3");
//        mountUsb(rootPath.resolve("UUID4"), "UUID4");
//        mountUsb(rootPath.resolve("UUID5"), "UUID5");
//        mountUsb(rootPath.resolve("UUID6"), "UUID6");
//        mountUsb(rootPath.resolve("UUID7"), "UUID7");
//        mountUsb(rootPath.resolve("UUID8"), "UUID8");
//        mountUsb(rootPath.resolve("UUID9"), "UUID9");
//        mountUsb(rootPath.resolve("UUID10"), "UUID10");
//        mountUsb(rootPath.resolve("UUID11"), "UUID11");

        Thread.sleep(5000);

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());

        // Scan完了まで待機
        scanCompleteWait.await();

        Thread.sleep(5000);
    }

    /**
     * フォルダファイル試験3.
     * ・成長リスト
     * ・スキャン中のアンマウント
     *
     * @throws Exception
     */
    // @Test
    public void startUpTest_normal_003() throws Exception {

    }
}
