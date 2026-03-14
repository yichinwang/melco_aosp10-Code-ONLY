/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_SYNC;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.util.ArrayList;
import java.util.List;

class FolderFileDao {
    private static final int MAX_INSERT_NUM = 100;

    @NonNull
    private SQLiteDatabase mSqLiteDatabase;

    FolderFileDao(@NonNull SQLiteDatabase database) {
        this.mSqLiteDatabase = database;
    }

    /**
     * FolderFile情報挿入.
     *
     * @param folderFileEntity FolderFile情報
     */
    void insert(@NonNull FolderFileEntity folderFileEntity) {
        mSqLiteDatabase.beginTransaction();

        ContentValues values = getFolderFileContentValues(folderFileEntity);
        try {
            mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_FOLDER_FILES, null, values);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * FolderFile情報リスト挿入.
     *
     * @param folderFileEntities FolderFile情報リスト
     */
    void insertAll(@NonNull List<FolderFileEntity> folderFileEntities) {
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[FolderFileDao] insertAll start"));
        if (folderFileEntities.isEmpty()) {
            return;
        }
        try {
            mSqLiteDatabase.beginTransaction();

            // 高速化のため、一つのクエリで100件(※)まとめて挿入する。
            //
            // ※: SQLiteは、1つのクエリ内でバインドするパラメータ数を999個以下にする必要がある。
            // 　　本クエリは1件の挿入につきパラメータを9個バインドするので、一度に挿入する件数は111件以下にする必要があるが、
            // 　　余裕をもって100件ずつに分割して挿入する。
            for (List<FolderFileEntity> divFolderFileEntities
                : ListUtils.partition(folderFileEntities, MAX_INSERT_NUM)) {
                final StringBuilder sql = new StringBuilder(
                    "INSERT INTO "
                        + MediaContentDatabase.TABLE_NAME_FOLDER_FILES
                        + "(parent_id, folder_file_kind, name, name_pinyin_full, name_pinyin_initial"
                        + ", mod_date, size, path_without_mount_path, diff_scan_status) "
                        + "VALUES (?,?,?,?,?,?,?,?,?)");
                for (int i = 0; i < divFolderFileEntities.size() - 1; i++) {
                    sql.append(", (?,?,?,?,?,?,?,?,?)");
                }

                try (final SQLiteStatement statement = mSqLiteDatabase.compileStatement(sql.toString())) {
                    for (int i = 0; i < divFolderFileEntities.size(); i++) {
                        FolderFileEntity folderFileEntity = divFolderFileEntities.get(i);
                        int index = i * 9;
                        statement.bindLong(index + 1, folderFileEntity.getParentFolderFileId());
                        statement.bindLong(index + 2, folderFileEntity.getFolderFileKind());
                        statement.bindString(index + 3, folderFileEntity.getName());
                        if (folderFileEntity.getNamePinyinFull() == null) {
                            statement.bindNull(index + 4);
                        } else {
                            statement.bindString(index + 4, folderFileEntity.getNamePinyinFull());
                        }
                        if (folderFileEntity.getNamePinyinInitial() == null) {
                            statement.bindNull(index + 5);
                        } else {
                            statement.bindString(index + 5, folderFileEntity.getNamePinyinInitial());
                        }
                        statement.bindLong(index + 6, folderFileEntity.getModDate());
                        statement.bindLong(index + 7, folderFileEntity.getFileSize());
                        statement.bindString(index + 8, folderFileEntity.getPathWithoutMountPath());
                        statement.bindLong(index + 9, folderFileEntity.getDiffScanStatus());
                    }
                    MLogger.debug(log(LOG_KIND_PDB_CMG, "[FolderFileDao] insertAll executeInsert")
                        .i4(divFolderFileEntities.size()));
                    statement.executeInsert();
                }
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        MLogger.debug(log(LOG_KIND_PDB_CMG, "[FolderFileDao] insertAll end"));
    }

    /**
     * FolderFile情報削除.
     *
     * @param folderFileEntity FolderFile情報
     */
    void delete(@NonNull FolderFileEntity folderFileEntity) {
        mSqLiteDatabase.beginTransaction();

        String whereClause = "folder_file_id=?";
        String[] whereArgs = new String[]{
            String.valueOf(folderFileEntity.getFolderFileId())};
        try {
            mSqLiteDatabase.delete(MediaContentDatabase.TABLE_NAME_FOLDER_FILES, whereClause, whereArgs);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * FolderFile情報更新.
     *
     * @param folderFileEntities FolderFile情報リスト
     */
    void updateAll(@NonNull List<FolderFileEntity> folderFileEntities) {
        mSqLiteDatabase.beginTransaction();

        try {
            for (FolderFileEntity folderFileEntity : folderFileEntities) {
                ContentValues values = getFolderFileContentValues(folderFileEntity);
                String whereClause = "folder_file_id=?";
                String[] whereArgs = new String[]{
                    String.valueOf(folderFileEntity.getFolderFileId()),
                };

                mSqLiteDatabase.update(MediaContentDatabase.TABLE_NAME_FOLDER_FILES, values, whereClause, whereArgs);
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * マウントパス読み込み.
     *
     * @param folderFileId フォルダID
     * @return マウントパス
     */
    String loadPathWithoutMountPath(long folderFileId) {
        String sql = "SELECT path_without_mount_path FROM folder_files WHERE folder_file_id=? LIMIT 1";
        String[] selectionArgs = {String.valueOf(folderFileId)};
        String pathWithoutMountPath = null;
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            if (cursor.moveToNext()) {
                pathWithoutMountPath = cursor.getString(cursor.getColumnIndex("path_without_mount_path"));
            }
        }
        return pathWithoutMountPath;
    }

    /**
     * フォルダリスト読み込み.
     *
     * @param folderFileId フォルダID
     * @param offset       オフセット値
     * @param limit        リミット
     * @return フォルダリスト
     */
    List<FolderFileListItem> loadFolderFileListIn(long folderFileId, int offset, int limit) {
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[FolderFileDao][DEBUG] loadFolderFileListIn start.")
            .i4(offset).i4(limit));
        String sql = "SELECT folder_file_id, folder_file_kind, name, name_pinyin_full, name_pinyin_initial "
            + "FROM folder_files "
            + "WHERE parent_id = ? "
            + "ORDER BY folder_file_kind ASC, name_pinyin_full COLLATE LOCALIZED, name COLLATE LOCALIZED "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(folderFileId),
            String.valueOf(limit),
            String.valueOf(offset)};

        List<FolderFileListItem> folderFileListItems = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                FolderFileListItem storageVolumeEntity = getFolderFileListItem(cursor);
                folderFileListItems.add(storageVolumeEntity);
            }
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[FolderFileDao][DEBUG] loadFolderFileListIn end."));
        return folderFileListItems;
    }

    /**
     * フォルダ数取得.
     *
     * @param folderFileId フォルダID
     * @return フォルダ数
     */
    int countFolderFileNumIn(long folderFileId) {
        String sql = "SELECT COUNT(*) FROM folder_files WHERE parent_id=?";
        String[] selectionArgs = {String.valueOf(folderFileId)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            final int count;
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            } else {
                count = 0;
            }
            return count;
        }
    }

    /**
     * フォルダ有無確認.
     *
     * @param folderFileId フォルダID
     * @return フォルダ有無
     */
    boolean isFolder(long folderFileId) {
        String sql = "SELECT COUNT(*) FROM folder_files WHERE folder_file_kind=0 AND folder_file_id=?";
        String[] selectionArgs = {String.valueOf(folderFileId)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            if (cursor.moveToFirst()) {
                final int count = cursor.getInt(0);
                return count > 0;
            } else {
                return false;
            }
        }
    }

    /**
     * フォルダファイルIDの種別取得.
     *
     * @param folderFileId フォルダファイルID
     * @return フォルダファイル種別
     */
    @FolderFileKind
    int getFolderFileKind(long folderFileId) {
        String sql = "SELECT folder_file_id, folder_file_kind, name FROM folder_files WHERE folder_file_id=?";
        String[] selectionArgs = {String.valueOf(folderFileId)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            //final int count = cursor.getInt(0);
            if (cursor.moveToFirst()) {
                return cursor.getInt(cursor.getColumnIndex("folder_file_kind"));
            } else {
                return FolderFileKind.UNKNOWN;
            }
        }
    }

    /**
     * フォルダリストアイテム読み込み.
     *
     * @param folderFileId フォルダID
     * @param offset       オフセット値
     * @param limit        リミット
     * @return FolderFileListItemリスト
     */
    List<FolderFileListItem> loadAllFileListIn(long folderFileId, int offset, int limit) {

        String sql =
            "      WITH RECURSIVE r(folder_file_id, parent_id, name,  name_pinyin_initial, "
                + "                name_pinyin_full, folder_file_kind, level) AS "
                + "( "
                //   非再帰項 [引数に指定したIDを木構造の頂点に据える]
                + "  SELECT folder_file_id, parent_id, name, name_pinyin_initial, "
                + "         name_pinyin_full, folder_file_kind, 0 "
                + "  FROM folder_files  "
                + "  WHERE parent_id=? "
                + "  UNION ALL "

                //   再帰項 [ORDER BY 指定の順でwithテーブルを決定し、再帰的にテーブルにUNION ALLしていく。]
                + "  SELECT folder_files.folder_file_id, folder_files.parent_id, folder_files.name, "
                + "         folder_files.name_pinyin_initial, folder_files.name_pinyin_full, "
                + "         folder_files.folder_file_kind, r.level+1 "
                + "  FROM folder_files, r "
                + "  WHERE r.folder_file_id=folder_files .parent_id"
                + "  ORDER BY r.level+1 DESC, "
                + "           folder_files.folder_file_kind DESC, "
                + "           folder_files.name_pinyin_full COLLATE LOCALIZED, "
                + "           folder_files.name COLLATE LOCALIZED"
                + ") "

                // メインクエリ [深さ優先で作られた木構造のテーブルからファイルだけを取り出す]
                + "SELECT folder_file_id, folder_file_kind, name, name_pinyin_initial "
                + "FROM r "
                + "WHERE folder_file_kind=1 "
                + "LIMIT ? "
                + "OFFSET ?";

        String[] selectionArgs = {
            String.valueOf(folderFileId),
            String.valueOf(limit),
            String.valueOf(offset)};
        List<FolderFileListItem> folderFileListItems = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                FolderFileListItem storageVolumeEntity = getFolderFileListItem(cursor);
                folderFileListItems.add(storageVolumeEntity);
            }
        }

        return folderFileListItems;
    }

    /**
     * 全フォルダ数取得.
     *
     * @param folderFileId フォルダID
     * @return 全フォルダ数
     */
    int countAllFileNumIn(long folderFileId) {
        String sql = "WITH RECURSIVE r AS "
            + "( "
            + "    SELECT * FROM folder_files WHERE parent_id=?"
            + "    UNION ALL "
            + "    SELECT folder_files.* FROM folder_files, r WHERE folder_files.parent_id=r.folder_file_id "
            + ") "
            + "SELECT COUNT(*)"
            + "FROM r "
            + "WHERE folder_file_kind = 1";
        String[] selectionArgs = {String.valueOf(folderFileId)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            final int count;
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            } else {
                count = 0;
            }
            return count;
        }
    }

    int countAllFileNumIn() {
        String sql = "SELECT COUNT(*) FROM folder_files WHERE folder_file_kind = 1";
        String[] selectionArgs = {};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            final int count;
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            } else {
                count = 0;
            }
            return count;
        }
    }

    boolean hasRecord() {
        String sql = "SELECT COUNT(*) FROM folder_files";
        String[] selectionArgs = {};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            if (cursor.moveToFirst()) {
                final int count = cursor.getInt(0);
                return count > 0;
            } else {
                return false;
            }
        }
    }

    FolderFileEntity findFolderFileBy(String pathWithoutMountPath) {
        String sql = "SELECT * FROM folder_files WHERE path_without_mount_path=? LIMIT 1";
        String[] selectionArgs = {String.valueOf(pathWithoutMountPath)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            FolderFileEntity folderFileEntity = null;
            if (cursor.moveToNext()) {
                folderFileEntity = getFolderFileEntity(cursor);
            }
            return folderFileEntity;
        }
    }

    List<FolderFileEntity> findFolderFileBy(List<FolderFileContent> folderFileContents) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM folder_files WHERE path_without_mount_path IN (");
        for (int i = 0; i < folderFileContents.size(); ++i) {
            sql.append("?");
            if (i != folderFileContents.size() - 1) {
                sql.append(",");
            }
        }
        sql.append(")");

        String[] selectionArgs = new String[folderFileContents.size()];
        for (int i = 0; i < folderFileContents.size(); i++) {
            selectionArgs[i] = String.valueOf(folderFileContents.get(i).getPathWithoutMountPath());
        }

        List<FolderFileEntity> folderFileEntities = new ArrayList<>();

        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql.toString(), selectionArgs)) {
            while (cursor.moveToNext()) {
                folderFileEntities.add(getFolderFileEntity(cursor));
            }
        }
        return folderFileEntities;
    }

    List<FileListItem> loadFileListIn(int offset, int limit) {
        String sql = "SELECT folder_file_id, "
            + "path_without_mount_path, "
            + "diff_scan_status "
            + "FROM folder_files "
            + "WHERE folder_file_kind = 1 "
            + "LIMIT ? "
            + "OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(limit),
            String.valueOf(offset)};
        List<FileListItem> fileListItems = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                FolderFileListItem.Id id = new FolderFileListItem.Id(
                    cursor.getLong(cursor.getColumnIndex("folder_file_id")));
                String path = cursor.getString(cursor.getColumnIndex("path_without_mount_path"));
                int status = cursor.getInt(cursor.getColumnIndex("diff_scan_status"));

                FileListItem fileListItem = new FileListItem(
                    id,
                    path,
                    status
                );
                fileListItems.add(fileListItem);
            }
        }
        return fileListItems;
    }

    /**
     * 差分スキャン状態が「新規」「更新」のファイル件数を返却.
     *
     * @return ファイル件数
     */
    int countFileNumForMetaDataScan() {
        String sql = "SELECT COUNT(*) FROM folder_files "
            + "WHERE folder_file_kind = 1 AND (diff_scan_status=1 OR diff_scan_status=2)";
        String[] selectionArgs = {};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            final int count;
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            } else {
                count = 0;
            }
            return count;
        }
    }

    /**
     * 差分スキャン状態が「新規」「更新」の情報を返却.
     *
     * @param offset 取得開始位置.0オリジン
     * @param limit  取得件数
     * @return FileListItemリスト
     */
    List<FileListItem> loadFileListForMetaDataScan(int offset, int limit) {
        String sql = "SELECT folder_file_id, "
            + "path_without_mount_path, diff_scan_status "
            + "FROM folder_files "
            + "WHERE folder_file_kind = 1 AND (diff_scan_status=1 OR diff_scan_status=2)"
            + "LIMIT ? "
            + "OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(limit),
            String.valueOf(offset)};
        List<FileListItem> fileListItems = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                FolderFileListItem.Id id = new FolderFileListItem.Id(
                    cursor.getLong(cursor.getColumnIndex("folder_file_id")));
                String path = cursor.getString(cursor.getColumnIndex("path_without_mount_path"));
                int status = cursor.getInt(cursor.getColumnIndex("diff_scan_status"));

                FileListItem fileListItem = new FileListItem(
                    id,
                    path,
                    status
                );
                fileListItems.add(fileListItem);
            }
        }
        return fileListItems;
    }

    void deleteFolderFileBy(@DiffScanStatus int scanStatus) {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement =
                     mSqLiteDatabase.compileStatement("DELETE FROM folder_files WHERE diff_scan_status =?")) {
                statement.bindString(1, String.valueOf(scanStatus));
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    void updateDiffScanStatus(@DiffScanStatus int scanStatus) {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement =
                     mSqLiteDatabase.compileStatement("UPDATE folder_files SET diff_scan_status=?")) {
                statement.bindString(1, String.valueOf(scanStatus));
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * 指定した差分スキャン状態に更新.
     *
     * @param folderFileId FolderFile ID
     * @param scanStatus   差分スキャン状態
     */
    void updateDiffScanStatusBy(long folderFileId, @DiffScanStatus int scanStatus) {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement = mSqLiteDatabase.compileStatement(
                "UPDATE folder_files SET diff_scan_status=? WHERE folder_file_id=?")) {
                statement.bindString(1, String.valueOf(scanStatus));
                statement.bindString(2, String.valueOf(folderFileId));
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * FolderFileリストの中から、offsetを開始点としたlimit件数分だけ返却する.
     *
     * @param offset 取得開始位置.0オリジン
     * @param limit  取得件数
     * @return FolderFileEntityリスト
     */
    List<FolderFileEntity> loadFolderFileEntity(int offset, int limit) {
        String sql = "SELECT * FROM folder_files WHERE folder_file_kind = 1 LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(limit),
            String.valueOf(offset)};

        List<FolderFileEntity> folderFileEntities = new ArrayList<>();

        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                folderFileEntities.add(getFolderFileEntity(cursor));
            }
        }
        return folderFileEntities;
    }

    private FolderFileListItem getFolderFileListItem(Cursor cursor) {
        // PINYIN(FULL)は表示には使用しないため、取得していない
        FolderFileListItem.Id id = new FolderFileListItem.Id(cursor.getLong(cursor.getColumnIndex("folder_file_id")));
        @FolderFileKind int folderFileKind = cursor.getInt(cursor.getColumnIndex("folder_file_kind"));
        String title = cursor.getString(cursor.getColumnIndex("name"));
        String titlePinyinInitial = cursor.getString(cursor.getColumnIndex("name_pinyin_initial"));

        return new FolderFileListItem(id, title, titlePinyinInitial, folderFileKind);
    }

    private FolderFileEntity getFolderFileEntity(Cursor cursor) {
        FolderFileEntity folderFileEntity;
        long folderFileId = cursor.getLong(cursor.getColumnIndex("folder_file_id"));
        Long parentFolderFileId = cursor.getLong(cursor.getColumnIndex("parent_id"));
        @FolderFileKind int folderFileKind = cursor.getInt(cursor.getColumnIndex("folder_file_kind"));
        String name = cursor.getString(cursor.getColumnIndex("name"));
        String namePinyinFull = cursor.getString(cursor.getColumnIndex("name_pinyin_full"));
        String namePinyinInitial = cursor.getString(cursor.getColumnIndex("name_pinyin_initial"));
        long modDate = cursor.getLong(cursor.getColumnIndex("mod_date"));
        long fileSize = cursor.getLong(cursor.getColumnIndex("size"));
        String path = cursor.getString(cursor.getColumnIndex("path_without_mount_path"));
        int status = cursor.getInt(cursor.getColumnIndex("diff_scan_status"));

        folderFileEntity = new FolderFileEntity(
            parentFolderFileId, folderFileKind,
            name, namePinyinFull, namePinyinInitial,
            modDate, fileSize, path, status);
        folderFileEntity.setFolderFileId((int) folderFileId);
        return folderFileEntity;
    }

    private ContentValues getFolderFileContentValues(@NonNull FolderFileEntity folderFileEntity) {
        ContentValues values = new ContentValues();
        values.put("parent_id", folderFileEntity.getParentFolderFileId());
        values.put("folder_file_kind", folderFileEntity.getFolderFileKind());
        values.put("name", folderFileEntity.getName());
        values.put("name_pinyin_full", folderFileEntity.getNamePinyinFull());
        values.put("name_pinyin_initial", folderFileEntity.getNamePinyinInitial());
        values.put("mod_date", folderFileEntity.getModDate());
        values.put("size", folderFileEntity.getFileSize());
        values.put("path_without_mount_path", folderFileEntity.getPathWithoutMountPath());
        values.put("diff_scan_status", folderFileEntity.getDiffScanStatus());
        return values;
    }

    static class ListUtils {
        /**
         * リストを指定されたサイズで分割する.
         *
         * @param list 分割対象のリスト
         * @param size 分割後のリストサイズ
         * @param <T>  任意
         * @return 分割したリスト
         */
        static <T> List<List<T>> partition(List<T> list, int size) {
            List<List<T>> ret = new ArrayList<>();
            if (size < 1) {
                return ret;
            }
            for (int fromIndex = 0; fromIndex < list.size(); fromIndex += size) {
                int toIndex = Math.min(fromIndex + size, list.size());
                ret.add(list.subList(fromIndex, toIndex));
            }
            return ret;
        }
    }
}
