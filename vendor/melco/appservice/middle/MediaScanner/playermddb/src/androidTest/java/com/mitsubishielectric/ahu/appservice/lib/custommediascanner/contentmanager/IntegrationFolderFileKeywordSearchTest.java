/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;

import org.junit.runner.RunWith;
import org.junit.Before;
import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

import static java.lang.Thread.sleep;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

@RunWith(AndroidJUnit4.class)
public class IntegrationFolderFileKeywordSearchTest {
    private final KeywordSearchTestUtil mKeywordSearchTestUtil;
    private ContentManagerImpl  mContentManager;
    private final Context mContext = InstrumentationRegistry.getTargetContext();
    private final Locale mLocale = new Locale("en", "US");
    private final String DEFAULT_VOLUME_ID = "VOLUME1";
    private final String DEFAULT_VOLUME_NAME = "volume1";
    private final String DEFAULT_VOLUME_PATH = "/Storage/Volume1";
    private final StorageVolumeInfo.Id mStorageVolumeId = new StorageVolumeInfo.Id(DEFAULT_VOLUME_ID);

    // コンストラクタ
    public IntegrationFolderFileKeywordSearchTest() {
        mKeywordSearchTestUtil = new KeywordSearchTestUtil();
    }

    // 事前処理
    @Before
    public void setUp() {
        // ContentManager生成
        mContentManager = new ContentManagerImpl();
        ContentManagerTestUtil.setDatabaseFactory(mContentManager, mContext, mLocale);
        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, mContext, mLocale);
        mContentManager.start(mContext, mLocale);

        // Volume1追加
        mKeywordSearchTestUtil.executeScan(mContentManager, DEFAULT_VOLUME_ID, DEFAULT_VOLUME_NAME, DEFAULT_VOLUME_PATH);

        //mToken = mContentManager.setUpFolderFileKeywordSearch();
    }

    // 事後処理
    @After
    public void tearDown() {
        mContentManager.stop();
    }

    /////////////////////////////////////////////////////////////////
    // フォルダファイルリストのKeywordSearch-サブフォルダ含まない
    /////////////////////////////////////////////////////////////////
    // ルート指定-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Root_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File0-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File0-0-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // ルート指定-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Root_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("Folder1", "Folder2", "Folder3", "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder1_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(6);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "Folder1-1");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("Folder1-1"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder1_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(6);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("Folder1-1", "Folder1-2"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder2)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder2_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(7);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File2-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File2-0-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder2)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder2_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(7);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("Folder2-1", "File2-0-1.mp3", "File2-0-2.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }


    // 第1階層指定(Folder3)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder3_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(8);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File3-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File3-0-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder3)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder3_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(8);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "Folder3-1",
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3", "File3-0-4.mp3", "File3-0-5.mp3",
                "File3-0-6.mp3", "File3-0-7.mp3", "File3-0-8.mp3", "File3-0-9.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder11_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(9);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File1-1-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-1-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder11_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(9);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File1-1-1.mp3", "File1-1-2.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-2)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder12_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(10);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File1-2-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-2-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-2)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder12_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(10);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File1-2-1.mp3", "File1-2-2.mp3", "File1-2-3.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder2-1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder21_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(18);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File2-1-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File2-1-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder2-1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder21_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(18);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File2-1-1.mp3", "File2-1-2.mp3", "File2-1-3.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder3-1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder31_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(31);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File3-1-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File3-1-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder3-1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_Folder31_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(31);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File3-1-1.mp3", "File3-1-10.mp3", "File3-1-11.mp3", "File3-1-12.mp3", "File3-1-13.mp3",
                "File3-1-2.mp3", "File3-1-3.mp3", "File3-1-4.mp3", "File3-1-5.mp3", "File3-1-6.mp3",
                "File3-1-7.mp3", "File3-1-8.mp3", "File3-1-9.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    ///////////////////////////////////////////////////////////
    // フォルダファイルリストのKeywordSearch-サブフォルダ含む
    ///////////////////////////////////////////////////////////
    // ルート指定-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Root_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File1-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-1-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // ルート指定-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Root_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3",
                "File1-1-1.mp3", "File1-1-2.mp3",
                "File1-2-1.mp3", "File1-2-2.mp3", "File1-2-3.mp3",
                "File2-0-1.mp3", "File2-0-2.mp3",
                "File2-1-1.mp3", "File2-1-2.mp3", "File2-1-3.mp3",
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3", "File3-0-4.mp3", "File3-0-5.mp3",
                "File3-0-6.mp3", "File3-0-7.mp3", "File3-0-8.mp3", "File3-0-9.mp3",
                "File3-1-1.mp3", "File3-1-10.mp3", "File3-1-11.mp3", "File3-1-12.mp3", "File3-1-13.mp3",
                "File3-1-2.mp3", "File3-1-3.mp3", "File3-1-4.mp3", "File3-1-5.mp3", "File3-1-6.mp3",
                "File3-1-7.mp3", "File3-1-8.mp3", "File3-1-9.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder1_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(6);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File1-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-1-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder1_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(6);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File1-1-1.mp3", "File1-1-2.mp3",
                "File1-2-1.mp3", "File1-2-2.mp3", "File1-2-3.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder2)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder2_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(7);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File2-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File2-1-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder2)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder2_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(7);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File2-0-1.mp3", "File2-0-2.mp3",
                "File2-1-1.mp3", "File2-1-2.mp3", "File2-1-3.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }


    // 第1階層指定(Folder3)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder3_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(8);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File3-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File3-1-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第1階層指定(Folder3)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder3_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(8);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "File3-0-1.mp3", "File3-0-2.mp3", "File3-0-3.mp3", "File3-0-4.mp3", "File3-0-5.mp3",
                "File3-0-6.mp3", "File3-0-7.mp3", "File3-0-8.mp3", "File3-0-9.mp3",
                "File3-1-1.mp3", "File3-1-10.mp3", "File3-1-11.mp3", "File3-1-12.mp3", "File3-1-13.mp3",
                "File3-1-2.mp3", "File3-1-3.mp3", "File3-1-4.mp3", "File3-1-5.mp3", "File3-1-6.mp3",
                "File3-1-7.mp3", "File3-1-8.mp3", "File3-1-9.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-1)-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder11_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(9);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "File1-1-1.mp3");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File1-1-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // 第2階層指定(Folder1-1)-部分一致
    @Test
    public void findFolderFileKeywordSearchListTest_AllFile_Folder11_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(9);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findAllFileKeywordSearchList(token, "F");
        mContentManager.tearDownAllFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("File1-1-1.mp3", "File1-1-2.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    /////////////////////////
    // 連続実行
    /////////////////////////
    @Test
    public void findFolderFileKeywordSearchListTestt_Continuous_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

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
        assertThat(actualTitles1, is(equalTo(matcherTitles1)));

        List<String> actualTitles2 = mKeywordSearchTestUtil.createFolderFileTitles(items2);
        List<String> matcherTitles2 = new ArrayList<>(Arrays.asList(
                "Folder1", "Folder2", "Folder3"));
        assertThat(actualTitles2, is(equalTo(matcherTitles2)));

        List<String> actualTitles3 = mKeywordSearchTestUtil.createFolderFileTitles(items3);
        List<String> matcherTitles3 = new ArrayList<>(Arrays.asList(
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3"));
        assertThat(actualTitles3, is(equalTo(matcherTitles3)));
    }

    /////////////////////////
    // 最大リスト件数
    /////////////////////////
    // ルート指定-完全一致
    @Test
    public void findFolderFileKeywordSearchListTest_MaxTest_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(31);
        mKeywordSearchTestUtil.addMaxFolderFileContents31(mContentManager, DEFAULT_VOLUME_ID, DEFAULT_VOLUME_PATH);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        assertThat(items.size(), is(equalTo(100)));
    }

    /////////////////////////
    // 複数Volumeマウント時
    /////////////////////////
    // Volume1指定
    @Test
    public void findFolderFileKeywordSearchListTest_MultiVolume1() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);
        // volume2生成
        mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "Folder1", "Folder2", "Folder3",
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // Volume2指定
    @Test
    public void findFolderFileKeywordSearchListTest_MultiVolume2() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);
        // volume2生成
        mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(storageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "F");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList(
                "Folder1", "Folder2", "Folder3",
                "File0-0-1.mp3", "File0-0-2.mp3", "File0-0-3.mp3", "File0-0-4.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    /////////////////////////
    // スキャン中
    /////////////////////////
    // FolderFileスキャン中
    // 要メンテ (単体では成功しているため、他の試験のtearDownが悪いように見える)  @Test
    public void findFolderFileKeywordSearchListTest_ScanProgress_001() throws Exception {

        // スキャン待ち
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
        new SubscriberTestUtil()
                .mountWait(mountCounter)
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
                .subscribe(mContentManager);

        // volume2生成（スキャン処理を遅延させるため、別スレッドで実行）
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    sleep(6000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
            }
        }).start();
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(storageVolumeId, folderFileListItemId);

        // 結果確認
        assertThat(token, is(equalTo(null)));
    }

    // FolderFileスキャン完了
    @Test
    public void findFolderFileKeywordSearchListTest_ScanProgress_002() throws Exception {

        // スキャン待ち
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
        new SubscriberTestUtil()
                .mountWait(mountCounter)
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
                .subscribe(mContentManager);

        // volume2生成（スキャン処理を遅延させるため、別スレッドで実行）
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
            }
        }).start();
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        metaDataScanWait.await();

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(storageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File0-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File0-0-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    // スキャン完了
    @Test
    public void findFolderFileKeywordSearchListTest_ScanProgress_003() throws Exception {

        // スキャン待ち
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
        new SubscriberTestUtil()
                .mountWait(mountCounter)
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
                .subscribe(mContentManager);

        // volume2生成（スキャン処理を遅延させるため、別スレッドで実行）
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
            }
        }).start();
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // スキャン完了まで待機
        folderFileScanWait.await();
        metaDataScanWait.await();
        coverArtScanWait.await();
        scanCompleteWait.await();

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(storageVolumeId, folderFileListItemId);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File0-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Collections.singletonList("File0-0-1.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    //////////////////////////////////////////
    // データベース更新-フォルダファイル削除
    //////////////////////////////////////////
    // 指定トークン削除
    @Test
    public void findFolderFileKeywordSearchListTest_DeleteData_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId1 = new FolderFileListItem.Id(1);
        FolderFileListItem.Id folderFileListItemId2 = new FolderFileListItem.Id(7);

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId1);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId2);
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "File0-0-1.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "File2-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, is(equalTo(Collections.<FolderFileListItem>emptyList())));
        List<String> actualTitles2 = mKeywordSearchTestUtil.createFolderFileTitles(items2);
        List<String> matcherTitles2 = new ArrayList<>(Collections.singletonList("File2-0-1.mp3"));
        assertThat(actualTitles2, is(equalTo(matcherTitles2)));
    }

    // 指定Volume削除
    @Test
    public void findFolderFileKeywordSearchListTest_DeleteData_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId1 = new FolderFileListItem.Id(1);
        FolderFileListItem.Id folderFileListItemId2 = new FolderFileListItem.Id(7);
        // volume2生成
        mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId1);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(storageVolumeId, folderFileListItemId2);
        mContentManager.removeVolume(DEFAULT_VOLUME_ID);
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "File0-0-1.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "File2-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, is(equalTo(Collections.<FolderFileListItem>emptyList())));
        List<String> actualTitles2 = mKeywordSearchTestUtil.createFolderFileTitles(items2);
        List<String> matcherTitles2 = new ArrayList<>(Collections.singletonList("File2-0-1.mp3"));
        assertThat(actualTitles2, is(equalTo(matcherTitles2)));
    }

    // システムリセット
    @Test
    public void findFolderFileKeywordSearchListTest_DeleteData_003() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId1 = new FolderFileListItem.Id(1);
        FolderFileListItem.Id folderFileListItemId2 = new FolderFileListItem.Id(7);

        // テスト実行
        FolderFileKeywordSearchToken token1 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId1);
        FolderFileKeywordSearchToken token2 = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId2);
        mContentManager.systemReset();
        List<FolderFileListItem> items1 = mContentManager.findFolderFileKeywordSearchList(token1, "File0-0-1.mp3");
        List<FolderFileListItem> items2 = mContentManager.findFolderFileKeywordSearchList(token2, "File2-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token1);
        mContentManager.tearDownFolderFileKeywordSearch(token2);

        // 結果確認
        assertThat(items1, is(equalTo(Collections.<FolderFileListItem>emptyList())));
        assertThat(items2, is(equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    //////////////////////////////////////////
    // データベース更新-フォルダファイル更新
    //////////////////////////////////////////
    @Test
    public void findFolderFileKeywordSearchListTest_UpdateData_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(31);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        List<FolderFileContent> folder31Entities = new ArrayList<>();
        folder31Entities.add(new FolderFileContent(FolderFileKind.FILE, "NewFile0-0-1.mp3", 1234567, 100, "/Folder3/Folder3-1/NewFile0-0-1.mp3", DEFAULT_VOLUME_PATH + "/Folder3/Folder3-1"));
        folder31Entities.add(new FolderFileContent(FolderFileKind.FILE, "NewFile0-0-2.mp3", 1234567, 100, "/Folder3/Folder3-1/NewFile0-0-1.mp3", DEFAULT_VOLUME_PATH + "/Folder3/Folder3-1"));
        mContentManager.addFolderFileContents(DEFAULT_VOLUME_ID, folder31Entities, false);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "NewFile");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        List<String> actualTitles = mKeywordSearchTestUtil.createFolderFileTitles(items);
        List<String> matcherTitles = new ArrayList<>(Arrays.asList("NewFile0-0-1.mp3", "NewFile0-0-2.mp3"));
        assertThat(actualTitles, is(equalTo(matcherTitles)));
    }

    /////////////////////////////////////////////////////////
    // 異常系-フォルダファイルリストのkeywordSearch開始失敗
    /////////////////////////////////////////////////////////
    // デバイスがnull
    @Test(expected=NullPointerException.class)
    public void findFolderFileKeywordSearchListTest_ErrorStart_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        mContentManager.setUpFolderFileKeywordSearch(null, folderFileListItemId);
    }

    // デバイスがアンマウント
    @Test
    public void findFolderFileKeywordSearchListTest_ErrorStart_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);
        mContentManager.removeVolume(DEFAULT_VOLUME_ID);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);

        // 結果確認
        assertThat(token, is(equalTo(null)));
    }

    // デバイス未指定
    @Test
    public void findFolderFileKeywordSearchListTest_ErrorStart_003() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);
        StorageVolumeInfo.Id unknownStorageVolumeId = new StorageVolumeInfo.Id("");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(unknownStorageVolumeId, folderFileListItemId);

        // 結果確認
        assertThat(token, is(equalTo(null)));
    }

    // 不正なデバイスを指定
    @Test
    public void findFolderFileKeywordSearchListTest_ErrorStart_004() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);
        StorageVolumeInfo.Id unknownStorageVolumeId = new StorageVolumeInfo.Id("VOLUME3");

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(unknownStorageVolumeId, folderFileListItemId);

        // 結果確認
        assertThat(token, is(equalTo(null)));
    }

    // no contents
    @Test
    public void findFolderFileKeywordSearchListTest_ErrorStart_005() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");
        // Volume追加
        mContentManager.addVolume("VOLUME2", "volume2", MediaKind.USB, "/Storage/Volume2", "", "");
        // FolderFileScan開始
        mContentManager.updateScanStatus("VOLUME2", ScanStatus.FOLDEFFILE);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(storageVolumeId, folderFileListItemId);

        // 結果確認
        assertThat(token, is(equalTo(null)));
    }

    // フォルダファイルIDがnull
    @Test(expected=NullPointerException.class)
    public void findFolderFileKeywordSearchListTest_ErrorStart_006() {

        // テスト実行
        mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, null);
    }

    // 不正なフォルダファイルIDを指定
    @Test
    public void findFolderFileKeywordSearchListTest_ErrorStart_007() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(999);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);

        // 結果確認
        assertThat(token, is(equalTo(null)));
    }

    // ファイルIDを指定
    @Test(expected=IllegalArgumentException.class)
    public void findFolderFileKeywordSearchListTest_ErrorStart_008() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(5);

        // テスト実行
        mContentManager.setUpAllFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
    }

    ///////////////////////////////////////////////////////////////
    // 異常系-フォルダファイルリストのkeywordSearchリスト取得失敗
    ///////////////////////////////////////////////////////////////
    // トークンがnull
    @Test(expected=NullPointerException.class)
    public void findFolderFileKeywordSearchListTest_ErrorFind_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        mContentManager.findFolderFileKeywordSearchList(null, "File0-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);
    }

    // keywordがnull
    @Test(expected=NullPointerException.class)
    public void findFolderFileKeywordSearchListTest_ErrorFind_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        mContentManager.findFolderFileKeywordSearchList(token, null);
        mContentManager.tearDownFolderFileKeywordSearch(token);
    }

    // keywordが0文字
    @Test(expected=IllegalArgumentException.class)
    public void findFolderFileKeywordSearchListTest_ErrorFind_003() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        mContentManager.findFolderFileKeywordSearchList(token, "");
        mContentManager.tearDownFolderFileKeywordSearch(token);
    }

    // setUpFolderFileKeywordSearch未実行
    @Test
    public void findFolderFileKeywordSearchListTest_ErrorFind_004() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = new FolderFileKeywordSearchToken(mStorageVolumeId, folderFileListItemId, FolderFileKeywordSearchType.FOLDERFILE);
        List<FolderFileListItem> items = mContentManager.findFolderFileKeywordSearchList(token, "File0-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(token);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<FolderFileListItem>emptyList())));
    }

    /////////////////////////////////////////////////////////
    // 異常系-フォルダファイルリストのkeywordSearch終了失敗
    /////////////////////////////////////////////////////////
    // トークンがnull
    @Test(expected=NullPointerException.class)
    public void findFolderFileKeywordSearchListTest_ErrorEnd_001() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = mContentManager.setUpFolderFileKeywordSearch(mStorageVolumeId, folderFileListItemId);
        mContentManager.findFolderFileKeywordSearchList(token, "File0-0-1.mp3");
        mContentManager.tearDownFolderFileKeywordSearch(null);
    }

    // setUpFolderFileKeywordSearch未実行
    @Test
    public void findFolderFileKeywordSearchListTest_ErrorEnd_002() {

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // テスト実行
        FolderFileKeywordSearchToken token = new FolderFileKeywordSearchToken(mStorageVolumeId, folderFileListItemId, FolderFileKeywordSearchType.FOLDERFILE);
        mContentManager.tearDownFolderFileKeywordSearch(token);
    }
}
