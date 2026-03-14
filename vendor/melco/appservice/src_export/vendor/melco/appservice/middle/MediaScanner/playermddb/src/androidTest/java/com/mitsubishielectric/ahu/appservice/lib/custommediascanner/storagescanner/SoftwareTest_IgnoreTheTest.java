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
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKeywordSearchToken;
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
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.SectionIndex;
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
public class SoftwareTest_IgnoreTheTest {
    private static final String TAG = SoftwareTest_IgnoreTheTest.class.getSimpleName();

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
     * Artist先頭The無視試験.
     * 1. 先頭”The "とそれ以外を分離してDB登録していること.
     * 2. 先頭”The "とそれ以外を連結してタイトル名を返却していること
     * 3. Artistリストは先頭"The "以外の文字列でソートしていること
     * 4. アルファベティカルジャンプインデックスは、先頭"The "以外の文字列で作成していること
     * 5. 先頭"The "をキーワードサーチ対象としていること
     * 6. キーワードサーチリストは先頭"The "以外の文字列でソートしていること
     *
     * @throws Exception
     */
    @Test
    public void ignoreArtistBeginningThe_normal_001() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/IgnoreTheTest1.csv",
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

        mountUsb(rootPath, "UUID1");

        // Scan完了まで待機
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");

        int artistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artistNum, is(13));
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistNum);
        List<SectionIndex> sectionIndices = mContentManager.findCategoryListSectionIndexes(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artists.size(), is(artistNum));
        int index = 0;
        assertThat(artists.get(index++).getTitle(), is(equalTo("The  AAA")));
        assertThat(artists.get(index++).getTitle(), is(equalTo(" The AAA")));
        assertThat(artists.get(index).getTitle(), is(equalTo("The AAA")));
        int albumNum = mContentManager.findCategoryListItemNum(volumeId, artists.get(index).getId(), CategoryKind.ALBUM);
        assertThat(albumNum, is(1));
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(volumeId, artists.get(index++).getId(), CategoryKind.ALBUM, 1, albumNum);
        assertThat(albums.size(), is(albumNum));
        assertThat(albums.get(0).getTitle(), is(equalTo("Album01")));

        assertThat(artists.get(index).getTitle(), is(equalTo("THE AAA")));
        albumNum = mContentManager.findCategoryListItemNum(volumeId, artists.get(index).getId(), CategoryKind.ALBUM);
        assertThat(albumNum, is(1));
        albums = mContentManager.findCategoryListItems(volumeId, artists.get(index++).getId(), CategoryKind.ALBUM, 1, albumNum);
        assertThat(albums.size(), is(albumNum));
        assertThat(albums.get(0).getTitle(), is(equalTo("Album01")));

        assertThat(artists.get(index).getTitle(), is(equalTo("the AAA")));
        albumNum = mContentManager.findCategoryListItemNum(volumeId, artists.get(index).getId(), CategoryKind.ALBUM);
        assertThat(albumNum, is(1));
        albums = mContentManager.findCategoryListItems(volumeId, artists.get(index++).getId(), CategoryKind.ALBUM, 1, albumNum);
        assertThat(albums.size(), is(albumNum));
        assertThat(albums.get(0).getTitle(), is(equalTo("Album01")));

        assertThat(artists.get(index).getTitle(), is(equalTo("AAA")));
        albumNum = mContentManager.findCategoryListItemNum(volumeId, artists.get(index).getId(), CategoryKind.ALBUM);
        assertThat(albumNum, is(1));
        albums = mContentManager.findCategoryListItems(volumeId, artists.get(index++).getId(), CategoryKind.ALBUM, 1, albumNum);
        assertThat(albums.size(), is(albumNum));
        assertThat(albums.get(0).getTitle(), is(equalTo("Album01")));

        assertThat(artists.get(index++).getTitle(), is(equalTo("AAA The ")));
        assertThat(artists.get(index++).getTitle(), is(equalTo("isThe AAA")));
        assertThat(artists.get(index++).getTitle(), is(equalTo("The")));
        assertThat(artists.get(index++).getTitle(), is(equalTo("The The The ")));
        assertThat(artists.get(index++).getTitle(), is(equalTo("The:AAA")));
        assertThat(artists.get(index++).getTitle(), is(equalTo("Thear")));
        assertThat(artists.get(index).getTitle(), is(equalTo("The ")));

        assertThat(sectionIndices.size(), is(3));
        index = 0;
        assertThat(sectionIndices.get(index++).getIndex(), is(3));
        assertThat(sectionIndices.get(index++).getIndex(), is(8));
        assertThat(sectionIndices.get(index).getIndex(), is(9));

        index = 0;
        assertThat(sectionIndices.get(index++).getSection(), is(equalTo("A")));
        assertThat(sectionIndices.get(index++).getSection(), is(equalTo("I")));
        assertThat(sectionIndices.get(index).getSection(), is(equalTo("T")));

        CategoryKeywordSearchToken token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        List<CategoryListItem> searchResults = mContentManager.findCategoryKeywordSearchList(token, "A");

        index = 0;
        assertThat(searchResults.get(index++).getTitle(), is(equalTo("The  AAA")));
        assertThat(searchResults.get(index++).getTitle(), is(equalTo(" The AAA")));
        assertThat(searchResults.get(index++).getTitle(), is(equalTo("The AAA")));
        assertThat(searchResults.get(index++).getTitle(), is(equalTo("THE AAA")));
        assertThat(searchResults.get(index++).getTitle(), is(equalTo("the AAA")));
        assertThat(searchResults.get(index++).getTitle(), is(equalTo("AAA")));
        assertThat(searchResults.get(index++).getTitle(), is(equalTo("AAA The ")));
        assertThat(searchResults.get(index++).getTitle(), is(equalTo("isThe AAA")));
        assertThat(searchResults.get(index++).getTitle(), is(equalTo("The:AAA")));

        List<CategoryListItem> searchResults2 = mContentManager.findCategoryKeywordSearchList(token, "The");

        index = 0;
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("The  AAA")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo(" The AAA")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("The AAA")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("THE AAA")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("the AAA")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("AAA The ")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("isThe AAA")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("The")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("The The The ")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("The:AAA")));
        assertThat(searchResults2.get(index++).getTitle(), is(equalTo("Thear")));
        assertThat(searchResults2.get(index).getTitle(), is(equalTo("The ")));

        mContentManager.tearDownCategoryKeywordSearch(token);
    }


    /**
     * Artist先頭The無視試験.
     * 1. Artist名の先頭が"The "かつ同名のFileが50件以上あると51件目以降が別のIDとして登録される障害
     *
     * @throws Exception
     */
    @Test
    public void ignoreArtistBeginningThe_normal_002() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/IgnoreTheTest2.csv",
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

        mountUsb(rootPath, "UUID1");

        // Scan完了まで待機
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");

        int artistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artistNum, is(2));
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistNum);
        List<SectionIndex> sectionIndices = mContentManager.findCategoryListSectionIndexes(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artists.size(), is(artistNum));
        int index = 0;
        assertThat(artists.get(index++).getTitle(), is(equalTo("The Beatles")));
        assertThat(artists.get(index++).getTitle(), is(equalTo("Beatles")));
    }
}
