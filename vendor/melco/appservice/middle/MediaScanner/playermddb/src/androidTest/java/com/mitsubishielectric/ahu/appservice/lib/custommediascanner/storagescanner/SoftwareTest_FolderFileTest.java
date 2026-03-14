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

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.CoverArtScanConfig;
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

import static junit.framework.Assert.assertTrue;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

@RunWith(AndroidJUnit4.class)
public class SoftwareTest_FolderFileTest {
    private static final String TAG = SoftwareTest_FolderFileTest.class.getSimpleName();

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
    public void folderFileTest_normal_001() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/FolderFileTest.csv",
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
        int initContentUpdateNum = 3;   // FolderFile, MetaData, CoverArt の三つ
        if (!CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            initContentUpdateNum = 2;
        }
        CountDownLatch initContentCounter = new CountDownLatch(initContentUpdateNum);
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

        mountUsb(rootPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();
        Log.d(TAG, "metaDataScanTest_MaxFileNum Folder File Scan Time "
                + String.valueOf(System.currentTimeMillis() - folderFileScanStart) + "[ms]");

        // MetaDataScan開始まで待機
        metaDataScanWait.await();
        long metaDataScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait.await();
        // MetaDataScan完了まで待機
        metaDataContentWait.await();

        Log.d(TAG, "metaDataScanTest_MaxFileNum MetaData Scan Time "
                + String.valueOf(System.currentTimeMillis() - metaDataScanStart) + "[ms]");

        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            // CoverArtScan開始まで待機
            coverArtScanWait.await();
            // CoverArtContent取得可能まで待機
            coverArtContentAvailableWait.await();
            // CoverArtScan完了まで待機
            coverArtContentWait.await();
        }

        // Scan完了まで待機
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(8));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        int index = 0;
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("Folder1-0001")));
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("File1-00001.mp3")));
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("File1-00003.wav")));
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("File1-00004.m4a")));
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("File1-00005.aac")));
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("File1-00006.mp4")));
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("File1-00007.flac")));
        assertThat(rootFolderItems.get(index).getTitle(), is(equalTo("File1-00008.ogg")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/File1-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/File1-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/File1-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/File1-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/File1-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/File1-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(index).getFolderFileListItemId()),
                is(equalTo(rootPath + "/File1-00008.ogg")));

        int folder1ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1ItemNum, is(8));
        List<FolderFileListItem> folder1Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        index = 0;
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("Folder2-0001")));
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("File2-00001.mp3")));
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("File2-00003.wav")));
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("File2-00004.m4a")));
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("File2-00005.aac")));
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("File2-00006.mp4")));
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("File2-00007.flac")));
        assertThat(folder1Items.get(index).getTitle(), is(equalTo("File2-00008.ogg")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder1Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/File2-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, folder1Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/File2-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, folder1Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/File2-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, folder1Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/File2-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, folder1Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/File2-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, folder1Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/File2-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, folder1Items.get(index).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/File2-00008.ogg")));

        int folder2ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1Items.get(0).getFolderFileListItemId());
        assertThat(folder2ItemNum, is(8));
        List<FolderFileListItem> folder2Items = mContentManager.findFolderFileListItems(volumeId, folder1Items.get(0).getFolderFileListItemId(), 1, folder2ItemNum);
        assertThat(folder2Items.size(), is(folder2ItemNum));
        index = 0;
        assertThat(folder2Items.get(index++).getTitle(), is(equalTo("Folder3-0001")));
        assertThat(folder2Items.get(index++).getTitle(), is(equalTo("File3-00001.mp3")));
        assertThat(folder2Items.get(index++).getTitle(), is(equalTo("File3-00003.wav")));
        assertThat(folder2Items.get(index++).getTitle(), is(equalTo("File3-00004.m4a")));
        assertThat(folder2Items.get(index++).getTitle(), is(equalTo("File3-00005.aac")));
        assertThat(folder2Items.get(index++).getTitle(), is(equalTo("File3-00006.mp4")));
        assertThat(folder2Items.get(index++).getTitle(), is(equalTo("File3-00007.flac")));
        assertThat(folder2Items.get(index).getTitle(), is(equalTo("File3-00008.ogg")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder2Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/File3-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, folder2Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/File3-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, folder2Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/File3-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, folder2Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/File3-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, folder2Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/File3-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, folder2Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/File3-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, folder2Items.get(index).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/File3-00008.ogg")));

        int folder3ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder2Items.get(0).getFolderFileListItemId());
        assertThat(folder3ItemNum, is(8));
        List<FolderFileListItem> folder3Items = mContentManager.findFolderFileListItems(volumeId, folder2Items.get(0).getFolderFileListItemId(), 1, folder3ItemNum);
        assertThat(folder3Items.size(), is(folder3ItemNum));
        index = 0;
        assertThat(folder3Items.get(index++).getTitle(), is(equalTo("Folder4-0001")));
        assertThat(folder3Items.get(index++).getTitle(), is(equalTo("File4-00001.mp3")));
        assertThat(folder3Items.get(index++).getTitle(), is(equalTo("File4-00003.wav")));
        assertThat(folder3Items.get(index++).getTitle(), is(equalTo("File4-00004.m4a")));
        assertThat(folder3Items.get(index++).getTitle(), is(equalTo("File4-00005.aac")));
        assertThat(folder3Items.get(index++).getTitle(), is(equalTo("File4-00006.mp4")));
        assertThat(folder3Items.get(index++).getTitle(), is(equalTo("File4-00007.flac")));
        assertThat(folder3Items.get(index).getTitle(), is(equalTo("File4-00008.ogg")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder3Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/File4-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, folder3Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/File4-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, folder3Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/File4-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, folder3Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/File4-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, folder3Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/File4-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, folder3Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/File4-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, folder3Items.get(index).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/File4-00008.ogg")));

        int folder4ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder3Items.get(0).getFolderFileListItemId());
        assertThat(folder4ItemNum, is(8));
        List<FolderFileListItem> folder4Items = mContentManager.findFolderFileListItems(volumeId, folder3Items.get(0).getFolderFileListItemId(), 1, folder4ItemNum);
        assertThat(folder4Items.size(), is(folder4ItemNum));
        index = 0;
        assertThat(folder4Items.get(index++).getTitle(), is(equalTo("Folder5-0001")));
        assertThat(folder4Items.get(index++).getTitle(), is(equalTo("File5-00001.mp3")));
        assertThat(folder4Items.get(index++).getTitle(), is(equalTo("File5-00003.wav")));
        assertThat(folder4Items.get(index++).getTitle(), is(equalTo("File5-00004.m4a")));
        assertThat(folder4Items.get(index++).getTitle(), is(equalTo("File5-00005.aac")));
        assertThat(folder4Items.get(index++).getTitle(), is(equalTo("File5-00006.mp4")));
        assertThat(folder4Items.get(index++).getTitle(), is(equalTo("File5-00007.flac")));
        assertThat(folder4Items.get(index).getTitle(), is(equalTo("File5-00008.ogg")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder4Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/File5-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, folder4Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/File5-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, folder4Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/File5-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, folder4Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/File5-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, folder4Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/File5-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, folder4Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/File5-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, folder4Items.get(index).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/File5-00008.ogg")));

        int folder5ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder4Items.get(0).getFolderFileListItemId());
        assertThat(folder5ItemNum, is(8));
        List<FolderFileListItem> folder5Items = mContentManager.findFolderFileListItems(volumeId, folder4Items.get(0).getFolderFileListItemId(), 1, folder5ItemNum);
        assertThat(folder5Items.size(), is(folder5ItemNum));
        index = 0;
        assertThat(folder5Items.get(index++).getTitle(), is(equalTo("Folder6-0001")));
        assertThat(folder5Items.get(index++).getTitle(), is(equalTo("File6-00001.mp3")));
        assertThat(folder5Items.get(index++).getTitle(), is(equalTo("File6-00003.wav")));
        assertThat(folder5Items.get(index++).getTitle(), is(equalTo("File6-00004.m4a")));
        assertThat(folder5Items.get(index++).getTitle(), is(equalTo("File6-00005.aac")));
        assertThat(folder5Items.get(index++).getTitle(), is(equalTo("File6-00006.mp4")));
        assertThat(folder5Items.get(index++).getTitle(), is(equalTo("File6-00007.flac")));
        assertThat(folder5Items.get(index).getTitle(), is(equalTo("File6-00008.ogg")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder5Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/File6-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, folder5Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/File6-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, folder5Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/File6-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, folder5Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/File6-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, folder5Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/File6-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, folder5Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/File6-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, folder5Items.get(index).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/File6-00008.ogg")));

        int folder6ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder5Items.get(0).getFolderFileListItemId());
        assertThat(folder6ItemNum, is(8));
        List<FolderFileListItem> folder6Items = mContentManager.findFolderFileListItems(volumeId, folder5Items.get(0).getFolderFileListItemId(), 1, folder6ItemNum);
        assertThat(folder6Items.size(), is(folder6ItemNum));
        index = 0;
        assertThat(folder6Items.get(index++).getTitle(), is(equalTo("Folder7-0001")));
        assertThat(folder6Items.get(index++).getTitle(), is(equalTo("File7-00001.mp3")));
        assertThat(folder6Items.get(index++).getTitle(), is(equalTo("File7-00003.wav")));
        assertThat(folder6Items.get(index++).getTitle(), is(equalTo("File7-00004.m4a")));
        assertThat(folder6Items.get(index++).getTitle(), is(equalTo("File7-00005.aac")));
        assertThat(folder6Items.get(index++).getTitle(), is(equalTo("File7-00006.mp4")));
        assertThat(folder6Items.get(index++).getTitle(), is(equalTo("File7-00007.flac")));
        assertThat(folder6Items.get(index).getTitle(), is(equalTo("File7-00008.ogg")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder6Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/File7-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, folder6Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/File7-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, folder6Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/File7-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, folder6Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/File7-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, folder6Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/File7-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, folder6Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/File7-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, folder6Items.get(index).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/File7-00008.ogg")));

        int folder7ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder6Items.get(0).getFolderFileListItemId());
        assertThat(folder7ItemNum, is(7));
        List<FolderFileListItem> folder7Items = mContentManager.findFolderFileListItems(volumeId, folder6Items.get(0).getFolderFileListItemId(), 1, folder7ItemNum);
        assertThat(folder7Items.size(), is(folder7ItemNum));
        index = 0;
        //assertThat(folder7Items.get(index++).getTitle(), is(equalTo("Folder8-0001")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(folder7Items.get(index).getTitle(), is(equalTo("File8-00008.ogg")));

        index = 0;
        assertThat(mContentManager.findFilePath(volumeId, folder7Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, folder7Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, folder7Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, folder7Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, folder7Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, folder7Items.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, folder7Items.get(index).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00008.ogg")));

        int rootFileItemNum = mContentManager.findFileNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFileItemNum, is(56));
        List<FolderFileListItem> rootFileItems = mContentManager.findFileList(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFileItemNum );
        assertThat(rootFileItems.size(), is(rootFileItemNum));
        int rootItemIndex = 0;
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File1-00001.mp3")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File1-00003.wav")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File1-00004.m4a")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File1-00005.aac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File1-00006.mp4")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File1-00007.flac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File1-00008.ogg")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File2-00001.mp3")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File2-00003.wav")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File2-00004.m4a")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File2-00005.aac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File2-00006.mp4")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File2-00007.flac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File2-00008.ogg")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File3-00001.mp3")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File3-00003.wav")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File3-00004.m4a")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File3-00005.aac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File3-00006.mp4")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File3-00007.flac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File3-00008.ogg")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File4-00001.mp3")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File4-00003.wav")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File4-00004.m4a")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File4-00005.aac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File4-00006.mp4")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File4-00007.flac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File4-00008.ogg")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File5-00001.mp3")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File5-00003.wav")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File5-00004.m4a")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File5-00005.aac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File5-00006.mp4")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File5-00007.flac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File5-00008.ogg")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File6-00001.mp3")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File6-00003.wav")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File6-00004.m4a")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File6-00005.aac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File6-00006.mp4")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File6-00007.flac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File6-00008.ogg")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File7-00001.mp3")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File7-00003.wav")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File7-00004.m4a")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File7-00005.aac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File7-00006.mp4")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File7-00007.flac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File7-00008.ogg")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(rootFileItems.get(rootItemIndex++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(rootFileItems.get(rootItemIndex).getTitle(), is(equalTo("File8-00008.ogg")));

        assertThat(mContentManager.findFilePath(volumeId, rootFileItems.get(0).getFolderFileListItemId()),
                is(equalTo(rootPath + "/File1-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, rootFileItems.get(49).getFolderFileListItemId()),
                is(equalTo(rootPath + "/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00001.mp3")));

        int folder1FileItemNum = mContentManager.findFileNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1FileItemNum, is(49));
        List<FolderFileListItem> folder1FileItems = mContentManager.findFileList(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1FileItemNum );
        assertThat(folder1FileItems.size(), is(folder1FileItemNum));
        int folder1FileItemIndex = 0;
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File2-00001.mp3")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File2-00003.wav")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File2-00004.m4a")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File2-00005.aac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File2-00006.mp4")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File2-00007.flac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File2-00008.ogg")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File3-00001.mp3")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File3-00003.wav")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File3-00004.m4a")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File3-00005.aac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File3-00006.mp4")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File3-00007.flac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File3-00008.ogg")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File4-00001.mp3")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File4-00003.wav")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File4-00004.m4a")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File4-00005.aac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File4-00006.mp4")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File4-00007.flac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File4-00008.ogg")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File5-00001.mp3")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File5-00003.wav")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File5-00004.m4a")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File5-00005.aac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File5-00006.mp4")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File5-00007.flac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File5-00008.ogg")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File6-00001.mp3")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File6-00003.wav")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File6-00004.m4a")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File6-00005.aac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File6-00006.mp4")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File6-00007.flac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File6-00008.ogg")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File7-00001.mp3")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File7-00003.wav")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File7-00004.m4a")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File7-00005.aac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File7-00006.mp4")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File7-00007.flac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File7-00008.ogg")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(folder1FileItems.get(folder1FileItemIndex++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(folder1FileItems.get(folder1FileItemIndex).getTitle(), is(equalTo("File8-00008.ogg")));

        int folder2FileItemNum = mContentManager.findFileNum(volumeId, folder1Items.get(0).getFolderFileListItemId());
        assertThat(folder2FileItemNum, is(42));
        List<FolderFileListItem> folder2FileItems = mContentManager.findFileList(volumeId, folder1Items.get(0).getFolderFileListItemId(), 1, folder2FileItemNum );
        assertThat(folder2FileItems.size(), is(folder2FileItemNum));
        int folder2FileItemIndex = 0;
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File3-00001.mp3")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File3-00003.wav")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File3-00004.m4a")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File3-00005.aac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File3-00006.mp4")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File3-00007.flac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File3-00008.ogg")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File4-00001.mp3")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File4-00003.wav")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File4-00004.m4a")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File4-00005.aac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File4-00006.mp4")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File4-00007.flac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File4-00008.ogg")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File5-00001.mp3")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File5-00003.wav")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File5-00004.m4a")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File5-00005.aac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File5-00006.mp4")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File5-00007.flac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File5-00008.ogg")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File6-00001.mp3")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File6-00003.wav")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File6-00004.m4a")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File6-00005.aac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File6-00006.mp4")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File6-00007.flac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File6-00008.ogg")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File7-00001.mp3")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File7-00003.wav")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File7-00004.m4a")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File7-00005.aac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File7-00006.mp4")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File7-00007.flac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File7-00008.ogg")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(folder2FileItems.get(folder2FileItemIndex++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(folder2FileItems.get(folder2FileItemIndex).getTitle(), is(equalTo("File8-00008.ogg")));

        int folder3FileItemNum = mContentManager.findFileNum(volumeId, folder2Items.get(0).getFolderFileListItemId());
        assertThat(folder3FileItemNum, is(35));
        List<FolderFileListItem> folder3FileItems = mContentManager.findFileList(volumeId, folder2Items.get(0).getFolderFileListItemId(), 1, folder3FileItemNum );
        assertThat(folder3FileItems.size(), is(folder3FileItemNum));
        int folder3FileItemIndex = 0;
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File4-00001.mp3")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File4-00003.wav")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File4-00004.m4a")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File4-00005.aac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File4-00006.mp4")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File4-00007.flac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File4-00008.ogg")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File5-00001.mp3")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File5-00003.wav")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File5-00004.m4a")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File5-00005.aac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File5-00006.mp4")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File5-00007.flac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File5-00008.ogg")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File6-00001.mp3")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File6-00003.wav")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File6-00004.m4a")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File6-00005.aac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File6-00006.mp4")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File6-00007.flac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File6-00008.ogg")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File7-00001.mp3")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File7-00003.wav")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File7-00004.m4a")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File7-00005.aac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File7-00006.mp4")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File7-00007.flac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File7-00008.ogg")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(folder3FileItems.get(folder3FileItemIndex++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(folder3FileItems.get(folder3FileItemIndex).getTitle(), is(equalTo("File8-00008.ogg")));

        int folder4FileItemNum = mContentManager.findFileNum(volumeId, folder3Items.get(0).getFolderFileListItemId());
        assertThat(folder4FileItemNum, is(28));
        List<FolderFileListItem> folder4FileItems = mContentManager.findFileList(volumeId, folder3Items.get(0).getFolderFileListItemId(), 1, folder4FileItemNum );
        assertThat(folder4FileItems.size(), is(folder4FileItemNum));
        int folder4FileItemIndex = 0;
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File5-00001.mp3")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File5-00003.wav")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File5-00004.m4a")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File5-00005.aac")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File5-00006.mp4")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File5-00007.flac")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File5-00008.ogg")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File6-00001.mp3")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File6-00003.wav")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File6-00004.m4a")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File6-00005.aac")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File6-00006.mp4")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File6-00007.flac")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File6-00008.ogg")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File7-00001.mp3")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File7-00003.wav")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File7-00004.m4a")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File7-00005.aac")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File7-00006.mp4")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File7-00007.flac")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File7-00008.ogg")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(folder4FileItems.get(folder4FileItemIndex++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(folder4FileItems.get(folder4FileItemIndex).getTitle(), is(equalTo("File8-00008.ogg")));

        int folder5FileItemNum = mContentManager.findFileNum(volumeId, folder4Items.get(0).getFolderFileListItemId());
        assertThat(folder5FileItemNum, is(21));
        List<FolderFileListItem> folder5FileItems = mContentManager.findFileList(volumeId, folder4Items.get(0).getFolderFileListItemId(), 1, folder5FileItemNum );
        assertThat(folder5FileItems.size(), is(folder5FileItemNum));
        int folder5FileItemIndex = 0;
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File6-00001.mp3")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File6-00003.wav")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File6-00004.m4a")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File6-00005.aac")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File6-00006.mp4")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File6-00007.flac")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File6-00008.ogg")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File7-00001.mp3")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File7-00003.wav")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File7-00004.m4a")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File7-00005.aac")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File7-00006.mp4")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File7-00007.flac")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File7-00008.ogg")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(folder5FileItems.get(folder5FileItemIndex++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(folder5FileItems.get(folder5FileItemIndex).getTitle(), is(equalTo("File8-00008.ogg")));

        int folder6FileItemNum = mContentManager.findFileNum(volumeId, folder5Items.get(0).getFolderFileListItemId());
        assertThat(folder6FileItemNum, is(14));
        List<FolderFileListItem> folder6FileItems = mContentManager.findFileList(volumeId, folder5Items.get(0).getFolderFileListItemId(), 1, folder6FileItemNum );
        assertThat(folder6FileItems.size(), is(folder6FileItemNum));
        int folder6FileItemIndex = 0;
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File7-00001.mp3")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File7-00003.wav")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File7-00004.m4a")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File7-00005.aac")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File7-00006.mp4")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File7-00007.flac")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File7-00008.ogg")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(folder6FileItems.get(folder6FileItemIndex++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(folder6FileItems.get(folder6FileItemIndex).getTitle(), is(equalTo("File8-00008.ogg")));

        int folder7FileItemNum = mContentManager.findFileNum(volumeId, folder6Items.get(0).getFolderFileListItemId());
        assertThat(folder7FileItemNum, is(7));
        List<FolderFileListItem> folder7FileItems = mContentManager.findFileList(volumeId, folder6Items.get(0).getFolderFileListItemId(), 1, folder7FileItemNum );
        assertThat(folder7FileItems.size(), is(folder7FileItemNum));
        int folder7FileItemIndex = 0;
        assertThat(folder7FileItems.get(folder7FileItemIndex++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder7FileItems.get(folder7FileItemIndex++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(folder7FileItems.get(folder7FileItemIndex++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(folder7FileItems.get(folder7FileItemIndex++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(folder7FileItems.get(folder7FileItemIndex++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(folder7FileItems.get(folder7FileItemIndex++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(folder7FileItems.get(folder7FileItemIndex).getTitle(), is(equalTo("File8-00008.ogg")));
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
    public void folderFileTest_normal_002() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/MultiDeviceTest.csv",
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
        int initContentUpdateNum = 3;   // FolderFile, MetaData, CoverArt の三つ
        if (!CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            initContentUpdateNum = 2;
        }
        CountDownLatch initContentCounter = new CountDownLatch(initContentUpdateNum);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(10);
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

        mountUsb(rootPath.resolve("UUID1"), "UUID1");
        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountUsb(rootPath.resolve("UUID3"), "UUID3");
        mountUsb(rootPath.resolve("UUID4"), "UUID4");
        mountUsb(rootPath.resolve("UUID5"), "UUID5");
        mountUsb(rootPath.resolve("UUID6"), "UUID6");
        mountUsb(rootPath.resolve("UUID7"), "UUID7");
        mountUsb(rootPath.resolve("UUID8"), "UUID8");
        mountUsb(rootPath.resolve("UUID9"), "UUID9");
        mountUsb(rootPath.resolve("UUID10"), "UUID10");
        mountUsb(rootPath.resolve("UUID11"), "UUID11");

        // Scan完了まで待機
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(7));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        int rootFolderFileItemIndex = 0;
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00001.mp3")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00003.wav")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00004.m4a")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00005.aac")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00006.mp4")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00007.flac")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex).getTitle(), is(equalTo("File1-00008.ogg")));

        rootFolderFileItemIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID1/File1-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID1/File1-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID1/File1-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID1/File1-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID1/File1-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID1/File1-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID1/File1-00008.ogg")));

        volumeId = newStorageVolumeInfoId("UUID2");
        rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(7));
        rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        rootFolderFileItemIndex = 0;
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00001.mp3")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00003.wav")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00004.m4a")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00005.aac")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00006.mp4")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00007.flac")));
        assertThat(rootFolderItems.get(rootFolderFileItemIndex).getTitle(), is(equalTo("File1-00008.ogg")));

        rootFolderFileItemIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID2/File1-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID2/File1-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID2/File1-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID2/File1-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID2/File1-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex++).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID2/File1-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(rootFolderFileItemIndex).getFolderFileListItemId()),
                is(equalTo(rootPath + "/UUID2/File1-00008.ogg")));

        volumeId = newStorageVolumeInfoId("UUID10");
        // 件数取得
        rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(0));
        // リスト取得
        rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, 1 );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        // 全曲リスト件数取得
        int rootFileItemNum = mContentManager.findFileNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFileItemNum, is(0));
        // 全曲リスト取得
        List<FolderFileListItem> rootFileItems = mContentManager.findFileList(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, 1 );
        assertThat(rootFileItems.size(), is(rootFileItemNum));
    }

    /**
     * フォルダファイル試験3.
     * ・成長リスト
     * ・スキャン中のアンマウント
     *
     * @throws Exception
     */
    @Test
    public void folderFileTest_normal_003() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/Scanning.csv",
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
        int initContentUpdateNum = 3;   // FolderFile, MetaData, CoverArt の三つ
        if (!CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            initContentUpdateNum = 2;
        }
        CountDownLatch initContentCounter = new CountDownLatch(initContentUpdateNum);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(2);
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

        mountUsb(rootPath, "UUID1");

        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(lessThan(1000)));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        int rootFolderFileItemIndex = 0;
        assertThat(rootFolderItems.get(rootFolderFileItemIndex).getTitle(), is(equalTo("File1-00001.mp3")));

        // アンマウント
        unmountUsb(rootPath, "UUID1");
        unmountCounter.await();

        rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(0));
        rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));

        Thread.sleep(1000);
    }



    /**
     * フォルダファイルスキャン試験4.
     * ・最大フォルダ数の試験
     * @throws Exception
     */
    @Test
    public void folderFileTest_FolderMax_001() throws Exception {
        //int testFileNum = 4999;
        int testFileNum = 5000;
        //int testFileNum = 5001;
        int testFileMaxNum = testFileNum;
        //フォルダ最大件数仕様 = 5000
        if(testFileMaxNum>5000) {
            testFileMaxNum = 5000;
        }

        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();

        String testFilePath = "SoftwareTest/FolderMaxTest"+testFileNum+".csv";

        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
            testFilePath,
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
        int initContentUpdateNum = 3;   // FolderFile, MetaData, CoverArt の三つ
        if (!CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            initContentUpdateNum = 2;
        }
        CountDownLatch initContentCounter = new CountDownLatch(initContentUpdateNum);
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

        mountUsb(rootPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();


        // FolderFileScan完了まで待機
        folderFileContentWait.await();

        // Scan完了まで待機
        //scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(testFileMaxNum));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));

    }

    /**
     * フォルダファイルスキャン試験.
     * ・最大フォルダ数の試験
     * ・親フォルダを複数登録時に最大数を超過
     * @throws Exception
     */
    @Test
    public void folderFileTest_FolderMax_002() throws Exception {

        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();

        String testFilePath = "SoftwareTest/FolderMaxReachTest.csv";
        int test = 0;
        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");

    MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
        testFilePath,
        mediaFilePathsWithMetaData,
        playlistFilePathsWithContentPaths,
        folderPaths,
        otherFilePaths);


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
        int initContentUpdateNum = 3;   // FolderFile, MetaData, CoverArt の三つ
        if (!CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            initContentUpdateNum = 2;
        }
        CountDownLatch initContentCounter = new CountDownLatch(initContentUpdateNum);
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

        mountUsb(rootPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();

        // FolderFileScan完了まで待機
        folderFileContentWait.await();

        // Scan完了まで待機
        //scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(4999));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));

        int index = 0;

        //Folder1
        int folder1ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1ItemNum, is(1));
        List<FolderFileListItem> folder1Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        index = 0;
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("File1-1.mp3")));



        //Folder4999
        int folder4999ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(4998).getFolderFileListItemId());
        assertThat(folder4999ItemNum, is(1));
        List<FolderFileListItem> folder4999Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(4998).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder4999Items.size(), is(folder4999ItemNum));
        index = 0;
        assertThat(folder4999Items.get(index++).getTitle(), is(equalTo("File4999-1.mp3")));




    }


    /**
     * フォルダファイルスキャン試験5.
     * 音楽ファイルの含まれないフォルダの除外確認.
     * @throws Exception
     */
    @Test
    public void folderFileTest_normal_004() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();

        String testFilePath = "SoftwareTest/FolderNotStoredAudioTest.csv";

        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
            testFilePath,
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
        int initContentUpdateNum = 3;   // FolderFile, MetaData, CoverArt の三つ
        if (!CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            initContentUpdateNum = 2;
        }
        CountDownLatch initContentCounter = new CountDownLatch(initContentUpdateNum);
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

        mountUsb(rootPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();

        // Scan完了まで待機
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");

        //Root
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(1));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        int index = 0;
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("Folder1")));

        index = 1;
        //assertThat(mContentManager.findFilePath(volumeId, rootFolderItems.get(index++).getFolderFileListItemId()),
        //    is(equalTo(rootPath + "/File1-00001.mp3")));

        //Folder1
        int folder1ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1ItemNum, is(2));
        List<FolderFileListItem> folder1Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        index = 0;
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("Folder1-1")));
        assertThat(folder1Items.get(index++).getTitle(), is(equalTo("File1-1.mp3")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder1Items.get(index++).getFolderFileListItemId()),
            is(equalTo(rootPath + "/Folder1/File1-1.mp3")));



        //Folder1-1
        int folder11ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1Items.get(0).getFolderFileListItemId());
        assertThat(folder11ItemNum, is(3));
        List<FolderFileListItem> folder11Items = mContentManager.findFolderFileListItems(volumeId, folder1Items.get(0).getFolderFileListItemId(), 1, folder11ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        index = 0;
        assertThat(folder11Items.get(index++).getTitle(), is(equalTo("Folder1-1-1")));
        assertThat(folder11Items.get(index++).getTitle(), is(equalTo("Folder1-1-2")));
        assertThat(folder11Items.get(index++).getTitle(), is(equalTo("File1-1-1.mp3")));

        index = 2;
        assertThat(mContentManager.findFilePath(volumeId, folder11Items.get(index++).getFolderFileListItemId()),
            is(equalTo(rootPath + "/Folder1/Folder1-1/File1-1-1.mp3")));


        //Folder1-1-1
        int folder111ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder11Items.get(0).getFolderFileListItemId());
        assertThat(folder111ItemNum, is(2));
        List<FolderFileListItem> folder111Items = mContentManager.findFolderFileListItems(volumeId, folder11Items.get(0).getFolderFileListItemId(), 1, folder111ItemNum);
        assertThat(folder111Items.size(), is(folder1ItemNum));
        index = 0;
        assertThat(folder111Items.get(index++).getTitle(), is(equalTo("Folder1-1-1-1")));
        assertThat(folder111Items.get(index++).getTitle(), is(equalTo("File1-1-1-1.mp3")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder111Items.get(index++).getFolderFileListItemId()),
            is(equalTo(rootPath + "/Folder1/Folder1-1/Folder1-1-1/File1-1-1-1.mp3")));


        //Folder1-1-1-1
        int folder1111ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1111ItemNum, is(2));
        List<FolderFileListItem> folder1111Items = mContentManager.findFolderFileListItems(volumeId, folder111Items.get(0).getFolderFileListItemId(), 1, folder1111ItemNum);
        assertThat(folder1111Items.size(), is(folder1111ItemNum));
        index = 0;
        assertThat(folder1111Items.get(index++).getTitle(), is(equalTo("Folder1-1-1-1-1")));
        assertThat(folder1111Items.get(index++).getTitle(), is(equalTo("File1-1-1-1-1.mp3")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder1111Items.get(index++).getFolderFileListItemId()),
            is(equalTo(rootPath + "/Folder1/Folder1-1/Folder1-1-1/Folder1-1-1-1/File1-1-1-1-1.mp3")));



        //Folder1-1-1-1-1
        int folder11111ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1111Items.get(0).getFolderFileListItemId());
        assertThat(folder11111ItemNum, is(2));
        List<FolderFileListItem> folder11111Items = mContentManager.findFolderFileListItems(volumeId, folder1111Items.get(0).getFolderFileListItemId(), 1, folder11111ItemNum);
        assertThat(folder11111Items.size(), is(folder11111ItemNum));
        index = 0;
        assertThat(folder11111Items.get(index++).getTitle(), is(equalTo("Folder1-1-1-1-1-1")));
        assertThat(folder11111Items.get(index++).getTitle(), is(equalTo("File1-1-1-1-1-1.mp3")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder11111Items.get(index++).getFolderFileListItemId()),
            is(equalTo(rootPath + "/Folder1/Folder1-1/Folder1-1-1/Folder1-1-1-1/Folder1-1-1-1-1/File1-1-1-1-1-1.mp3")));



        //Folder1-1-1-1-1-1
        int folder111111ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder11111Items.get(0).getFolderFileListItemId());
        assertThat(folder111111ItemNum, is(2));
        List<FolderFileListItem> folder111111Items = mContentManager.findFolderFileListItems(volumeId, folder11111Items.get(0).getFolderFileListItemId(), 1, folder111111ItemNum);
        assertThat(folder111111Items.size(), is(folder111111ItemNum));
        index = 0;
        assertThat(folder111111Items.get(index++).getTitle(), is(equalTo("Folder1-1-1-1-1-1-1")));
        assertThat(folder111111Items.get(index++).getTitle(), is(equalTo("File1-1-1-1-1-1-1.mp3")));

        index = 1;
        assertThat(mContentManager.findFilePath(volumeId, folder111111Items.get(index++).getFolderFileListItemId()),
            is(equalTo(rootPath + "/Folder1/Folder1-1/Folder1-1-1/Folder1-1-1-1/Folder1-1-1-1-1/Folder1-1-1-1-1-1/File1-1-1-1-1-1-1.mp3")));


        //Folder1-1-1-1-1-1-1
        int folder1111111ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder111111Items.get(0).getFolderFileListItemId());
        assertThat(folder1111111ItemNum, is(1));
        List<FolderFileListItem> folder1111111Items = mContentManager.findFolderFileListItems(volumeId, folder111111Items.get(0).getFolderFileListItemId(), 1, folder1111111ItemNum);
        assertThat(folder1111111Items.size(), is(folder1111111ItemNum));
        index = 0;
        assertThat(folder1111111Items.get(index++).getTitle(), is(equalTo("File1-1-1-1-1-1-1-1.mp3")));

        index = 0;
        assertThat(mContentManager.findFilePath(volumeId, folder1111111Items.get(index++).getFolderFileListItemId()),
            is(equalTo(rootPath + "/Folder1/Folder1-1/Folder1-1-1/Folder1-1-1-1/Folder1-1-1-1-1/Folder1-1-1-1-1-1/Folder1-1-1-1-1-1-1/File1-1-1-1-1-1-1-1.mp3")));



        //Folder1-1-2
        int folder112ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder11Items.get(1).getFolderFileListItemId());
        assertThat(folder112ItemNum, is(1));
        List<FolderFileListItem> folder112Items = mContentManager.findFolderFileListItems(volumeId, folder11Items.get(1).getFolderFileListItemId(), 1, folder112ItemNum);
        assertThat(folder112Items.size(), is(folder112ItemNum));
        index = 0;
        assertThat(folder112Items.get(index++).getTitle(), is(equalTo("Folder1-1-2-1")));


        //Folder1-1-2-1
        int folder1121ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder112Items.get(0).getFolderFileListItemId());
        assertThat(folder1121ItemNum, is(1));
        List<FolderFileListItem> folder1121Items = mContentManager.findFolderFileListItems(volumeId, folder112Items.get(0).getFolderFileListItemId(), 1, folder1121ItemNum);
        assertThat(folder1121Items.size(), is(folder1121ItemNum));
        index = 0;
        assertThat(folder1121Items.get(index++).getTitle(), is(equalTo("Folder1-1-2-1-1")));



        //Folder1-1-2-1-1
        int folder11211ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1121Items.get(0).getFolderFileListItemId());
        assertThat(folder11211ItemNum, is(1));
        List<FolderFileListItem> folder11211Items = mContentManager.findFolderFileListItems(volumeId, folder1121Items.get(0).getFolderFileListItemId(), 1, folder11211ItemNum);
        assertThat(folder11211Items.size(), is(folder11211ItemNum));
        index = 0;
        assertThat(folder11211Items.get(index++).getTitle(), is(equalTo("Folder1-1-2-1-1-1")));



        //Folder1-1-2-1-1-1
        int folder112111ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder11211Items.get(0).getFolderFileListItemId());
        assertThat(folder112111ItemNum, is(1));
        List<FolderFileListItem> folder112111Items = mContentManager.findFolderFileListItems(volumeId, folder11211Items.get(0).getFolderFileListItemId(), 1, folder112111ItemNum);
        assertThat(folder112111Items.size(), is(folder11211ItemNum));
        index = 0;
        assertThat(folder112111Items.get(index++).getTitle(), is(equalTo("File1-1-2-1-1-1-1.mp3")));

        index = 0;
        assertThat(mContentManager.findFilePath(volumeId, folder112111Items.get(index++).getFolderFileListItemId()),
            is(equalTo(rootPath + "/Folder1/Folder1-1/Folder1-1-2/Folder1-1-2-1/Folder1-1-2-1-1/Folder1-1-2-1-1-1/File1-1-2-1-1-1-1.mp3")));


    }

    /**
     * フォルダファイルスキャン試験6.
     * フォルダのみの構成.
     * @throws Exception
     */
    @Test
    public void folderFileTest_FolderOnly() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();

        String testFilePath = "SoftwareTest/FolderOnlyTest.csv";

        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
            testFilePath,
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
        int initContentUpdateNum = 3;   // FolderFile, MetaData, CoverArt の三つ
        if (!CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            initContentUpdateNum = 2;
        }
        CountDownLatch initContentCounter = new CountDownLatch(initContentUpdateNum);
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

        mountUsb(rootPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();

        // Scan完了まで待機
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");

        //Root
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(0));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, 1);
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
    }
}
