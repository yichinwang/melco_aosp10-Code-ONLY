/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_SYNC;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.CoverArtScanConfig;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implementation for ContentManager and ContentRegister.
 *
 * <p><b>Do not call this from others than MDDBPlayer.</b>
 *
 * <p class="japanese">MDDBPlayer以外からの呼び出しを禁じる。
 */
public class ContentManagerImpl implements ContentManager, ContentRegister {
    private static final String VOLUME_DB_NAME = "VOLUME";
    private static final String MEDIA_CONTENT_DB_NAME_PREFIX = "MEDIA_CONTENT_DB_";
    private static final int MAX_MOUNTED_VOLUME_NUM = 10;
    private static final int ITEM_NUM_PER_SELECTION = 999;
    private static final String ALBUM_COVER_ART_EXTENSION = ".jpg";

    private static final long MDDB_MAX_DATA_SIZE = 262144000; // MDDBの最大容量(byte単位)
    private static final int MAX_MDDDB_CHECK_COUNT = 50;
    private static final String ALBUM_COVER_ART_FOLDER_NAME = "AlbumCoverArt";
    // 各Volumeの情報(Name, MediaKind)管理マップ
    private final @NonNull Map<StorageVolumeInfo.Id, MediaContentDatabase> mMediaContentDatabaseMap;
    // 各VolumeのFolderFileDaoへの参照マップ
    private final @NonNull Map<StorageVolumeInfo.Id, FolderFileDao> mFolderFileDaoMap;
    // 各VolumeのPlaylistFileDaoへの参照マップ
    private final @NonNull Map<StorageVolumeInfo.Id, PlaylistFileDao> mPlaylistFileDaoMap;
    // 各VolumeのMetaDataDaoへの参照マップ
    private final @NonNull Map<StorageVolumeInfo.Id, MetaDataDao> mMetaDataDaoMap;
    // 各Volumeの同一判定参照マップ
    private final @NonNull Map<StorageVolumeInfo.Id, Boolean> mSameDeviceMap;
    // ContentListener管理リスト
    private final @NonNull List<ContentListener> mContentListeners;
    // MountListener管理リスト
    private final @NonNull List<MountListener> mMountListeners;
    // ScanListener管理リスト
    private final @NonNull List<ScanListener> mScanListeners;
    // カテゴリリスト用キーワード検索
    private @NonNull final CategoryKeywordSearcher mCategoryKeywordSearcher;
    // フォルダファイルリスト用キーワード検索
    private @NonNull final FolderFileKeywordSearcher mFolderFileKeywordSearcher;
    private int mMddbCheckCount = 0;
    private boolean mIsSystemStop = false; // システム停止フラグ
    // Context
    private @Nullable Context mContext = null;
    // Locale
    private @Nullable Locale mLocale = null;
    // StorageVolumeDatabaseへの参照
    private @Nullable StorageVolumeDatabase mStorageVolumeDatabase = null;
    // StorageVolumeDaoへの参照
    private @Nullable StorageVolumeDao mStorageVolumeDao = null;
    // User-Hub接続デバイス制限用正規表現パターン
    private @NonNull Pattern mPortNoPattern;
    // StorageVolumeDatabase Factory
    private @NonNull StorageVolumeDatabase.Factory mDatabaseFactory = new StorageVolumeDatabase.Factory() {

        /**
         * create StorageVolumeDatabase.
         *
         * @return StorageVolumeDatabase
         */
        @Override
        public StorageVolumeDatabase createDatabase(String name) {
            return new StorageVolumeDatabase(mContext, mLocale, name);
        }
    };
    // MediaContentDatabase Factory
    private @NonNull MediaContentDatabase.Factory mMediaContentDatabaseFactory = new MediaContentDatabase.Factory() {

        /**
         * create StorageVolumeDatabase.
         *
         * @return StorageVolumeDatabase
         */
        @Override
        public MediaContentDatabase createDatabase(String name) {
            return new MediaContentDatabase(mContext, mLocale, MEDIA_CONTENT_DB_NAME_PREFIX + name);
        }

        @Override
        public void closeDataBase(MediaContentDatabase db) {
            db.close();
        }


    };

    /**
     * Constructor.
     */
    public ContentManagerImpl() {
        mMediaContentDatabaseMap = new ConcurrentHashMap<>();
        mFolderFileDaoMap = new ConcurrentHashMap<>();
        mPlaylistFileDaoMap = new ConcurrentHashMap<>();
        mMetaDataDaoMap = new ConcurrentHashMap<>();
        mContentListeners = new CopyOnWriteArrayList<>();
        mMountListeners = new CopyOnWriteArrayList<>();
        mScanListeners = new CopyOnWriteArrayList<>();
        mCategoryKeywordSearcher = new CategoryKeywordSearcher();
        mFolderFileKeywordSearcher = new FolderFileKeywordSearcher();
        mSameDeviceMap = new ConcurrentHashMap<>();
        mPortNoPattern = Pattern.compile("^usb[0-9]+-[0-9]+\\.[0-9]+");
    }

    private boolean isSystemStop() {
        return mIsSystemStop;
    }

    private void setSystemStop(boolean flag) {
        mIsSystemStop = flag;
    }

    public void setDatabaseFactory(@NonNull StorageVolumeDatabase.Factory databaseFactory) {
        this.mDatabaseFactory = databaseFactory;
    }

    public void setMediaContentDatabaseFactory(@NonNull MediaContentDatabase.Factory databaseFactory) {
        this.mMediaContentDatabaseFactory = databaseFactory;
    }

    /**
     * Start ContentManager.
     *
     * @param context コンテキスト。非{@code null}。
     * @param locale  java.util.Localeで定義されるローカルコード。非{@code null}。
     */
    public synchronized void start(@NonNull Context context, @NonNull Locale locale) {
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] start start."));
        mContext = context;
        mLocale = locale;

        if (null == mStorageVolumeDatabase) {
            // 初回起動時のみ
            mStorageVolumeDatabase = mDatabaseFactory.createDatabase(VOLUME_DB_NAME);
            if (null == mStorageVolumeDatabase) {
                MLogger.error(log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] start StorageVolumeDatabase is null."));
                return;
            }
            SQLiteDatabase database = mStorageVolumeDatabase.getWritableDatabase();
            mStorageVolumeDao = new StorageVolumeDao(database);
        }

        setSystemStop(false);
        // StorageVolumeDatabaseの利用準備
        mStorageVolumeDao.prepare();

        mContentListeners.add(new ContentListener() {
            @Override
            public void onContentUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ContentInfo contentInfo) {
                MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] onContentUpdated.")
                    .i4(contentInfo.getContentKind())
                    .b1(contentInfo.isExistScannedContent())
                    .b1(contentInfo.isExistUnScannedContent()));
            }
        });
    }

    /**
     * Stop ContentManager.
     */
    public synchronized void stop() {
        mMountListeners.clear();
        mScanListeners.clear();
        mContentListeners.clear();
    }

    /**
     * System reset.
     */
    @Override
    public synchronized void systemReset() {
        MLogger.info(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:IN] systemReset."));

        // KeywordSearch用キャッシュデータをクリア
        mFolderFileKeywordSearcher.tearDownAll();
        mCategoryKeywordSearcher.tearDownAll();

        // AlbumCoverArtをすべて削除
        if (null == mContext) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] Context is null."));
            return;
        }

        // CoverArtファイル全削除
        Path albumArtDirPath = Paths.get(mContext.getFilesDir().getAbsolutePath(), ALBUM_COVER_ART_FOLDER_NAME);
        FileUtility.deleteRecursively(albumArtDirPath.toFile());

        // MetaDataContentDatabaseをすべてクローズする
        for (Map.Entry<StorageVolumeInfo.Id, MediaContentDatabase> mediaContentDatabaseEntry
            : mMediaContentDatabaseMap.entrySet()) {
            mediaContentDatabaseEntry.getValue().close();
        }
        mMediaContentDatabaseMap.clear();
        mFolderFileDaoMap.clear();
        mMetaDataDaoMap.clear();
        for (Map.Entry<StorageVolumeInfo.Id, Boolean> entry : mSameDeviceMap.entrySet()) {
            entry.setValue(false);
        }

        // 世代管理している全VolumeのMediaContentDatabaseを初期化
        if (null != mStorageVolumeDao) {
            List<StorageVolumeEntity> entities = mStorageVolumeDao.loadStorageVolumeAll();
            for (StorageVolumeEntity entity : entities) {
                // DBファイルの削除
                File databaseFile = mContext.getDatabasePath(
                    MEDIA_CONTENT_DB_NAME_PREFIX + entity.getVolumeId().getUuid());
                SQLiteDatabase.deleteDatabase(databaseFile);

                // StorageVolume情報の初期化
                // 最終挿入日時、マウント状態は維持する
                entity.setContentInfo(ContentKind.FOLDERFILE, new ContentInfo(ContentKind.FOLDERFILE));
                entity.setContentInfo(ContentKind.METADATA, new ContentInfo(ContentKind.METADATA));
                entity.setContentInfo(ContentKind.COVERART, new ContentInfo(ContentKind.COVERART));
                entity.setScanInfo(new ScanInfo());
                mStorageVolumeDao.update(entity);

                // DBファイルの生成
                createMediaContentDatabaseIfNeeded(entity.getVolumeId());
            }
        }

        MLogger.info(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:OUT] systemReset."));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized int getScanStatus(@NonNull String volumeId) {
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] getScanStatus StorageVolumeDao is null."));
            return ScanStatus.UNEXECUTE;
        }
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        ScanInfo scanInfo = mStorageVolumeDao.loadScanInfo(id);
        if (null == scanInfo) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] getScanStatus scanInfo is null."));
            return ScanStatus.UNEXECUTE;
        }
        return scanInfo.getScanStatus();
    }

    /**
     * MDDB最大容量超過確認.
     *
     * @return 成否(true = MDDB登録可能 / false = MDDB登録不可)
     */
    boolean resizeMddbIfNeeded() {
        if ((null == mStorageVolumeDao) || (null == mContext)) {
            return false;
        }

        // MDDBの容量計算
        long mddbSize = calculateMddbSize();

        // MDDBの容量が最大容量以下の場合
        if (MDDB_MAX_DATA_SIZE > mddbSize) {
            return true;
        }

        // 一番古く接続されたアンマウントボリューム情報を取得
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeDao.findUnMountedVolumeInfoForOldConnection();
        if (null == storageVolumeEntity) {
            return false;
        }

        // カバーアートファイルの削除
        Path albumArtFolderPath = Paths.get(
            mContext.getFilesDir().getAbsolutePath(),
            ALBUM_COVER_ART_FOLDER_NAME,
            storageVolumeEntity.getVolumeId().getUuid());
        FileUtility.deleteRecursively(albumArtFolderPath.toFile());

        // MDDBの削除
        File databaseFile = mContext.getDatabasePath(
            MEDIA_CONTENT_DB_NAME_PREFIX + storageVolumeEntity.getVolumeId().getUuid());
        SQLiteDatabase.deleteDatabase(databaseFile);

        // StorageVolume情報の削除
        mStorageVolumeDao.deleteAll(storageVolumeEntity);

        return true;
    }

    /**
     * MDDBの容量を計算する.
     *
     * @return MDDB容量
     */
    private long calculateMddbSize() {
        if ((null == mStorageVolumeDao) || (null == mContext)) {
            return 0;
        }

        long mddbSize = 0;
        // StorageVolumeDatabaseの容量
        File storageVolumeDatabaseFile = mContext.getDatabasePath(VOLUME_DB_NAME);
        mddbSize += storageVolumeDatabaseFile.length();

        // MediaContentDatabaseの容量
        List<StorageVolumeEntity> entities = mStorageVolumeDao.loadStorageVolumeAll();
        for (StorageVolumeEntity entity : entities) {
            File databaseFile = mContext.getDatabasePath(
                MEDIA_CONTENT_DB_NAME_PREFIX + entity.getVolumeId().getUuid());
            mddbSize += databaseFile.length();
        }

        // カバーアートの容量
        Path albumArtDirPath = Paths.get(mContext.getFilesDir().getAbsolutePath(), ALBUM_COVER_ART_FOLDER_NAME);
        long albumArtDirSize = FileUtility.calculateDirectorySize(albumArtDirPath);
        mddbSize += albumArtDirSize;

        return mddbSize;
    }

    /**
     * Update isMddbSizeLimitReached.
     *
     * @param uuid                   ボリュームID
     * @param isMddbSizeLimitReached MddbSizeLimit有無
     */
    private void updateIsMddbSizeLimitReached(
        @NonNull String uuid,
        boolean isMddbSizeLimitReached) {
        MLogger.info(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:IN] "
            + "updateIsMddbSizeLimitReached start.").s10(uuid).b1(isMddbSizeLimitReached));

        if (null == mStorageVolumeDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateIsMddbSizeLimitReached Dao null."));
            return;
        }
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(uuid);
        ScanInfo scanInfo = mStorageVolumeDao.loadScanInfo(id);
        if (null == scanInfo) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateIsMddbSizeLimitReached scanInfo null."));
            return;
        }
        if (scanInfo.isMddbSizeLimitReached() == isMddbSizeLimitReached) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateIsMddbSizeLimitReached Update No need."));
            return;
        }

        scanInfo.setIsMddbSizeLimitReached(isMddbSizeLimitReached);
        mStorageVolumeDao.updateScanInfo(id, scanInfo);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void subscribeMountListener(@NonNull MountListener listener) {
        // noinspection ConstantConditions
        if (null == listener) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] subscribeMountListener listener is null."));
            throw new NullPointerException("listener is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] subscribeMountListener start."));
        mMountListeners.add(listener);

        new Thread(new MountListenerRunnable(this, listener)).start();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void unsubscribeMountListener(@NonNull MountListener listener) {
        // noinspection ConstantConditions
        if (null == listener) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] unsubscribeMountListener listener is null."));
            throw new NullPointerException("listener is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] unsubscribeMountListener start."));
        mMountListeners.remove(listener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void subscribeScanListener(@NonNull ScanListener listener) {
        // noinspection ConstantConditions
        if (null == listener) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] subscribeScanListener listener is null."));
            throw new NullPointerException("listener is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] subscribeScanListener start."));
        mScanListeners.add(listener);

        new Thread(new ScanListenerRunnable(this, listener)).start();

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void unsubscribeScanListener(@NonNull ScanListener listener) {
        // noinspection ConstantConditions
        if (null == listener) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] unsubscribeScanListener listener is null."));
            throw new NullPointerException("listener is null");
        }
        MLogger.debug(
            log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][DEBUG] unsubscribeScanListener start."));
        mScanListeners.remove(listener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void subscribeContentListener(@NonNull ContentListener listener) {
        // noinspection ConstantConditions
        if (null == listener) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] subscribeContentListener listener is null."));
            throw new NullPointerException("listener is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] subscribeContentListener start."));
        mContentListeners.add(listener);

        new Thread(new ContentListenerRunnable(this, listener)).start();

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void unsubscribeContentListener(@NonNull ContentListener listener) {
        // noinspection ConstantConditions
        if (null == listener) {
            MLogger.error(
                log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] unsubscribeContentListener listener is null."));
            throw new NullPointerException("listener is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] unsubscribeContentListener start."));
        mContentListeners.remove(listener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized int findCategoryListItemNum(@NonNull StorageVolumeInfo.Id volumeId,
                                                    @NonNull CategoryListItem.Id categoryListItemId,
                                                    @CategoryKind int categoryKind) {
        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(
                log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findCategoryListItemNum volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == categoryListItemId) {
            MLogger.error(
                log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][ERROR] findCategoryListItemNum categoryListItemId is null."));
            throw new NullPointerException("categoryListItemId is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findCategoryListItemNum start.")
            .s10(volumeId.getUuid())
            .i8(categoryListItemId.getIds().get(0))
            .i8(categoryListItemId.getIds().get(1))
            .i8(categoryListItemId.getIds().get(2))
            .i8(categoryListItemId.getIds().get(3))
            .i8(categoryListItemId.getCategories().get(0))
            .i8(categoryListItemId.getCategories().get(1))
            .i8(categoryListItemId.getCategories().get(2))
            .i8(categoryListItemId.getCategories().get(3))
        );
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListItemNum StorageVolumeDao is null."));
            return 0;
        }

        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(
                log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][ERROR] findCategoryListItemNum This volume is not mounted."));
            return 0;
        }

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(
                log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findCategoryListItemNum MetaDataDao is null."));
            return 0;
        }

        List<Long> ids = categoryListItemId.getIds();
        @NarrowDownType int narrowDownType = NarrowDownAnalyzer.analyze(categoryListItemId, categoryKind);
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryListItemNum Narrow Down Type.").i4(narrowDownType));

        switch (narrowDownType) {
            case NarrowDownType.ALBUM: {
                int count = metaDataDao.countAlbumNumAll();
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.ALBUM_IN_ARTIST: {
                int count = metaDataDao.countAlbumNumInArtist(ids.get(0));
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.ARTIST: {
                int count = metaDataDao.countArtistNumAll();
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.GENRE: {
                int count = metaDataDao.countGenreNumAll();
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.PLAYLIST: {
                int count = metaDataDao.countPlaylistNumAll();
                MLogger.debug(log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.TRACK: {
                int count = metaDataDao.countTrackNumAll();
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.TRACK_IN_ALBUM: {
                int count = metaDataDao.countTrackNumInAlbum(ids.get(0));
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.TRACK_IN_ALBUM_IN_ARTIST: {
                int count = metaDataDao.countTrackNumInAlbumInArtist(ids.get(0), ids.get(1));
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.TRACK_IN_ARTIST: {
                int count = metaDataDao.countTrackNumInArtist(ids.get(0));
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.TRACK_IN_GENRE: {
                int count = metaDataDao.countTrackNumInGenre(ids.get(0));
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(count));
                return count;
            }
            case NarrowDownType.TRACK_IN_PLAYLIST: {
                byte[] binaryTrackIds = metaDataDao.loadTrackIdsInPlaylist(ids.get(0));
                List<Long> trackIds = ContentManagerUtility.toLongListFrom(binaryTrackIds);
                MLogger.debug(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][DEBUG] findCategoryListItemNum end.").i4(trackIds.size()));
                return trackIds.size();
            }
            case NarrowDownType.NONE:
            case NarrowDownType.UNKNOWN:
            default: {
                MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] "
                    + "findCategoryListItemNum Impossible of transition to specified CategoryKind."));
                throw new IllegalArgumentException("Impossible of transition to specified CategoryKind");
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public synchronized List<CategoryListItem> findCategoryListItems(@NonNull StorageVolumeInfo.Id volumeId,
                                                                     @NonNull CategoryListItem.Id categoryListItemId,
                                                                     @CategoryKind int categoryKind,
                                                                     int startIndex,
                                                                     int itemNum) {
        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListItems volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == categoryListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListItems categoryListItemId is null."));
            throw new NullPointerException("categoryListItemId is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findCategoryListItems start.")
            .s10(volumeId.getUuid())
            .i8(categoryListItemId.getIds().get(0))
            .i8(categoryListItemId.getIds().get(1))
            .i8(categoryListItemId.getIds().get(2))
            .i8(categoryListItemId.getIds().get(3))
            .i8(categoryListItemId.getCategories().get(0))
            .i8(categoryListItemId.getCategories().get(1))
            .i8(categoryListItemId.getCategories().get(2))
            .i8(categoryListItemId.getCategories().get(3))
            .i4(categoryKind)
            .i4(startIndex)
            .i4(itemNum)
        );
        // 取得開始位置が1以上か判定
        if (1 > startIndex) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListItems startIndex less than 1."));
            throw new IllegalArgumentException("startIndex less than 1");
        }
        // 取得数が0以上か判定
        if (0 > itemNum) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListItems itemNum less than 0."));
            throw new IllegalArgumentException("itemNum less than 0");
        }
        // StorageVolumeDaoが有効か判定
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListItems StorageVolumeDao is null."));
            return Collections.emptyList();
        }
        // マウント済みか判定
        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListItems This volume is not mounted."));
            return Collections.emptyList();
        }
        // 絞り込み条件取得
        @NarrowDownType int narrowDownType = NarrowDownAnalyzer.analyze(categoryListItemId, categoryKind);
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryListItems Narrow Down Type.")
            .i4(narrowDownType));

        // 絞り込み条件別にカテゴリリスト取得
        switch (narrowDownType) {
            case NarrowDownType.ALBUM: {
                return loadAlbumItemsAll(volumeId, startIndex, itemNum);
            }
            case NarrowDownType.ALBUM_IN_ARTIST: {
                return loadAlbumsInArtist(volumeId, categoryListItemId, startIndex, itemNum);
            }
            case NarrowDownType.ARTIST: {
                return loadArtistsAll(volumeId, startIndex, itemNum);
            }
            case NarrowDownType.GENRE: {
                return loadGenresAll(volumeId, startIndex, itemNum);
            }
            case NarrowDownType.PLAYLIST: {
                return loadPlaylistsAll(volumeId, startIndex, itemNum);
            }
            case NarrowDownType.TRACK: {
                return loadTracksAll(volumeId, startIndex, itemNum);
            }
            case NarrowDownType.TRACK_IN_ALBUM: {
                return loadTracksInAlbum(volumeId, categoryListItemId, startIndex, itemNum);
            }
            case NarrowDownType.TRACK_IN_ALBUM_IN_ARTIST: {
                return loadTracksInAlbumInArtist(volumeId, categoryListItemId, startIndex, itemNum);
            }
            case NarrowDownType.TRACK_IN_ARTIST: {
                return loadTracksInArtist(volumeId, categoryListItemId, startIndex, itemNum);
            }
            case NarrowDownType.TRACK_IN_GENRE: {
                return loadTracksInGenre(volumeId, categoryListItemId, startIndex, itemNum);
            }
            case NarrowDownType.TRACK_IN_PLAYLIST: {
                return loadTracksInPlaylist(volumeId, categoryListItemId, startIndex, itemNum);
            }
            case NarrowDownType.NONE:
            case NarrowDownType.UNKNOWN:
            default: {
                MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findCategoryListItems "
                    + "Impossible of transition to specified CategoryKind."));
                throw new IllegalArgumentException("Impossible of transition to specified CategoryKind");
            }
        }
    }

    /**
     * 指定PlaylistIDのTrack一覧を指定範囲分返却する.
     *
     * @param volumeId           VolumeID
     * @param categoryListItemId Category Item ID(Playlist ID)
     * @param startIndex         開始位置
     * @param itemNum            返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadTracksInPlaylist(@NonNull StorageVolumeInfo.Id volumeId,
                                                        @NonNull CategoryListItem.Id categoryListItemId,
                                                        int startIndex,
                                                        int itemNum) {
        List<Long> ids = categoryListItemId.getIds();
        List<Integer> categories = categoryListItemId.getCategories();
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }

        // 指定Playlist配下の全Track取得
        List<MetaDataTrackEntity> trackEntities = metaDataDao.loadTracksInPlaylist(ids.get(0), startIndex, itemNum);

        // MetaDataTrackEntityから、CategoryListItemに設定
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataTrackEntity trackEntity : trackEntities) {
            CategoryListItem.Id itemId = new CategoryListItem.Id(ids.get(0), categories.get(0),
                trackEntity.getTrackId(), CategoryKind.SONG,
                trackEntity.getIndex(), CategoryKind.UNKNOWN);
            CategoryListItem item = new CategoryListItem(itemId, trackEntity.getTrackName(), "");
            categoryListItems.add(item);
        }

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));

        return categoryListItems;
    }

    /**
     * 指定Genre IDのTrack一覧を指定範囲分返却する.
     *
     * @param volumeId           VolumeID
     * @param categoryListItemId Category Item ID(Genre ID)
     * @param startIndex         開始位置
     * @param itemNum            返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadTracksInGenre(@NonNull StorageVolumeInfo.Id volumeId,
                                                     @NonNull CategoryListItem.Id categoryListItemId,
                                                     int startIndex,
                                                     int itemNum) {
        List<Long> ids = categoryListItemId.getIds();
        List<Integer> categories = categoryListItemId.getCategories();
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataTrackEntity> trackEntities =
            metaDataDao.loadTracksInGenre(ids.get(0), startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataTrackEntity trackEntity : trackEntities) {
            CategoryListItem.Id itemId = new CategoryListItem.Id(ids.get(0), categories.get(0),
                trackEntity.getTrackId(), CategoryKind.SONG);
            CategoryListItem item = new CategoryListItem(itemId, trackEntity.getTrackName(), "");
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * 指定Artist IDのTrack一覧を指定範囲分返却する.
     *
     * @param volumeId           VolumeID
     * @param categoryListItemId Category Item ID(Artist ID)
     * @param startIndex         開始位置
     * @param itemNum            返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadTracksInArtist(@NonNull StorageVolumeInfo.Id volumeId,
                                                      @NonNull CategoryListItem.Id categoryListItemId,
                                                      int startIndex,
                                                      int itemNum) {
        List<Long> ids = categoryListItemId.getIds();
        List<Integer> categories = categoryListItemId.getCategories();
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataTrackEntity> trackEntities =
            metaDataDao.loadTracksInArtist(ids.get(0), startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataTrackEntity trackEntity : trackEntities) {
            CategoryListItem.Id itemId = new CategoryListItem.Id(ids.get(0), categories.get(0),
                trackEntity.getTrackId(), CategoryKind.SONG);
            CategoryListItem item = new CategoryListItem(itemId, trackEntity.getTrackName(), "");
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * 指定Artist内の指定AlbumのTrack一覧を指定範囲分返却する.
     *
     * @param volumeId           VolumeID
     * @param categoryListItemId Category Item ID(Album in Artist ID)
     * @param startIndex         開始位置
     * @param itemNum            返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadTracksInAlbumInArtist(@NonNull StorageVolumeInfo.Id volumeId,
                                                             @NonNull CategoryListItem.Id categoryListItemId,
                                                             int startIndex,
                                                             int itemNum) {
        List<Long> ids = categoryListItemId.getIds();
        List<Integer> categories = categoryListItemId.getCategories();
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataTrackEntity> trackEntities =
            metaDataDao.loadTracksInAlbumInArtist(ids.get(0), ids.get(1), startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataTrackEntity trackEntity : trackEntities) {
            CategoryListItem.Id itemId = new CategoryListItem.Id(ids.get(0), categories.get(0),
                ids.get(1), categories.get(1), trackEntity.getTrackId(), CategoryKind.SONG);
            CategoryListItem item = new CategoryListItem(itemId, trackEntity.getTrackName(), "");
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * 指定AlbumのTrack一覧を指定範囲分返却する.
     *
     * @param volumeId           VolumeID
     * @param categoryListItemId Category Item ID(Album ID)
     * @param startIndex         開始位置
     * @param itemNum            返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadTracksInAlbum(@NonNull StorageVolumeInfo.Id volumeId,
                                                     @NonNull CategoryListItem.Id categoryListItemId,
                                                     int startIndex,
                                                     int itemNum) {
        List<Long> ids = categoryListItemId.getIds();
        List<Integer> categories = categoryListItemId.getCategories();
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataTrackEntity> trackEntities =
            metaDataDao.loadTracksInAlbum(ids.get(0), startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataTrackEntity trackEntity : trackEntities) {
            CategoryListItem.Id itemId = new CategoryListItem.Id(ids.get(0), categories.get(0),
                trackEntity.getTrackId(), CategoryKind.SONG);
            CategoryListItem item = new CategoryListItem(itemId, trackEntity.getTrackName(), "");
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * Track一覧を指定範囲分返却する.
     *
     * @param volumeId   VolumeID
     * @param startIndex 開始位置
     * @param itemNum    返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadTracksAll(@NonNull StorageVolumeInfo.Id volumeId, int startIndex, int itemNum) {
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataTrackEntity> trackEntities = metaDataDao.loadTracksAll(startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataTrackEntity trackEntity : trackEntities) {
            CategoryListItem.Id itemId = new CategoryListItem.Id(trackEntity.getTrackId(), CategoryKind.SONG);
            CategoryListItem item = new CategoryListItem(itemId, trackEntity.getTrackName(), "");
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * Playlist一覧を指定範囲分返却する.
     *
     * @param volumeId   VolumeID
     * @param startIndex 開始位置
     * @param itemNum    返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadPlaylistsAll(@NonNull StorageVolumeInfo.Id volumeId,
                                                    int startIndex,
                                                    int itemNum) {
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataPlaylistEntity> playlistEntities = metaDataDao.loadPlaylistsAll(startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataPlaylistEntity playlistEntity : playlistEntities) {
            CategoryListItem.Id itemId =
                new CategoryListItem.Id(playlistEntity.getPlaylistId(), CategoryKind.PLAYLIST);
            CategoryListItem item = new CategoryListItem(itemId, playlistEntity.getPlaylistName(), "");
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * Genre一覧を指定範囲分返却する.
     *
     * @param volumeId   VolumeID
     * @param startIndex 開始位置
     * @param itemNum    返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadGenresAll(@NonNull StorageVolumeInfo.Id volumeId, int startIndex, int itemNum) {
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataGenreEntity> genreEntities = metaDataDao.loadGenresAll(startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataGenreEntity genreEntity : genreEntities) {
            CategoryListItem.Id itemId = new CategoryListItem.Id(genreEntity.getGenreId(), CategoryKind.GENRE);
            CategoryListItem item = new CategoryListItem(itemId, genreEntity.getGenreName(), "");
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * Artist一覧を指定範囲分返却する.
     *
     * @param volumeId   VolumeID
     * @param startIndex 開始位置
     * @param itemNum    返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadArtistsAll(@NonNull StorageVolumeInfo.Id volumeId, int startIndex, int itemNum) {
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataArtistEntity> artistEntities = metaDataDao.loadArtistsAll(startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataArtistEntity artistEntity : artistEntities) {
            CategoryListItem.Id itemId =
                new CategoryListItem.Id(artistEntity.getArtistId(), CategoryKind.ARTIST);
            CategoryListItem item = new CategoryListItem(itemId, artistEntity.getArtistName(), "");
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * 指定Artist内のAlbum一覧を指定範囲分返却する.
     *
     * @param volumeId           VolumeID
     * @param categoryListItemId Category Item ID(Album in Artist ID)
     * @param startIndex         開始位置
     * @param itemNum            返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadAlbumsInArtist(@NonNull StorageVolumeInfo.Id volumeId,
                                                      @NonNull CategoryListItem.Id categoryListItemId,
                                                      int startIndex,
                                                      int itemNum) {
        List<Long> ids = categoryListItemId.getIds();
        List<Integer> categories = categoryListItemId.getCategories();
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataAlbumEntity> albumEntities = metaDataDao.loadAlbumsInArtist(ids.get(0),
            startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataAlbumEntity albumEntity : albumEntities) {
            CategoryListItem.Id itemId = new CategoryListItem.Id(ids.get(0), categories.get(0),
                albumEntity.getAlbumId(), CategoryKind.ALBUM);
            CategoryListItem item =
                new CategoryListItem(itemId, albumEntity.getAlbumName(), albumEntity.getCoverArtPath());
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * Album一覧を指定範囲分返却する.
     *
     * @param volumeId   VolumeID
     * @param startIndex 開始位置
     * @param itemNum    返却件数
     * @return Track一覧
     */
    @NonNull
    private List<CategoryListItem> loadAlbumItemsAll(@NonNull StorageVolumeInfo.Id volumeId,
                                                     int startIndex,
                                                     int itemNum) {
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findCategoryListItems MetaDataDao is null."));
            return Collections.emptyList();
        }
        List<MetaDataAlbumEntity> albumEntities = metaDataDao.loadAlbumsAll(startIndex - 1, itemNum);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        for (MetaDataAlbumEntity albumEntity : albumEntities) {
            CategoryListItem.Id itemId =
                new CategoryListItem.Id(albumEntity.getAlbumId(), CategoryKind.ALBUM);
            CategoryListItem item =
                new CategoryListItem(itemId, albumEntity.getAlbumName(), albumEntity.getCoverArtPath());
            categoryListItems.add(item);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] findCategoryListItems end.")
            .i4(categoryListItems.size()));
        return categoryListItems;
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public synchronized List<SectionIndex> findCategoryListSectionIndexes(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull CategoryListItem.Id categoryListItemId,
        @CategoryKind int categoryKind) {

        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListSectionIndexes volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == categoryListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListItems categoryListItemId is null."));
            throw new NullPointerException("categoryListItemId is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findCategoryListSectionIndexes start.")
            .s10(volumeId.getUuid())
            .i8(categoryListItemId.getIds().get(0))
            .i8(categoryListItemId.getIds().get(1))
            .i8(categoryListItemId.getIds().get(2))
            .i8(categoryListItemId.getIds().get(3))
            .i8(categoryListItemId.getCategories().get(0))
            .i8(categoryListItemId.getCategories().get(1))
            .i8(categoryListItemId.getCategories().get(2))
            .i8(categoryListItemId.getCategories().get(3))
            .i4(categoryKind)
        );

        // 絞り込み条件取得
        @NarrowDownType int narrowDownType = NarrowDownAnalyzer.analyze(categoryListItemId, categoryKind);
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryListSectionIndexes Narrow Down Type.").i4(narrowDownType));
        // アルファベティカルジャンプ対象の絞り込み条件か判定
        if (!SectionIndexer.isEnabledCategory(narrowDownType)) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findCategoryListSectionIndexes "
                + "Impossible of transition to specified CategoryKind."));
            throw new IllegalArgumentException("Impossible of transition to specified CategoryKind");
        }

        // MetaDataDao取得
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryListSectionIndexes MetaDataDao is null."));
            return Collections.emptyList();
        }

        // カテゴリトークンとインデックスリスト取得
        Pair<CategoryToken, List<SectionIndex>> categoryTokenListPair = SectionIndexer.findCategoryToken(
            metaDataDao, volumeId, categoryListItemId, categoryKind, narrowDownType);

        // 要求のvolumeID及びカテゴリが、保持するインデックスリストに該当するか判定
        CategoryToken token = new CategoryToken(volumeId, categoryListItemId, categoryKind);
        if (!categoryTokenListPair.first.equals(token)) {
            return Collections.emptyList();
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryListSectionIndexes end."));

        // インデックスリスト返却
        return categoryTokenListPair.second;
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public synchronized String findFilePath(@NonNull StorageVolumeInfo.Id volumeId,
                                            @NonNull CategoryListItem.Id categoryListItemId) {
        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath(CategoryList) volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == categoryListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath(CategoryList) categoryListItemId is null."));
            throw new NullPointerException("folderFileListItemId is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findFilePath start.")
            .s10(volumeId.getUuid())
            .i8(categoryListItemId.getIds().get(0))
            .i8(categoryListItemId.getIds().get(1))
            .i8(categoryListItemId.getIds().get(2))
            .i8(categoryListItemId.getIds().get(3))
            .i8(categoryListItemId.getCategories().get(0))
            .i8(categoryListItemId.getCategories().get(1))
            .i8(categoryListItemId.getCategories().get(2))
            .i8(categoryListItemId.getCategories().get(3))
        );

        List<NarrowDownCondition> narrowDownConditions = categoryListItemId.getNarrowDownConditions();
        // 指定アイテムがTrackであるかを、最下層のカテゴリ種別がSONGかどうかで判定する.
        // narrowDownConditionsは階層の降順に並んでいるため、一度昇順に並び替え、
        // 先頭からカテゴリ種別をチェックしていく.
        // 最初の有効カテゴリがSONGであれば、当該アイテムがTrackであると判定する.
        Collections.reverse(narrowDownConditions);
        long trackId = 0;
        for (NarrowDownCondition narrowDownCondition : narrowDownConditions) {
            if (CategoryKind.UNKNOWN == narrowDownCondition.getCategoryKind()) {
                continue;
            }
            if (CategoryKind.SONG != narrowDownCondition.getCategoryKind()) {
                throw new IllegalArgumentException("The category of this item is not SONG");
            }
            trackId = narrowDownCondition.getId();
            MLogger.debug(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][DEBUG] findFilePath Specified Track ID.").i8(trackId));
            break;
        }

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath(CategoryList) StorageVolumeDao is null."));
            return "";
        }

        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath(CategoryList) This volume is not mounted."));
            return "";
        }

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath(CategoryList) MetaDataDao is null."));
            return "";
        }

        String pathWithoutMountPath = metaDataDao.loadFilePathWithoutMountPathByTrack(trackId);
        if ((null == pathWithoutMountPath) || (pathWithoutMountPath.isEmpty())) {
            return "";
        }

        StorageVolumeInfo storageVolumeInfo = mStorageVolumeDao.loadStorageVolumeInfo(volumeId);
        if (null == storageVolumeInfo) {
            return "";
        }
        String mountPath = storageVolumeInfo.getMountPath();

        String fullPath = mountPath + pathWithoutMountPath;
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findFilePath(CategoryList) end.").s10(fullPath));
        return fullPath;
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public synchronized String findFilePath(@NonNull StorageVolumeInfo.Id volumeId,
                                            @NonNull FolderFileListItem.Id folderFileListItemId) {
        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == folderFileListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath folderFileListItemId is null."));
            throw new NullPointerException("folderFileListItemId is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findFilePath start.")
            .s10(volumeId.getUuid())
            .i8(folderFileListItemId.getId()));

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath StorageVolumeDao is null."));
            return "";
        }

        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath This volume is not mounted."));
            return "";
        }

        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath FolderFileDao is null."));
            return "";
        }

        @FolderFileKind int folderFileKind = folderFileDao.getFolderFileKind(folderFileListItemId.getId());
        // 指定IDがデータベースに存在するか判定
        if (FolderFileKind.UNKNOWN == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFilePath This is an invalid ID."));
            return "";
        }
        // 指定IDがファイルか判定
        if (FolderFileKind.FOLDER == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFilePath This is not a folder."));
            throw new IllegalArgumentException("Not File");
        }

        String pathWithoutMountPath = folderFileDao.loadPathWithoutMountPath(folderFileListItemId.getId());
        if ((null == pathWithoutMountPath) || (pathWithoutMountPath.isEmpty())) {
            return "";
        }

        StorageVolumeInfo storageVolumeInfo = mStorageVolumeDao.loadStorageVolumeInfo(volumeId);
        if (null == storageVolumeInfo) {
            return "";
        }
        String mountPath = storageVolumeInfo.getMountPath();

        String fullPath = mountPath + pathWithoutMountPath;
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findFilePath end.").s10(fullPath));
        return fullPath;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized int findFolderFileListItemNum(@NonNull StorageVolumeInfo.Id volumeId,
                                                      @NonNull FolderFileListItem.Id folderFileListItemId) {
        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItemNum volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == folderFileListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItemNum folderFileListItemId is null."));
            throw new NullPointerException("folderFileListItemId is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findFolderFileListItemNum start.")
            .s10(volumeId.getUuid())
            .i8(folderFileListItemId.getId()));

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItemNum StorageVolumeDao is null."));
            return 0;
        }

        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItemNum This volume is not mounted."));
            return 0;
        }

        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItemNum FolderFileDao is null."));
            return 0;
        }

        if (!folderFileDao.hasRecord()) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFolderFileListItemNum no record."));
            return 0;
        }

        // 指定IDがデータベースに存在するか判定
        @FolderFileKind int folderFileKind = folderFileDao.getFolderFileKind(folderFileListItemId.getId());
        if (FolderFileKind.UNKNOWN == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItemNum This is an invalid ID."));
            return 0;
        }
        // 指定IDがフォルダか判定
        if (FolderFileKind.FILE == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItemNum This is not a folder."));
            throw new IllegalArgumentException("Not Folder");
        }

        int folderFileNum = folderFileDao.countFolderFileNumIn(folderFileListItemId.getId());
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findFolderFileListItemNum end.").i4(folderFileNum));
        return folderFileNum;
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public synchronized List<FolderFileListItem> findFolderFileListItems(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull FolderFileListItem.Id folderFileListItemId,
        int startIndex,
        int itemNum) {
        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == folderFileListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems folderFileListItemId is null."));
            throw new NullPointerException("folderFileListItemId is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findFolderFileListItems start.")
            .s10(volumeId.getUuid())
            .i8(folderFileListItemId.getId())
            .i4(startIndex)
            .i4(itemNum));

        // 取得開始位置が1以上か判定
        if (1 > startIndex) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems StartIndex less than 1."));
            throw new IllegalArgumentException("startIndex less than 1");
        }
        // 取得数が0以上か判定
        if (0 > itemNum) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems itemNum less than 0."));
            throw new IllegalArgumentException("itemNum less than 0");
        }
        // StorageVolumeDaoが有効か判定
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems StorageVolumeDao is null."));
            return Collections.emptyList();
        }
        // マウント済みか判定
        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems This volume is not mounted."));
            return Collections.emptyList();
        }
        // FolderFileDao取得
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems FolderFileDao is null."));
            return Collections.emptyList();
        }
        // FolderFileDaoにレコードがあるか判定
        if (!folderFileDao.hasRecord()) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems no record."));
            return Collections.emptyList();
        }
        // 指定IDがデータベースに存在するか判定
        @FolderFileKind int folderFileKind = folderFileDao.getFolderFileKind(folderFileListItemId.getId());
        if (FolderFileKind.UNKNOWN == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems This is an invalid ID."));
            return Collections.emptyList();
        }
        // 指定IDがフォルダか判定
        if (FolderFileKind.FILE == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListItems This is not a folder."));
            throw new IllegalArgumentException("Not Folder");
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] loadFolderFileListIn start."));
        // フォルダファイルリスト取得
        List<FolderFileListItem> folderFileListItems = folderFileDao.loadFolderFileListIn(
            folderFileListItemId.getId(),
            startIndex - 1,
            itemNum);

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findFolderFileListItems end.")
            .i4(folderFileListItems.size()));

        return folderFileListItems;
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public synchronized List<SectionIndex> findFolderFileListSectionIndexes(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull FolderFileListItem.Id folderFileListItemId) {

        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListSectionIndexes volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == folderFileListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListSectionIndexes folderFileListItemId is null."));
            throw new NullPointerException("categoryListItemId is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryListSectionIndexes start.")
            .s10(volumeId.getUuid())
            .i8(folderFileListItemId.getId())
        );

        // FolderFileDao取得
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListSectionIndexes FolderFileDao is null."));
            return Collections.emptyList();
        }
        // 指定IDがデータベースに存在するか判定
        @FolderFileKind int folderFileKind = folderFileDao.getFolderFileKind(folderFileListItemId.getId());
        if (FolderFileKind.UNKNOWN == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListSectionIndexes This is an invalid ID."));
            return Collections.emptyList();
        }
        // 指定IDがフォルダか判定
        if (FolderFileKind.FILE == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFolderFileListSectionIndexes This is not a folder."));
            throw new IllegalArgumentException("Not Folder");
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findFolderFileToken start."));
        // フォルダファイルトークンとインデックスリスト取得
        Pair<FolderFileToken, List<SectionIndex>> folderFileTokenListPair = SectionIndexer.findFolderFileToken(
            folderFileDao, volumeId, folderFileListItemId);

        // 要求のvolumeID及びカテゴリが、保持するインデックスリストに該当するか判定
        FolderFileToken token = new FolderFileToken(volumeId, folderFileListItemId);
        if (!folderFileTokenListPair.first.equals(token)) {
            return Collections.emptyList();
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryListSectionIndexes end."));

        // インデックスリスト返却
        return folderFileTokenListPair.second;
    }

    /**
     * {@inheritDoc}
     */
    @Nullable
    @Override
    public FolderFileKeywordSearchToken setUpFolderFileKeywordSearch(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull FolderFileListItem.Id folderFileListItemId) {

        return setUpFolderFileKeywordSearchProcess(
            volumeId,
            folderFileListItemId,
            FolderFileKeywordSearchType.FOLDERFILE,
            "setUpFolderFileKeywordSearch");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tearDownFolderFileKeywordSearch(@NonNull FolderFileKeywordSearchToken keywordFolderFileSearchToken) {

        tearDownFolderFileKeywordSearchProcess(keywordFolderFileSearchToken, "tearDownFolderFileKeywordSearch");
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public List<FolderFileListItem> findFolderFileKeywordSearchList(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword) {

        return findFolderFileKeywordSearchListProcess(
            folderFileKeywordSearchToken, keyword, "findFolderFileKeywordSearchList");
    }

    @NonNull
    @Override
    public Set<String> findFolderFileKeywordSearchCharacterCandidates(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword) {

        return findFolderFileKeywordSearchCharacterCandidatesProcess(
            folderFileKeywordSearchToken,
            keyword);
    }

    /**
     * {@inheritDoc}
     */
    @Nullable
    @Override
    public FolderFileKeywordSearchToken setUpAllFileKeywordSearch(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull FolderFileListItem.Id folderFileListItemId) {

        return setUpFolderFileKeywordSearchProcess(
            volumeId,
            folderFileListItemId,
            FolderFileKeywordSearchType.ALLSONG,
            "setUpFolderFileKeywordSearchProcess");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tearDownAllFileKeywordSearch(@NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken) {
        tearDownFolderFileKeywordSearchProcess(folderFileKeywordSearchToken, "tearDownAllFileKeywordSearch");
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public List<FolderFileListItem> findAllFileKeywordSearchList(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword) {
        return findFolderFileKeywordSearchListProcess(
            folderFileKeywordSearchToken, keyword, "findAllFileKeywordSearchList");
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public Set<String> findAllFileKeywordSearchCharacterCandidates(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword) {

        return findFolderFileKeywordSearchCharacterCandidatesProcess(
            folderFileKeywordSearchToken,
            keyword);
    }

    /**
     * FolderFileのKeywordSearch開始.
     *
     * @param volumeId             ボリュームID
     * @param folderFileListItemId フォルダID
     * @param type                 Folder/Fileリスト、あるいはAllSongリストを検索するか指定
     * @param processName          実行処理名
     * @return FolderFileのKeywordSearchトークン
     */
    private FolderFileKeywordSearchToken setUpFolderFileKeywordSearchProcess(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull FolderFileListItem.Id folderFileListItemId,
        @FolderFileKeywordSearchType int type,
        @NonNull String processName) {

        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] " + processName + " volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == folderFileListItemId) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] " + processName + " folderFileListItemId is null."));
            throw new NullPointerException("folderFileListItemId is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] " + processName + " start.")
            .s10(volumeId.getUuid())
            .i8(folderFileListItemId.getId())
        );

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] " + processName + " StorageVolumeDao is null."));
            return null;
        }
        // マウント済みか判定
        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] " + processName + " This volume is not mounted."));
            return null;
        }

        // FolderFileDao取得
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] " + processName + " FolderFileDao is null."));
            return null;
        }
        // コンテンツがあるか判定
        if (!folderFileDao.hasRecord()) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] " + processName + " FolderFileDao has no contents."));
            return null;
        }
        // 指定IDがデータベースに存在するか判定
        @FolderFileKind int folderFileKind = folderFileDao.getFolderFileKind(folderFileListItemId.getId());
        if (FolderFileKind.UNKNOWN == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] " + processName + " This is an invalid ID."));
            return null;
        }
        // 指定IDがフォルダか判定
        if (FolderFileKind.FILE == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] " + processName + " This is not a folder."));
            throw new IllegalArgumentException("Not Folder");
        }

        // フォルダファイルリストのKeywordSearch開始
        FolderFileKeywordSearchToken folderFileKeywordSearchToken = mFolderFileKeywordSearcher.setUp(
            folderFileDao, volumeId, folderFileListItemId, type);

        MLogger.debug(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][DEBUG] " + processName + " end."));

        return folderFileKeywordSearchToken;
    }

    /**
     * FolderFileのKeywordSearch終了.
     *
     * @param folderFileKeywordSearchToken FolderFileのKeywordSearchのトークン
     * @param processName                  実行処理名
     */
    private void tearDownFolderFileKeywordSearchProcess(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String processName) {

        // noinspection ConstantConditions
        if (null == folderFileKeywordSearchToken) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] " + processName + " folderFileKeywordSearchToken is null."));
            throw new NullPointerException("folderFileKeywordSearchToken is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] " + processName + " start.")
            .s10(folderFileKeywordSearchToken.getStorageVolumeInfoId().getUuid())
            .i8(folderFileKeywordSearchToken.getFolderFileListItemId().getId())
        );

        // フォルダファイルリストのKeywordSearch終了
        mFolderFileKeywordSearcher.tearDown(folderFileKeywordSearchToken);

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] " + processName + " end."));
    }

    /**
     * FolderFileのKeywordSearch実行.
     *
     * @param folderFileKeywordSearchToken FolderFileのKeywordSearchのトークン
     * @param keyword                      キーワード
     * @param processName                  実行処理名
     * @return FolderFileのKeywordSearchリスト
     */
    @NonNull
    private List<FolderFileListItem> findFolderFileKeywordSearchListProcess(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword,
        @NonNull String processName) {

        // noinspection ConstantConditions
        if (null == folderFileKeywordSearchToken) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] " + processName + " folderFileKeywordSearchToken is null."));
            throw new NullPointerException("folderFileKeywordSearchToken is null");
        }
        // noinspection ConstantConditions
        if (null == keyword) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] " + processName + " keyword is null."));
            throw new NullPointerException("keyword is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] " + processName + " start.")
            .s10(folderFileKeywordSearchToken.getStorageVolumeInfoId().getUuid())
            .i8(folderFileKeywordSearchToken.getFolderFileListItemId().getId())
            .s10(keyword)
        );

        // 一文字以上か判定
        if (keyword.isEmpty()) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] " + processName + " keyword is empty."));
            throw new IllegalArgumentException("keyword is empty");
        }

        // フォルダファイルリストのKeywordSearch実行
        List<FolderFileListItem> items =
            mFolderFileKeywordSearcher.findItems(folderFileKeywordSearchToken, keyword);

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] " + processName + " end.")
            .i4(items.size()));

        return items;
    }

    /**
     * Tokenで指定したリストの中で、キーワードを含むタイトルの、キーワードの次の文字を抽出する.
     *
     * @param folderFileKeywordSearchToken リストを指定するToken
     * @param keyword                      検索キーワード
     * @return 検索候補文字
     */
    @NonNull
    private Set<String> findFolderFileKeywordSearchCharacterCandidatesProcess(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword) {

        // noinspection ConstantConditions
        if (null == folderFileKeywordSearchToken) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findFolderFileKeywordSearchCharacterCandidatesProcess is null."));
            throw new NullPointerException("folderFileKeywordSearchToken is null");
        }
        // noinspection ConstantConditions
        if (null == keyword) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] keyword is null."));
            throw new NullPointerException("keyword is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] start.")
            .s10(folderFileKeywordSearchToken.getStorageVolumeInfoId().getUuid())
            .i8(folderFileKeywordSearchToken.getFolderFileListItemId().getId())
            .s10(keyword)
        );

        // フォルダファイルリストのIntelligentSearch実行
        Set<String> chars;
        if (keyword.isEmpty()) {
            // 空文字の場合
            chars = mFolderFileKeywordSearcher.findCharacterCandidatesForEmpty(folderFileKeywordSearchToken);
        } else {
            // 一文字以上ある場合
            chars = mFolderFileKeywordSearcher.findCharacterCandidates(folderFileKeywordSearchToken, keyword);
        }

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] end.")
            .i4(chars.size()));

        return chars;
    }

    /**
     * {@inheritDoc}
     */
    @Nullable
    @Override
    public CategoryKeywordSearchToken setUpCategoryKeywordSearch(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull CategoryListItem.Id categoryListItemId,
        @CategoryKind int categoryKind) {


        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] setUpCategoryKeywordSearch volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == categoryListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] setUpCategoryKeywordSearch categoryListItemId is null."));
            throw new NullPointerException("categoryListItemId is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] setUpCategoryKeywordSearch start.")
            .s10(volumeId.getUuid())
            .i8(categoryListItemId.getIds().get(0))
            .i8(categoryListItemId.getIds().get(1))
            .i8(categoryListItemId.getIds().get(2))
            .i8(categoryListItemId.getIds().get(3))
            .i8(categoryListItemId.getCategories().get(0))
            .i8(categoryListItemId.getCategories().get(1))
            .i8(categoryListItemId.getCategories().get(2))
            .i8(categoryListItemId.getCategories().get(3))
            .i4(categoryKind)
        );

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] setUpCategoryKeywordSearch StorageVolumeDao is null."));
            return null;
        }
        // マウント済みか判定
        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] setUpCategoryKeywordSearch This volume is not mounted."));
            return null;
        }

        // デバイスのMetaDataDao取得
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] setUpCategoryKeywordSearch metaDataDao is null."));
            return null;
        }

        // コンテンツの有無を確認
        if (0 == metaDataDao.countTrackNumAll()) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] setUpCategoryKeywordSearch no content."));
            return null;
        }

        // カテゴリリストのKeywordSearch開始
        CategoryKeywordSearchToken categoryKeywordSearchToken = mCategoryKeywordSearcher.setUp(
            metaDataDao, volumeId, categoryListItemId, categoryKind);

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] setUpCategoryKeywordSearch end."));

        return categoryKeywordSearchToken;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tearDownCategoryKeywordSearch(@NonNull CategoryKeywordSearchToken categoryKeywordSearchToken) {

        // noinspection ConstantConditions
        if (null == categoryKeywordSearchToken) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] tearDownCategoryKeywordSearch categoryKeywordSearchToken is null."));
            throw new NullPointerException("categoryKeywordSearchToken is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] tearDownCategoryKeywordSearch start.")
            .s10(categoryKeywordSearchToken.getStorageVolumeInfoId().getUuid())
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(0))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(1))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(2))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(3))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(0))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(1))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(2))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(3))
            .i4(categoryKeywordSearchToken.getCategoryKind())
        );

        // カテゴリリストのKeywordSearch終了
        mCategoryKeywordSearcher.tearDown(categoryKeywordSearchToken);

        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] tearDownCategoryKeywordSearch end."));
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public List<CategoryListItem> findCategoryKeywordSearchList(
        @NonNull CategoryKeywordSearchToken categoryKeywordSearchToken,
        @NonNull String keyword) {
        // noinspection ConstantConditions
        if (null == categoryKeywordSearchToken) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryKeywordSearchList categoryKeywordSearchToken is null."));
            throw new NullPointerException("categoryKeywordSearchToken is null");
        }
        // noinspection ConstantConditions
        if (null == keyword) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryKeywordSearchList keyword is null."));
            throw new NullPointerException("keyword is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryKeywordSearchList start.")
            .s10(categoryKeywordSearchToken.getStorageVolumeInfoId().getUuid())
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(0))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(1))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(2))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(3))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(0))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(1))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(2))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(3))
            .i4(categoryKeywordSearchToken.getCategoryKind())
            .s10(keyword)
        );

        // 一文字以上か判定
        if (keyword.isEmpty()) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryKeywordSearchList keyword is empty."));
            throw new IllegalArgumentException("keyword is empty");
        }

        // カテゴリリストのKeywordSearch実行
        List<CategoryListItem> categoryKeywordSearchItems =
            mCategoryKeywordSearcher.findItems(categoryKeywordSearchToken, keyword);

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryKeywordSearchList end.")
            .i4(categoryKeywordSearchItems.size()));

        return categoryKeywordSearchItems;
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public Set<String> findCategoryKeywordSearchCharacterCandidates(
        @NonNull CategoryKeywordSearchToken categoryKeywordSearchToken,
        @NonNull String keyword) {

        // noinspection ConstantConditions
        if (null == categoryKeywordSearchToken) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryKeywordSearchCharacterCandidates token is null."));
            throw new NullPointerException("categoryKeywordSearchToken is null");
        }
        // noinspection ConstantConditions
        if (null == keyword) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findCategoryKeywordSearchCharacterCandidates keyword is null."));
            throw new NullPointerException("keyword is null");
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryKeywordSearchCharacterCandidates start.")
            .s10(categoryKeywordSearchToken.getStorageVolumeInfoId().getUuid())
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(0))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(1))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(2))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getIds().get(3))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(0))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(1))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(2))
            .i8(categoryKeywordSearchToken.getCategoryListItemId().getCategories().get(3))
            .i4(categoryKeywordSearchToken.getCategoryKind())
            .s10(keyword)
        );

        // カテゴリリストのIntelligent Search実行
        Set<String> chars;
        if (keyword.isEmpty()) {
            // 空文字の場合
            chars = mCategoryKeywordSearcher.findCharacterCandidatesForEmpty(categoryKeywordSearchToken);
        } else {
            // 一文字以上ある場合
            chars = mCategoryKeywordSearcher.findCharacterCandidates(categoryKeywordSearchToken, keyword);
        }

        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findCategoryKeywordSearchCharacterCandidates end.")
            .i4(chars.size()));

        return chars;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized List<StorageVolumeInfo> findMountedVolumes() {
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][IF:IN] findMountedVolumes start."));
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findMountedVolumes StorageVolumeDao is null."));
            return null;
        }
        return mStorageVolumeDao.findMountedVolumeInfos();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized StorageVolumeInfo findVolume(@NonNull StorageVolumeInfo.Id volumeId) {
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findVolume start.")
            .s10(volumeId.getUuid()));
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findVolume StorageVolumeDao is null."));
            return null;
        }
        return mStorageVolumeDao.loadStorageVolumeInfo(volumeId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized @MountStatus
    int findMountStatus(@NonNull StorageVolumeInfo.Id volumeId) {
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findMountStatus start.")
            .s10(volumeId.getUuid()));
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findMountStatus StorageVolumeDao is null."));
            return MountStatus.UNMOUNT;
        }
        return mStorageVolumeDao.loadMountStatus(volumeId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized ScanInfo findScanInfo(@NonNull StorageVolumeInfo.Id volumeId) {
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findScanInfo start.")
            .s10(volumeId.getUuid()));
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findScanInfo StorageVolumeDao is null."));
            return null;
        }
        return mStorageVolumeDao.loadScanInfo(volumeId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized ContentInfo findContentInfo(@NonNull StorageVolumeInfo.Id volumeId,
                                                    @ContentKind int contentKind) {
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findContentInfo start.")
            .s10(volumeId.getUuid())
            .i4(contentKind));
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findContentInfo StorageVolumeDao is null."));
            return null;
        }
        return mStorageVolumeDao.loadContentInfo(volumeId, contentKind);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized int findFileNum(@NonNull StorageVolumeInfo.Id volumeId,
                                        @NonNull FolderFileListItem.Id folderFileListItemId) {
        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileNum volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == folderFileListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFileNum folderFileListItemId is null."));
            throw new NullPointerException("folderFileListItemId is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC,
            "[ContentManagerImpl][DEBUG] findFileNum start.")
            .s10(volumeId.getUuid())
            .i8(folderFileListItemId.getId()));

        //システム停止チェック
        if (isSystemStop()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][Debug] "
                + "ContentManagerImpl#findFileNum System is stopped"));
            return 0;
        }

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFileNum StorageVolumeDao is null."));
            return 0;
        }

        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFileNum This volume is not mounted."));
            return 0;
        }

        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFileNum FolderFileDao is null."));
            return 0;
        }

        if (!folderFileDao.hasRecord()) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFileNum no record."));
            return 0;
        }

        // 指定IDがデータベースに存在するか判定
        @FolderFileKind int folderFileKind = folderFileDao.getFolderFileKind(folderFileListItemId.getId());
        if (FolderFileKind.UNKNOWN == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileNum This is an invalid ID."));
            return 0;
        }
        // 指定IDがフォルダか判定
        if (FolderFileKind.FILE == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileNum This is not a folder."));
            throw new IllegalArgumentException("Not Folder");
        }
        return folderFileDao.countAllFileNumIn(folderFileListItemId.getId());
    }

    /**
     * {@inheritDoc}
     */
    @NonNull
    @Override
    public synchronized List<FolderFileListItem> findFileList(@NonNull StorageVolumeInfo.Id volumeId,
                                                              @NonNull FolderFileListItem.Id folderFileListItemId,
                                                              int startIndex,
                                                              int itemNum) {
        // noinspection ConstantConditions
        if (null == volumeId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileList volumeId is null."));
            throw new NullPointerException("volumeId is null");
        }
        // noinspection ConstantConditions
        if (null == folderFileListItemId) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFileList folderFileListItemId is null."));
            throw new NullPointerException("folderFileListItemId is null");
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][DEBUG] findFileList start.")
            .s10(volumeId.getUuid())
            .i8(folderFileListItemId.getId())
            .i4(startIndex)
            .i4(itemNum));
        if (1 > startIndex) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileList StartIndex less than 1."));
            throw new IllegalArgumentException("startIndex less than 1");
        }
        if (0 > itemNum) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileList itemNum less than 0."));
            throw new IllegalArgumentException("itemNum less than 0");
        }

        //システム停止チェック
        if (isSystemStop()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][Debug] "
                + "findFileList System is stopped"));
            return Collections.emptyList();
        }

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFileList StorageVolumeDao is null."));
            return Collections.emptyList();
        }

        if (!mStorageVolumeDao.isMounted(volumeId)) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] findFileList This volume is not mounted."));
            return Collections.emptyList();
        }

        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileList FolderFileDao is null."));
            return Collections.emptyList();
        }

        if (!folderFileDao.hasRecord()) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileList no record."));
            return Collections.emptyList();
        }

        // 指定IDがデータベースに存在するか判定
        @FolderFileKind int folderFileKind = folderFileDao.getFolderFileKind(folderFileListItemId.getId());
        if (FolderFileKind.UNKNOWN == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileList This is an invalid ID."));
            return Collections.emptyList();
        }
        // 指定IDがフォルダか判定
        if (FolderFileKind.FILE == folderFileKind) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] findFileList This is not a folder."));
            throw new IllegalArgumentException("Not Folder");
        }
        return folderFileDao.loadAllFileListIn(
            folderFileListItemId.getId(),
            startIndex - 1,
            itemNum);
    }

    @Override
    public synchronized void setLocale(@NonNull Locale locale) {
        // noinspection ConstantConditions
        if (null == locale) {
            MLogger.error(log(LOG_KIND_PDB_SYNC, "[ContentManagerImpl][ERROR] setLocale locale is null."));
            throw new NullPointerException("[ContentManagerImpl][ERROR] setLocale locale is null");
        }

        if (null == mStorageVolumeDatabase) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] setLocale StorageVolumeDatabase is null."));
            return;
        }

        // ロケール設定
        mStorageVolumeDatabase.setLocale(locale);

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_SYNC,
                "[ContentManagerImpl][ERROR] setLocale StorageVolumeDao is null."));
            return;
        }
        List<StorageVolumeInfo> storageVolumeInfos = mStorageVolumeDao.findMountedVolumeInfos();

        for (StorageVolumeInfo storageVolumeInfo : storageVolumeInfos) {
            if (null == storageVolumeInfo) {
                MLogger.error(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][ERROR] setLocale storageVolumeInfo is null."));
                continue;
            }

            StorageVolumeInfo.Id volumeId = storageVolumeInfo.getId();

            MediaContentDatabase mediaContentDatabase = mMediaContentDatabaseMap.get(volumeId);
            if (null == mediaContentDatabase) {
                MLogger.error(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][ERROR] setLocale MediaContentDatabase is null."));
                continue;
            }

            // ロケール設定
            mediaContentDatabase.setLocale(locale);

            MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
            if (null == metaDataDao) {
                MLogger.error(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][ERROR] setLocale MetaDataDao is null."));
                continue;
            }

            // キャッシュ更新
            mCategoryKeywordSearcher.updateCachedList(metaDataDao, volumeId);

            FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
            if (null == folderFileDao) {
                MLogger.error(log(LOG_KIND_PDB_SYNC,
                    "[ContentManagerImpl][ERROR] setLocale FolderFileDao is null."));
                continue;
            }

            // キャッシュ更新
            mFolderFileKeywordSearcher.updateCachedList(folderFileDao, volumeId);

            @ContentKind ArrayList<Integer> contentKinds
                = new ArrayList<>(Arrays.asList(ContentKind.FOLDERFILE, ContentKind.METADATA));
            if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
                contentKinds.add(ContentKind.COVERART);
            }

            for (@ContentKind int contentKind : contentKinds) {
                ContentInfo contentInfo = mStorageVolumeDao.loadContentInfo(volumeId, contentKind);
                if (null == contentInfo) {
                    MLogger.error(log(LOG_KIND_PDB_SYNC,
                        "[ContentManagerImpl][ERROR] setLocale ContentInfo is null."));
                    continue;
                }

                for (ContentListener contentListener : mContentListeners) {
                    contentListener.onContentUpdated(volumeId, contentInfo);
                }
            }
        }

        // メンバ変数にロケール更新
        mLocale = locale;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized @AddVolumeResult
    int addVolume(
        @NonNull String volumeId,
        @NonNull String volumeName,
        @MediaKind int mediaKind,
        @NonNull String mountPath,
        @NonNull String portNo,
        @NonNull String serialNo) {
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:IN] addVolume start.")
            .s10(volumeId).s10(volumeName).i4(mediaKind).s10(mountPath));

        if (MediaKind.UNKNOWN == mediaKind) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] mediaKind is not supported."));
            return AddVolumeResult.FAILED;
        }

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] addVolume StorageVolumeDao is null."));
            return AddVolumeResult.FAILED;
        }

        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        List<StorageVolumeInfo> storageVolumeInfos = mStorageVolumeDao.findMountedVolumeInfos();
        if (storageVolumeInfos.size() >= MAX_MOUNTED_VOLUME_NUM) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addVolume Volume number exceeds the maximum number."));
            return AddVolumeResult.FAILED;
        }

        for (StorageVolumeInfo storageVolumeInfo : storageVolumeInfos) {
            if (id == storageVolumeInfo.getId()) {
                MLogger.error(log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] addVolume This volume already be mounted"));
                return AddVolumeResult.FAILED;
            }
        }

        // 第1階層HUBの同一PortにUSBが挿入済みなら処理終了
        if (isUsbInsertedIntoSamePortOfLevel1Hub(portNo, storageVolumeInfos)) {
            return AddVolumeResult.SAME_PORT;
        }

        // Volume情報をDBに挿入
        StorageVolumeEntity storageVolumeEntity = new StorageVolumeEntity.Builder()
            .volumeId(id)
            .lastInsertedData(System.currentTimeMillis())
            .storageVolumeInfo(new StorageVolumeInfo(id, mediaKind, volumeName, mountPath, portNo, serialNo))
            .mountStatus(MountStatus.MOUNT)
            .scanInfo(new ScanInfo())
            .folderFileContentInfo(new ContentInfo(ContentKind.FOLDERFILE))
            .metaDataContentInfo(new ContentInfo(ContentKind.METADATA))
            .coverArtContentInfo(new ContentInfo(ContentKind.COVERART))
            .build();
        mStorageVolumeDao.insert(storageVolumeEntity);

        // 新規Volumeのマウントを通知
        notifyMountedVolumeToAllListener(id);

        // 新規Volume用のMediaContentDatabase生成
        createMediaContentDatabaseIfNeeded(id);

        FolderFileDao folderFileDao = mFolderFileDaoMap.get(id);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addVolume FolderFileDao is null."));
            return AddVolumeResult.FAILED;
        }

        PlaylistFileDao playlistFileDao = mPlaylistFileDaoMap.get(id);
        if (null == playlistFileDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addVolume PlaylistFileDao is null."));
            return AddVolumeResult.FAILED;
        }

        //同一デバイス判定
        //世代管理に登録されているかどうかのチェックを行う
        boolean isSameDevice = mStorageVolumeDao.loadStorageVolumeInfo(id) != null;
        mSameDeviceMap.put(id, isSameDevice);
        if (isSameDevice) {

            //スキャン状態を「削除」に設定
            folderFileDao.updateDiffScanStatus(DiffScanStatus.DELETE);
            playlistFileDao.updateDiffScanStatus(DiffScanStatus.DELETE);

            //FolderFile DBのROOTは「同一」に設定
            folderFileDao.updateDiffScanStatusBy(FOLDERFILELIST_ROOT_ID.getId(), DiffScanStatus.SAME);
        }

        boolean countRecord = folderFileDao.hasRecord();
        if (countRecord) {
            mStorageVolumeDao.updateIsExistScannedContent(id, ContentKind.FOLDERFILE, true);
        }

        // USB挿入直後のContent状態を通知
        notifyContentInfoToAllListener(id);

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:OUT] addVolume end."));


        // 前回シャットダウン時にScan中だったVolumeか否か
        if (mStorageVolumeDao.isLastScanningVolume(id)) {
            return AddVolumeResult.LAST_SCANNING;
        }
        return AddVolumeResult.SUCCESS;
    }

    /**
     * 第1階層HUBの同一Portにデバイスが挿入済みかどうか.
     *
     * @param portNo             新規挿入USBのPort番号
     * @param storageVolumeInfos 挿入済みデバイス情報一覧
     * @return true:挿入済み, false:未挿入
     */
    private boolean isUsbInsertedIntoSamePortOfLevel1Hub(@NonNull String portNo,
                                                         List<StorageVolumeInfo> storageVolumeInfos) {
        // 第1階層HUBのPort番号(usbN-x.y)を取得
        Matcher portNoMatcher = mPortNoPattern.matcher(portNo);
        if (!portNoMatcher.find()) {
            // HUに直接挿入されているため除外(Port番号:usbN-x)
            MLogger.debug(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl]USB inserted into HU port.")
                .s16(portNo));
            return false;
        }
        String portNoHubLevel1 = portNoMatcher.group();

        for (StorageVolumeInfo storageVolumeInfo : storageVolumeInfos) {
            // 挿入済みUSBの第1階層HUBのPort番号を取得
            String dbPortNo = storageVolumeInfo.getPortNo();
            Matcher dbPortNoMatcher = mPortNoPattern.matcher(dbPortNo);
            if (!dbPortNoMatcher.find()) {
                // 起こりえない
                continue;
            }
            String dbPortNoHubLevel1 = dbPortNoMatcher.group();

            if (!portNoHubLevel1.equals(dbPortNoHubLevel1)) {
                // 第1階層HUBのPort番号が一致していなければ除外
                continue;
            }

            if (portNo.equals(dbPortNo)) {
                // Port番号が一致していたら、マルチパーティションとして扱うため除外
                continue;
            }

            // 第1階層HUBの同一Port番号に挿入済みであれば無視する
            MLogger.debug(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl]other USB has inserted into Level 1 hub port.")
                .s16(portNo));
            return true;
        }
        return false;
    }

    /**
     * Notify to all listener that a volume is mounted.
     *
     * @param volumeId Id of the volume
     */
    private void notifyMountedVolumeToAllListener(@NonNull StorageVolumeInfo.Id volumeId) {
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] notifyContentInfoToAllListener StorageVolumeDao is null."));
            return;
        }

        StorageVolumeInfo storageVolumeInfo = mStorageVolumeDao.loadStorageVolumeInfo(volumeId);
        if (null == storageVolumeInfo) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] notifyContentInfoToAllListener storageVolumeInfo is null."));
            return;
        }
        for (MountListener mountListener : mMountListeners) {
            mountListener.onMounted(storageVolumeInfo);
        }
    }

    /**
     * Notify ContentInfo of the mounted volume to all listener.
     *
     * @param volumeId Id of the volume
     */
    private void notifyContentInfoToAllListener(@NonNull StorageVolumeInfo.Id volumeId) {
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] notifyContentInfoToAllListener StorageVolumeDao is null."));
            return;
        }

        List<ContentInfo> contentInfos = new ArrayList<>();

        contentInfos.add(mStorageVolumeDao.loadContentInfo(volumeId, ContentKind.FOLDERFILE));
        contentInfos.add(mStorageVolumeDao.loadContentInfo(volumeId, ContentKind.METADATA));
        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            contentInfos.add(mStorageVolumeDao.loadContentInfo(volumeId, ContentKind.COVERART));
        }

        for (ContentListener contentListener : mContentListeners) {
            for (ContentInfo contentInfo : contentInfos) {
                contentListener.onContentUpdated(volumeId, contentInfo);
            }
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void removeVolume(@NonNull String volumeId) {
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:IN] removeVolume start.").s10(volumeId));
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] removeVolume StorageVolumeDao is null."));
            return;
        }

        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] removeVolume This volume was not mounted."));
            return;
        }

        StorageVolumeEntity storageVolumeEntity = mStorageVolumeDao.findStorageVolumeEntity(id);
        if (null == storageVolumeEntity) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] removeVolume storageVolumeEntity is null."));
            return;
        }
        storageVolumeEntity.setMountStatus(MountStatus.UNMOUNT);
        storageVolumeEntity.setScanInfo(new ScanInfo());
        storageVolumeEntity.getContentInfo(ContentKind.FOLDERFILE).setIsExistUnScannedContent(true);
        storageVolumeEntity.getContentInfo(ContentKind.METADATA).setIsExistUnScannedContent(true);
        storageVolumeEntity.getContentInfo(ContentKind.COVERART).setIsExistUnScannedContent(true);
        mStorageVolumeDao.update(storageVolumeEntity);

        // アンマウントしたVolumeのKeywordSearch用キャッシュ済みリストを破棄する
        mFolderFileKeywordSearcher.tearDownByVolumeId(id);
        mCategoryKeywordSearcher.tearDownByVolumeId(id);

        for (MountListener mountListener : mMountListeners) {
            mountListener.onUnmounted(id);
        }

        MediaContentDatabase mediaContentDatabase = mMediaContentDatabaseMap.get(id);
        if (null != mediaContentDatabase) {
            mMediaContentDatabaseFactory.closeDataBase(mediaContentDatabase);
            mMediaContentDatabaseMap.remove(id);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:OUT] removeVolume end."));
    }

    /**
     * When the MediaContentDatabase for the volume does not Exist, Create it.
     * Reference to DAO is kept in advance by this method.
     *
     * @param volumeId ID of the volume
     */
    private void createMediaContentDatabaseIfNeeded(@NonNull StorageVolumeInfo.Id volumeId) {
        MediaContentDatabase playerDatabase = mMediaContentDatabaseFactory.createDatabase(volumeId.getUuid());
        mMediaContentDatabaseMap.put(volumeId, playerDatabase);

        FolderFileDao folderFileDao = playerDatabase.getFolderFileDao();
        mFolderFileDaoMap.put(volumeId, folderFileDao);

        PlaylistFileDao playlistFileDao = playerDatabase.getPlaylistFileDao();
        mPlaylistFileDaoMap.put(volumeId, playlistFileDao);

        MetaDataDao metaDataDao = playerDatabase.getMetaDataDao();
        mMetaDataDaoMap.put(volumeId, metaDataDao);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void updateScanStatus(@NonNull String volumeId, @ScanStatus int scanStatus) {
        MLogger.debug(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][IF:IN] updateScanStatus start.").s10(volumeId).i4(scanStatus));
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateScanStatus StorageVolumeDao is null."));
            return;
        }

        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);

        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateScanStatus Volume is not found."));
            return;
        }

        ScanInfo scanInfo = mStorageVolumeDao.loadScanInfo(id);
        if (null == scanInfo) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] This volume has no scanInfo."));
            return;
        }
        if (scanInfo.getScanStatus() == scanStatus) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] There is no need to update the status."));
            return;
        }
        scanInfo.setScanStatus(scanStatus);
        mStorageVolumeDao.updateScanInfo(id, scanInfo);
        for (ScanListener scanListener : mScanListeners) {
            scanListener.onScanInfoUpdated(id, scanInfo);
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][IF:OUT] updateScanStatus end."));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void updateUnScannedContentToNotExist(@NonNull String volumeId, @ContentKind int contentKind) {
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:IN] updateUnScannedContentToNotExist start.")
            .s10(volumeId).i4(contentKind));
        if (mStorageVolumeDao == null) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "updateUnScannedContentToNotExist StorageVolumeDao is null."));
            return;
        }
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);

        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateUnScannedContentToNotExist Volume is not found."));
            return;
        }

        Boolean current = mStorageVolumeDao.loadIsExistUnscannedContent(id, contentKind);
        if (current == null) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateUnScannedContentToNotExist ContentInfo is null."));
            return;
        }
        if (!current) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR]"
                + " updateUnScannedContentToNotExist isExistUnScannedContent is already FALSE."));
            return;
        }
        mStorageVolumeDao.updateIsExistUnscannedContent(id, contentKind, false);

        ContentInfo contentInfo = mStorageVolumeDao.loadContentInfo(id, contentKind);
        if (null != contentInfo) {
            for (ContentListener contentListener : mContentListeners) {
                contentListener.onContentUpdated(id, contentInfo);
            }
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:OUT] updateUnScannedContentToNotExist end."));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void updateIsContentNumLimitReached(
        @NonNull String volumeId, boolean isContentNumLimitReached) {
        MLogger.debug(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][IF:IN] updateIsContentNumLimitReached start.")
            .s10(volumeId).b1(isContentNumLimitReached));
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateIsContentNumLimitReached Volume is not found."));
            return;
        }
        updateIsContentNumLimitReachedIfNeeded(id, isContentNumLimitReached);

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized int addFolderFileContents(@NonNull String volumeId,
                                                  @NonNull List<FolderFileContent> folderFileContents,
                                                  boolean isContentNumLimitReached) {
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:IN] addFolderFileContents start.")
            .s10(volumeId).i4(folderFileContents.size()).b1(isContentNumLimitReached));
        if (folderFileContents.isEmpty()) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] addFolderFileContents No contents."));
            return RegistResult.FAILED;
        }

        //システム停止チェック
        if (isSystemStop()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][Debug] "
                    + "addFolderFileContents System is stopped"));
            return RegistResult.SUCCESS;
        }

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addFolderFileContents StorageVolumeDao is null."));
            return RegistResult.FAILED;
        }

        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addFolderFileContents Volume is not found."));
            return RegistResult.FAILED;
        }
        updateIsContentNumLimitReachedIfNeeded(id, isContentNumLimitReached);

        insertRootFolderIfNeeded(id);

        boolean ret = insertFolderFiles(id, folderFileContents);
        if (!ret) {
            return RegistResult.FAILED;
        }

        // FolderFileDao取得
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(id);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addFolderFileContents FolderFileDao is null."));
            return RegistResult.FAILED;
        }

        // KeywordSearch用キャッシュ済みデータを更新する
        mFolderFileKeywordSearcher.updateCachedList(folderFileDao, id);

        /// MDDB容量オーバーで削除するMDDBがない場合
        if (!resizeMddbIfNeeded()) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addFolderFileContents MaxMddbSize."));
            updateIsMddbSizeLimitReached(volumeId, true);
            return RegistResult.MAX_MDDB_DATA;
        }

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:OUT] addFolderFileContents end."));
        return RegistResult.SUCCESS;
    }

    private boolean insertFolderFiles(@NonNull StorageVolumeInfo.Id volumeId,
                                      @NonNull List<FolderFileContent> folderFileContents) {
        Map<String, Long> parentIds = new HashMap<>();

        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] insertFolderFiles FolderFileDao is null."));
            return false;
        }

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] insertFolderFiles MetaDataDao is null."));
            return false;
        }

        // Insert folder/files to MediaContentDatabase.
        List<FolderFileEntity> insertFolderFileEntities = new ArrayList<>(folderFileContents.size());

        // Update folder/files to MediaContentDatabase.
        List<FolderFileEntity> updateFolderFileEntities = new ArrayList<>(folderFileContents.size());

        // 現在のデータ取得.
        List<FolderFileEntity> curFolderFileEntities = folderFileDao.findFolderFileBy(folderFileContents);

        for (FolderFileContent folderFileContent : folderFileContents) {
            //登録パス/更新日時を取得
            FolderFileEntity curFolderFileEntity = null;
            for (FolderFileEntity entity : curFolderFileEntities) {
                if (entity.getPathWithoutMountPath().equals(folderFileContent.getPathWithoutMountPath())) {
                    curFolderFileEntity = entity;
                    break;
                }
            }
            //親フォルダのIDを取得
            long parentFolderFileId;
            if (parentIds.containsKey(folderFileContent.getParentPath())) {
                parentFolderFileId = parentIds.get(folderFileContent.getParentPath());
            } else {
                parentFolderFileId = findParentId(volumeId, folderFileContent.getParentPath());
                parentIds.put(folderFileContent.getParentPath(), parentFolderFileId);
            }

            FolderFileEntity folderFileEntity = new FolderFileEntity(
                parentFolderFileId,
                folderFileContent.getFolderFileKind(),
                folderFileContent.getFolderFileName(),
                folderFileContent.getFolderFileNamePinyinFull(),
                folderFileContent.getFolderFileNamePinyinInitial(),
                folderFileContent.getModDate(),
                folderFileContent.getFileSize(),
                folderFileContent.getPathWithoutMountPath(),
                DiffScanStatus.NEW);

            if (null == curFolderFileEntity) {
                //DBに指定ファイルパスが存在しない = 「新規」
                //新規ファイルの場合は「INSERT」
                insertFolderFileEntities.add(folderFileEntity);
            } else {
                folderFileEntity.setFolderFileId(curFolderFileEntity.getFolderFileId());
                @DiffScanStatus int scanStatus = DiffScanStatus.SAME;

                //更新日時に変化あり
                if (curFolderFileEntity.getModDate() != folderFileContent.getModDate()) {
                    scanStatus = DiffScanStatus.UPDATE;
                } else if (0 == metaDataDao.findTrackIdByFolderFileId(curFolderFileEntity.getFolderFileId())) {
                    //MetaDataTrackに存在しないIDの場合は新規扱い
                    scanStatus = DiffScanStatus.NEW;
                }
                folderFileEntity.setDiffScanStatus(scanStatus);

                //同一/更新の場合は「UPDATE」
                updateFolderFileEntities.add(folderFileEntity);
            }
        }

        if (!insertFolderFileEntities.isEmpty()) {
            folderFileDao.insertAll(insertFolderFileEntities);
        }
        if (!updateFolderFileEntities.isEmpty()) {
            folderFileDao.updateAll(updateFolderFileEntities);
        }

        if (null == mStorageVolumeDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] insertFolderFiles StorageVolumeDao is null."));
            return false;
        }
        ContentInfo contentInfo = mStorageVolumeDao.loadContentInfo(volumeId, ContentKind.FOLDERFILE);
        if (null == contentInfo) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] insertFolderFiles This volume has no contentInfo."));
            return false;
        }
        if (!contentInfo.isExistScannedContent()) {
            contentInfo.setIsExistScannedContent(true);
            mStorageVolumeDao.updateContentInfo(volumeId, ContentKind.FOLDERFILE, contentInfo);
        }
        for (ContentListener contentListener : mContentListeners) {
            contentListener.onContentUpdated(volumeId, contentInfo);
        }
        return true;
    }

    /**
     * テストコードからのみ呼び出し可.
     */
    public synchronized int addPlaylistContent(@NonNull String volumeId,
                                               @NonNull String playlistName,
                                               @NonNull List<Long> playlistEntryIds,
                                               long playlistFileId,
                                               @DiffScanStatus int scanStatus) {
        return addPlaylistContent(volumeId, playlistName, null, null, playlistEntryIds, playlistFileId, scanStatus);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized int addPlaylistContent(@NonNull String volumeId,
                                               @NonNull String playlistName,
                                               @Nullable String playlistNamePinyinFull,
                                               @Nullable String playlistNamePinyinInitial,
                                               @NonNull List<Long> playlistEntryIds,
                                               long playlistFileId,
                                               @DiffScanStatus int scanStatus) {
        MLogger.debug(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][IF:IN] addPlaylistContents start.")
            .s10(volumeId).s10(playlistName).i4(playlistEntryIds.size()).i8(playlistFileId).i8(scanStatus));
        if (playlistEntryIds.isEmpty()) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistContents This playlist has no contents."));
            return RegistResult.FAILED;
        }
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistContents StorageVolumeDao is null."));
            return RegistResult.FAILED;
        }

        //システム停止チェック
        if (isSystemStop()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][Debug] addPlaylistContent System is stopped"));
            return RegistResult.SUCCESS;
        }

        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistContents Volume is not found."));
            return RegistResult.FAILED;
        }

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(id);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistContent MetaDataDao is null."));
            return RegistResult.FAILED;
        }

        // KeywordSearch用キャッシュ済みデータを更新する
        mCategoryKeywordSearcher.updateCachedList(metaDataDao, id);

        boolean ret = insertPlaylistContent(
            id,
            playlistName,
            playlistNamePinyinFull,
            playlistNamePinyinInitial,
            playlistEntryIds,
            playlistFileId,
            scanStatus);
        if (!ret) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistContent insertPlaylistContent error."));
            return RegistResult.FAILED;
        }

        /// MDDB容量オーバーで削除するMDDBがない場合
        if (!resizeMddbIfNeeded()) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistContent MaxMddbSize."));
            updateIsMddbSizeLimitReached(volumeId, true);
            return RegistResult.MAX_MDDB_DATA;
        }
        return RegistResult.SUCCESS;
    }

    /**
     * Playlistコンテンツを挿入する.
     *
     * @param volumeId                  VolumeID
     * @param playlistName              Playlist名称
     * @param playlistNamePinyinFull    Playlist名称(PINYIN表記)
     * @param playlistNamePinyinInitial Playlist名称(PINYIN頭文字表記)
     * @param playlistEntryIds          PlaylistエントリのTrackID
     * @param playlistFileId            PlaylistFileを一意に特定するID。PlaylistFile情報へのFK。
     * @param scanStatus                スキャン状態
     * @return 成功/失敗
     */
    private boolean insertPlaylistContent(@NonNull StorageVolumeInfo.Id volumeId,
                                          @NonNull String playlistName,
                                          @Nullable String playlistNamePinyinFull,
                                          @Nullable String playlistNamePinyinInitial,
                                          @NonNull List<Long> playlistEntryIds,
                                          long playlistFileId,
                                          @DiffScanStatus int scanStatus) {
        // FileリストをBLOBに変換
        byte[] binaryTrackIds = ContentManagerUtility.toByteArrayFrom(playlistEntryIds);

        MetaDataPlaylistEntity playlistEntity =
            new MetaDataPlaylistEntity(playlistName, playlistNamePinyinFull, playlistNamePinyinInitial);
        playlistEntity.setTrackIds(binaryTrackIds);
        playlistEntity.setPlaylistFileId(playlistFileId);

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volumeId);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] insertPlaylistTracks MetaDataDao is null."));
            return false;
        }

        if (DiffScanStatus.NEW == scanStatus) {
            metaDataDao.insertPlaylist(playlistEntity);
        } else {
            long playlistId = metaDataDao.findPlaylistIdByPlaylistFileId(playlistFileId);
            playlistEntity.setPlaylistId(playlistId);
            metaDataDao.updatePlaylist(playlistEntity);
        }

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] insertPlaylistTracks StorageVolumeDao is null."));
            return false;
        }

        ContentInfo contentInfo = mStorageVolumeDao.loadContentInfo(volumeId, ContentKind.METADATA);
        if (null == contentInfo) {
            return false;
        }
        if (!contentInfo.isExistScannedContent()) {
            contentInfo.setIsExistScannedContent(true);
            mStorageVolumeDao.updateContentInfo(volumeId, ContentKind.METADATA, contentInfo);
        }
        for (ContentListener contentListener : mContentListeners) {
            contentListener.onContentUpdated(volumeId, contentInfo);
        }
        return true;
    }

    /**
     * MetaDataをDBに登録する.
     *
     * @param volumeId         ボリュームID
     * @param metaDataContents 登録する
     * @return 実行成否
     */
    @Override
    public synchronized int addMetaDataContents(@NonNull String volumeId,
                                                @NonNull List<MetaDataContent> metaDataContents) {
        MLogger.info(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:IN] "
            + "addMetaDataContents.").s10(volumeId).i4(metaDataContents.size()));
        if (null == mStorageVolumeDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "addMetaDataContents mStorageVolumeDao is null"));
            return RegistResult.FAILED;
        }

        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "addMetaDataContents not mounted"));
            return RegistResult.FAILED;
        }

        //システム停止チェック
        if (isSystemStop()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][Debug] "
                + "addMetaDataContents System is stopped"));
            return RegistResult.SUCCESS;
        }

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(id);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addMetaDataContents MetaDataDao is null."));
            return RegistResult.FAILED;
        }

        List<Pair<MetaDataTrackEntity, MetaDataArtistEntity>> artistInsertMetaDataContents = new ArrayList<>();
        List<Pair<MetaDataTrackEntity, Pair<String, MetaDataAlbumEntity>>>
            albumInsertMetaDataContents = new ArrayList<>();
        List<Pair<MetaDataTrackEntity, MetaDataGenreEntity>> genreInsertMetaDataContents = new ArrayList<>();
        List<MetaDataArtistEntity> artistEntities = new ArrayList<>();
        List<Pair<String, MetaDataAlbumEntity>> artistNameAlbumEntityPairs = new ArrayList<>();
        List<MetaDataGenreEntity> genreEntities = new ArrayList<>();

        List<MetaDataTrackEntity> insertTrackEntities = new ArrayList<>(metaDataContents.size());      //追加コンテンツ情報格納
        List<MetaDataTrackEntity> updateTrackEntities = new ArrayList<>(metaDataContents.size());      //更新コンテンツ情報格納

        for (MetaDataContent content : metaDataContents) {
            //Trackテーブルに追加
            MetaDataTrackEntity trackEntity =
                new MetaDataTrackEntity(
                    content.getTrackName(),
                    content.getTrackNamePinyinFull(),
                    content.getTrackNamePinyinInitial(),
                    content.getArtistName(),
                    content.getAlbumArtistName(),
                    content.getTrackNumber(),
                    content.getFolderFileListItemId().getId());

            //差分スキャン状態によりInsert/Updateを分岐
            if (DiffScanStatus.NEW == content.getDiffScanStatus()) {
                insertTrackEntities.add(trackEntity);
            } else {
                updateTrackEntities.add(trackEntity);
            }

            String contentArtistName = content.getArtistName();
            String contentArtistNamePinyinFull = content.getArtistNamePinyinFull();
            String contentArtistNamePinyinInitial = content.getArtistNamePinyinInitial();
            // AlbumArtistが有効な場合はArtistテーブルに登録する名称をAlbumArtistとする
            // Pinyin情報はMetaDataContentBuilder内にて同条件で判定済み
            if (!content.getAlbumArtistName().isEmpty()) {
                contentArtistName = content.getAlbumArtistName();
            }

            // Artistが既に新規挿入対象になっているかチェック
            boolean existInsertingArtist = false;
            for (MetaDataArtistEntity artistEntity : artistEntities) {
                if (artistEntity.getArtistName().equals(contentArtistName)) {
                    existInsertingArtist = true;
                    // 挿入予定のArtistと当Trackの紐づけ
                    artistInsertMetaDataContents.add(new Pair<>(trackEntity, artistEntity));
                    break;
                }
            }
            long artistId = 0L;
            // Artistがまだ新規挿入対象になっていないとき
            if (!existInsertingArtist) {
                artistId = metaDataDao.findArtistIdByName(contentArtistName);

                if (0 == artistId) {
                    // DBにArtistが存在しない場合
                    MetaDataArtistEntity artistEntity = new MetaDataArtistEntity(
                        contentArtistName,
                        contentArtistNamePinyinFull,
                        contentArtistNamePinyinInitial);

                    // 挿入予定のArtistと当Trackの紐づけ
                    artistInsertMetaDataContents.add(new Pair<>(trackEntity, artistEntity));
                    // 新規挿入対象として管理
                    artistEntities.add(artistEntity);
                } else {
                    // DBにArtistが存在する場合
                    trackEntity.setArtistId(artistId);
                }
            }

            boolean existInsertingAlbum = false;
            for (Pair<String, MetaDataAlbumEntity> pair : artistNameAlbumEntityPairs) {
                if (pair.first.equals(contentArtistName)
                    && pair.second.getAlbumName().equals(content.getAlbumName())) {
                    existInsertingAlbum = true;
                    albumInsertMetaDataContents.add(new Pair<>(trackEntity, pair));
                    break;
                }
            }
            if (!existInsertingAlbum) {
                // 同一Artistで同一Album名のAlbumを探索
                long albumId = 0;
                if (0 != artistId) {
                    albumId = metaDataDao.findAlbumIdByName((int) artistId, content.getAlbumName());
                }
                if (0 == albumId) {
                    // 同一Artistに同一Album名が存在しなければ、新規Albumと判断
                    MetaDataAlbumEntity albumEntity = new MetaDataAlbumEntity(
                        content.getAlbumName(),
                        content.getAlbumNamePinyinFull(),
                        content.getAlbumNamePinyinInitial());
                    Pair<String, MetaDataAlbumEntity> pair = new Pair<>(contentArtistName, albumEntity);
                    albumInsertMetaDataContents.add(new Pair<>(trackEntity, pair));
                    artistNameAlbumEntityPairs.add(pair);
                } else {
                    // 同一Artistに同一Albumが存在した場合、登録済みと判断
                    trackEntity.setAlbumId(albumId);
                }
            }
            //Genreテーブルに追加
            boolean existInsertingGenre = false;
            for (MetaDataGenreEntity genreEntity : genreEntities) {
                if (genreEntity.getGenreName().equals(content.getGenreName())) {
                    existInsertingGenre = true;
                    genreInsertMetaDataContents.add(new Pair<>(trackEntity, genreEntity));
                    break;
                }
            }
            if (!existInsertingGenre) {
                long genreId = metaDataDao.findGenreIdByName(content.getGenreName());
                if (0 == genreId) {
                    MetaDataGenreEntity genreEntity = new MetaDataGenreEntity(
                        content.getGenreName(),
                        content.getGenreNamePinyinFull(),
                        content.getGenreNamePinyinInitial());
                    genreInsertMetaDataContents.add(new Pair<>(trackEntity, genreEntity));
                    genreEntities.add(genreEntity);
                } else {
                    trackEntity.setGenreId(genreId);
                }
            }
        }
        List<MetaDataAlbumEntity> albumEntities = new ArrayList<>(artistNameAlbumEntityPairs.size());
        for (Pair<String, MetaDataAlbumEntity> pair : artistNameAlbumEntityPairs) {
            albumEntities.add(pair.second);
        }
        // 新規Albumの挿入
        List<Long> albumIds = metaDataDao.insertAlbums(albumEntities);

        for (int albumIndex = 0; albumIndex < albumIds.size(); ++albumIndex) {
            for (Pair<MetaDataTrackEntity, Pair<String, MetaDataAlbumEntity>> pair : albumInsertMetaDataContents) {
                if (pair.second.first.equals(artistNameAlbumEntityPairs.get(albumIndex).first)
                    && pair.second.second.equals(artistNameAlbumEntityPairs.get(albumIndex).second)) {
                    long albumId = albumIds.get(albumIndex);
                    pair.first.setAlbumId(albumId);
                }
            }
        }
        List<Long> artistIds = metaDataDao.insertArtists(artistEntities);
        for (int artistIndex = 0; artistIndex < artistIds.size(); ++artistIndex) {
            for (Pair<MetaDataTrackEntity, MetaDataArtistEntity> pair : artistInsertMetaDataContents) {
                if (pair.second.equals(artistEntities.get(artistIndex))) {
                    long artistId = artistIds.get(artistIndex);
                    pair.first.setArtistId(artistId);
                }
            }
        }
        List<Long> genreIds = metaDataDao.insertGenres(genreEntities);
        for (int genreIndex = 0; genreIndex < genreIds.size(); ++genreIndex) {
            for (Pair<MetaDataTrackEntity, MetaDataGenreEntity> pair : genreInsertMetaDataContents) {
                if (pair.second.equals(genreEntities.get(genreIndex))) {
                    long genreId = genreIds.get(genreIndex);
                    pair.first.setGenreId(genreId);
                }
            }
        }

        //コンテンツ情報登録
        if (!insertTrackEntities.isEmpty()) {
            metaDataDao.insertTracks(insertTrackEntities);
        }
        if (!updateTrackEntities.isEmpty()) {
            metaDataDao.updateTracksByFolderFileId(updateTrackEntities);
        }

        // KeywordSearch用キャッシュ済みデータを更新する
        mCategoryKeywordSearcher.updateCachedList(metaDataDao, id);

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addMetaDataContents StorageVolumeDao is null."));
            return RegistResult.FAILED;
        }

        ContentInfo contentInfo = mStorageVolumeDao.loadContentInfo(id, ContentKind.METADATA);
        if (null == contentInfo) {
            return RegistResult.FAILED;
        }
        if (!contentInfo.isExistScannedContent()) {
            contentInfo.setIsExistScannedContent(true);
            mStorageVolumeDao.updateContentInfo(id, ContentKind.METADATA, contentInfo);
        }
        for (ContentListener contentListener : mContentListeners) {
            contentListener.onContentUpdated(id, contentInfo);
        }

        /// MDDB容量オーバーで削除するMDDBがない場合
        if (!resizeMddbIfNeeded()) {
            updateIsMddbSizeLimitReached(volumeId, true);
            return RegistResult.MAX_MDDB_DATA;
        }

        MLogger.info(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:OUT] "
            + "addMetaDataContents.").s10(volumeId));
        return RegistResult.SUCCESS;
    }

    /**
     * MetaDataScan実施を行うファイル件数取得.
     * addFolderFileContentにてフォルダファイル情報を登録した後に実行されることを期待する.
     *
     * @param volumeId ボリュームID
     * @return ファイル件数
     */
    @Override
    public synchronized int findFileNumForMetaDataScan(@NonNull String volumeId) {
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(id);
        if (null == folderFileDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findFileNumForMetaDataScan FolderFileDao is null."));
            return 0;
        }
        //FolderFileのDBからファイル件数取得する
        //Scan状態が「新規」または「更新」のものを取得
        int fileNum = folderFileDao.countFileNumForMetaDataScan();

        MLogger.info(MLogger.log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][INFO] findFileNumForMetaDataScan file num :").i4(fileNum));
        return fileNum;
    }

    /**
     * MetaDataScan実施を行うファイル情報取得.
     * addFolderFileContentにてフォルダファイル情報を登録した後に実行されることを期待する.
     *
     * @param volumeId ボリュームID
     * @param offset   オフセット（0オリジン）
     * @param limit    リミット（0オリジン）
     * @return ファイル件数
     */
    @Override
    public synchronized List<FilePath> findFilePathsForMetaDataScan(@NonNull String volumeId, int offset, int limit) {
        MLogger.debug(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][IF:IN] findFilePathsForMetaDataScan start.").s10(volumeId));

        if (0 > offset) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findFilePathsForMetaDataScan offset less than 0")
                .i4(offset));
            return Collections.emptyList();
        }
        if (0 > limit) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] findFilePathsForMetaDataScan limit less than 0")
                .i4(limit));
            return Collections.emptyList();
        }

        StorageVolumeInfo.Id volId = new StorageVolumeInfo.Id(volumeId);
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volId);

        if (null == folderFileDao) {
            MLogger.error(
                MLogger.log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] findFilePathsForMetaDataScan folderFileDao is null."));
            return Collections.emptyList();
        }
        if (null == mStorageVolumeDao) {
            MLogger.error(
                MLogger.log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] findFilePathsForMetaDataScan mStorageVolumeDao is null."));
            return Collections.emptyList();
        }

        //FolderFileのDBからファイル情報を取得する
        //Scan状態が「新規」または「更新」のものを取得
        List<FileListItem> fileListItems = folderFileDao.loadFileListForMetaDataScan(offset, limit);
        StorageVolumeInfo volInfo = mStorageVolumeDao.loadStorageVolumeInfo(volId);
        if (null == volInfo) {
            MLogger.error(
                MLogger.log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] findFilePathsForMetaDataScan StorageVolumeInfo is null."));
            return Collections.emptyList();
        }
        String mountPath = volInfo.getMountPath();

        //戻り値にパラメータを設定する
        List<FilePath> filePathLists = new ArrayList<>();

        for (FileListItem fileListItem : fileListItems) {
            String fullPath = mountPath + fileListItem.getPathWithoutMountPath();
            FilePath filePath =
                new FilePath(fileListItem.getFolderFileListItemId(), fullPath, fileListItem.getDiffScanStatus());
            filePathLists.add(filePath);
        }

        MLogger.info(MLogger.log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][INFO] findFilePathsForMetaDataScan Size :")
            .i4(filePathLists.size()));

        MLogger.info(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][IF:OUT] findFilePathsForMetaDataScan end."));

        return filePathLists;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized long findTrackIdByFilePathWithoutMountPath(@NonNull String volumeId,
                                                                   @NonNull String filePathWithoutMountPath) {
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(id);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] hasFile MetaDataDao is null."));
            return 0;
        }

        return metaDataDao.loadTrackIdByFilePathsWithoutMountPath(filePathWithoutMountPath);
    }

    /**
     * Find the parent folder ID of the specified file.
     *
     * @param volumeId   ID of the volume.
     * @param parentPath Path of parent folder
     * @return parent folder ID
     */
    private long findParentId(@NonNull StorageVolumeInfo.Id volumeId, @NonNull String parentPath) {
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            return 0;
        }

        if (null == mStorageVolumeDao) {
            return 0;
        }

        StorageVolumeInfo storageVolumeInfo = mStorageVolumeDao.loadStorageVolumeInfo(volumeId);
        if (null == storageVolumeInfo) {
            return 0;
        }
        String mountPath = storageVolumeInfo.getMountPath();
        if (parentPath.equals(mountPath)) {
            return FOLDERFILELIST_ROOT_ID.getId();
        }

        // 親フォルダのROOTからのパスのhashCodeを算出
        String pathWithoutMountPath = parentPath.replace(mountPath, "");

        // hashCodeとnameが一致するフォルダのIDを探索
        FolderFileEntity parentFolder = folderFileDao.findFolderFileBy(pathWithoutMountPath);
        if (null == parentFolder) {
            return 0;
        }
        if (FolderFileKind.FILE == parentFolder.getFolderFileKind()) {
            return 0;
        }
        return parentFolder.getFolderFileId();
    }

    /**
     * When the number of record in a MediaContentDatabase, insert Root folder.
     *
     * @param volumeId ID of the volume.
     */
    private void insertRootFolderIfNeeded(StorageVolumeInfo.Id volumeId) {
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volumeId);
        if (null == folderFileDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] insertRootFolderIfNeeded FolderFileDao is null."));
            return;
        }

        boolean countRecord = folderFileDao.hasRecord();
        if (countRecord) {
            return;
        }
        MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][DEBUG] insertRootFolderIfNeeded Insert root folder."));

        // Insert the ROOT folder in advance.
        // Set the mount path to the name of ROOT folder
        // in order to restore the full path of its children.
        FolderFileEntity rootEntity = new FolderFileEntity(null,
            FolderFileKind.FOLDER,
            "",
            null,
            null,
            0,
            0,
            "",
            DiffScanStatus.SAME);
        folderFileDao.insert(rootEntity);
    }

    /**
     * Update isContentNumLimitReached of ScanInfo when changes.
     *
     * @param id                       ID of the volume.
     * @param isContentNumLimitReached Whether or not the number of scanned contents has reached the upper limit
     */
    private void updateIsContentNumLimitReachedIfNeeded(
        @NonNull StorageVolumeInfo.Id id,
        boolean isContentNumLimitReached) {
        if (null == mStorageVolumeDao) {
            return;
        }

        ScanInfo scanInfo = mStorageVolumeDao.loadScanInfo(id);
        if (null == scanInfo) {
            return;
        }
        if (scanInfo.isContentNumLimitReached() == isContentNumLimitReached) {
            return;
        }

        scanInfo.setIsContentNumLimitReached(isContentNumLimitReached);
        mStorageVolumeDao.updateScanInfo(id, scanInfo);
        for (ScanListener scanListener : mScanListeners) {
            scanListener.onScanInfoUpdated(id, scanInfo);
        }
    }

    /**
     * CoverArtScan実施を行うファイルパス取得.
     *
     * @param volumeId ボリュームID
     * @return ファイル件数
     */
    @Override
    public synchronized List<FileAlbumPath> findFilePathListOfFirstTrackInAlbum(@NonNull String volumeId) {

        StorageVolumeInfo.Id volId = new StorageVolumeInfo.Id(volumeId);
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(volId);
        if (null == metaDataDao) {
            return Collections.emptyList();
        }
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(volId);
        if (null == folderFileDao) {
            return Collections.emptyList();
        }
        List<FileAlbumPath> filePathLists = new ArrayList<>();

        /// マウントパスを取得
        if (null == mStorageVolumeDao) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG,
                "ContentManagerImpl#findFilePathListOfFirstTrackInAlbum mStorageVolumeDao null"));
            return Collections.emptyList();
        }
        StorageVolumeInfo volumeInfo = mStorageVolumeDao.loadStorageVolumeInfo(volId);
        if (null == volumeInfo) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG,
                "ContentManagerImpl#findFilePathListOfFirstTrackInAlbum volumeInfo null"));
            return Collections.emptyList();
        }
        String mountPath = volumeInfo.getMountPath();

        /// albumListを取得
        //ファイルパスが未設定、
        //差分スキャン状態が更新/削除になっているものを取得
        List<MetaDataAlbumEntity> albumEntities = metaDataDao.loadAlbumsForCoverArtScan();

        if (null == albumEntities) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG,
                "ContentManagerImpl#findFilePathListOfFirstTrackInAlbum albumEntities null"));
            return Collections.emptyList();
        }
        for (MetaDataAlbumEntity albumEntity : albumEntities) {
            /// AlbumIdを取得
            long albumId = albumEntity.getAlbumId();

            /// AlbumIdに該当するトラックリストを取得
            List<MetaDataTrackEntity> firstTracks = metaDataDao.loadTracksInAlbum(albumId, 0, 1);
            if (null == firstTracks) {
                MLogger.error(log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] findFilePathListOfFirstTrackInAlbum firstTracks null"));
                continue;
            }
            if (0 == firstTracks.size()) {
                MLogger.error(log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] findFilePathListOfFirstTrackInAlbum Tracks size zero"));
                continue;
            }

            /// 先頭トラックのFileIdを取得
            long folderId = firstTracks.get(0).getFolderFileId();

            /// ファイルパスを取得
            String filePath = folderFileDao.loadPathWithoutMountPath(folderId);
            if (null == filePath) {
                MLogger.error(log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] findFilePathListOfFirstTrackInAlbum filePath null"));
                continue;
            }
            FolderFileListItem.Id id = new FolderFileListItem.Id(folderId);

            /// フルパスを生成して保持
            Path fullPath = Paths.get(mountPath, filePath);
            FileAlbumPath fileFullPath = new FileAlbumPath(id, firstTracks.get(0).getAlbumId(), fullPath.toString());
            filePathLists.add(fileFullPath);
        }

        return filePathLists;
    }

    /**
     * AlbumCoverArtを更新する.
     *
     * @param volumeId     MetaDataスキャン対象Fileを持つVolumeのID
     * @param albumId      アルバムID.
     * @param folderFileId FolderFile ID.
     * @param coverArtData カバーアートデータ.
     * @return Success/Failure
     */
    @Override
    public synchronized int updateAlbumCoverArt(@NonNull String volumeId,
                                                long albumId,
                                                long folderFileId,
                                                @NonNull Bitmap coverArtData) {

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] updateAlbumCoverArt start.")
            .s10(volumeId).i8(albumId).i8(folderFileId));

        //システム停止チェック
        if (isSystemStop()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][Debug] "
                + "updateAlbumCoverArt System is stopped"));
            return RegistResult.SUCCESS;
        }
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateAlbumCoverArt StorageVolumeDao null"));
            return RegistResult.FAILED;
        }

        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateAlbumCoverArt Volume is not found."));
            return RegistResult.FAILED;
        }

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(id);
        if (null == metaDataDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] updateAlbumCoverArt metaDataDao null"));
            return RegistResult.FAILED;
        }

        //カバーアート名称はAlbumIDから生成する
        String coverArtName = String.format("%08x", albumId);

        if (null != mContext) {
            /// フォルダを作成
            String filesDirectoryPath = mContext.getFilesDir().getPath();
            Path folderPath = Paths.get(filesDirectoryPath, ALBUM_COVER_ART_FOLDER_NAME, volumeId);
            File folder = new File(folderPath.toString());
            if (!folder.exists()) {
                if (!folder.mkdirs()) {
                    MLogger.error(log(LOG_KIND_PDB_CMG,
                        "[ContentManagerImpl][ERROR] updateAlbumCoverArt mkdirs error."));
                    return RegistResult.FAILED;
                }
            }
            /// ファイル形式をjpegに変換
            /// カバーアートを保存
            Path coverArtPath = Paths.get(folderPath.toString(), coverArtName + ALBUM_COVER_ART_EXTENSION);
            File file = new File(coverArtPath.toString());

            //すでに存在している場合は削除
            if (file.exists()) {
                boolean fileDelRet;
                try {
                    fileDelRet = file.delete();
                } catch (SecurityException e) {
                    MLogger.error(log(LOG_KIND_PDB_CMG,
                        "[ContentManagerImpl][ERROR] updateAlbumCoverArt SecurityException."));
                    return RegistResult.FAILED;
                }
                if (!fileDelRet) {
                    MLogger.error(log(LOG_KIND_PDB_CMG,
                        "[ContentManagerImpl][ERROR] updateAlbumCoverArt delete error."));
                    return RegistResult.FAILED;
                }
            }

            boolean compressResult;
            try (FileOutputStream fos = new FileOutputStream(file)) {
                BufferedOutputStream bos = new BufferedOutputStream(fos);
                compressResult = coverArtData.compress(Bitmap.CompressFormat.JPEG, 100, bos);
            } catch (FileNotFoundException e) {
                MLogger.error(log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] updateAlbumCoverArt FileNotFoundException."));
                return RegistResult.FAILED;
            } catch (Exception e) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] updateAlbumCoverArt Exception error."));
                return RegistResult.FAILED;
            }
            if (!compressResult) {
                return RegistResult.FAILED;
            }
            /// DBに登録
            metaDataDao.updateAlbumCoverArt(albumId, folderFileId, coverArtPath.toString());

            ContentInfo contentInfo = mStorageVolumeDao.loadContentInfo(id, ContentKind.COVERART);
            if (null != contentInfo) {
                if (!contentInfo.isExistScannedContent()) {
                    contentInfo.setIsExistScannedContent(true);
                    mStorageVolumeDao.updateContentInfo(id, ContentKind.COVERART, contentInfo);
                }
                for (ContentListener contentListener : mContentListeners) {
                    contentListener.onContentUpdated(id, contentInfo);
                }
            }

            // KeywordSearch用キャッシュ済みデータを更新する
            mCategoryKeywordSearcher.updateCachedList(metaDataDao, id);
        }

        /// MDDB容量オーバーで削除するMDDBがない場合
        if (mMddbCheckCount >= MAX_MDDDB_CHECK_COUNT) {
            mMddbCheckCount = 0;
            if (!resizeMddbIfNeeded()) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                    "[CoverArtScanner][ERROR] addAlbumCoverArtContents MaxMddbSize."));
                updateIsMddbSizeLimitReached(volumeId, true);
                return RegistResult.MAX_MDDB_DATA;
            }
        }
        mMddbCheckCount++;

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] updateAlbumCoverArt end."));
        return RegistResult.SUCCESS;
    }

    /**
     * PlaylistFileを登録する.
     *
     * @param volumeId 登録するPlaylistFileを持つVolumeのID
     * @param files    Playlistファイルリスト
     * @return Success/Failure
     */
    @Override
    public synchronized boolean addPlaylistFileContent(@NonNull String volumeId, @NonNull List<File> files) {
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] addPlaylistFileContent start.")
            .s10(volumeId).i4(files.size()));

        if (files.isEmpty()) {
            MLogger.info(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][INFO] addPlaylistFileContent files is empty."));
            return true;
        }
        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistFileContent StorageVolumeDao is null."));
            return false;
        }
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        PlaylistFileDao playlistFileDao = mPlaylistFileDaoMap.get(id);
        if (null == playlistFileDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistFileContent PlaylistFileDao is null."));
            return false;
        }

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(id);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistFileContent MetaDataDao is null."));
            return false;
        }

        StorageVolumeInfo storageVolumeInfo = mStorageVolumeDao.loadStorageVolumeInfo(id);
        if (null == storageVolumeInfo) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] addPlaylistFileContent StorageVolumeInfo is null."));
            return false;
        }
        String mountPath = storageVolumeInfo.getMountPath();

        List<PlaylistFileEntity> insertPlaylistFileEntities = new ArrayList<>(files.size());        //追加コンテンツ情報格納
        List<PlaylistFileEntity> updatePlaylistFileEntities = new ArrayList<>(files.size());        //更新コンテンツ情報格納

        // 現在のデータ取得.
        List<String> pathWithoutMountPaths = new ArrayList<>(files.size());
        List<PlaylistFileEntity> curPlaylistFileEntities = new ArrayList<>(files.size());
        for (File file : files) {
            String pathWithoutMountPath = file.getPath().replace(mountPath, "");
            pathWithoutMountPaths.add(pathWithoutMountPath);

            //999件で一度リストを取得する
            if (ITEM_NUM_PER_SELECTION == pathWithoutMountPaths.size()) {
                List<PlaylistFileEntity> playlistFileEntities =
                    playlistFileDao.findPlaylistFileBy(pathWithoutMountPaths);
                curPlaylistFileEntities.addAll(playlistFileEntities);
                pathWithoutMountPaths.clear();
            }
        }
        //999件以上あった場合の残りのリストを取得
        if (!pathWithoutMountPaths.isEmpty()) {
            List<PlaylistFileEntity> playlistFileEntities =
                playlistFileDao.findPlaylistFileBy(pathWithoutMountPaths);

            //999件取得済みのリストに追加結合する
            curPlaylistFileEntities.addAll(playlistFileEntities);
        }

        for (File file : files) {
            if (isSystemStop()) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][Debug] "
                    + "addPlaylistFileContent System is stopped"));
                return true;
            }
            String pathWithoutMountPath = file.getPath().replace(mountPath, "");

            //登録パス/更新日時を取得
            PlaylistFileEntity playlistFileInfo = null;
            for (PlaylistFileEntity entity : curPlaylistFileEntities) {
                if (entity.getPathWithoutMountPath().equals(pathWithoutMountPath)) {
                    playlistFileInfo = entity;
                    break;
                }
            }

            PlaylistFileEntity playlistFileEntity = new PlaylistFileEntity(
                file.lastModified(),
                pathWithoutMountPath,
                DiffScanStatus.NEW);

            //取得できない場合は「新規」
            if (null == playlistFileInfo) {
                insertPlaylistFileEntities.add(playlistFileEntity);
            } else {
                @DiffScanStatus int scanStatus = DiffScanStatus.SAME;
                //更新日時に変化あり
                if (playlistFileInfo.getModDate() != file.lastModified()) {
                    scanStatus = DiffScanStatus.UPDATE;
                } else if (0 == metaDataDao.findPlaylistIdByPlaylistFileId(playlistFileInfo.getPlaylistFileId())) {
                    //MetaDataPlaylistに存在しないIDの場合は新規扱い
                    scanStatus = DiffScanStatus.NEW;
                }
                playlistFileEntity.setDiffScanStatus(scanStatus);
                playlistFileEntity.setPlaylistFileId(playlistFileInfo.getPlaylistFileId());
                updatePlaylistFileEntities.add(playlistFileEntity);
            }
        }

        //PlaylistFile情報をDBに登録
        if (!insertPlaylistFileEntities.isEmpty()) {
            playlistFileDao.insertAll(insertPlaylistFileEntities);
        }
        if (!updatePlaylistFileEntities.isEmpty()) {
            playlistFileDao.updateAll(updatePlaylistFileEntities);
        }

        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] addPlaylistFileContent end."));

        return true;

    }

    /**
     * Playlistスキャンする対象となるファイルのパス情報を返却する.
     *
     * @param volumeId VolumeのID
     * @param offset   返却するリストの開始位置.0オリジン.
     * @param limit    返却するリストの件数.
     * @return Full Pathリスト
     */
    @NonNull
    @Override
    public synchronized List<PlaylistFilePath> findFilePathsListForPlaylistScan(@NonNull String volumeId,
                                                                                int offset,
                                                                                int limit) {

        MLogger.debug(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][DEBUG] findFilePathsListForPlaylistScan start.")
            .s10(volumeId).i4(offset).i4(limit));

        if (0 > offset) {
            MLogger.info(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][Error] findFilePathsListForPlaylistScan offset less than 0")
                .i4(offset));
            return Collections.emptyList();
        }
        if (0 > limit) {
            MLogger.info(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][Error] findFilePathsListForPlaylistScan limit less than 0")
                .i4(limit));
            return Collections.emptyList();
        }

        StorageVolumeInfo.Id volId = new StorageVolumeInfo.Id(volumeId);
        PlaylistFileDao playlistFileDao = mPlaylistFileDaoMap.get(volId);

        if (null == playlistFileDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][Error] "
                + "findFilePathsListForPlaylistScan PlaylistFileDao is null."));
            return Collections.emptyList();
        }
        if (null == mStorageVolumeDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][Error] "
                + "findFilePathsListForPlaylistScan StorageVolumeDao is null."));
            return Collections.emptyList();
        }

        StorageVolumeInfo volInfo = mStorageVolumeDao.loadStorageVolumeInfo(volId);
        if (null == volInfo) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][Error] "
                + "findFilePathsListForPlaylistScan StorageVolumeInfo is null."));
            return Collections.emptyList();
        }

        //FolderFileのDBからファイル情報を取得する(Scan状態が「新規」または「更新」のものを取得)
        List<PlaylistFileItem> fileListItems = playlistFileDao.loadPlaylistFileListForPlaylistScan(offset, limit);

        //マウントパス
        String mountPath = volInfo.getMountPath();

        //戻り値にパラメータを設定する
        List<PlaylistFilePath> filePathLists = new ArrayList<>();

        for (PlaylistFileItem fileListItem : fileListItems) {
            Path fullPath = Paths.get(mountPath, fileListItem.getPathWithoutMountPath());
            PlaylistFilePath filePath = new PlaylistFilePath(fileListItem.getPlaylistFileId(),
                fullPath.toString(),
                fileListItem.getDiffScanStatus());
            filePathLists.add(filePath);
        }

        MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][INFO] findFilePathsListForPlaylistScan end :")
            .i4(filePathLists.size()));

        return filePathLists;
    }

    /**
     * 差分スキャンによる削除ファイルの調整.
     *
     * @param volumeId VolumeId
     */
    @Override
    public synchronized void deleteContentInfoAfterFolderFileScan(@NonNull String volumeId) {
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][IF:IN] deleteContentInfoAfterFolderFileScan start.")
            .s10(volumeId));

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "deleteContentInfoAfterFolderFileScan StorageVolumeDao is null."));
            return;
        }
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "deleteContentInfoAfterFolderFileScan This volume was not mounted."));
            return;
        }
        if (isSystemStop()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][Debug] "
                + "deleteContentInfoAfterFolderFileScan System is stopped"));
            return;
        }

        //同一デバイス判定
        boolean isSameDevice = mSameDeviceMap.get(id);
        if (isSameDevice) {
            //MetaData情報削除
            deleteMetaDataByDiffScan(volumeId, true, false);

            //Playlist情報削除
            deletePlaylistDataByDiffScan(volumeId);

            //FolderFile情報削除
            deleteFolderFileByDiffScan(volumeId);

            //PlaylistFile情報削除
            deletePlaylistFileByDiffScan(volumeId);
        } else {
            MLogger.debug(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][DEBUG] deleteContentInfoAfterFolderFileScan Device is not same."));
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][IF:OUT] deleteContentInfoAfterFolderFileScan end."));
    }

    /**
     * 差分スキャンによる削除ファイルの調整.
     *
     * @param volumeId VolumeId
     */
    @Override
    public synchronized void deleteContentInfoAfterMetaDataScan(@NonNull String volumeId) {
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] deleteContentInfoAfterMetaDataScan start.")
            .s10(volumeId));

        if (null == mStorageVolumeDao) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "deleteContentInfoAfterMetaDataScan StorageVolumeDao is null."));
            return;
        }
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        if (!mStorageVolumeDao.isMounted(id)) {
            MLogger.error(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "deleteContentInfoAfterMetaDataScan This volume was not mounted."));
            return;
        }
        if (isSystemStop()) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][Debug] "
                + "deleteContentInfoAfterMetaDataScan System is stopped"));
            return;
        }

        //同一デバイス判定
        boolean isSameDevice = mSameDeviceMap.get(id);
        if (isSameDevice) {
            //MetaData情報削除
            deleteMetaDataByDiffScan(volumeId, false, true);

            //CoverArt情報削除
            deleteAlbumCoverArtByDiffScan(volumeId);

        } else {
            MLogger.debug(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][DEBUG] deleteContentInfoAfterMetaDataScan Device is not same."));
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG,
            "[ContentManagerImpl][DEBUG] deleteContentInfoAfterMetaDataScan end."));
    }

    /**
     * ファイル削除に伴うMetaDataの調整.
     *
     * @param volumeId    VolumeId
     * @param trackDel    Track情報削除フラグ
     * @param categoryDel Category情報削除フラグ
     */
    private void deleteMetaDataByDiffScan(@NonNull String volumeId, boolean trackDel, boolean categoryDel) {
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(id);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] deleteMetaDataByDiffScan MetaDataDao is null."));
            return;
        }

        if (trackDel) {
            //TrackテーブルよりFolderFileIDが削除となっているものを削除
            metaDataDao.deleteTracksBy(DiffScanStatus.DELETE);
        }
        if (categoryDel) {
            //metaDataDao.deleteUnusedTrackId();
            //各カテゴリテーブルよりTrackテーブルで使用されていないIDを削除
            metaDataDao.deleteUnusedAlbumId();
            metaDataDao.deleteUnusedArtistId();
            metaDataDao.deleteUnusedGenreId();
        }
    }

    /**
     * ファイル削除に伴うPlaylistの調整.
     *
     * @param volumeId VolumeId
     */
    private void deletePlaylistDataByDiffScan(@NonNull String volumeId) {
        //Playlistテーブルで削除ファイルのアイテム消す
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(id);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] deletePlaylistDataByDiffScan MetaDataDao is null."));
            return;
        }
        metaDataDao.deletePlaylistByStatus(DiffScanStatus.DELETE);

        //ファイル削除に伴うPlaylistトラックの調整
        updatePlaylistTracksByDiffScan(volumeId);
    }

    /**
     * ファイル削除に伴うPlaylistトラックの調整.
     *
     * @param volumeId VolumeId
     */
    private void updatePlaylistTracksByDiffScan(@NonNull String volumeId) {
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);

        MetaDataDao metaDataDao = mMetaDataDaoMap.get(id);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "updatePlaylistTracksByDiffScan MetaDataDao is null."));
            return;
        }

        //プレイリストコンテンツ情報取得
        int playlistNum = metaDataDao.countPlaylistNumAll();
        List<MetaDataPlaylistEntity> playlistEntities = metaDataDao.loadPlaylistsAll(0, playlistNum);

        for (MetaDataPlaylistEntity item : playlistEntities) {
            if (isSystemStop()) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][Debug] "
                    + "updatePlaylistTracksByDiffScan System is stopped"));
                return;
            }
            byte[] curBinaryTrackIds = metaDataDao.loadTrackIdsInPlaylist(item.getPlaylistId());
            List<Long> curTrackIds = ContentManagerUtility.toLongListFrom(curBinaryTrackIds);

            List<Long> updateTrackIds = new ArrayList<>();
            for (Long trackId : curTrackIds) {
                //Trackテーブルに存在するか
                if (metaDataDao.isTrackExists(trackId)) {
                    updateTrackIds.add(trackId);
                }
            }

            if (updateTrackIds.isEmpty()) {
                //トラック削除によりプレイリストエントリが空となった場合
                //削除
                metaDataDao.deletePlaylistById(item.getPlaylistId());
            } else if (!updateTrackIds.equals(curTrackIds)) {
                //トラック削除によりプレイリストエントリが変化した場合
                byte[] updateBinaryTrackIds = ContentManagerUtility.toByteArrayFrom(updateTrackIds);
                MetaDataPlaylistEntity playlistEntity =
                    new MetaDataPlaylistEntity(
                        item.getPlaylistName(),
                        item.getPlaylistNamePinyinFull(),
                        item.getPlaylistNamePinyinInitial());
                playlistEntity.setTrackIds(updateBinaryTrackIds);
                playlistEntity.setPlaylistFileId(item.getPlaylistFileId());
                playlistEntity.setPlaylistId(item.getPlaylistId());
                //更新
                metaDataDao.updatePlaylist(playlistEntity);
            }
        }
    }

    /**
     * ファイル削除に伴うアルバムカバーアートの調整.
     *
     * @param volumeId VolumeId
     */
    private void deleteAlbumCoverArtByDiffScan(@NonNull String volumeId) {
        if (null == mContext) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][ERROR] deleteAlbumCoverArtByDiffScan Context is null."));
            return;
        }

        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        MetaDataDao metaDataDao = mMetaDataDaoMap.get(id);
        if (null == metaDataDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "deleteAlbumCoverArtByDiffScan MetaDataDao is null."));
            return;
        }

        //カバーアート保存フォルダパス
        String filesDirectoryPath = mContext.getFilesDir().getPath();
        Path folderPath = Paths.get(filesDirectoryPath, ALBUM_COVER_ART_FOLDER_NAME, volumeId);
        File folder = new File(folderPath.toString());
        if (!folder.exists()) {
            MLogger.debug(log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][DEBUG] deleteAlbumCoverArtByDiffScan Folder does not exist."));
            return;
        }

        //ファイル一覧取得
        File[] fileList = folder.listFiles();
        if (fileList == null) {
            MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG,
                "[ContentManagerImpl][DEBUG] deleteAlbumCoverArtByDiffScan FileList is null."));
            return;
        }

        //ファイル名をアルバムIDに変換
        //カバーアート名はアルバムIDより生成されている
        for (File item : fileList) {
            if (isSystemStop()) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] "
                    + "deleteAlbumCoverArtByDiffScan System is stopped"));
                return;
            }
            //拡張子除去したファイル名/ファイル名は「16進数」
            String fileName = item.getName().replace(ALBUM_COVER_ART_EXTENSION, "");
            long albumId = Long.valueOf(fileName, 16);

            //Albumテーブルにカバーアートファイル名から生成したIDが存在するか
            if (!metaDataDao.isAlbumExists(albumId)) {
                //存在しない場合はファイルを削除
                boolean fileDelRet;
                try {
                    fileDelRet = item.delete();
                } catch (SecurityException e) {
                    fileDelRet = false;
                }
                if (!fileDelRet) {
                    MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                        + "deleteAlbumCoverArtByDiffScan file delete fail."));
                }
            }
        }
    }

    /**
     * フォルダファイルDBより削除ファイル情報削除.
     *
     * @param volumeId VolumeId
     */
    private void deleteFolderFileByDiffScan(@NonNull String volumeId) {
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        FolderFileDao folderFileDao = mFolderFileDaoMap.get(id);
        if (null == folderFileDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "deleteFolderFileByDiffScan FolderFileDao is null."));
            return;
        }
        //Scan状態が「削除」のアイテムを消す
        folderFileDao.deleteFolderFileBy(DiffScanStatus.DELETE);

    }

    /**
     * プレイリストファイルDBより削除ファイル情報削除.
     *
     * @param volumeId VolumeId
     */
    private void deletePlaylistFileByDiffScan(@NonNull String volumeId) {
        StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(volumeId);
        PlaylistFileDao playlistFileDao = mPlaylistFileDaoMap.get(id);
        if (null == playlistFileDao) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][ERROR] "
                + "deletePlaylistFileByDiffScan PlaylistFileDao is null."));
            return;
        }
        //Scan状態が「削除」のアイテムを消す
        playlistFileDao.deletePlaylistFileBy(DiffScanStatus.DELETE);
    }

    class MountListenerRunnable implements Runnable {
        @NonNull final ContentManager mContentManager;
        @NonNull final MountListener mMountListener;

        MountListenerRunnable(@NonNull ContentManager contentManager, @NonNull MountListener mountListener) {
            mContentManager = contentManager;
            mMountListener = mountListener;
        }

        @Override
        public void run() {
            synchronized (mContentManager) {
                if (null == mStorageVolumeDao) {
                    return;
                }

                List<StorageVolumeInfo> storageVolumeInfos = mStorageVolumeDao.findMountedVolumeInfos();

                for (StorageVolumeInfo storageVolumeInfo : storageVolumeInfos) {
                    MLogger.debug(log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] subscribeMountListener onMounted.")
                        .s10(storageVolumeInfo.getId().getUuid())
                        .s10(storageVolumeInfo.getName())
                        .s10(storageVolumeInfo.getMountPath())
                        .i4(storageVolumeInfo.getMediaKind())
                    );
                    mMountListener.onMounted(storageVolumeInfo);
                }
            }
        }
    }

    class ScanListenerRunnable implements Runnable {
        @NonNull final ContentManager mContentManager;
        @NonNull final ScanListener mScanListener;

        ScanListenerRunnable(@NonNull ContentManager contentManager, @NonNull ScanListener scanListener) {
            mContentManager = contentManager;
            mScanListener = scanListener;
        }

        @Override
        public void run() {
            synchronized (mContentManager) {
                if (null == mStorageVolumeDao) {
                    return;
                }
                List<StorageVolumeInfo> storageVolumeInfos = mStorageVolumeDao.findMountedVolumeInfos();

                for (StorageVolumeInfo storageVolumeInfo : storageVolumeInfos) {
                    ScanInfo scanInfo = mStorageVolumeDao.loadScanInfo(storageVolumeInfo.getId());
                    if (null == scanInfo) {
                        continue;
                    }
                    MLogger.debug(
                        log(LOG_KIND_PDB_CMG, "[ContentManagerImpl][DEBUG] subscribeScanListener onContentUpdated.")
                            .i4(scanInfo.getScanStatus())
                            .b1(scanInfo.isContentNumLimitReached())
                            .b1(scanInfo.isMddbError())
                            .b1(scanInfo.isMddbSizeLimitReached())
                    );
                    mScanListener.onScanInfoUpdated(storageVolumeInfo.getId(), scanInfo);
                }
            }
        }
    }

    class ContentListenerRunnable implements Runnable {
        @NonNull final ContentManager mContentManager;
        @NonNull final ContentListener mContentListener;

        ContentListenerRunnable(@NonNull ContentManager contentManager, @NonNull ContentListener contentListener) {
            mContentManager = contentManager;
            mContentListener = contentListener;
        }

        @Override
        public void run() {
            synchronized (mContentManager) {
                if (null == mStorageVolumeDao) {
                    return;
                }

                List<StorageVolumeInfo> storageVolumeInfos = mStorageVolumeDao.findMountedVolumeInfos();

                for (StorageVolumeInfo storageVolumeInfo : storageVolumeInfos) {
                    StorageVolumeInfo.Id volumeId = storageVolumeInfo.getId();

                    List<ContentInfo> contentInfos = new ArrayList<>();
                    contentInfos.add(mStorageVolumeDao.loadContentInfo(volumeId, ContentKind.FOLDERFILE));
                    contentInfos.add(mStorageVolumeDao.loadContentInfo(volumeId, ContentKind.METADATA));
                    if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
                        contentInfos.add(mStorageVolumeDao.loadContentInfo(volumeId, ContentKind.COVERART));
                    }

                    for (ContentInfo contentInfo : contentInfos) {
                        MLogger.debug(log(LOG_KIND_PDB_CMG,
                            "[ContentManagerImpl][DEBUG] subscribeContentListener onContentUpdated.")
                            .s10(volumeId.getUuid())
                            .i4(contentInfo.getContentKind())
                            .b1(contentInfo.isExistScannedContent())
                            .b1(contentInfo.isExistUnScannedContent())
                        );
                        mContentListener.onContentUpdated(volumeId, contentInfo);
                    }
                }
            }
        }
    }
}
