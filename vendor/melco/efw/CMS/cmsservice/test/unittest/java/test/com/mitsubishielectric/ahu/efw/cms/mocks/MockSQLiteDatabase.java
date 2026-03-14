/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.annotation.Nullable;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Pair;

import com.mitsubishielectric.ahu.efw.cms.database.DataBaseUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MockSQLiteDatabase extends SQLiteDatabase {
    private List<List<Pair<String, String>>> mStoredValues;
    private List<Pair<String, String>> mRecord;
    private Set<String> mUsedIds = new HashSet<>();
    private List<String> mStoredQueries = new ArrayList<>();

    @Override
    public List<List<Pair<String, String>>> getStoredValues() {
        return mStoredValues;
    }

    public MockSQLiteDatabase() {
        mStoredValues = new ArrayList<>();
    }

    @Override
    public void beginTransaction() {
        mRecord = new LinkedList<>();
    }

    @Override
    public void endTransaction() {
        if (!mRecord.isEmpty()) {
            mStoredValues.add(mRecord);
            mStoredValues = mStoredValues.stream().distinct().collect(Collectors.toList());
        }
    }

    @Override
    public void insertWithOnConflict(String table, String nullColumnHack,
            ContentValues initialValues, int conflictAlgorithm) {
        for (String key : initialValues.keySet()) {
            mRecord.add(new Pair<>(key, initialValues.getAsString(key)));
        }
    }

    @Override
    public void delete(@Nullable String table, @Nullable String whereClause,
            @Nullable String[] whereArgs) {

        if (whereArgs != null && !mUsedIds.contains(whereArgs[0])) {
            mUsedIds.add(whereArgs[0]);
            int deviceId = Integer.parseInt(whereArgs[0]);
            if (!mStoredValues.isEmpty()) {
                mStoredValues.remove(deviceId);
            }
        }
    }

    @Override
    public Cursor query(String table, String[] columns, String selection, String[] selectionArgs,
            String groupBy, String having, String orderBy) {
        return new MockCursor(mStoredValues);
    }

    @Override
    public void close() {

    }

    @Override
    public void execSQL(String query) {
        mStoredQueries.add(query);
    }

    @Override
    public List<String> getExecutedQueries() {
        return mStoredQueries;
    }
}
