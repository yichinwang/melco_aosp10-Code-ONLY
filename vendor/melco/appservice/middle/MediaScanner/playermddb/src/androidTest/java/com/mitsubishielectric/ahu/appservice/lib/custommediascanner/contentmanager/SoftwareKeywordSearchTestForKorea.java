/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.InstrumentationRegistry;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.CoverArtScanConfig;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImplTest;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.MediaCsvReader;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.MediaFactory;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.MetaData;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.StorageScannerImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.TestFileManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.Destination;

import org.hamcrest.CoreMatchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

public class SoftwareKeywordSearchTestForKorea {
    private static final String TAG = SoftwareKeywordSearchTest.class.getSimpleName();

    ////////////////////////////////////////
    // ★実機試験時に、UUIDを設定すること
    // （未設定の場合はエミュレータで動作）
    ////////////////////////////////////////
    private boolean isActualTest = false;
    private String mActualUUID = "CA86-312A";

    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
    private ContentManagerImpl mContentManager;
    private StorageDeviceReceiverImpl mReceiver;
    private StorageVolumeInfo.Id mStorageVolumeId;
    private StorageVolumeInfo.Id mStorageVolumeId2;
    private final CategoryListItem.Id mCategoryListItemId = ContentManager.CATEGORYLIST_ROOT_ID;
    private final KeywordSearchTestUtil mKeywordSearchTestUtil;
    private final String DEFAULT_VOLUME_ID = "VOLUME1";
    private final String DEFAULT_VOLUME_NAME = "volume1";
    private final String DEFAULT_VOLUME_PATH = "/Storage/Volume1";
    private Context mContext;
    private Locale mLocale;

    private CountDownLatch mMountCounter;
    private CountDownLatch mUnmountCounter;
    private CountDownLatch mInitContentCounter;
    private CountDownLatch mFolderFileScanWait;
    private CountDownLatch mFolderFileContentAvailableWait;
    private CountDownLatch mFolderFileContentWait;
    private CountDownLatch mMetaDataScanWait;
    private CountDownLatch mMetaDataContentAvailableWait;
    private CountDownLatch mMetaDataContentWait;
    private CountDownLatch mCoverArtScanWait;
    private CountDownLatch mCoverArtContentAvailableWait;
    private CountDownLatch mCoverArtContentWait;
    private CountDownLatch mScanCompleteWait;

    public SoftwareKeywordSearchTestForKorea() {
        mKeywordSearchTestUtil = new KeywordSearchTestUtil();
    }

    private static StorageVolumeInfo.Id newStorageVolumeInfoId(String uuid) {
        return ContentManagerTestUtil.newStorageVolumeInfoId(uuid);
    }

    @Before
    public void setUp() {
        MddbModule.stop();

        Destination.setKorea(true);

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
        if (!isActualTest) {
            StorageDeviceReceiverImplTest.setUsbMountPath(mReceiver, mMountPathBase);
        }

        // インメモリDBに変更する
        mContext = InstrumentationRegistry.getTargetContext();
        mLocale = new Locale("en", "US");
        if (!isActualTest) {
            ContentManagerTestUtil.setDatabaseFactory(mContentManager, mContext, mLocale);
            ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, mContext, mLocale);
        } else {
            // データベースリセット
            File databaseFile = mContext.getDatabasePath(
                    "MEDIA_CONTENT_DB_" + mActualUUID);
            SQLiteDatabase.deleteDatabase(databaseFile);
        }
    }

    @After
    public void tearDown() {
        Destination.setKorea(false);
        MddbModule.stop();
    }

    private void mountUsb(Path mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, mountPath.toString(), uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    // CSVファイル読み込み
    private void readCSV(String fileName, Path path) throws Exception {

        // Csvファイル読み込み
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(
                InstrumentationRegistry.getTargetContext(),
                fileName,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);
        MediaFactory.createFolderFiles(
                path,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );
    }

    // スキャン待ち開始
    private void subscriberStart() throws Exception {

        mMountCounter = new CountDownLatch(1);
        mUnmountCounter = new CountDownLatch(1);
        mInitContentCounter = new CountDownLatch(3);
        mFolderFileScanWait = new CountDownLatch(1);
        mFolderFileContentAvailableWait = new CountDownLatch(1);
        mFolderFileContentWait = new CountDownLatch(1);
        mMetaDataScanWait = new CountDownLatch(1);
        mMetaDataContentAvailableWait = new CountDownLatch(1);
        mMetaDataContentWait = new CountDownLatch(1);
        mCoverArtScanWait = new CountDownLatch(1);
        mCoverArtContentAvailableWait = new CountDownLatch(1);
        mCoverArtContentWait = new CountDownLatch(1);
        mScanCompleteWait = new CountDownLatch(1);
        new SubscriberTestUtil()
                .mountWait(mMountCounter)
                .unmountWait(mUnmountCounter)
                .initContentWait(mInitContentCounter)
                .folderFileScanWait(mFolderFileScanWait)
                .folderFileContentAvailableWait(mFolderFileContentAvailableWait)
                .folderFileContentAllWait(mFolderFileContentWait)
                .metaDataScanWait(mMetaDataScanWait)
                .metaDataContentAvailableWait(mMetaDataContentAvailableWait)
                .metaDataContentWait(mMetaDataContentWait)
                .coverArtScanWait(mCoverArtScanWait)
                .coverArtContentAvailableWait(mCoverArtContentAvailableWait)
                .coverArtContentWait(mCoverArtContentWait)
                .scanCompleteWait(mScanCompleteWait)
                .subscribe(mContentManager);
    }

    // 試験データ準備
    private void prepareTestData(String fileName) throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV(fileName, rootPath);
        }

        // スキャン待ち
        subscriberStart();
        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());

        if (!isActualTest) {
            // エミュレータの場合はマウントコマンド実行
            mountUsb(rootPath, mActualUUID);
        }

        // マウント通知まで待機
        mMountCounter.await();

        // スキャン完了まで待機
        mFolderFileContentAvailableWait.await();
        mMetaDataContentAvailableWait.await();
        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            mCoverArtContentAvailableWait.await();
        }
        mScanCompleteWait.await();

        mStorageVolumeId = newStorageVolumeInfoId(mActualUUID);
    }

    // 指定フォルダ内のフォルダ検索
    private FolderFileListItem.Id findFolderFileIdInFolder( FolderFileListItem.Id id, String folder1 ) throws Exception {
        int itemNum = mContentManager.findFolderFileListItemNum(mStorageVolumeId, id);
        List<FolderFileListItem> items = mContentManager.findFolderFileListItems(mStorageVolumeId, id, 1, itemNum);
        for (FolderFileListItem item : items) {
            if ( folder1.equals(item.getTitle()) )
            {
                return item.getFolderFileListItemId();
            }
        }
        return null;
    }

    // 第2階層の指定フォルダ内のフォルダ検索
    private FolderFileListItem.Id findFolderFileIdInFolder( FolderFileListItem.Id id, String folder1, String folder2 ) throws Exception {
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(id, folder1);
        if (null == folder1Id) {
            return null;
        }
        return findFolderFileIdInFolder(folder1Id, folder2);
    }

    //====================================================================================================
    // KeywordSearchのソフトウェア統合試験
    //====================================================================================================
    // 試験データ準備
    private void prepareKeywordSearchTestDataForKorea() throws Exception {
        prepareTestData("Content/KeywordSearchTestForKorea.csv");
    }

    private void prepareKeywordSearchTestDataForKoreaSort() throws Exception{
        prepareTestData("Content/KeywordSearchTestForKoreaSort.csv");
    }

    private void prepareKeywordSearchTestMaxDataForKorea() throws Exception {
        prepareTestData("Content/KeywordSearchTest_MaxDataForKorea.csv");
    }

    ///////////////////////////////////
    /// フォルダファイルキーワード検索
    ///////////////////////////////////

    // ルート指定-完全一致
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ExactMatchAtRoot() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "가냐.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("가냐.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-001
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㄱ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("가냐.mp3", "냐교.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-002
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㄴ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("가냐.mp3", "냐교.mp3", "따뜻합니까.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-003
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㄷ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("폴더두", "폴더세", "폴더한", "더러.mp3", "더미.mp3", "더미feat정용화.mp3", "더미저루.mp3", "더버.mp3", "더뷰.mp3", "더뷰remix.mp3", "더쵸.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-004
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㄹ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("더러.mp3", "더미저루.mp3", "려며.mp3", "료무.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-005
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅁ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("더미.mp3", "더미feat정용화.mp3", "더미저루.mp3", "려며.mp3", "료무.mp3", "며벼.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-006
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅂ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("더버.mp3", "더뷰.mp3", "더뷰remix.mp3", "며벼.mp3", "부수.mp3", "서벼.mp3", "츄  벼.mp3", "츄 서 벼.mp3", "츄　서　벼.mp3", "츄 서　벼.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-007
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_007() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅅ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("폴더세", "부수.mp3", "서벼.mp3", "서유.mp3", "츄 서 벼.mp3", "츄　서　벼.mp3", "츄 서　벼.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-008
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_008() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅇ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("더미feat정용화.mp3", "서유.mp3", "으자.mp3", "후이.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }


    // ルート指定-ハングル子音一致-009
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_009() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅈ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("더미feat정용화.mp3", "더미저루.mp3", "으자.mp3", "죠차.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-010
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_010() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅊ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("더쵸.mp3", "죠차.mp3", "츄  벼.mp3", "츄 서 벼.mp3", "츄　서　벼.mp3", "츄 서　벼.mp3", "츄쿠.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-011
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_011() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅋ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("츄쿠.mp3", "키타.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-012
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_012() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅌ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("키타.mp3", "툐푸.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-013
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_013() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅍ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("폴더두", "폴더세", "폴더한", "툐푸.mp3", "퍼혀.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル子音一致-014
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ConsonantMatchAtRoot_014() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅎ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("폴더한", "더미feat정용화.mp3", "따뜻합니까.mp3", "퍼혀.mp3", "후이.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-サブフォルダも含む全ファイル探査
    @Test
    public void findFolderFileKeywordSearchListTestForKorea_AllFileSearch_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKoreaSort();

        // テスト実行
        // テスト実行
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, 100);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(lists);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3",
                "File1-1-1.mp3", "F安心.mp3",
                "File1-2-1.mp3", "xfile1-2-2.mp3", "xfile1-2-3.mp3",
                "File2-0-1.mp3", "서벼File2-0-2.mp3",
                "fxle2-1-1.mp3", "Fxle2-1-2.mp3",
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3",
                "F서벼.mp3",
                "f퍼혀.mp3",
                "f더미feat정용화.mp3", "f더뷰remix.mp3", "F며벼.mp3", "더미저루.mp3", "퍼혀.mp3"
        ));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-サブフォルダも含むキーワード検索探査
    @Test
    public void findFolderFileKeywordSearchListTestForKorea_AllFileSearch_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKoreaSort();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3",
                "File1-1-1.mp3", "F安心.mp3",
                "File1-2-1.mp3", "xfile1-2-2.mp3", "xfile1-2-3.mp3",
                "File2-0-1.mp3", "서벼File2-0-2.mp3",
                "fxle2-1-1.mp3", "Fxle2-1-2.mp3",
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3",
                "F서벼.mp3",
                "f퍼혀.mp3",
                "f더미feat정용화.mp3", "f더뷰remix.mp3", "F며벼.mp3", "더미저루.mp3", "퍼혀.mp3"
        ));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-ハングル部分一致
    @Test
    public void findCategoryListSectionIndexesTestForKorea_PartialMatchAtRoot_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "서");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("서벼.mp3", "서유.mp3", "츄 서 벼.mp3", "츄　서　벼.mp3", "츄 서　벼.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-部分一致＋子音一致
    @Test
    public void findCategoryListSectionIndexesTestForKorea_PartialMatchAtRoot_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "부ㅅ");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("부수.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(폴더두)-完全一致
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ExactMatchAtFolder1_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더두");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder1Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "파일두영일.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("파일두영일.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(폴더세)-完全一致　アルファベット(英字)
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ExactMatchAtFolder1_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더세");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File3-0-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File3-0-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(폴더두)-部分一致 一字
    @Test
    public void findCategoryListSectionIndexesTestForKorea_PartialMatchAtFolder1_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더두");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder1Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "파");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("파일두영두.mp3", "파일두영일.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(폴더세)-部分一致　アルファベット(英字)
    @Test
    public void findCategoryListSectionIndexesTestForKorea_PartialMatchAtFolder1_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더세");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File3-0-1.mp3","File3-0-2.mp3","File3-0-3.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(폴더두한)-完全一致
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ExactMatchAtFolder2_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더두","폴더두한");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "파일두일일.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("파일두일일.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder2-1)-部分一致
    @Test
    public void findCategoryListSectionIndexesTestForKorea_PartialMatchAtFolder2_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더두","Folder2-1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "파");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("파일두일두.mp3","파일두일세.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(폴더한두)-子音一致
    @Test
    public void findCategoryListSectionIndexesTestForKorea_PartialMatchAtFolder2_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더한","폴더한두");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ㅍ");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("파일한두두.mp3", "파일한두세.mp3", "파일한두한.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(新资料夹)-サブフォルダも含む-部分一致
    @Test
    public void findCategoryListSectionIndexesTestForKorea_PartialMatchAtAllSubFolder1_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더한");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "파ㅇ");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("파일한두두.mp3", "파일한두세.mp3", "파일한두한.mp3", "파일한한두.mp3", "파일한한한.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 連続実行
    @Test
    public void findCategoryListSectionIndexesTestForKorea_Continuous_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token, "ㄹ");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token, "ㅊ");
        List<FolderFileListItem> items3 = mContentManager.findFolderFileKeywordSearchList(token, "죠");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles1 = mKeywordSearchTestUtil.createFolderFileTitles(items1);
        List<String> matcherTitles1 = new ArrayList<>(Arrays.asList("더러.mp3", "더미저루.mp3", "려며.mp3", "료무.mp3"));
        assertThat(actualTitles1, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles1)));

        List<String> actualTitles2 = mKeywordSearchTestUtil.createFolderFileTitles(items2);
        List<String> matcherTitles2 = new ArrayList<>(Arrays.asList("더쵸.mp3", "죠차.mp3", "츄  벼.mp3", "츄 서 벼.mp3", "츄　서　벼.mp3", "츄 서　벼.mp3", "츄쿠.mp3"));
        assertThat(actualTitles2, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles2)));

        List<String> actualTitles3 = mKeywordSearchTestUtil.createFolderFileTitles(items3);
        List<String> matcherTitles3 = new ArrayList<>(Arrays.asList("죠차.mp3"));
        assertThat(actualTitles3, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles3)));
    }

    // 最大リスト件数
    @Test
    public void findCategoryListSectionIndexesTestForKorea_MaxTest_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestMaxDataForKorea();
        FolderFileListItem.Id folder32Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더한", "폴더한한");
        mKeywordSearchTestUtil.addMaxFolderFileContents31(mContentManager, DEFAULT_VOLUME_ID, DEFAULT_VOLUME_PATH);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder32Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "파일한");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        assertThat(items.size(), CoreMatchers.is(CoreMatchers.equalTo(100)));
    }

    // FolderFileスキャン中
    @Test(expected=NullPointerException.class)
    public void findCategoryListSectionIndexesTestForKorea_ScanProgress_001() throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTestForKorea.csv", rootPath);
        }

        // スキャン待ち
        subscriberStart();
        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());

        if (!isActualTest) {
            // エミュレータの場合はマウントコマンド実行
            mountUsb(rootPath, mActualUUID);
        }

        // FolderFileScan開始まで待機
        mFolderFileScanWait.await();

        mStorageVolumeId = newStorageVolumeInfoId(mActualUUID);

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "가냐.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        assertThat(items, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    // スキャン完了
    @Test
    public void findCategoryListSectionIndexesTestForKorea_ScanProgress_002() throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTestForKorea.csv", rootPath);
        }

        // スキャン待ち
        subscriberStart();
        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());

        if (!isActualTest) {
            // エミュレータの場合はマウントコマンド実行
            mountUsb(rootPath, mActualUUID);
        }

        // スキャン完了まで待機
        mFolderFileScanWait.await();
        mMetaDataScanWait.await();
        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            mCoverArtScanWait.await();
        }
        mScanCompleteWait.await();

        mStorageVolumeId = newStorageVolumeInfoId(mActualUUID);

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "가냐.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("가냐.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 指定トークン削除
    @Test
    public void findCategoryListSectionIndexesTestForKorea_DeleteData_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더두");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "부수.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "파일두영일.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
        List<String> actualTitles2 = mKeywordSearchTestUtil.createFolderFileTitles(items2);
        List<String> matcherTitles2 = new ArrayList<>(Collections.singletonList("파일두영일.mp3"));
        assertThat(actualTitles2, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles2)));
    }

    // 指定Volume削除
    @Test
    public void findCategoryListSectionIndexesTestForKorea_DeleteData_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더두");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        mContentManager.removeVolume(mActualUUID);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "부수.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "파일두영일.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
        assertThat(items2, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    // システムリセット
    // 要メンテ @Test
    public void findCategoryListSectionIndexesTestForKorea_DeleteData_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        FolderFileListItem.Id folderId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "폴더두");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        mContentManager.systemReset();
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "부수.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "파일두영일.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
        assertThat(items2, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    ///////////////////////////////////
    /// カテゴリキーワード検索
    ///////////////////////////////////

    // プレイリスト検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "재생목록한");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("재생목록한")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
        assertThat(items.size(),is(equalTo(1)));
    }

    // プレイリスト検索 子音検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ㅈ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("재생목록두")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), is(equalTo("재생목록한")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));

        assertThat(items.size(),is(equalTo(2)));
    }

    // アーティスト検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "김 재중");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("김 재중")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }

    // アーティスト検索　子音検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ㄱ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));
        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("김 재중")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("김재중")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));

        assertThat(items.size(),is(equalTo(2)));
    }

    // アーティスト検索 「The」で始まるアーティスト
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "The");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(8L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(6L, 0L, 0L, 0L));
        List<Long> ids3 = new ArrayList<>(Arrays.asList(7L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("theater")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("the 후후")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));
        assertThat(items.get(2).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("THE 후후")));
        assertThat(items.get(2).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids3)));

        assertThat(items.size(),is(equalTo(3)));
    }

    // アルバム検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "앨범두");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(3L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(4L, 0L, 0L, 0L));
        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("앨범두")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("앨범두")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));

        assertThat(items.size(),is(equalTo(2)));
    }

    // アルバム検索 子音検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_007() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "앨범ㅅ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(5L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(7L, 0L, 0L, 0L));
        List<Long> ids3 = new ArrayList<>(Arrays.asList(8L, 0L, 0L, 0L));
        List<Long> ids4 = new ArrayList<>(Arrays.asList(9L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("앨범세")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("앨범세")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));
        assertThat(items.get(2).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("앨범세")));
        assertThat(items.get(2).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids3)));
        assertThat(items.get(3).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("앨범세")));
        assertThat(items.get(3).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids4)));

        assertThat(items.size(),is(equalTo(4)));
    }

    // アーティストアルバム検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_008() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ARTIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "앨범두");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 4L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("앨범두")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }

    // ジャンル検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_009() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "유형두");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("유형두")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
        assertThat(items.size(),is(equalTo(1)));
    }

    // ジャンル検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_010() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "유ㅎ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(3L, 0L, 0L, 0L));
        List<Long> ids3 = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));
        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("유형두")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("유형세")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));
        assertThat(items.get(2).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("유형한")));
        assertThat(items.get(2).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids3)));

        assertThat(items.size(),is(equalTo(3)));
    }

    // トラック検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_011() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "파일한한");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(36L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(35L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("파일한한두")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("파일한한한")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));

        assertThat(items.size(),is(equalTo(2)));
    }

    // トラック検索 子音検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_012() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ㄴ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("가냐")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("냐교")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));

        assertThat(items.size(),is(equalTo(2)));
    }

    // プレイリストのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_013() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.PLAYLIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "파일두일세");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 44L, 2L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("파일두일세")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }

    // アーティストのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_014() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(1, CategoryKind.ARTIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "며벼");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 6L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("며벼")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }

    // アルバムのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_015() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(5, CategoryKind.ALBUM);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "더쵸");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(5L, 17L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("더쵸")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }

    // アーティストアルバムのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_016() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(1, CategoryKind.ARTIST, 1, CategoryKind.ALBUM);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "려며");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 1L, 4L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("려며")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }
    // ジャンルのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForKorea_CategoryTest_017() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.GENRE);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "츄쿠");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 12L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("츄쿠")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-漢字
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_Kan_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "漢字");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("漢字")));
        assertThat(items.size(),is(equalTo(1)));
    }
    // リスト取得-サーチ条件-ローマ字
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_Roman_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "feat");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("더미feat정용화")));
        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-漢字・ローマ字混在
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_Kan_Roman_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "뷰r");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("더뷰remix")));
        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-スペース(半角)を含む
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_space_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "츄 서 벼");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("츄 서 벼")));
        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-スペース(全角)を含む
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_space_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "츄　서　벼");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("츄　서　벼")));
        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-スペース(全角/半角混在)を含む
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_space_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "츄 서　벼");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("츄 서　벼")));
        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-連続スペースを含む
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_space_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "츄  벼");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("츄  벼")));
        assertThat(items.size(),is(equalTo(1)));
    }


    // リスト取得-サーチ条件-半角スペース
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_space_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, " ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("츄 서 벼")));
        assertThat(items.size(),is(equalTo(3)));
    }

    // リスト取得-サーチ条件-全角スペース
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_space_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "　");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("츄 서　벼")));
        assertThat(items.size(),is(equalTo(2)));
    }

    // <不一致>リスト取得-サーチ条件-スペース(半角)を含む
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_space_007() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "츄 뷰 벼");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // <不一致>リスト取得-サーチ条件-スペース(全角)を含む
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_space_008() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "츄　　벼");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // <不一致>リスト取得-サーチ条件-スペース(全角/半角混在)を含む
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_space_009() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "嗳　干 呑");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // 51文字指定(100Byteオーバー)
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_MaxWord_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // 50文字指定
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_MaxWord_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList(
                "가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가가"
        ));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 51文字指定(100Byteオーバー)
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_MaxWord_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );

        // 結果確認
        assertThat(actualNames, is(equalTo(Collections.<String>emptyList())));
    }

    // 50文字指定
    @Test
    public void findCategoryKeywordSearchListTestForKorea_SearchTest_MaxWord_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForKorea();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList(
                "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
        ));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
}
