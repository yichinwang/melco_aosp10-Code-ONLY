/**
 * @file        PersonalAccountProvider.java
 * @brief       Files contains content provider for account database
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_MODULE_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_COUNT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_VEHICLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_FAILURE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_TRUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.RE_INITIALIZE_DB_FROM_GET_VALUE_FROM_DB_FN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.RE_INITIALIZE_DB_FROM_QUERY_FN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.RE_INITIALIZE_DB_FROM_UPDATE_FN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.RE_INITIALIZE_DB_FROM_UPDATE_SAVE_FN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_VALUE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_FIRST_RESOURCE_ID;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_SECOND_RESOURCE_ID;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.BULK_INSERT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FROM_PROVIDER;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FROM_PROVIDER_UPDATE;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Arrays;


/**
 * @Brief This class provides operations to access account database for other modules.
 */
public class PersonalAccountProvider extends ContentProvider {

    /**
     * Instance of Uri matcher
     */
    private static final UriMatcher URI_MATCHER;

    /**
     * Constant to denote failed operation
     */
    private static final int FAILED_OPERATION = -1;

    /**
     * Constant to denote cursor is empty
     */
    private static final int EMPTY_CURSOR = 0;

    /**
     * Constant to denote account data query
     */
    private static final String SELECT_ACCOUNT_DATA = "account_id=? AND module_id=? AND data_key=?";

    /**
     * Constant to denote account data query
     */
    private static final String SELECT_ACCOUNT_DATA_MODULE = "account_id=? AND module_id=?";

    /**
     * Constant to denote account details query for other modules
     */
    private static final String ACCOUNT_DETAILS_QUERY = "SELECT account_id, account_name, first_resource_id,"
            + " second_resource_id FROM account_details NATURAL JOIN avatar WHERE account_id = ?";

    /**
     * Constant to denote first index of array
     */
    private static final int FIRST_INDEX = 0;

    /**
     * Instance of SQLiteDatabase
     */
    private SQLiteDatabase mSqLiteDatabase;

    /**
     * Variable defines instance of PersonalAccountDatabase Class.
     */
    private PersonalAccountDatabase mPersonalAccountDatabaseInstance = null;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * Uri's for uri matcher
     */
    static {
        URI_MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_MEDIA, PersonalAccountServiceConstants.MODULE_MEDIA);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_PHONE, PersonalAccountServiceConstants.MODULE_PHONE);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_ACCOUNT, PersonalAccountServiceConstants.ACCOUNT_DATA);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_ANTI_THEFT, PersonalAccountServiceConstants.MODULE_ANTI_THEFT);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_CAMERA, PersonalAccountServiceConstants.MODULE_CAMERA);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_COMPASS, PersonalAccountServiceConstants.MODULE_COMPASS);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_DEAL_MODE, PersonalAccountServiceConstants.MODULE_DEAL_MODE);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_ENG_MODE, PersonalAccountServiceConstants.MODULE_ENG_MODE);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_RADIO, PersonalAccountServiceConstants.MODULE_RADIO);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_SW_UPDATE, PersonalAccountServiceConstants.MODULE_SW_UPDATE);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_VEHICLE, PersonalAccountServiceConstants.MODULE_VEHICLE);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_LAUNCHER, PersonalAccountServiceConstants.MODULE_LAUNCHER);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_MENU_BAR, PersonalAccountServiceConstants.MODULE_MENU_BAR);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_APP_DRAWER, PersonalAccountServiceConstants.MODULE_APP_DRAWER);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_STATUS_BAR, PersonalAccountServiceConstants.MODULE_STATUS_BAR);

        URI_MATCHER.addURI(PersonalAccountListenerConstants.PA_PROVIDER_NAME,
                PersonalAccountListenerConstants.PATH_NAVIGATION, PersonalAccountServiceConstants.MODULE_NAVIGATION);
    }

    /**
     * @brief Method invoked on creation of PersonalAccountProvider.
     * @return boolean : Returns the status.
     */
    @Override
    public boolean onCreate() {
        mPersonalAccountDatabaseInstance = PersonalAccountDatabase.getDatabaseInstance(getContext());
        mSqLiteDatabase = mPersonalAccountDatabaseInstance.getSqLiteDatabase();
        return mSqLiteDatabase != null;
    }

    /**
     * @brief Method used to update database.
     * @param uri : Instance of uri
     * @param values : Instance of content values.
     * @param selection : Represents selection.
     * @param selectionArgs : Represents selectionArgs
     * @return int : status of operation.
     */
    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        reInitializeDatabase(RE_INITIALIZE_DB_FROM_UPDATE_FN);
        int count = INVALID_COUNT;
        // Get module from uri matcher.
        int module = URI_MATCHER.match(uri);
        if (module != PersonalAccountServiceConstants.INVALID_MODULE && values != null) {
            String dataKey = (String) values.get(COLUMN_DATA_KEY);
            String dataValue = (String) values.get(COLUMN_DATA_VALUE);
            int activeAccountId = PersonalAccountManager
                    .getAccountManagerInstance()
                    .getActiveAccountId();
            if (activeAccountId != PersonalAccountServiceConstants.INVALID_ACCOUNT_ID) {
                boolean canUpdate = PersonalAccountProviderManager.getInstance().canUpdate();
                if (!canUpdate) {
                    saveModuleInfoLocally(module, dataKey, dataValue, activeAccountId, FROM_PROVIDER);
                    count = OPERATION_SUCCESS;
                } else {
                    try {
                        reInitializeDatabase(RE_INITIALIZE_DB_FROM_UPDATE_SAVE_FN);
                        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_PROVIDER_UPDATE_CAN_UPDATE_STATUS, true);
                        String[] selectionArguments = new String [] {String.valueOf(activeAccountId),
                                String.valueOf(module), dataKey};
                        Cursor cursor = mSqLiteDatabase
                                .query(TABLE_NAME_ACCOUNT_DATA, null, SELECT_ACCOUNT_DATA,
                                        selectionArguments, null, null,
                                        null, null);

                        if (cursor != null) {
                            if (cursor.getCount() == EMPTY_CURSOR) {
                                // insert data to account data table
                                ContentValues contentValues = new ContentValues();
                                contentValues.put(COLUMN_ACCOUNT_ID, activeAccountId);
                                contentValues.put(COLUMN_MODULE_ID, module);
                                contentValues.put(COLUMN_DATA_KEY, dataKey);
                                contentValues.put(COLUMN_DATA_VALUE, dataValue);
                                count = (int) mSqLiteDatabase.insertWithOnConflict(TABLE_NAME_ACCOUNT_DATA,
                                        null, contentValues, SQLiteDatabase.CONFLICT_REPLACE);
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_PROVIDER_UPDATE_CONTENT_VALUES, "empty cursor : " + contentValues);

                            } else {
                                //update account data table
                                ContentValues contentValues = new ContentValues();
                                contentValues.put(COLUMN_DATA_VALUE, dataValue);
                                count = mSqLiteDatabase.update(TABLE_NAME_ACCOUNT_DATA, contentValues,
                                        SELECT_ACCOUNT_DATA, selectionArguments);
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_PROVIDER_UPDATE_CONTENT_VALUES, "cursor : " + contentValues);
                            }
                            cursor.close();
                            PersonalAccountModuleInfo personalAccountModuleInfo
                                    = generatePersonalAccountModuleInfo(activeAccountId,
                                    module, dataKey, dataValue);
                            PersonalAccountProviderManager.getInstance()
                                    .checkAllModuleKeyToCloudSettings(personalAccountModuleInfo,
                                            FROM_PROVIDER_UPDATE);

                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                            .PA_PROVIDER_UPDATE_DATA,
                                    "cursor not null, key : " + dataKey + ", value :" + dataValue);
                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_PROVIDER_UPDATE_CURSOR_NULL);
                        }

                        if (getContext() != null && getContext().getContentResolver() != null) {
                            getContext().getContentResolver().notifyChange(uri, null);
                        } else {
                            mLogUtility.warn(PersonalAccountLogUtilityConstants
                                    .PA_PROVIDER_UPDATE_CONTEXT_OR_CONTENTRESOLVER_NULL);
                        }
                    } catch (IllegalStateException exception) {
                        mLogUtility.error(PersonalAccountLogUtilityConstants
                                .PA_PROVIDER_GET_UPDATE_DB_EXCEPTION, exception.getMessage());
                    }

                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_PROVIDER_UPDATE_ACCOUNT_DATA_NULL);
            }
        } else {
            count = FAILED_OPERATION;
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_PROVIDER_UPDATE_INVALID_MODULE);
        }
        return count;
    }

    /**
     * Method to store the module information locally
     * @param module Module name
     * @param dataKey Data key
     * @param dataValue Data value
     * @param activeAccountId Active account id
     */
    private synchronized void saveModuleInfoLocally(int module, String dataKey, String dataValue,
                                       int activeAccountId, String fromWhich) {
        PersonalAccountModuleInfo info = new PersonalAccountModuleInfo();
        info.setAccountId(activeAccountId);
        info.setModuleId(module);
        info.setSettingKey(dataKey);
        info.setSettingValue(dataValue);
        PersonalAccountProviderManager.getInstance().setModuleInfo(info, fromWhich, OPERATION_TRUE);
    }

    /**
     * @brief Method used to query data
     * @param uri : Instance of uri
     * @param projection : Represents columns of database.
     * @param selection : Represents selection.
     * @param selectionArgs : Represents selection arguments.
     * @param sortOrder : Represents sort order
     * @return Cursor : Instance of cursor.
     */
    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {

        reInitializeDatabase(RE_INITIALIZE_DB_FROM_QUERY_FN);
        SQLiteQueryBuilder sqLiteQueryBuilder = new SQLiteQueryBuilder();
        Cursor cursor = null;
        try {
            // Get current active account id
            int activeAccountId = PersonalAccountManager
                    .getAccountManagerInstance()
                    .getActiveAccountId();
            boolean mPersonalAccountInitializedStatus = PersonalAccountManager
                    .getAccountManagerInstance().isPersonalAccountInitialised();
            if (activeAccountId != PersonalAccountServiceConstants.INVALID_ACCOUNT_ID
                    && mPersonalAccountInitializedStatus) {
                int module = URI_MATCHER.match(uri);

                switch (module) {
                    case PersonalAccountServiceConstants.MODULE_MEDIA:
                    case PersonalAccountServiceConstants.MODULE_PHONE:
                    case PersonalAccountServiceConstants.MODULE_ANTI_THEFT:
                    case PersonalAccountServiceConstants.MODULE_APP_DRAWER:
                    case PersonalAccountServiceConstants.MODULE_CAMERA:
                    case PersonalAccountServiceConstants.MODULE_COMPASS:
                    case PersonalAccountServiceConstants.MODULE_DEAL_MODE:
                    case PersonalAccountServiceConstants.MODULE_ENG_MODE:
                    case PersonalAccountServiceConstants.MODULE_LAUNCHER:
                    case PersonalAccountServiceConstants.MODULE_MENU_BAR:
                    case PersonalAccountServiceConstants.MODULE_RADIO:
                    case PersonalAccountServiceConstants.MODULE_STATUS_BAR:
                    case PersonalAccountServiceConstants.MODULE_SW_UPDATE:
                    case PersonalAccountServiceConstants.MODULE_NAVIGATION:
                    case PersonalAccountServiceConstants.MODULE_VEHICLE:

                        Cursor moduleCursor = PersonalAccountProviderManager
                                .getInstance().getModuleInfo(selectionArgs, activeAccountId, module);
                        String moduleCursorValue;
                        if (moduleCursor != null) {
                            if (selectionArgs != null) {
                                String selectionArgument = selectionArgs[FIRST_INDEX];
                                moduleCursorValue = "moduleCursor != null , module: "
                                        + module + "  activeAccountId: " + activeAccountId
                                        + " selectionArgument: " + selectionArgument;
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                                .PA_PROVIDER_QUERY_MODULE_CURSOR_VALUE,
                                        moduleCursorValue);
                            } else {
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_PROVIDER_CURSOR_QUERY_SELECTN_ARG_NULL);
                            }
                            cursor = moduleCursor;
                        } else {
                            cursor = getValueFromDb(URI_MATCHER.match(uri), sqLiteQueryBuilder,
                                    activeAccountId,
                                    selectionArgs);
                            if (cursor != null) {
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_PROVIDER_QUERY_CURSOR_FROM_DB_NOT_NULL);
                            } else {
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_PROVIDER_QUERY_CURSOR_FROM_DB_NULL);
                            }
                        }
                        break;

                    case PersonalAccountServiceConstants.ACCOUNT_DATA:
                        cursor = getCursorAccountDetails(activeAccountId);
                        break;
                    default:
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_PROVIDER_QUERY_UNKNOWN_URI_MATCHER);
                        break;
                }

            } else {
                int module = URI_MATCHER.match(uri);
                String selectionArgument = "";
                if (selectionArgs != null) {
                    selectionArgument = selectionArgs[FIRST_INDEX];
                }

                String info = "activeAccountData is null , module:"
                        + module + "key :" + selectionArgument
                        + "initializedStatus" + mPersonalAccountInitializedStatus;
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_QUERY_DATA_NULL_DETAILS, info);
            }
        } catch (NullPointerException nullPointerException) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_CURSOR_QUERY_NULLPOINTER_EXCEPTION);
        }
        return cursor;
    }

    /**
     * @brief Method used to get account details like active account id, account name and resource id.
     * @param activeAccountId : Active account id.
     * @return Cursor : Account data cursor.
     */
    private Cursor getCursorAccountDetails(int activeAccountId) {
        Cursor cursor;
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PROVIDER_GET_CURSOR_ACCOUNT_DETAILS_ACTIVE_ID, activeAccountId);

        if (activeAccountId != INVALID_ACCOUNT_ID) {
            String[] selectionArguments = new String[]{String.valueOf(activeAccountId)};
            cursor = mSqLiteDatabase.rawQuery(ACCOUNT_DETAILS_QUERY, selectionArguments, null);
            if (cursor != null && cursor.moveToFirst()) {
                int accountId = cursor.getInt(cursor.getColumnIndex(COLUMN_ACCOUNT_ID));
                String firstResourceId = cursor.getString(cursor.getColumnIndex(COLUMN_FIRST_RESOURCE_ID));
                String secondResourceId = cursor.getString(cursor.getColumnIndex(COLUMN_SECOND_RESOURCE_ID));

                String info = "Account id : " + accountId
                        + ", firstResourceId : " + firstResourceId
                        + ", secondResourceId : " + secondResourceId;
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_GET_CURSOR_ACCOUNT_DETAILS_ACCOUNT_NAME, info);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_GET_CURSOR_ACCOUNT_DETAILS_CURSOR_NULL);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_GET_CURSOR_ACCOUNT_DETAILS_ACCOUNT_ID_NULL);
            cursor = null;
        }
        return cursor;
    }

    /**
     * @brief Method to get type
     * @param uri : Instance of uri.
     * @return String : Returns the type.
     */
    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }

    /**
     * @brief Method for insertion.
     * @param uri : Instance of uri.
     * @param values : Instance of content values.
     * @return Uri : Instance of Uri.
     */
    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        return null;
    }

    /**
     * @brief Method for deletion.
     * @param uri : Instance of uri.
     * @param selection : Represents the selection.
     * @param selectionArgs : Represents the selection arguments.
     * @return int : returns status of operation.
     */
    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        getContext().getContentResolver().notifyChange(uri, null);
        return 0;
    }

    /**
     * @Brief Method to get values from database.
     * @param module : Represents module.
     * @param sqLiteQueryBuilder : Instance of SQLiteQueryBuilder.
     * @param activeAccountId : active account id.
     * @param selectionArgs : Represents selection arguments.
     * @return Cursor : Instance of cursor.
     */
    private Cursor getValueFromDb(int module, SQLiteQueryBuilder sqLiteQueryBuilder,
                                  int activeAccountId, String[] selectionArgs) {
        Cursor cursor = null;
        String info = "getValueFromDb module: "
                + module + ";activeAccountId: " + activeAccountId
                + ";selectionArgs: " + Arrays.toString(selectionArgs);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PROVIDER_GET_VALUE_FROM_DB_SELECTION_ARGS, info);
        reInitializeDatabase(RE_INITIALIZE_DB_FROM_GET_VALUE_FROM_DB_FN);
        try {
            if (selectionArgs != null) {
                String selectionArgument = selectionArgs[FIRST_INDEX];
                // get value from account data
                sqLiteQueryBuilder.setTables(TABLE_NAME_ACCOUNT_DATA);
                String[] selectionArguments = new String[]{String.valueOf(activeAccountId),
                        String.valueOf(module), selectionArgument};
                cursor = sqLiteQueryBuilder.query(mSqLiteDatabase, new String[]{COLUMN_DATA_VALUE},
                        SELECT_ACCOUNT_DATA, selectionArguments, null, null, null);
            } else {
                if (module == MODULE_VEHICLE) {
                    sqLiteQueryBuilder.setTables(TABLE_NAME_ACCOUNT_DATA);
                    String[] selectionArguments = new String[]{String.valueOf(activeAccountId),
                            String.valueOf(module)};

                    String logInfo = "module == MODULE_VEHICLE , selectionArgs is null"
                            + " selectionQuery : " + SELECT_ACCOUNT_DATA_MODULE;
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_GET_VALUE_FROM_DB_LOG_INFO, logInfo);
                    cursor = sqLiteQueryBuilder.query(mSqLiteDatabase, new String[]{COLUMN_DATA_VALUE},
                            SELECT_ACCOUNT_DATA_MODULE, selectionArguments, null, null, null);
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_GET_VALUE_FROM_DB_SELECTION_ARGS_NULL);
                    cursor = null;
                }
            }
        } catch (IllegalStateException exception) {
            mLogUtility.error(PersonalAccountLogUtilityConstants.PA_PROVIDER_GET_VALUE_FROM_DB_EXCEPTION,
                    exception.getMessage());
        }
        return cursor;
    }

    @Override
    public int bulkInsert(@NonNull Uri uri, @NonNull ContentValues[] values) {
        // Insert content values to temp list
        int count = OPERATION_FAILURE;
        int module = URI_MATCHER.match(uri);
        ContentValues[] moduleValues = Arrays.copyOf(values, values.length);
        String bulkInsertInfo = "Module : " + module
                + " ; bulk insert ContentValues  size : " + moduleValues.length;
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PROVIDER_BULK_INSERT_LOG_INFO, bulkInsertInfo);
        if (module != PersonalAccountServiceConstants.INVALID_MODULE) {
            int activeAccountId = PersonalAccountManager
                    .getAccountManagerInstance()
                    .getActiveAccountId();
            for (int i = 0; i < moduleValues.length; i++) {
                ContentValues val = moduleValues[i];
                String dataKey = (String) val.get(COLUMN_DATA_KEY);
                String dataValue = (String) val.get(COLUMN_DATA_VALUE);
                if (activeAccountId != PersonalAccountServiceConstants.INVALID_ACCOUNT_ID) {
                    boolean canUpdate = PersonalAccountProviderManager.getInstance().canUpdate();
                    if (!canUpdate) {
                        saveModuleInfoLocally(module, dataKey, dataValue, activeAccountId, BULK_INSERT);
                        count++;
                    }
                }
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_BULK_INSERT_INVALID);
        }
        return count;
    }


    /**
     * @Brief Method to reInitializeDatabase if database is closed.
     * @param fromWhichFn it is used for which fn is reInitializing the db
     */
    private void reInitializeDatabase(String fromWhichFn) {
        if (!mSqLiteDatabase.isOpen()) {
            String databaseNotOpened = "Provider PersonalAccountDatabase not opened from " + fromWhichFn;
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_UPDATE_DATABASE_NOT_OPENED, databaseNotOpened);
            mPersonalAccountDatabaseInstance = PersonalAccountDatabase.getDatabaseInstance(getContext());
            mSqLiteDatabase = mPersonalAccountDatabaseInstance.getSqLiteDatabase();
        }
    }

    /**
     * @brief generating PersonalAccountModuleInfo object
     * @param accountId id of an account
     * @param moduleId id of a module
     * @param key dataKey
     * @param value dataValue
     * @return personalAccountModuleInfo
     */
    private PersonalAccountModuleInfo generatePersonalAccountModuleInfo(int accountId,
                                                                        int moduleId,
                                                                        String key,
                                                                        String value) {
        PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
        personalAccountModuleInfo.setAccountId(accountId);
        personalAccountModuleInfo.setModuleId(moduleId);
        personalAccountModuleInfo.setSettingKey(key);
        personalAccountModuleInfo.setSettingValue(value);
        return personalAccountModuleInfo;
    }

}
