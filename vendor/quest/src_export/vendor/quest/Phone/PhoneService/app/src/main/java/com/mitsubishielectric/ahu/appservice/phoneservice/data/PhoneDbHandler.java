/**
 * @file        PhoneDbHandler.java
 * @brief       Sqlite helper class to manage Phone DB.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sandhya V K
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
public class PhoneDbHandler extends SQLiteOpenHelper {

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_DISCONNECTION_EXCEPTION = "getDisconnectionCountFromDb SQLException : ";

    /**
     * Contains DB name.
     */
    private static final String DB_NAME = PhoneServiceConstants.PHONE_DB_NAME;

    /**
     * Contains Query to create total Phone book downloaded.
     */
    private static final String QUERY_CREATE_PHONEBOOK_SIZE_TABLE =
            "create table %s(%s INTEGER , %s VARCHAR UNIQUE, %s INTEGER)";

    /**
     * Contains query to get maxPhoneId from db.
     */
    private static final String QUERY_GET_MAX_ID_FROM_PHONEBOOK_COUNT
            = "SELECT MAX (%s) FROM %s";

    /**
     * Contains query to check phone book count in db.
     */
    private static final String QUERY_GET_PHONEBOOK_COUNT
            = "SELECT * FROM %s ORDER BY %s DESC LIMIT %s";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * PhoneDbHandler instance
     */
    private static PhoneDbHandler sInstance;

    /**
     *  Instance of SQLiteDatabase.
     */
    private SQLiteDatabase mSqLiteDatabase;


    /**
     * @brief PhoneDbHandler default Constructor
     * @param context : Context Instance
     */
    private PhoneDbHandler(Context context) {
        super(context, DB_NAME, null, PhoneServiceConstants.PHONE_DB_VERSION);
        mSqLiteDatabase = getSqLiteDbInstance();
    }

    /**
     * @brief  To get the instance of PhoneDbHandler.
     * @return PhoneDbHandler: PhoneDbHandler instance.
     */
    public static synchronized PhoneDbHandler getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PhoneDbHandler(context);
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_PDBH_SINSTANCE_IS_NOT_NULL,
                    "PhoneDbHandler sInstance is not null",
                    "PhoneDbHandler sInstance is not null");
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
     * @brief Method to close SQLiteDatabase connection.
     */
    public void closeDb() {
        TraceLog.entryLog();
        mSqLiteDatabase.close();
        TraceLog.exitLog();
    }

    /**
     * @brief Creates the DB.
     * @param db : DB object.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createDisconnectionCounterTableQuery = String
                .format(QUERY_CREATE_PHONEBOOK_SIZE_TABLE,
                        PhoneServiceConstants.TABLE_NAME_PHONEBOOK_COUNT,
                        PhoneServiceConstants.COLUMN_PHONE_ID,
                        PhoneServiceConstants.COLUMN_DEVICE_ID,
                        PhoneServiceConstants.COLUMN_PHONEBOOK_COUNT
                );
        db.execSQL(createDisconnectionCounterTableQuery);
    }

    /**
     * @brief This method will add PhoneBook count to db
     * @param  phoneId : Integer Phone ID
     * @param deviceId : String device id
     * @param  count :  Integer PhoneBook count
     */
    public void addPhoneBookCount(int phoneId, String deviceId, int count) {
        TraceLog.entryLog();
        long result = 0;
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(PhoneServiceConstants.COLUMN_PHONE_ID, phoneId);
            contentValues.put(PhoneServiceConstants.COLUMN_DEVICE_ID, deviceId);
            contentValues.put(PhoneServiceConstants.COLUMN_PHONEBOOK_COUNT, count);
            SQLiteDatabase database = getSqLiteDbInstance();
            if (database.isOpen()) {
                result = database.insertWithOnConflict(PhoneServiceConstants.TABLE_NAME_PHONEBOOK_COUNT,
                        null, contentValues, SQLiteDatabase.CONFLICT_IGNORE);
                if (result == PhoneServiceConstants.CONST_INSERT_ERROR) {
                    database.update(PhoneServiceConstants.TABLE_NAME_PHONEBOOK_COUNT,
                            contentValues, PhoneServiceConstants.COLUMN_DEVICE_ID
                                    + PhoneServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("addPhoneBookCount SQLException : ", sqlException);
            sLogerInstance.error(PhoneServiceLogIds.PS_PDBH_ADD_PHONE_BOOK_COUNT_SQL_EXCEPTION,
                    sqlException.getMessage(), "addPhoneBookCount SQLException : " + sqlException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Creates Query for Max PhoneId from the db
     * @return int : return Max PhoneId
     */
    public int getMaxPhoneId() {
        int maxPhoneId = PhoneConstants.DEFAULT_INITIALIZE_VALUE;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            if (database.isOpen()) {
                String query = String.format(QUERY_GET_MAX_ID_FROM_PHONEBOOK_COUNT,
                        PhoneServiceConstants.COLUMN_PHONE_ID,
                        PhoneServiceConstants.TABLE_NAME_PHONEBOOK_COUNT);
                try (Cursor cursor = database.rawQuery(query, null)) {
                    if (cursor != null && !cursor.isClosed()) {
                        while (cursor.moveToNext()) {
                            maxPhoneId = cursor.getInt(PhoneServiceConstants.ARRAY_INDEX_ZERO);
                        }
                        cursor.close();
                    }
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog(LOG_DISCONNECTION_EXCEPTION, sqlException);
            sLogerInstance.error(PhoneServiceLogIds.PS_PDBH_GET_MAX_PHONE_ID_SQL_EXCEPTION,
                    sqlException.getMessage(), LOG_DISCONNECTION_EXCEPTION + sqlException);
        }
        TraceLog.exitLog();
        return maxPhoneId;
    }

    /**
     * @brief Creates Query for disconnection count from the db
     * @return int[] : return phoneBook Count
     */
    public int[] getPhoneBookCountFromDb() {
        int[] countArray = new int[PhoneServiceConstants.ROW_LIMIT_TABLE];
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            if (database.isOpen()) {
                int index = 0;
                String query = String.format(QUERY_GET_PHONEBOOK_COUNT,
                        PhoneServiceConstants.TABLE_NAME_PHONEBOOK_COUNT,
                        PhoneServiceConstants.COLUMN_PHONE_ID, PhoneServiceConstants.ROW_LIMIT_TABLE);
                try (Cursor cursor = database.rawQuery(query, null)) {
                    if (cursor != null && !cursor.isClosed()) {
                        while (cursor.moveToNext()) {
                            countArray[index] = cursor.getInt(cursor
                                    .getColumnIndex(PhoneServiceConstants.COLUMN_PHONEBOOK_COUNT));
                            index++;
                        }
                        cursor.close();
                    }
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog(LOG_DISCONNECTION_EXCEPTION, sqlException);
            sLogerInstance.error(PhoneServiceLogIds.PS_PDBH_GET_PHONE_BOOK_COUNT_FROM_DB_SQL_EXCEPTION,
                    sqlException.getMessage(),
                    LOG_DISCONNECTION_EXCEPTION + sqlException);
        }
        TraceLog.exitLog();
        return countArray;
    }

    /**
     * @brief Upgrades the db.
     * @param db : DB to be updated
     * @param oldVersion : old version
     * @param newVersion : new version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        //Do nothing
    }

    /**
     * @param deviceId : Device address whose entry has to be deleted
     *                  CACDF-2140- delete phoneBook data from the DB
     * @brief Function used to delete phone data of the specified device
     */
    public void deletePhoneData(String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null) {
            SQLiteDatabase database = getSqLiteDbInstance();
            if (database.isOpen()) {
                int rowsDeleted = database.delete(PhoneServiceConstants.TABLE_NAME_PHONEBOOK_COUNT,
                        PhoneServiceConstants.COLUMN_DEVICE_ID + "='" + deviceId + "'", null);
                sLogerInstance.info(PhoneServiceLogIds.PS_PDBH_DELETE_PHONE_DATA_DEVICE_ID,
                        deviceId, "deviceId" + deviceId);
                sLogerInstance.info(PhoneServiceLogIds.PS_PDBH_DELETE_PHONE_DATA_ROWS_DELETED,
                        rowsDeleted, "rowsDeleted" + rowsDeleted);
            }
        }
        TraceLog.exitLog();
    }
}
