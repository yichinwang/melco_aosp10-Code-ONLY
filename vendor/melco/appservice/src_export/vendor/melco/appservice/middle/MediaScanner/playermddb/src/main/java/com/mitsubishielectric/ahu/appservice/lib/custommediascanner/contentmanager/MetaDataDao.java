/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class MetaDataDao {
    private static final int ITEM_NUM_PER_SELECTION = 999;

    @NonNull
    private SQLiteDatabase mSqLiteDatabase;

    MetaDataDao(@NonNull SQLiteDatabase database) {
        this.mSqLiteDatabase = database;
    }

    /**
     * TrackEntity挿入.
     *
     * @param trackEntity TrackEntity
     */
    long insert(@NonNull MetaDataTrackEntity trackEntity) {
        mSqLiteDatabase.beginTransaction();

        ContentValues values = getMetaDataTrackContentValues(trackEntity);
        long id;
        try {
            id = mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_METADATA_TRACK, null, values);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        return id;
    }

    /**
     * AlbumEntity挿入.
     *
     * @param albumEntity AlbumEntity
     */
    long insert(@NonNull MetaDataAlbumEntity albumEntity) {
        mSqLiteDatabase.beginTransaction();

        ContentValues values = getMetaDataAlbumContentValues(albumEntity);
        long id;
        try {
            id = mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_METADATA_ALBUM, null, values);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }

        return id;
    }

    /**
     * ArtistEntity挿入.
     *
     * @param artistEntity ArtistEntity
     */
    long insert(@NonNull MetaDataArtistEntity artistEntity) {
        mSqLiteDatabase.beginTransaction();

        ContentValues values = getMetaDataArtistContentValues(artistEntity);
        long id;
        try {
            id = mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_METADATA_ARTIST, null, values);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        return id;
    }

    /**
     * GenreEntity挿入.
     *
     * @param genreEntity GenreEntity
     */
    long insert(@NonNull MetaDataGenreEntity genreEntity) {
        mSqLiteDatabase.beginTransaction();

        ContentValues values = getMetaDataGenreContentValues(genreEntity);
        long id;
        try {
            id = mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_METADATA_GENRE, null, values);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        return id;
    }

    /**
     * ArtistList挿入.
     *
     * @param artistEntities ArtistEntityリスト
     */
    List<Long> insertArtists(@NonNull List<MetaDataArtistEntity> artistEntities) {
        mSqLiteDatabase.beginTransaction();

        List<Long> ids = new ArrayList<>();
        try {
            for (MetaDataArtistEntity artistEntity : artistEntities) {
                ContentValues values = getMetaDataArtistContentValues(artistEntity);

                long id = mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_METADATA_ARTIST, null, values);
                ids.add(id);
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        return ids;
    }

    /**
     * AlbumList挿入.
     *
     * @param albumEntities AlbumEntityリスト
     */
    List<Long> insertAlbums(@NonNull List<MetaDataAlbumEntity> albumEntities) {
        mSqLiteDatabase.beginTransaction();

        List<Long> ids = new ArrayList<>();
        try {
            for (MetaDataAlbumEntity albumEntity : albumEntities) {
                ContentValues values = getMetaDataAlbumContentValues(albumEntity);

                long id = mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_METADATA_ALBUM, null, values);
                ids.add(id);
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        return ids;
    }

    /**
     * GenreList挿入.
     *
     * @param genreEntities GenreEntityリスト
     */
    List<Long> insertGenres(@NonNull List<MetaDataGenreEntity> genreEntities) {
        mSqLiteDatabase.beginTransaction();

        List<Long> ids = new ArrayList<>();
        try {
            for (MetaDataGenreEntity genreEntity : genreEntities) {
                ContentValues values = getMetaDataGenreContentValues(genreEntity);

                long id = mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_METADATA_GENRE, null, values);
                ids.add(id);
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
        return ids;
    }

    /**
     * TrackList挿入.
     *
     * @param trackEntities TrackEntityリスト
     */
    void insertTracks(@NonNull List<MetaDataTrackEntity> trackEntities) {

        // 高速化のため、一つのクエリで最大80(※)件まとめて挿入する。 MetaDataScanner::NUMBER_OF_REGISTER_PER_DB の値
        //
        // ※: SQLiteは、1つのクエリ内でバインドするパラメータ数を999個以下にする必要がある。
        // 　　80(件) × 10(項目) = 800 で大丈夫
        try {
            mSqLiteDatabase.beginTransaction();

            final StringBuilder sql = new StringBuilder(
                "INSERT INTO "
                    + MediaContentDatabase.TABLE_NAME_METADATA_TRACK
                    + "( track_name, track_name_pinyin_full, track_name_pinyin_initial, track_number, album_id"
                    + ", artist_id, genre_id, track_artist_name, album_artist_name, folder_file_id) "
                    + "VALUES (?,?,?,?,?,?,?,?,?,?)");
            for (int i = 0; i < trackEntities.size() - 1; i++) {
                sql.append(", (?,?,?,?,?,?,?,?,?,?)");
            }

            try (final SQLiteStatement statement = mSqLiteDatabase.compileStatement(sql.toString())) {
                int index = 1;
                for (MetaDataTrackEntity trackEntity : trackEntities) {
                    statement.bindString(index++, trackEntity.getName());
                    if (trackEntity.getTrackNamePinyinFull() == null) {
                        statement.bindNull(index++);
                    } else {
                        statement.bindString(index++, trackEntity.getTrackNamePinyinFull());
                    }
                    if (trackEntity.getTrackNamePinyinInitial() == null) {
                        statement.bindNull(index++);
                    } else {
                        statement.bindString(index++, trackEntity.getTrackNamePinyinInitial());
                    }
                    statement.bindLong(index++, trackEntity.getTrackNumber());
                    statement.bindLong(index++, trackEntity.getAlbumId());
                    statement.bindLong(index++, trackEntity.getArtistId());
                    statement.bindLong(index++, trackEntity.getGenreId());
                    statement.bindString(index++, trackEntity.getTrackArtistName());
                    statement.bindString(index++, trackEntity.getAlbumArtistName());
                    statement.bindLong(index++, trackEntity.getFolderFileId());
                }
                statement.executeInsert();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * PlaylistEntity挿入.
     * ID重複した場合は上書きする.
     *
     * @param metaDataPlaylistEntities Playlist Entities
     */
    void insertPlaylist(MetaDataPlaylistEntity metaDataPlaylistEntities) {
        mSqLiteDatabase.beginTransaction();

        ContentValues values = getMetaDataPlaylistContentValues(metaDataPlaylistEntities);
        try {
            mSqLiteDatabase.insertOrThrow(MediaContentDatabase.TABLE_NAME_METADATA_PLAYLIST, null, values);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * カバーアート情報を更新.
     *
     * @param albumId      AlbumID
     * @param folderFileId FolderFile ID
     * @param path         カバーアートパス
     */
    void updateAlbumCoverArt(long albumId, long folderFileId, String path) {
        mSqLiteDatabase.beginTransaction();

        String whereClause = "album_id=?";
        String[] whereArgs = new String[]{
            String.valueOf(albumId)};
        ContentValues values = new ContentValues();
        values.put("cover_art_path", path);
        values.put("folder_file_id", folderFileId);
        try {
            mSqLiteDatabase.update(MediaContentDatabase.TABLE_NAME_METADATA_ALBUM, values, whereClause, whereArgs);
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * Track削除.
     *
     * @param trackEntity TrackEntity
     */
    void delete(@NonNull MetaDataTrackEntity trackEntity) {
        mSqLiteDatabase.beginTransaction();

        String whereClause = "track_id=?";
        String[] whereArgs = new String[]{
            String.valueOf(trackEntity.getTrackId())};
        try {
            mSqLiteDatabase.delete(MediaContentDatabase.TABLE_NAME_METADATA_TRACK, whereClause, whereArgs);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * Album削除.
     *
     * @param albumEntity AlbumEntity
     */
    void delete(@NonNull MetaDataAlbumEntity albumEntity) {
        mSqLiteDatabase.beginTransaction();

        String whereClause = "album_id=?";
        String[] whereArgs = new String[]{
            String.valueOf(albumEntity.getAlbumId())};
        try {
            mSqLiteDatabase.delete(MediaContentDatabase.TABLE_NAME_METADATA_ALBUM, whereClause, whereArgs);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * Artist削除.
     *
     * @param artistEntity ArtistEntity
     */
    void delete(@NonNull MetaDataArtistEntity artistEntity) {
        mSqLiteDatabase.beginTransaction();

        String whereClause = "artist_id=?";
        String[] whereArgs = new String[]{
            String.valueOf(artistEntity.getArtistId())};
        try {
            mSqLiteDatabase.delete(MediaContentDatabase.TABLE_NAME_METADATA_ARTIST, whereClause, whereArgs);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * ジャンル削除.
     *
     * @param genreEntity GenreEntity
     */
    void delete(@NonNull MetaDataGenreEntity genreEntity) {
        mSqLiteDatabase.beginTransaction();

        String whereClause = "genre_id=?";
        String[] whereArgs = new String[]{
            String.valueOf(genreEntity.getGenreId())};
        try {
            mSqLiteDatabase.delete(MediaContentDatabase.TABLE_NAME_METADATA_GENRE, whereClause, whereArgs);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * 指定したアーティスト名のアーティストIDを取得.
     *
     * @param name 指定ArtistName
     * @return ArtistID
     */
    int findArtistIdByName(String name) {
        String sql = "SELECT artist_id FROM metadata_artist WHERE first_article||artist_name = ? LIMIT 1";
        String[] selectionArgs = {String.valueOf(name)};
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
     * 指定したジャンル名のジャンルIDを取得.
     *
     * @param name 指定GenreName
     * @return GenreID
     */
    int findGenreIdByName(String name) {
        String sql = "SELECT genre_id FROM metadata_genre WHERE genre_name = ? LIMIT 1";
        String[] selectionArgs = {String.valueOf(name)};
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
     * 指定したアルバム名のアルバムID取得.
     *
     * @param artistId 指定ArtistID
     * @param name     指定AlbumName
     * @return AlbumID
     */
    int findAlbumIdByName(int artistId, String name) {
        String sql = "SELECT album_id FROM metadata_track as TR "
            + "WHERE artist_id = ? "
            + "and EXISTS ( SELECT * FROM metadata_album as AL WHERE album_name = ? and TR.album_id = AL.album_id )"
            + " LIMIT 1 ";
        String[] selectionArgs = {
            String.valueOf(artistId),
            String.valueOf(name)};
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
     * 全Album数を返却する.
     *
     * @return 全Album数
     */
    int countAlbumNumAll() {
        String sql = "SELECT COUNT(*) FROM metadata_album";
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
     * 全Artist数を返却する.
     *
     * @return 全Artist数
     */
    int countArtistNumAll() {
        String sql = "SELECT COUNT(*) FROM metadata_artist";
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
     * 全Genre数を返却する.
     *
     * @return 全Genre数
     */
    int countGenreNumAll() {
        String sql = "SELECT COUNT(*) FROM metadata_genre";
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
     * 全Playlist数を返却する.
     *
     * @return 全Playlist数
     */
    int countPlaylistNumAll() {
        String sql = "SELECT COUNT(*) FROM metadata_playlist";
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
     * 全Track数を返却する.
     *
     * @return 全Track数
     */
    int countTrackNumAll() {
        String sql = "SELECT COUNT(*) FROM metadata_track";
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
     * 指定Artist配下の全Album数を返却する.
     *
     * @param artistId 指定Artist ID
     * @return 指定Artistの全Album数
     */
    int countAlbumNumInArtist(long artistId) {
        String sql = "SELECT count(*) "
            + "FROM metadata_album "
            + "WHERE album_id IN (SELECT album_id FROM metadata_track WHERE artist_id=?)";
        String[] selectionArgs = {String.valueOf(artistId)};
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
     * 指定Album配下の全Track数取得.
     *
     * @param albumId 指定Album ID
     * @return 指定Album配下の全Track数
     */
    int countTrackNumInAlbum(long albumId) {
        String sql = "SELECT count(*) "
            + "FROM metadata_track "
            + "WHERE album_id=?";
        String[] selectionArgs = {String.valueOf(albumId)};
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
     * 指定Artist配下の全Track数取得.
     *
     * @param artistId 指定Artist ID
     * @return 指定Artist配下の全Track数
     */
    int countTrackNumInArtist(long artistId) {
        String sql = "SELECT count(*) "
            + "FROM metadata_track "
            + "WHERE artist_id=?";
        String[] selectionArgs = {String.valueOf(artistId)};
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
     * 指定Genre配下の全Track数取得.
     *
     * @param genreId 指定Genre ID
     * @return 指定Genre配下の全Track数
     */
    int countTrackNumInGenre(long genreId) {
        String sql = "SELECT count(*) "
            + "FROM metadata_track "
            + "WHERE genre_id=?";
        String[] selectionArgs = {String.valueOf(genreId)};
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
     * 指定Artist(第一階層)配下の指定Album(第二階層)配下の全Track数取得.
     *
     * @param artistId 第一階層の指定Artist ID
     * @param albumId  第二階層の指定Album ID
     * @return 指定Artist(第一階層)配下の指定Album(第二階層)配下の全Track数
     */
    int countTrackNumInAlbumInArtist(long artistId, long albumId) {
        String sql = "SELECT count(*) "
            + "FROM metadata_track "
            + "WHERE artist_id=? AND album_id=?";
        String[] selectionArgs = {
            String.valueOf(artistId),
            String.valueOf(albumId)};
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
     * 全Albumを返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @return Albumリスト
     */
    @NonNull
    List<MetaDataAlbumEntity> loadAlbumsAllNoLimit() {
        String sql = "SELECT * "
            + "FROM metadata_album "
            + "ORDER BY case when album_name = '' then '1' else '0' end"
            + ", album_name_pinyin_full COLLATE LOCALIZED"
            + ", album_name COLLATE LOCALIZED ";
        String[] selectionArgs = {};
        List<MetaDataAlbumEntity> metaDataAlbumEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataAlbumEntity entity = getMetaDataAlbumEntity(cursor);
                metaDataAlbumEntity.add(entity);
            }
        }

        return metaDataAlbumEntity;
    }

    /**
     * 全Albumの中から、offsetを開始点としたlimit件数分だけ返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param offset 取得開始位置.0オリジン
     * @param limit  取得件数
     * @return Albumリスト
     */
    List<MetaDataAlbumEntity> loadAlbumsAll(int offset, int limit) {
        String sql = "SELECT * "
            + "FROM metadata_album "
            + "ORDER BY case when album_name = '' then '1' else '0' end"
            + ", album_name_pinyin_full COLLATE LOCALIZED"
            + ", album_name COLLATE LOCALIZED "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataAlbumEntity> metaDataAlbumEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataAlbumEntity entity = getMetaDataAlbumEntity(cursor);
                metaDataAlbumEntity.add(entity);
            }
        }

        return metaDataAlbumEntity;
    }

    /**
     * 全Artistを返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @return Artistリスト
     */
    @NonNull
    List<MetaDataArtistEntity> loadArtistsAllNoLimit() {
        String sql = "SELECT * "
            + "FROM metadata_artist "
            + "ORDER BY case when artist_name = '' then '1' else '0' end"
            + ", artist_name_pinyin_full COLLATE LOCALIZED"
            + ", artist_name COLLATE LOCALIZED ";
        String[] selectionArgs = {};
        List<MetaDataArtistEntity> metaDataArtistEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataArtistEntity entity = getMetaDataArtistEntity(cursor);
                metaDataArtistEntity.add(entity);
            }
        }
        return metaDataArtistEntity;
    }

    /**
     * 全Artistの中から、offsetを開始点としたlimit件数分だけ返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param offset 取得開始位置.0オリジン
     * @param limit  取得件数
     * @return Artistリスト
     */
    List<MetaDataArtistEntity> loadArtistsAll(int offset, int limit) {
        String sql = "SELECT * "
            + "FROM metadata_artist "
            + "ORDER BY case when artist_name = '' then '1' else '0' end"
            + ", artist_name_pinyin_full COLLATE LOCALIZED"
            + ", artist_name COLLATE LOCALIZED "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataArtistEntity> metaDataArtistEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataArtistEntity entity = getMetaDataArtistEntity(cursor);
                metaDataArtistEntity.add(entity);
            }
        }

        return metaDataArtistEntity;
    }

    /**
     * 全Genreを返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @return Genreリスト
     */
    List<MetaDataGenreEntity> loadGenresAllNoLimit() {
        String sql = "SELECT * "
            + "FROM metadata_genre "
            + "ORDER BY case when genre_name = '' then '1' else '0' end"
            + ", genre_name_pinyin_full COLLATE LOCALIZED "
            + ", genre_name COLLATE LOCALIZED ";

        String[] selectionArgs = {};
        List<MetaDataGenreEntity> metaDataGenreEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataGenreEntity entity = getMetaDataGenreEntity(cursor);
                metaDataGenreEntity.add(entity);
            }
        }

        return metaDataGenreEntity;
    }

    /**
     * 全Genreの中から、offsetを開始点としたlimit件数分だけ返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param offset 取得開始位置.0オリジン
     * @param limit  取得件数
     * @return Genreリスト
     */
    List<MetaDataGenreEntity> loadGenresAll(int offset, int limit) {
        String sql = "SELECT * "
            + "FROM metadata_genre "
            + "ORDER BY case when genre_name = '' then '1' else '0' end"
            + ", genre_name_pinyin_full COLLATE LOCALIZED"
            + ", genre_name COLLATE LOCALIZED "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataGenreEntity> metaDataGenreEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataGenreEntity entity = getMetaDataGenreEntity(cursor);
                metaDataGenreEntity.add(entity);
            }
        }

        return metaDataGenreEntity;
    }

    /**
     * 全Playlistを返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @return Playlistリスト
     */
    @NonNull
    List<MetaDataPlaylistEntity> loadPlaylistsAllNoLimit() {
        String sql = "SELECT * "
            + "FROM metadata_playlist "
            + "ORDER BY case when playlist_name = '' then '1' else '0' end"
            + ", playlist_name_pinyin_full COLLATE LOCALIZED"
            + ", playlist_name COLLATE LOCALIZED ";
        String[] selectionArgs = {};
        List<MetaDataPlaylistEntity> metaDataPlaylistEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataPlaylistEntity entity = getMetaDataPlaylistEntity(cursor);
                metaDataPlaylistEntity.add(entity);
            }
        }
        return metaDataPlaylistEntity;
    }

    /**
     * 全Playlistの中から、offsetを開始点としたlimit件数分だけ返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param offset 取得開始位置.0オリジン
     * @param limit  取得件数
     * @return Playlistリスト
     */
    List<MetaDataPlaylistEntity> loadPlaylistsAll(int offset, int limit) {
        String sql = "SELECT * "
            + "FROM metadata_playlist "
            + "ORDER BY case when playlist_name = '' then '1' else '0' end"
            + ", playlist_name_pinyin_full COLLATE LOCALIZED"
            + ", playlist_name COLLATE LOCALIZED "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataPlaylistEntity> metaDataPlaylistEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataPlaylistEntity entity = getMetaDataPlaylistEntity(cursor);
                metaDataPlaylistEntity.add(entity);
            }
        }
        return metaDataPlaylistEntity;
    }

    /**
     * 全Trackを返却する.
     * 返却するリストはタイトル名称順でソートされている.
     *
     * @return Trackリスト
     */
    @NonNull
    List<MetaDataTrackEntity> loadTracksAllNoLimit() {
        String sql = "SELECT * "
            + "FROM metadata_track "
            + "ORDER BY track_name_pinyin_full COLLATE LOCALIZED, track_name COLLATE LOCALIZED ";
        String[] selectionArgs = {};
        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 全Trackの中から、offsetを開始点としたlimit件数分だけ返却する.
     * 返却するリストはタイトル名称順でソートされている.
     *
     * @param offset 取得開始位置.0オリジン
     * @param limit  取得件数
     * @return Trackリスト
     */
    List<MetaDataTrackEntity> loadTracksAll(int offset, int limit) {
        String sql = "SELECT * "
            + "FROM metadata_track "
            + "ORDER BY track_name_pinyin_full COLLATE LOCALIZED, track_name COLLATE LOCALIZED "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }


    /**
     * 指定Artist配下の全Albumを返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param artistId 指定Artist ID
     * @return Albumリスト
     */
    @NonNull
    List<MetaDataAlbumEntity> loadAlbumsInArtistNoLimit(long artistId) {
        String sql = "SELECT * "
            + "FROM metadata_album "
            + "WHERE album_id IN (SELECT album_id FROM metadata_track WHERE artist_id=?) "
            + "ORDER BY case when album_name = '' then '1' else '0' end"
            + ", album_name_pinyin_full COLLATE LOCALIZED"
            + ", album_name COLLATE LOCALIZED ";
        String[] selectionArgs = {
            String.valueOf(artistId)};
        List<MetaDataAlbumEntity> metaDataAlbumEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataAlbumEntity entity = getMetaDataAlbumEntity(cursor);
                metaDataAlbumEntity.add(entity);
            }
        }

        return metaDataAlbumEntity;
    }

    /**
     * 指定Artist配下の全Albumの中から、offsetを開始点としたlimit件数分だけ返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param artistId 指定Artist ID
     * @param offset   取得開始位置.0オリジン
     * @param limit    取得件数
     * @return Albumリスト
     */
    List<MetaDataAlbumEntity> loadAlbumsInArtist(long artistId, int offset, int limit) {
        String sql = "SELECT * "
            + "FROM metadata_album "
            + "WHERE album_id IN (SELECT album_id FROM metadata_track WHERE artist_id=?) "
            + "ORDER BY case when album_name = '' then '1' else '0' end"
            + ", album_name_pinyin_full COLLATE LOCALIZED"
            + ", album_name COLLATE LOCALIZED "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(artistId),
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataAlbumEntity> metaDataAlbumEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataAlbumEntity entity = getMetaDataAlbumEntity(cursor);
                metaDataAlbumEntity.add(entity);
            }
        }

        return metaDataAlbumEntity;
    }

    /**
     * 指定Album配下の全Trackを返却する.
     * 返却するリストはTrack Numberでソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param albumId 指定Album ID
     * @return Trackリスト
     */
    @NonNull
    List<MetaDataTrackEntity> loadTracksInAlbumNoLimit(long albumId) {
        String sql = "SELECT * "
            + "FROM metadata_track "
            + "WHERE album_id=? "
            + "ORDER BY case when track_number = 0 then '1' else '0' end"
            + ", track_number"
            + ", track_name_pinyin_full COLLATE LOCALIZED"
            + ", track_name COLLATE LOCALIZED"
            + ", track_id ";
        String[] selectionArgs = {
            String.valueOf(albumId)};
        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 指定Album配下の全Trackの中から、offsetを開始点としたlimit件数分だけ返却する.
     * 返却するリストはTrack Numberでソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param albumId 指定Album ID
     * @param offset  取得開始位置.0オリジン
     * @param limit   取得件数
     * @return Trackリスト
     */
    List<MetaDataTrackEntity> loadTracksInAlbum(long albumId, int offset, int limit) {
        String sql = "SELECT * "
            + "FROM metadata_track "
            + "WHERE album_id=? "
            + "ORDER BY case when track_number = 0 then '1' else '0' end"
            + ", track_number"
            + ", track_name_pinyin_full COLLATE LOCALIZED"
            + ", track_name COLLATE LOCALIZED"
            + ", track_id "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(albumId),
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 指定Artist配下の全Trackを返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param artistId 指定Artist ID
     * @return Trackリスト
     */
    @NonNull
    List<MetaDataTrackEntity> loadTracksInArtistNoLimit(long artistId) {
        String sql = "SELECT metadata_track.* "
            + "FROM metadata_track INNER JOIN metadata_album ON metadata_track.album_id = metadata_album.album_id "
            + "WHERE artist_id=? "
            + "ORDER BY case when album_name = '' then '1' else '0' end"
            + ", album_name_pinyin_full COLLATE LOCALIZED"
            + ", album_name COLLATE LOCALIZED "
            + ", case when track_number = 0 then '1' else '0' end"
            + ", track_number"
            + ", track_name_pinyin_full COLLATE LOCALIZED"
            + ", track_name COLLATE LOCALIZED"
            + ", track_id ";
        String[] selectionArgs = {
            String.valueOf(artistId)};
        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 指定Artist配下の全Trackの中から、offsetを開始点としたlimit件数分だけ返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param artistId 指定Artist ID
     * @param offset   取得開始位置.0オリジン
     * @param limit    取得件数
     * @return Trackリスト
     */
    List<MetaDataTrackEntity> loadTracksInArtist(long artistId, int offset, int limit) {
        String sql = "SELECT metadata_track.* "
            + "FROM metadata_track INNER JOIN metadata_album ON metadata_track.album_id = metadata_album.album_id "
            + "WHERE artist_id=? "
            + "ORDER BY case when album_name = '' then '1' else '0' end"
            + ", album_name_pinyin_full COLLATE LOCALIZED"
            + ", album_name COLLATE LOCALIZED "
            + ", case when track_number = 0 then '1' else '0' end"
            + ", track_number"
            + ", track_name_pinyin_full COLLATE LOCALIZED"
            + ", track_name COLLATE LOCALIZED"
            + ", track_id "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(artistId),
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 指定Genre配下の全Trackを返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param genreId 指定Genre ID
     * @return Trackリスト
     */
    @NonNull
    List<MetaDataTrackEntity> loadTracksInGenreNoLimit(long genreId) {
        String sql = "SELECT * "
            + "FROM metadata_track "
            + "WHERE genre_id=? "
            + "ORDER BY case when track_name = '' then '1' else '0' end"
            + ", track_name_pinyin_full COLLATE LOCALIZED"
            + ", track_name COLLATE LOCALIZED ";
        String[] selectionArgs = {
            String.valueOf(genreId)};
        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 指定Genre配下の全Trackの中から、offsetを開始点としたlimit件数分だけ返却する.
     * 返却するリストはタイトル名称順でソートされている.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param genreId 指定Genre ID
     * @param offset  取得開始位置.0オリジン
     * @param limit   取得件数
     * @return Trackリスト
     */
    List<MetaDataTrackEntity> loadTracksInGenre(long genreId, int offset, int limit) {
        String sql = "SELECT * "
            + "FROM metadata_track "
            + "WHERE genre_id=? "
            + "ORDER BY case when track_name = '' then '1' else '0' end"
            + ", track_name_pinyin_full COLLATE LOCALIZED"
            + ", track_name COLLATE LOCALIZED "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(genreId),
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 指定Playlistの全エントリのTrackIDを返却する.
     *
     * @param playlistId 指定Playlist ID
     * @return Track ID 一覧
     */
    byte[] loadTrackIdsInPlaylist(long playlistId) {
        String sql = "SELECT * "
            + "FROM metadata_playlist "
            + "WHERE playlist_id=?";
        String[] selectionArgs = {
            String.valueOf(playlistId)};

        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            byte[] tracks = new byte[0];
            if (cursor.moveToFirst()) {
                tracks = cursor.getBlob(cursor.getColumnIndex("track_ids"));
            }
            return tracks;
        }
    }

    /**
     * 指定Artist(第一階層)配下の指定Album(第二階層)配下の全Trackを返却する.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param artistId 指定Artist ID
     * @param albumId  指定Album ID
     * @return Trackリスト
     */
    @NonNull
    List<MetaDataTrackEntity> loadTracksInAlbumInArtistNoLimit(long artistId, long albumId) {
        String sql = "SELECT * "
            + "FROM metadata_track "
            + "WHERE artist_id=? AND album_id=? "
            + "ORDER BY case when track_number = 0 then '1' else '0' end"
            + ", track_number"
            + ", track_name_pinyin_full COLLATE LOCALIZED"
            + ", track_name COLLATE LOCALIZED"
            + ", track_id ";
        String[] selectionArgs = {
            String.valueOf(artistId),
            String.valueOf(albumId)};

        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 指定Artist(第一階層)配下の指定Album(第二階層)配下の全Trackの中から、offsetを開始点としたlimit件数分だけ返却する.
     * なお、空文字はリストの最後尾に位置する.
     *
     * @param artistId 指定Artist ID
     * @param albumId  指定Album ID
     * @param offset   取得開始位置.0オリジン
     * @param limit    取得件数
     * @return Trackリスト
     */
    List<MetaDataTrackEntity> loadTracksInAlbumInArtist(long artistId, long albumId, int offset, int limit) {
        String sql = "SELECT * "
            + "FROM metadata_track "
            + "WHERE artist_id=? AND album_id=? "
            + "ORDER BY case when track_number = 0 then '1' else '0' end"
            + ", track_number"
            + ", track_name_pinyin_full COLLATE LOCALIZED"
            + ", track_name COLLATE LOCALIZED"
            + ", track_id "
            + "LIMIT ? OFFSET ?";
        String[] selectionArgs = {
            String.valueOf(artistId),
            String.valueOf(albumId),
            String.valueOf(limit),
            String.valueOf(offset)};
        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * Playlistの全エントリのTrack IDから、TrackEntityを取得する.
     *
     * @param trackIds Playlistの全エントリのTrack ID
     * @return Playlistの全エントリに対応するTrackEntities
     */
    List<MetaDataTrackEntity> loadTrackAll(List<Long> trackIds) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM metadata_track WHERE track_id IN (");
        for (int i = 0; i < trackIds.size(); ++i) {
            sql.append("?");
            if (i != trackIds.size() - 1) {
                sql.append(",");
            }
        }
        sql.append(")");

        String[] selectionArgs = new String[trackIds.size()];
        for (int i = 0; i < trackIds.size(); i++) {
            selectionArgs[i] = String.valueOf(trackIds.get(i));
        }

        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql.toString(), selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 指定TrackのFile Path(マウントパス除く)を返却する.
     *
     * @param trackId Track ID
     * @return ile Path(マウントパス除く)
     */
    String loadFilePathWithoutMountPathByTrack(long trackId) {
        String sql = "SELECT path_without_mount_path "
            + "FROM folder_files "
            + "WHERE folder_file_id="
            + "(SELECT folder_file_id FROM metadata_track WHERE track_id=?)"
            + "LIMIT 1";
        String[] selectionArgs = {String.valueOf(trackId)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            final String path;
            if (cursor.moveToFirst()) {
                path = cursor.getString(0);
            } else {
                path = "";
            }
            return path;
        }
    }

    /**
     * File Path(マウントパス除く)に対応するTrackIdを返却する.
     *
     * @param filePathsWithoutMountPath File Path(マウントパス除く)のリスト
     * @return TrackEntityリスト
     */
    long loadTrackIdByFilePathsWithoutMountPath(String filePathsWithoutMountPath) {
        String sql = "SELECT track_id "
            + "FROM metadata_track "
            + "WHERE folder_file_id="
            + "    (SELECT folder_file_id"
            + "        FROM folder_files "
            + "        WHERE path_without_mount_path=? "
            + "        LIMIT 1) "
            + " LIMIT 1";
        String[] selectionArgs = {String.valueOf(filePathsWithoutMountPath)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            final long path;
            if (cursor.moveToFirst()) {
                path = cursor.getLong(0);
            } else {
                path = 0;
            }
            return path;
        }
    }

    /**
     * TrackList更新.
     *
     * @param trackEntities TrackEntitiesリスト
     */
    void updateTracks(List<MetaDataTrackEntity> trackEntities) {
        mSqLiteDatabase.beginTransaction();

        try {
            for (MetaDataTrackEntity trackEntity : trackEntities) {
                ContentValues values = getMetaDataTrackContentValues(trackEntity);

                String whereClause = "track_id=?";
                String[] whereArgs = new String[]{
                    String.valueOf(trackEntity.getTrackId()),
                };

                mSqLiteDatabase.update(MediaContentDatabase.TABLE_NAME_METADATA_TRACK, values, whereClause, whereArgs);
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }


    /**
     * TrackList更新.
     *
     * @param trackEntities TrackEntitiesリスト
     */
    void updateTracksByFolderFileId(List<MetaDataTrackEntity> trackEntities) {
        mSqLiteDatabase.beginTransaction();

        try {
            for (MetaDataTrackEntity trackEntity : trackEntities) {
                ContentValues values = getMetaDataTrackContentValues(trackEntity);

                String whereClause = "folder_file_id=?";
                String[] whereArgs = new String[]{
                    String.valueOf(trackEntity.getFolderFileId()),
                };

                mSqLiteDatabase.update(MediaContentDatabase.TABLE_NAME_METADATA_TRACK, values, whereClause, whereArgs);
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }

    }

    /**
     * PlayList更新.
     *
     * @param metaDataPlaylistEntity PlaylistEntitiesリスト
     */
    void updatePlaylist(MetaDataPlaylistEntity metaDataPlaylistEntity) {
        mSqLiteDatabase.beginTransaction();

        ContentValues values = getMetaDataPlaylistContentValues(metaDataPlaylistEntity);

        String whereClause = "playlist_file_id=?";
        String[] whereArgs = new String[]{
            String.valueOf(metaDataPlaylistEntity.getPlaylistId()),
        };

        try {
            mSqLiteDatabase.update(MediaContentDatabase.TABLE_NAME_METADATA_PLAYLIST, values, whereClause, whereArgs);

            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * Trackテーブルに存在しないArtistをArtistテーブルから削除.
     */
    void deleteUnusedArtistId() {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement = mSqLiteDatabase.compileStatement(
                "DELETE FROM metadata_artist WHERE NOT EXISTS "
                    + "(SELECT * FROM metadata_track "
                    + "WHERE metadata_artist.artist_id = metadata_track.artist_id)")) {
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * Trackテーブルに存在しないAlbumをAlbumテーブルから削除.
     */
    void deleteUnusedAlbumId() {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement = mSqLiteDatabase.compileStatement(
                "DELETE FROM metadata_album WHERE NOT EXISTS "
                    + "(SELECT * FROM metadata_track "
                    + "WHERE metadata_album.album_id = metadata_track.album_id)")) {
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * Trackテーブルに存在しないGenreをGenreテーブルから削除.
     */
    void deleteUnusedGenreId() {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement = mSqLiteDatabase.compileStatement(
                "DELETE FROM metadata_genre WHERE NOT EXISTS "
                    + "(SELECT * FROM metadata_track "
                    + "WHERE metadata_genre.genre_id = metadata_track.genre_id)")) {
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * 指定した差分Scan状態となっているFolderFileの情報をTrackテーブルから削除.
     *
     * @param scanStatus 差分スキャン状態
     */
    void deleteTracksBy(@DiffScanStatus int scanStatus) {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement = mSqLiteDatabase.compileStatement(
                "DELETE FROM metadata_track "
                    + "WHERE folder_file_id IN "
                    + "(SELECT folder_file_id FROM folder_files WHERE diff_scan_status = ?)")) {
                statement.bindString(1, String.valueOf(scanStatus));
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * 指定した差分Scan状態となっているPlaylistFileの情報をPlaylistテーブルから削除.
     *
     * @param scanStatus 差分スキャン状態
     */
    void deletePlaylistByStatus(@DiffScanStatus long scanStatus) {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement = mSqLiteDatabase.compileStatement(
                "DELETE FROM metadata_playlist "
                    + "WHERE playlist_file_id IN "
                    + "(SELECT playlist_file_id FROM playlist_files WHERE diff_scan_status = ?)")) {
                statement.bindString(1, String.valueOf(scanStatus));
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }


    /**
     * 指定したPlaylistIDの行を削除.
     *
     * @param playlistId Playlist ID
     */
    void deletePlaylistById(long playlistId) {
        mSqLiteDatabase.beginTransaction();
        try {
            try (SQLiteStatement statement = mSqLiteDatabase.compileStatement(
                "DELETE FROM metadata_playlist WHERE playlist_id=?")) {
                statement.bindString(1, String.valueOf(playlistId));
                statement.executeUpdateDelete();
            }
            mSqLiteDatabase.setTransactionSuccessful();
        } finally {
            mSqLiteDatabase.endTransaction();
        }
    }

    /**
     * カバーアートスキャン対象Album数を返却する.
     * カバーアートパスが未設定
     *
     * @return Album件数
     */
    int countAlbumNumForCoverArtScan() {
        String sql = "SELECT count(*) FROM metadata_album WHERE cover_art_path=''";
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
     * カバーアートスキャン対象Albumを返却する.
     * (カバーアートパスが未設定/カバーアート取得元のファイルが「更新」「削除」）
     *
     * @return Albumリスト
     */
    List<MetaDataAlbumEntity> loadAlbumsForCoverArtScan() {
        String sql = "SELECT * "
            + "FROM metadata_album "
            + "WHERE cover_art_path='' "
            + "OR folder_file_id="
            + "(SELECT folder_file_id FROM folder_files WHERE diff_scan_status = 2 OR diff_scan_status = 3) "
            + "OR NOT EXISTS"
            + "(SELECT * FROM folder_files WHERE metadata_album.folder_file_id=folder_files.folder_file_id)";
        String[] selectionArgs = {};
        List<MetaDataAlbumEntity> albumEntities = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataAlbumEntity entity = getMetaDataAlbumEntity(cursor);
                albumEntities.add(entity);
            }
        }
        return albumEntities;
    }

    /**
     * 指定したAlbumがAlbumテーブルに存在するか.
     *
     * @param albumId Album ID
     * @return 存在確認結果
     */
    boolean isAlbumExists(long albumId) {
        String sql = "SELECT EXISTS(SELECT * FROM metadata_album WHERE album_id = ?)";
        String[] selectionArgs = {String.valueOf(albumId)};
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
     * 指定したTrackがTrackテーブルに存在するか.
     *
     * @param trackId Track ID
     * @return 存在確認結果
     */
    boolean isTrackExists(long trackId) {
        String sql = "SELECT EXISTS(SELECT * FROM metadata_track WHERE track_id = ?)";
        String[] selectionArgs = {String.valueOf(trackId)};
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
     * 指定したFolderFile IDのTrack IDを取得.
     * 指定したFolderFileIDのTrackが存在しない場合は「0」を返却する
     *
     * @param folderFileId FolderFile ID
     * @return Track ID
     */
    long findTrackIdByFolderFileId(long folderFileId) {
        String sql = "SELECT track_id FROM metadata_track WHERE folder_file_id=? LIMIT 1";
        String[] selectionArgs = {String.valueOf(folderFileId)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            long trackId = 0;
            if (cursor.moveToNext()) {
                trackId = cursor.getLong(cursor.getColumnIndex("track_id"));
            }
            return trackId;
        }
    }

    /**
     * 指定したPlaylistFile IDのPlaylist IDを取得.
     * 指定したPlaylistFileIDのPlaylistが存在しない場合は「0」を返却する
     *
     * @param playlistFileId PlaylistFile ID
     * @return Playlist ID
     */
    long findPlaylistIdByPlaylistFileId(long playlistFileId) {
        String sql = "SELECT playlist_id FROM metadata_playlist WHERE playlist_file_id=? LIMIT 1";
        String[] selectionArgs = {String.valueOf(playlistFileId)};
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql, selectionArgs)) {
            long playlistId = 0;
            if (cursor.moveToNext()) {
                playlistId = cursor.getLong(cursor.getColumnIndex("playlist_id"));
            }
            return playlistId;
        }
    }


    /**
     * FolderFileIDに一致するTrackを返却する.
     *
     * @param folderFileEntities FolderFileEntityリスト
     * @return Trackリスト
     */
    List<MetaDataTrackEntity> loadTracksByFolderFileId(List<FolderFileEntity> folderFileEntities) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM metadata_track WHERE folder_file_id IN(");
        for (int i = 0; i < folderFileEntities.size(); ++i) {
            sql.append("?");
            if (i != folderFileEntities.size() - 1) {
                sql.append(",");
            }
        }
        sql.append(")");

        String[] selectionArgs = new String[folderFileEntities.size()];
        for (int i = 0; i < folderFileEntities.size(); i++) {
            selectionArgs[i] = String.valueOf(folderFileEntities.get(i).getFolderFileId());
        }

        List<MetaDataTrackEntity> metaDataTrackEntity = new ArrayList<>();
        try (Cursor cursor = mSqLiteDatabase.rawQuery(sql.toString(), selectionArgs)) {
            while (cursor.moveToNext()) {
                MetaDataTrackEntity entity = getMetaDataTrackEntity(cursor);
                metaDataTrackEntity.add(entity);
            }
        }
        return metaDataTrackEntity;
    }

    /**
     * 指定Playlist配下の全Track取得.
     *
     * @param playlistId PlaylistID
     * @param startIndex 開始位置(1オリジン)
     * @param itemNum    返却件数(0の場合は全件)
     * @return Track一覧
     */
    @NonNull
    List<MetaDataTrackEntity> loadTracksInPlaylist(final Long playlistId,
                                                   int startIndex,
                                                   int itemNum) {
        // 指定Playlistの全エントリのTrackID取得
        byte[] binaryTrackIds = loadTrackIdsInPlaylist(playlistId);
        List<Long> trackIds = ContentManagerUtility.toLongListFrom(binaryTrackIds);
        if (itemNum <= 0) {
            // 返却件数未指定時は、全件取得
            itemNum = trackIds.size();
        }

        if (trackIds.size() < startIndex) {
            MLogger.debug(log(LOG_KIND_PDB_CMG,
                "[MetaDataDao][DEBUG] loadTracksInPlaylist startIndex is out of index."));
            return Collections.emptyList();
        }
        List<Long> trackIdsSubList;
        if ((startIndex + itemNum) > trackIds.size()) {
            MLogger.debug(log(LOG_KIND_PDB_CMG,
                "[MetaDataDao][ERROR] loadTracksInPlaylist itemNum is out of index."));
            trackIdsSubList = trackIds.subList(startIndex - 1, trackIds.size());
        } else {
            trackIdsSubList = trackIds.subList(startIndex - 1, startIndex - 1 + itemNum);
        }

        // 指定Playlist配下の全Track取得
        int repeatNum = 0;
        List<MetaDataTrackEntity> trackEntities = new ArrayList<>();
        while (true) {
            // SQLiteの仕様により、WHERE IN 句の引数には999件までしか指定できない.
            // Playlistのエントリは最大1000件なので、一度に指定する事ができない.
            // そのため、以下の通り分割して取得することで対処する.
            if (((repeatNum + 1) * ITEM_NUM_PER_SELECTION) > trackIdsSubList.size()) {
                int insertNum = trackIdsSubList.size() - (repeatNum * ITEM_NUM_PER_SELECTION);
                if (0 == insertNum) {
                    break;
                }
                trackEntities.addAll(
                    loadTrackAll(
                        trackIdsSubList.subList(
                            repeatNum * ITEM_NUM_PER_SELECTION,
                            repeatNum * ITEM_NUM_PER_SELECTION + insertNum)));
                break;
            } else {
                trackEntities.addAll(
                    loadTrackAll(
                        trackIdsSubList.subList(
                            repeatNum * ITEM_NUM_PER_SELECTION,
                            repeatNum * ITEM_NUM_PER_SELECTION + ITEM_NUM_PER_SELECTION)));
                repeatNum++;
            }
        }

        // TrackID順にMetaDataTrackEntityを再構築
        List<MetaDataTrackEntity> newTrackEntities = new ArrayList<>();
        int offset = 0;
        for (Long trackIdsSub : trackIdsSubList) {
            for (MetaDataTrackEntity trackEntity : trackEntities) {
                if (trackEntity.getTrackId() == trackIdsSub) {
                    MetaDataTrackEntity newTrackEntity = new MetaDataTrackEntity(trackEntity);
                    // Index設定
                    newTrackEntity.setIndex(startIndex + offset);
                    newTrackEntities.add(newTrackEntity);
                    offset++;
                    break;
                }
            }
        }
        return newTrackEntities;
    }

    private MetaDataTrackEntity getMetaDataTrackEntity(Cursor cursor) {
        long trackId = cursor.getLong(cursor.getColumnIndex("track_id"));
        String trackName = cursor.getString(cursor.getColumnIndex("track_name"));
        String trackNamePinyinFull = cursor.getString(cursor.getColumnIndex("track_name_pinyin_full"));
        String trackNamePinyinInitial = cursor.getString(cursor.getColumnIndex("track_name_pinyin_initial"));
        int trackNumber = cursor.getInt(cursor.getColumnIndex("track_number"));
        long albumId = cursor.getLong(cursor.getColumnIndex("album_id"));
        long artistId2 = cursor.getLong(cursor.getColumnIndex("artist_id"));
        long genreId = cursor.getLong(cursor.getColumnIndex("genre_id"));
        String trackArtistName = cursor.getString(cursor.getColumnIndex("track_artist_name"));
        String albumArtistName = cursor.getString(cursor.getColumnIndex("album_artist_name"));
        long folderFileId = cursor.getLong(cursor.getColumnIndex("folder_file_id"));

        MetaDataTrackEntity entity = new MetaDataTrackEntity(
            trackName, trackNamePinyinFull, trackNamePinyinInitial, trackArtistName, albumArtistName,
            trackNumber, folderFileId);
        entity.setTrackId(trackId);
        entity.setAlbumId(albumId);
        entity.setArtistId(artistId2);
        entity.setGenreId(genreId);
        return entity;
    }

    private ContentValues getMetaDataTrackContentValues(MetaDataTrackEntity trackEntity) {
        ContentValues values = new ContentValues();
        values.put("track_name", trackEntity.getTrackName());
        values.put("track_name_pinyin_full", trackEntity.getTrackNamePinyinFull());
        values.put("track_name_pinyin_initial", trackEntity.getTrackNamePinyinInitial());
        values.put("track_number", trackEntity.getTrackNumber());
        values.put("album_id", trackEntity.getAlbumId());
        values.put("artist_id", trackEntity.getArtistId());
        values.put("genre_id", trackEntity.getGenreId());
        values.put("track_artist_name", trackEntity.getTrackArtistName());
        values.put("album_artist_name", trackEntity.getAlbumArtistName());
        values.put("folder_file_id", trackEntity.getFolderFileId());
        return values;
    }

    private MetaDataAlbumEntity getMetaDataAlbumEntity(Cursor cursor) {
        long albumId = cursor.getLong(cursor.getColumnIndex("album_id"));
        String albumName = cursor.getString(cursor.getColumnIndex("album_name"));
        String albumNamePinyinFull = cursor.getString(cursor.getColumnIndex("album_name_pinyin_full"));
        String albumNamePinyinInitial = cursor.getString(cursor.getColumnIndex("album_name_pinyin_initial"));
        String coverArtPath = cursor.getString(cursor.getColumnIndex("cover_art_path"));
        long folderFileId = cursor.getLong(cursor.getColumnIndex("folder_file_id"));

        MetaDataAlbumEntity entity = new MetaDataAlbumEntity(albumName, albumNamePinyinFull, albumNamePinyinInitial);
        entity.setAlbumId(albumId);
        entity.setCoverArtPath(coverArtPath);
        entity.setFolderFileId(folderFileId);
        return entity;
    }

    private ContentValues getMetaDataAlbumContentValues(@NonNull MetaDataAlbumEntity albumEntity) {
        ContentValues values = new ContentValues();
        values.put("album_name", albumEntity.getAlbumName());
        values.put("album_name_pinyin_full", albumEntity.getAlbumNamePinyinFull());
        values.put("album_name_pinyin_initial", albumEntity.getAlbumNamePinyinInitial());
        values.put("cover_art_path", albumEntity.getCoverArtPath());
        values.put("folder_file_id", albumEntity.getFolderFileId());
        return values;
    }

    private MetaDataArtistEntity getMetaDataArtistEntity(Cursor cursor) {
        long artistId = cursor.getLong(cursor.getColumnIndex("artist_id"));
        String artistName = cursor.getString(cursor.getColumnIndex("artist_name"));
        String artistNamePinyinFull = cursor.getString(cursor.getColumnIndex("artist_name_pinyin_full"));
        String artistNamePinyinInitial = cursor.getString(cursor.getColumnIndex("artist_name_pinyin_initial"));
        String firstArticle = cursor.getString(cursor.getColumnIndex("first_article"));

        MetaDataArtistEntity entity = new MetaDataArtistEntity(
            artistId, firstArticle,
            artistName, artistNamePinyinFull, artistNamePinyinInitial);
        return entity;
    }

    private ContentValues getMetaDataArtistContentValues(@NonNull MetaDataArtistEntity artistEntity) {
        ContentValues values = new ContentValues();
        values.put("artist_name", artistEntity.getArtistNameWithoutArticle());
        values.put("artist_name_pinyin_full", artistEntity.getArtistNamePinyinFullWithoutArticle());
        values.put("artist_name_pinyin_initial", artistEntity.getArtistNamePinyinInitialWithoutArticle());
        values.put("first_article", artistEntity.getFirstArticle());
        return values;
    }

    private MetaDataGenreEntity getMetaDataGenreEntity(Cursor cursor) {
        long genreId = cursor.getLong(cursor.getColumnIndex("genre_id"));
        String genreName = cursor.getString(cursor.getColumnIndex("genre_name"));
        String genreNamePinyinFull = cursor.getString(cursor.getColumnIndex("genre_name_pinyin_full"));
        String genreNamePinyinInitial = cursor.getString(cursor.getColumnIndex("genre_name_pinyin_initial"));

        MetaDataGenreEntity entity = new MetaDataGenreEntity(genreName, genreNamePinyinFull, genreNamePinyinInitial);
        entity.setGenreId(genreId);
        return entity;
    }

    private ContentValues getMetaDataGenreContentValues(MetaDataGenreEntity genreEntity) {
        ContentValues values = new ContentValues();
        values.put("genre_name", genreEntity.getGenreName());
        values.put("genre_name_pinyin_full", genreEntity.getGenreNamePinyinFull());
        values.put("genre_name_pinyin_initial", genreEntity.getGenreNamePinyinInitial());
        return values;
    }

    private MetaDataPlaylistEntity getMetaDataPlaylistEntity(Cursor cursor) {
        long playlistId = cursor.getLong(cursor.getColumnIndex("playlist_id"));
        String playlistName = cursor.getString(cursor.getColumnIndex("playlist_name"));
        String playlistNamePinyinFull = cursor.getString(cursor.getColumnIndex("playlist_name_pinyin_full"));
        String playlistNamePinyinInitial =
            cursor.getString(cursor.getColumnIndex("playlist_name_pinyin_initial"));
        byte[] trackIds = cursor.getBlob(cursor.getColumnIndex("track_ids"));

        MetaDataPlaylistEntity entity =
            new MetaDataPlaylistEntity(playlistName, playlistNamePinyinFull, playlistNamePinyinInitial);
        entity.setPlaylistId(playlistId);
        entity.setTrackIds(trackIds);
        return entity;
    }

    private ContentValues getMetaDataPlaylistContentValues(MetaDataPlaylistEntity metaDataPlaylistEntities) {
        ContentValues values = new ContentValues();
        values.put("playlist_name", metaDataPlaylistEntities.getPlaylistName());
        values.put("playlist_name_pinyin_full", metaDataPlaylistEntities.getPlaylistNamePinyinFull());
        values.put("playlist_name_pinyin_initial", metaDataPlaylistEntities.getPlaylistNamePinyinInitial());
        values.put("track_ids", metaDataPlaylistEntities.getTrackIds());
        values.put("playlist_file_id", metaDataPlaylistEntities.getPlaylistFileId());
        return values;
    }
}
