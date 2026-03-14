/**
 * @file        DiagDataTableTest.java
 * @brief       This file contains the Junit test cases for DiagDataTable class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for DiagDataTable class.
 * All the test cases for methods in the DiagDataTable is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class DiagDataTableTest {

    /**
     * Instance of DiagData.
     */
    @Mock
    DiagData mDiagData;

    /**
     * Instance of SQLiteOpenHelper.
     */
    @Mock
    SQLiteOpenHelper mSqLiteOpenHelper;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of HashMap.
     */
    @Mock
    HashMap<String, String> mColumnHashMap;

    /**
     * Instance of DiagDataTable.
     */
    DiagDataTable diagDataTable;

    /**
     * Instance of SourceStateTable.
     */
    SQLiteDatabase mSqLiteDatabase;

    /**
     * Instance of Cursor.
     */
    Cursor mCursor;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        mSqLiteDatabase = mock(SQLiteDatabase.class);
        when(mSqLiteOpenHelper.getReadableDatabase()).thenReturn(mSqLiteDatabase);
        mCursor = mock(Cursor.class);
        when(mCursor.moveToFirst()).thenReturn(true, false);
        diagDataTable = new DiagDataTable(mSqLiteOpenHelper);
        Whitebox.setInternalState(diagDataTable, "mDiagData", mDiagData);
        Whitebox.setInternalState(diagDataTable, "mColumnHashMap", mColumnHashMap);
        Whitebox.setInternalState(diagDataTable, "mLogUtility", mLogUtility);
    }

    /**
     * @brief Test case for createTable method
     */
    @Test
    public void testCreateTable() throws Exception {
        diagDataTable.createTable(mSqLiteDatabase);
    }

    /**
     * @brief Test case for dropTable method
     */
    @Test
    public void testDropTable() throws Exception {
        diagDataTable.dropTable(mSqLiteDatabase);
    }

    /**
     * @brief Test case for insertEntry method
     */
    @Test
    public void testInsertEntry() throws Exception {
        when(mSqLiteOpenHelper.getWritableDatabase()).thenReturn(mSqLiteDatabase);
        long result = diagDataTable.insertEntry(new DiagData(0, 0f, 0, 0));
        Assert.assertEquals(0L, result);
    }

    /**
     * @brief Test case for getDiagData method
     */
    @Test
    public void testGetDiagData() throws Exception {
        String sql = "SELECT * FROM Diag WHERE PK_tblDiagData = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        DiagData result = diagDataTable.getDiagData(0);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case for getAll method
     */
    @Test
    public void testGetAll() throws Exception {
        String sql = "SELECT * FROM Diag";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        List<DiagData> result = diagDataTable.getAll();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case for getDeviceElapsedTime method
     */
    @Test
    public void testGetDeviceElapsedTime() throws Exception {
        String sql = "SELECT ElapsedTime FROM Diag WHERE PK_tblDiagData = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getFloat(0)).thenReturn(1f);
        float result = diagDataTable.getDeviceElapsedTime(0);
    }

    /**
     * @brief Test case for getDeviceMemoryInsertions method
     */
    @Test
    public void testGetDeviceMemoryInsertions() throws Exception {
        String sql = "SELECT MemoryCount FROM Diag WHERE PK_tblDiagData = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getInt(0)).thenReturn(2);
        int result = diagDataTable.getDeviceMemoryInsertions(0);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Test case for getDeviceMemoryIndexing method
     */
    @Test
    public void testGetDeviceMemoryIndexing() throws Exception {
        int result = diagDataTable.getDeviceMemoryIndexing(0);
        Assert.assertEquals(0, result);
    }
}