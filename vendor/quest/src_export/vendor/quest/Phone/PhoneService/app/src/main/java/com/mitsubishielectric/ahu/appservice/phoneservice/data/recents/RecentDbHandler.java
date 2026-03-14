/**
 * @file        RecentDbHandler.java
 * @brief       Class used for handling the db process for recent list.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.recents;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class used for handling the database process and grouping of data for recent list.
 */
public class RecentDbHandler extends SQLiteOpenHelper {

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_DEVICEID = "deviceId =";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_SQL_EXCEPTION = "deleteRecentData SQLException : ";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_SELECT_COLUMNS = "selectColumns :";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_GROUPBY_COLUMNS = "groupByColumns :";

    /**
     * Query to select all call list from local db(RECENT_CALL_LOG) with individual calltype and limit
     */
    private static final String QUERY_SELECT_ALL_CALL_LIST =
            "SELECT %s FROM("
                    + "SELECT * FROM "
                    + "(SELECT * FROM %s WHERE %s = %s AND %s = '%s' ORDER BY %s LIMIT %s ) "
                    + "as a UNION ALL"
                    + " SELECT * FROM "
                    + "(SELECT * FROM %s WHERE %s = %s AND %s = '%s' ORDER BY %s LIMIT %s )"
                    + " as a UNION ALL "
                    + " SELECT * FROM "
                    + "(SELECT * FROM %s WHERE %s = %s AND %s = '%s' ORDER BY %s LIMIT %s ))"
                    + "a GROUP BY %s ORDER BY %s ";
    /**
     * Query to select individual call list from local db (RECENT_CALL_LOG) with  calltype and limit
     */
    private static final String QUERY_SELECT_CALL_LIST_WITH_TYPE_AND_LIMIT =
            "SELECT %s FROM("
                    + "SELECT * FROM "
                    + "(SELECT * FROM  %s WHERE %s = %s AND %s = '%s' ORDER BY %s LIMIT %s))"
                    + "a GROUP BY %s ORDER BY %s ";

    /**
     * Argument for deletion
     */
    private static final String DELETION_ARGUMENT = " = ?";

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * instance of Context
     */
    private Context mContext;

    /**
     * @brief Constructor for RecentDbHandler.
     * @param context : Context of the using class.
     */
    public RecentDbHandler(Context context) {
        super(context, PhoneServiceConstants.RECENT_DATABASE_NAME, null, PhoneServiceConstants
                .RECENT_DATABASE_VERSION);
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContext = context;
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to create local recent table.
     * @param sqLiteDatabase : Instance of SQLiteDatabase class
     */
    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        TraceLog.entryLog();
        createRecentTable(sqLiteDatabase);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create local recent table.
     * @param sqLiteDatabase : Instance of SQLiteDatabase class
     */
    private void createRecentTable(SQLiteDatabase sqLiteDatabase) {
        TraceLog.entryLog();
        final String createTableRecentCallLog = PhoneServiceConstants.CREATE_TABLE
                + PhoneServiceConstants.RECENT_TABLE_NAME
                + PhoneServiceConstants.OPEN_BRACES
                + PhoneServiceConstants.RECENT_CALL_ID + PhoneServiceConstants.PRIMARY_KEY_AUTO_INCREMENT
                + PhoneServiceConstants.RECENT_CONTACT_NUMBER_COL + PhoneServiceConstants.TEXT_TYPE
                + PhoneServiceConstants.RECENT_CONTACT_NAME_COL + PhoneServiceConstants.TEXT_TYPE
                + PhoneServiceConstants.RECENT_CALL_DATE_COL + PhoneServiceConstants.DATE_TYPE
                + PhoneServiceConstants.RECENT_CALL_DATE_TIME_COL + PhoneServiceConstants.DATE_TIME_TYPE
                + PhoneServiceConstants.RECENT_CONTACT_ID_COL + PhoneServiceConstants.TEXT_TYPE
                + PhoneServiceConstants.RECENT_DEVICE_ID_COL + PhoneServiceConstants.TEXT_TYPE
                + PhoneServiceConstants.RECENT_CALL_TYPE_COL + PhoneServiceConstants.INTEGER_TYPE;
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CREATE_TABLE_RECENT_CALL_LOG, createTableRecentCallLog);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, createTableRecentCallLog);
        try {
            if (sqLiteDatabase != null) {
                sqLiteDatabase.execSQL(createTableRecentCallLog);
            } else {
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SQLITE_DATABASE_IS_NULL,
                        "sqLiteDatabase is null");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sqLiteDatabase is null");
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("createRecentTable SQLException : ", sqlException);
            mLogerInstance.error(PhoneServiceLogIds.PS_RDBH_CREATE_RECENT_TABLE_SQL_EXCEPTION,
                    sqlException.getMessage(), "createRecentTable SQLException : " + sqlException);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to re-create local recent table on db version upgrade.
     * @param sqLiteDatabase : Instance of SQLiteDatabase class
     * @param oldVersion : Older version of the database.
     * @param newVersion : newer version of the database.
     */
    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        TraceLog.entryLog();
        final String dropRecentData = PhoneServiceConstants.DROP_TABLE
                + PhoneServiceConstants.RECENT_TABLE_NAME;

        try {
            SQLiteDatabase sqLiteDb = this.getWritableDatabase();
            sqLiteDb.execSQL(dropRecentData);
            createRecentTable(sqLiteDatabase);
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("onUpgrade SQLException : ", sqlException);
            mLogerInstance.error(PhoneServiceLogIds.PS_RDBH_ON_UPGRADE_SQL_EXCEPTION,
                    sqlException.getMessage(), "onUpgrade SQLException : " + sqlException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to delete the call log data in recent table.
     * @param deviceId : Represents the device ID value.
     */
    public void deleteRecentData(String deviceId) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_RDBH_DELETE_RECENT_DATA_DEVICE_ID,
                LOG_DEVICEID + deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId);
        String deletionCondition = PhoneServiceConstants.RECENT_DEVICE_ID_COL + DELETION_ARGUMENT;
        String selectRecentData = PhoneServiceConstants.SELECT_TABLE
                + PhoneServiceConstants.RECENT_TABLE_NAME;
        Cursor resultCursor = null;

        try {
            SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
            int deletedCount = sqLiteDatabase.delete(PhoneServiceConstants.RECENT_TABLE_NAME,
                    deletionCondition, new String[]{deviceId});
            mLogerInstance.info(PhoneServiceLogIds.PS_RDBH_DELETE_RECENT_DATA_DELETED_COUNT, deletedCount);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deleted recents Count :" + deletedCount);
            resultCursor = sqLiteDatabase.rawQuery(selectRecentData, null);

            if (resultCursor != null) {
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_COUNT, resultCursor.getCount(),
                        "Count :" + resultCursor.getCount());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Count :"
                        + resultCursor.getCount());
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog(LOG_SQL_EXCEPTION, sqlException);
            mLogerInstance.error(PhoneServiceLogIds.PS_RDBH_DELETE_RECENT_DATA_SQL_EXCEPTION,
                    sqlException.getMessage(), "deleteRecentData" + sqlException);
        } finally {
            if (resultCursor != null && !resultCursor.isClosed()) {
                resultCursor.close();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to insert data in to recent table.
     * @param contentValues : Instance of ContentValues class and used to hold call log content.
     */
    public void insertRecentData(ContentValues contentValues) {
        TraceLog.entryLog();
        long result = PhoneServiceConstants.DEFAULT_INDEX_ZERO;
        try {
            SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
            result = sqLiteDatabase.insert(PhoneServiceConstants.RECENT_TABLE_NAME, null,
                    contentValues);
            if (result == PhoneServiceConstants.INVALID_POSITION_OF_RESULT_SET) {
                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DATA_INSERTION_FAILED,
                        "Data insertion failed");
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Data insertion failed");
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Data insertion success");
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog(LOG_SQL_EXCEPTION, sqlException);
            mLogerInstance.error(PhoneServiceLogIds.PS_RDBH_INSERT_RECENT_DATA_SQL_EXCEPTION,
                    sqlException.getMessage(), "insertRecentData" + sqlException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get data from the recent table.
     * @param deviceId : Represents the device ID value.
     * @return Cursor: Database query cursor
     */
    public Cursor getRecentGroupByData(String deviceId) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_RDBH_GET_RECENT_GROUP_BY_DATA_DEVICE_ID,
                deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_DEVICEID + deviceId);
        Cursor recentResultCursor = null;
        try {
            String groupByColumns = PhoneServiceConstants.RECENT_CALL_TYPE_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER
                    + PhoneServiceConstants.RECENT_CONTACT_NUMBER_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER
                    + PhoneServiceConstants.RECENT_CALL_DATE_COL;
            String selectColumns = PhoneServiceConstants.RECENT_CONTACT_NUMBER_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER + PhoneServiceConstants.RECENT_CALL_TYPE_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER + (PhoneServiceConstants.RECENT_MAX
                    + PhoneServiceConstants.RECENT_CALL_DATE_TIME_COL + PhoneServiceConstants.CLOSE_BRACES)
                    + PhoneServiceConstants.RECENTS_DELIMITER + PhoneServiceConstants.RECENT_CALL_DATE_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER + (PhoneServiceConstants.RECENT_COUNT
                    + PhoneServiceConstants.RECENT_CONTACT_NUMBER_COL + PhoneServiceConstants.CLOSE_BRACES)
                    + PhoneServiceConstants.RECENTS_DELIMITER + PhoneServiceConstants.RECENT_CONTACT_NAME_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER
                    + PhoneServiceConstants.RECENT_CONTACT_ID_COL;
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SELECT_COLUMNS, selectColumns,
                    LOG_SELECT_COLUMNS + selectColumns);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_SELECT_COLUMNS
                    + selectColumns);
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GROUP_BY_COLUMNS, groupByColumns,
                    LOG_GROUPBY_COLUMNS + groupByColumns);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_GROUPBY_COLUMNS
                    + groupByColumns);
            String orderByColumns = PhoneServiceConstants.RECENT_CALL_DATE_TIME_COL
                    + PhoneServiceConstants.ORDER_DESC;
            SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
            String recentLimit;
            if (PhoneServiceUtilities.isWlVariant(mContext)) {
                recentLimit = PhoneServiceConstants.RECENT_LIMIT_FOR_WL;
            } else {
                recentLimit = PhoneServiceConstants.RECENT_LIMIT;
            }
            //Fetching latest 60 incoming call,60 outgoing call ,60 missed call from
            //local db RECENT_CALL_LOG and combine to single result.Group by the same result with
            //calltype,contactnumber and calldate and sorting the result by descending order of calldatetime
            String callListFetchQuery = String.format(QUERY_SELECT_ALL_CALL_LIST, selectColumns,
                    PhoneServiceConstants.RECENT_TABLE_NAME,
                    PhoneServiceConstants.RECENT_CALL_TYPE_COL, PhoneServiceConstants.INCOMING_TYPE,
                    PhoneServiceConstants.RECENT_DEVICE_ID_COL, deviceId,
                    orderByColumns, recentLimit,
                    PhoneServiceConstants.RECENT_TABLE_NAME,
                    PhoneServiceConstants.RECENT_CALL_TYPE_COL, PhoneServiceConstants.OUTGOING_TYPE,
                    PhoneServiceConstants.RECENT_DEVICE_ID_COL, deviceId,
                    orderByColumns, recentLimit,
                    PhoneServiceConstants.RECENT_TABLE_NAME,
                    PhoneServiceConstants.RECENT_CALL_TYPE_COL, PhoneServiceConstants.MISSED_TYPE,
                    PhoneServiceConstants.RECENT_DEVICE_ID_COL, deviceId,
                    orderByColumns, recentLimit, groupByColumns, orderByColumns);
            recentResultCursor = sqLiteDatabase.rawQuery(callListFetchQuery, null);
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog(LOG_SQL_EXCEPTION, sqlException);
            mLogerInstance.error(PhoneServiceLogIds.PS_RDBH_GET_RECENT_GROUP_BY_DATA_SQL_EXCEPTION,
                    sqlException.getMessage(), "getRecentGroupByData" + sqlException);
        }
        TraceLog.exitLog();
        return recentResultCursor;
    }

    /**
     * @brief This method is used to get data from the recent table by call type category.
     * @param deviceId : Represents the device ID value.
     * @param callType : Represents the callType value.
     * @return Cursor: Database query cursor
     */
    public Cursor getRecentGroupByType(String deviceId, int callType) {
        TraceLog.entryLog();
        mLogerInstance.info(PhoneServiceLogIds.PS_RDBH_GET_RECENT_GROUP_BY_DATA_DEVICE_ID,
                            deviceId);
        Cursor recentResultCursor = null;
        try {
            String groupByColumns = PhoneServiceConstants.RECENT_CALL_TYPE_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER
                    + PhoneServiceConstants.RECENT_CONTACT_NUMBER_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER
                    + PhoneServiceConstants.RECENT_CALL_DATE_COL;
            String selectColumns = PhoneServiceConstants.RECENT_CONTACT_NUMBER_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER + PhoneServiceConstants.RECENT_CALL_TYPE_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER + (PhoneServiceConstants.RECENT_MAX
                    + PhoneServiceConstants.RECENT_CALL_DATE_TIME_COL + PhoneServiceConstants.CLOSE_BRACES)
                    + PhoneServiceConstants.RECENTS_DELIMITER + PhoneServiceConstants.RECENT_CALL_DATE_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER + (PhoneServiceConstants.RECENT_COUNT
                    + PhoneServiceConstants.RECENT_CONTACT_NUMBER_COL + PhoneServiceConstants.CLOSE_BRACES)
                    + PhoneServiceConstants.RECENTS_DELIMITER + PhoneServiceConstants.RECENT_CONTACT_NAME_COL
                    + PhoneServiceConstants.RECENTS_DELIMITER + PhoneServiceConstants.RECENT_CONTACT_ID_COL;
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SELECT_COLUMNS, selectColumns,
                                LOG_SELECT_COLUMNS + selectColumns);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_SELECT_COLUMNS
                    + selectColumns);
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GROUP_BY_COLUMNS, groupByColumns,
                                LOG_GROUPBY_COLUMNS + groupByColumns);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_GROUPBY_COLUMNS
                    + groupByColumns);
            String orderByColumns = PhoneServiceConstants.RECENT_CALL_DATE_TIME_COL
                    + PhoneServiceConstants.ORDER_DESC;
            SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
            String recentLimit;
            if (PhoneServiceUtilities.isWlVariant(mContext)) {
                recentLimit = PhoneServiceConstants.RECENT_LIMIT_FOR_WL;
            } else {
                recentLimit = PhoneServiceConstants.RECENT_LIMIT;
            }
            //Fetching latest 60 call logs of specific callType from local db RECENT_CALL_LOG
            //and group by the result with calltype,contactnumber
            //and calldate and sorting the result by descending order of calldatetime
            String callListFetchQuery = String.format(QUERY_SELECT_CALL_LIST_WITH_TYPE_AND_LIMIT, selectColumns,
                    PhoneServiceConstants.RECENT_TABLE_NAME,
                    PhoneServiceConstants.RECENT_CALL_TYPE_COL, Integer.toString(callType),
                    PhoneServiceConstants.RECENT_DEVICE_ID_COL, deviceId,
                    orderByColumns, recentLimit, groupByColumns, orderByColumns);
            recentResultCursor = sqLiteDatabase.rawQuery(callListFetchQuery, null);
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getRecentGroupByType SQLException occurred while fetching Recent Call by type : ",
                                  sqlException);
            mLogerInstance.error(PhoneServiceLogIds.PS_RDBH_GET_RECENT_GROUP_BY_DATA_SQL_EXCEPTION,
                                 sqlException.getMessage(), "Exception occurred while fetching "
                                         + "Recent Call by type" + sqlException);
        }
        TraceLog.exitLog();
        return recentResultCursor;
    }

}