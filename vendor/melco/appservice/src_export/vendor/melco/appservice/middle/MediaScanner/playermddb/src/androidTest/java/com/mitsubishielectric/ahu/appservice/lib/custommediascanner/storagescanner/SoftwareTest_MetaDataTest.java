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
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

@RunWith(AndroidJUnit4.class)
public class SoftwareTest_MetaDataTest {
    private static final String TAG = SoftwareTest_MetaDataTest.class.getSimpleName();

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
        CountDownLatch initContentCounter = new CountDownLatch(2);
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

//        // CoverArtScan開始まで待機
//        coverArtScanWait.await();
//        // CoverArtContent取得可能まで待機
//        coverArtContentAvailableWait.await();
//        // CoverArtScan完了まで待機
//        coverArtContentWait.await();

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
    @Test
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
     * フォルダファイル試験3.
     * ・成長リスト
     * ・スキャン中のアンマウント
     *
     * @throws Exception
     */
    @Test
    public void metaDataTest_normal_003() throws Exception {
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
        int trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(lessThan(1000)));
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackNum );
        assertThat(tracks.size(), is(trackNum));

        // アンマウント
        unmountUsb(rootPath, "UUID1");
        unmountCounter.await();

        trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(0));
        tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackNum );
        assertThat(tracks.size(), is(trackNum));

        Thread.sleep(2000);
    }


    /**
     * MetaData試験4.
     * ・Track番号でのソート順試験
     *
     * @throws Exception
     */
    @Test
    public void metaDataTest_normal_004() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/TrackNumberTest.csv",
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

        int albumNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        assertThat(albumNum, is(2));
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumNum);
        assertThat(albums.size(), is(albumNum));
        int albumIndex = 0;
        assertThat(albums.get(albumIndex++).getTitle(), is(equalTo("Album1")));

        int trackNumInAlbum1 = mContentManager.findCategoryListItemNum(volumeId, albums.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum1, is(31));
        List<CategoryListItem> tracksInAlbum1 = mContentManager.findCategoryListItems(volumeId, albums.get(0).getId(), CategoryKind.SONG, 1, trackNumInAlbum1);
        int trackIndex = 0;
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title1")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track1")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track1")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title2")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track2")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track2")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title3")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track3")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track3")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title4")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track4")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track4")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title5")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track5")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track5")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title6")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track6")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track6")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title7")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track7")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track7")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title8")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track8")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track8")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title9")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track9")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track9")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("title10")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track10")));
        assertThat(tracksInAlbum1.get(trackIndex++).getTitle(), is(equalTo("track10")));
        assertThat(tracksInAlbum1.get(trackIndex).getTitle(), is(equalTo("track1")));

        trackIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0011.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0021.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0012.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0002.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0022.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0013.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0003.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0023.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0014.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0004.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0024.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0015.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0005.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0025.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0016.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0006.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0026.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0017.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0007.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0027.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0018.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0008.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0028.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0019.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0009.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0029.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0020.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0010.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0030.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1.get(trackIndex).getId()),
                is(equalTo(rootPath + "/File0041.mp3")));

        int artistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artistNum, is(1));
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistNum);
        assertThat(artists.size(), is(artistNum));
        int artistIndex = 0;
        assertThat(artists.get(artistIndex++).getTitle(), is(equalTo("Artist1")));

        int albumNumInArtist1 = mContentManager.findCategoryListItemNum(volumeId, artists.get(0).getId(), CategoryKind.ALBUM);
        assertThat(albumNumInArtist1, is(2));
        List<CategoryListItem> albumsInArtist1 = mContentManager.findCategoryListItems(volumeId, artists.get(0).getId(), CategoryKind.ALBUM, 1, albumNumInArtist1);
        trackIndex = 0;
        assertThat(albumsInArtist1.get(trackIndex++).getTitle(), is(equalTo("Album1")));

        int trackNumInAlbum1InArtist1 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist1.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum1InArtist1, is(31));
        List<CategoryListItem> tracksInAlbum1InArtist1 = mContentManager.findCategoryListItems(volumeId, albumsInArtist1.get(0).getId(), CategoryKind.SONG, 1, trackNumInAlbum1InArtist1);
        trackIndex = 0;
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title1")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track1")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track1")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title2")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track2")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track2")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title3")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track3")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track3")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title4")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track4")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track4")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title5")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track5")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track5")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title6")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track6")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track6")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title7")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track7")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track7")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title8")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track8")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track8")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title9")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track9")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track9")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("title10")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track10")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex++).getTitle(), is(equalTo("track10")));
        assertThat(tracksInAlbum1InArtist1.get(trackIndex).getTitle(), is(equalTo("track1")));

        trackIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0011.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0021.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0012.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0002.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0022.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0013.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0003.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0023.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0014.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0004.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0024.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0015.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0005.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0025.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0016.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0006.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0026.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0017.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0007.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0027.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0018.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0008.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0028.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0019.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0009.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0029.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0020.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0010.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0030.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(trackIndex).getId()),
                is(equalTo(rootPath + "/File0041.mp3")));

        int trackNumInArtist1 = mContentManager.findCategoryListItemNum(volumeId, artists.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInArtist1, is(41));
        List<CategoryListItem> tracksInArtist1 = mContentManager.findCategoryListItems(volumeId, artists.get(0).getId(), CategoryKind.SONG, 1, trackNumInArtist1);
        trackIndex = 0;
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title1")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track1")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track1")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title2")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track2")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track2")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title3")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track3")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track3")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title4")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track4")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track4")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title5")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track5")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track5")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title6")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track6")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track6")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title7")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track7")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track7")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title8")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track8")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track8")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title9")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track9")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track9")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("title10")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track10")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track10")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track1")));

        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track1")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track2")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track3")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track4")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track5")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track6")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track7")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track8")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track9")));
        assertThat(tracksInArtist1.get(trackIndex++).getTitle(), is(equalTo("track10")));


        trackIndex = 0;
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0011.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0001.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0021.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0012.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0002.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0022.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0013.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0003.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0023.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0014.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0004.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0024.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0015.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0005.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0025.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0016.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0006.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0026.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0017.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0007.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0027.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0018.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0008.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0028.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0019.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0009.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0029.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0020.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0010.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0030.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0041.mp3")));


        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0031.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0032.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0033.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0034.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0035.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0036.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0037.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0038.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex++).getId()),
                is(equalTo(rootPath + "/File0039.mp3")));
        assertThat(mContentManager.findFilePath(volumeId, tracksInArtist1.get(trackIndex).getId()),
                is(equalTo(rootPath + "/File0040.mp3")));
    }

}
