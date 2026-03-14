/**
 * @file        SourceStateTableTest.java
 * @brief       This file contains the Junit test cases for SourceStateTable class.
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
 * @brief Class contains the JUnit test cases for SourceStateTable class.
 * All the test cases for methods in the SourceStateTable is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class SourceStateTableTest {

    /**
     * Instance of SourceState.
     */
    @Mock
    SourceState mSourceState;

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
     * Instance of SourceStateTable.
     */
    SourceStateTable sourceStateTable;

    /**
     * Instance of SourceStateTable.
     */
    SQLiteDatabase mSqLiteDatabase;

    /**
     * Instance of Cursor.
     */
    Cursor mCursor;

    /**
     * Member constant for TABLE_NAME_SOURCE_STATE
     */
    private static final String TABLE_NAME_SOURCE_STATE = "SourceState";

    /**
     * Member constant for primary key COLUMN_SOURCE
     */
    private static final String COLUMN_SOURCE = "PK_tblSourceState";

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
        sourceStateTable = new SourceStateTable(mSqLiteOpenHelper);
        Whitebox.setInternalState(sourceStateTable, "mSourceState", mSourceState);
        Whitebox.setInternalState(sourceStateTable, "mSqLiteOpenHelper", mSqLiteOpenHelper);
        Whitebox.setInternalState(sourceStateTable, "mLogUtility", mLogUtility);
        Whitebox.setInternalState(sourceStateTable, "mColumnHashMap", mColumnHashMap);
    }

    /**
     * @brief Test case for createTable method
     */
    @Test
    public void testCreateTable() throws Exception {
        sourceStateTable.createTable(mSqLiteDatabase);
    }

    /**
     * @brief Test case for dropTable method
     */
    @Test
    public void testDropTable() throws Exception {
        sourceStateTable.dropTable(mSqLiteDatabase);
    }

    /**
     * @brief Test case for insertEntry method
     */
    @Test
    public void testInsertEntry() throws Exception {
        when(mSqLiteOpenHelper.getWritableDatabase()).thenReturn(mSqLiteDatabase);
        long result = sourceStateTable.insertEntry(new SourceState(0));
        Assert.assertEquals(0L, result);
    }

    /**
     * @brief Test case for getSourceState method
     */
    @Test
    public void testGetSourceState() throws Exception {
        String sql = "SELECT * FROM " + TABLE_NAME_SOURCE_STATE + " WHERE "
                + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        SourceState result = sourceStateTable.getSourceState(0);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case for getAll method
     */
    @Test
    public void testGetAll() throws Exception {
        String sql = "SELECT * FROM " + TABLE_NAME_SOURCE_STATE;
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        List<SourceState> result = sourceStateTable.getAll();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case for getRepeatStatus method
     */
    @Test
    public void testGetRepeatStatus() throws Exception {
        int result = sourceStateTable.getRepeatStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case for getShuffleStatus method
     */
    @Test
    public void testGetShuffleStatus() throws Exception {
        int result = sourceStateTable.getShuffleStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case for getLastDeviceId method
     */
    @Test
    public void testGetLastDeviceId() throws Exception {
        String sql = "SELECT LastDeviceId FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getString(0)).thenReturn("AA:00:11:DD");
        String result = sourceStateTable.getLastDeviceId(0);
        Assert.assertEquals("AA:00:11:DD", result);
    }

    /**
     * @brief Test case for getLastFileIndex method
     */
    @Test
    public void testGetLastFileIndex() throws Exception {
        String sql = "SELECT LastIndex FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getInt(0)).thenReturn(1);
        int result = sourceStateTable.getLastFileIndex(0);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test case for getLastTimePosition method
     */
    @Test
    public void testGetLastTimePosition() throws Exception {
        String sql = "SELECT LastTimePos FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getInt(0)).thenReturn(2);
        int result = sourceStateTable.getLastTimePosition(0);
        Assert.assertEquals(2, result);
    }

    /**
     * @brief Test case for getLastFileName method
     */
    @Test
    public void testGetLastFileName() throws Exception {
        String sql = "SELECT LastFileName FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getString(0)).thenReturn("Filename");
        String result = sourceStateTable.getLastFileName(0);
        Assert.assertEquals("Filename", result);
    }

    /**
     * @brief Test case for getCategoryType method
     */
    @Test
    public void testGetCategoryType() throws Exception {
        String sql = "SELECT LastCategoryType FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getInt(0)).thenReturn(1);
        int result = sourceStateTable.getCategoryType(0);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test case for getItemId method
     */
    @Test
    public void testGetItemId() throws Exception {
        String sql = "SELECT LastItemId FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getString(0)).thenReturn("item");
        String result = sourceStateTable.getItemId(0);
        Assert.assertEquals("item", result);
    }

    /**
     * @brief Test case for getListType method
     */
    @Test
    public void testGetListType() throws Exception {
        String sql = "SELECT LastListType FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getInt(0)).thenReturn(1);
        int result = sourceStateTable.getListType(0);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test case for getLastCategoryListItemId method
     */
    @Test
    public void testGetLastCategoryListItemId() throws Exception {
        byte[] lastCategoryListItemId = new byte[]{0, 1};
        String sql = "SELECT LastCategoryListItemId FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getBlob(0)).thenReturn(lastCategoryListItemId);
        byte[] result = sourceStateTable.getLastCategoryListItemId(0);
        Assert.assertArrayEquals(lastCategoryListItemId, result);
    }

    /**
     * @brief Test case for getFolderFileListItemId method
     */
    @Test
    public void testGetFolderFileListItemId() throws Exception {
        byte[] lastFolderFileListItemId = new byte[]{0, 1};
        String sql = "SELECT LastFolderFileListItemId FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getBlob(0)).thenReturn(lastFolderFileListItemId);
        byte[] result = sourceStateTable.getFolderFileListItemId(0);
        Assert.assertArrayEquals(lastFolderFileListItemId, result);
    }

    /**
     * @brief Test case for getLastUserPausedState method
     */
    @Test
    public void testGetLastUserPausedState() throws Exception {
        int result = sourceStateTable.getLastUserPausedState(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case for getLastCategorySongId method
     */
    @Test
    public void testGetLastCategorySongId() throws Exception {
        byte[] lastCategorySongId = new byte[]{0, 1};
        String sql = "SELECT LastCategorySongId FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getBlob(0)).thenReturn(lastCategorySongId);
        byte[] result = sourceStateTable.getLastCategorySongId(0);
        Assert.assertArrayEquals(lastCategorySongId, result);
    }

    /**
     * @brief Test case for getLastFolderSongId method
     */
    @Test
    public void testGetLastFolderSongId() throws Exception {
        byte[] lastFolderSongId = new byte[]{0, 1};
        String sql = "SELECT LastFolderSongId FROM " + TABLE_NAME_SOURCE_STATE
                + " WHERE " + COLUMN_SOURCE + " = 0";
        when(mSqLiteDatabase.rawQuery(sql, null)).thenReturn(mCursor);
        when(mCursor.getBlob(0)).thenReturn(lastFolderSongId);
        byte[] result = sourceStateTable.getLastFolderSongId(0);
        Assert.assertArrayEquals(lastFolderSongId, result);
    }
}