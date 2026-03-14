/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager.FOLDERFILELIST_ROOT_ID;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class IntegrationFolderFileListTest {
    private ContentManagerImpl  mContentManager;
    private Locale mLocale = new Locale("en", "US");
    private Context mContext = InstrumentationRegistry.getTargetContext();
    private String mVolumeId = "VOLUME1";
    private String mMountPath = "/Storage/Volume1";
    private StorageVolumeInfo.Id mStorageVolumeId = new StorageVolumeInfo.Id(mVolumeId);

    private List<FolderFileContent> rootFolderEntities = new ArrayList<FolderFileContent>(){
        {
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-1.mp3", 1234567, 100, "/File0-0-1.mp3", "")); // 2
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-2.mp3", 1234567, 100, "/File0-0-2.mp3", "")); // 3
            add(new FolderFileContent(FolderFileKind.FILE, "File0-0-3.mp3", 1234567, 100, "/File0-0-3.mp3", "")); // 4
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1", 1234567, 0, "/Folder1", "")); // 5
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2", 1234567, 0, "/Folder2", "")); // 6
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder3", 1234567, 0, "/Folder3", "")); // 7
        }
    };

    private List<FolderFileContent> folder1Entities = new ArrayList<FolderFileContent>(){
        {
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-1", 1234567, 0, "/Folder1/Folder1-1", "")); // 8
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-2", 1234567, 0, "/Folder1/Folder1-2", "")); // 9
        }
    };

    private List<FolderFileContent> folder11Entities = new ArrayList<FolderFileContent>(){
        {
            add(new FolderFileContent(FolderFileKind.FILE, "File1-1-1.mp3", 1234567, 100, "/Folder1/Folder1-1/File1-1-1.mp3", "")); // 10
            add(new FolderFileContent(FolderFileKind.FILE, "File1-1-2.mp3", 1234567, 100, "/Folder1/Folder1-1/File1-1-2.mp3", "")); // 11
        }
    };
    private List<FolderFileContent> folder12Entities = new ArrayList<FolderFileContent>(){
        {
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-1.mp3", 1234567, 100, "/Folder1/Folder1-2/File1-2-1.mp3", "")); // 12
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-2.mp3", 1234567, 100, "/Folder1/Folder1-2/File1-2-2.mp3", "")); // 13
            add(new FolderFileContent(FolderFileKind.FILE, "File1-2-3.mp3", 1234567, 100, "/Folder1/Folder1-2/File1-2-3.mp3", "")); // 14
        }
    };
    private List<FolderFileContent> folder2Entities = new ArrayList<FolderFileContent>(){
        {
            add(new FolderFileContent(FolderFileKind.FILE, "File2-0-1.mp3", 1234567, 100, "/Folder2/File2-0-1.mp3", "")); // 15
            add(new FolderFileContent(FolderFileKind.FILE, "File2-0-2.mp3", 1234567, 100, "/Folder2/File2-0-2.mp3", "")); // 16
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2-1", 1234567, 0, "/Folder2/Folder2-1", "")); // 17
        }
    };
    private List<FolderFileContent> folder21Entities = new ArrayList<FolderFileContent>(){
        {
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-1.mp3", 1234567, 100, "/Folder2/Folder2-1/File2-1-1.mp3", "")); // 18
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-2.mp3", 1234567, 100, "/Folder2/Folder2-1/File2-1-2.mp3", "")); // 19
            add(new FolderFileContent(FolderFileKind.FILE, "File2-1-3.mp3", 1234567, 100, "/Folder2/Folder2-1/File2-1-3.mp3", "")); // 20
        }
    };
    private List<FolderFileContent> folder3Entities = new ArrayList<FolderFileContent>(){
        {
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-1.mp3", 1234567, 100, "/Folder3/File3-0-1.mp3", "")); // 21
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-2.mp3", 1234567, 100, "/Folder3/File3-0-2.mp3", "")); // 22
            add(new FolderFileContent(FolderFileKind.FILE, "File3-0-3.mp3", 1234567, 100, "/Folder3/File3-0-3.mp3", "")); // 23
        }
    };

    // StorageVolumeDatabase Factory
    private @NonNull
    StorageVolumeDatabase.Factory mStorageVolumeDatabaseFactory = new StorageVolumeDatabase.Factory() {

        /**
         * create StorageVolumeDatabase.
         *
         * @return StorageVolumeDatabase
         */
        @Override
        public StorageVolumeDatabase createDatabase(String name) {
            StorageVolumeDatabase database  = new StorageVolumeDatabase(mContext, mLocale, null);
            return database;
        }
    };

    // MediaContentDatabase Factory
    private @NonNull
    MediaContentDatabase.Factory mMediaContentDatabaseFactory = new MediaContentDatabase.Factory() {

        /**
         * create StorageVolumeDatabase.
         *
         * @return StorageVolumeDatabase
         */
        @Override
        public MediaContentDatabase createDatabase(String name) {
            MediaContentDatabase  database  = new MediaContentDatabase(mContext, mLocale, null);
            return database;
        }
        @Override
        public void closeDataBase(MediaContentDatabase db) {
            db.close();
        }
    };

    List<FolderFileContent>  updateParenPathOfFolderFileContents(List<FolderFileContent> folderFileContents, String parentPath) {
        List<FolderFileContent> ret = new ArrayList<>();
        for (FolderFileContent c : folderFileContents) {
            ret.add(new FolderFileContent(c.getFolderFileKind(), c.getFolderFileName(), c.getModDate(), c.getFileSize(), c.getPathWithoutMountPath(), parentPath));
        }
        return ret;
    }

    @Before
    public void setUp() throws Exception {
        mContentManager = new ContentManagerImpl();
        mContentManager.setDatabaseFactory(mStorageVolumeDatabaseFactory);
        mContentManager.setMediaContentDatabaseFactory(mMediaContentDatabaseFactory);
        mContentManager.start(mContext, mLocale);

        mContentManager.addVolume(mVolumeId, "Volume1", MediaKind.USB, mMountPath, "", "");

        mContentManager.updateScanStatus(mVolumeId, ScanStatus.FOLDEFFILE);
        mContentManager.addFolderFileContents(mVolumeId, updateParenPathOfFolderFileContents(rootFolderEntities, mMountPath), false);
        mContentManager.addFolderFileContents(mVolumeId, updateParenPathOfFolderFileContents(folder1Entities, mMountPath + "/Folder1"), false);
        mContentManager.addFolderFileContents(mVolumeId, updateParenPathOfFolderFileContents(folder11Entities, mMountPath + "/Folder1/Folder1-1"), false);
        mContentManager.addFolderFileContents(mVolumeId, updateParenPathOfFolderFileContents(folder12Entities, mMountPath + "/Folder1/Folder1-2"), false);
        mContentManager.addFolderFileContents(mVolumeId, updateParenPathOfFolderFileContents(folder2Entities, mMountPath + "/Folder2"), false);
        mContentManager.addFolderFileContents(mVolumeId, updateParenPathOfFolderFileContents(folder21Entities, mMountPath + "/Folder2/Folder2-1"), false);
        mContentManager.addFolderFileContents(mVolumeId, updateParenPathOfFolderFileContents(folder3Entities, mMountPath + "/Folder3"), false);

        mContentManager.updateScanStatus(mVolumeId, ScanStatus.METADATA);
    }

    @After
    public void tearDown() throws Exception {
    }

    /**
     * FolderFileList試験01.
     * ・フォルダファイル件数取得
     * ・指定デバイス正常
     * ・ROOT指定
     *
     * @throws Exception
     */
    @Test
    public void findFolderFileListItemNum_001() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        int expectedFolderFileNum = rootFolderEntities.size();

        //◆手順
        //FolderFileListItem.Id listId = new FolderFileListItem.Id(FOLDERFILELIST_ROOT_ID)
        int folderFileNum = mContentManager.findFolderFileListItemNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);

        //◆規格
        assertThat(folderFileNum, is(expectedFolderFileNum));
    }

    /**
     * FolderFileList試験02.
     * ・フォルダファイル件数取得
     * ・指定デバイス正常
     * ・フォルダ指定
     *
     * @throws Exception
     */
    @Test
    public void findFolderFileListItemNum_002() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        int expectedFolderFileNum = folder2Entities.size();

        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(6);
        int folderFileNum = mContentManager.findFolderFileListItemNum(mStorageVolumeId, listId);

        //◆規格
        assertThat(folderFileNum, is(expectedFolderFileNum));
    }

    /**
     * FolderFileList試験03.
     * ・フォルダファイル件数取得エラー
     * ・指定Volume不正
     */
    @Test(expected = NullPointerException.class)
    public void findFolderFileListItemNum_Error_001() throws Exception {
        //◆手順
        int file_num = mContentManager.findFolderFileListItemNum(null,FOLDERFILELIST_ROOT_ID);
    }

    /**
     * FolderFileList試験04.
     * ・フォルダファイル件数取得エラー
     * ・指定FolderFileID = null
     */
    @Test(expected = NullPointerException.class)
    public void findFolderFileListItemNum_Error_002() throws Exception {
        //◆手順
        int file_num = mContentManager.findFolderFileListItemNum(mStorageVolumeId,null);
    }

    /**
     * FolderFileList試験05.
     * ・フォルダファイル件数取得エラー
     * ・指定FolderFileID不正
     */
    @Test(expected=IllegalArgumentException.class)
    public void findFolderFileListItemNum_Error_003() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        StorageVolumeInfo.Id volumeId = new StorageVolumeInfo.Id("1");
        FolderFileListItem.Id listId = new FolderFileListItem.Id(2);
        int file_num = mContentManager.findFolderFileListItemNum(mStorageVolumeId, listId);
    }

    /**
     * FolderFileList試験06.
     * ・フォルダファイル件数取得エラー
     * ・指定VolumeID不正
     *
     * @throws Exception
     */
    @Test
    public void findFolderFileListItemNum_Error_004() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        StorageVolumeInfo.Id volumeId = new StorageVolumeInfo.Id("VOLUME2");
        FolderFileListItem.Id listId = new FolderFileListItem.Id(6);
        int file_num = mContentManager.findFolderFileListItemNum(volumeId, listId);

        //◆規格
        assertEquals(file_num,0);
    }

    /**
     * FolderFileList試験07.
     * ・フォルダファイルリスト取得
     * ・指定デバイス正常
     * ・ROOT指定
     * ・指定件数 <= リスト件数
     *
     * @throws Exception
     */
    @Test
    public void findFolderFileListItems_001() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        Collections.sort(rootFolderEntities);
        List<String> expectedFolderFileNames = new ArrayList<>();
        List<Integer> expectedFolderFileKinds = new ArrayList<>();
        for (FolderFileContent folderFileContent : rootFolderEntities) {
            expectedFolderFileNames.add(folderFileContent.getFolderFileName());
            expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
        }

        //◆手順
        //FolderFileListItem.Id listId = new FolderFileListItem.Id(FOLDERFILELIST_ROOT_ID)
        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId, FOLDERFILELIST_ROOT_ID,1,6);

        List<String> actualFolderFileNames = new ArrayList<>();
        List<Integer> actualFolderFileKinds = new ArrayList<>();
        for (FolderFileListItem folderFileListItem : lists) {
            actualFolderFileNames.add(folderFileListItem.getTitle());
            actualFolderFileKinds.add(folderFileListItem.getFolderFileKind());
        }

        //◆規格
        assertThat(lists.size(), is(rootFolderEntities.size()));


        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNames)));
        assertThat(actualFolderFileKinds, is(equalTo(expectedFolderFileKinds)));
    }

    /**
     * FolderFileList試験08.
     * ・フォルダファイルリスト取得
     * ・指定デバイス正常
     * ・ROOT指定
     * ・指定件数 > リスト件数
     *
     * @throws Exception
     */
    @Test
    public void findFolderFileListItems_002() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        Collections.sort(rootFolderEntities);
        List<String> expectedFolderFileNames = new ArrayList<>();
        List<Integer> expectedFolderFileKinds = new ArrayList<>();
        for (FolderFileContent folderFileContent : rootFolderEntities) {
            expectedFolderFileNames.add(folderFileContent.getFolderFileName());
            expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
        }

        //◆手順
        //FolderFileListItem.Id listId = new FolderFileListItem.Id(FOLDERFILELIST_ROOT_ID)
        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId, FOLDERFILELIST_ROOT_ID,1,100);

        List<String> actualFolderFileNames = new ArrayList<>();
        List<Integer> actualFolderFileKinds = new ArrayList<>();
        for (FolderFileListItem folderFileListItem : lists) {
            actualFolderFileNames.add(folderFileListItem.getTitle());
            actualFolderFileKinds.add(folderFileListItem.getFolderFileKind());
        }

        //◆規格
        //◆規格
        assertThat(lists.size(), is(rootFolderEntities.size()));


        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNames)));
        assertThat(actualFolderFileKinds, is(equalTo(expectedFolderFileKinds)));
    }

    /**
     * FolderFileList試験09.
     * ・フォルダファイルリスト取得
     * ・指定デバイス正常
     * ・フォルダ指定
     *
     * @throws Exception
     */
    @Test
    public void findFolderFileListItems_003() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        Collections.sort(folder2Entities);
        List<String> expectedFolderFileNames = new ArrayList<>();
        List<Integer> expectedFolderFileKinds = new ArrayList<>();
        for (FolderFileContent folderFileContent : folder2Entities) {
            expectedFolderFileNames.add(folderFileContent.getFolderFileName());
            expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
        }
        List<String> expectedFolderFileNameSubList = expectedFolderFileNames.subList(1, 3);
        List<Integer> expectedFolderFileKindSubList = expectedFolderFileKinds.subList(1, 3);

        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(6);
        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId, listId,2,2);

        List<String> actualFolderFileNames = new ArrayList<>();
        List<Integer> actualFolderFileKinds = new ArrayList<>();
        for (FolderFileListItem folderFileListItem : lists) {
            actualFolderFileNames.add(folderFileListItem.getTitle());
            actualFolderFileKinds.add(folderFileListItem.getFolderFileKind());
        }

        //◆規格
        assertThat(lists.size(), is(expectedFolderFileNameSubList.size()));

        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNameSubList)));
        assertThat(actualFolderFileKinds, is(equalTo(expectedFolderFileKindSubList)));
    }

    /**
     * FolderFileList試験10.
     * ・フォルダファイルリスト取得エラー
     * ・指定デバイス = null
     */
    @Test(expected = NullPointerException.class)
    public void findFolderFileListItems_Error_001() throws Exception {
        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(6);
        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(null, listId,2,2);
    }

    /**
     * FolderFileList試験11.
     * ・フォルダファイルリスト取得エラー
     * ・FolderFileID = null
     */
    @Test(expected = NullPointerException.class)
    public void findFolderFileListItems_Error_002() throws Exception {
        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(6);
        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId,null,2,2);
    }

    /**
     * FolderFileList試験12.
     * ・フォルダファイルリスト取得エラー
     * ・開始位置異常
     */
    @Test(expected = IllegalArgumentException.class)
    public void findFolderFileListItems_Error_003() throws Exception {
        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(6);
        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId, listId,0,2);
    }

    /**
     * FolderFileList試験13.
     * ・フォルダファイルリスト取得エラー
     * ・取得件数異常
     */
    @Test(expected = IllegalArgumentException.class)
    public void findFolderFileListItems_Error_004() throws Exception {
        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(6);
        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId, listId,2,-1);
    }

    /**
     * FolderFileList試験14.
     * ・フォルダファイルリスト取得エラー
     * ・FolderFileID異常
     */
    @Test(expected = IllegalArgumentException.class)
    public void findFolderFileListItems_Error_005() throws Exception {

        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(2);
        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId, listId,2,2);
    }

    /**
     * FolderFileList試験15.
     * ・フォルダファイルリスト取得エラー
     * ・指定デバイス異常
     */
    @Test
    public void findFolderFileListItems_Error_006() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        StorageVolumeInfo.Id volumeId = new StorageVolumeInfo.Id("VOLUME2");
        //FolderFileListItem.Id listId = new FolderFileListItem.Id(2);
        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(volumeId, FOLDERFILELIST_ROOT_ID,1,10);

        //◆規格
        assertEquals(lists.size(),0);
    }

    /**
     * FolderFileList試験16.
     * ・ファイル件数取得
     * ・指定デバイス正常
     * ・ROOT指定
     *
     * @throws Exception
     */
    @Test
    public void findFileNum_001() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        int file_num = mContentManager.findFileNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);

        //◆規格
        assertEquals(file_num,16);
    }

    /**
     * FolderFileList試験17.
     * ・ファイル件数取得
     * ・指定デバイス正常
     * ・フォルダ指定
     *
     * @throws Exception
     */
    @Test
    public void findFileNum_002() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(5);
        int file_num = mContentManager.findFileNum(mStorageVolumeId, listId);

        //◆規格
        assertEquals(file_num,5);
    }

    /**
     * FolderFileList試験18.
     * ・ファイル件数取得エラー
     * ・指定デバイス=null
     */
    @Test(expected = NullPointerException.class)
    public void findFileNum_Error_001(){
        //◆手順
        int file_num = mContentManager.findFileNum(null, FOLDERFILELIST_ROOT_ID);
    }

    /**
     * FolderFileList試験19.
     * ・ファイル件数取得エラー
     * ・FolderFileId=null
     */
    @Test(expected = NullPointerException.class)
    public void findFileNum_Error_002(){
        //◆手順
        int file_num = mContentManager.findFileNum(mStorageVolumeId,null);
    }

    /**
     * FolderFileList試験20.
     * ・ファイル件数取得エラー
     * ・FolderFileId不正
     */
    @Test(expected = IllegalArgumentException.class)
    public void findFileNum_Error_003() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(2);
        int file_num = mContentManager.findFileNum(mStorageVolumeId, listId);
    }

    /**
     * FolderFileList試験21.
     * ・ファイル件数取得エラー
     * ・指定デバイス不正
     */
    @Test
    public void findFileNum_Error_04() throws Exception {
        //◆前提
        // マウントデバイスあり
        // ・Volume情報
        // Id = 1
        // FolderFileスキャン完了
        // FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        StorageVolumeInfo.Id volumeId = new StorageVolumeInfo.Id("VOLUME2");
        FolderFileListItem.Id listId = new FolderFileListItem.Id(5);
        int file_num = mContentManager.findFileNum(volumeId, listId);

        //◆規格
        assertEquals(file_num,0);
    }

    /**
     * FolderFileList試験22.
     * ・ファイルリスト取得
     * ・指定デバイス正常
     * ・ROOT指定
     * ・指定件数 <= リスト件数
     *
     *  @throws Exception
     */
    @Test
    public void findFileList_001() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        Collections.sort(rootFolderEntities);
        Collections.sort(folder1Entities);
        Collections.sort(folder11Entities);
        Collections.sort(folder12Entities);
        Collections.sort(folder2Entities);
        Collections.sort(folder21Entities);
        Collections.sort(folder3Entities);

        List<String> expectedFolderFileNames = new ArrayList<>();
        List<Integer> expectedFolderFileKinds = new ArrayList<>();
        for (FolderFileContent folderFileContent : rootFolderEntities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder1Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder11Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder12Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder2Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder21Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder3Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }

        //◆手順
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, 16);

        List<String> actualFolderFileNames = new ArrayList<>();
        List<Integer> actualFolderFileKinds = new ArrayList<>();
        for (FolderFileListItem folderFileListItem : lists) {
            actualFolderFileNames.add(folderFileListItem.getTitle());
            actualFolderFileKinds.add(folderFileListItem.getFolderFileKind());
        }

        //◆規格
        assertThat(lists.size(), is(expectedFolderFileNames.size()));

        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNames)));
        assertThat(actualFolderFileKinds, is(equalTo(expectedFolderFileKinds)));
    }

    /**
     * FolderFileList試験23.
     * ・ファイルリスト取得
     * ・指定デバイス正常
     * ・ROOT指定
     * ・指定件数 > リスト件数
     *
     *  @throws Exception
     */
    @Test
    public void findFileList_002() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        Collections.sort(rootFolderEntities);
        Collections.sort(folder1Entities);
        Collections.sort(folder11Entities);
        Collections.sort(folder12Entities);
        Collections.sort(folder2Entities);
        Collections.sort(folder21Entities);
        Collections.sort(folder3Entities);

        List<String> expectedFolderFileNames = new ArrayList<>();
        List<Integer> expectedFolderFileKinds = new ArrayList<>();
        for (FolderFileContent folderFileContent : rootFolderEntities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder1Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder11Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder12Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder2Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder21Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder3Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }

        List<String> expectedFolderFileNameSubList = expectedFolderFileNames.subList(5, 10);
        List<Integer> expectedFolderFileKindSubList = expectedFolderFileKinds.subList(5, 10);


        //◆手順
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 6, 5);

        List<String> actualFolderFileNames = new ArrayList<>();
        List<Integer> actualFolderFileKinds = new ArrayList<>();
        for (FolderFileListItem folderFileListItem : lists) {
            actualFolderFileNames.add(folderFileListItem.getTitle());
            actualFolderFileKinds.add(folderFileListItem.getFolderFileKind());
        }

        //◆規格
        assertThat(lists.size(), is(expectedFolderFileNameSubList.size()));

        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNameSubList)));
        assertThat(actualFolderFileKinds, is(equalTo(expectedFolderFileKindSubList)));
    }

    /**
     * FolderFileList試験24.
     * ・ファイルリスト取得
     * ・指定デバイス正常
     * ・フォルダ指定
     *
     *  @throws Exception
     */
    @Test
    public void findFileList_003() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        Collections.sort(rootFolderEntities);
        Collections.sort(folder1Entities);
        Collections.sort(folder11Entities);
        Collections.sort(folder12Entities);
        Collections.sort(folder2Entities);
        Collections.sort(folder21Entities);
        Collections.sort(folder3Entities);

        List<String> expectedFolderFileNames = new ArrayList<>();
        List<Integer> expectedFolderFileKinds = new ArrayList<>();
        for (FolderFileContent folderFileContent : rootFolderEntities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder1Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder11Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder12Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder2Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder21Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder3Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }

        //◆手順
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, 100);

        List<String> actualFolderFileNames = new ArrayList<>();
        List<Integer> actualFolderFileKinds = new ArrayList<>();
        for (FolderFileListItem folderFileListItem : lists) {
            actualFolderFileNames.add(folderFileListItem.getTitle());
            actualFolderFileKinds.add(folderFileListItem.getFolderFileKind());
        }

        //◆規格
        assertThat(lists.size(), is(expectedFolderFileNames.size()));

        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNames)));
        assertThat(actualFolderFileKinds, is(equalTo(expectedFolderFileKinds)));
    }

    /**
     * FolderFileList試験25.
     * ・ファイルリスト取得
     * ・指定デバイス正常
     * ・ファイル指定
     *
     *  @throws Exception
     */
    @Test
    public void findFileList_004() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        Collections.sort(folder1Entities);
        Collections.sort(folder11Entities);
        Collections.sort(folder12Entities);

        List<String> expectedFolderFileNames = new ArrayList<>();
        List<Integer> expectedFolderFileKinds = new ArrayList<>();
        for (FolderFileContent folderFileContent : folder1Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder11Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }
        for (FolderFileContent folderFileContent : folder12Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(folderFileContent.getFolderFileName());
                expectedFolderFileKinds.add(folderFileContent.getFolderFileKind());
            }
        }

        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(5);
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, listId, 1, 5);

        List<String> actualFolderFileNames = new ArrayList<>();
        List<Integer> actualFolderFileKinds = new ArrayList<>();
        for (FolderFileListItem folderFileListItem : lists) {
            actualFolderFileNames.add(folderFileListItem.getTitle());
            actualFolderFileKinds.add(folderFileListItem.getFolderFileKind());
        }

        //◆規格
        assertThat(lists.size(), is(expectedFolderFileNames.size()));

        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNames)));
        assertThat(actualFolderFileKinds, is(equalTo(expectedFolderFileKinds)));
    }

    /**
     * FolderFileList試験26.
     * ・ファイルリスト取得エラー
     * ・指定デバイス=null
     */
    @Test(expected = NullPointerException.class)
    public void findFileList_Error_001() throws Exception {
        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(1);
        List<FolderFileListItem> lists = mContentManager.findFileList(null,listId,2,2);
    }

    /**
     * FolderFileList試験27.
     * ・ファイルリスト取得エラー
     * ・FolderFileID=null
     */
    @Test(expected = NullPointerException.class)
    public void findFileList_Error_002() throws Exception {
        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(1);
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId,null,2,2);
    }

    /**
     * FolderFileList試験28.
     * ・ファイルリスト取得エラー
     * ・開始位置不正
     */
    @Test(expected = IllegalArgumentException.class)
    public void findFileList_Error_003() throws Exception {
        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(1);
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, listId,0,2);
    }

    /**
     * FolderFileList試験29.
     * ・ファイルリスト取得エラー
     * ・取得件数不正
     */
    @Test(expected = IllegalArgumentException.class)
    public void findFileList_Throws_004() throws Exception {
        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(1);
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, listId,2,-1);
    }

    /**
     * FolderFileList試験30.
     * ・ファイルリスト取得エラー
     * ・FolderFileId不正
     */
    @Test(expected = IllegalArgumentException.class)
    public void findFileList_Throws_005() throws Exception {
        //◆手順
        StorageVolumeInfo.Id volumeId = new StorageVolumeInfo.Id("1");
        FolderFileListItem.Id listId = new FolderFileListItem.Id(2);
        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, listId,2,2);
    }

    /**
     * FolderFileList試験31.
     * ・ファイルリスト取得エラー
     * ・指定デバイス不正
     */
    @Test
    public void findFileList_Error_015() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        StorageVolumeInfo.Id volumeId = new StorageVolumeInfo.Id("VOLUME2");
        List<FolderFileListItem> lists = mContentManager.findFileList(volumeId, FOLDERFILELIST_ROOT_ID,1,10);

        assertThat(lists.size(), is(0));
    }

    /**
     * FolderFileList試験32.
     * ・ファイルパス取得
     * ・ファイル選択
     *
     *  @throws Exception
     */
    @Test
    public void findFilePath_001() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(11);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, listId);

        //◆規格
        assertThat(filePath,is(equalTo(mMountPath + folder11Entities.get(1).getPathWithoutMountPath())));
    }

    /**
     * FolderFileList試験33.
     * ・ファイルパス取得エラー
     * ・指定デバイス=null
     */
    @Test(expected = NullPointerException.class)
    public void findFilePath_Error_001() throws Exception {
        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(11);
        String path = mContentManager.findFilePath(null, listId);
    }

    /**
     * FolderFileList試験34.
     * ・ファイルパス取得エラー
     * ・FolderFileID=null
     */
    @Test(expected = NullPointerException.class)
    public void findFilePath_Error_002() throws Exception {
        //◆手順
        String path = mContentManager.findFilePath(mStorageVolumeId, (FolderFileListItem.Id) null);
    }

    /**
     * FolderFileList試験35.
     * ・ファイルパス取得エラー
     * ・FolderFileID不正
     */
    @Test(expected = IllegalArgumentException.class)
    public void findFilePath_002() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //FolderFileスキャン結果が添付資料「FolderFileリストDB」であること

        //◆手順
        FolderFileListItem.Id listId = new FolderFileListItem.Id(5);
        String filePath = mContentManager.findFilePath(mStorageVolumeId, listId);
    }

    /**
     * FolderFileList試験36.
     * ・ファイルパスリスト（MetaDataScan用）件数取得
     * ・指定デバイス正常
     *
     * @throws Exception
     */
    @Test
    public void findFileNumForMetaDataScan_001() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了

        //◆手順
        int num  = mContentManager.findFileNumForMetaDataScan(mStorageVolumeId.getUuid());

        //◆規格
        assertThat(num, is(16));
    }

    /**
     * FolderFileList試験37.
     * ・ファイルパスリスト（MetaDataScan用）件数取得エラー
     * ・指定デバイス=null
     */
    @Test(expected = NullPointerException.class)
    public void findFileNumForMetaDataScan_Error_001() throws Exception {
        //◆手順
        int num  = mContentManager.findFileNumForMetaDataScan(null);
    }

    /**
     * FolderFileList試験38.
     * ・ファイルパスリスト（MetaDataScan用）取得
     * ・指定デバイス正常
     * ・取得件数 = 件数
     *
     * @throws Exception
     */
    @Test
    public void findFilePathsForMetaDataScan_001() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //取得件数 = 件数
        int num  = mContentManager.findFileNumForMetaDataScan(mStorageVolumeId.getUuid());

        //◆手順
        List<FilePath> pathLists  = mContentManager.findFilePathsForMetaDataScan( mStorageVolumeId.getUuid(), 0, num);

        //◆規格
        List<String> expectedFolderFileNames = new ArrayList<>();
        for (FolderFileContent folderFileContent : rootFolderEntities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder1Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder11Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder12Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder2Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder21Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder3Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }

        List<String> actualFolderFileNames = new ArrayList<>();
        for (FilePath filepath : pathLists) {
            actualFolderFileNames.add(filepath.getPath());
        }

        //◆規格
        assertThat(pathLists.size(), is(expectedFolderFileNames.size()));
        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNames)));

    }

    /**
     * FolderFileList試験39.
     * ・ファイルパスリスト（MetaDataScan用）取得
     * ・指定デバイス正常
     * ・取得件数 ＞ 件数
     *
     * @throws Exception
     */
    @Test
    public void findFilePathsForMetaDataScan_002() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //取得件数 ＞ 件数
        int num  = mContentManager.findFileNumForMetaDataScan(mStorageVolumeId.getUuid());

        //◆手順
        List<FilePath> pathLists  = mContentManager.findFilePathsForMetaDataScan( mStorageVolumeId.getUuid(), 0, num+1);

        //◆規格
        List<String> expectedFolderFileNames = new ArrayList<>();
        for (FolderFileContent folderFileContent : rootFolderEntities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder1Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder11Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder12Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder2Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder21Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }
        for (FolderFileContent folderFileContent : folder3Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
            }
        }

        List<String> actualFolderFileNames = new ArrayList<>();
        for (FilePath filepath : pathLists) {
            actualFolderFileNames.add(filepath.getPath());
        }

        //◆規格
        assertThat(pathLists.size(), is(expectedFolderFileNames.size()));
        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNames)));

    }

    /**
     * FolderFileList試験40.
     * ・ファイルパスリスト（MetaDataScan用）取得
     * ・指定デバイス正常
     * ・取得件数 < 件数
     *
     * @throws Exception
     */
    @Test
    public void findFilePathsForMetaDataScan_003() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //取得件数 < 件数
        int num  = mContentManager.findFileNumForMetaDataScan(mStorageVolumeId.getUuid());

        //◆手順
        List<FilePath> pathLists  = mContentManager.findFilePathsForMetaDataScan( mStorageVolumeId.getUuid(), 0, num-1);

        //◆規格
        List<String> expectedFolderFileNames = new ArrayList<>();
        int cnt = 0;
        for (FolderFileContent folderFileContent : rootFolderEntities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder1Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder11Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder12Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder2Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder21Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder3Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                if(cnt < num-1) {
                    expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
                }
                cnt++;
            }
        }

        List<String> actualFolderFileNames = new ArrayList<>();
        for (FilePath filepath : pathLists) {
            actualFolderFileNames.add(filepath.getPath());
        }

        //◆規格
        assertThat(pathLists.size(), is(expectedFolderFileNames.size()));
        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNames)));

    }

    /**
     * FolderFileList試験41.
     * ・ファイルパスリスト（MetaDataScan用）取得
     * ・指定デバイス正常
     * ・取得開始位置補正
     *
     * @throws Exception
     */
    @Test
    public void findFilePathsForMetaDataScan_004() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //Id = 1
        //FolderFileスキャン完了
        //取得開始位置 = 2
        int num  = mContentManager.findFileNumForMetaDataScan(mStorageVolumeId.getUuid());

        //◆手順
        List<FilePath> pathLists  = mContentManager.findFilePathsForMetaDataScan( mStorageVolumeId.getUuid(), 1, num);

        //◆規格
        List<String> expectedFolderFileNames = new ArrayList<>();
        int cnt = 0;
        for (FolderFileContent folderFileContent : rootFolderEntities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                if(cnt != 0) {
                    expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
                }
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder1Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder11Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder12Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder2Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder21Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath +folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }
        for (FolderFileContent folderFileContent : folder3Entities) {
            if (FolderFileKind.FILE == folderFileContent.getFolderFileKind()) {
                expectedFolderFileNames.add(mMountPath + folderFileContent.getPathWithoutMountPath());
                cnt++;
            }
        }

        List<String> actualFolderFileNames = new ArrayList<>();
        for (FilePath filepath : pathLists) {
            actualFolderFileNames.add(filepath.getPath());
        }

        //◆規格
        assertThat(pathLists.size(), is(expectedFolderFileNames.size()));
        assertThat(actualFolderFileNames, is(equalTo(expectedFolderFileNames)));

    }

    /**
     * FolderFileList試験42.
     * ・ファイルパスリスト（MetaDataScan用）取得エラー
     * ・取得開始位置不正
     */
    @Test
    public void findFilePathsForMetaDataScan_Error_002() throws Exception {
        //◆手順
        List<FilePath> pathLists  = mContentManager.findFilePathsForMetaDataScan(mStorageVolumeId.getUuid(),-1,0);
        assertThat(pathLists, is(equalTo(Collections.<FilePath>emptyList())));
    }

    /**
     * FolderFileList試験43.
     * ・ファイルパスリスト（MetaDataScan用）取得エラー
     * ・取得件数不正
     */
    @Test
    public void findFilePathsForMetaDataScan_Error_003() throws Exception {
        //◆手順
        List<FilePath> pathLists  = mContentManager.findFilePathsForMetaDataScan(mStorageVolumeId.getUuid(),0,-1);
        assertThat(pathLists, is(equalTo(Collections.<FilePath>emptyList())));
    }
}