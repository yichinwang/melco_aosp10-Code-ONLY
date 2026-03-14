/**
 * @file        SourceStateTable.java
 * @brief       SourceStateTable contains methods which carryout functionalities to store
 *              source state details in database
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lincy Babu
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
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
 * @brief SourceStateTable contains the methods for handling SourceState table operations
 */
public class SourceStateTable {

    /**
     * Constant to indicate default value
     */
    private static final int DEFAULT_VALUE = -1;

    /**
     * Constant to indicate default value
     */
    private static final String DEFAULT_ITEM_ID = "-1";

    /**
     * Member constant for default last list item id
     */
    private static final byte[] DEFAULT_LIST_ITEM_ID = null;

    /**
     * Member constant for TABLE_NAME_SOURCE_STATE
     */
    private static final String TABLE_NAME_SOURCE_STATE = "SourceState";

    /**
     * Constant to indicate cursor column index
     */
    private static final int CURSOR_COLUMN_INDEX = 0;

    /**
     * Member constant for primary key COLUMN_SOURCE
     */
    private static final String COLUMN_SOURCE = "PK_tblSourceState";

    /**
     * Member constant for COLUMN_REPEAT_STATUS
     */
    private static final String COLUMN_REPEAT_STATUS = "RepeatStatus";

    /**
     * Member constant for COLUMN_SHUFFLE_STATUS
     */
    private static final String COLUMN_SHUFFLE_STATUS = "ShuffleStatus";

    /**
     * Member constant for COLUMN_LAST_DEVICE_ID
     */
    private static final String COLUMN_LAST_DEVICE_ID = "LastDeviceId";

    /**
     * Member constant for COLUMN_LAST_FILE_INDEX
     */
    private static final String COLUMN_LAST_FILE_INDEX = "LastIndex";

    /**
     * Member constant for COLUMN_LAST_TIME_POSITION
     */
    private static final String COLUMN_LAST_TIME_POSITION = "LastTimePos";

    /**
     * Member constant for COLUMN_LAST_FILE_NAME
     */
    private static final String COLUMN_LAST_FILE_NAME = "LastFileName";

    /**
     * Member constant for COLUMN_LAST_CATEGORY_TYPE
     */
    private static final String COLUMN_LAST_CATEGORY_TYPE = "LastCategoryType";

    /**
     * Member constant for COLUMN_LAST_ITEM_ID
     */
    private static final String COLUMN_LAST_ITEM_ID = "LastItemId";

    /**
     * Member constant for COLUMN_LAST_LIST_TYPE
     */
    private static final String COLUMN_LAST_LIST_TYPE = "LastListType";

    /**
     * Member constant for COLUMN_LAST_CATEGORY_LIST_ITEM_ID
     */
    private static final String COLUMN_LAST_CATEGORY_LIST_ITEM_ID = "LastCategoryListItemId";

    /**
     * Member constant for COLUMN_LAST_CATEGORY_LIST_ITEM_ID
     */
    private static final String COLUMN_LAST_FOLDER_LIST_ITEM_ID = "LastFolderFileListItemId";

    /**
     * Member constant for COLUMN_LAST_CATEGORY_SONG_ID
     */
    private static final String COLUMN_LAST_CATEGORY_SONG_ID = "LastCategorySongId";

    /**
     * Member constant for COLUMN_LAST_FOLDER_SONG_ID
     */
    private static final String COLUMN_LAST_FOLDER_SONG_ID = "LastFolderSongId";

    /**
     * Member constant for COLUMN_USER_PAUSED_STATE
     */
    private static final String COLUMN_LAST_USER_PAUSED_STATE = "LastUserPausedState";

    /**
     * Member constant for WHERE
     */
    private static final String WHERE = " WHERE ";

    /**
     * Member constant for SELECT
     */
    private static final String SELECT = "SELECT ";

    /**
     * Member constant for SELECT ALL
     */
    private static final String SELECT_ALL = "SELECT * FROM ";

    /**
     * Member constant for FROM
     */
    private static final String FROM = " FROM ";

    /**
     * Constant to indicate query to create source state table
     */
    private static final String CREATE_TABLE_SOURCE_STATE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_SOURCE_STATE + "("
                    + COLUMN_SOURCE + " INTEGER PRIMARY KEY, "
                    + COLUMN_REPEAT_STATUS + " INTEGER, "
                    + COLUMN_SHUFFLE_STATUS + " INTEGER, "
                    + COLUMN_LAST_DEVICE_ID + " TEXT, "
                    + COLUMN_LAST_FILE_INDEX + " INTEGER, "
                    + COLUMN_LAST_TIME_POSITION + " INTEGER, "
                    + COLUMN_LAST_FILE_NAME + " TEXT, "
                    + COLUMN_LAST_CATEGORY_TYPE + " INTEGER, "
                    + COLUMN_LAST_ITEM_ID + " INTEGER, "
                    + COLUMN_LAST_LIST_TYPE + " INTEGER, "
                    + COLUMN_LAST_CATEGORY_LIST_ITEM_ID + " BLOB, "
                    + COLUMN_LAST_FOLDER_LIST_ITEM_ID + " BLOB, "
                    + COLUMN_LAST_CATEGORY_SONG_ID + " BLOB, "
                    + COLUMN_LAST_FOLDER_SONG_ID + " BLOB, "
                    + COLUMN_LAST_USER_PAUSED_STATE + " INTEGER )";

    /**
     * Member variable to store currently active source state data
     */
    private SourceState mSourceState;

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
     * @brief Constructor of class SourceStateTable
     * @param dbHelper : object of SQLiteOpenHelper
     */
    public SourceStateTable(SQLiteOpenHelper dbHelper) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mSqLiteOpenHelper = dbHelper;
        mSourceState = new SourceState(Constants.SourceType.USB1);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_STATE_RESET_DATA_COMPLETED,
                "SourceStateTable resetData completed");
        mColumnHashMap = new HashMap<>();
        mColumnHashMap.put(COLUMN_SOURCE, " INTEGER PRIMARY KEY ");
        mColumnHashMap.put(COLUMN_REPEAT_STATUS, " INTEGER ");
        mColumnHashMap.put(COLUMN_SHUFFLE_STATUS, " INTEGER ");
        mColumnHashMap.put(COLUMN_LAST_DEVICE_ID, " TEXT ");
        mColumnHashMap.put(COLUMN_LAST_FILE_INDEX, " INTEGER ");
        mColumnHashMap.put(COLUMN_LAST_TIME_POSITION, " INTEGER ");
        mColumnHashMap.put(COLUMN_LAST_FILE_NAME, " TEXT ");
        mColumnHashMap.put(COLUMN_LAST_CATEGORY_TYPE, " INTEGER ");
        mColumnHashMap.put(COLUMN_LAST_ITEM_ID, " INTEGER ");
        mColumnHashMap.put(COLUMN_LAST_LIST_TYPE, " INTEGER ");
        mColumnHashMap.put(COLUMN_LAST_CATEGORY_LIST_ITEM_ID, " BLOB ");
        mColumnHashMap.put(COLUMN_LAST_FOLDER_LIST_ITEM_ID, " BLOB ");
        mColumnHashMap.put(COLUMN_LAST_CATEGORY_SONG_ID, " BLOB ");
        mColumnHashMap.put(COLUMN_LAST_FOLDER_SONG_ID, " BLOB ");
        mColumnHashMap.put(COLUMN_LAST_USER_PAUSED_STATE, " INTEGER ");
        TraceLog.exitLog();
    }

    /**
     * @brief Function to create Source state table
     * @param db : object of SQLiteDatabase
     */
    public void createTable(SQLiteDatabase db) {
        TraceLog.entryLog();
        db.execSQL(CREATE_TABLE_SOURCE_STATE);
        alterTable(db);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to drop Source state table
     * @param db : object of SQLiteDatabase
     */
    public void dropTable(SQLiteDatabase db) {
        TraceLog.entryLog();
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME_SOURCE_STATE);
        TraceLog.exitLog();
    }

    /**
     * @brief Function for insert into source state table
     * @param sourceState : source state details
     * @return long : newly inserted row id
     */
    public long insertEntry(SourceState sourceState) {
        TraceLog.entryLog();
        long id = Constants.DATABASE_UPDATE_FAILED;
        try {
            ContentValues values = new ContentValues();
            values.put(String.valueOf(COLUMN_SOURCE), sourceState.mSource);
            values.put(String.valueOf(COLUMN_REPEAT_STATUS), sourceState.mRepeatStatus);
            values.put(String.valueOf(COLUMN_SHUFFLE_STATUS), sourceState.mShuffleStatus);
            values.put(COLUMN_LAST_DEVICE_ID, sourceState.mLastDeviceId);
            values.put(String.valueOf(COLUMN_LAST_FILE_INDEX), sourceState.mLastFileIndex);
            values.put(String.valueOf(COLUMN_LAST_TIME_POSITION), sourceState.mLastTimePosition);
            values.put(COLUMN_LAST_FILE_NAME, sourceState.mLastFileName);
            values.put(String.valueOf(COLUMN_LAST_CATEGORY_TYPE), sourceState.mCategoryType);
            values.put(String.valueOf(COLUMN_LAST_ITEM_ID), sourceState.mItemId);
            values.put(String.valueOf(COLUMN_LAST_LIST_TYPE), sourceState.mListType);
            values.put(String.valueOf(COLUMN_LAST_CATEGORY_LIST_ITEM_ID),
                    sourceState.mCategoryListItemId);
            values.put(String.valueOf(COLUMN_LAST_FOLDER_LIST_ITEM_ID),
                    sourceState.mFolderFileListItemId);
            values.put(String.valueOf(COLUMN_LAST_CATEGORY_SONG_ID),
                    sourceState.mLastCategorySongId);
            values.put(String.valueOf(COLUMN_LAST_FOLDER_SONG_ID),
                    sourceState.mLastFolderSongId);
            values.put(String.valueOf(COLUMN_LAST_USER_PAUSED_STATE),
                    sourceState.mLastUserPauseState);
            SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getWritableDatabase();
            if (sqLiteDatabase != null) {
                // insert row
                id = sqLiteDatabase.insertWithOnConflict(TABLE_NAME_SOURCE_STATE, null,
                        values, SQLiteDatabase.CONFLICT_REPLACE);
                TraceLog.log(Log.INFO, TAG, " Inserted to SourceStateDB :id " + id);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_INSERT_ID, (int) id);
            } else {
                TraceLog.log(Log.WARN, TAG, "sqLiteDatabase is null");
            }
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("insertEntry db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_INSERT_EXCEPTN, exception.getMessage());
        }
        TraceLog.exitLog();
        // return newly inserted row id
        return id;
    }

    /**
     * @brief Method to get Source State
     * @param source : last source
     * @return SourceState : Instance of SourceState
     */
    public SourceState getSourceState(int source) {
        TraceLog.entryLog();
        mSourceState.clear();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_STATE_RESET_DATA_COMPLETED,
                "SourceStateTable getSourceState resetData completed");
        mSourceState.setSource(source);
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT_ALL + TABLE_NAME_SOURCE_STATE + WHERE
                + COLUMN_SOURCE + " = " + source;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    mSourceState.setSource(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_SOURCE))));
                    mSourceState.setRepeatStatus(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_REPEAT_STATUS))));
                    mSourceState.setShuffleStatus(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_SHUFFLE_STATUS))));
                    mSourceState.setLastDeviceId(cursor
                            .getString(cursor.getColumnIndex(COLUMN_LAST_DEVICE_ID)));
                    mSourceState.setLastFileIndex(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_LAST_FILE_INDEX))));
                    mSourceState.setLastTimePosition(cursor.getInt(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_TIME_POSITION))));
                    mSourceState.setLastFileName(cursor
                            .getString(cursor.getColumnIndex(COLUMN_LAST_FILE_NAME)));
                    mSourceState.setCategoryType(cursor
                            .getInt(cursor.getColumnIndex(String
                                    .valueOf(COLUMN_LAST_CATEGORY_TYPE))));
                    mSourceState.setItemId(cursor
                            .getString(cursor.getColumnIndex(COLUMN_LAST_ITEM_ID)));
                    mSourceState.setListType(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_LAST_LIST_TYPE))));
                    mSourceState.setCategoryListItemId(cursor.getBlob(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_CATEGORY_LIST_ITEM_ID))));
                    mSourceState.setFolderFileListItemId(cursor.getBlob(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_FOLDER_LIST_ITEM_ID))));
                    mSourceState.setLastCategorySongId(cursor.getBlob(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_CATEGORY_SONG_ID))));
                    mSourceState.setLastFolderSongId(cursor.getBlob(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_FOLDER_SONG_ID))));
                    mSourceState.setLastUserPauseState(cursor.getInt(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_USER_PAUSED_STATE))));
                } while (cursor.moveToNext());
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_ST_CURSOR_INVALD);
            }
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("IllegalStateException: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_ST_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return mSourceState;
    }

    /**
     * @brief Method to get Source States
     * @return List : List of SourceStates
     */
    public List<SourceState> getAll() {
        TraceLog.entryLog();
        List<SourceState> sourceStates = new ArrayList<>();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT_ALL + TABLE_NAME_SOURCE_STATE;
        Cursor cursor = null;
        try  {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    mSourceState.setSource(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_SOURCE))));
                    mSourceState.setRepeatStatus(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_REPEAT_STATUS))));
                    mSourceState.setShuffleStatus(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_SHUFFLE_STATUS))));
                    mSourceState.setLastDeviceId(cursor
                            .getString(cursor.getColumnIndex(COLUMN_LAST_DEVICE_ID)));
                    mSourceState.setLastFileIndex(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_LAST_FILE_INDEX))));
                    mSourceState.setLastTimePosition(cursor.getInt(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_TIME_POSITION))));
                    mSourceState.setLastFileName(cursor
                            .getString(cursor.getColumnIndex(COLUMN_LAST_FILE_NAME)));
                    mSourceState.setCategoryType(cursor
                            .getInt(cursor.getColumnIndex(String
                                    .valueOf(COLUMN_LAST_CATEGORY_TYPE))));
                    mSourceState.setItemId(cursor
                            .getString(cursor.getColumnIndex(COLUMN_LAST_ITEM_ID)));
                    mSourceState.setListType(cursor
                            .getInt(cursor.getColumnIndex(String.valueOf(COLUMN_LAST_LIST_TYPE))));
                    mSourceState.setCategoryListItemId(cursor.getBlob(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_CATEGORY_LIST_ITEM_ID))));
                    mSourceState.setFolderFileListItemId(cursor.getBlob(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_FOLDER_LIST_ITEM_ID))));
                    mSourceState.setLastCategorySongId(cursor.getBlob(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_CATEGORY_SONG_ID))));
                    mSourceState.setLastFolderSongId(cursor.getBlob(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_FOLDER_SONG_ID))));
                    mSourceState.setLastUserPauseState(cursor.getInt(cursor
                            .getColumnIndex(String.valueOf(COLUMN_LAST_USER_PAUSED_STATE))));
                    sourceStates.add(mSourceState);
                } while (cursor.moveToNext());
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_ALL_CURSOR_INVALD);
            }
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getAll db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_ALL_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return sourceStates;
    }

    /**
     * @brief Method to get Repeat Status
     * @param source : last source
     * @return int : RepeatStatus
     */
    public int getRepeatStatus(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_REPEAT_STATUS + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                repeatStatus = cursor.getInt(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_REP_STATUS_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB stored: repeatStatus " + repeatStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_REP_STATUS, repeatStatus);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getRepeatStatus db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_REP_STATUS_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Method to get Shuffle Status
     * @param source : last source
     * @return int : ShuffleStatus
     */
    public int getShuffleStatus(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_SHUFFLE_STATUS + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                shuffleStatus = cursor.getInt(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_SHUF_STATUS_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB stored: shuffleStatus " + shuffleStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_SHUF_STATUS, shuffleStatus);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getShuffleStatus db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_SHUF_STATUS_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Method to get Last DeviceId
     * @param source : last source
     * @return String : LastDeviceId
     */
    public String getLastDeviceId(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_DEVICE_ID + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        String deviceId = null;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                deviceId = cursor.getString(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_DEV_ID_CURSOR_INVALD);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_DEV_ID, deviceId);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getLastDeviceId db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_DEV_ID_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Method to get Last FileIndex
     * @param source : last source
     * @return int : LastFileIndex
     */
    public int getLastFileIndex(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_FILE_INDEX + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        int index = INVALID_VALUE;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                index = cursor.getInt(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_FILE_INDEX_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB stored: index " + index);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_GET_LAST_FILE_INDEX, index);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getLastFileIndex db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_GET_LAST_FILE_INDEX_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return index;
    }

    /**
     * @brief Method to get Last TimePosition
     * @param source : last source
     * @return int : LastTimePosition
     */
    public int getLastTimePosition(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_TIME_POSITION + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        int timePosition = DEFAULT_VALUE;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                timePosition = cursor.getInt(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_TIME_POS_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB stored: timePosition " + timePosition);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_TIME_POS, timePosition);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getLastTimePosition db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_TIME_POS_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return timePosition;
    }

    /**
     * @brief Method to get Last FileName
     * @param source : last source
     * @return String : LastFileName
     */
    public String getLastFileName(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_FILE_NAME + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        String fileName = null;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                fileName = cursor.getString(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_FILE_NAME_CURSOR_INVALD);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_FILE_NAME, fileName);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getLastFileName db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_FILE_NAME_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return fileName;
    }

    /**
     * @brief Method to get Category Type
     * @param source : last source
     * @return int: CategoryType
     */
    public int getCategoryType(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_CATEGORY_TYPE + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        int categoryType = DEFAULT_VALUE;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                categoryType = cursor.getInt(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_CAT_TYPE_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB stored: categorytype " + categoryType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_CAT_TYPE, categoryType);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog(" getCategoryType db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_CAT_TYPE_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }

        TraceLog.exitLog();
        return categoryType;
    }

    /**
     * @brief Method to get Item Id
     * @param source : last source
     * @return int: ItemId
     */
    public String getItemId(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_ITEM_ID + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        String itemId = DEFAULT_ITEM_ID;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                itemId = cursor.getString(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_ITM_ID_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB Stored: ItemId " + itemId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_ITEM_ID, itemId);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog(" getItemId db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_ITEM_ID_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return itemId;
    }

    /**
     * @brief Method to get List Type
     * @param source : last source
     * @return int: ListType
     */
    public int getListType(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_LIST_TYPE + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        int listType = DEFAULT_VALUE;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                listType = cursor.getInt(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LIST_TYPE_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, "DB Stored: ListType " + listType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LIST_TYPE, listType);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog(" getListType db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LIST_TYPE_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return listType;
    }

    /**
     * @brief Method to get last CategoryListItemId
     * @param source : last source
     * @return byte array: last mCategoryListItemId
     */
    public byte[] getLastCategoryListItemId(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_CATEGORY_LIST_ITEM_ID + FROM
                + TABLE_NAME_SOURCE_STATE + WHERE + COLUMN_SOURCE + " = " + source;
        byte[] lastCategoryListItemId = DEFAULT_LIST_ITEM_ID;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                lastCategoryListItemId = cursor.getBlob(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_CAT_LIST_ITM_ID_CURSOR_INVALD);
            }
            if (lastCategoryListItemId != null) {
                TraceLog.log(Log.INFO, TAG, "DB Stored: CategoryListItemId "
                        + lastCategoryListItemId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_CAT_LIST_ITEM_ID,
                        lastCategoryListItemId.length);
            }
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog(" getLastCategoryListItemId db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_CAT_LIST_ITEM_ID_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return lastCategoryListItemId;
    }

    /**
     * @brief Method to get last CategoryListItemId
     * @param source : last source
     * @return byte array: last mCategoryListItemId
     */
    public byte[] getFolderFileListItemId(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_FOLDER_LIST_ITEM_ID + FROM
                + TABLE_NAME_SOURCE_STATE + WHERE + COLUMN_SOURCE + " = " + source;
        byte[] lastFolderFileListItemId = DEFAULT_LIST_ITEM_ID;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                lastFolderFileListItemId = cursor.getBlob(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_FLDR_FILE_LIST_ITM_ID_CURSOR_INVALD);
            }
            if (lastFolderFileListItemId != null) {
                TraceLog.log(Log.INFO, TAG, "DB Stored: FolderFileListItemId "
                        + lastFolderFileListItemId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_FOLDER_GET_FLDER_FILE_LIST_ITEM_ID,
                        lastFolderFileListItemId.length);
            }
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog(" getFolderFileListItemId db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_FOLDER_GET_FLDER_FILE_LIST_ITEM_ID_EXCEPTN,
                    exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return lastFolderFileListItemId;
    }

    /**
     * @brief Method to get Last TimePosition
     * @param source : last source
     * @return int : last user paused state
     */
    public int getLastUserPausedState(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_USER_PAUSED_STATE + FROM + TABLE_NAME_SOURCE_STATE
                + WHERE + COLUMN_SOURCE + " = " + source;
        int lastUserPauseState = Constants.UserPauseState.OFF;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                lastUserPauseState = cursor.getInt(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_USER_PAUSED_STATE_CURSOR_INVALD);
            }
            TraceLog.log(Log.INFO, TAG, " DB stored: lastUserPauseState " + lastUserPauseState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_USER_PAUSED_STATE, lastUserPauseState);
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog("getLastUserPausedState db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_USER_PAUSED_STATE_EXCEPTN,
                    exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return lastUserPauseState;
    }

    /**
     * @brief Method to get last Category Song Id
     * @param source : last source
     * @return byte array: last Category Song Id
     */
    public byte[] getLastCategorySongId(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_CATEGORY_SONG_ID + FROM
                + TABLE_NAME_SOURCE_STATE + WHERE + COLUMN_SOURCE + " = " + source;
        byte[] lastCategorySongId = DEFAULT_LIST_ITEM_ID;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                lastCategorySongId = cursor.getBlob(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_CAT_SONG_ID_CURSOR_INVALD);
            }
            if (lastCategorySongId != null) {
                TraceLog.log(Log.INFO, TAG, "DB Stored: Category Song ID "
                        + lastCategorySongId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_CAT_SONG_ID,
                        lastCategorySongId.length);
            }
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog(" getLastCategorySongId db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_CAT_SONG_ID_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return lastCategorySongId;
    }

    /**
     * @brief Method to get last Folder Song Id
     * @param source : last source
     * @return byte array: last Folder Song Id
     */
    public byte[] getLastFolderSongId(int source) {
        TraceLog.entryLog();
        SQLiteDatabase sqLiteDatabase = mSqLiteOpenHelper.getReadableDatabase();
        String sql = SELECT + COLUMN_LAST_FOLDER_SONG_ID + FROM
                + TABLE_NAME_SOURCE_STATE + WHERE + COLUMN_SOURCE + " = " + source;
        byte[] lastFolderSongId = DEFAULT_LIST_ITEM_ID;
        Cursor cursor = null;
        try {
            cursor = sqLiteDatabase.rawQuery(sql, null);
            if (cursor != null && cursor.moveToFirst()) {
                lastFolderSongId = cursor.getBlob(CURSOR_COLUMN_INDEX);
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_LAST_FLDR_SONG_ID_CURSOR_INVALD);
            }
            if (lastFolderSongId != null) {
                TraceLog.log(Log.INFO, TAG, "DB Stored: Folder Song Id "
                        + lastFolderSongId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_FLDR_SONG_ID,
                        lastFolderSongId.length);
            }
        } catch (IllegalStateException exception) {
            TraceLog.exceptionLog(" getLastFolderSongId db exception: ", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_FLDR_SONG_ID_EXCEPTN,
                    exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.exitLog();
        return lastFolderSongId;
    }

    /**
     * @brief Function to alter Source state table
     * @param db : object of SQLiteDatabase
     */
    private void alterTable(SQLiteDatabase db) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_TABLE_ALTRD);
        List<String> existingColumns = getColumnNames(db, TABLE_NAME_SOURCE_STATE);
        Set keys = mColumnHashMap.keySet();
        Iterator<String> iterator = keys.iterator();
        while (iterator.hasNext()) {
            String columnName = iterator.next();
            TraceLog.log(Log.INFO, TAG, "alterTable column name" + columnName);
            if (!existingColumns.contains(columnName)) {
                db.execSQL("ALTER TABLE " + TABLE_NAME_SOURCE_STATE + " ADD COLUMN "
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_IS_CLMN_EXISTS_CLMN, tableName);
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
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_ST_CURSOR_INVALD);
            }
        }  catch (IllegalStateException exception) {
            TraceLog.exceptionLog("isColumnExist db exception:", exception);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SRC_ST_GET_ST_EXCEPTN, exception.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        TraceLog.log(Log.INFO, TAG, "columnNameList :" + columnNameList.toString());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SRC_ST_IS_CLMN_EXISTS_STATUS, columnNameList.toString());
        return columnNameList;
    }
}