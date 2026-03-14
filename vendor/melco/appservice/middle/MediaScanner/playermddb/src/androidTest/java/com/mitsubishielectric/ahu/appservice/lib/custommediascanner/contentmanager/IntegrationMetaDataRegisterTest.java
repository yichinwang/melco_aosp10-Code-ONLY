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
import android.util.Log;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

import static java.lang.Thread.sleep;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.booleanThat;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@RunWith(AndroidJUnit4.class)
public class IntegrationMetaDataRegisterTest {
    @InjectMocks
    private ContentManagerImpl mContentManager;
    private Locale mLocale = new Locale("en", "US");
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

    private List<MetaDataContent> metaDataContents = new ArrayList<MetaDataContent>(){
        {
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(2)).trackName("Track0-0-1") .trackNumber(1).albumName("Album1").artistName("Artist1").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("Track0-0-2") .trackNumber(2).albumName("Album1").artistName("Artist1").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("Track0-0-3") .trackNumber(3).albumName("Album1").artistName("Artist1").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(10)).trackName("Track1-1-1").trackNumber(1).albumName("Album2").artistName("Artist2").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(11)).trackName("Track1-1-2").trackNumber(2).albumName("Album2").artistName("Artist2").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(12)).trackName("Track1-2-1").trackNumber(1).albumName("Album3").artistName("Artist2").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(13)).trackName("Track1-2-2").trackNumber(2).albumName("Album3").artistName("Artist2").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(14)).trackName("Track1-2-3").trackNumber(3).albumName("Album3").artistName("Artist2").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(15)).trackName("Track2-0-1").trackNumber(1).albumName("Album4").artistName("Artist3").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(16)).trackName("Track2-0-2").trackNumber(2).albumName("Album4").artistName("Artist3").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(18)).trackName("Track2-1-1").trackNumber(1).albumName("Album5").artistName("Artist3").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(19)).trackName("Track2-1-2").trackNumber(2).albumName("Album5").artistName("Artist3").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(20)).trackName("Track2-1-3").trackNumber(3).albumName("Album5").artistName("Artist3").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(21)).trackName("Track3-0-1").trackNumber(1).albumName("Album6").artistName("Artist4").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(22)).trackName("Track3-0-2").trackNumber(2).albumName("Album6").artistName("Artist4").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(23)).trackName("Track3-0-3").trackNumber(3).albumName("Album6").artistName("Artist4").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
        }
    };

    @Mock
    ContentManager.MountListener mMountListener;

    @Mock
    ContentManager.ScanListener mScanListener;

    @Mock
    ContentManager.ContentListener mContentListener;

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

    List<FolderFileContent>  updateParenPathOfFolderFileContents(List<FolderFileContent> folderFileContents, String parentPath) {
        List<FolderFileContent> ret = new ArrayList<>();
        for (FolderFileContent c : folderFileContents) {
            ret.add(new FolderFileContent(c.getFolderFileKind(), c.getFolderFileName(), c.getModDate(), c.getFileSize(), c.getPathWithoutMountPath(), parentPath));
        }
        return ret;
    }

    /**
     * MetaDataRegister試験01.
     * ・マウントデバイスなし
     * ・前回接続あり
     * ・前回スキャンあり
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addVolume_001() throws Exception {

        //@@MetaData確認あり

        //◆前提
        //マウントデバイスなし
        //前回接続有り
        //前回スキャンあり
        //前回のコンテンツ情報
        //・コンテンツ情報（FOLDERFILE）
        //　ContentKind = ContentKind.FOLDERFILE
        //　isExistScannedContent = true
        //　isExistUnScannedContent = true
        //・コンテンツ情報（METADATA）
        //　ContentKind = ContentKind.METADATA
        //　isExistScannedContent = true
        //　isExistUnScannedContent = true
        //・コンテンツ情報（COVERART）
        //　ContentKind = ContentKind.COVERART
        //　isExistScannedContent = false
        //　isExistUnScannedContent = true

        final CountDownLatch countDownLatch = new CountDownLatch(1);
        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(rootFolderEntities, mVolume01MountPath), false);

                mContentManager.addMetaDataContents(mVolume01Id,metaDataContents);
                countDownLatch.countDown();
            }
        }).start();

        countDownLatch.await();

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume01Info);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        folderFileContentInfo.setIsExistScannedContent(true);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        metaDataContentInfo.setIsExistScannedContent(true);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }

    /**
     * MetaDataRegister試験02.
     * ・Scan状態更新
     * ・MetaDataスキャン開始
     * ・未スキャン
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void updateScanStatus_001() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //　Id = 1
        //未スキャン状態

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeScanListener(mScanListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.METADATA);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(mStorageVolume01Info);

        ScanInfo scanInfo = new ScanInfo();
        scanInfo.setScanStatus(ScanStatus.METADATA);
        verify(mScanListener, timeout(5000).times(1)).onScanInfoUpdated(mStorageVolume01Id, scanInfo);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        folderFileContentInfo.setIsExistScannedContent(false);
        folderFileContentInfo.setIsExistUnScannedContent(true);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        metaDataContentInfo.setIsExistScannedContent(false);
        metaDataContentInfo.setIsExistUnScannedContent(true);

        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }


    /**
     * MetaDataRegister試験03.
     * ・Scan状態更新
     * ・MetaDataスキャン同一状態通知
     * ・未スキャン
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void updateScanStatus_002() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //　Id = 1
        //未スキャン状態

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeScanListener(mScanListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.METADATA);
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.METADATA);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(mStorageVolume01Info);

        ScanInfo scanInfo = new ScanInfo();
        scanInfo.setScanStatus(ScanStatus.METADATA);
        verify(mScanListener, timeout(5000).times(1)).onScanInfoUpdated(mStorageVolume01Id, scanInfo);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        folderFileContentInfo.setIsExistScannedContent(false);
        folderFileContentInfo.setIsExistUnScannedContent(true);

        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        metaDataContentInfo.setIsExistScannedContent(false);
        metaDataContentInfo.setIsExistUnScannedContent(true);

        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }

    /**
     * MetaDataRegister試験04.
     * ・Scan状態更新
     * ・MetaDataスキャン終了
     * ・未スキャン
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void updateScanStatus_003() throws Exception {
        //◆前提
        //マウントデバイスあり
        //・Volume情報
        //　Id = 1
        //未スキャン状態

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeScanListener(mScanListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.METADATA);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(mStorageVolume01Info);

        ScanInfo folderFileScanInfo = new ScanInfo();
        folderFileScanInfo.setScanStatus(ScanStatus.METADATA);
        Log.d("EXPECTED", folderFileScanInfo.toString());
        verify(mScanListener, timeout(5000).times(1)).onScanInfoUpdated(mStorageVolume01Id, folderFileScanInfo);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.COVERART);
            }
        }).start();

        ScanInfo metaDataScanInfo = new ScanInfo();
        metaDataScanInfo.setScanStatus(ScanStatus.COVERART);
        verify(mScanListener, timeout(50000).times(1)).onScanInfoUpdated(mStorageVolume01Id, metaDataScanInfo);
    }

    /**
     * MetaDataRegister試験05.
     * ・MetaDataコンテンツ追加
     *
     * @throws Exception
     */
    @Test
    public void addMetaDataContents_001() throws Exception {
        //◆前提
        // マウントデバイスあり
        //・Volume情報
        //　Id = 1

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeScanListener(mScanListener);
        mContentManager.subscribeContentListener(mContentListener);

        mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");

        mContentManager.updateScanStatus(mVolume01Id, ScanStatus.FOLDEFFILE);
        mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(rootFolderEntities, mVolume01MountPath), false);
        mContentManager.updateScanStatus(mVolume01Id, ScanStatus.METADATA);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        metaDataContentInfo.setIsExistScannedContent(true);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addMetaDataContents(mVolume01Id, metaDataContents);
            }
        }).start();

        verify(mContentListener, timeout(5000).times(3)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
    }
}