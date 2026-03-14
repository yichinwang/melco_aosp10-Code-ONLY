/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;


class PlaylistFileDao {
    @NonNull
    private SQLiteDatabase mSqLiteDatabase;

    PlaylistFileDao(@NonNull SQLiteDatabase database) {
        this.mSqLiteDatabase = database;
    }

    /**
     * Insert処理.
     *
     * @param playlistFileEntity PlaylistFileEntity
     * @return PlaylistFile Id
     */
    long insert(@NonNull PlaylistFileEntity playlistFileEntity) {
        mSqLiteDatabase.beginTransaction();

        ContentValues values = new ContentValues();
        values.put("mod_date", playlistFileEntity.getModDate());
        values.put("path_without_mount_path", playlistFileEntity.getPathWithoutMountPath());
        values.put("diff_scan_status", playlistFileEntity.getDiffScanStatus());
        long id;
        try {
            id = mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_PLAYLIST_FILES, null, values);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        return id;
    }

    /**
     * Insert処理.
     *
     * @param playlistFileEntities PlaylistFileEntityリスト
     * @return PlaylistFile Ids
     */
    List<Long> insertAll(List<PlaylistFileEntity> playlistFileEntities) {
        mSqLiteDatabase.beginTransaction();

        List<Long> ids = new ArrayList<>();
        try {
            for (PlaylistFileEntity playlistFileEntity : playlistFileEntities) {
                ContentValues values = new ContentValues();
                values.put("mod_date", playlistFileEntity.getModDate());
                values.put("path_without_mount_path", playlistFileEntity.getPathWithoutMountPath());
                values.put("diff_scan_status", playlistFileEntity.getDiffScanStatus());

                long id = mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_PLAYLIST_FILES, null, values);
                ids.add(id);
            }

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        return ids;
    }

    /**
     * Update処理.
     *
     * @param playlistFileEntities PlaylistFileEntityリスト
     */
    void updateAll(List<PlaylistFileEntity> playlistFileEntities) {
        mSqLiteDatabase.beginTransaction();

        try {
            for (PlaylistFileEntity playlistFileEntity : playlistFileEntities) {
                ContentValues values = new ContentValues();
                values.put("mod_date", playlistFileEntity.getModDate());
                values.put("path_without_mount_path", playlistFileEntity.getPathWithoutMountPath());
                values.put("diff_scan_status", playlistFileEntity.getDiffScanStatus());

                String whereClause = "playlist_file_id=?";
                String[] whereArgs = new String[]{
                    String.valueOf(playlistFileEntity.getPlaylistFileId()),
                };

                mSqLiteDatabase.update(MediaContentDatabase.TABLE_NAME_PLAYLIST_FILES, values, whereClause, whereArgs);
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * 削除処理.
     *
     * @param playlistFileEntity PlaylistFileEntity
     */
    void delete(PlaylistFileEntity playlistFileEntity) {
        mSqLiteDatabase.beginTransaction();

        String whereClause = "playlist_file_id=?";
        String[] whereArgs = new String[]{
            String.valueOf(playlistFileEntity.getPlaylistFileId()),
        };
        try {
            mSqLiteDatabase.delete(MediaContentDatabase.TABLE_NAME_PLAYLIST_FILES, whereClause, whereArgs);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * PlaylistFileEntity取得.
     *
     * @param pathWithoutMountPath パス
     * @return PlaylistFileEntity
     */
    PlaylistFileEntity findPlaylistFileBy(String pathWithoutMountPath) {
        String sql = "SELECT * FROM playlist_files WHERE path_without_mount_path=? LIMIT 1";
        String[] selectionArgs = {String.valueOf(pathWithoutMountPath)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            PlaylistFileEntity playlistFileEntity = null;
            if (cursor.moveToNext()) {
                int playlistFileId = cursor.getInt(cursor.getColumnIndex("playlist_file_id"));
                long modDate = cursor.getLong(cursor.getColumnIndex("mod_date"));
                String path = cursor.getString(cursor.getColumnIndex("path_without_mount_path"));
                int status = cursor.getInt(cursor.getColumnIndex("diff_scan_status"));

                playlistFileEntity = new PlaylistFileEntity(
                    modDate,
                    path,
                    status
                );
                playlistFileEntity.setPlaylistFileId(playlistFileId);
            }
            return playlistFileEntity;
        }
    }

    /**
     * PlaylistFileEntity取得.
     *
     * @param filePaths パスリスト
     * @return PlaylistFileEntityリスト
     */
    List<PlaylistFileEntity> findPlaylistFileBy(List<String> filePaths) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM playlist_files WHERE path_without_mount_path IN (");
        for (int i = 0; i < filePaths.size(); ++i) {
            sql.append("?");
            if (i != filePaths.size() - 1) {
                sql.append(",");
            }
        }
        sql.append(")");

        String[] selectionArgs = new String[filePaths.size()];
        for (int i = 0; i < filePaths.size(); i++) {
            selectionArgs[i] = String.valueOf(filePaths.get(i));
        }

        List<PlaylistFileEntity> playlistFileEntities = new ArrayList<>();

        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql.toString(), selectionArgs)) {
            while (cursor.moveToNext()) {
                int playlistFileId = cursor.getInt(cursor.getColumnIndex("playlist_file_id"));
                long modDate = cursor.getLong(cursor.getColumnIndex("mod_date"));
                String path = cursor.getString(cursor.getColumnIndex("path_without_mount_path"));
                int status = cursor.getInt(cursor.getColumnIndex("diff_scan_status"));

                PlaylistFileEntity playlistFileEntity = new PlaylistFileEntity(
                    modDate,
                    path,
                    status
                );
                playlistFileEntity.setPlaylistFileId(playlistFileId);

                playlistFileEntities.add(playlistFileEntity);

            }
        }
        return playlistFileEntities;
    }

    /**
     * PlaylistFileItemリスト取得.
     * 差分スキャン状態が「新規」「更新」のアイテムを取得.
     *
     * @param offset オフセット
     * @param limit  リミット
     * @return PlaylistFileItemリスト
     */
    List<PlaylistFileItem> loadPlaylistFileListForPlaylistScan(int offset, int limit) {
        String sql = "SELECT playlist_file_id, "
            + "path_without_mount_path, "
            + "diff_scan_status "
            + "FROM playlist_files "
            + "WHERE diff_scan_status=1 OR diff_scan_status=2 "
            + "LIMIT ? "
            + "OFFSET ? ";
        String[] selectionArgs = {
            String.valueOf(limit),
            String.valueOf(offset)};
        List<PlaylistFileItem> playlistFileItems = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndex("playlist_file_id"));
                String path = cursor.getString(cursor.getColumnIndex("path_without_mount_path"));
                int status = cursor.getInt(cursor.getColumnIndex("diff_scan_status"));

                PlaylistFileItem playlistListItem = new PlaylistFileItem(
                    id,
                    path,
                    status
                );
                playlistFileItems.add(playlistListItem);
            }
        }
        return playlistFileItems;
    }

    /**
     * PlaylistFile削除.
     * 差分スキャン状態が「削除」のアイテムをDBより削除.
     *
     * @param scanStatus 差分スキャン状態
     */
    void deletePlaylistFileBy(@DiffScanStatus int scanStatus) {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement = mSqLiteDatabase.compileStatement(
                "DELETE FROM playlist_files WHERE diff_scan_status =?")) {
                statement.bindString(1, String.valueOf(scanStatus));
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * 差分スキャン状態更新処理.
     *
     * @param scanStatus 差分スキャン状態
     */
    void updateDiffScanStatus(@DiffScanStatus int scanStatus) {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement =
                     mSqLiteDatabase.compileStatement("UPDATE playlist_files SET diff_scan_status=?")) {
                statement.bindString(1, String.valueOf(scanStatus));
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

}
