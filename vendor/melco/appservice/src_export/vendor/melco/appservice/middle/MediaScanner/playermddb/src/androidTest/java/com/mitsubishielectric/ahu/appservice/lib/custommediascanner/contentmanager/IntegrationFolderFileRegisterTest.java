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
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@RunWith(AndroidJUnit4.class)
public class IntegrationFolderFileRegisterTest {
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
     * FolderFileRegister試験01.
     * ・マウントデバイスなし
     * ・前回接続なし
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addVolume_001() throws Exception {
        //◆前提
        //マウントデバイスなし
        //新規デバイス
        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
            }
        }).start();

        StorageVolumeInfo storageVolumeInfo = new StorageVolumeInfo(mStorageVolume01Id, MediaKind.USB, mVolume01Name, mVolume01MountPath, "", "");
        verify(mMountListener, timeout(500).times(1)).onMounted(storageVolumeInfo);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験02.
     * ・マウントデバイスなし
     * ・前回接続あり
     * ・前回スキャンなし
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addVolume_002() throws Exception {
        //◆前提
        //マウントデバイスなし
        //前回接続有り
        //前回スキャンなし
        //前回のコンテンツ情報
        //・コンテンツ情報（FOLDERFILE）
        //　ContentKind = ContentKind.FOLDERFILE
        //　isExistScannedContent = true
        //　isExistUnScannedContent = false
        //・コンテンツ情報（METADATA）
        //　ContentKind = ContentKind.METADATA
        //　isExistScannedContent = false
        //　isExistUnScannedContent = true
        //・コンテンツ情報（COVERART）
        //　ContentKind = ContentKind.COVERART
        //　isExistScannedContent = false
        //　isExistUnScannedContent = true

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.removeVolume(mVolume01Id);

                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
            }
        }).start();

        StorageVolumeInfo storageVolumeInfo = new StorageVolumeInfo(mStorageVolume01Id, MediaKind.USB, mVolume01Name, mVolume01MountPath, "", "");
        verify(mMountListener, timeout(500).times(2)).onMounted(storageVolumeInfo);
        verify(mMountListener, timeout(500).times(1)).onUnmounted(mStorageVolume01Id);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(500).times(2)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(2)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(2)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験03.
     * ・マウントデバイスなし
     * ・前回接続あり
     * ・前回スキャンあり
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addVolume_003() throws Exception {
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
        //　isExistScannedContent = false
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
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験04.
     * ・マウントデバイスあり
     * ・異なるデバイスの通知
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addVolume_004() throws Exception {
        //◆前提
        // マウントデバイスあり
        //・Volume情報
        //　Id = 1

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");

                mContentManager.addVolume(mVolume02Id, mVolume02Name, MediaKind.USB, mVolume02MountPath, "", "");
            }
        }).start();

        StorageVolumeInfo storageVolumeInfo = new StorageVolumeInfo(mStorageVolume01Id, MediaKind.USB, mVolume01Name, mVolume01MountPath, "", "");
        verify(mMountListener, timeout(500).times(1)).onMounted(storageVolumeInfo);

        StorageVolumeInfo storageVolume2Info = new StorageVolumeInfo(mStorageVolume02Id, MediaKind.USB, mVolume02Name, mVolume02MountPath, "", "");
        verify(mMountListener, timeout(500).times(1)).onMounted(storageVolume2Info);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験05.
     * ・マウントデバイスあり
     * ・同一デバイスの通知
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addVolume_005() throws Exception {
        //◆前提
        // マウントデバイスあり
        //・Volume情報
        //　Id = 1

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
            }
        }).start();

        StorageVolumeInfo storageVolumeInfo = new StorageVolumeInfo(mStorageVolume01Id, MediaKind.USB, mVolume01Name, mVolume01MountPath, "", "");
        verify(mMountListener, timeout(5000).times(1)).onMounted(storageVolumeInfo);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume02Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(storageVolumeInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験06.
     * ・11本接続
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addVolume_006() throws Exception {
        //◆前提
        // マウントデバイスあり
        //・Volume情報
        //　Id = 1　～　10

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.addVolume(mVolume02Id, mVolume02Name, MediaKind.USB, mVolume02MountPath, "", "");
                mContentManager.addVolume(mVolume03Id, mVolume03Name, MediaKind.USB, mVolume03MountPath, "", "");
                mContentManager.addVolume(mVolume04Id, mVolume04Name, MediaKind.USB, mVolume04MountPath, "", "");
                mContentManager.addVolume(mVolume05Id, mVolume05Name, MediaKind.USB, mVolume05MountPath, "", "");
                mContentManager.addVolume(mVolume06Id, mVolume06Name, MediaKind.USB, mVolume06MountPath, "", "");
                mContentManager.addVolume(mVolume07Id, mVolume07Name, MediaKind.USB, mVolume07MountPath, "", "");
                mContentManager.addVolume(mVolume08Id, mVolume08Name, MediaKind.USB, mVolume08MountPath, "", "");
                mContentManager.addVolume(mVolume09Id, mVolume09Name, MediaKind.USB, mVolume09MountPath, "", "");
                mContentManager.addVolume(mVolume10Id, mVolume10Name, MediaKind.USB, mVolume10MountPath, "", "");
                mContentManager.addVolume(mVolume11Id, mVolume11Name, MediaKind.USB, mVolume11MountPath, "", "");
            }
        }).start();

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume01Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume02Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume03Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume03Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume03Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume03Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume04Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume04Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume04Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume04Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume05Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume05Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume05Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume05Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume06Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume06Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume06Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume06Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume07Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume07Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume07Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume07Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume08Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume08Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume08Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume08Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume09Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume09Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume09Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume09Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume10Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume10Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume10Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume10Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume11Info);
        verify(mContentListener, timeout(500).times(0)).onContentUpdated(mStorageVolume11Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(0)).onContentUpdated(mStorageVolume11Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(0)).onContentUpdated(mStorageVolume11Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験07.
     * ・11本接続
     * ・1本抜去
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addVolume_007() throws Exception {
        //◆前提
        // マウントデバイスあり
        //・Volume情報
        //　Id = 1　～　10

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.addVolume(mVolume02Id, mVolume02Name, MediaKind.USB, mVolume02MountPath, "", "");
                mContentManager.addVolume(mVolume03Id, mVolume03Name, MediaKind.USB, mVolume03MountPath, "", "");
                mContentManager.addVolume(mVolume04Id, mVolume04Name, MediaKind.USB, mVolume04MountPath, "", "");
                mContentManager.addVolume(mVolume05Id, mVolume05Name, MediaKind.USB, mVolume05MountPath, "", "");
                mContentManager.addVolume(mVolume06Id, mVolume06Name, MediaKind.USB, mVolume06MountPath, "", "");
                mContentManager.addVolume(mVolume07Id, mVolume07Name, MediaKind.USB, mVolume07MountPath, "", "");
                mContentManager.addVolume(mVolume08Id, mVolume08Name, MediaKind.USB, mVolume08MountPath, "", "");
                mContentManager.addVolume(mVolume09Id, mVolume09Name, MediaKind.USB, mVolume09MountPath, "", "");
                mContentManager.addVolume(mVolume10Id, mVolume10Name, MediaKind.USB, mVolume10MountPath, "", "");
                mContentManager.addVolume(mVolume11Id, mVolume11Name, MediaKind.USB, mVolume11MountPath, "", "");

                mContentManager.removeVolume(mVolume01Id);

            }
        }).start();

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume01Info);
        verify(mMountListener, timeout(500).times(1)).onUnmounted(mStorageVolume01Id);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume02Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume03Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume03Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume03Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume03Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume04Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume04Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume04Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume04Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume05Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume05Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume05Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume05Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume06Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume06Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume06Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume06Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume07Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume07Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume07Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume07Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume08Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume08Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume08Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume08Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume09Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume09Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume09Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume09Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume10Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume10Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume10Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume10Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume11Info);
        verify(mContentListener, timeout(500).times(0)).onContentUpdated(mStorageVolume11Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(0)).onContentUpdated(mStorageVolume11Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(0)).onContentUpdated(mStorageVolume11Id, coverArtContentInfo);
    }


    /**
     * FolderFileRegister試験08.
     * ・11本接続
     * ・2本抜去後に1本接続
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addVolume_008() throws Exception {
        //◆前提
        // マウントデバイスあり
        //・Volume情報
        //　Id = 1　～　10

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
        mContentManager.addVolume(mVolume02Id, mVolume02Name, MediaKind.USB, mVolume02MountPath, "", "");
        mContentManager.addVolume(mVolume03Id, mVolume03Name, MediaKind.USB, mVolume03MountPath, "", "");
        mContentManager.addVolume(mVolume04Id, mVolume04Name, MediaKind.USB, mVolume04MountPath, "", "");
        mContentManager.addVolume(mVolume05Id, mVolume05Name, MediaKind.USB, mVolume05MountPath, "", "");
        mContentManager.addVolume(mVolume06Id, mVolume06Name, MediaKind.USB, mVolume06MountPath, "", "");
        mContentManager.addVolume(mVolume07Id, mVolume07Name, MediaKind.USB, mVolume07MountPath, "", "");
        mContentManager.addVolume(mVolume08Id, mVolume08Name, MediaKind.USB, mVolume08MountPath, "", "");
        mContentManager.addVolume(mVolume09Id, mVolume09Name, MediaKind.USB, mVolume09MountPath, "", "");
        mContentManager.addVolume(mVolume10Id, mVolume10Name, MediaKind.USB, mVolume10MountPath, "", "");
        mContentManager.addVolume(mVolume11Id, mVolume11Name, MediaKind.USB, mVolume11MountPath, "", "");

        mContentManager.removeVolume(mVolume01Id);
        mContentManager.removeVolume(mVolume11Id);

        mContentManager.addVolume(mVolume11Id, mVolume11Name, MediaKind.USB, mVolume11MountPath, "", "");

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume01Info);
        verify(mMountListener, timeout(500).times(1)).onUnmounted(mStorageVolume01Id);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume02Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume02Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume03Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume03Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume03Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume03Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume04Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume04Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume04Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume04Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume05Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume05Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume05Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume05Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume06Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume06Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume06Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume06Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume07Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume07Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume07Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume07Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume08Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume08Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume08Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume08Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume09Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume09Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume09Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume09Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume10Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume10Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume10Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume10Id, coverArtContentInfo);

        verify(mMountListener, timeout(500).times(1)).onMounted(mStorageVolume11Info);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume11Id, folderFileContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume11Id, metaDataContentInfo);
        verify(mContentListener, timeout(500).times(1)).onContentUpdated(mStorageVolume11Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験09.
     * ・デバイス場抜去
     * ・マウントデバイスなし
     *
     * @throws Exception
     */
    @Test
    public void removeVolume_001() throws Exception {
        //◆前提
        //マウントデバイスなし

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.removeVolume(mVolume01Id);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(0)).onUnmounted(mStorageVolume01Id);
    }

    /**
     * FolderFileRegister試験10.
     * ・デバイス抜去
     * ・マウントデバイスあり
     * ・同一デバイス
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void removeVolume_002() throws Exception {
        //◆前提
        // マウントデバイスあり
        //・Volume情報
        //　Id = 1

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.removeVolume(mVolume01Id);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(mStorageVolume01Info);
        verify(mMountListener, timeout(5000).times(1)).onUnmounted(mStorageVolume01Id);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験11.
     * ・デバイス抜去
     * ・マウントデバイスあり
     * ・非同一デバイス
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void removeVolume_003() throws Exception {
        //◆前提
        // マウントデバイスあり
        //・Volume情報
        //　Id = 1

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.removeVolume(mVolume02Id);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(mStorageVolume01Info);
        verify(mMountListener, timeout(5000).times(0)).onUnmounted(mStorageVolume01Id);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験12.
     * ・Scan状態更新
     * ・FolderFileスキャン開始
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
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.FOLDEFFILE);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(mStorageVolume01Info);

        ScanInfo scanInfo = new ScanInfo();
        scanInfo.setScanStatus(ScanStatus.FOLDEFFILE);
        verify(mScanListener, timeout(5000).times(1)).onScanInfoUpdated(mStorageVolume01Id, scanInfo);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);

    }

    /**
     * FolderFileRegister試験13.
     * ・Scan状態更新
     * ・FolderFileスキャン開始
     * ・FolderFileスキャン中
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
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.FOLDEFFILE);
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.FOLDEFFILE);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(mStorageVolume01Info);

        ScanInfo scanInfo = new ScanInfo();
        scanInfo.setScanStatus(ScanStatus.FOLDEFFILE);
        verify(mScanListener, timeout(5000).times(1)).onScanInfoUpdated(mStorageVolume01Id, scanInfo);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }

    /**
     * FolderFileRegister試験14.
     * ・Scan状態更新
     * ・MetaDataスキャン開始
     * ・FolderFileスキャン中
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
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.FOLDEFFILE);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(mStorageVolume01Info);

        ScanInfo folderFileScanInfo = new ScanInfo();
        folderFileScanInfo.setScanStatus(ScanStatus.FOLDEFFILE);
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
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.METADATA);
            }
        }).start();

        ScanInfo metaDataScanInfo = new ScanInfo();
        metaDataScanInfo.setScanStatus(ScanStatus.METADATA);
        verify(mScanListener, timeout(5000).times(2)).onScanInfoUpdated(mStorageVolume01Id, metaDataScanInfo);
    }

    /**
     * FolderFileRegister試験15.
     * ・スキャン情報登録
     * ・登録開始
     * ・1件登録
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void addFolderFileContents_001() throws Exception {
        //◆前提
        // マウントデバイスあり
        //・Volume情報
        //　Id = 1

        mContentManager.subscribeMountListener(mMountListener);
        mContentManager.subscribeScanListener(mScanListener);
        mContentManager.subscribeContentListener(mContentListener);
        verify(mMountListener, timeout(500).times(0)).onMounted(mStorageVolume01Info);

        ContentInfo folderFileContentInfo = new ContentInfo(ContentKind.FOLDERFILE);
        ContentInfo metaDataContentInfo = new ContentInfo(ContentKind.METADATA);
        ContentInfo coverArtContentInfo = new ContentInfo(ContentKind.COVERART);
        verify(mContentListener, timeout(5000).times(0)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(0)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(0)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addVolume(mVolume01Id, mVolume01Name, MediaKind.USB, mVolume01MountPath, "", "");
                mContentManager.updateScanStatus(mVolume01Id, ScanStatus.FOLDEFFILE);
            }
        }).start();

        verify(mMountListener, timeout(5000).times(1)).onMounted(mStorageVolume01Info);

        ScanInfo folderFileScanInfo = new ScanInfo();
        folderFileScanInfo.setScanStatus(ScanStatus.FOLDEFFILE);
        Log.d("EXPECTED", folderFileScanInfo.toString());
        verify(mScanListener, timeout(5000).times(1)).onScanInfoUpdated(mStorageVolume01Id, folderFileScanInfo);

        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(rootFolderEntities, mVolume01MountPath), false);
            }
        }).start();

        ContentInfo folderFileContentInfo2 = new ContentInfo(ContentKind.FOLDERFILE);
        folderFileContentInfo2.setIsExistScannedContent(true);
        verify(mContentListener, timeout(5000).times(2)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo2);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);

        new Thread(new Runnable() {
            @Override
            public void run() {
                mContentManager.addFolderFileContents(mVolume01Id, updateParenPathOfFolderFileContents(folder1Entities, mVolume01MountPath), false);
            }
        }).start();

        verify(mContentListener, timeout(5000).times(3)).onContentUpdated(mStorageVolume01Id, folderFileContentInfo2);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, metaDataContentInfo);
        verify(mContentListener, timeout(5000).times(1)).onContentUpdated(mStorageVolume01Id, coverArtContentInfo);
    }


    /**
     * FolderFileRegister試験16.
     * ・subscribeMountListener Throws確認
     */
    @Test(expected = NullPointerException.class)
    public void subscribeMountListener_Throws_001() {
        //◆手順
        mContentManager.subscribeMountListener(null);
    }

    /**
     * FolderFileRegister試験17.
     * ・subscribeScanListener Throws確認
     */
    @Test(expected = NullPointerException.class)
    public void subscribeScanListener_Throws_001(){
        //◆手順
        ContentManager.ScanListener list = new ContentManager.ScanListener() {
            @Override
            public void onScanInfoUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ScanInfo scanInfo) {

            }
        };
        ContentManager.ScanListener list2 = null;
        mContentManager.subscribeScanListener(null);

    }

    /**
     * FolderFileRegister試験18.
     * ・findScanInfo Throws確認
     */
    @Test(expected = NullPointerException.class)
    public void findScanInfo_Throws_001(){
        //◆手順
        mContentManager.findScanInfo(null);
    }

    /**
     * FolderFileRegister試験19.
     * ・subscribeContentListener Throws確認
     */
    @Test(expected = NullPointerException.class)
    public void subscribeContentListener_Throws_001(){
        //◆手順
        mContentManager.subscribeContentListener(null);
    }

    /**
     * FolderFileRegister試験2.
     * ・findContentInfo Throws確認
     */
    @Test(expected = NullPointerException.class)
    public void findContentInfo_Throws_001(){
        //◆手順
        mContentManager.findContentInfo(null,ContentKind.FOLDERFILE);
    }
}