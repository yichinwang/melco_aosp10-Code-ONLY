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

public class SoftwareKeywordSearchTestForChina {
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

    public SoftwareKeywordSearchTestForChina() {
        mKeywordSearchTestUtil = new KeywordSearchTestUtil();
    }

    private static StorageVolumeInfo.Id newStorageVolumeInfoId(String uuid) {
        return ContentManagerTestUtil.newStorageVolumeInfoId(uuid);
    }

    @Before
    public void setUp() {
        MddbModule.stop();

        Destination.setChina(true);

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
        Destination.setChina(false);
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
    private void prepareKeywordSearchTestDataForChina() throws Exception {
        prepareTestData("Content/KeywordSearchTestForChina.csv");
    }

    private void prepareKeywordSearchTestDataForChinaSort() throws Exception {
        prepareTestData("Content/KeywordSearchTestForChinaPinYinSort.csv");
    }

    private void prepareKeywordSearchTestMaxDataForChina() throws Exception {
        prepareTestData("Content/KeywordSearchTest_MaxDataForChina.csv");
    }

    ///////////////////////////////////
    /// フォルダファイルキーワード検索
    ///////////////////////////////////

    // ルート指定-完全一致
    @Test
    public void findFolderFileKeywordSearchListTestForChina_ExactMatchAtRoot() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "安静");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("安静.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-サブフォルダも含む全ファイル探査
    @Test
    public void findFolderFileKeywordSearchListTestForChina_AllFileSearch_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChinaSort();

        // テスト実行
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, 100);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(lists);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3",
                "a.mp3", "b.mp3",
                "F安心.mp3", "File1-1-1.mp3",
                "File1-2-1.mp3", "xfile1-2-2.mp3", "xfile1-2-3.mp3",
                "File2-0-1.mp3", "看看File2-0-2.mp3",
                "fxle2-1-1.mp3", "Fxle2-1-2.mp3",
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3",
                "f四一一.mp3",
                "F看看.mp3",
                "F安楽.mp3", "四一二.mp3",
                "五一二.mp3", "五一三.mp3", "五一一.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-サブフォルダも含むキーワード検索探査
    @Test
    public void findFolderFileKeywordSearchListTestForChina_AllFileSearch_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChinaSort();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3",
                "a.mp3", "b.mp3",
                "F安心.mp3", "File1-1-1.mp3",
                "File1-2-1.mp3", "xfile1-2-2.mp3", "xfile1-2-3.mp3",
                "File2-0-1.mp3", "看看File2-0-2.mp3",
                "fxle2-1-1.mp3", "Fxle2-1-2.mp3",
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3",
                "f四一一.mp3",
                "F看看.mp3",
                "F安楽.mp3", "四一二.mp3",
                "五一二.mp3", "五一三.mp3", "五一一.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-部分一致 アルファベット以外の一字
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtRoot_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "安");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("安abc.mp3","安静.mp3","安楽.mp3","安楽feat老婶.mp3","安楽remix.mp3","安心.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-部分一致 アルファベット一字
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtRoot_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "a");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("安abc.mp3","安静.mp3","安楽.mp3","安楽feat老婶.mp3","安楽remix.mp3","安心.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-部分一致 アルファベット以外を含む二字
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtRoot_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "安a");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("安abc.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-部分一致 PinYin検索
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtRoot_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "aj");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("安静.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-部分一致 PINYINの頭文字 Hitなし
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtRoot_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "ja");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(Collections.<String>emptyList())));
    }

    // 第1階層指定(Folder1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTestForChina_ExactMatchAtFolder1_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder1Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "干旱天气.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("干旱天气.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder1)-部分一致 アルファベット一字
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtFolder1_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder1Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("Folder1-1","Folder1-2"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(新文件夹一)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTestForChina_ExactMatchAtFolder2_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "新资料夹","新文件夹一");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "銰捎.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("銰捎.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(新文件夹一)-部分一致 アルファベット以外の一字
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtFolder2_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "新资料夹","新文件夹二");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "哀");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("嗳　哀　韶.mp3","哀柖.mp3","哀韶.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(新文件夹一)-部分一致 アルファベット一字
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtFolder2_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "新资料夹","新文件夹二");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "a");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("嗳　哀　韶.mp3", "嗳　干 呑.mp3", "哀柖.mp3","哀韶.mp3","嗳捎.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(新资料夹)-サブフォルダも含む-部分一致 PinYin検索
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtAllSubFolder1_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "新资料夹");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "as");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("哀捎.mp3", "捱蕱.mp3", "哀柖.mp3", "哀韶.mp3", "嗳捎.mp3", "銰捎.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(新资料夹)-サブフォルダも含む-部分一致 漢字検索
    @Test
    public void findFolderFileKeywordSearchListTestForChina_PartialMatchAtAllSubFolder1_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderId = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "新资料夹");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "捎");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("哀捎.mp3", "嗳捎.mp3","銰捎.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 連続実行
    @Test
    public void findFolderFileKeywordSearchListTestForChina_Continuous_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token, "F");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token, "夹");
        List<FolderFileListItem> items3 = mContentManager.findFolderFileKeywordSearchList(token, "a");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles1 = mKeywordSearchTestUtil.createFolderFileTitles(items1);
        List<String> matcherTitles1 = new ArrayList<>(Arrays.asList("Folder1","安楽feat老婶.mp3","file1.mp3","file2.mp3", "file3.mp3"));
        assertThat(actualTitles1, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles1)));

        List<String> actualTitles2 = mKeywordSearchTestUtil.createFolderFileTitles(items2);
        List<String> matcherTitles2 = new ArrayList<>(Arrays.asList("新资料夹", "资料夹二"));
        assertThat(actualTitles2, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles2)));

        List<String> actualTitles3 = mKeywordSearchTestUtil.createFolderFileTitles(items3);
        List<String> matcherTitles3 = new ArrayList<>(Arrays.asList("安abc.mp3","安静.mp3","安楽.mp3","安楽feat老婶.mp3","安楽remix.mp3","安心.mp3"));
        assertThat(actualTitles3, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles3)));
    }

    // 最大リスト件数
    @Test
    public void findFolderFileKeywordSearchListTestForChina_MaxTest_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestMaxDataForChina();
        FolderFileListItem.Id folder32Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "新资料夹", "最喜欢的");
        mKeywordSearchTestUtil.addMaxFolderFileContents31(mContentManager, DEFAULT_VOLUME_ID, DEFAULT_VOLUME_PATH);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder32Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "音乐档案");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        assertThat(items.size(), CoreMatchers.is(CoreMatchers.equalTo(100)));
    }

    // FolderFileスキャン中
    @Test(expected=NullPointerException.class)
    public void findFolderFileKeywordSearchListTestForChina_ScanProgress_001() throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTestForChina.csv", rootPath);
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
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "看看.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        assertThat(items, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    // スキャン完了
    @Test
    public void findFolderFileKeywordSearchListTestForChina_ScanProgress_002() throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTestForChina.csv", rootPath);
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
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "看看.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("看看.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 指定トークン削除
    @Test
    public void findFolderFileKeywordSearchListTestForChina_DeleteData_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "新资料夹");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "看看.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "哀捎.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
        List<String> actualTitles2 = mKeywordSearchTestUtil.createFolderFileTitles(items2);
        List<String> matcherTitles2 = new ArrayList<>(Collections.singletonList("哀捎.mp3"));
        assertThat(actualTitles2, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles2)));
    }

    // 指定Volume削除
    @Test
    public void findFolderFileKeywordSearchListTestForChina_DeleteData_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "新资料夹");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        mContentManager.removeVolume(mActualUUID);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "看看.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "哀捎.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
        assertThat(items2, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    // システムリセット
    // 要メンテ @Test
    public void findFolderFileKeywordSearchListTestForChina_DeleteData_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        FolderFileListItem.Id folderId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "新资料夹");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        mContentManager.systemReset();
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "看看.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "哀捎.mp3");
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
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "播放清单一");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("播放清单一")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }

    // プレイリスト検索 PinYin
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "bf");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("播放清单二")));
        assertThat(items.get(1).getTitle(), is(equalTo("播放清单一")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids1)));
        assertThat(items.get(1).getId().getIds(), is(equalTo(ids2)));

        assertThat(items.size(),is(equalTo(2)));
    }

    // アーティスト検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "艺人一");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

		// 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("艺人一")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
        
        assertThat(items.size(),is(equalTo(3)));
    }

    // アーティスト検索 PinYin
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "y");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(6L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(7L, 0L, 0L, 0L));
        List<Long> ids3 = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));
        List<Long> ids4 = new ArrayList<>(Arrays.asList(3L, 0L, 0L, 0L));
        List<Long> ids5 = new ArrayList<>(Arrays.asList(4L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("艺人二")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("艺人三")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));
        assertThat(items.get(2).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("艺人一")));
        assertThat(items.get(2).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids3)));
        assertThat(items.get(3).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("The 艺人一")));
        assertThat(items.get(3).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids4)));
        assertThat(items.get(4).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("the 艺人一")));
        assertThat(items.get(4).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids5)));

        assertThat(items.size(),is(equalTo(5)));
    }

    // アーティスト検索 「The」で始まるアーティスト
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "The");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(5L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(3L, 0L, 0L, 0L));
        List<Long> ids3 = new ArrayList<>(Arrays.asList(4L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("theater")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("The 艺人一")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));
        assertThat(items.get(2).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("the 艺人一")));
        assertThat(items.get(2).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids3)));

        assertThat(items.size(),is(equalTo(3)));
    }

    // アルバム検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "音乐专辑二");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(5L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(2).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑二")));
        assertThat(items.get(2).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
        assertThat(items.size(),is(equalTo(5)));
    }

    // アルバム検索 PinYin
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_007() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ylz");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(3L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(4L, 0L, 0L, 0L));
        List<Long> ids3 = new ArrayList<>(Arrays.asList(5L, 0L, 0L, 0L));
        List<Long> ids4 = new ArrayList<>(Arrays.asList(6L, 0L, 0L, 0L));
        List<Long> ids5 = new ArrayList<>(Arrays.asList(7L, 0L, 0L, 0L));
        List<Long> ids6 = new ArrayList<>(Arrays.asList(8L, 0L, 0L, 0L));
        List<Long> ids7 = new ArrayList<>(Arrays.asList(12L, 0L, 0L, 0L));
        List<Long> ids8 = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑二")));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑二")));
        assertThat(items.get(2).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑二")));
        assertThat(items.get(3).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑二")));
        assertThat(items.get(4).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑二")));
        assertThat(items.get(5).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑三")));
        assertThat(items.get(6).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑三")));
        assertThat(items.get(7).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑一")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));
        assertThat(items.get(2).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids3)));
        assertThat(items.get(3).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids4)));
        assertThat(items.get(4).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids5)));
        assertThat(items.get(5).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids6)));
        assertThat(items.get(6).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids7)));
        assertThat(items.get(7).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids8)));
    }

    // アーティストアルバム検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_008() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ARTIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "音乐专辑二");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 3L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("音乐专辑二")));
        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("/data/user/0/com.mitsubishielectric.ahu.appservice.lib.custommediascanner.test/files/AlbumCoverArt/" + mActualUUID + "/00000003.jpg")));
        }
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
 
        assertThat(items.size(),is(equalTo(1)));
    }

    // ジャンル検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_011() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "类型二");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("类型二")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
 
        assertThat(items.size(),is(equalTo(1)));
    }

    // ジャンル検索 PinYin
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_012() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "lx");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(3L, 0L, 0L, 0L));
        List<Long> ids3 = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("类型二")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("类型三")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));
        assertThat(items.get(2).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("类型一")));
        assertThat(items.get(2).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids3)));
        assertThat(items.size(),is(equalTo(3)));
    }

    // トラック検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_013() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "侃 磌 蜫");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(19L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("侃 磌 蜫")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
 
        assertThat(items.size(),is(equalTo(1)));
    }

    // トラック検索 PinYin
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_014() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "as");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids1 = new ArrayList<>(Arrays.asList(20L, 0L, 0L, 0L));
        List<Long> ids2 = new ArrayList<>(Arrays.asList(26L, 0L, 0L, 0L));
        List<Long> ids3 = new ArrayList<>(Arrays.asList(27L, 0L, 0L, 0L));
        List<Long> ids4 = new ArrayList<>(Arrays.asList(25L, 0L, 0L, 0L));
        List<Long> ids5 = new ArrayList<>(Arrays.asList(21L, 0L, 0L, 0L));
        List<Long> ids6 = new ArrayList<>(Arrays.asList(22L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("哀捎")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids1)));
        assertThat(items.get(1).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("哀柖")));
        assertThat(items.get(1).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids2)));
        assertThat(items.get(2).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("哀韶")));
        assertThat(items.get(2).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids3)));
        assertThat(items.get(3).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("嗳捎")));
        assertThat(items.get(3).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids4)));
        assertThat(items.get(4).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("捱蕱")));
        assertThat(items.get(4).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids5)));
        assertThat(items.get(5).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("銰捎")));
        assertThat(items.get(5).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids6)));

        assertThat(items.size(),is(equalTo(6)));
    }

    // プレイリストのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_015() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.PLAYLIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "銰捎");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 22L, 2L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("銰捎")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
 
        assertThat(items.size(),is(equalTo(1)));
    }

    // アーティストのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_016() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(6, CategoryKind.ARTIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "捱蕱");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(6L, 21L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("捱蕱")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }

    // アルバムのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_017() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(1, CategoryKind.ALBUM);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "安静");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 5L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("安静")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
 
        assertThat(items.size(),is(equalTo(1)));
    }

    // アルバムのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_018() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ARTIST, 3, CategoryKind.ALBUM);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "f");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 3L, 11L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("file1")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
 
        assertThat(items.size(),is(equalTo(1)));    }
    // ジャンルのトラック検索
    @Test
    public void findCategoryKeywordSearchListTestForChina_CategoryTest_019() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.GENRE);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "看天");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 15L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("看天")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));

        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-漢字
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_Kan_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "寒呑");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("寒呑")));
        
        assertThat(items.size(),is(equalTo(1)));
    }
    // リスト取得-サーチ条件-ローマ字
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_Roman_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "feat");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("安楽feat老婶")));

        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-漢字・ローマ字混在
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_Kan_Roman_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "楽r");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("安楽remix")));

        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-スペース(半角)を含む
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_space_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "侃 磌 蜫");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("侃 磌 蜫")));

        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-スペース(全角)を含む
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_space_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "嗳　哀　韶");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("嗳　哀　韶")));

        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-スペース(全角/半角混在)を含む
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_space_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "嗳　干 呑");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("嗳　干 呑")));

        assertThat(items.size(),is(equalTo(1)));
    }

    // リスト取得-サーチ条件-連続スペースを含む
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_space_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "昆  莦");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("昆  莦")));

        assertThat(items.size(),is(equalTo(1)));
    }


    // リスト取得-サーチ条件-半角スペース
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_space_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, " ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("嗳　干 呑")));

        assertThat(items.size(),is(equalTo(3)));
    }

    // リスト取得-サーチ条件-全角スペース
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_space_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "　");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("嗳　哀　韶")));

        assertThat(items.size(),is(equalTo(2)));
    }

    // <不一致>リスト取得-サーチ条件-スペース(半角)を含む
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_space_007() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "嗳 哀 韶");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // <不一致>リスト取得-サーチ条件-スペース(全角)を含む
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_space_008() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "昆　　莦");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // <不一致>リスト取得-サーチ条件-スペース(全角/半角混在)を含む
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_space_009() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "嗳 干　呑");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // 51文字指定(100Byteオーバー)
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_MaxWord_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );

        // 結果確認
        assertThat(actualNames, is(equalTo(Collections.<String>emptyList())));
    }

    // 51文字指定(100Byteオーバー)
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_MaxWord_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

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
    public void findCategoryKeywordSearchListTestForChina_SearchTest_MaxWord_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList(
                "音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音音"
        ));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 50文字指定
    @Test
    public void findCategoryKeywordSearchListTestForChina_SearchTest_MaxWord_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataForChina();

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
