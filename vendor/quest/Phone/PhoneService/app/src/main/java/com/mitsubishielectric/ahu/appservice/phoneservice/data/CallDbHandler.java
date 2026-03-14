/**
 * @file        CallDbHandler.java
 * @brief       Sqlite helper class to manage Call DB.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief sqlite helper class to manage DB.
 */
public class CallDbHandler extends SQLiteOpenHelper {


    /**
     * Contains DB name.
     */
    private static final String DB_NAME = PhoneServiceConstants.CALL_DB_NAME;

    /**
     * Contains Query to create call count.
     */
    private static final String QUERY_CREATE_CALL_COUNT_TABLE =
            "create table %s(%s INTEGER , %s INTEGER)";

    /**
     * Contains query to get call count from db.
     */
    private static final String QUERY_GET_TOTAL_CALL_COUNT
            = "SELECT * FROM %s";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * CallDbHandler instance
     */
    private static CallDbHandler sInstance;

    /**
     *  Instance of SQLiteDatabase.
     */
    private SQLiteDatabase mSqLiteDatabase;

    /**
     * @brief CallDbHandler default Constructor
     * @param context : Context Instance
     */
    private CallDbHandler(Context context) {
        super(context, DB_NAME, null, PhoneServiceConstants.CALL_DB_VERSION);
        mSqLiteDatabase = getSqLiteDbInstance();
    }

    /**
     * @brief  To get the instance of CallDbHandler.
     * @return CallDbHandler: CallDbHandler instance.
     */
    public static synchronized CallDbHandler getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new CallDbHandler(context);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_CDBH_INSTANCE_IS_NOT_NULL,
                    "CallDbHandler sInstance is not null",
                    "CallDbHandler sInstance is not null");
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "sInstance is not null");
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to get SQLiteDatabase instance.
     * @return SQLiteDatabase: instance of SQLiteDatabase.
     */
    private synchronized SQLiteDatabase getSqLiteDbInstance() {
        mSqLiteDatabase = this.getWritableDatabase();
        return mSqLiteDatabase;
    }

    /**
     * @brief Creates the DB.
     * @param db : DB object.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createCallCounterTableQuery = String
                .format(QUERY_CREATE_CALL_COUNT_TABLE,
                        PhoneServiceConstants.TABLE_NAME_CALL_COUNT,
                        PhoneServiceConstants.COLUMN_CALL_COUNT_ID,
                        PhoneServiceConstants.COLUMN_CALL_COUNT
                );
        db.execSQL(createCallCounterTableQuery);
    }

    /**
     * @brief This method will add call count to db
     * @param  count :  Integer call count
     */
    public void addCallCount(int count) {
        TraceLog.entryLog();
        long result = 0;
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(PhoneServiceConstants.COLUMN_CALL_COUNT_ID,
                    PhoneServiceConstants.CALL_COUNT_UNIQUE_ID);
            contentValues.put(PhoneServiceConstants.COLUMN_CALL_COUNT, count);
            SQLiteDatabase database = getSqLiteDbInstance();
            result = database.update(PhoneServiceConstants.TABLE_NAME_CALL_COUNT,
                    contentValues, PhoneServiceConstants.COLUMN_CALL_COUNT_ID
                            + PhoneServiceConstants.CONST_EQUALS_WHERE,
                    new String[]{Integer.toString(PhoneServiceConstants.CALL_COUNT_UNIQUE_ID)});
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "result : "
                    + result);
            sLogerInstance.info(PhoneServiceLogIds.PS_CSM_ADD_CALL_COUNT_UPDATE_RESULT,
                    "result : " + result);
            if (result == PhoneServiceConstants.CONST_INSERT_ERROR
                    || result == PhoneServiceConstants.CONST_UPDATE_FAILURE) {
                database.insert(PhoneServiceConstants.TABLE_NAME_CALL_COUNT,
                        null, contentValues);
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("addCallCount SQLException : ", sqlException);
            sLogerInstance.error(PhoneServiceLogIds.PS_CDBH_ADD_CALL_COUNT_SQL_EXCEPTION,
                    sqlException.getMessage(), "addCallCount SQLException : " + sqlException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Creates Query for Call count from the db
     * @return int : return total call count
     */
    public int getCallCount() {
        int callCount = PhoneConstants.DEFAULT_INITIALIZE_VALUE;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            String query = String.format(QUERY_GET_TOTAL_CALL_COUNT,
                    PhoneServiceConstants.TABLE_NAME_CALL_COUNT);
            if (database != null) {
                Cursor cursor = database.rawQuery(query, null);
                try  {
                    if (cursor != null && !cursor.isClosed()) {
                        while (cursor.moveToNext()) {
                            callCount = cursor.getInt(cursor
                                    .getColumnIndex(PhoneServiceConstants.COLUMN_CALL_COUNT));
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "cursor is null");
                        sLogerInstance.warn(PhoneServiceLogIds.CDH_GCC_CURSOR_NULL);
                    }

                } finally {
                    if (cursor != null && !cursor.isClosed()) {
                        cursor.close();
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "database is null");
                sLogerInstance.warn(PhoneServiceLogIds.CDH_GCC_DATABASE_NULL);
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getDisconnectionCountFromDb SQLException : ", sqlException);
            sLogerInstance.error(PhoneServiceLogIds.PS_CDBH_GET_MAX_PHONE_ID_SQL_EXCEPTION,
                    sqlException.getMessage(), "getDisconnectionCountFromDb SQLException : " + sqlException);
        }
        TraceLog.exitLog();
        return callCount;
    }

    /**
     * @brief Upgrades the db.
     * @param db : DB to be updated
     * @param oldVersion : old version
     * @param newVersion : new version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        //Do Nothing
    }
}
