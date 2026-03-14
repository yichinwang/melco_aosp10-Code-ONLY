/**
 * @file        ContactsImageProvider.java
 * @brief       Files contains content provider for contact image.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   This class used for storing contact image.
 */
public class ContactsImageProvider extends ContentProvider {

    /**
     * Instance of UriMatcher.
     */
    private static UriMatcher sUriMatcher;

    /**
     * Instance of logdog utility
     */
    private static LogUtility sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    static {
        sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
        sUriMatcher.addURI(PhoneConstants.CONTACTS_IMAGE_PROVIDER_AUTHORITY,
                PhoneConstants.CONTACTS_IMAGE_PROVIDER_CONTENT_PATH,
                PhoneConstants.CONTACTS_IMAGE_PROVIDER_CODE);
    }

    /**
     * Instance of ContactsDbHelper.
     */
    private ContactsDbHelper mContactsDb;

    /**
     * @brief Method used for setting ContactsDbHelper.
     */
    private void setContactsDbHelper() {
        TraceLog.entryLog();
        if (getContext() != null && getContext().getApplicationContext() != null) {
            mContactsDb = ContactsDbHelper.getDbInstance(getContext().getApplicationContext());
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.PS_CIP_SET_CONTACT_DB_HELPER_CONTEXT_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked on creation of ContactsImageProvider.
     * @return boolean : Returns the status.
     */
    @Override
    public boolean onCreate() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Method used for querying the contact image.
     * @param uri : Instance of Uri.
     * @param projection : Represents the projection type.
     * @param selection : Represents the selection value.
     * @param selectionArgs : Represents the selection arguments.
     * @param sortOrder : Represents the sort order.
     * @return Cursor : Returns the cursor.
     */
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        Cursor cursor = null;
        setContactsDbHelper();
        if (mContactsDb != null) {
            SQLiteDatabase db = mContactsDb.getSqLiteDbInstance();
            SQLiteQueryBuilder queryBuilder = new SQLiteQueryBuilder();
            queryBuilder.setTables(PhoneServiceConstants.TableName.DATA);
            cursor = queryBuilder.query(db, projection, selection,
                    selectionArgs, null, null, sortOrder);
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.PS_CIP_QUERY_DBHELPER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mContactsDb is null");
        }
        return cursor;
    }

    /**
     * @brief Method used for getting the type.
     * @param uri : Instance of Uri.
     * @return String : Returns the type.
     */
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return PhoneConstants.CONTACTS_CURSOR + PhoneConstants.CONTACTS_IMAGE_PROVIDER_AUTHORITY
                + PhoneConstants.DOT_SYMBOL + PhoneConstants.CONTACTS_IMAGE_PROVIDER_CONTENT_PATH;
    }

    /**
     * @brief Method used for insertion.
     * @param uri : Instance of Uri.
     * @param values : Instance of ContentValues.
     * @return Uri : Returns the Uri.
     */
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        return null;
    }

    /**
     * @brief Method used for deletion.
     * @param uri : Instance of Uri.
     * @param selection : Represents the selection.
     * @param selectionArgs : Represents the selection arguments.
     * @return int : Returns the count.
     */
    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        return PhoneServiceConstants.COUNT_ZERO;
    }

    /**
     * @brief Method used for updation.
     * @param uri : Instance of Uri.
     * @param values : Instance of ContentValues.
     * @param selection : Represents the selection.
     * @param selectionArgs : Represents the selection arguments.
     * @return int : Returns the count.
     */
    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        return PhoneServiceConstants.COUNT_ZERO;
    }
}
