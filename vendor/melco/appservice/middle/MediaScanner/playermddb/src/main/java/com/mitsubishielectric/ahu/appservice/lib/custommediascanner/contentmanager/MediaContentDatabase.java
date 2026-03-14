/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

class MediaContentDatabase extends SQLiteOpenHelper {

    static final String TABLE_NAME_FOLDER_FILES = "folder_files";
    static final String TABLE_NAME_METADATA_ALBUM = "metadata_album";
    static final String TABLE_NAME_METADATA_ARTIST = "metadata_artist";
    static final String TABLE_NAME_METADATA_GENRE = "metadata_genre";
    static final String TABLE_NAME_METADATA_PLAYLIST = "metadata_playlist";
    static final String TABLE_NAME_METADATA_TRACK = "metadata_track";
    static final String TABLE_NAME_PLAYLIST_FILES = "playlist_files";

    private static final int DATABASE_VERSION = 1;

    @Nullable
    private MetaDataDao mMetaDataDao;

    @Nullable
    private FolderFileDao mFolderFileDao;

    @Nullable
    private PlaylistFileDao mPlaylistFileDao;

    @NonNull
    private Locale mLocale;

    public MediaContentDatabase(Context context, @NonNull Locale locale, String name) {
        super(context, name, null, DATABASE_VERSION);
        mLocale = locale;
    }

    @Override
    public void onOpen(SQLiteDatabase database) {
        // Journal ModeをWALに設定
        database.enableWriteAheadLogging();
        super.onOpen(database);
    }

    @Override
    // データベースが作成された時に実行される処理
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME_FOLDER_FILES
            + " (`folder_file_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
            + "`parent_id` INTEGER, "
            + "`folder_file_kind` INTEGER NOT NULL, "
            + "`name` TEXT, "
            + "`name_pinyin_full` TEXT, "
            + "`name_pinyin_initial` TEXT, "
            + "`mod_date` INTEGER NOT NULL, "
            + "`size` INTEGER NOT NULL, "
            + "`path_without_mount_path` TEXT, "
            + "`diff_scan_status` INTEGER NOT NULL)");

        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME_METADATA_ALBUM
            + " (`album_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
            + "`album_name` TEXT NOT NULL, "
            + "`album_name_pinyin_full` TEXT, "
            + "`album_name_pinyin_initial` TEXT, "
            + "`cover_art_path` TEXT NOT NULL, "
            + "`folder_file_id` INTEGER NOT NULL)");

        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME_METADATA_ARTIST
            + " (`artist_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
            + "`artist_name` TEXT NOT NULL, "
            + "`artist_name_pinyin_full` TEXT, "
            + "`artist_name_pinyin_initial` TEXT, "
            + "`first_article` TEXT NOT NULL)");

        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME_METADATA_GENRE
            + " (`genre_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
            + "`genre_name` TEXT NOT NULL,"
            + "`genre_name_pinyin_full` TEXT,"
            + "`genre_name_pinyin_initial` TEXT)");

        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME_METADATA_TRACK
            + " (`track_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
            + "`track_name` TEXT, "
            + "`track_name_pinyin_full` TEXT, "
            + "`track_name_pinyin_initial` TEXT, "
            + "`track_number` INTEGER, "
            + "`album_id` INTEGER NOT NULL, "
            + "`artist_id` INTEGER NOT NULL, "
            + "`genre_id` INTEGER NOT NULL, "
            + "`track_artist_name` TEXT, "
            + "`album_artist_name` TEXT, "
            + "`folder_file_id` INTEGER NOT NULL)");

        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME_METADATA_PLAYLIST
            + " (`playlist_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
            + "`playlist_name` TEXT, "
            + "`playlist_name_pinyin_full` TEXT, "
            + "`playlist_name_pinyin_initial` TEXT, "
            + "`track_ids` BLOB, "
            + "`playlist_file_id` INTEGER NOT NULL)");

        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME_PLAYLIST_FILES
            + " (`playlist_file_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
            + "`mod_date` INTEGER NOT NULL, "
            + "`path_without_mount_path` TEXT, "
            + "`diff_scan_status` INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setLocale(mLocale);
    }

    public void setLocale(Locale locale) {
        SQLiteDatabase database = this.getWritableDatabase();
        database.setLocale(locale);
    }

    /**
     * MetaDataDao取得.
     *
     * @return MetaDataDao
     */
    @Nullable MetaDataDao getMetaDataDao() {
        if (null != mMetaDataDao) {
            return mMetaDataDao;
        }
        SQLiteDatabase database = this.getWritableDatabase();
        if (null == database) {
            return null;
        }
        mMetaDataDao = new MetaDataDao(database);
        return mMetaDataDao;
    }

    /**
     * FolderFileDao取得.
     *
     * @return FolderFileDao
     */
    @Nullable FolderFileDao getFolderFileDao() {
        if (null != mFolderFileDao) {
            return mFolderFileDao;
        }
        SQLiteDatabase database = this.getWritableDatabase();
        if (null == database) {
            return null;
        }
        mFolderFileDao = new FolderFileDao(database);
        return mFolderFileDao;
    }

    /**
     * PlaylistFileDao取得.
     *
     * @return PlaylistFileDao
     */
    @Nullable PlaylistFileDao getPlaylistFileDao() {
        if (null != mPlaylistFileDao) {
            return mPlaylistFileDao;
        }
        SQLiteDatabase database = this.getWritableDatabase();
        if (null == database) {
            return null;
        }
        mPlaylistFileDao = new PlaylistFileDao(database);
        return mPlaylistFileDao;
    }


    interface Factory {
        MediaContentDatabase createDatabase(String name);

        void closeDataBase(MediaContentDatabase db);
    }
}
