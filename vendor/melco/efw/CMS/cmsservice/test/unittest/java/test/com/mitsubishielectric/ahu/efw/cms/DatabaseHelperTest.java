/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;

import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;

import com.mitsubishielectric.ahu.efw.cms.database.DatabaseHelper;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockSQLiteDatabase;

import org.mockito.Mock;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class DatabaseHelperTest extends BaseLogCompareTest {

    @Mock
    private SQLiteDatabase mMockDatabase;
    private DatabaseHelper mDatabaseHelper;

    public void testOnUpgrade() {
        assertEquals(0, mMockDatabase.getExecutedQueries().size());
        mDatabaseHelper.onUpgrade(mMockDatabase, 1, 2);

        Mockito.verify(mDatabaseHelper, Mockito.never()).onCreate(mMockDatabase);

        List<String> executedQueries = mMockDatabase.getExecutedQueries();
        assertEquals(6, executedQueries.size());

        Mockito.verify(mMockDatabase, times(6)).execSQL(anyString());
    }

    public void testUpgradeWithIncorrectDbVersions() {
        mDatabaseHelper.onUpgrade(mMockDatabase, 2, 1);
        Mockito.verify(mDatabaseHelper, Mockito.never()).onCreate(mMockDatabase);
    }

    public void testOnCreateWithInvalidQuery() {
        Mockito.when(getContext()
                .getResources()
                .openRawResource(R.raw.create_version_3))
                .thenReturn(DatabaseHelperTest
                        .class.getResourceAsStream("/raw/invalidQuery.sql"));


        mDatabaseHelper.onCreate(mMockDatabase);
        List<String> executedQueries = mMockDatabase.getExecutedQueries();
        assertEquals(0, executedQueries.size());

        Mockito.verify(mMockDatabase, times(1)).beginTransaction();
        Mockito.verify(mMockDatabase, times(0)).execSQL(anyString());
        Mockito.verify(mMockDatabase, times(1)).endTransaction();
    }

    public void testOnUpgradeWithSQLException() {
        Mockito.doAnswer(i -> {
            throw new SQLiteException("TestException");
        }).when(mMockDatabase).execSQL(anyString());

        mDatabaseHelper.onUpgrade(mMockDatabase, 1, 2);
        Mockito.verify(mMockDatabase, times(1)).beginTransaction();
        Mockito.verify(mMockDatabase, times(1)).execSQL(anyString());
        Mockito.verify(mMockDatabase, times(1)).endTransaction();
    }

    public void testOnUpgradeCannotReadRawResources() {
        Mockito.when(getContext().getResources().openRawResource(anyInt())).thenReturn(null);
        assertEquals(0, mMockDatabase.getExecutedQueries().size());
        mDatabaseHelper.onUpgrade(mMockDatabase, 1, 2);
        Mockito.verify(mMockDatabase, times(1)).beginTransaction();
        Mockito.verify(mMockDatabase, times(0)).execSQL(anyString());
        Mockito.verify(mMockDatabase, times(1)).endTransaction();
        assertEquals(0, mMockDatabase.getExecutedQueries().size());
    }

    public void testOnUpgradeWithException() {
        Mockito.doAnswer(i -> {
            throw new Exception("TestException");
        }).when(getContext()).getResources();
        assertEquals(0, mMockDatabase.getExecutedQueries().size());
        mDatabaseHelper.onUpgrade(mMockDatabase, 1, 2);
        Mockito.verify(mMockDatabase, times(1)).beginTransaction();
        Mockito.verify(mMockDatabase, times(0)).execSQL(anyString());
        Mockito.verify(mMockDatabase, times(1)).endTransaction();
        assertEquals(0, mMockDatabase.getExecutedQueries().size());
    }

    public void testOnUpgradeWithIOExceptionIfCloseStream() throws IOException {
        InputStream stream = Mockito.mock(InputStream.class);
        Mockito.doAnswer(i -> {
            throw new IOException("TestException");
        }).when(stream).close();
        Mockito.when(getContext().getResources().openRawResource(anyInt())).thenReturn(stream);
        assertEquals(0, mMockDatabase.getExecutedQueries().size());
        mDatabaseHelper.onUpgrade(mMockDatabase, 1, 2);
        Mockito.verify(mMockDatabase, times(1)).beginTransaction();
        Mockito.verify(mMockDatabase, times(0)).execSQL(anyString());
        Mockito.verify(mMockDatabase, times(1)).endTransaction();
        assertEquals(0, mMockDatabase.getExecutedQueries().size());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mMockDatabase = Mockito.spy(new MockSQLiteDatabase());
        mDatabaseHelper = spy(new DatabaseHelper(getContext()));
    }
}