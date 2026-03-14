/**
 * @file        UserDb.java
 * @brief       This file handles DB operations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class performs all DB functionality.
 */
public class UserDb extends SQLiteOpenHelper {

    /**
     * Contains TAG name.
     */
    private static final String TAG = UserDb.class.getSimpleName();
    /**
     * Contains DB name.
     */
    private static final String DB_NAME = DeviceServiceConstants.DB_NAME;

    /**
     * Contains UserDb instance.
     */
    private static UserDb sUserDbInstance;

    /**
     * Contains SQLiteDatabase instance.
     */
    private SQLiteDatabase mSqliteDb;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor.
     *
     * @param context Service context.
     */
    private UserDb(Context context) {
        super(context, DB_NAME, null, DeviceServiceConstants.DB_VERSION);
        mSqliteDb = getSqLiteDbInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    }

    /**
     * @brief Returns the UserDb object.
     *
     * @param context Service context.
     * @return UserDb object
     */
    public static synchronized UserDb getInstance(Context context) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "context : " + context);
        if (sUserDbInstance == null) {
            sUserDbInstance = new UserDb(context);
        }
        return sUserDbInstance;
    }

    /**
     * @brief method to close Database connection.
     */
    public synchronized void closeDb() {
        Log.i(TAG, "closeDB()");
        if (sUserDbInstance != null) {
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_USER_DB_CLOSE_DB, "NotNull",
                    " sUserDbInstance not null  : close it : purge it");
            sUserDbInstance.close();
            mSqliteDb.close();
            sUserDbInstance = null;
            mSqliteDb = null;
        } else {
            mLogUtility.warn(DeviceManagerServiceLogIds.UD_CD_SUSER_DB_INSTANCE_ALREADY_NULL_LEAVE_IT);
        }
    }

    /**
     * @brief Creates the DB.
     *
     * @param db DB object.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {

        final String createTableDeviceDetails = DeviceServiceConstants.CREATE_TABLE
                + DeviceConstants.TABLE_NAME
                + DeviceServiceConstants.OPEN_BRACES
                + DeviceServiceConstants.PRIMARY_KEY + DeviceServiceConstants.PRIMARY_KEY_AUTO_INCREMENT
                + DeviceConstants.COLUMN_DEVICE_NAME
                + DeviceServiceConstants.TEXT_NOT_NULL;
        db.execSQL(createTableDeviceDetails);
    }

    /**
     * @brief Upgrades the mSqliteDb.
     *
     * @param db         DB to be updated
     * @param oldVersion old version
     * @param newVersion new version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + DeviceConstants.TABLE_NAME);
        onCreate(db);
    }

    /**
     * @brief Method to get SQLiteDatabase instance.
     * @return SQLiteDatabase: instance of SQLiteDatabase.
     */
    private synchronized SQLiteDatabase getSqLiteDbInstance() {
        mSqliteDb = this.getWritableDatabase();
        return mSqliteDb;
    }

    /**
     * @brief Inserts the device name to DB.
     *
     * @param deviceName paired device name.
     */
    public void insertDeviceName(String deviceName) {
        SQLiteDatabase sqLiteDatabase = getSqLiteDbInstance();
        ContentValues contentValues = new ContentValues();
        contentValues.put(DeviceConstants.COLUMN_DEVICE_NAME, deviceName);
        sqLiteDatabase.insert(DeviceConstants.TABLE_NAME,
                null, contentValues);
    }
}
