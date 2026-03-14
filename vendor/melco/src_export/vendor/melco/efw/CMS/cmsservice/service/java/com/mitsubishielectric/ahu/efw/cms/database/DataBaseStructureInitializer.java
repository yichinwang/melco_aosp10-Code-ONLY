/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

final class DataBaseStructureInitializer {
    private static final LogCMS mLog =
            new LogCMS(DataBaseStructureInitializer.class.getSimpleName());
    private static final String SQL_COMMENT = "--";

    private static void executeSqlCommands(
            @NonNull SQLiteDatabase database, @NonNull List<String> sqlCommands) {
        for (String query : sqlCommands) {
            database.execSQL(query);
        }
    }

    static void readDataFromRaw(
            @NonNull Context context, @NonNull SQLiteDatabase database, int raw) {
        try {
            readDataFromRawInternal(context, database, raw);
        } catch (SQLiteException e) {
            mLog.e("Reading data was failed! " + e.getMessage(), e);
        }
    }

    private static void readDataFromRawInternal(
            @NonNull Context context, @NonNull SQLiteDatabase database, int raw) {
        List<String> commands = new ArrayList<>();
        InputStream stream = getResourcesInputStream(context, raw);
        if (stream != null) {
            try {
                fillSqlCommands(stream, commands);
            } catch (IOException e) {
                mLog.e(e.getMessage(), e);
            } finally {
                closeStream(stream);
            }
        }
        executeSqlCommands(database, commands);
    }

    private static void closeStream(@NonNull InputStream stream) {
        try {
            stream.close();
        } catch (IOException e) {
            mLog.e(e.getMessage(), e);
        }
    }

    @Nullable
    private static InputStream getResourcesInputStream(@NonNull Context context, int fileId) {
        InputStream stream = null;
        try {
            stream = context.getResources().openRawResource(fileId);
        } catch (Exception e) {
            mLog.e(e.getMessage(), e);
        }
        return stream;
    }

    private static void fillSqlCommands(@NonNull InputStream stream, @NonNull List<String> commands)
            throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
        String line;
        while ((line = reader.readLine()) != null) {
            if (!TextUtils.isEmpty(line) && !line.startsWith(SQL_COMMENT)) {
                commands.add(line);
            }
        }
    }

    private DataBaseStructureInitializer() {}
}
