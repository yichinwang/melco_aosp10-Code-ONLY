///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    DatabaseOpenHelper.java
/// @brief   The class of manager sqlite datebase.
/// @details The class of manager sqlite datebase.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-14
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-14                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.database.DbDeviceManager;

import java.util.LinkedList;

/**
 * The class of manager sqlite datebase.
 */

public class DatabaseOpenHelper extends SQLiteOpenHelper {

    private static DatabaseOpenHelper mDatabaseOpenHelper;

    /**
     * The name of database.
     */
    public static final String DATABASE_NAME = "DB_SMART_PROJECTION";
    public static final String COLUMN_TYPE_TEXT = "TEXT";
    public static final String COLUMN_TYPE_INTEGER = "INT";
    public static final String COLUMN_TYPE_NUMBER = "NUM";
    public static final String COLUMN_TYPE_BLOB = "BLOB";

    /**
     * The first db version,add 20180614.
     */
    public static final int DB_VERSION_0 = 1;

    private LinkedList<Integer> mDbVersionList;


    private DatabaseOpenHelper(Context context) {
        this(context, DATABASE_NAME, null, DB_VERSION_0);
        mDbVersionList = new LinkedList<Integer>();
        mDbVersionList.add(new Integer(DB_VERSION_0));
    }

    /**
     * Construction method.
     *
     * @param context Context object.
     * @param name    Database name.
     * @param factory SQLiteDatabase.CursorFactory object.
     * @param version Database version.
     */
    private DatabaseOpenHelper(Context context, String name,
                               SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }


    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        if (sqLiteDatabase != null) {
            //Create device db.
            DbDeviceManager.getInstance().createTable(sqLiteDatabase);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

    }

    /**
     * Returns the DatabaseOpenHelper object.
     *
     * @return DatabaseOpenHelper object.
     */
    public static synchronized DatabaseOpenHelper getInstance(Context context) {
        if (mDatabaseOpenHelper == null) {
            mDatabaseOpenHelper = new DatabaseOpenHelper(context);
        }
        return mDatabaseOpenHelper;
    }

    /**
     * Returns version list.
     *
     * @return version list.
     */
    public LinkedList<Integer> getDbVersionList() {
        return mDbVersionList;
    }

    /**
     * Return max db verison.
     *
     * @return Max db version.
     */
    public int getMaxVersion() {
        int version = DB_VERSION_0;
        if (mDbVersionList != null) {
            version = mDbVersionList.peek();
        }
        return version;
    }
}
