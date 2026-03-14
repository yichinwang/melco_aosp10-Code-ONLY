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
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerTestUtil;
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
import org.mockito.internal.matchers.Not;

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
public class SoftwareTest_PlaylistTest {
    private static final String TAG = SoftwareTest_PlaylistTest.class.getSimpleName();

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
    @Test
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

    /**
     * Playlist試験3.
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
                "SoftwareTest/PlaylistScanning.csv",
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
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(2);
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
        metaDataContentAvailableWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int playlistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        assertThat(playlistNum, is(lessThan(1000)));
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, playlistNum );
        assertThat(playlists.size(), is(playlistNum));

        // アンマウント
        unmountUsb(rootPath, "UUID1");
        unmountCounter.await();

        playlistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        assertThat(playlistNum, is(0));
        playlists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, playlistNum );
        assertThat(playlists.size(), is(playlistNum));

        Thread.sleep(1000);
    }


    /**
     * MetaData試験4(パス形式がWindows).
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
    public void playlistTest_normal_004() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/PlaylistWindowsFormatTest.csv",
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

        // CoverArtContent取得可能まで待機
        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            // CoverArtScan開始まで待機
            coverArtScanWait.await();
            coverArtContentAvailableWait.await();
            // CoverArtScan完了まで待機
            coverArtContentWait.await();
        }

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

}
