/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.TestFileManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager.FOLDERFILELIST_ROOT_ID;
import static java.lang.Thread.sleep;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@RunWith(AndroidJUnit4.class)
public class IntegrationCoverArtRegisterTest {
    @InjectMocks
    private ContentManagerImpl mContentManager;
    private Locale mLocale = new Locale("en", "US");
    //private String mMountPath = "/Storage/Volume1";
    private static final String mMountPath = InstrumentationRegistry.getTargetContext().getFilesDir().getPath();

    private Context mContext = InstrumentationRegistry.getTargetContext();
    private String mVolume01Id = "VOLUME1";
    private String mVolume02Id = "VOLUME02";
    private String mVolume03Id = "VOLUME03";
    private String mVolume04Id = "VOLUME04";
    private String mVolume05Id = "VOLUME05";
    private String mVolume06Id = "VOLUME06";
    private String mVolume07Id = "VOLUME07";
    private String mVolume08Id = "VOLUME08";
    private String mVolume09Id = "VOLUME09";
    private String mVolume10Id = "VOLUME10";
    private String mVolume11Id = "VOLUME11";
    private String mVolume01Name = "VOLUME_NAME1";
    private String mVolume02Name = "VOLUME_NAME02";
    private String mVolume03Name = "VOLUME_NAME03";
    private String mVolume04Name = "VOLUME_NAME04";
    private String mVolume05Name = "VOLUME_NAME05";
    private String mVolume06Name = "VOLUME_NAME06";
    private String mVolume07Name = "VOLUME_NAME07";
    private String mVolume08Name = "VOLUME_NAME08";
    private String mVolume09Name = "VOLUME_NAME09";
    private String mVolume10Name = "VOLUME_NAME10";
    private String mVolume11Name = "VOLUME_NAME11";
    private String mVolume01MountPath = "/Storage/Volume1";
    private String mVolume02MountPath = "/Storage/Volume02";
    private String mVolume03MountPath = "/Storage/Volume03";
    private String mVolume04MountPath = "/Storage/Volume04";
    private String mVolume05MountPath = "/Storage/Volume05";
    private String mVolume06MountPath = "/Storage/Volume06";
    private String mVolume07MountPath = "/Storage/Volume07";
    private String mVolume08MountPath = "/Storage/Volume08";
    private String mVolume09MountPath = "/Storage/Volume09";
    private String mVolume10MountPath = "/Storage/Volume10";
    private String mVolume11MountPath = "/Storage/Volume11";
    private StorageVolumeInfo.Id mStorageVolume01Id = new StorageVolumeInfo.Id(mVolume01Id);
    private StorageVolumeInfo.Id mStorageVolume02Id = new StorageVolumeInfo.Id(mVolume02Id);
    private StorageVolumeInfo.Id mStorageVolume03Id = new StorageVolumeInfo.Id(mVolume03Id);
    private StorageVolumeInfo.Id mStorageVolume04Id = new StorageVolumeInfo.Id(mVolume04Id);
    private StorageVolumeInfo.Id mStorageVolume05Id = new StorageVolumeInfo.Id(mVolume05Id);
    private StorageVolumeInfo.Id mStorageVolume06Id = new StorageVolumeInfo.Id(mVolume06Id);
    private StorageVolumeInfo.Id mStorageVolume07Id = new StorageVolumeInfo.Id(mVolume07Id);
    private StorageVolumeInfo.Id mStorageVolume08Id = new StorageVolumeInfo.Id(mVolume08Id);
    private StorageVolumeInfo.Id mStorageVolume09Id = new StorageVolumeInfo.Id(mVolume09Id);
    private StorageVolumeInfo.Id mStorageVolume10Id = new StorageVolumeInfo.Id(mVolume10Id);
    private StorageVolumeInfo.Id mStorageVolume11Id = new StorageVolumeInfo.Id(mVolume11Id);
    StorageVolumeInfo mStorageVolume01Info = new StorageVolumeInfo(mStorageVolume01Id, MediaKind.USB, mVolume01Name, mVolume01MountPath, "", "");
    StorageVolumeInfo mStorageVolume02Info = new StorageVolumeInfo(mStorageVolume02Id, MediaKind.USB, mVolume02Name, mVolume02MountPath, "", "");
    StorageVolumeInfo mStorageVolume03Info = new StorageVolumeInfo(mStorageVolume03Id, MediaKind.USB, mVolume03Name, mVolume03MountPath, "", "");
    StorageVolumeInfo mStorageVolume04Info = new StorageVolumeInfo(mStorageVolume04Id, MediaKind.USB, mVolume04Name, mVolume04MountPath, "", "");
    StorageVolumeInfo mStorageVolume05Info = new StorageVolumeInfo(mStorageVolume05Id, MediaKind.USB, mVolume05Name, mVolume05MountPath, "", "");
    StorageVolumeInfo mStorageVolume06Info = new StorageVolumeInfo(mStorageVolume06Id, MediaKind.USB, mVolume06Name, mVolume06MountPath, "", "");
    StorageVolumeInfo mStorageVolume07Info = new StorageVolumeInfo(mStorageVolume07Id, MediaKind.USB, mVolume07Name, mVolume07MountPath, "", "");
    StorageVolumeInfo mStorageVolume08Info = new StorageVolumeInfo(mStorageVolume08Id, MediaKind.USB, mVolume08Name, mVolume08MountPath, "", "");
    StorageVolumeInfo mStorageVolume09Info = new StorageVolumeInfo(mStorageVolume09Id, MediaKind.USB, mVolume09Name, mVolume09MountPath, "", "");
    StorageVolumeInfo mStorageVolume10Info = new StorageVolumeInfo(mStorageVolume10Id, MediaKind.USB, mVolume10Name, mVolume10MountPath, "", "");
    StorageVolumeInfo mStorageVolume11Info = new StorageVolumeInfo(mStorageVolume11Id, MediaKind.USB, mVolume11Name, mVolume11MountPath, "", "");

    //As we don't have access to Context in our JUnit test classes, we need to mock it
    private List<FolderFileContent> rootFolderEntities = new ArrayList<FolderFileContent>(){
        {
            add(new FolderFileContent(FolderFileKind.FILE, "01_Track.mp3", 1234567, 100, "/01_Track.mp3", ""));
            add(new FolderFileContent(FolderFileKind.FILE, "02_Track.mp3", 1234567, 100, "/02_Track.mp3", ""));
            add(new FolderFileContent(FolderFileKind.FILE, "03_Track.mp3", 1234567, 100, "/03_Track.mp3", ""));
            add(new FolderFileContent(FolderFileKind.FILE, "04_Track.mp3", 1234567, 100, "/04_Track.mp3", ""));
            add(new FolderFileContent(FolderFileKind.FILE, "05_Track.mp3", 1234567, 100, "/05_Track.mp3", ""));
            add(new FolderFileContent(FolderFileKind.FILE, "06_Track.mp3", 1234567, 100, "/06_Track.mp3", ""));
            add(new FolderFileContent(FolderFileKind.FILE, "07_Track.mp3", 1234567, 100, "/07_Track.mp3", ""));
            add(new FolderFileContent(FolderFileKind.FILE, "08_Track.mp3", 1234567, 100, "/08_Track.mp3", ""));
            add(new FolderFileContent(FolderFileKind.FILE, "09_Track.mp3", 1234567, 100, "/09_Track.mp3", ""));
            add(new FolderFileContent(FolderFileKind.FILE, "10_Track.mp3", 1234567, 100, "/10_Track.mp3", ""));        }
    };

    private List<MetaDataContent> metaDataContents = new ArrayList<MetaDataContent>(){
        {
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(2)).trackName("Album01_Track_01") .trackNumber(1).albumName("test_album_01").artistName("Adele_01").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("Album01_Track_02") .trackNumber(2).albumName("test_album_01").artistName("Adele_01").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("Album01_Track_03") .trackNumber(3).albumName("test_album_01").artistName("Adele_01").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(5)).trackName("Album02_Track_01") .trackNumber(1).albumName("test_album_02").artistName("Adele_02").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(6)).trackName("Album02_Track_02") .trackNumber(2).albumName("test_album_02").artistName("Adele_02").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(7)).trackName("Album02_Track_03") .trackNumber(3).albumName("test_album_02").artistName("Adele_02").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(8)).trackName("Album03_Track_01") .trackNumber(1).albumName("test_album_03").artistName("Adele_03").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(9)).trackName("Album03_Track_02") .trackNumber(2).albumName("test_album_03").artistName("Adele_03").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(10)).trackName("Album03_Track_03").trackNumber(3).albumName("test_album_03").artistName("Adele_03").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(11)).trackName("Track_10")        .trackNumber(10).albumName("test_album_04").artistName("Adele_04").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
        }
    };

    @Mock
    ContentManager.MountListener mMountListener;

    @Mock
    ContentManager.ScanListener mScanListener;

    @Mock
    ContentManager.ContentListener mContentListener;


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

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mContentManager = new ContentManagerImpl();
        mContentManager.setDatabaseFactory(mStorageVolumeDatabaseFactory);
        mContentManager.setMediaContentDatabaseFactory(mMediaContentDatabaseFactory);
        mContentManager.start(mContext, mLocale);
    }

    @After
    public void tearDown() throws Exception {
    }


    private void deleteFolderFile(String path) {
        File root = new File(path);
        File[] list = root.listFiles();
        if (list != null) {
            for (File item : list) {
                deleteFolderFile(item.getPath());
            }
        }
        root.delete();
    }

    List<FolderFileContent>  updateParenPathOfFolderFileContents(List<FolderFileContent> folderFileContents, String parentPath) {
        List<FolderFileContent> ret = new ArrayList<>();
        for (FolderFileContent c : folderFileContents) {
            ret.add(new FolderFileContent(c.getFolderFileKind(), c.getFolderFileName(), c.getModDate(), c.getFileSize(), c.getPathWithoutMountPath(), parentPath));
        }
        return ret;
    }

    /**
     * CoverArtRegister試験01.
     * ・CoverArtScan実施を行うファイルパス取得
     *
     * @throws Exception
     */
    @Test
    public void findFilePathListOfFirstTrackInAlbum_normal_001() throws Exception {
        // 試験前にフォルダの中身を削除
        deleteFolderFile(mMountPath);

        // テストファイルをコピー
        TestFileManager.loadTestFile("coverArtScan", mMountPath);

        mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mMountPath, "", "");

        //手順
        mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(rootFolderEntities, mMountPath), false);
        mContentManager.addMetaDataContents(mVolume01Id, metaDataContents);

        List<FileAlbumPath> paths =mContentManager.findFilePathListOfFirstTrackInAlbum(mVolume01Id);

        assertEquals(paths.size(),4);
        List<FileAlbumPath> retPaths = new ArrayList<FileAlbumPath>();
        FileAlbumPath path1 = new FileAlbumPath(new FolderFileListItem.Id(2), 1 ,mMountPath + "/01_Track.mp3");
        FileAlbumPath path2 = new FileAlbumPath(new FolderFileListItem.Id(5), 2 ,mMountPath + "/04_Track.mp3");
        FileAlbumPath path3 = new FileAlbumPath(new FolderFileListItem.Id(8), 3 ,mMountPath + "/07_Track.mp3");
        FileAlbumPath path4 = new FileAlbumPath(new FolderFileListItem.Id(11), 4 ,mMountPath + "/10_Track.mp3");
        retPaths.add(path1);
        retPaths.add(path2);
        retPaths.add(path3);
        retPaths.add(path4);

        //1,4,7,10が返却される
        for(int i=0;i<paths.size();i++) {
            assertEquals(paths.get(i).getAlbumId(), retPaths.get(i).getAlbumId());
            assertEquals(paths.get(i).getFileId(),  retPaths.get(i).getFileId());
            assertEquals(paths.get(i).getPath(),    retPaths.get(i).getPath());
        }
    }

    /**
     * CoverArtRegister試験02.
     * ・CoverArtScan実施を行うファイルパス取得
     * ・引数不正
     *
     * @throws Exception
     */
    @Test
    public void findFilePathListOfFirstTrackInAlbum_param_err_001() throws Exception {
        // 試験前にフォルダの中身を削除
        deleteFolderFile(mMountPath);

        // テストファイルをコピー
        TestFileManager.loadTestFile("coverArtScan", mMountPath);

        mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mMountPath, "", "");

        //手順
        mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(rootFolderEntities, mMountPath), false);
        mContentManager.addMetaDataContents(mVolume01Id, metaDataContents);

        List<FileAlbumPath> paths =mContentManager.findFilePathListOfFirstTrackInAlbum(mVolume02Id);

        assertEquals(paths.size(),0);
    }


    /**
     * CoverArtRegister試験03.
     * ・AlbumCoverArtを更新
     *
     * @throws Exception
     */
    @Test
    public void updateAlbumCoverArt_normal_001() throws Exception {
        // 試験前にフォルダの中身を削除
        deleteFolderFile(mMountPath);

        // テストファイルをコピー
        TestFileManager.loadTestFile("coverArtScan", mMountPath);

        mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mMountPath, "", "");

        //手順
        mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(rootFolderEntities, mMountPath), false);
        mContentManager.addMetaDataContents(mVolume01Id, metaDataContents);

        //読み込む
        //ファイルパス設定
        MediaMetadataRetriever mMetadataRetriever = new MediaMetadataRetriever();

        String filePath = mMountPath + "/01_Track.mp3";

        mMetadataRetriever.setDataSource(filePath);
        byte[] picture = mMetadataRetriever.getEmbeddedPicture();

        Bitmap picBitmap = BitmapFactory.decodeByteArray(picture, 0, picture.length);

        Bitmap changeBitmap = Bitmap.createScaledBitmap(picBitmap, 50, 50, true);

        int ret = mContentManager.updateAlbumCoverArt(mVolume01Id,1, 1,changeBitmap);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolume01Id, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 4);

        assertEquals(categoryListItems.size(),4);
        //String testPath = mMountPath + "AlbumCoverArt"+ "/" + mVolume01Id + "00000001.jpg";
        Path dirArtPath = Paths.get(mMountPath,"AlbumCoverArt",  mVolume01Id,"00000001.jpg");

        assertEquals(categoryListItems.get(0).getCoverArtPath(),dirArtPath.toString());
        assertEquals(categoryListItems.get(0).getTitle(),"test_album_01");

        assertEquals(categoryListItems.get(1).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(1).getTitle(),"test_album_02");

        assertEquals(categoryListItems.get(2).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(2).getTitle(),"test_album_03");

        assertEquals(categoryListItems.get(3).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(3).getTitle(),"test_album_04");

        mMetadataRetriever.release();
    }

    /**
     * CoverArtRegister試験04.
     * ・AlbumCoverArtを更新
     * ・VolumeID不正
     *
     * @throws Exception
     */
    @Test
    public void updateAlbumCoverArt_error_001() throws Exception {
        // 試験前にフォルダの中身を削除
        deleteFolderFile(mMountPath);

        // テストファイルをコピー
        TestFileManager.loadTestFile("coverArtScan", mMountPath);

        mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mMountPath, "", "");

        //手順
        mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(rootFolderEntities, mMountPath), false);
        mContentManager.addMetaDataContents(mVolume01Id, metaDataContents);

        //読み込む
        //ファイルパス設定
        MediaMetadataRetriever mMetadataRetriever = new MediaMetadataRetriever();

        String filePath = mMountPath + "/01_Track.mp3";

        mMetadataRetriever.setDataSource(filePath);
        byte[] picture = mMetadataRetriever.getEmbeddedPicture();

        Bitmap picBitmap = BitmapFactory.decodeByteArray(picture, 0, picture.length);

        Bitmap changeBitmap = Bitmap.createScaledBitmap(picBitmap, 50, 50, true);

        int ret = mContentManager.updateAlbumCoverArt(mVolume02Id,1,1,changeBitmap);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolume01Id, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 4);

        assertEquals(categoryListItems.size(),4);
        assertEquals(categoryListItems.get(0).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(0).getTitle(),"test_album_01");

        assertEquals(categoryListItems.get(1).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(1).getTitle(),"test_album_02");

        assertEquals(categoryListItems.get(2).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(2).getTitle(),"test_album_03");

        assertEquals(categoryListItems.get(3).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(3).getTitle(),"test_album_04");

        mMetadataRetriever.release();
    }

    /**
     * CoverArtRegister試験05.
     * ・AlbumCoverArtを更新
     * ・カバーアートデータ不正
     *
     * @throws Exception
     */
    @Test
    public void updateAlbumCoverArt_error_002() throws Exception {
        // 試験前にフォルダの中身を削除
        deleteFolderFile(mMountPath);

        // テストファイルをコピー
        TestFileManager.loadTestFile("coverArtScan", mMountPath);

        mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mMountPath, "", "");

        //手順
        mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(rootFolderEntities, mMountPath), false);
        mContentManager.addMetaDataContents(mVolume01Id, metaDataContents);

        //読み込む
        //ファイルパス設定
        MediaMetadataRetriever mMetadataRetriever = new MediaMetadataRetriever();

        String filePath = mMountPath + "/01_Track.mp3";

        mMetadataRetriever.setDataSource(filePath);
        byte[] picture = mMetadataRetriever.getEmbeddedPicture();

        Bitmap picBitmap = BitmapFactory.decodeByteArray(picture, 0, picture.length);

        Bitmap changeBitmap = Bitmap.createScaledBitmap(picBitmap, 50, 50, true);

        int ret = mContentManager.updateAlbumCoverArt(mVolume01Id,1,1,null);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolume01Id, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 4);

        assertEquals(categoryListItems.size(),4);
        assertEquals(categoryListItems.get(0).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(0).getTitle(),"test_album_01");

        assertEquals(categoryListItems.get(1).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(1).getTitle(),"test_album_02");

        assertEquals(categoryListItems.get(2).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(2).getTitle(),"test_album_03");

        assertEquals(categoryListItems.get(3).getCoverArtPath(),"");
        assertEquals(categoryListItems.get(3).getTitle(),"test_album_04");

        mMetadataRetriever.release();
    }

    /**
     * CoverArtRegister試験06.
     * ・AlbumCoverArtを更新
     * ・シャットダウン後の登録
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void updateAlbumCoverArt_stop() throws Exception {
        // 試験前にフォルダの中身を削除
        deleteFolderFile(mMountPath);

        // テストファイルをコピー
        TestFileManager.loadTestFile("coverArtScan", mMountPath);

        mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mMountPath, "", "");

        //手順
        mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(rootFolderEntities, mMountPath), false);
        mContentManager.addMetaDataContents(mVolume01Id, metaDataContents);

        //読み込む
        //ファイルパス設定
        MediaMetadataRetriever mMetadataRetriever = new MediaMetadataRetriever();

        String filePath = mMountPath + "/01_Track.mp3";

        mMetadataRetriever.setDataSource(filePath);
        byte[] picture = mMetadataRetriever.getEmbeddedPicture();

        Bitmap picBitmap = BitmapFactory.decodeByteArray(picture, 0, picture.length);

        Bitmap changeBitmap = Bitmap.createScaledBitmap(picBitmap, 50, 50, true);


        mContentManager.stop();

        int ret = mContentManager.updateAlbumCoverArt(mVolume01Id,1,1,changeBitmap);

        List<CategoryListItem> categoryListItems = mContentManager.findCategoryListItems(mStorageVolume01Id, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, 4);

        assertEquals(categoryListItems.size(),0);

        mMetadataRetriever.release();
    }


}