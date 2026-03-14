/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import android.util.Log;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.CoverArtScanConfig;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImplTest;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverInnerInterface;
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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;
import static java.lang.Thread.sleep;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

public class SoftwareSectionIndexerTest {
    private static final String TAG = SoftwareKeywordSearchTest.class.getSimpleName();

    ////////////////////////////////////////
    // ★実機試験時に、UUIDを設定すること
    // （未設定の場合はエミュレータで動作）
    ////////////////////////////////////////
    private final boolean isActualTest = false;
    private final String mActualUUID = "CA86-312A";
    private final String mSymlink_A1 = "usb3-1.1_F4CT634R_CA86-312A";
    private final String mSymlink_A2 = "usb3-1.1_F4CT634R_FZ26-48BA";
    private final String mSymlink_B1 = "usb3-1.2.4_058F0O1111B1_A143-3C1B";
    private final String mSymlink_C1 = "usb3-1_A907LNDK_253F-45BC";
    private final String mSymlink_C2 = "usb3-1_A907LNDK_CA14-A348";

    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
    private ContentManagerImpl mContentManager;
    private StorageDeviceReceiverImpl mReceiver;
    private StorageVolumeInfo.Id mStorageVolumeId;
    private StorageVolumeInfo.Id mStorageVolumeId2;
    private final CategoryListItem.Id mCategoryListItemId = ContentManager.CATEGORYLIST_ROOT_ID;
    private final KeywordSearchTestUtil mKeywordSearchTestUtil;
    private Context mContext;
    private Locale mLocale;
    private final String mPortNo = "usb3-1.1";
    private final String mSerialNo = "F4CT634R";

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

    final String mSymlinkForMax_A1 = "usb1-1_A123LNDK_AA45-A678";
    final String mSymlinkForMax_B1 = "usb1-1_B123LNDK_BA45-A678";
    final String mSymlinkForMax_C1 = "usb1-1_C123LNDK_CA45-A678";
    final String mSymlinkForMax_D1 = "usb1-1_D123LNDK_DA45-A678";
    final String mSymlinkForMax_E1 = "usb1-1_E123LNDK_EA45-A678";
    final String mSymlinkForMax_F1 = "usb1-1_F123LNDK_FA45-A678";
    final String mSymlinkForMax_G1 = "usb1-1_G123LNDK_GA45-A678";
    final String mSymlinkForMax_H1 = "usb1-1_H123LNDK_HA45-A678";
    final String mSymlinkForMax_I1 = "usb1-1_I123LNDK_IA45-A678";
    final String mSymlinkForMax_J1 = "usb1-1_J123LNDK_JA45-A678";
    final String mSymlinkForMax_K1 = "usb1-1_K123LNDK_KA45-A678";

    final Map<StorageVolumeInfo, String> mVolumeInfoMap = new HashMap();

    public SoftwareSectionIndexerTest() {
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

            createMountAndSymlinkPath();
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
    private void prepareTestData(String fileName, String uuid) throws Exception {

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
            mountUsb(rootPath, uuid);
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

        mStorageVolumeId = newStorageVolumeInfoId(uuid);
    }

    private void mountUsb(Path mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, mountPath.toString(), uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }
    private void unmountUsb(Path mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_UNMOUNTED, mountPath.toString(), uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    private Pair<List<String>, List<Integer>> createSectionIndexPair(List<SectionIndex> sectionIndexes) {
        List<String> sections = new ArrayList<>();
        List<Integer> indexes = new ArrayList<>();
        for (SectionIndex sectionIndex : sectionIndexes) {
            sections.add(sectionIndex.getSection());
            indexes.add(sectionIndex.getIndex());
        }

        return new Pair<>(sections, indexes);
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

    private void createMountAndSymlinkPath() {
        try {
            Files.createFile(getMountPath(mSymlink_A1));
            Files.createSymbolicLink(getSymlinkPath(mSymlink_A1), getMountPath(mSymlink_A1));
            Files.createFile(getMountPath(mSymlink_A2));
            Files.createSymbolicLink(getSymlinkPath(mSymlink_A2), getMountPath(mSymlink_A2));
            Files.createFile(getMountPath(mSymlink_B1));
            Files.createSymbolicLink(getSymlinkPath(mSymlink_B1), getMountPath(mSymlink_B1));
            Files.createFile(getMountPath(mSymlink_C1));
            Files.createSymbolicLink(getSymlinkPath(mSymlink_C1), getMountPath(mSymlink_C1));
            Files.createFile(getMountPath(mSymlink_C2));
            Files.createSymbolicLink(getSymlinkPath(mSymlink_C2), getMountPath(mSymlink_C2));
        } catch (IOException e) {
            System.err.println(e);
        } catch (UnsupportedOperationException e) {
            //一部のファイル・システムではシンボリック・リンクはサポートされません。
            System.err.println(e);
        }
    }

    private void createMountAndSymlinkPathForMax() {
        try {
            Files.createFile(getMountPath(mSymlinkForMax_A1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_A1), getMountPath(mSymlinkForMax_A1));
            Files.createFile(getMountPath(mSymlinkForMax_B1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_B1), getMountPath(mSymlinkForMax_B1));
            Files.createFile(getMountPath(mSymlinkForMax_C1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_C1), getMountPath(mSymlinkForMax_C1));
            Files.createFile(getMountPath(mSymlinkForMax_D1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_D1), getMountPath(mSymlinkForMax_D1));
            Files.createFile(getMountPath(mSymlinkForMax_E1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_E1), getMountPath(mSymlinkForMax_E1));
            Files.createFile(getMountPath(mSymlinkForMax_F1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_F1), getMountPath(mSymlinkForMax_F1));
            Files.createFile(getMountPath(mSymlinkForMax_G1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_G1), getMountPath(mSymlinkForMax_G1));
            Files.createFile(getMountPath(mSymlinkForMax_H1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_H1), getMountPath(mSymlinkForMax_H1));
            Files.createFile(getMountPath(mSymlinkForMax_I1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_I1), getMountPath(mSymlinkForMax_I1));
            Files.createFile(getMountPath(mSymlinkForMax_J1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_J1), getMountPath(mSymlinkForMax_J1));
            Files.createFile(getMountPath(mSymlinkForMax_K1));
            Files.createSymbolicLink(getSymlinkPath(mSymlinkForMax_K1), getMountPath(mSymlinkForMax_K1));
        } catch (IOException e) {
            System.err.println(e);
        } catch (UnsupportedOperationException e) {
            System.err.println(e);
        }
    }

    private Path getSymlinkPath( String symlink ) {
        return Paths.get(mMountPathBase + "/" + symlink);
    }
    private Path getMountPath( String symlink ) {
        return Paths.get(mMountPathBase + "/" + getUUID(symlink));
    }
    private String getPortNo( String symlink ) {
        String[] splitDrive = symlink.split("\\_");
        return splitDrive[0];
    }
    private String getSerialNo( String symlink ) {
        String[] splitDrive = symlink.split("\\_");
        return splitDrive[1];
    }
    private String getUUID( String symlink ) {
        String[] splitDrive = symlink.split("\\_");
        return splitDrive[2];
    }

    //====================================================================================================
    // SectionIndexのソフトウェア統合試験
    //====================================================================================================
    // 試験データ準備
    private void prepareSectionIndexTestData() throws Exception {
        prepareTestData("Content/SectionIndexTest.csv", mActualUUID);
    }
    private void prepareSectionIndexTestData(String uuid) throws Exception {
        prepareTestData("Content/SectionIndexTest.csv", uuid);
    }

    ////////////////////////////////////////////////////////////////
    // テスト：フォルダファイルのセクションインデックス検索-正常系
    ////////////////////////////////////////////////////////////////
    // ルート指定
    @Test
    public void findFolderFileListSectionIndexesTest_001() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(ContentManager.FOLDERFILELIST_ROOT_ID.getId());

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folderFileListItemId, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folderFileListItemId);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123", "A", "G"),
                Arrays.asList(4, 6, 8));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // 第1階層指定-Folder1
    @Test
    public void findFolderFileListSectionIndexesTest_002() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        FolderFileListItem.Id folder1Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1");

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folder1Id, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folder1Id);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Collections.singletonList("F"),
                Collections.singletonList(1));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // 第1階層指定-Folder2
    @Test
    public void findFolderFileListSectionIndexesTest_003() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        FolderFileListItem.Id folder2Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2");

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folder2Id, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folder2Id);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Collections.singletonList("U"),
                Collections.singletonList(2));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // 第1階層指定-Folder3
    @Test
    public void findFolderFileListSectionIndexesTest_004() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        FolderFileListItem.Id folder3Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder3");

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folder3Id, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folder3Id);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("А", "Д", "Я"),
                Arrays.asList(1, 3, 5));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // 第2階層指定-Folder1-1
    @Test
    public void findFolderFileListSectionIndexesTest_005() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        FolderFileListItem.Id folder11Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1", "Folder1-1");

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folder11Id, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folder11Id);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("C", "E"),
                Arrays.asList(1, 3));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // 第2階層指定-Folder1-2
    @Test
    public void findFolderFileListSectionIndexesTest_006() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        FolderFileListItem.Id folder12Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder1", "Folder1-2");

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folder12Id, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folder12Id);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("G", "L"),
                Arrays.asList(1, 3));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // 第2階層指定-Folder2-1
    @Test
    public void findFolderFileListSectionIndexesTest_007() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        FolderFileListItem.Id folder21Id = findFolderFileIdInFolder(ContentManager.FOLDERFILELIST_ROOT_ID, "Folder2", "Folder2-1");

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folder21Id, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folder21Id);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Collections.singletonList("Z"),
                Collections.singletonList(1));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    ////////////////////////////////////////////////////////
    // テスト：カテゴリのセクションインデックス検索-正常系
    ////////////////////////////////////////////////////////
    // アーティスト
    @Test
    public void findCategoryListSectionIndexesTest_001() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123", "C", "G", "K"),
                Arrays.asList(1, 3, 4, 6));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // トラック
    @Test
    public void findCategoryListSectionIndexesTest_002() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123", "A", "E", "Я"),
                Arrays.asList(1, 9, 17, 25));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // ジャンル配下のトラック
    @Test
    public void findCategoryListSectionIndexesTest_003() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.GENRE);
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("A"),
                Arrays.asList(1));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // アルバム
    @Test
    public void findCategoryListSectionIndexesTest_004() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123", "B", "F", "J"),
                Arrays.asList(1, 3, 4, 6));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // アーティスト配下のアルバム
    @Test
    public void findCategoryListSectionIndexesTest_005() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.ARTIST);
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Collections.singletonList("123"),
                Collections.singletonList(1));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // ジャンル
    @Test
    public void findCategoryListSectionIndexesTest_006() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123","D","H","L"),
                Arrays.asList(1, 3, 4, 6));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }

    // カテゴリリスト取得件数が0件の場合
    @Test
    public void findCategoryListSectionIndexesTest_007() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(20, CategoryKind.ARTIST);
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM);

        // 結果確認
        assertThat(sectionIndexes, CoreMatchers.is(CoreMatchers.equalTo(Collections.<SectionIndex>emptyList())));
    }

    // カテゴリリスト取得件数が1件以上で、アルファベティカルジャンプ対象文字がない場合
    @Test
    public void findCategoryListSectionIndexesTest_008() throws Exception {

        // 試験データ準備
        prepareSectionIndexTestData();
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(9, CategoryKind.ARTIST);
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM);

        // 結果確認
        assertThat(sectionIndexes, CoreMatchers.is(CoreMatchers.equalTo(Collections.<SectionIndex>emptyList())));
    }

    // ロケール（ロシア語）の場合
    @Test
    public void findCategoryListSectionIndexesTest_009() throws Exception {

        // 試験データ準備
        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("ru", "RU");
        ContentManagerTestUtil.setDatabaseFactory(mContentManager, context, locale);
        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, context, locale);

        prepareSectionIndexTestData();

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123", "Я", "A", "E"),
                Arrays.asList(1, 9, 17, 25));

        // 結果確認
        assertThat(actualSectionIndex.first, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, CoreMatchers.is(CoreMatchers.equalTo(matcherSectionIndex.second)));
    }


    @Test
    public void usbPortAndSerialNumberTest_001() throws Exception {

        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(mSymlink_A1))));
                assertThat(volumeInfo.getSerialNo(), CoreMatchers.is(CoreMatchers.equalTo(getSerialNo(mSymlink_A1))));
            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
            }
        });

        prepareSectionIndexTestData(getUUID(mSymlink_A1));
    }

    @Test
    public void usbPortAndSerialNumberTest_002() throws Exception {

        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(mSymlink_A2))));
                assertThat(volumeInfo.getSerialNo(), CoreMatchers.is(CoreMatchers.equalTo(getSerialNo(mSymlink_A2))));
            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
            }
        });

        prepareSectionIndexTestData(getUUID(mSymlink_A2));
    }

    @Test
    public void usbPortAndSerialNumberTest_003() throws Exception {

        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(mSymlink_B1))));
                assertThat(volumeInfo.getSerialNo(), CoreMatchers.is(CoreMatchers.equalTo(getSerialNo(mSymlink_B1))));
            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
            }
        });

        prepareSectionIndexTestData(getUUID(mSymlink_B1));
    }

    @Test
    public void usbPortAndSerialNumberTest_004() throws Exception {

        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(mSymlink_C1))));
                assertThat(volumeInfo.getSerialNo(), CoreMatchers.is(CoreMatchers.equalTo(getSerialNo(mSymlink_C1))));
            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
            }
        });

        prepareSectionIndexTestData(getUUID(mSymlink_C1));
    }

    @Test
    public void usbPortAndSerialNumberTest_005() throws Exception {

        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(mSymlink_C2))));
                assertThat(volumeInfo.getSerialNo(), CoreMatchers.is(CoreMatchers.equalTo(getSerialNo(mSymlink_C2))));
            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
            }
        });

        prepareSectionIndexTestData(getUUID(mSymlink_C2));
    }

    @Test
    public void usbPortAndSerialNumberTest_006() throws Exception {

        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            int count = 0;
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                if (0 == count) {
                    assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(mSymlink_C1))));
                    assertThat(volumeInfo.getSerialNo(), CoreMatchers.is(CoreMatchers.equalTo(getSerialNo(mSymlink_C1))));
                    count++;
                } else {
                    assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(mSymlink_C2))));
                    assertThat(volumeInfo.getSerialNo(), CoreMatchers.is(CoreMatchers.equalTo(getSerialNo(mSymlink_C2))));
                }
            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
            }
        });
        prepareSectionIndexTestData(getUUID(mSymlink_C1));
        prepareSectionIndexTestData(getUUID(mSymlink_C2));
    }

    @Test
    public void usbPortAndSerialNumberTest_007() throws Exception {

        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            int count = 0;
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                if (0 == count) {
                    assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(mSymlink_A1))));
                    assertThat(volumeInfo.getSerialNo(), CoreMatchers.is(CoreMatchers.equalTo(getSerialNo(mSymlink_A1))));
                    count++;
                } else {
                    assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(mSymlink_A2))));
                    assertThat(volumeInfo.getSerialNo(), CoreMatchers.is(CoreMatchers.equalTo(getSerialNo(mSymlink_A2))));
                }
            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
            }
        });

        prepareSectionIndexTestData(getUUID(mSymlink_A1));
        prepareSectionIndexTestData(getUUID(mSymlink_A2));
    }

    @Test
    public void usbPortAndSerialNumberTest_008() throws Exception {

        createMountAndSymlinkPathForMax();

        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            int count = 0;
            List<String> symlinks = new ArrayList<>(Arrays.asList(
                    mSymlinkForMax_A1, mSymlinkForMax_B1, mSymlinkForMax_C1, mSymlinkForMax_D1, mSymlinkForMax_E1,
                    mSymlinkForMax_F1, mSymlinkForMax_G1, mSymlinkForMax_H1, mSymlinkForMax_I1, mSymlinkForMax_J1));

            //List<StorageVolumeInfo> foundVolumeInfos = new List<>();
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                MLogger.debug(log(LOG_KIND_PDB_CMG, "[MFDEBUG]" + volumeInfo.getSerialNo()));
                boolean isContains = mVolumeInfoMap.containsKey(volumeInfo);
                if(!isContains) {
                    for(String symlink : symlinks) {
                        if (volumeInfo.getSerialNo().equals(getSerialNo(symlink))) {
                            assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(symlink))));
                            mVolumeInfoMap.put(volumeInfo, symlink);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
            }
        });

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/SectionIndexTest.csv", rootPath);
        }

        // スキャン待ち
        subscriberStart();
        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());

        if (!isActualTest) {
            // エミュレータの場合はマウントコマンド実行
            mountUsb(rootPath, getUUID(mSymlinkForMax_A1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_B1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_C1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_D1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_E1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_F1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_G1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_H1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_I1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_J1));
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

        mStorageVolumeId = newStorageVolumeInfoId(mSymlink_A1);

        assertThat(mVolumeInfoMap.size(), CoreMatchers.is(CoreMatchers.equalTo(10)));
    }

    @Test
    public void usbPortAndSerialNumberTest_009() throws Exception {

        createMountAndSymlinkPathForMax();

        mContentManager.subscribeMountListener(new ContentManager.MountListener() {
            int count = 0;
            List<String> symlinks = new ArrayList<>(Arrays.asList(
                    mSymlinkForMax_A1, mSymlinkForMax_B1, mSymlinkForMax_C1, mSymlinkForMax_D1, mSymlinkForMax_E1,
                    mSymlinkForMax_F1, mSymlinkForMax_G1, mSymlinkForMax_H1, mSymlinkForMax_I1, mSymlinkForMax_J1,
                    mSymlinkForMax_K1));

            //List<StorageVolumeInfo> foundVolumeInfos = new List<>();
            @Override
            public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                MLogger.debug(log(LOG_KIND_PDB_CMG, "[MFDEBUG]" + volumeInfo.getSerialNo()));
                boolean isContains = mVolumeInfoMap.containsKey(volumeInfo);
                if(!isContains) {
                    for(String symlink : symlinks) {
                        if (volumeInfo.getSerialNo().equals(getSerialNo(symlink))) {
                            assertThat(volumeInfo.getPortNo(), CoreMatchers.is(CoreMatchers.equalTo(getPortNo(symlink))));
                            mVolumeInfoMap.put(volumeInfo, symlink);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
            }
        });

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        if (!isActualTest) {
            // エミュレータの場合はCSVファイル読み込み
            readCSV("Content/SectionIndexTest.csv", rootPath);
        }

        // スキャン待ち
        subscriberStart();
        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());

        if (!isActualTest) {
            // エミュレータの場合はマウントコマンド実行
            mountUsb(rootPath, getUUID(mSymlinkForMax_A1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_B1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_C1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_D1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_E1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_F1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_G1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_H1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_I1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_J1));
            mountUsb(rootPath, getUUID(mSymlinkForMax_K1));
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

        mStorageVolumeId = newStorageVolumeInfoId(mSymlink_A1);

        assertThat(mVolumeInfoMap.size(), CoreMatchers.is(CoreMatchers.equalTo(10)));
    }

}
