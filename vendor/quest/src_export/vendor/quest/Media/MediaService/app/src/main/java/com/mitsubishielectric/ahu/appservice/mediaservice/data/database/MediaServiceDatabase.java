/**
 * @file      MediaServiceDatabase.java
 * @brief     MediaServiceDatabase defines database and creates it
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Lincy Babu
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief MediaServiceDatabase defines database and creates it
 */
public class MediaServiceDatabase extends SQLiteOpenHelper {

    /**
     * Member constant for DB name
     */
    private static final String DB_NAME = "MediaDatabase";

    /**
     * Member constant for DB version
     */
    private static final int DB_VERSION = 2;

    /**
     * Member variable to store object of SourceStateTable
     */
    private final SourceStateTable mSourceStateTable;

    /**
     * Member variable to store instance of DiagDataTable
     */
    private DiagDataTable mDiagDataTable;


    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief MediaServiceDatabase Constructor
     * @param context : Application context
     */
    public MediaServiceDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_CONSTRUCTOR);
        mSourceStateTable = new SourceStateTable(this);
        mDiagDataTable = new DiagDataTable(this);
    }

    /**
     * @brief Method for the first time Database creation
     * @param db : database instance
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_CREATE);
        mSourceStateTable.createTable(db);
        mDiagDataTable.createTable(db);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for the Database upgrading
     * @param db : db instance
     * @param oldVersion : old database version
     * @param newVersion : new database version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_DB_UPGRADE, new Integer[]{oldVersion, newVersion});
        onCreate(db);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for getting the source state table reference
     * @return SourceStateTable : object of SourceStateTable
     */
    public SourceStateTable getSourceStateTable() {
        return mSourceStateTable;
    }

    /**
     * @brief Method for getting the Diag Data Table reference
     * @return DiagDataTable : object of DiagDataTable
     */
    public DiagDataTable getDiagDataTable() {
        return mDiagDataTable;
    }
}
