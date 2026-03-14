/**
 * @file      RadioServiceDatabase.java
 * @brief     Database class to create the database and all the tables required in Radio Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief This is the database class for radio which creates all the tables in radio.
 */
public class RadioServiceDatabase extends SQLiteOpenHelper {

    /**
     * Member constant for keeping database name
     */
    private static final String DB_NAME = "RadioDatabase";

    /**
     * Member constant for keeping database version
     */
    private static final int DB_VERSION = 1;

    /**
     * Member variable for keeping the instance of RadioServiceDatabase
     */
    private static RadioServiceDatabase sRadioServiceDatabase;

    /**
     * Member variable for keeping the instance of PtyTable.
     */
    private final PtyTable mPtyTable;

    /**
     * @brief RadioServiceDatabase private constructor
     * @param context : Application context
     */
    private RadioServiceDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        mPtyTable = new PtyTable(context);
    }

    /**
     * @brief Method to get SQLiteDatabase instance.
     * @return SQLiteDatabase: instance of SQLiteDatabase.
     */
    public static synchronized SQLiteDatabase getSqLiteDbInstance() {
        SQLiteDatabase sSqLiteDatabase;
        sSqLiteDatabase = sRadioServiceDatabase.getWritableDatabase();
        return sSqLiteDatabase;
    }

    /**
     * @brief  This method is called to get the instance of RadioServiceDatabase
     * @return RadioServiceDatabase: return the RadioServiceDatabase instance
     */
    public static synchronized RadioServiceDatabase
                               getRadioServiceDatabaseInstance(Context context) {
        TraceLog.entryLog();
        if (sRadioServiceDatabase == null) {
            synchronized (RadioServiceDatabase.class) {
                if (sRadioServiceDatabase == null) {
                    sRadioServiceDatabase = new RadioServiceDatabase(context);
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioServiceDatabase instance is not null");
        }
        TraceLog.exitLog();
        return sRadioServiceDatabase;
    }

    /**
     * @brief Method to create the database.
     * @param db : Database instance.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        mPtyTable.createTable(db);
    }

    /**
     * @brief Method to upgrade database.
     * @param db : Db instance.
     * @param oldVersion : Old database version.
     * @param newVersion : New database version.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        TraceLog.entryLog();
        mPtyTable.dropTable(db);
        onCreate(db);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the PtyTable table reference.
     * @return PtyTable: Instance of PtyTable.
     */
    public PtyTable getPtyTable() {
        return mPtyTable;
    }

    /**
     * @brief Method to close SQLiteDatabase connection.
     */
    public void closeDb() {
        TraceLog.entryLog();
        sRadioServiceDatabase.close();
        TraceLog.exitLog();
    }
}
