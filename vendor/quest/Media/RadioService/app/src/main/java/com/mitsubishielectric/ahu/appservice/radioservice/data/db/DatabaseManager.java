/**
 * @file      DatabaseManager.java
 * @brief     This is the wrapper class through which other class access
 *            the database and tables in Radio.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.db;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This is the intermediate class between database and other classes
 *        for database related operations.
 */
public class DatabaseManager {
    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    private static DatabaseManager sDatabaseManager;

    /**
     * Member variable for keeping the instance of PtyTable.
     */
    private PtyTable mPtyTable;

    /**
     * Member variable for keeping the instance of PtyTable.
     */
    private DatabaseManager() {

    }

    /**
     * @brief  This method is called for getting the DatabaseManager instance
     * @return DatabaseManager : return the DatabaseManager instance
     */
    public static synchronized DatabaseManager getDatabaseManagerInstance() {
        TraceLog.entryLog();
        if (sDatabaseManager == null) {
            synchronized (DatabaseManager.class) {
                if (sDatabaseManager == null) {
                    sDatabaseManager = new DatabaseManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "DatabaseManager instance is not null");
        }
        TraceLog.exitLog();
        return sDatabaseManager;
    }

    /**
     * @brief Method to create the radio database.
     * @param context : Application context
     */
    public void initDb(Context context) {
        // To get the RadioServiceDatabase instance
        RadioServiceDatabase radioServiceDatabase
                = RadioServiceDatabase.getRadioServiceDatabaseInstance(context);
        mPtyTable = radioServiceDatabase.getPtyTable();
    }

    /**
     * @brief Method to get the Program type item with id.
     * @param ptyCode : Program type code.
     * @return PtyInfo : Program type item.
     */
    public PtyInfo getPtyInfo(int ptyCode) {
        return mPtyTable.getPtyInfo(ptyCode);
    }
}