/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.content.Intent;
import android.os.storage.StorageVolume;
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
import java.nio.file.Files;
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
public class SoftwareTest_UsbPortTest {
    private static final String TAG = SoftwareTest_UsbPortTest.class.getSimpleName();

    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
    private ContentManagerImpl mContentManager;
    private StorageScannerImpl mStorageScanner;
    private StorageDeviceReceiverImpl mReceiver;

    private final String mSymlinkUuid1 = "usb3-1.1.1_F4CT634R_UUID1";
    private final String mSymlinkUuid2 = "usb3-1.1.1_F4CT634R_UUID2";
    private final String mSymlinkUuid3 = "usb3-1.1.2_058F0O1111B1_UUID3";
    private final String mSymlinkUuid4 = "usb3-1.2.1_058F0O1111B2_UUID4";
    private final String mSymlinkUuid5 = "usb3-1.1_058F0O1111B1_UUID5";
    private final String mSymlinkUuid6 = "usb3-1.2_058F0O1111B2_UUID6";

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
        StorageDeviceReceiverImpl.StorageManagerWrapper storageManager =
                spy(new StorageDeviceReceiverImpl.StorageManagerWrapper());
        doReturn("usb1").when(storageManager).findVolumeDescriptionByUuid((Context) any(), anyString());
        mReceiver.setStorageManagerWrapper(storageManager);

        // USBマウントパスを試験用に書き換える
        StorageDeviceReceiverImplTest.setUsbMountPath(mReceiver, mMountPathBase);

        // インメモリDBに変更する
        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");
        ContentManagerTestUtil.setDatabaseFactory(mContentManager, context, locale);
        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, context, locale);

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());
    }

    @After
    public void tearDown() {
        MddbModule.stop();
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
    // @Test
    public void folderFileTest_normal_001() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/UsbPort.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(mMountPathBase);
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );
        Files.createSymbolicLink(Paths.get(mMountPathBase, mSymlinkUuid1), Paths.get(mMountPathBase, "UUID1"));
        Files.createSymbolicLink(Paths.get(mMountPathBase, mSymlinkUuid2), Paths.get(mMountPathBase, "UUID2"));
        Files.createSymbolicLink(Paths.get(mMountPathBase, mSymlinkUuid3), Paths.get(mMountPathBase, "UUID3"));
        Files.createSymbolicLink(Paths.get(mMountPathBase, mSymlinkUuid4), Paths.get(mMountPathBase, "UUID4"));
        Files.createSymbolicLink(Paths.get(mMountPathBase, mSymlinkUuid5), Paths.get(mMountPathBase, "UUID5"));
        Files.createSymbolicLink(Paths.get(mMountPathBase, mSymlinkUuid6), Paths.get(mMountPathBase, "UUID6"));

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(3);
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
        CountDownLatch scanCompleteWait = new CountDownLatch(3);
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

        mountUsb(Paths.get(rootPath.toString(), "UUID1"),"UUID1");
        mountUsb(Paths.get(rootPath.toString(), "UUID2"),"UUID2");
        mountUsb(Paths.get(rootPath.toString(), "UUID3"),"UUID3");
        mountUsb(Paths.get(rootPath.toString(), "UUID4"),"UUID4");
        mountUsb(Paths.get(rootPath.toString(), "UUID5"),"UUID5");
        mountUsb(Paths.get(rootPath.toString(), "UUID6"),"UUID6");

        // マウント通知まで待機
        mountCounter.await();
        // Scan完了まで待機
        scanCompleteWait.await();

        List<StorageVolumeInfo> storageVolumeInfos =  mContentManager.findMountedVolumes();
        assertThat(storageVolumeInfos.size(), is(3));

        Files.delete(Paths.get(mMountPathBase, mSymlinkUuid1));
        Files.delete(Paths.get(mMountPathBase, mSymlinkUuid2));
        Files.delete(Paths.get(mMountPathBase, mSymlinkUuid3));
        Files.delete(Paths.get(mMountPathBase, mSymlinkUuid4));
        Files.delete(Paths.get(mMountPathBase, mSymlinkUuid5));
        Files.delete(Paths.get(mMountPathBase, mSymlinkUuid6));
    }
}
