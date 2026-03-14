/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.NonNull;

import java.util.Locale;

class StorageVolumeDatabase extends SQLiteOpenHelper {

    private static final String TABLE_NAME = "volumes";
    private static final int DATABASE_VERSION = 1;
    private @NonNull Locale mLocale;

    StorageVolumeDatabase(Context context,
                          @NonNull Locale locale,
                          String databaseName) {
        super(context, databaseName, null, DATABASE_VERSION);
        mLocale = locale;
    }

    @Override
    public void onOpen(SQLiteDatabase database) {
        // Journal ModeをWALに設定
        database.enableWriteAheadLogging();
        super.onOpen(database);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME
            + " (`volume_id` TEXT NOT NULL,"
            + " `last_inserted_date` INTEGER NOT NULL,"
            + " `scan_status` INTEGER NOT NULL,"
            + " PRIMARY KEY(`volume_id`))";
        sqLiteDatabase.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setLocale(mLocale);
    }

    void setLocale(Locale locale) {
        SQLiteDatabase database = this.getWritableDatabase();
        database.setLocale(locale);
    }

    public interface Factory {
        StorageVolumeDatabase createDatabase(String name);
    }
}
