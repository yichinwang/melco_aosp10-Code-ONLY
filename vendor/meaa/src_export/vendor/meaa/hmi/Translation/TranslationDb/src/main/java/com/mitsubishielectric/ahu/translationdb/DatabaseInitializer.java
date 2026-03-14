package com.mitsubishielectric.ahu.translationdb;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import androidx.annotation.NonNull;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public class DatabaseInitializer {
    private static final String TAG_DB = "DB_UPGRADE";
    private static final String TAG = DatabaseInitializer.class.getSimpleName();

    public static void setupDb(Context context) {

        File dbFile = context.getDatabasePath(DataBaseHelper.DATABASE_NAME);
        GLog.d(TAG_DB, "dbFile = " + dbFile);
        SQLiteDatabase db = null;

        try {
            db = context.openOrCreateDatabase(DataBaseHelper.DATABASE_NAME, Context.MODE_PRIVATE, null);
            if (dbFile != null && dbFile.exists()) {
                GLog.d(TAG_DB, "dbFile.exists");
                // check version
                final int currentVersion = db.getVersion();
                final int actualVersion = DataBaseHelper.DATABASE_VERSION;

                GLog.d(TAG_DB,
                        String.format("Versions: on device: %d, in Assets: %d", currentVersion, actualVersion));
                if (actualVersion > currentVersion) {
                    //TODO
                    // replace database
                    // apply saved folder table data
                    // SAVE DUMP:
                    // APPLY DUMPED DATA BACK
                    readDataFromRaw(context, db);
                }
            } else {
                //missing db, create from assets
                readDataFromRaw(context, db);
            }

        } catch (SQLiteException e) {
            GLog.w(TAG_DB, "error setup db");
            readDataFromRaw(context, db);
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

    private static void executeSqlCommands(@NonNull SQLiteDatabase database, @NonNull List<String> sqlCommands) {
        for (int i = 0; i < sqlCommands.size(); i++) {
            database.execSQL(sqlCommands.get(i));
        }
    }

    private static void readDataFromRaw(Context context, SQLiteDatabase db) {
        try {
            db.beginTransaction();

            List<String> commands = new ArrayList<>();
            Field[] fields = R.raw.class.getFields();
            GLog.i(TAG, "Fields size = " + fields.length);
            for (int count = 0; count < fields.length; count++) {
                InputStream is = null;
                try {
                    is = context.getResources().openRawResource(fields[count].getInt(fields[count]));
                } catch (IllegalAccessException e) {
                    GLog.w(TAG, "Some problems with reading raw resources occur..");
                }
                BufferedReader r = new BufferedReader(new InputStreamReader(is));
                String line;
                try {
                    while ((line = r.readLine()) != null) {
                        if (!TextUtils.isEmpty(line) && !line.startsWith("--")) {
                            commands.add(line);
                        }
                    }
                } catch (IOException e) {
                    GLog.w(TAG, e.getMessage());
                } finally {
                    try {
                        if (is != null) {
                            is.close();
                        }
                    } catch (IOException e) {
                        GLog.w(TAG, "Can't close InputStream!");
                    }
                }
            }
            executeSqlCommands(db, commands);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
