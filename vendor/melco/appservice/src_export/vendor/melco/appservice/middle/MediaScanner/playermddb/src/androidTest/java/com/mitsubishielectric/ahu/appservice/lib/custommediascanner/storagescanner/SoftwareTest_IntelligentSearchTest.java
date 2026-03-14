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
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.DiffScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileContent;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileKeywordSearchToken;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MetaDataContent;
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
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

@RunWith(AndroidJUnit4.class)
public class SoftwareTest_IntelligentSearchTest {
    private static final String TAG = SoftwareTest_IntelligentSearchTest.class.getSimpleName();

    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
    private ContentManagerImpl mContentManager;
    private StorageScannerImpl mStorageScanner;
    private StorageDeviceReceiverImpl mReceiver;

    private String mLogTag = "[SW_TEST][INTELLIGENT_SEARCH]";
    private Context mContext;
    private Locale mLocale;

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
        mContext = InstrumentationRegistry.getTargetContext();
        mLocale = new Locale("en", "US");
        ContentManagerTestUtil.setDatabaseFactory(mContentManager, mContext, mLocale);
        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, mContext, mLocale);

        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());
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
     * インテリジェントサーチ試験.
     * 1. CategoryListの全階層で検索候補文字取得できること.
     * 2. 数字・アルファベット、キリル文字の全文字が取得できること.
     * 3. 検索候補文字が大文字であること.
     *
     * @throws Exception
     */
    @Test
    public void ignoreArtistBeginningThe_normal_001() throws Exception {
        Log.i(mLogTag,"normal_001 start");

        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/IntelligentSearchTest1.csv",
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

        MddbModule.start(mContext, mLocale, Charset.defaultCharset());

        mountUsb(rootPath, "UUID1");

        mountCounter.await();

        // Scan完了まで待機
        folderFileContentAvailableWait.await();
        metaDataContentAvailableWait.await();
        //coverArtContentAvailableWait.await();
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");

        CategoryKeywordSearchToken token;
        Set<String> charSet;

        //token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        //charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        //assertCandidateCharacters(charSet);
        //mContentManager.tearDownCategoryKeywordSearch(token);

        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        int playlistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, playlistNum);
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, playlists.get(10).getId(), CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        int albumNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumNum);
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, albums.get(0).getId(), CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        int artistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistNum);
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, artists.get(0).getId(), CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        int genreNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, genreNum);
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, genres.get(0).getId(), CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        int albumNumInArtist = mContentManager.findCategoryListItemNum(volumeId, artists.get(0).getId(), CategoryKind.ALBUM);
        List<CategoryListItem> albumsInArtist = mContentManager.findCategoryListItems(volumeId, artists.get(0).getId(), CategoryKind.ALBUM, 1, albumNumInArtist);
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, albumsInArtist.get(0).getId(), CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        // 空文字の場合
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "");
        assertCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);
    }

    private void assertCandidateCharacters(Set<String> charSet) {
        assertThat(charSet.size(), is(68));
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        assertThat(charSet.contains("D"), is(true));
        assertThat(charSet.contains("E"), is(true));
        assertThat(charSet.contains("F"), is(true));
        assertThat(charSet.contains("G"), is(true));
        assertThat(charSet.contains("H"), is(true));
        assertThat(charSet.contains("I"), is(true));
        assertThat(charSet.contains("J"), is(true));
        assertThat(charSet.contains("K"), is(true));
        assertThat(charSet.contains("L"), is(true));
        assertThat(charSet.contains("M"), is(true));
        assertThat(charSet.contains("N"), is(true));
        assertThat(charSet.contains("O"), is(true));
        assertThat(charSet.contains("P"), is(true));
        assertThat(charSet.contains("Q"), is(true));
        assertThat(charSet.contains("R"), is(true));
        assertThat(charSet.contains("S"), is(true));
        assertThat(charSet.contains("T"), is(true));
        assertThat(charSet.contains("U"), is(true));
        assertThat(charSet.contains("V"), is(true));
        assertThat(charSet.contains("W"), is(true));
        assertThat(charSet.contains("X"), is(true));
        assertThat(charSet.contains("Y"), is(true));
        assertThat(charSet.contains("Z"), is(true));
        assertThat(charSet.contains("А"), is(true));
        assertThat(charSet.contains("Б"), is(true));
        assertThat(charSet.contains("В"), is(true));
        assertThat(charSet.contains("Г"), is(true));
        assertThat(charSet.contains("Д"), is(true));
        assertThat(charSet.contains("Е"), is(true));
        assertThat(charSet.contains("Ж"), is(true));
        assertThat(charSet.contains("З"), is(true));
        assertThat(charSet.contains("И"), is(true));
        assertThat(charSet.contains("Й"), is(true));
        assertThat(charSet.contains("К"), is(true));
        assertThat(charSet.contains("Л"), is(true));
        assertThat(charSet.contains("М"), is(true));
        assertThat(charSet.contains("Н"), is(true));
        assertThat(charSet.contains("О"), is(true));
        assertThat(charSet.contains("П"), is(true));
        assertThat(charSet.contains("Р"), is(true));
        assertThat(charSet.contains("С"), is(true));
        assertThat(charSet.contains("Т"), is(true));
        assertThat(charSet.contains("У"), is(true));
        assertThat(charSet.contains("Ф"), is(true));
        assertThat(charSet.contains("Х"), is(true));
        assertThat(charSet.contains("Ц"), is(true));
        assertThat(charSet.contains("Ч"), is(true));
        assertThat(charSet.contains("Ш"), is(true));
        assertThat(charSet.contains("Щ"), is(true));
        assertThat(charSet.contains("Ъ"), is(true));
        assertThat(charSet.contains("Ы"), is(true));
        assertThat(charSet.contains("Ь"), is(true));
        assertThat(charSet.contains("Э"), is(true));
        assertThat(charSet.contains("Ю"), is(true));
        assertThat(charSet.contains("Я"), is(true));
        assertThat(charSet.contains("0"), is(true));
        assertThat(charSet.contains("1"), is(true));
        assertThat(charSet.contains("2"), is(true));
        assertThat(charSet.contains("3"), is(true));
        assertThat(charSet.contains("4"), is(true));
        assertThat(charSet.contains("5"), is(true));
        assertThat(charSet.contains("6"), is(true));
        assertThat(charSet.contains("7"), is(true));
        assertThat(charSet.contains("8"), is(true));
        assertThat(charSet.contains("9"), is(true));
    }


    /**
     * インテリジェントサーチ試験.
     * 1. CategoryListの全階層で検索候補文字取得できること.
     * 2. 数字・アルファベット、キリル文字の全文字が取得できること.
     * 3. 検索候補文字が大文字であること.
     *
     * @throws Exception
     */
    @Test
    public void ignoreArtistBeginningThe_normal_002() throws Exception {
        Log.i(mLogTag,"normal_002 start");
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/IntelligentSearchTest2.csv",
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

        CategoryKeywordSearchToken token;
        Set<String> charSet;
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        long start = System.currentTimeMillis();
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "0");
        Log.d("TIMETEST", String.valueOf(System.currentTimeMillis() - start) + ", " + charSet);
        assertMaxContentsCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        FolderFileKeywordSearchToken folderFileKeywordSearchToken = mContentManager.setUpAllFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findAllFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "0");
        assertMaxFileContentsCandidateCharacters(charSet);
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        folderFileKeywordSearchToken = mContentManager.setUpFolderFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "0");
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);
        assertMaxFileContentsCandidateCharacters(charSet);

        // 空文字の場合
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "");
        assertMaxContentsCandidateCharacters(charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

        folderFileKeywordSearchToken = mContentManager.setUpFolderFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "");
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);
        assertMaxFileContentsCandidateCharactersForEmpty(charSet);
    }

    private void assertMaxContentsCandidateCharacters(Set<String> charSet) {
        assertThat(charSet.size(), is(16));
        assertThat(charSet.contains("0"), is(true));
        assertThat(charSet.contains("1"), is(true));
        assertThat(charSet.contains("2"), is(true));
        assertThat(charSet.contains("3"), is(true));
        assertThat(charSet.contains("4"), is(true));
        assertThat(charSet.contains("5"), is(true));
        assertThat(charSet.contains("6"), is(true));
        assertThat(charSet.contains("7"), is(true));
        assertThat(charSet.contains("8"), is(true));
        assertThat(charSet.contains("9"), is(true));
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        assertThat(charSet.contains("D"), is(true));
        assertThat(charSet.contains("E"), is(true));
        assertThat(charSet.contains("F"), is(true));
    }

    private void assertMaxFileContentsCandidateCharacters(Set<String> charSet) {
        assertThat(charSet.size(), is(17));
        assertThat(charSet.contains("."), is(true));
        assertThat(charSet.contains("0"), is(true));
        assertThat(charSet.contains("1"), is(true));
        assertThat(charSet.contains("2"), is(true));
        assertThat(charSet.contains("3"), is(true));
        assertThat(charSet.contains("4"), is(true));
        assertThat(charSet.contains("5"), is(true));
        assertThat(charSet.contains("6"), is(true));
        assertThat(charSet.contains("7"), is(true));
        assertThat(charSet.contains("8"), is(true));
        assertThat(charSet.contains("9"), is(true));
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        assertThat(charSet.contains("D"), is(true));
        assertThat(charSet.contains("E"), is(true));
        assertThat(charSet.contains("F"), is(true));
    }

    private void assertMaxFileContentsCandidateCharactersForEmpty(Set<String> charSet) {
        assertThat(charSet.size(), is(19));
        assertThat(charSet.contains("."), is(true));
        assertThat(charSet.contains("0"), is(true));
        assertThat(charSet.contains("1"), is(true));
        assertThat(charSet.contains("2"), is(true));
        assertThat(charSet.contains("3"), is(true));
        assertThat(charSet.contains("4"), is(true));
        assertThat(charSet.contains("5"), is(true));
        assertThat(charSet.contains("6"), is(true));
        assertThat(charSet.contains("7"), is(true));
        assertThat(charSet.contains("8"), is(true));
        assertThat(charSet.contains("9"), is(true));
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        assertThat(charSet.contains("D"), is(true));
        assertThat(charSet.contains("E"), is(true));
        assertThat(charSet.contains("F"), is(true));
        assertThat(charSet.contains("M"), is(true));
        assertThat(charSet.contains("P"), is(true));
    }

    /**
     * インテリジェントサーチ試験.
     * 1. CategoryListの全階層で検索候補文字取得できること.
     * 2. 数字・アルファベット、キリル文字の全文字が取得できること.
     * 3. 検索候補文字が大文字であること.
     *
     * @throws Exception
     */
    @Test
    public void ignoreArtistBeginningThe_normal_003() throws Exception {
        Log.i(mLogTag,"normal_003 start");
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/IntelligentSearchTest3.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");

        // Volume追加
        mContentManager.addVolume("UUID1", "VOLUME2", MediaKind.USB, rootPath.toString(), "", "");
        List<FolderFileContent> folderFileContents = new ArrayList<>();
        List<MetaDataContent> metaDataContents = new ArrayList<>();
        int folderFileId = 2;
        for (Pair<Path, MetaData> filePathWithMetaData : mediaFilePathsWithMetaData) {

            folderFileContents.add(new FolderFileContent(
                    FolderFileKind.FILE,
                    filePathWithMetaData.first.getFileName().toString(),
                    1234567,
                    100,
                    filePathWithMetaData.first.toAbsolutePath().toString().replace(rootPath.toString(), ""),
                    rootPath.toString()));

            metaDataContents.add(new MetaDataContent.Builder()
                    .folderFileListItemId(new FolderFileListItem.Id(folderFileId++))
                    .trackName(filePathWithMetaData.second.getTrackName())
                    .trackNumber(ScanUtility.convertTrackNumberToInt(filePathWithMetaData.second.getTrackNumber()))
                    .albumName(filePathWithMetaData.second.getAlbumName())
                    .artistName(filePathWithMetaData.second.getArtistName())
                    .genreName(filePathWithMetaData.second.getGenreName())
                    .albumArtistName("")
                    .diffScanStatus(DiffScanStatus.NEW)
                    .build()
            );
        }
        // FolderFileScan開始
        mContentManager.updateScanStatus("UUID1", ScanStatus.FOLDEFFILE);

        mContentManager.addFolderFileContents("UUID1", folderFileContents, false);

        // MetaDataScan開始
        mContentManager.updateScanStatus("UUID", ScanStatus.METADATA);

        mContentManager.addMetaDataContents("UUID1", metaDataContents);

        // CoverArtScan開始
        mContentManager.updateScanStatus("UUID1", ScanStatus.COVERART);

        // Scan完了
        mContentManager.updateScanStatus("UUID1", ScanStatus.COMPLETE);

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");

        CategoryKeywordSearchToken token;
        Set<String> charSet;
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        long start = System.currentTimeMillis();
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "ÀÁÂÃÄÅÆàáâãäåæÌÍÎÏìíîïÓÔÖÕØòóôöõøÙÚÛÜùúûüÇçßÝýÑñ");
        assertNormalizationCandidateCharacters(charSet);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "AAAAAAAaaaaaaaIIIIiiiiOOOOOooooooUUUUuuuuCcssYyNn");
        assertNormalizationCandidateCharacters(charSet);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "");
        assertNormalizationCandidateCharactersForEmpty(charSet);

        Log.d("TIMETEST", String.valueOf(System.currentTimeMillis() - start) + ", " + charSet);
        mContentManager.tearDownCategoryKeywordSearch(token);

    }

    private void assertNormalizationCandidateCharacters(Set<String> charSet) {
        assertThat(charSet.size(), is(8));
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("I"), is(true));
        assertThat(charSet.contains("O"), is(true));
        assertThat(charSet.contains("U"), is(true));
        assertThat(charSet.contains("S"), is(true));
        assertThat(charSet.contains("Y"), is(true));
        //assertThat(charSet.contains("N"), is(true));
        assertThat(charSet.contains("Ñ"), is(true));
        assertThat(charSet.contains("C"), is(true));
    }

    private void assertNormalizationCandidateCharactersForEmpty(Set<String> charSet) {
        assertThat(charSet.size(), is(8));
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("I"), is(true));
        assertThat(charSet.contains("O"), is(true));
        assertThat(charSet.contains("U"), is(true));
        assertThat(charSet.contains("S"), is(true));
        assertThat(charSet.contains("Y"), is(true));
        assertThat(charSet.contains("N"), is(true));
        assertThat(charSet.contains("C"), is(true));
    }

    /**
     * インテリジェントサーチ試験.
     * 1. CategoryListの全階層で検索候補文字取得できること.
     * 2. 数字・アルファベット、キリル文字の全文字が取得できること.
     * 3. 検索候補文字が大文字であること.
     *
     * @throws Exception
     */
    @Test
    public void ignoreArtistBeginningThe_normal_004() throws Exception {
        Log.i(mLogTag,"normal_004 start");
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/IntelligentSearchTest4.csv",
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
        CountDownLatch scanCompleteWait = new CountDownLatch(7);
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

        mountUsb(Paths.get(rootPath.toString(), "UUID1"), "UUID1");
        mountUsb(Paths.get(rootPath.toString(), "UUID2"), "UUID2");
        mountUsb(Paths.get(rootPath.toString(), "UUID3"), "UUID3");
        mountUsb(Paths.get(rootPath.toString(), "UUID4"), "UUID4");
        mountUsb(Paths.get(rootPath.toString(), "UUID5"), "UUID5");
        mountUsb(Paths.get(rootPath.toString(), "UUID6"), "UUID6");
        mountUsb(Paths.get(rootPath.toString(), "UUID7"), "UUID7");

        // Scan完了まで待機
        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        CategoryKeywordSearchToken token;
        Set<String> charSet;
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "A");
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        mContentManager.tearDownCategoryKeywordSearch(token);

        FolderFileKeywordSearchToken folderFileKeywordSearchToken = mContentManager.setUpAllFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "a");
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "A");
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        volumeId = newStorageVolumeInfoId("UUID2");
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "a");
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        mContentManager.tearDownCategoryKeywordSearch(token);

        folderFileKeywordSearchToken = mContentManager.setUpAllFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findAllFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "a");
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        volumeId = newStorageVolumeInfoId("UUID3");
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        assertThat(charSet.contains("A"), is(true));
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        assertThat(charSet.size(), is(0));
        mContentManager.tearDownCategoryKeywordSearch(token);

        folderFileKeywordSearchToken = mContentManager.setUpAllFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findAllFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.mp3");
        assertThat(charSet.size(), is(0));
        charSet = mContentManager.findAllFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.mp");
        assertThat(charSet.contains("3"), is(true));
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        volumeId = newStorageVolumeInfoId("UUID1");
        folderFileKeywordSearchToken = mContentManager.setUpFolderFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "a");
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "A");
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        volumeId = newStorageVolumeInfoId("UUID2");
        folderFileKeywordSearchToken = mContentManager.setUpFolderFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "a");
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        volumeId = newStorageVolumeInfoId("UUID7");
        folderFileKeywordSearchToken = mContentManager.setUpFolderFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        assertThat(charSet.contains("."), is(true));
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        assertThat(charSet.contains("A"), is(true));
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        // 空文字の場合
        volumeId = newStorageVolumeInfoId("UUID1");
        folderFileKeywordSearchToken = mContentManager.setUpFolderFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "");
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        volumeId = newStorageVolumeInfoId("UUID2");
        folderFileKeywordSearchToken = mContentManager.setUpFolderFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findFolderFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "");
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        folderFileKeywordSearchToken = mContentManager.setUpAllFileKeywordSearch(
                volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        charSet = mContentManager.findAllFileKeywordSearchCharacterCandidates(folderFileKeywordSearchToken, "");
        assertThat(charSet.contains("A"), is(true));
        assertThat(charSet.contains("B"), is(true));
        assertThat(charSet.contains("C"), is(true));
        mContentManager.tearDownFolderFileKeywordSearch(folderFileKeywordSearchToken);

        volumeId = newStorageVolumeInfoId("UUID3");
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "");
        assertThat(charSet.contains("A"), is(true));
        mContentManager.tearDownCategoryKeywordSearch(token);

        // 空文字の場合(境界値チェック)
        volumeId = newStorageVolumeInfoId("UUID4");
        token = mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        charSet = mContentManager.findCategoryKeywordSearchCharacterCandidates(token, "");
        assertThat(charSet.contains(" "), is(true));    // ラテン文字(u0020)
        assertThat(charSet.contains("~"), is(true));    // ラテン文字(u007F)
        assertThat(charSet.contains("Ͽ"), is(false));   // ギリシア文字及びコプト文字(u03FF)
        assertThat(charSet.contains("Е"), is(true));    // キリル文字(u0415) ･･･u400の大文字
        assertThat(charSet.contains("Ӿ"), is(true));    // キリル文字(u04FE) ･･･u4FFの大文字
        assertThat(charSet.contains("Ԁ"), is(false));   // キリル文字補助(0x0500)

        mContentManager.tearDownCategoryKeywordSearch(token);
    }
}
