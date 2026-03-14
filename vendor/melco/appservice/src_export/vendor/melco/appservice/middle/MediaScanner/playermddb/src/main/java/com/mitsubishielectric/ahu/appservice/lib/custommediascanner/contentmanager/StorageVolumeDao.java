/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


class StorageVolumeDao {
    private static final String TABLE_NAME = "volumes";
    @NonNull
    private Map<StorageVolumeInfo.Id, StorageVolumeEntity> mStorageVolumeInfoMap;

    @NonNull private SQLiteDatabase mSqLiteDatabase;
    private String mLastScanningVolumeUuid;


    StorageVolumeDao(@NonNull SQLiteDatabase database) {
        this.mSqLiteDatabase = database;
        mStorageVolumeInfoMap = new ConcurrentHashMap<>();
    }

    /**
     * 挿入.
     *
     * @param storageVolumeEntity StorageVolume情報
     */
    private long insertAll(@NonNull StorageVolumeEntity storageVolumeEntity) {
        mSqLiteDatabase.beginTransaction();

        ContentValues values = new ContentValues();
        values.put("volume_id", storageVolumeEntity.getVolumeId().getUuid());
        values.put("last_inserted_date", storageVolumeEntity.getLastInsertedDate());
        values.put("scan_status", storageVolumeEntity.getScanInfo().getScanStatus());
        long id;
        try {
            id = mSqLiteDatabase.insertWithOnConflict(TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        return id;
    }

    /**
     * 更新.
     *
     * @param storageVolumeEntity StorageVolume情報
     */
    private void updateAll(StorageVolumeEntity storageVolumeEntity) {
        mSqLiteDatabase.beginTransaction();

        final String whereClause = "volume_id=?";
        final String[] whereArgs = new String[]{
            storageVolumeEntity.getVolumeId().getUuid()};

        ContentValues values = new ContentValues();
        values.put("volume_id", storageVolumeEntity.getVolumeId().getUuid());
        values.put("last_inserted_date", storageVolumeEntity.getLastInsertedDate());

        try {
            mSqLiteDatabase.update(TABLE_NAME, values, whereClause, whereArgs);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * 削除.
     *
     * @param storageVolumeEntity StorageVolume情報
     */
    void deleteAll(@NonNull StorageVolumeEntity storageVolumeEntity) {
        mSqLiteDatabase.beginTransaction();

        String whereClause = "volume_id=?";
        String[] whereArgs = new String[]{
            storageVolumeEntity.getVolumeId().getUuid()};

        try {
            mSqLiteDatabase.delete(TABLE_NAME, whereClause, whereArgs);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }

        mStorageVolumeInfoMap.remove(storageVolumeEntity.getVolumeId());
    }


    /**
     * StorageVolumeEntity検索.
     *
     * @param volumeId ボリュームID
     * @return StorageVolumeEntity
     */
    private @NonNull StorageVolumeEntity findStorageVolumeEntityFromDb(@NonNull StorageVolumeInfo.Id volumeId) {
        String sql = "SELECT * FROM volumes WHERE volume_id=? LIMIT 1";
        String[] selectionArgs = {volumeId.getUuid()};

        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            StorageVolumeEntity entity = null;
            if (cursor.moveToFirst()) {
                long lastInsertedDate = cursor.getLong(cursor.getColumnIndex("last_inserted_date"));
                String curVolumeId = cursor.getString(cursor.getColumnIndex("volume_id"));

                StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(curVolumeId);

                entity = new StorageVolumeEntity(id, lastInsertedDate);
            }
            return entity;
        }
    }

    /**
     * マウント情報検索.
     *
     * @return StorageVolumeInfoリスト
     */
    @NonNull List<StorageVolumeInfo> findMountedVolumeInfos() {
        List<StorageVolumeInfo> storageVolumeInfos = new ArrayList<>();

        for (Map.Entry<StorageVolumeInfo.Id, StorageVolumeEntity> storageVolumeEntityEntry :
            mStorageVolumeInfoMap.entrySet()) {
            if (MountStatus.MOUNT == storageVolumeEntityEntry.getValue().getMountStatus()) {
                storageVolumeInfos.add(storageVolumeEntityEntry.getValue().getStorageVolumeInfo());
            }
        }
        return storageVolumeInfos;
    }

    /**
     * ストレージ情報検索.
     *
     * @return StorageVolumeEntityリスト
     */
    @NonNull List<StorageVolumeEntity> findStorageVolumeEntity() {
        List<StorageVolumeEntity> storageVolumeEntity = new ArrayList<>();

        for (Map.Entry<StorageVolumeInfo.Id, StorageVolumeEntity> storageVolumeEntityEntry :
            mStorageVolumeInfoMap.entrySet()) {
            storageVolumeEntity.add(storageVolumeEntityEntry.getValue());
        }
        return storageVolumeEntity;
    }

    /**
     * ストレージ情報検索.
     *
     * @param volumeId ボリュームID
     * @return StorageVolumeEntity
     */
    @Nullable StorageVolumeEntity findStorageVolumeEntity(@NonNull StorageVolumeInfo.Id volumeId) {
        StorageVolumeEntity storageVolumeEntity = findStorageVolumeEntityFromDb(volumeId);
        if (null == storageVolumeEntity) {
            return null;
        }
        storageVolumeEntity.setStorageVolumeInfo(mStorageVolumeInfoMap.get(volumeId).getStorageVolumeInfo());
        storageVolumeEntity.setScanInfo(mStorageVolumeInfoMap.get(volumeId).getScanInfo());
        storageVolumeEntity.setContentInfo(ContentKind.FOLDERFILE,
            mStorageVolumeInfoMap.get(volumeId).getContentInfo(ContentKind.FOLDERFILE));
        storageVolumeEntity.setContentInfo(ContentKind.METADATA,
            mStorageVolumeInfoMap.get(volumeId).getContentInfo(ContentKind.METADATA));
        storageVolumeEntity.setContentInfo(ContentKind.COVERART,
            mStorageVolumeInfoMap.get(volumeId).getContentInfo(ContentKind.COVERART));
        storageVolumeEntity.setMountStatus(mStorageVolumeInfoMap.get(volumeId).getMountStatus());

        return storageVolumeEntity;
    }

    /**
     * DBに格納しているすべてのVolume情報を返却する.
     *
     * @return 全Volume情報
     */
    @NonNull List<StorageVolumeEntity> loadStorageVolumeAll() {
        String sql = "SELECT * FROM volumes";
        String[] selectionArgs = {};

        // DBからRead
        List<StorageVolumeEntity> volumeEntities = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                String curVolumeId = cursor.getString(cursor.getColumnIndex("volume_id"));
                long lastInsertedDate = cursor.getLong(cursor.getColumnIndex("last_inserted_date"));
                StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(curVolumeId);

                volumeEntities.add(new StorageVolumeEntity(id, lastInsertedDate));
            }
        }

        // オンメモリの情報を格納
        for (StorageVolumeEntity entity : volumeEntities) {
            if (mStorageVolumeInfoMap.containsKey(entity.getVolumeId())) {
                entity.setStorageVolumeInfo(mStorageVolumeInfoMap.get(entity.getVolumeId()).getStorageVolumeInfo());
                entity.setScanInfo(mStorageVolumeInfoMap.get(entity.getVolumeId()).getScanInfo());
                entity.setContentInfo(ContentKind.FOLDERFILE,
                    mStorageVolumeInfoMap.get(entity.getVolumeId()).getContentInfo(ContentKind.FOLDERFILE));
                entity.setContentInfo(ContentKind.METADATA,
                    mStorageVolumeInfoMap.get(entity.getVolumeId()).getContentInfo(ContentKind.METADATA));
                entity.setContentInfo(ContentKind.COVERART,
                    mStorageVolumeInfoMap.get(entity.getVolumeId()).getContentInfo(ContentKind.COVERART));
                entity.setMountStatus(mStorageVolumeInfoMap.get(entity.getVolumeId()).getMountStatus());
            }
        }
        return volumeEntities;
    }

    /**
     * 最終更新日時取得.
     *
     * @param volumeId ボリュームID
     * @return 最終更新日
     */
    private long findLastInsertedDateFromDb(@NonNull StorageVolumeInfo.Id volumeId) {
        String sql = "SELECT last_inserted_date FROM volumes WHERE volume_id=? LIMIT 1";
        String[] selectionArgs = {volumeId.getUuid()};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            long insertedDate = 0;
            if (cursor.moveToFirst()) {
                insertedDate = cursor.getLong(cursor.getColumnIndex("last_inserted_date"));
            }
            return insertedDate;
        }
    }

    /**
     * storageVolumeEntity挿入.
     *
     * @param storageVolumeEntity ボリューム情報
     */
    void insert(@NonNull StorageVolumeEntity storageVolumeEntity) {
        StorageVolumeInfo.Id volumeId = storageVolumeEntity.getVolumeId();
        mStorageVolumeInfoMap.put(volumeId, storageVolumeEntity);

        insertAll(storageVolumeEntity);
    }

    /**
     * storageVolumeEntity更新.
     *
     * @param storageVolumeEntity ボリューム情報
     */
    void update(@NonNull StorageVolumeEntity storageVolumeEntity) {
        StorageVolumeInfo.Id volumeId = storageVolumeEntity.getVolumeId();
        mStorageVolumeInfoMap.put(volumeId, storageVolumeEntity);

        updateAll(storageVolumeEntity);
    }

    /**
     * StorageVolumeInfo読み込み.
     *
     * @param volumeId ボリュームID
     * @return StorageVolumeInfo
     */
    @Nullable StorageVolumeInfo loadStorageVolumeInfo(@NonNull StorageVolumeInfo.Id volumeId) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return null;
        }
        return storageVolumeEntity.getStorageVolumeInfo();
    }

    /**
     * スキャン情報読み込み.
     *
     * @param volumeId ボリュームID
     * @return ScanInfo
     */
    @Nullable ScanInfo loadScanInfo(@NonNull StorageVolumeInfo.Id volumeId) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return null;
        }
        return storageVolumeEntity.getScanInfo();
    }

    /**
     * コンテンツ情報読み込み.
     *
     * @param volumeId    ボリュームID
     * @param contentKind Content種別
     * @return ContentInfo
     */
    @Nullable ContentInfo loadContentInfo(@NonNull StorageVolumeInfo.Id volumeId, @ContentKind int contentKind) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return null;
        }
        return storageVolumeEntity.getContentInfo(contentKind);
    }

    /**
     * マウント状態読み込み.
     *
     * @param volumeId ボリュームID
     * @return マウント状態
     */
    int loadMountStatus(@NonNull StorageVolumeInfo.Id volumeId) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return MountStatus.UNMOUNT;
        }
        return storageVolumeEntity.getMountStatus();
    }

    /**
     * スキャン情報更新.
     *
     * @param volumeId ボリュームID
     * @param scanInfo スキャン情報
     */
    void updateScanInfo(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ScanInfo scanInfo) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return;
        }
        storageVolumeEntity.setScanInfo(scanInfo);

        mSqLiteDatabase.beginTransaction();

        final String whereClause = "volume_id=?";
        final String[] whereArgs = new String[]{volumeId.getUuid()};

        // 全レコードのScanStatusを初期化
        ContentValues values = new ContentValues();
        values.put("scan_status", scanInfo.getScanStatus());

        try {
            mSqLiteDatabase.update(TABLE_NAME, values, whereClause, whereArgs);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * コンテンツ情報更新.
     *
     * @param volumeId    ボリュームID
     * @param contentKind コンテンツ種別
     * @param contentInfo コンテンツ情報
     */
    void updateContentInfo(@NonNull StorageVolumeInfo.Id volumeId,
                           @ContentKind int contentKind,
                           @NonNull ContentInfo contentInfo) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return;
        }
        storageVolumeEntity.setContentInfo(contentKind, contentInfo);
    }

    /**
     * 指定ContentKindのスキャン済みコンテンツの有無を返却する.
     *
     * @param volumeId    Volume ID
     * @param contentKind コンテンツ種別
     * @return スキャン済みコンテンツの有無
     */
    @Nullable Boolean loadIsExistScannedContent(@NonNull StorageVolumeInfo.Id volumeId,
                                                @ContentKind int contentKind) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return null;
        }
        ContentInfo contentInfo = storageVolumeEntity.getContentInfo(contentKind);
        if (null == contentInfo) {
            return null;
        }
        return contentInfo.isExistScannedContent();
    }

    /**
     * 指定ContentKindの未スキャンコンテンツの有無を返却する.
     *
     * @param volumeId    Volume ID
     * @param contentKind コンテンツ種別
     * @return 未スキャンコンテンツの有無
     */
    @Nullable Boolean loadIsExistUnscannedContent(@NonNull StorageVolumeInfo.Id volumeId,
                                                  @ContentKind int contentKind) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return null;
        }
        ContentInfo contentInfo = storageVolumeEntity.getContentInfo(contentKind);
        if (null == contentInfo) {
            return null;
        }
        return contentInfo.isExistUnScannedContent();
    }

    /**
     * 指定ContentKindのスキャン済みコンテンツの有無を更新する.
     *
     * @param volumeId              Volume ID
     * @param contentKind           コンテンツ種別
     * @param isExistScannedContent スキャン済みコンテンツの有無
     */
    void updateIsExistScannedContent(@NonNull StorageVolumeInfo.Id volumeId,
                                     @ContentKind int contentKind,
                                     boolean isExistScannedContent) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return;
        }
        ContentInfo contentInfo = storageVolumeEntity.getContentInfo(contentKind);
        if (null == contentInfo) {
            return;
        }
        contentInfo.setIsExistScannedContent(isExistScannedContent);
    }

    /**
     * 指定ContentKindの未スキャンコンテンツの有無を更新する.
     *
     * @param volumeId                Volume ID
     * @param contentKind             コンテンツ種別
     * @param isExistUnScannedContent スキャン済みコンテンツの有無
     */
    void updateIsExistUnscannedContent(@NonNull StorageVolumeInfo.Id volumeId,
                                       @ContentKind int contentKind,
                                       boolean isExistUnScannedContent) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return;
        }
        ContentInfo contentInfo = storageVolumeEntity.getContentInfo(contentKind);
        if (null == contentInfo) {
            return;
        }
        contentInfo.setIsExistUnScannedContent(isExistUnScannedContent);
    }

    /**
     * マウント情報更新.
     *
     * @param volumeId    ボリュームID
     * @param mountStatus マウント情報
     */
    void updateMountStatus(@NonNull StorageVolumeInfo.Id volumeId, int mountStatus) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return;
        }
        storageVolumeEntity.setMountStatus(mountStatus);
    }

    /**
     * マウント有無確認.
     *
     * @param volumeId ボリュームID
     * @return マウント有無
     */
    boolean isMounted(StorageVolumeInfo.Id volumeId) {
        StorageVolumeEntity storageVolumeEntity = mStorageVolumeInfoMap.get(volumeId);
        if (null == storageVolumeEntity) {
            return false;
        }
        return MountStatus.MOUNT == storageVolumeEntity.getMountStatus();
    }

    /**
     * 一番古い接続のアンマウントボリューム情報検索.
     *
     * @return StorageVolumeInfo
     */
    @Nullable StorageVolumeEntity findUnMountedVolumeInfoForOldConnection() {
        StorageVolumeEntity storageVolumeEntity = null;

        String sql = "SELECT * "
            + "FROM volumes "
            + "ORDER BY case when last_inserted_date = '' then '1' else '0' end, last_inserted_date ";
        String[] selectionArgs = {};

        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                String curVolumeId = cursor.getString(cursor.getColumnIndex("volume_id"));
                long lastInsertedDate = cursor.getLong(cursor.getColumnIndex("last_inserted_date"));
                StorageVolumeInfo.Id id = new StorageVolumeInfo.Id(curVolumeId);

                if (!isMounted(id)) {
                    storageVolumeEntity = new StorageVolumeEntity(id, lastInsertedDate);
                    break;
                }
            }
        }

        return storageVolumeEntity;
    }

    /**
     * DBの準備.
     * ScanStatusを参照し、前回シャットダウン時にScan中だったVolumeを抽出する.
     * その後、全VolumeのScanStatusをUNEXECUTEに更新する.
     */
    void prepare() {
        // Scan中のVolumeを取得する
        String sql = "SELECT * FROM volumes WHERE scan_status IN (?,?,?) LIMIT 1";
        String[] selectionArgs = {"1", "2", "3"};   // FolderFileScan, MetaDataScan, CoverArtScanのみ対象とする
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            if (cursor.moveToFirst()) {
                // 前回シャットダウン時にScan中だったVolumeを抽出
                mLastScanningVolumeUuid = cursor.getString(cursor.getColumnIndex("volume_id"));
            }
        }

        mSqLiteDatabase.beginTransaction();

        // 全レコードのScanStatusを初期化
        ContentValues values = new ContentValues();
        values.put("scan_status", ScanStatus.UNEXECUTE);
        try {
            mSqLiteDatabase.update(TABLE_NAME, values, null, null);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * 前回シャットダウン時にScan中だったVolumeか否か.
     *
     * @param volumeId VolumeID
     * @return 前回シャットダウン時にScan中だったVolumeか否か
     */
    boolean isLastScanningVolume(@NonNull StorageVolumeInfo.Id volumeId) {
        return volumeId.getUuid().equals(mLastScanningVolumeUuid);
    }
}

