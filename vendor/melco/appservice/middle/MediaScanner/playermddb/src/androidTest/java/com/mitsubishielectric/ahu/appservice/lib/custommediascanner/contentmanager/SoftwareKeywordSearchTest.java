/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.InstrumentationRegistry;
import android.util.Log;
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

import org.hamcrest.CoreMatchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

public class SoftwareKeywordSearchTest {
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

    public SoftwareKeywordSearchTest() {
        mKeywordSearchTestUtil = new KeywordSearchTestUtil();
    }

    private static StorageVolumeInfo.Id newStorageVolumeInfoId(String uuid) {
        return ContentManagerTestUtil.newStorageVolumeInfoId(uuid);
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
    private void prepareKeywordSearchTestData() throws Exception {
        prepareTestData("Content/KeywordSearchTest.csv");
    }

    private void prepareKeywordSearchTestDataSort() throws Exception {
        prepareTestData("Content/KeywordSearchTestSort.csv");
    }

    private void prepareKeywordSearchTestMaxData() throws Exception {
        prepareTestData("Content/KeywordSearchTest_MaxData.csv");
    }

    /////////////////////////////////////////////////////////////////
    // フォルダファイルリストのKeywordSearch-サブフォルダ含まない
    /////////////////////////////////////////////////////////////////
    // ルート指定-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Root_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File0-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File0-0-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Root_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        for ( FolderFileListItem item : items ) {
            Log.d(TAG,"[MF_DEBUG]" + "FolderID:" + item.getFolderFileListItemId() + ", " + "FolderTitle:" + item.getTitle());
        }

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("Folder1", "Folder2", "Folder3", "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder1_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder1Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "Folder1-1");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("Folder1-1"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder1_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder1Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("Folder1-1", "Folder1-2"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder2)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder2_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File2-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File2-0-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder2)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder2_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("Folder2-1", "File2-0-1.mp3", "File2-0-2.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }


    // 第1階層指定(Folder3)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder3_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder3Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder3");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder3Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File3-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File3-0-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder3)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder3_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder3Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder3");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder3Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "Folder3-1",
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3", "File3-0-4.mp3", "File3-0-5.mp3",
                "File3-0-6.mp3", "File3-0-7.mp3", "File3-0-8.mp3", "File3-0-9.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder11_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder11Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1", "Folder1-1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder11Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File1-1-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-1-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder11_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder11Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1", "Folder1-1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder11Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File1-1-1.mp3", "File1-1-2.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-2)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder12_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder12Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1", "Folder1-2");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder12Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File1-2-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-2-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-2)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder12_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder12Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1", "Folder1-2");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder12Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File1-2-1.mp3", "File1-2-2.mp3", "File1-2-3.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder2-1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder21_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder21Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2", "Folder2-1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder21Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File2-1-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File2-1-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder2-1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder21_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder21Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2", "Folder2-1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder21Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File2-1-1.mp3", "File2-1-2.mp3", "File2-1-3.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder3-1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder31_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder31Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder3", "Folder3-1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder31Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File3-1-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File3-1-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder3-1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder31_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder31Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder3", "Folder3-1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder31Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File3-1-1.mp3", "File3-1-10.mp3", "File3-1-11.mp3", "File3-1-12.mp3", "File3-1-13.mp3",
                "File3-1-2.mp3", "File3-1-3.mp3", "File3-1-4.mp3", "File3-1-5.mp3", "File3-1-6.mp3",
                "File3-1-7.mp3", "File3-1-8.mp3", "File3-1-9.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    ///////////////////////////////////////////////////////////
    // フォルダファイルリストのKeywordSearch-サブフォルダ含む
    ///////////////////////////////////////////////////////////
    // ルート指定-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Root_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File1-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-1-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Root_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File2");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File2-0-1.mp3", "File2-0-2.mp3",
                "File2-1-1.mp3", "File2-1-2.mp3", "File2-1-3.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder1_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folder1Id);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File1-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-1-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder1_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folder1Id);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File1-1-1.mp3", "File1-1-2.mp3",
                "File1-2-1.mp3", "File1-2-2.mp3", "File1-2-3.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder2)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder2_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folder2Id);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File2-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File2-1-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder2)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder2_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folder2Id);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File2-0-1.mp3", "File2-0-2.mp3",
                "File2-1-1.mp3", "File2-1-2.mp3", "File2-1-3.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }


    // 第1階層指定(Folder3)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder3_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder3Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder3");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folder3Id);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File3-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File3-1-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder3)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder3_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder3Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder3");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folder3Id);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File3-1");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File3-1-1.mp3", "File3-1-10.mp3", "File3-1-11.mp3", "File3-1-12.mp3", "File3-1-13.mp3",
                "File3-1-2.mp3", "File3-1-3.mp3", "File3-1-4.mp3", "File3-1-5.mp3", "File3-1-6.mp3",
                "File3-1-7.mp3", "File3-1-8.mp3", "File3-1-9.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder11_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder11Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1", "Folder1-1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folder11Id);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File1-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-1-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder11_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folder11Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1", "Folder1-1");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folder11Id);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File1-1-1.mp3", "File1-1-2.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-サブフォルダも含む全ファイル探査
    @Test
    public void findFolderFileKeywordSearchListTest_AllFileSearch_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataSort();

        // テスト実行
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, 100);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(lists);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3",
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3", "File3-0-4.mp3",
                "File1-2-1.mp3", "File1-2-2.mp3", "File1-2-3.mp3",
                "File1-1-1.mp3", "File1-1-2.mp3",
                "File2-0-1.mp3",
                "File2-1-1.mp3", "File2-1-2.mp3", "File2-1-3.mp3",
                "File3-1-1.mp3", "File3-1-2.mp3", "File3-1-3.mp3", "File3-1-4.mp3", "File3-1-5.mp3", "File3-1-6.mp3",
                "File4-0-5.mp3", "File4-0-6.mp3", "File4-0-7.mp3", "File4-0-8.mp3", "File4-0-9.mp3",
                "File4-1-10.mp3", "File4-1-11.mp3", "File4-1-12.mp3", "File4-1-13.mp3", "File4-1-7.mp3", "File4-1-8.mp3", "File4-1-9.mp3",
                "File5-0-2.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // ルート指定-サブフォルダも含むキーワード検索探査
    @Test
    public void findFolderFileKeywordSearchListTest_AllFileSearch_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestDataSort();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3",
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3", "File3-0-4.mp3",
                "File1-2-1.mp3", "File1-2-2.mp3", "File1-2-3.mp3",
                "File1-1-1.mp3", "File1-1-2.mp3",
                "File2-0-1.mp3",
                "File2-1-1.mp3", "File2-1-2.mp3", "File2-1-3.mp3",
                "File3-1-1.mp3", "File3-1-2.mp3", "File3-1-3.mp3", "File3-1-4.mp3", "File3-1-5.mp3", "File3-1-6.mp3",
                "File4-0-5.mp3", "File4-0-6.mp3", "File4-0-7.mp3", "File4-0-8.mp3", "File4-0-9.mp3",
                "File4-1-10.mp3", "File4-1-11.mp3", "File4-1-12.mp3", "File4-1-13.mp3", "File4-1-7.mp3", "File4-1-8.mp3", "File4-1-9.mp3",
                "File5-0-2.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    /////////////////////////
    // 連続実行
    /////////////////////////
    @Test
    public void findFolderFileKeywordSearchListTest_Continuous_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token, "F");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token, "Folder");
        List<FolderFileListItem> items3 = mContentManager.findFolderFileKeywordSearchList(token, "File");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles1 = mKeywordSearchTestUtil.createFolderFileTitles(items1);
        List<String> matcherTitles1 = new ArrayList<>(Arrays.asList(
                "Folder1", "Folder2", "Folder3",
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3"));
        assertThat(actualTitles1, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles1)));

        List<String> actualTitles2 = mKeywordSearchTestUtil.createFolderFileTitles(items2);
        List<String> matcherTitles2 = new ArrayList<>(Arrays.asList(
                "Folder1", "Folder2", "Folder3"));
        assertThat(actualTitles2, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles2)));

        List<String> actualTitles3 = mKeywordSearchTestUtil.createFolderFileTitles(items3);
        List<String> matcherTitles3 = new ArrayList<>(Arrays.asList(
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3"));
        assertThat(actualTitles3, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles3)));
    }

    /////////////////////////
    // 最大リスト件数
    /////////////////////////
    // ルート指定-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_MaxTest_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestMaxData();
        FolderFileListItem.Id folder32Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder3", "Folder3-2");
        mKeywordSearchTestUtil.addMaxFolderFileContents31(mContentManager, DEFAULT_VOLUME_ID, DEFAULT_VOLUME_PATH);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder32Id);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        assertThat(items.size(), CoreMatchers.is(CoreMatchers.equalTo(100)));
    }

    /////////////////////////
    // 複数Volumeマウント時
    /////////////////////////
    // Volume1指定
    @Test
    public void findFolderFileKeywordSearchListTest_MultiVolume1() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "Folder1", "Folder2", "Folder3",
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    // Volume2指定
    /*
    @Test
    public void findFolderFileKeywordSearchListTest_MultiVolume2() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId2, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "Folder1", "Folder2", "Folder3",
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }
    */

    /////////////////////////
    // スキャン中
    /////////////////////////
    // FolderFileスキャン中
    @Test(expected=NullPointerException.class)
    public void findFolderFileKeywordSearchListTest_ScanProgress_001() throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTest.csv", rootPath);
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
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File0-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        assertThat(items, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    // スキャン完了
    @Test
    public void findFolderFileKeywordSearchListTest_ScanProgress_002() throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTest.csv", rootPath);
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
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File0-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File0-0-1.mp3"));
        assertThat(actualTitles, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles)));
    }

    //////////////////////////////////////////
    // データベース更新-フォルダファイル削除
    //////////////////////////////////////////
    // 指定トークン削除
    @Test
    public void findFolderFileKeywordSearchListTest_DeleteData_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "File0-0-1.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "File2-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
        List<String> actualTitles2 = mKeywordSearchTestUtil.createFolderFileTitles(items2);
        List<String> matcherTitles2 = new ArrayList<>(Collections.singletonList("File2-0-1.mp3"));
        assertThat(actualTitles2, CoreMatchers.is(CoreMatchers.equalTo(matcherTitles2)));
    }

    // 指定Volume削除
    @Test
    public void findFolderFileKeywordSearchListTest_DeleteData_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        mContentManager.removeVolume(mActualUUID);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "File0-0-1.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "File2-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
        assertThat(items1, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    // システムリセット
    // 要メンテ @Test
    public void findFolderFileKeywordSearchListTest_DeleteData_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        FolderFileListItem.Id folderId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderId);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folder2Id);
        mContentManager.systemReset();
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "File0-0-1.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "File2-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
        assertThat(items2, CoreMatchers.is(CoreMatchers.equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    ///////////////////////////////////////////
    // リスト取得-対象カテゴリ
    ///////////////////////////////////////////
    // プレイリスト
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "playlist2-2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("playlist2-2")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // アーティスト
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList( categoryKeywordSearchToken, "Artist1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("Artist1")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // トラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(9L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // アルバム配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ALBUM);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AND and ＡＮＤ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 6L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("AND and ＡＮＤ")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // アーティスト配下のアルバム配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ARTIST, 4, CategoryKind.ALBUM);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "OR or ＯＲ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 4L, 7L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("OR or ＯＲ")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // アーティスト配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ARTIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 9L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // ジャンル配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_007() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.GENRE);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 9L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // プレイリスト配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_008() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.PLAYLIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "あいうえお");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 15L, 4L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("あいうえお")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // アルバム
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_009() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("Album2")));
        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("/data/user/0/com.mitsubishielectric.ahu.appservice.lib.custommediascanner.test/files/AlbumCoverArt/" + mActualUUID + "/00000003.jpg")));
        }
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // アーティスト配下のアルバム
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_010() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ARTIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 3L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("Album2")));
        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("/data/user/0/com.mitsubishielectric.ahu.appservice.lib.custommediascanner.test/files/AlbumCoverArt/" + mActualUUID + "/00000003.jpg")));
        }
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // ジャンル
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_011() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Genre2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("Genre2")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    ///////////////////////////////////////////
    // リスト取得-サーチ条件-大文字/小文字
    ///////////////////////////////////////////
    // 大文字指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_LargeSmall_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "LARGESMALL");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("LARGEsmall")));
    }

    // 小文字指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_LargeSmall_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "largesmall");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("LARGEsmall")));
    }

    /////////////////////////////////////////////////////////////////
    // リスト取得-サーチ条件-スペース(全角/半角)区別
    /////////////////////////////////////////////////////////////////
    // スペース(全角/半角)区別で一致-スペース(半角)で囲まれた単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE1 SPACE1 SPACE1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("SPACE1 SPACE1 SPACE1")));
    }

    // スペース(全角/半角)区別で一致-スペース(全角)で囲まれた単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE2　SPACE2　SPACE2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("SPACE2　SPACE2　SPACE2")));
    }

    // スペース(全角/半角)区別で一致-スペース(半角/全角)が混在する単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE3 SPACE3　SPACE3");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("SPACE3 SPACE3　SPACE3")));
    }

    // スペース(全角/半角)区別で一致-スペースが連続する単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE4 　SPACE4");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("SPACE4 　SPACE4")));
    }

    // スペース(全角/半角)区別で一致-半角スペース指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, " ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList(
                "ABC DEF GHI",
                "AND and ＡＮＤ",
                "Duplication Duplication",
                "JKL MNO",
                "JKL MNO JKL",
                "OR or ＯＲ",
                "SPACE1 SPACE1 SPACE1",
                "SPACE3 SPACE3　SPACE3",
                "SPACE4 　SPACE4"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // スペース(全角/半角)区別で一致-全角スペース指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "　");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList(
                "SPACE2　SPACE2　SPACE2",
                "SPACE3 SPACE3　SPACE3",
                "SPACE4 　SPACE4"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // スペース(全角/半角)区別で不一致-スペース(半角)で囲まれた単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_007() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE2 SPACE2 SPACE2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // スペース(全角/半角)区別で不一致-スペース(全角)で囲まれた単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_008() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE1　SPACE1　SPACE1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // スペース(全角/半角)区別で不一致-スペース(半角/全角)が混在する単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_009() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE3　SPACE3 SPACE3");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    //////////////////////////////////////////////////////////////////
    // リスト取得-サーチ条件-キーワードに予約語を含む
    //////////////////////////////////////////////////////////////////
    // and
    @Test
    public void findCategoryKeywordSearchList_SearchTest_ReservedWord_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AND and ＡＮＤ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("AND and ＡＮＤ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // or
    @Test
    public void findCategoryKeywordSearchList_SearchTest_ReservedWord_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "OR or ＯＲ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("OR or ＯＲ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    ////////////////////////////////////////////////
    // リスト取得-サーチ条件-文字数
    ////////////////////////////////////////////////
    // 1文字指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordNum_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "J");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList(
                "JKL",
                "JKL MNO",
                "JKL MNO JKL",
                "JKL1",
                "JKL2"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 255文字指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordNum_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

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

    ////////////////////////////////////////////////////////////////////
    // リスト取得-サーチ条件-キーワードにメタ文字を含む
    ////////////////////////////////////////////////////////////////////
    // 位置の指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_MetaWord_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "$¥A¥Z¥z¥B¥b");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("^$¥A¥Z¥z¥B¥b"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // CsvReaderで上手く読み込めないため、結合試験結果により問題なしとする。
    // 任意の文字と繰り返し
    @Test
    public void findCategoryKeywordSearchList_SearchTest_MetaWord_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, ".*+?{n}");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList(".*+?{n}"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 文字クラス
    @Test
    public void findCategoryKeywordSearchList_SearchTest_MetaWord_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // CsvReaderで上手く読み込めないため、結合試験結果により問題なしとする。
    /*
    // 定義済みの文字クラス
    @Test
    public void findCategoryKeywordSearchList_SearchTest_MetaWord_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "\\d¥D¥w¥W¥s¥S");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("\\d¥D¥w¥W¥s¥S"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    */

    ////////////////////////////////////////////////////////////
    // リスト取得-サーチ条件-文字種別（日本語）
    ////////////////////////////////////////////////////////////
    // ひらがな
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordType_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "あいうえお");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("あいうえお"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // カタカナ(全角)
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordType_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "アイウエオ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("アイウエオ", "ｱｲｳｴｵ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // カタカナ(半角)
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordType_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ｱｲｳｴｵ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("アイウエオ", "ｱｲｳｴｵ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 漢字
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordType_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "漢字");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("漢字"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    ///////////////////////////////////////////////////////////////////
    // リスト取得-サーチ条件-keywordを含むデータの検索
    ///////////////////////////////////////////////////////////////////
    // 完全一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 先頭の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]", "ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 先頭の単語の頭文字一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AB");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]", "ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 先頭の単語の部分一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "BC");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]", "ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 中間の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "DEF");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 中間の単語の頭文字一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "DE");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 中間の単語の部分一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_007() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "EF");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 末尾の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_008() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 末尾の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_009() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "GH");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // 末尾の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_PositionTest_010() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "HI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    ////////////////////////////////////////////////////////////////////
    // リスト取得-サーチ条件-正規化したデータの一致判定
    ////////////////////////////////////////////////////////////////////
    // ラテン文字1補助-小文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "mnnop");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字1補助-小文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "mnñop");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("mnñop", "MNÑOP"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字1補助-小文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "mññop");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字1補助-大文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "MNNOP");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字1補助-大文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "MNÑOP");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("mnñop", "MNÑOP"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字1補助-大文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "MÑÑOP");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // キリル文字-小文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "еежзии");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // キリル文字-小文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "еёжзий");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("еёжзий", "ЕЁЖЗИЙ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // キリル文字-小文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ёёжзий");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("еёжзий", "ЕЁЖЗИЙ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // キリル文字-大文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ЖЗИИ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // キリル文字-大文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ЕЁЖЗИЙ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("еёжзий", "ЕЁЖЗИЙ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // キリル文字-大文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ЁЁЖЗИЙ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("еёжзий", "ЕЁЖЗИЙ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字拡張Ｂ-小文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "aouaou");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字拡張Ｂ-小文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "äöüaou");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字拡張Ｂ-小文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "äöüäöü");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字拡張Ｂ-大文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AOUAOU");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字拡張Ｂ-大文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ÄÖÜAOU");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // ラテン文字拡張Ｂ-大文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ÄÖÜÄÖÜ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // カタカナ-濁音①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "カキクケコ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names;
        if (!isActualTest) {
            names = new ArrayList<>(Arrays.asList("ガギグゲゴ", "カキクケコ", "ｶﾞｷﾞｸﾞｹﾞｺﾞ"));
        } else {
            names = new ArrayList<>(Arrays.asList("ｶﾞｷﾞｸﾞｹﾞｺﾞ", "ガギグゲゴ", "カキクケコ"));
        }

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // カタカナ-濁音②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ガギグゲゴ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names;
        if (!isActualTest) {
            names = new ArrayList<>(Arrays.asList("ガギグゲゴ", "カキクケコ", "ｶﾞｷﾞｸﾞｹﾞｺﾞ"));
        } else {
            names = new ArrayList<>(Arrays.asList("ｶﾞｷﾞｸﾞｹﾞｺﾞ", "ガギグゲゴ", "カキクケコ"));
        }

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // カタカナ-濁音③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ｶｷｸｹｺ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names;
        if (!isActualTest) {
            names = new ArrayList<>(Arrays.asList("ガギグゲゴ", "カキクケコ", "ｶﾞｷﾞｸﾞｹﾞｺﾞ"));
        } else {
            names = new ArrayList<>(Arrays.asList("ｶﾞｷﾞｸﾞｹﾞｺﾞ", "ガギグゲゴ", "カキクケコ"));
        }

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // カタカナ-濁音④
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ｶﾞｷﾞｸﾞｹﾞｺﾞ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names;
        if (!isActualTest) {
            names = new ArrayList<>(Arrays.asList("ガギグゲゴ", "カキクケコ", "ｶﾞｷﾞｸﾞｹﾞｺﾞ"));
        } else {
            names = new ArrayList<>(Arrays.asList("ｶﾞｷﾞｸﾞｹﾞｺﾞ", "ガギグゲゴ", "カキクケコ"));
        }

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // カタカナ-半濁音①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_005() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ハヒフヘホ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("パピプペポ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // カタカナ-半濁音②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_006() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "パピプペポ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("パピプペポ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // Normalizerで正規化されない文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeSpecial_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AaOossSSLl");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("AaOossSSLl", "ÆæØøßẞŁł"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // Normalizerで正規化されない文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeSpecial_002() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ÆæØøßẞŁł");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("AaOossSSLl", "ÆæØøßẞŁł"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    // Normalizerで正規化されない文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeSpecial_003() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "DThdth");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }

    // CsvReaderで上手く読み込めないため、結合試験結果により問題なしとする。
    /*
    // Normalizerで正規化されない文字④
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeSpecial_004() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ÐÞðþ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ÐÞðþ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    */

    /////////////////////////////////////////////////
    // リスト取得-検索データのソート
    /////////////////////////////////////////////////
    @Test
    public void findCategoryKeywordSearchList_Sort_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "JKL");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList(
                "JKL",
                "JKL MNO",
                "JKL MNO JKL",
                "JKL1",
                "JKL2"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    /////////////////////////////////////////////////
    // リスト取得-最大リスト件数
    /////////////////////////////////////////////////
    @Test
    public void findCategoryKeywordSearchList_Max() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestMaxData();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "MaxListNum");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>();
        for (int i=1; i <= KeywordSearchUtility.MAX_KEYWORD_SEARCH_NUM; i++) {
            names.add("MaxListNum" + String.format("%03d", i));
        }

        // 結果確認
        assertThat(items.size(), is(equalTo(100)));
    }

    // 複数ポートないため、試験不可
    /*
    ///////////////////////////////////////////////////
    // リスト取得-複数Volumeマウント時
    ///////////////////////////////////////////////////
    // Volume1指定
    @Test
    public void findCategoryKeywordSearchList_MultiVolume1() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");

        // volume2生成
        mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(volumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(9L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // Volume2指定
    @Test
    public void findCategoryKeywordSearchList_MultiVolume2() throws Exception {

        // volume2生成
        mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(storageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(9L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }
    */

    ///////////////////////////////////////////////
    // リスト取得-スキャン中の取得
    ///////////////////////////////////////////////
    // FolderFileScan中
    @Test
    public void findCategoryKeywordSearchList_ScanProgress_001() throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTest.csv", rootPath);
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
        mFolderFileContentAvailableWait.await();

        mStorageVolumeId = newStorageVolumeInfoId(mActualUUID);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        // 結果確認
        assertThat(categoryKeywordSearchToken, is(nullValue()));
    }

    // MetaDataスキャン中
    @Test
    public void findCategoryKeywordSearchList_ScanProgress_002() throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTest.csv", rootPath);
        }

        // スキャン待ち
        subscriberStart();
        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());

        if (!isActualTest) {
            // エミュレータの場合はマウントコマンド実行
            mountUsb(rootPath, mActualUUID);
        }

        // MetaDataScan開始まで待機
        mFolderFileScanWait.await();
        mMetaDataScanWait.await();

        mStorageVolumeId = newStorageVolumeInfoId(mActualUUID);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        // 結果確認
        assertThat(categoryKeywordSearchToken, is(nullValue()));
    }

    // CoverArtScan中
    @Test
    public void findCategoryKeywordSearchList_ScanProgress_003() throws Exception {
        if (!CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            return;
        }
        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTest.csv", rootPath);
        }

        // スキャン待ち
        subscriberStart();
        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());

        if (!isActualTest) {
            // エミュレータの場合はマウントコマンド実行
            mountUsb(rootPath, mActualUUID);
        }

        // CoverArtScan開始まで待機
        mFolderFileScanWait.await();
        mMetaDataScanWait.await();
        mCoverArtScanWait.await();

        mStorageVolumeId = newStorageVolumeInfoId(mActualUUID);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("Album1")));
        assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("")));
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    // スキャン完了
    @Test
    public void findCategoryKeywordSearchList_ScanProgress_004() throws Exception {

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/KeywordSearchTest.csv", rootPath);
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

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), CoreMatchers.is(CoreMatchers.equalTo("Album1")));
        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            assertThat(items.get(0).getCoverArtPath(), CoreMatchers.is(CoreMatchers.equalTo("/data/user/0/com.mitsubishielectric.ahu.appservice.lib.custommediascanner.test/files/AlbumCoverArt/" + mStorageVolumeId.getUuid() + "/00000001.jpg")));
        }
        assertThat(items.get(0).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(ids)));
    }

    ////////////////////////////////////
    // ファイルパス取得
    ////////////////////////////////////
    @Test
    public void findFilePath_Track_001() throws Exception {

        // 試験データ準備
        prepareKeywordSearchTestData();
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF JHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        for (CategoryListItem item : items) {
            // テスト実行
            String filePath = mContentManager.findFilePath(mStorageVolumeId, item.getId());

            // 結果確認
            assertThat(filePath, is(equalTo("/Folder1/Folder1-2/File1-2-3.mp3")));
        }
    }

    // Playlistにおけるカテゴリリスト検索との比較1
    @Test
    public void findCategoryKeywordSearchList_CompareCategoryListWithPlaylist_001() throws Exception {

        // ①試験データ準備
        prepareKeywordSearchTestData();
        // 　Playlist検索
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        // 　先頭トラック「Duplication」を指定して、Playlistのトラック検索
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 1);
        // 　最終トラックに対する重複トラックも指定して、Playlistのトラック検索
        tracks.addAll( mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 5, 1) );
        // 　キーワードサーチ用のPlaylistID生成
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(genres.get(1).getId().getIds().get(0), CategoryKind.PLAYLIST);

        // ②テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Duplication");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // ③結果確認
        // 　カテゴリリストとキーワードサーチを比較
        List<CategoryListItem.Id> actualIds = new ArrayList<>();
        assertThat(items.size(), CoreMatchers.is(CoreMatchers.equalTo(tracks.size())));
        for (int i = 0; i < items.size(); i++) {
            assertThat(items.get(i).getTitle(), CoreMatchers.is(CoreMatchers.equalTo(tracks.get(i).getTitle())));
            assertThat(items.get(i).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(tracks.get(i).getId().getIds())));
        }
    }

    // Playlistにおけるカテゴリリスト検索との比較2
    @Test
    public void findCategoryKeywordSearchList_CompareCategoryListWithPlaylist_002() throws Exception {

        // ①試験データ準備
        prepareKeywordSearchTestData();
        // 　Playlist検索
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        // 　最終トラック「あいうえお」を指定して、Playlistのトラック検索
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 4, 1);
        // 　最終トラックに対する重複トラックも指定して、Playlistのトラック検索
        tracks.addAll( mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 8, 1) );
        // 　キーワードサーチ用のPlaylistID生成
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(genres.get(1).getId().getIds().get(0), CategoryKind.PLAYLIST);

        // ②テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "あいうえお");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // ③結果確認
        // 　カテゴリリストとキーワードサーチを比較
        assertThat(items.size(), CoreMatchers.is(CoreMatchers.equalTo(tracks.size())));
        for (int i = 0; i < items.size(); i++) {
            assertThat(items.get(i).getTitle(), CoreMatchers.is(CoreMatchers.equalTo(tracks.get(i).getTitle())));
            assertThat(items.get(i).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(tracks.get(i).getId().getIds())));
        }
    }

    // Playlistにおけるカテゴリリスト検索との比較3
    @Test
    public void findCategoryKeywordSearchList_CompareCategoryListWithPlaylist_003() throws Exception {

        // ①試験データ準備
        prepareKeywordSearchTestData();
        // 　Playlist検索
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        // 　genres.get(24) = 14, 15 16･･･となっているplaylistを選択
        // 　半角スペースのあるトラックを指定して、Playlistのトラック検索
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 1);
        tracks.addAll( mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 3, 1) );
        tracks.addAll( mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 5, 1) );
        tracks.addAll( mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 7, 1) );
        // 　キーワードサーチ用のPlaylistID生成
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(genres.get(1).getId().getIds().get(0), CategoryKind.PLAYLIST);

        // ②テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, " ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // ③結果確認
        // 　カテゴリリストとキーワードサーチを比較
        assertThat(items.size(), CoreMatchers.is(CoreMatchers.equalTo(tracks.size())));
        for (int i = 0; i < items.size(); i++) {
            assertThat(items.get(i).getTitle(), CoreMatchers.is(CoreMatchers.equalTo(tracks.get(i).getTitle())));
            assertThat(items.get(i).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(tracks.get(i).getId().getIds())));
        }
    }

    // Playlistにおけるカテゴリリスト検索との比較4
    @Test
    public void findCategoryKeywordSearchList_CompareCategoryListWithPlaylist_004() throws Exception {

        // ①試験データ準備
        prepareKeywordSearchTestData();
        // 　Playlist検索
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 5);
        // 　Playlist内のトラックがトラックID昇順に設定されていないplaylist、genres.get(4)を選択
        // 　半角スペースのあるトラックを指定して、Playlistのトラック検索
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(4).getId(), CategoryKind.SONG, 2, 1);
        tracks.addAll( mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(4).getId(), CategoryKind.SONG, 4, 1) );
        tracks.addAll( mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(4).getId(), CategoryKind.SONG, 6, 1) );
        tracks.addAll( mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(4).getId(), CategoryKind.SONG, 8, 1) );
        // 　キーワードサーチ用のPlaylistID生成
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(genres.get(4).getId().getIds().get(0), CategoryKind.PLAYLIST);

        // ②テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, " ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // ③結果確認
        // 　カテゴリリストとキーワードサーチを比較
        assertThat(items.size(), CoreMatchers.is(CoreMatchers.equalTo(tracks.size())));
        for (int i = 0; i < items.size(); i++) {
            assertThat(items.get(i).getTitle(), CoreMatchers.is(CoreMatchers.equalTo(tracks.get(i).getTitle())));
            assertThat(items.get(i).getId().getIds(), CoreMatchers.is(CoreMatchers.equalTo(tracks.get(i).getId().getIds())));
        }
    }
}
