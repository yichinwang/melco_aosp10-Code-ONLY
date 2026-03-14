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
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

@RunWith(AndroidJUnit4.class)
public class SoftwareTest_ShutdownTest {
    private static final String TAG = SoftwareTest_ShutdownTest.class.getSimpleName();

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
     * シャットダウン試験.
     * ・スキャン中のシャットダウン.
     * ・シャットダウンキャンセル時の再スキャン.
     * ・前回スキャン中デバイスの優先スキャン.
     *
     * @throws Exception
     */
    // @Test
    public void shutdownTest_normal_001() throws Exception {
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

        TestFileManager.deleteFolder(Paths.get(context.getFilesDir().getParent(), "databases"));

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

        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        // シャットダウン
        MddbModule.stop();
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

        StorageVolumeInfo.Id volumeId1 = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId1, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(200));

        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId1, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        int index = 0;
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("File8-00002.mp3")));
        assertThat(rootFolderItems.get(index++).getTitle(), is(equalTo("File8-00003.mp3")));

        index = 0;
        assertThat(mContentManager.findFilePath(volumeId1, rootFolderItems.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath.resolve("UUID1") + "/File8-00001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId1, rootFolderItems.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath.resolve("UUID1") + "/File8-00002.mp3")));
        assertThat(mContentManager.findFilePath(volumeId1, rootFolderItems.get(index++).getFolderFileListItemId()),
                is(equalTo(rootPath.resolve("UUID1") + "/File8-00003.mp3")));

        int expectedAlbumNum = 200;
        int albumNum = mContentManager.findCategoryListItemNum(volumeId1, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        assertThat(albumNum, is(expectedAlbumNum));
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(volumeId1, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumNum);
        assertThat(albums.size(), is(albumNum));
        int albumIndex = 0;
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("album00001")));
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("album00002")));
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("album00003")));
    }
}
