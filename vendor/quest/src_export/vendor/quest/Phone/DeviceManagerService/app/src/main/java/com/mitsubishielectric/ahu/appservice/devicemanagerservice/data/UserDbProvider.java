/**
 * @file        UserDbProvider.java
 * @brief       This file shares DB as content provider.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class shares the DB to other applications via content provider.
 * @author Keerthy. S
 * @version 1.0
 */
public class UserDbProvider extends ContentProvider {

    /**
     * Authority string for content provider.
     */
    private static final String AUTHORITY = DeviceConstants.DB_AUTHORITY;

    /**
     * URI matcher for content provider.
     */
    private static final UriMatcher URI_MATCHER;

    /**
     * Initialises the URI matcher.
     */
    static {
        URI_MATCHER = new UriMatcher(UriMatcher.NO_MATCH);
        URI_MATCHER.addURI(AUTHORITY, DeviceConstants.DB_PATH, 0);
    }

    /**
     * To access DB.
     */
    private UserDb mUserDb;

    /**
     * @brief Returns the DB access status
     *
     * @return status of DB access.
     */
    @Override
    public boolean onCreate() {
        TraceLog.entryLog();
        return true;
    }

    /**
     * @brief Returns the query that can be used to fetch data from DB.
     *
     * @param uri           table name
     * @param projection    column
     * @param selection     selection criteria
     * @param selectionArgs arguments to be selected
     * @param sortOrder     sorting order
     * @return query to access DB.
     */
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {

        Cursor cursor = null;
        if (mUserDb != null) {
            SQLiteDatabase db = mUserDb.getWritableDatabase();
            SQLiteQueryBuilder sqLiteQueryBuilder = new SQLiteQueryBuilder();
            sqLiteQueryBuilder.setTables(DeviceConstants.TABLE_NAME);
            cursor = sqLiteQueryBuilder.query(db, projection, selection, selectionArgs,
                    null, null, null);
        }
        return cursor;
    }

    /**
     * @brief Returns type
     *
     * @param uri uri to access DB.
     * @return type.
     */
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }

    /**
     * @brief Inserts values to DB.
     *
     * @param uri uri to access DB.
     * @param values to set in DB.
     * @return uri.
     */
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        return null;
    }

    /**
     * @brief Deletes values from DB.
     *
     * @param uri uri to access DB.
     * @param selection selection clause.
     * @param selectionArgs selection arguments.
     * @return status.
     */
    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        return 0;
    }

    /**
     * @brief Updates DB.
     *
     * @param uri uri to access DB.
     * @param values values to update in DB.
     * @param selection selection clause.
     * @param selectionArgs selection arguments.
     * @return status.
     */
    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        return 0;
    }
}
