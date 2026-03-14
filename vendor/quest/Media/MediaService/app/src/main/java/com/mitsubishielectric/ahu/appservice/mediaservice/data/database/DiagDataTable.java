/**
 * @file        DiagDataTable.java
 * @brief       DiagDataTable contains methods which carryout functionalities to store
 *              diag details in database
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jimmy Venattu
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;


/**
 * @brief DiagDataTable contains the methods for handling DiagData table operations
 */
public class DiagDataTable {

    /**
     * Member constant for TABLE_NAME_DIAG
     */
    private static final String TABLE_NAME_DIAG = "Diag";

    /**
     * Constant to indicate cursor column index
     */
    private static final int CURSOR_COLUMN_INDEX = 0;

    /**
     * Constant to indicate default value
     */
    private static final int DEFAULT_VALUE = Constants.DEFAULT_INT_VALUE_ZERO;

    /**
     * Constant to indicate default value
     */
    private static final float DEFAULT_ELAPSED_TIME_VALUE = Constants.DEFAULT_ELAPSED_TIME_VALUE_ZERO;

    /**
     * Member constant for default port number
     */
    private static final int DEFAULT_SOURCE_TYPE = Constants.DEFAULT_INT_VALUE_ZERO;

    /**
     * Member constant for primary key COLUMN_SOURCE
     */
    private static final String COLUMN_SOURCE_TYPE = "PK_tblDiagData";

    /**
     * Member constant for COLUMN_REPEAT_STATUS
     */
    private static final String COLUMN_ELAPSED_TIME = "ElapsedTime";

    /**
     * Member constant for COLUMN_SHUFFLE_STATUS
     */
    private static final String COLUMN_MEMORY_COUNT = "MemoryCount";

    /**
     * Member constant for COLUMN_LAST_DEVICE_ID
     */
    private static final String COLUMN_INDEXING_COUNT = "IndexingCount";

    /**
     * Constant to indicate query to create diag data table
     */
    private static final String CREATE_TABLE_DIAG_DATA =
            "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_DIAG + "("
                    + COLUMN_SOURCE_TYPE + " INTEGER PRIMARY KEY, "
                    + COLUMN_ELAPSED_TIME + " FLOAT, "
                    + COLUMN_MEMORY_COUNT + " INTEGER, "
                    + COLUMN_INDEXING_COUNT + " INTEGER )";

    /**
     * Member constant for WHERE
     */
    private static final String WHERE = " WHERE ";

    /**
     * Member constant for SELECT
     */
    private static final String SELECT = "SELECT ";

    /**
     * Member constant for SELECT
     */
    private static final String SELECT_ALL = "SELECT * FROM ";

    /**
     * Member constant for FROM
     */
    private static final String FROM = " FROM ";

    /**
     * Member variable to store currently active source state data
     */
    private DiagData mDiagData;

    /**
     *  Member variable to store object of SQLiteOpenHelper
     */
    private SQLiteOpenHelper mSqLiteOpenHelper;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of hashmaps
     */
    private HashMap<String, String> mColumnHashMap;

    /**
     * @brief Constructor of class DiagDataTable
     * @param dbHelper : object of SQLiteOpenHelper
     */
    public DiagDataTable(SQLiteOpenHelper dbHelper) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mSqLiteOpenHelper = dbHelper;
        mDiagData = new DiagData(DEFAULT_SOURCE_TYPE, DEFAULT_VALUE, DEFAULT_VALUE, DEFAULT_VALUE);
        mColumnHashMap = new HashMap<>();
        mColumnHashMap.put(COLUMN_SOURCE_TYPE, " INTEGER PRIMARY KEY ");
        mColumnHashMap.put(COLUMN_ELAPSED_TIME, " FLOAT ");
        mColumnHashMap.put(COLUMN_MEMORY_COUNT, " INTEGER ");
        mColumnHashMap.put(COLUMN_INDEXING_COUNT, " INTEGER ");
        TraceLog.exitLog();
    }

    /**
     * @brief Function to create Diag Data Table
     * @param db : object of SQLiteDatabase
     */
    public void createTable(SQLiteDatabase db) {
        TraceLog.entryLog();
        db.execSQL(CREATE_TABLE_DIAG_DATA);
        alterTable(db);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to drop Diag Data Table
     * @param db : object of SQLiteDatabase
     */
    public void dropTable(SQLiteDatabase db) {
        TraceLog.entryLog();
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME_DIAG);
        TraceLog.exitLog();
    }

    /**
     * @brief Function for update the diag data of Diag Data Table
     * @param diagData : source state details
     * @return long : updated row id
     */
    public long insertEntry(DiagData diagData) {
        TraceLog.entryLog();
        long id = Constants.DATABASE_UPDATE_FAILED;
        TraceLog.log(Log.INFO, TAG, "mSourceType" + diagData.mSourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_INSERT_ENTRY_SRC_TYPE, diagData.mSourceType);
        try {
            ContentValues values = new ContentValues();
            values.put(String.valueOf(COLUMN_SOURCE_TYPE), diagData.mSourceType);
            values.put(String.valueOf(COLUMN_ELAPSED_TIME), diagData.mElapsedTime);
            values.put(String.valueOf(COLUMN_MEMORY_COUNT), diagData.mMemoryInsertions);
            values.put(COLUMN_INDEXING_COUNT, diagData.mIndexingCount);
            // insert row
            SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getWritableDatabase();
            id = sqLiteDatabase.insertWithOnConflict(TABLE_NAME_DIAG, null,
                    values, SQLiteDatabase.CONFLICT_REPLACE);
            TraceLog.log(Log.INFO, TAG, " Inserted to DiagDataDB :id " + id);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_INSERT_ENTRY_INSERT_ID, (int) id);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("insertEntry db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_INSERT_ENTRY_EXCEPTION, exception.getMessage());
        }
        TraceLog.exitLog();
        return id;
    }

    /**
     * @brief Method to get Diag Data
     * @param sourceType : Source Type
     * @return DiagData : Instance of DiagData
     */
    public DiagData getDiagData(int sourceType) {
        TraceLog.entryLog();
        mDiagData.clear();
        mDiagData.setSourceType(sourceType);
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT_ALL + TABLE_NAME_DIAG + WHERE
                + COLUMN_SOURCE_TYPE + " = " + sourceType;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    mDiagData.setSourceType(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_SOURCE_TYPE))));
                    mDiagData.setElapsedTime(cursor
                            .getFloat(cursor.getColumnIndex(String.valueOf(COLUMN_ELAPSED_TIME))));
                    mDiagData.setMemoryInsertion(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_MEMORY_COUNT))));
                    mDiagData.setIndexingCount(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_INDEXING_COUNT))));
                } while (cursor.moveToNext());
            }  else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DIAG_DATA_CURSOR_INVALD);
            }
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getDiagData db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DIAG_DATA_CURSOR_INVALD_EXCEPTN,
                    exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return mDiagData;
    }

    /**
     * @brief Method to get all diag data
     * @return List : List of DiagData
     */
    public List<DiagData> getAll() {
        TraceLog.entryLog();
        List<DiagData> diagDataList = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT_ALL + TABLE_NAME_DIAG;
        Cursor cursor = null;
        try  {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    mDiagData.setSourceType(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_SOURCE_TYPE))));
                    mDiagData.setElapsedTime(cursor
                            .getFloat(cursor.getColumnIndex(String.valueOf(COLUMN_ELAPSED_TIME))));
                    mDiagData.setMemoryInsertion(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_MEMORY_COUNT))));
                    mDiagData.setIndexingCount(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_INDEXING_COUNT))));
                    diagDataList.add(mDiagData);
                } while (cursor.moveToNext());
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_ALL_CURSOR_INVALD);
            }
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getAll db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_ALL_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return diagDataList;
    }

    /**
     * @brief Method to get Device Elapsed Time
     * @param sourceType : Source Type
     * @return int : Elapsed Time
     */
    public float getDeviceElapsedTime(int sourceType) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_ELAPSED_TIME + FROM + TABLE_NAME_DIAG
                + WHERE + COLUMN_SOURCE_TYPE + " = " + sourceType;
        float elapsedTime = DEFAULT_ELAPSED_TIME_VALUE;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                elapsedTime = cursor.getFloat(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DEV_ELAPSED_TIME_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB stored: elapsedTime " + elapsedTime);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DEV_ELAPSED_TIME, (int) elapsedTime);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getDeviceElapsedTime db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DEV_ELAPSED_TIME_EXCEPTION,
                    exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return elapsedTime;
    }

    /**
     * @brief Method to get Device Memory Insertions
     * @param sourceType : Source Type
     * @return int : number of Device Memory Insertions
     */
    public int getDeviceMemoryInsertions(int sourceType) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_MEMORY_COUNT + FROM + TABLE_NAME_DIAG
                + WHERE + COLUMN_SOURCE_TYPE + " = " + sourceType;
        int memoryInsertions = DEFAULT_VALUE;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                memoryInsertions = cursor.getInt(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INSERTIONS_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB stored: memoryInsertions " + memoryInsertions);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INSERTIONS, memoryInsertions);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getDeviceMemoryInsertions db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INSERTIONS_EXCEPTN,
                    exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return memoryInsertions;
    }

    /**
     * @brief Method to get Device Memory Indexing
     * @param sourceType : Source Type
     * @return int : number of Device Memory Indexing
     */
    public int getDeviceMemoryIndexing(int sourceType) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_INDEXING_COUNT + FROM + TABLE_NAME_DIAG
                + WHERE + COLUMN_SOURCE_TYPE + " = " + sourceType;
        int memoryIndexing = DEFAULT_VALUE;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                memoryIndexing = cursor.getInt(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INDEXING_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB stored: memoryIndexing " + memoryIndexing);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INDEXING, memoryIndexing);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getDeviceMemoryIndexing db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_DEV_MEM_INDEXING_EXCEPTN,
                    exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return memoryIndexing;
    }

    /**
     * @brief Function to alter Source state table
     * @param db : object of SQLiteDatabase
     */
    private void alterTable(SQLiteDatabase db) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_TABLE_ALTRD);
        List<String> existingColumns = getColumnNames(db, TABLE_NAME_DIAG);
        Set keys = mColumnHashMap.keySet();
        Iterator<String> iterator = keys.iterator();
        while (iterator.hasNext()) {
            String columnName = iterator.next();
            TraceLog.log(Log.INFO, TAG, "alterTable column name" + columnName);
            if (!existingColumns.contains(columnName)) {
                db.execSQL("ALTER TABLE " + TABLE_NAME_DIAG + " ADD COLUMN "
                        + columnName + mColumnHashMap.get(columnName));
            } else {
                TraceLog.log(Log.INFO, TAG, "alterTable column name already exists");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to find column Source state table
     * @param db : SQLiteDatabase object
     * @param tableName : table name
     */
    private List<String> getColumnNames(SQLiteDatabase db, String tableName) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_IS_CLMN_EXISTS_CLMN, tableName);
        List<String> columnNameList = new ArrayList<>();
        String sql = "PRAGMA table_info(" + tableName + ")";
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    columnNameList.add(cursor.getString(cursor.getColumnIndex("name")));
                } while (cursor.moveToNext());
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_ST_CURSOR_INVALD);
            }
        }  catch (IllegalStateException exception) {
            TraceLog.exceptionLog("isColumnExist db exception:", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_GET_ST_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.log(Log.INFO, TAG, "columnNameList :" + columnNameList.toString());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DIAG_DT_IS_CLMN_EXISTS_STATUS, columnNameList.toString());
        return columnNameList;
    }
}
