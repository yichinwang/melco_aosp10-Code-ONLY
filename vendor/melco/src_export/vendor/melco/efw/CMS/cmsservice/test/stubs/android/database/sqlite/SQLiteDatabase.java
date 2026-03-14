/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.database.sqlite;

import android.content.ContentValues;
import android.database.Cursor;
import android.support.annotation.Nullable;
import android.util.Pair;
import java.util.Collections;
import java.util.List;

public abstract class SQLiteDatabase {
    public static final int CONFLICT_REPLACE = 1;

    public List<List<Pair<String, String>>> getStoredValues() {
        return Collections.emptyList();
    }

    public void beginTransaction() {}

    public void endTransaction() {}

    public void setTransactionSuccessful() {}

    public void insertWithOnConflict(
            String table,
            String nullColumnHack,
            ContentValues initialValues,
            int conflictAlgorithm) {}

    public void delete(
            @Nullable String table, @Nullable String whereClause, @Nullable String[] whereArgs) {}

    public Cursor query(
            String table,
            String[] columns,
            String selection,
            String[] selectionArgs,
            String groupBy,
            String having,
            String orderBy) {
        return null;
    }

    public void close() {}

    public void execSQL(String query) {}

    public List<String> getExecutedQueries() {
        return Collections.emptyList();
    }
}
