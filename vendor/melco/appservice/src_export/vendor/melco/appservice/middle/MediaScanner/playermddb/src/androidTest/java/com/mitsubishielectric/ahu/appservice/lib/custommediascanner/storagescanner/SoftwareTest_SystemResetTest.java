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
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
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
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

@RunWith(AndroidJUnit4.class)
public class SoftwareTest_SystemResetTest {
    private static final String TAG = SoftwareTest_SystemResetTest.class.getSimpleName();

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
        ContentManagerImpl contentManager = new ContentManagerImpl();
        StorageDeviceReceiverImpl storageDeviceReceiver = new StorageDeviceReceiverImpl();
        StorageScannerImpl storageScanner = new StorageScannerImpl(contentManager, storageDeviceReceiver);

        MddbModule.setContentManager(contentManager);
        MddbModule.setStorageReceiver(storageDeviceReceiver);
        MddbModule.setStorageScanner(storageScanner);
        mStorageScanner = storageScanner;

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
//        ContentManagerTestUtil.setDatabaseFactory(mContentManager, context, locale);
//        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, context, locale);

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
     * システムリセット試験1.
     *
     * Folder/Fileスキャン中のシステムリセットで以下を確認する.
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
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileScanWaitAfterReset = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWaitAfterReset = new CountDownLatch(1);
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
                .folderFileScanWait(folderFileScanWaitAfterReset)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWaitAfterReset)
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
        assertThat(folder7ItemNum, is(8));
        List<FolderFileListItem> folder7Items = mContentManager.findFolderFileListItems(volumeId, folder6Items.get(0).getFolderFileListItemId(), 1, folder7ItemNum);
        assertThat(folder7Items.size(), is(folder7ItemNum));
        index = 0;
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("Folder8-0001")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00003.wav")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00004.m4a")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00005.aac")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00006.mp4")));
        assertThat(folder7Items.get(index++).getTitle(), is(equalTo("File8-00007.flac")));
        assertThat(folder7Items.get(index).getTitle(), is(equalTo("File8-00008.ogg")));

        index = 1;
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
    // @Test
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
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(6);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(5);
        CountDownLatch scanCompleteWaitAfterReset = new CountDownLatch(10);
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
                .scanCompleteWait(scanCompleteWaitAfterReset)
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

        // 5本目Scan完了まで待機
        scanCompleteWait.await();

        // 6本目スキャン開始
        folderFileScanWait.await();

        MddbModule.systemReset();

        scanCompleteWaitAfterReset.await();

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
     * MetaData試験1.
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
    public void metaDataTest_normal_001() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/CategoryListTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        final Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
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
        CountDownLatch metaDataScanWaitAfterReset = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWaitAfterReset = new CountDownLatch(1);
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
                .metaDataScanWait(metaDataScanWaitAfterReset)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWaitAfterReset)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(rootPath, "UUID1");

        // Scan完了まで待機
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");

        int expectedTrackNum = 17;
        int trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(expectedTrackNum));
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackNum);
        assertThat(tracks.size(), is(trackNum));
        int trackIndex = 0;
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track0-0-1")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track0-0-2")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track0-0-3")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track1-1-1")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track1-1-2")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track1-2-1")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track1-2-2")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track1-2-3")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track2-0-2")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track2-1-2")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track2-1-3")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));
        assertThat(tracks.get(trackIndex++).getTitle(), is(equalTo("Track3-0-2")));
        assertThat(tracks.get(trackIndex).getTitle(), is(equalTo("Track3-0-3")));

        trackIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0-0-4.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0-0-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0-0-2.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0-0-3.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File1-1-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File1-1-2.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File1-2-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File1-2-2.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File1-2-3.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File2-0-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File2-0-2.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File2-1-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File2-1-2.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File2-1-3.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File3-0-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File3-0-2.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(trackIndex).getId()),
                is(equalTo(rootPath + "/File3-0-3.mp3")));

        int expectedAlbumNum = 8;
        int albumNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        assertThat(albumNum, is(expectedAlbumNum));
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumNum);
        assertThat(albums.size(), is(albumNum));
        int albumIndex = 0;
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("Album1")));
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("Album2")));
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("Album3")));
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("Album4")));
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("Album5")));
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("Album6")));
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("")));
        assertThat(albums.get(albumIndex).getTitle(), is(equalTo("")));

        int trackNumInAlbum1 = mContentManager.findCategoryListItemNum(volumeId, albums.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum1, is(3));
        List<CategoryListItem> tracksInAlbum1 = mContentManager.findCategoryListItems(volumeId, albums.get(0).getId(), CategoryKind.SONG, 1, trackNumInAlbum1);
        trackIndex = 0;
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("Track0-0-1")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("Track0-0-2")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("Track0-0-3")));

        int trackNumInAlbum2 = mContentManager.findCategoryListItemNum(volumeId, albums.get(1).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum2, is(2));
        List<CategoryListItem> tracksInAlbum2 = mContentManager.findCategoryListItems(volumeId, albums.get(1).getId(), CategoryKind.SONG, 1, trackNumInAlbum2);
        trackIndex = 0;
        assertThat(tracksInAlbum2.get(trackIndex++).getTitle(), is(equalTo("Track1-1-2")));
        assertThat(tracksInAlbum2.get(trackIndex++).getTitle(), is(equalTo("Track1-1-1")));

        int trackNumInAlbum3 = mContentManager.findCategoryListItemNum(volumeId, albums.get(2).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum3, is(2));
        List<CategoryListItem> tracksInAlbum3 = mContentManager.findCategoryListItems(volumeId, albums.get(2).getId(), CategoryKind.SONG, 1, trackNumInAlbum3);
        trackIndex = 0;
        assertThat(tracksInAlbum3.get(trackIndex++).getTitle(), is(equalTo("Track1-2-1")));
        assertThat(tracksInAlbum3.get(trackIndex++).getTitle(), is(equalTo("Track1-2-2")));

        int trackNumInAlbum4 = mContentManager.findCategoryListItemNum(volumeId, albums.get(3).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum4, is(2));
        List<CategoryListItem> tracksInAlbum4 = mContentManager.findCategoryListItems(volumeId, albums.get(3).getId(), CategoryKind.SONG, 1, trackNumInAlbum4);
        trackIndex = 0;
        assertThat(tracksInAlbum4.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInAlbum4.get(trackIndex++).getTitle(), is(equalTo("Track2-0-2")));

        int trackNumInAlbum5 = mContentManager.findCategoryListItemNum(volumeId, albums.get(4).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum5, is(3));
        List<CategoryListItem> tracksInAlbum5 = mContentManager.findCategoryListItems(volumeId, albums.get(4).getId(), CategoryKind.SONG, 1, trackNumInAlbum5);
        trackIndex = 0;
        assertThat(tracksInAlbum5.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInAlbum5.get(trackIndex++).getTitle(), is(equalTo("Track2-1-2")));
        assertThat(tracksInAlbum5.get(trackIndex++).getTitle(), is(equalTo("Track2-1-3")));

        int trackNumInAlbum6 = mContentManager.findCategoryListItemNum(volumeId, albums.get(5).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum6, is(3));
        List<CategoryListItem> tracksInAlbum6 = mContentManager.findCategoryListItems(volumeId, albums.get(5).getId(), CategoryKind.SONG, 1, trackNumInAlbum6);
        trackIndex = 0;
        assertThat(tracksInAlbum6.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));
        assertThat(tracksInAlbum6.get(trackIndex++).getTitle(), is(equalTo("Track3-0-2")));
        assertThat(tracksInAlbum6.get(trackIndex++).getTitle(), is(equalTo("Track3-0-3")));

        int trackNumInAlbum7 = mContentManager.findCategoryListItemNum(volumeId, albums.get(6).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum7, is(1));
        List<CategoryListItem> tracksInAlbum7 = mContentManager.findCategoryListItems(volumeId, albums.get(6).getId(), CategoryKind.SONG, 1, trackNumInAlbum7);
        trackIndex = 0;
        assertThat(tracksInAlbum7.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        trackIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum7.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0-0-4.mp3")));

        int trackNumInAlbum8 = mContentManager.findCategoryListItemNum(volumeId, albums.get(7).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum8, is(1));
        List<CategoryListItem> tracksInAlbum8 = mContentManager.findCategoryListItems(volumeId, albums.get(7).getId(), CategoryKind.SONG, 1, trackNumInAlbum8);
        trackIndex = 0;
        assertThat(tracksInAlbum8.get(trackIndex++).getTitle(), is(equalTo("Track1-2-3")));

        int artistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artistNum, is(5));
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistNum);
        assertThat(artists.size(), is(artistNum));
        int artistIndex = 0;
        assertThat(artists.get(artistIndex++).getTitle(), is(equalTo("Artist1")));
        assertThat(artists.get(artistIndex++).getTitle(), is(equalTo("Artist2")));
        assertThat(artists.get(artistIndex++).getTitle(), is(equalTo("Artist3")));
        assertThat(artists.get(artistIndex++).getTitle(), is(equalTo("Artist4")));
        assertThat(artists.get(artistIndex).getTitle(), is(equalTo("")));

        int albumNumInArtist1 = mContentManager.findCategoryListItemNum(volumeId, artists.get(0).getId(), CategoryKind.ALBUM);
        assertThat(albumNumInArtist1, is(1));
        List<CategoryListItem> albumsInArtist1 = mContentManager.findCategoryListItems(volumeId, artists.get(0).getId(), CategoryKind.ALBUM, 1, albumNumInArtist1);
        trackIndex = 0;
        assertThat(albumsInArtist1.get(trackIndex++).getTitle(), is(equalTo("Album1")));

        int trackNumInAlbum1InArtist1 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist1.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum1InArtist1, is(3));
        List<CategoryListItem> tracksInAlbum1InArtist1 = mContentManager.findCategoryListItems(volumeId, albumsInArtist1.get(0).getId(), CategoryKind.SONG, 1, trackNumInAlbum1InArtist1);
        trackIndex = 0;
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("Track0-0-1")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("Track0-0-2")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("Track0-0-3")));

        int albumNumInArtist2 = mContentManager.findCategoryListItemNum(volumeId, artists.get(1).getId(), CategoryKind.ALBUM);
        assertThat(albumNumInArtist2, is(3));
        List<CategoryListItem> albumsInArtist2 = mContentManager.findCategoryListItems(volumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, albumNumInArtist2);
        trackIndex = 0;
        assertThat(albumsInArtist2.get(trackIndex++).getTitle(), is(equalTo("Album2")));
        assertThat(albumsInArtist2.get(trackIndex++).getTitle(), is(equalTo("Album3")));
        assertThat(albumsInArtist2.get(trackIndex++).getTitle(), is(equalTo("")));

        int trackNumInAlbum2InArtist2 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist2.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum2InArtist2, is(2));
        List<CategoryListItem> tracksInAlbum2InArtist2 = mContentManager.findCategoryListItems(volumeId, albumsInArtist2.get(0).getId(), CategoryKind.SONG, 1, trackNumInAlbum2InArtist2);
        trackIndex = 0;
        assertThat(tracksInAlbum2InArtist2.get(trackIndex++).getTitle(), is(equalTo("Track1-1-2")));
        assertThat(tracksInAlbum2InArtist2.get(trackIndex++).getTitle(), is(equalTo("Track1-1-1")));

        int trackNumInAlbum3InArtist2 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist2.get(1).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum3InArtist2, is(2));
        List<CategoryListItem> tracksInAlbum3InArtist2 = mContentManager.findCategoryListItems(volumeId, albumsInArtist2.get(1).getId(), CategoryKind.SONG, 1, trackNumInAlbum3InArtist2);
        trackIndex = 0;
        assertThat(tracksInAlbum3InArtist2.get(trackIndex++).getTitle(), is(equalTo("Track1-2-1")));
        assertThat(tracksInAlbum3InArtist2.get(trackIndex++).getTitle(), is(equalTo("Track1-2-2")));

        int trackNumInAlbum8InArtist2 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist2.get(2).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum8InArtist2, is(1));
        List<CategoryListItem> tracksInAlbum8InArtist2 = mContentManager.findCategoryListItems(volumeId, albumsInArtist2.get(2).getId(), CategoryKind.SONG, 1, trackNumInAlbum8InArtist2);
        trackIndex = 0;
        assertThat(tracksInAlbum8InArtist2.get(trackIndex++).getTitle(), is(equalTo("Track1-2-3")));

        int albumNumInArtist3 = mContentManager.findCategoryListItemNum(volumeId, artists.get(2).getId(), CategoryKind.ALBUM);
        assertThat(albumNumInArtist3, is(2));
        List<CategoryListItem> albumsInArtist3 = mContentManager.findCategoryListItems(volumeId, artists.get(2).getId(), CategoryKind.ALBUM, 1, albumNumInArtist3);
        trackIndex = 0;
        assertThat(albumsInArtist3.get(trackIndex++).getTitle(), is(equalTo("Album4")));
        assertThat(albumsInArtist3.get(trackIndex++).getTitle(), is(equalTo("Album5")));

        int trackNumInAlbum4InArtist3 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist3.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum4InArtist3, is(2));
        List<CategoryListItem> tracksInAlbum4InArtist3 = mContentManager.findCategoryListItems(volumeId, albumsInArtist3.get(0).getId(), CategoryKind.SONG, 1, trackNumInAlbum4InArtist3);
        trackIndex = 0;
        assertThat(tracksInAlbum4InArtist3.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInAlbum4InArtist3.get(trackIndex++).getTitle(), is(equalTo("Track2-0-2")));

        int trackNumInAlbum5InArtist3 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist3.get(1).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum5InArtist3, is(3));
        List<CategoryListItem> tracksInAlbum5InArtist3 = mContentManager.findCategoryListItems(volumeId, albumsInArtist3.get(1).getId(), CategoryKind.SONG, 1, trackNumInAlbum5InArtist3);
        trackIndex = 0;
        assertThat(tracksInAlbum5InArtist3.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInAlbum5InArtist3.get(trackIndex++).getTitle(), is(equalTo("Track2-1-2")));
        assertThat(tracksInAlbum5InArtist3.get(trackIndex++).getTitle(), is(equalTo("Track2-1-3")));

        int albumNumInArtist4 = mContentManager.findCategoryListItemNum(volumeId, artists.get(3).getId(), CategoryKind.ALBUM);
        assertThat(albumNumInArtist4, is(1));
        List<CategoryListItem> albumsInArtist4 = mContentManager.findCategoryListItems(volumeId, artists.get(3).getId(), CategoryKind.ALBUM, 1, albumNumInArtist4);
        trackIndex = 0;
        assertThat(albumsInArtist4.get(trackIndex++).getTitle(), is(equalTo("Album6")));

        int trackNumInAlbum6InArtist4 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist4.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum6InArtist4, is(3));
        List<CategoryListItem> tracksInAlbum6InArtist4 = mContentManager.findCategoryListItems(volumeId, albumsInArtist4.get(0).getId(), CategoryKind.SONG, 1, trackNumInAlbum6InArtist4);
        trackIndex = 0;
        assertThat(tracksInAlbum6InArtist4.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));
        assertThat(tracksInAlbum6InArtist4.get(trackIndex++).getTitle(), is(equalTo("Track3-0-2")));
        assertThat(tracksInAlbum6InArtist4.get(trackIndex++).getTitle(), is(equalTo("Track3-0-3")));

        int albumNumInArtist5 = mContentManager.findCategoryListItemNum(volumeId, artists.get(4).getId(), CategoryKind.ALBUM);
        assertThat(albumNumInArtist5, is(1));
        List<CategoryListItem> albumsInArtist5 = mContentManager.findCategoryListItems(volumeId, artists.get(4).getId(), CategoryKind.ALBUM, 1, albumNumInArtist5);
        trackIndex = 0;
        assertThat(albumsInArtist5.get(trackIndex++).getTitle(), is(equalTo("")));

        int trackNumInAlbum7InArtist5 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist5.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum7InArtist5, is(1));
        List<CategoryListItem> tracksInAlbum7InArtist5 = mContentManager.findCategoryListItems(volumeId, albumsInArtist5.get(0).getId(), CategoryKind.SONG, 1, trackNumInAlbum7InArtist5);
        trackIndex = 0;
        assertThat(tracksInAlbum7InArtist5.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        trackIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum7InArtist5.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0-0-4.mp3")));

        int genreNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        assertThat(genreNum, is(4));
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, genreNum);
        assertThat(genres.size(), is(genreNum));
        int genreIndex = 0;
        assertThat(genres.get(genreIndex++).getTitle(), is(equalTo("Genre1")));
        assertThat(genres.get(genreIndex++).getTitle(), is(equalTo("Genre2")));
        assertThat(genres.get(genreIndex++).getTitle(), is(equalTo("Genre3")));
        assertThat(genres.get(genreIndex).getTitle(), is(equalTo("")));

        int trackNumInGenre1 = mContentManager.findCategoryListItemNum(volumeId, genres.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInGenre1, is(6));
        List<CategoryListItem> tracksInGenre1 = mContentManager.findCategoryListItems(volumeId, genres.get(0).getId(), CategoryKind.SONG, 1, trackNumInGenre1);
        trackIndex = 0;
        assertThat(tracksInGenre1.get(trackIndex++).getTitle(), is(equalTo("Track0-0-1")));
        assertThat(tracksInGenre1.get(trackIndex++).getTitle(), is(equalTo("Track1-1-1")));
        assertThat(tracksInGenre1.get(trackIndex++).getTitle(), is(equalTo("Track1-2-2")));
        assertThat(tracksInGenre1.get(trackIndex++).getTitle(), is(equalTo("Track2-0-2")));
        assertThat(tracksInGenre1.get(trackIndex++).getTitle(), is(equalTo("Track2-1-3")));
        assertThat(tracksInGenre1.get(trackIndex++).getTitle(), is(equalTo("Track3-0-3")));

        int trackNumInGenre2 = mContentManager.findCategoryListItemNum(volumeId, genres.get(1).getId(), CategoryKind.SONG);
        assertThat(trackNumInGenre2, is(5));
        List<CategoryListItem> tracksInGenre2 = mContentManager.findCategoryListItems(volumeId, genres.get(1).getId(), CategoryKind.SONG, 1, trackNumInGenre2);
        trackIndex = 0;
        assertThat(tracksInGenre2.get(trackIndex++).getTitle(), is(equalTo("Track0-0-2")));
        assertThat(tracksInGenre2.get(trackIndex++).getTitle(), is(equalTo("Track1-1-2")));
        assertThat(tracksInGenre2.get(trackIndex++).getTitle(), is(equalTo("Track1-2-3")));
        assertThat(tracksInGenre2.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInGenre2.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));

        int trackNumInGenre3 = mContentManager.findCategoryListItemNum(volumeId, genres.get(2).getId(), CategoryKind.SONG);
        assertThat(trackNumInGenre3, is(5));
        List<CategoryListItem> tracksInGenre3 = mContentManager.findCategoryListItems(volumeId, genres.get(2).getId(), CategoryKind.SONG, 1, trackNumInGenre3);
        trackIndex = 0;
        assertThat(tracksInGenre3.get(trackIndex++).getTitle(), is(equalTo("Track0-0-3")));
        assertThat(tracksInGenre3.get(trackIndex++).getTitle(), is(equalTo("Track1-2-1")));
        assertThat(tracksInGenre3.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInGenre3.get(trackIndex++).getTitle(), is(equalTo("Track2-1-2")));
        assertThat(tracksInGenre3.get(trackIndex++).getTitle(), is(equalTo("Track3-0-2")));

        int trackNumInGenre4 = mContentManager.findCategoryListItemNum(volumeId, genres.get(3).getId(), CategoryKind.SONG);
        assertThat(trackNumInGenre4, is(1));
        List<CategoryListItem> tracksInGenre4 = mContentManager.findCategoryListItems(volumeId, genres.get(3).getId(), CategoryKind.SONG, 1, trackNumInGenre4);
        trackIndex = 0;
        assertThat(tracksInGenre4.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        trackIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracksInGenre4.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0-0-4.mp3")));
    }

    /**
     * フォルダファイル試験2.
     * ・複数デバイスのフォルダファイルリスト取得
     * ・スキャン対象USBの最大数チェック
     * ・No Content USB
     *
     * @throws Exception
     */
    // @Test
    public void metaDataTest_normal_002() throws Exception {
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
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(6);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(5);
        CountDownLatch scanCompleteWaitAfterReset = new CountDownLatch(10);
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
                .scanCompleteWait(scanCompleteWaitAfterReset)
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

        // 5本目Scan完了まで待機
        scanCompleteWait.await();

        // 6本目スキャン開始
        metaDataScanWait.await();

        MddbModule.systemReset();

        scanCompleteWaitAfterReset.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(lessThan(1000)));
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackNum );
        assertThat(tracks.size(), is(trackNum));
        int rootFolderFileItemIndex = 0;
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00003")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00005")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-1")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-4")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-6")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-7")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-8")));

        rootFolderFileItemIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID1/File1-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID1/File1-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID1/File1-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID1/File1-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID1/File1-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID1/File1-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex).getId()),
                is(equalTo(rootPath + "/UUID1/File1-00008.ogg")));

        volumeId = newStorageVolumeInfoId("UUID2");
        trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(lessThan(1000)));
        tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackNum );
        assertThat(tracks.size(), is(trackNum));
        rootFolderFileItemIndex = 0;
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00003")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("File1-00005")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-1")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-4")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-6")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-7")));
        assertThat(tracks.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("track1-8")));

        rootFolderFileItemIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID2/File1-00003.wav")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID2/File1-00005.aac")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID2/File1-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID2/File1-00004.m4a")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID2/File1-00006.mp4")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex++).getId()),
                is(equalTo(rootPath + "/UUID2/File1-00007.flac")));
        assertThat(mContentManager.findFilePath(volumeId, tracks.get(rootFolderFileItemIndex).getId()),
                is(equalTo(rootPath + "/UUID2/File1-00008.ogg")));

        volumeId = newStorageVolumeInfoId("UUID10");
        // 件数取得
        trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(0));
        // リスト取得
        tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, 1 );
        assertThat(tracks.size(), is(0));
    }

    /**
     * MetaData試験1.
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
    public void playlistTest_normal_001() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/PlaylistTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        final Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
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
        CountDownLatch metaDataScanWaitAfterReset = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(2);
        CountDownLatch metaDataContentAvailableWaitAfterReset = new CountDownLatch(1);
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
                .metaDataScanWait(metaDataScanWaitAfterReset)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWaitAfterReset)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(rootPath, "UUID1");

        // Scan完了まで待機
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");

        int playlistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        assertThat(playlistNum, is(5));
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, playlistNum);
        assertThat(playlists.size(), is(playlistNum));
        int trackIndex = 0;
        assertThat(playlists.get(trackIndex++).getTitle(), is(equalTo("playlist2-1")));
        assertThat(playlists.get(trackIndex++).getTitle(), is(equalTo("playlist2-2")));
        assertThat(playlists.get(trackIndex++).getTitle(), is(equalTo("playlist2-3")));
        assertThat(playlists.get(trackIndex++).getTitle(), is(equalTo("playlist2-4")));
        assertThat(playlists.get(trackIndex++).getTitle(), is(equalTo("playlist2-5")));

        int trackNumInPlaylist1 = mContentManager.findCategoryListItemNum(volumeId, playlists.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInPlaylist1, is(8));
        List<CategoryListItem> tracksInPlaylist1 = mContentManager.findCategoryListItems(volumeId, playlists.get(0).getId(), CategoryKind.SONG, 1, trackNumInPlaylist1);
        trackIndex = 0;
        assertThat(tracksInPlaylist1.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist1.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist1.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist1.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));
        assertThat(tracksInPlaylist1.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist1.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist1.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist1.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));

        trackIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracksInPlaylist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/Folder2/File2-0-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInPlaylist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/Folder2/Folder2-1/File2-1-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInPlaylist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0-0-4.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInPlaylist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/Folder3/File3-0-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInPlaylist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/Folder2/File2-0-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInPlaylist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/Folder2/Folder2-1/File2-1-1.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInPlaylist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0-0-4.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInPlaylist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/Folder3/File3-0-1.mp3")));

        assertThat(tracksInPlaylist1.get(0).getId(), is(not(equalTo(tracksInPlaylist1.get(4).getId()))));
        assertThat(tracksInPlaylist1.get(1).getId(), is(not(equalTo(tracksInPlaylist1.get(5).getId()))));
        assertThat(tracksInPlaylist1.get(2).getId(), is(not(equalTo(tracksInPlaylist1.get(6).getId()))));
        assertThat(tracksInPlaylist1.get(3).getId(), is(not(equalTo(tracksInPlaylist1.get(7).getId()))));

        int trackNumInPlaylist2 = mContentManager.findCategoryListItemNum(volumeId, playlists.get(1).getId(), CategoryKind.SONG);
        assertThat(trackNumInPlaylist2, is(8));
        List<CategoryListItem> tracksInPlaylist2 = mContentManager.findCategoryListItems(volumeId, playlists.get(1).getId(), CategoryKind.SONG, 1, trackNumInPlaylist2);
        trackIndex = 0;
        assertThat(tracksInPlaylist2.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist2.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist2.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist2.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));
        assertThat(tracksInPlaylist2.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist2.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist2.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist2.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));

        int trackNumInPlaylist3 = mContentManager.findCategoryListItemNum(volumeId, playlists.get(2).getId(), CategoryKind.SONG);
        assertThat(trackNumInPlaylist3, is(8));
        List<CategoryListItem> tracksInPlaylist3 = mContentManager.findCategoryListItems(volumeId, playlists.get(2).getId(), CategoryKind.SONG, 1, trackNumInPlaylist3);
        trackIndex = 0;
        assertThat(tracksInPlaylist3.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist3.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist3.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist3.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));
        assertThat(tracksInPlaylist3.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist3.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist3.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist3.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));

        int trackNumInPlaylist4 = mContentManager.findCategoryListItemNum(volumeId, playlists.get(3).getId(), CategoryKind.SONG);
        assertThat(trackNumInPlaylist4, is(8));
        List<CategoryListItem> tracksInPlaylist4 = mContentManager.findCategoryListItems(volumeId, playlists.get(3).getId(), CategoryKind.SONG, 1, trackNumInPlaylist4);
        trackIndex = 0;
        assertThat(tracksInPlaylist4.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist4.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist4.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist4.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));
        assertThat(tracksInPlaylist4.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist4.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist4.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist4.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));

        int trackNumInPlaylist5 = mContentManager.findCategoryListItemNum(volumeId, playlists.get(4).getId(), CategoryKind.SONG);
        assertThat(trackNumInPlaylist5, is(8));
        List<CategoryListItem> tracksInPlaylist5 = mContentManager.findCategoryListItems(volumeId, playlists.get(4).getId(), CategoryKind.SONG, 1, trackNumInPlaylist5);
        trackIndex = 0;
        assertThat(tracksInPlaylist5.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist5.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist5.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist5.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));
        assertThat(tracksInPlaylist5.get(trackIndex++).getTitle(), is(equalTo("Track2-0-1")));
        assertThat(tracksInPlaylist5.get(trackIndex++).getTitle(), is(equalTo("Track2-1-1")));
        assertThat(tracksInPlaylist5.get(trackIndex++).getTitle(), is(equalTo("File0-0-4")));
        assertThat(tracksInPlaylist5.get(trackIndex++).getTitle(), is(equalTo("Track3-0-1")));
    }

    /**
     * Playlist試験2.
     * ・複数デバイスのPlaylist取得
     * ・スキャン対象USBの最大数チェック
     * ・No Content USB
     *
     * @throws Exception
     */
    // @Test
    public void playlistTest_normal_002() throws Exception {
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
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(6);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(5);
        CountDownLatch scanCompleteWaitAfterReset = new CountDownLatch(10);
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
                .scanCompleteWait(scanCompleteWaitAfterReset)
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

        // 5本目Scan完了まで待機
        scanCompleteWait.await();

        // 6本目スキャン開始
        metaDataScanWait.await();

        MddbModule.systemReset();

        scanCompleteWaitAfterReset.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int playlistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        assertThat(playlistNum, is(1));
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, playlistNum);
        assertThat(playlists.size(), is(playlistNum));
        int rootFolderFileItemIndex = 0;
        assertThat(playlists.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("Playlist1-0001")));

        volumeId = newStorageVolumeInfoId("UUID2");
        playlistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        assertThat(playlistNum, is(1));
        playlists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, playlistNum);
        assertThat(playlists.size(), is(playlistNum));
        rootFolderFileItemIndex = 0;
        assertThat(playlists.get(rootFolderFileItemIndex++).getTitle(), is(equalTo("Playlist1-0001")));

        volumeId = newStorageVolumeInfoId("UUID10");
        // 件数取得
        playlistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        assertThat(playlistNum, is(0));
        // リスト取得
        playlists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 1);
        assertThat(playlists.size(), is(playlistNum));
    }

}
