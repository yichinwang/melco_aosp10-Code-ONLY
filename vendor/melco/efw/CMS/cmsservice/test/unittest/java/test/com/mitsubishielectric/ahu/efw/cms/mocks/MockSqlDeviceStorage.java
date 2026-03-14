/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.mocks;

import static org.mockito.Mockito.spy;

import android.database.sqlite.SQLiteDatabase;

import com.mitsubishielectric.ahu.efw.cms.database.SqlDeviceStorage;

import org.mockito.Mock;

public class MockSqlDeviceStorage extends SqlDeviceStorage {

    @Mock
    private SQLiteDatabase mMockDatabase;

    public MockSqlDeviceStorage() {
        mMockDatabase = spy(new MockSQLiteDatabase());
    }

    @Override
    public SQLiteDatabase getDatabase() {
        return mMockDatabase;
    }
}