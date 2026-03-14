/**
 * @file        PersonalAccountDatabase.java
 * @brief       This class handles all account database operations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.AVATAR_TYPE_COLOR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CATEGORY_TYPE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_ACCOUNT_DATA_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_ACCOUNT_DATA_DATA_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_ACCOUNT_DATA_DATA_VALUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_ACCOUNT_DATA_MODULE_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_ACCOUNT_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_AVATAR_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_AVATAR_TYPE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_CPA_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_MEMORY_SEAT_POSITION;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_MODULE_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_POPUP_SIZE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_TUTORIAL_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CREATE_ACCOUNT_DATA_TABLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CREATE_ACCOUNT_DETAILS_TABLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CREATE_AVATAR_TABLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CREATE_CLOUD_ACCOUNT_DATA_TABLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATABASE_NAME;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATABASE_VERSION;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_EIGHT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FIVE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_FOUR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_SEVEN;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_SIX;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_THREE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DB_FAILURE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_AVATAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_AVATAR_TWO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_MEMORY_SEAT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_POP_UP_SIZE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DEFAULT_SECOND_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.FIRST_MEMORY_SEAT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_EVENT_STATUS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_LANG_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.LANGUAGE_KEY;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_MEDIA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_RADIO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.NO_MEMORY_SEAT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_FAILURE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_FALSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_TRUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.STARTING_INDEX_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_ACCOUNT_DETAILS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_AVATAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_CLOUD_ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TEXT_ICONS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TEXT_VALUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.VALET_ACCOUT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.WL_ACCOUNT_COUNT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.WL_SECOND_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_ACCOUNT_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_CATEGORY_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_CATEGORY_TYPE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_VALUE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_FIRST_RESOURCE_ID;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_SECOND_RESOURCE_ID;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.CONNECTED_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.CUSTOM_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.DEFAULT_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.TUTORIAL_COMPLETED;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;



/**
 * @brief PersonalAccountDatabase handles all personal account database operations.
 */
public class PersonalAccountDatabase extends SQLiteOpenHelper {

    /**
     * Constant to indicate invalid avatar id
     */
    private static final int INVALID_AVATAR_ID = 0;

    /**
     * Constant to indicate cursor starting index.
     */
    private static final int FIRST_INDEX = 0;

    /**
     * Queries related to insert values into account details table
     */
    private static final String QUERY_INSERT_ACCOUNT_TABLE
            = "INSERT INTO " + TABLE_NAME_ACCOUNT_DETAILS + "(account_id, account_name, avatar_id,"
            + " popup_size, memory_seat_position, account_status,"
            + " tutorial_status, cpa_status) VALUES ( ?, ?, ?, ?, ?, ?, ? ,?)";

    /**
     * Queries related to get max count
     */
    private static final String QUERY_TO_GET_MAX_COUNT = "SELECT MAX( memory_seat_position ) FROM account_details";

    /**
     * Queries related to get account count
     */
    private static final String QUERY_TO_GET_ACCOUNT_COUNT = "SELECT COUNT (*) FROM " + TABLE_NAME_ACCOUNT_DETAILS;

    /**
     * Queries related to alter account with tutorial
     */
    private static final String QUERY_TO_ALTER_ACCOUNT_TUTORIAL = "ALTER TABLE "
            + TABLE_NAME_ACCOUNT_DETAILS + " ADD COLUMN "
            + COLUMN_TUTORIAL_STATUS + " INTEGER DEFAULT(" + TUTORIAL_COMPLETED + ")";
    /**
     * Queries related to alter account with CPA
     */
    private static final String QUERY_TO_ALTER_ACCOUNT_CPA = "ALTER TABLE "
            + TABLE_NAME_ACCOUNT_DETAILS + " ADD COLUMN "
            + COLUMN_CPA_STATUS + " INTEGER DEFAULT(" + INVALID_EVENT_STATUS + ")";

    /**
     * common Queries using one parameter
     */
    private static final String QUERY_GET_AVATAR_BY_CATEGORY = "SELECT * FROM avatar "
            + "WHERE avatar_id NOT IN (SELECT avatar_id FROM account_details) AND category_name = ?";

    /**
     * Queries related to get account data
     */
    private static final String QUERY_GET_ACCOUNT_DATA = "SELECT * FROM "
            + TABLE_NAME_ACCOUNT_DETAILS + " WHERE " + COLUMN_ACCOUNT_ID + " = ?";

    /**
     * Queries related to get account data
     */
    private static final String QUERY_GET_ACCOUNT_DATA_BY_MEMORY_SEAT = "SELECT * FROM "
            + TABLE_NAME_ACCOUNT_DETAILS + " WHERE " + COLUMN_MEMORY_SEAT_POSITION + " = ?";

    /**
     * Queries related to get memory seat
     */
    private static final String QUERY_GET_MEMORY_SEAT = "SELECT * FROM "
            + TABLE_NAME_ACCOUNT_DETAILS + " WHERE " + COLUMN_MEMORY_SEAT_POSITION + " = ?";

    /**
     * common Queries using one parameter
     */
    private static final String COMMON_QUERY = "SELECT * FROM " + TABLE_NAME_ACCOUNT_DETAILS
            + " WHERE " + COLUMN_ACCOUNT_STATUS + " = ?";

    /**
     * common Queries using one parameter
     */
    private static final String ALL_AVATARS_BY_CATEGORY_QUERY = "SELECT * FROM " + TABLE_NAME_AVATAR
            + " WHERE " + CATEGORY_TYPE + " = ?";

    /**
     * Queries related to get avatar data
     */
    private static final String QUERY_TO_GET_AVATAR_DATA = "SELECT * FROM "
            + TABLE_NAME_AVATAR + " WHERE " + COLUMN_AVATAR_ID + " = ?";

    /**
     * Queries related to get available avatar
     */
    private static final String QUERY_TO_GET_AVAILABLE_AVATAR = "SELECT * FROM " + TABLE_NAME_AVATAR
            + " WHERE " + COLUMN_AVATAR_ID + " NOT IN (SELECT " + COLUMN_AVATAR_ID + " FROM "
            + TABLE_NAME_ACCOUNT_DETAILS + ") OR " + COLUMN_AVATAR_TYPE + " = ?";

    /**
     * Queries related to get memory seat
     */
    private static final String QUERY_TO_GET_MEMORY_SEAT = "SELECT " + COLUMN_MEMORY_SEAT_POSITION
            + " FROM " + TABLE_NAME_ACCOUNT_DETAILS + " WHERE " + COLUMN_ACCOUNT_ID + " = ?";

    /**
     * Queries related to get all accounts
     */
    private static final String QUERY_TO_GET_ALL_ACCOUNTS = "SELECT * FROM " + TABLE_NAME_ACCOUNT_DETAILS;


    private static final String QUERY_TO_GET_ALL_AVATAR_CATEGORY_EDIT_AVATAR = "SELECT DISTINCT category_name,"
            + " category_type FROM avatar ";

    private static final String QUERY_TO_GET_ALL_AVATAR_CATEGORY_CHOOSE_AVATAR = "SELECT DISTINCT %s, %s FROM %s ";

    /**
     * Queries related to get current maximum account id
     */
    private static final String QUERY_CURRENT_MAX_ACCOUNT_ID = "SELECT MAX( " + COLUMN_ACCOUNT_ID
            + " ) FROM " + TABLE_NAME_ACCOUNT_DETAILS;


    /**
     * Query related to insert current account preferences to new account data
     */
    private static final String QUERY_TO_COPY_CURRENT_DATA = "INSERT OR REPLACE INTO %s ( %s, %s, %s, %s ) "
            + "SELECT '%s', %s, %s, %s FROM %s WHERE %s = '%s'";

    /**
     * Query related to insert current account preferences to new account data
     */
    private static final String QUERY_TO_COPY_CURRENT_CLOUD_DATA = "INSERT OR REPLACE INTO %s ( %s, %s, %s, %s ) "
            + "SELECT '%s', %s, %s, %s FROM %s WHERE %s = '%s'";

    /**
     * Query related to delete sirius xm profile
     */
    private static final String QUERY_TO_DELETE_SIRIUS_XM_PROFILE = "DELETE FROM " + TABLE_NAME_ACCOUNT_DATA
            + " WHERE " + COLUMN_ACCOUNT_ID + " = ? AND " + COLUMN_DATA_KEY + " = ?";

    /**
     * Query related to delete sirius xm profile
     */
    private static final String QUERY_TO_DELETE_CPA_EVENTS_PROFILE = "DELETE FROM " + TABLE_NAME_ACCOUNT_DATA
            + " WHERE " + COLUMN_ACCOUNT_ID + " = ? AND " + COLUMN_DATA_KEY + " = ?";


    /**
     * Query related to delete a particular settings from all profile
     */
    private static final String QUERY_TO_DELETE_A_SETTINGS_FROM_ALL_PROFILE = "DELETE FROM "
            +  TABLE_NAME_ACCOUNT_DATA + " WHERE " + COLUMN_DATA_KEY + " = ?";

    /**
     * Query related to delete status bar profile icon
     */
    private static final String QUERY_TO_DELETE_STATUS_PROFILE_ICON = "DELETE FROM " + TABLE_NAME_ACCOUNT_DATA
            + " WHERE " + COLUMN_ACCOUNT_ID + " = ? AND " + COLUMN_DATA_KEY + " = ?";


    /**
     * Query related to get sirius xm profile
     */
    private static final String QUERY_TO_GET_SIRIUS_XM_PROFILE = "SELECT " + COLUMN_DATA_VALUE + " FROM "
            + TABLE_NAME_ACCOUNT_DATA + " WHERE " + COLUMN_ACCOUNT_ID + "  = ? AND " + COLUMN_MODULE_ID
            + " = ? AND " + COLUMN_DATA_KEY + " = ?";


    /**
     * Query related to get profile language
     */
    private static final String QUERY_TO_GET_PROFILE_LANGUAGE = "SELECT " + COLUMN_DATA_VALUE
            + " FROM " + TABLE_NAME_ACCOUNT_DATA + " WHERE " + COLUMN_ACCOUNT_ID + " = ? AND "
            + COLUMN_MODULE_ID + " = ? AND " + COLUMN_DATA_KEY + " = ?";


    /**
     * Constant to denote drop table query
     */
    private static final String DROP_TABLE = "DROP TABLE IF EXISTS %s";

    /**
     * Query related to delete all account data from vehicle module
     */
    private static final String QUERY_TO_DELETE_ACCOUNT_DATA_FOR_VEHICLE_MODULE = "DELETE FROM "
            + TABLE_NAME_ACCOUNT_DATA + " WHERE " + COLUMN_MODULE_ID + " = ?";

    /**
     * Query related to delete all account data except data value of status bar profile icon
     */
    private static final String QUERY_TO_DELETE_ACCOUNT_DATA_EXCEPT_ONE_CONDITION
            = "DELETE FROM " + TABLE_NAME_ACCOUNT_DATA + " WHERE " + COLUMN_ACCOUNT_ID + " = ?"
            + " AND " + COLUMN_DATA_KEY + " NOT IN (SELECT " + COLUMN_DATA_KEY + "  FROM "
            + TABLE_NAME_ACCOUNT_DATA + " WHERE " + COLUMN_MODULE_ID + " = ? AND " + COLUMN_DATA_KEY + " = ?)";


    /**
     * Query to get account name
     */
    private static final String QUERY_TO_GET_ACCOUNT_NAME = "SELECT " + COLUMN_ACCOUNT_NAME + " FROM "
            + TABLE_NAME_ACCOUNT_DETAILS + " WHERE " + COLUMN_ACCOUNT_ID + " = ?";

    /**
     * Query to fetch module values
     */
    private static final String QUERY_TO_GET_MODULE_VALUES = "SELECT * FROM " + TABLE_NAME_ACCOUNT_DATA
            + " WHERE " + COLUMN_ACCOUNT_ID + "=? AND " + COLUMN_MODULE_ID + "=? OR "
            + COLUMN_ACCOUNT_ID + "=? AND " + COLUMN_MODULE_ID + "=?";

    private static final String QUERY_TO_GET_ALL_ACCOUNT_IDS = "SELECT " + COLUMN_ACCOUNT_ID + " FROM "
            + TABLE_NAME_ACCOUNT_DETAILS;

    /**
     * Constant to denote account data query
     */
    private static final String SELECT_ACCOUNT_DATA = "account_id=? AND module_id=? AND data_key=?";

    /**
     * Constant to store key of profile icon
     */
    private static final String KEY_OF_PROFILE_ICON = "key_overloaded_shortcut_icons";

    /**
     * Constant to denote deletion failure
     */
    private static final int DELETION_FAILURE = 0;

    /**
     * Constant to denote deletion success
     */
    private static final int DELETION_SUCCESS = 1;

    /**
     * Queries related to get all account data
     */
    private static final String QUERY_TO_GET_ALL_ACCOUNT_DATA = "SELECT * FROM " + TABLE_NAME_ACCOUNT_DATA
            + " WHERE " + COLUMN_ACCOUNT_ID + "=?";

    /**
     * Queries related to get all secondPartApp account data
     */
    private static final String QUERY_TO_GET_ALL_SECOND_PARTY_APP_ACCOUNT_DATA = "SELECT * FROM "
            + TABLE_NAME_CLOUD_ACCOUNT_DATA + " WHERE " + COLUMN_ACCOUNT_ID + "=?";

    /**
     * Member variable for keeping the instance of PersonalAccountDatabase.
     */
    private static PersonalAccountDatabase sPersonalAccountDatabase = null;

    /**
     * Instance of SQLiteDatabase.
     */
    private static SQLiteDatabase sSqLiteDatabase;

    /**
     * Instance of LogUtility.
     */
    private static LogUtility sLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @brief Constructor.
     * @param context : the context.
     */
    private PersonalAccountDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        sSqLiteDatabase = this.getWritableDatabase();
    }

    /**
     * @brief Method to get SQLite database instance
     * @return SQLiteDatabase : Instance of SQLite database.
     */
    public SQLiteDatabase getSqLiteDatabase() {
        return sSqLiteDatabase;
    }

    /**
     * @brief Method to return object for singleton class
     * @param context : instance of context.
     * @return PersonalAccountDatabase : Instance of personal account database.
     */
    public static synchronized PersonalAccountDatabase getDatabaseInstance(Context context) {
        if (sPersonalAccountDatabase == null || (!sSqLiteDatabase.isOpen())) {
            sPersonalAccountDatabase = new PersonalAccountDatabase(context);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_DB_INSTANCE_NULL);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_DB_INSTANCE_NOT_NULL);

        }
        return sPersonalAccountDatabase;
    }

    /**
     * @brief Method to check database status
     * @return boolean : return database status
     */
    public synchronized boolean isPersonalAccountDatabaseOpen() {
        return sSqLiteDatabase.isOpen();
    }

    /**
     * @brief Method to close database
     */
    public synchronized void closeDatabase() {
        if (sSqLiteDatabase != null && sSqLiteDatabase.isOpen()) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_CLOSE_DATABASE);
            sSqLiteDatabase.close();
        }
    }



    /**
     * @brief Method is called when the database is first created.
     * @param sqLiteDatabase : Instance of SQLiteDatabase.
     */
    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ONCREATE_ENTRY);
        // Create avatar table.
        sqLiteDatabase.execSQL(CREATE_AVATAR_TABLE);

        // Create account details table.
        sqLiteDatabase.execSQL(CREATE_ACCOUNT_DETAILS_TABLE);
        // Init account details table.

        initAccountDetailsTable(sqLiteDatabase);

        // Create account data table
        sqLiteDatabase.execSQL(CREATE_ACCOUNT_DATA_TABLE);

        sqLiteDatabase.execSQL(CREATE_CLOUD_ACCOUNT_DATA_TABLE);
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ONCREATE_EXIT);
    }

    /**
     * @brief Method to alter table when the database old version is one
     * @param sqLiteDatabase instance for SQLiteDatabase
     */
    private void alterTableOldVersionOne(SQLiteDatabase sqLiteDatabase) {
        try {
            sqLiteDatabase.execSQL(QUERY_TO_ALTER_ACCOUNT_TUTORIAL);
            sqLiteDatabase.execSQL(QUERY_TO_ALTER_ACCOUNT_CPA);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_ALTER_TABLE_VERSION_ONE_ALTER_COLUMN);
        } catch (SQLException e) {
            sLogUtility.error(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_ALTER_TABLE_VERSION_ONE_ALTER_COLUMN_EXCEPTION, e.getMessage());
        }
        try {
            sqLiteDatabase.execSQL(CREATE_CLOUD_ACCOUNT_DATA_TABLE);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_ALTER_TABLE_VERSION_ONE_CLOUD_TABLE);
        } catch (SQLException e) {
            sLogUtility.error(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_ALTER_TABLE_VERSION_ONE_CLOUD_TABLE_EXCEPTION, e.getMessage());
        }
        sSqLiteDatabase = sqLiteDatabase;
    }

    /**
     * @brief Method to upgrade personal account database.
     * @param sqLiteDatabase : Instance of SQLiteDatabase.
     * @param oldVersion : Old version.
     * @param newVersion : New version.
     */
    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ONUPGRADE_ENTRY);
        switch (oldVersion) {
            case 1:
                alterTableOldVersionOne(sqLiteDatabase);
                break;
            default:

        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ONUPGRADE_EXIT);
    }

    /**
     * @brief method get size of avatar table
     * @return number of rows
     */
    public int getAvatarTableSize() {
        long size = DatabaseUtils.queryNumEntries(sSqLiteDatabase, TABLE_NAME_AVATAR);
        return (int) size;
    }

    /**
     * @brief method delete all records from  avatar table
     * @return boolean : status
     */
    public boolean deleteAvatarTable() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_DELETE_AVATAR_TABLE_ENTRY);
        sSqLiteDatabase.delete(TABLE_NAME_AVATAR, null, null);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_DELETE_AVATAR_TABLE_EXIT);
        return getAvatarTableSize() <= 0;
    }

    /**
     * @brief Method to create account for current vehicle model
     */
    public int createAccountForVehicleModel(int vehicleModel, List<String> mAccountOrder) {
        int status = OPERATION_FAILURE;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_CREATE_ACCOUNT_FOR_VEHICLE_MODEL, vehicleModel);
        if (PersonalAccountManager.getAccountManagerInstance()
                .getMemorySeatAvailability(vehicleModel)) {
            if (accountCount() < WL_ACCOUNT_COUNT) {
                status = initWlAccountDetailsToDb(getSqLiteDatabase());
            } else {
                allocateMemorySeatToProfiles(mAccountOrder);
                status = OPERATION_FAILURE;
            }

        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_CREATE_ACCOUNT_FOR_VEHICLE_MODEL_STATUS, vehicleModel);
        return status;
    }

    /**
     * @brief Method to allocate emory seat to profiles
     * @param mAccountOrder : List of account order string
     */
    private void allocateMemorySeatToProfiles(List<String> mAccountOrder) {
        boolean isMemorySeatOneAssigned = false;
        boolean isMemorySeatTwoAssigned = false;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_ALLOCATE_MEMORY_SEAT_PROFILES_ENTRY);
        PersonalAccountData personalAccountData = getPersonalAccountDataByMemorySeat(DATA_VALUE_ONE);
        if (personalAccountData.getMemorySeat() > DATA_VALUE_ZERO) {
            isMemorySeatOneAssigned = true;
            allocateMemorySeatAccountIdToPreference(personalAccountData.getMemorySeat(), personalAccountData.getId());
        }
        personalAccountData = getPersonalAccountDataByMemorySeat(DATA_VALUE_TWO);
        if (personalAccountData.getMemorySeat() > DATA_VALUE_ZERO) {
            isMemorySeatTwoAssigned = true;
            allocateMemorySeatAccountIdToPreference(personalAccountData.getMemorySeat(), personalAccountData.getId());
        }

        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_ALLOCATE_MEMORY_SEAT_PROFILES_ONE_ASSIGNED, isMemorySeatOneAssigned);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_ALLOCATE_MEMORY_SEAT_PROFILES_TWO_ASSIGNED, isMemorySeatTwoAssigned);

        List<PersonalAccountData> personalAccountDataList = getAllAccounts();
        List<PersonalAccountData> defaultProfileList = new ArrayList<>();
        List<PersonalAccountData> customProfileList = new ArrayList<>();
        for (PersonalAccountData profileData : personalAccountDataList) {
            if (profileData.getAccountStatus() == DATA_VALUE_ONE
                    && profileData.getMemorySeat() == DATA_VALUE_ZERO) {
                defaultProfileList.add(profileData);
            } else if (profileData.getAccountStatus() == DATA_VALUE_ZERO
                    && profileData.getMemorySeat() == DATA_VALUE_ZERO) {
                customProfileList.add(profileData);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_ALLOCATE_MEMORY_SEAT_PROFILES_CUSTOM_PROFILE_LIST_FINAL_ELSE_PART);
            }
        }

        //default profiles memory seat allocation after proxi push
        for (PersonalAccountData defaultProfiles : defaultProfileList) {
            if (!isMemorySeatOneAssigned) {
                isMemorySeatOneAssigned = memorySeatAllocationAfterProxiPush(defaultProfiles.getId(),
                        DATA_VALUE_ONE);
            } else {
                if (!isMemorySeatTwoAssigned) {
                    isMemorySeatTwoAssigned = memorySeatAllocationAfterProxiPush(defaultProfiles.getId(),
                            DATA_VALUE_TWO);
                }
            }
        }

        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_ALLOCATE_MEMORY_SEAT_PROFILES_ONE_ASSIGNED, isMemorySeatOneAssigned);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_ALLOCATE_MEMORY_SEAT_PROFILES_TWO_ASSIGNED, isMemorySeatTwoAssigned);

        //custom profiles memory seat allocation after proxi push
        for (int i = 0; i < mAccountOrder.size(); i++) {
            if (!isMemorySeatOneAssigned || !isMemorySeatTwoAssigned) {
                int accountId = Integer.parseInt(mAccountOrder.get(i));
                for (PersonalAccountData customProfileData : customProfileList) {
                    if (isMemorySeatOneAssigned && isMemorySeatTwoAssigned) {
                        sLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_DATABASE_ALLOCATE_MEMORY_SEAT_PROFILES_MEMORYSEAT_ONEANDTWO_ASSINGNED);
                        break;
                    } else {
                        int customProfileId = customProfileData.getId();
                        if (customProfileId == accountId) {
                            if (!isMemorySeatOneAssigned) {
                                isMemorySeatOneAssigned = memorySeatAllocationAfterProxiPush(customProfileId,
                                        DATA_VALUE_ONE);
                                allocateMemorySeatAccountIdToPreference(DATA_VALUE_ONE, customProfileId);
                            } else {
                                if (!isMemorySeatTwoAssigned) {
                                    isMemorySeatTwoAssigned = memorySeatAllocationAfterProxiPush(customProfileId,
                                            DATA_VALUE_TWO);
                                    allocateMemorySeatAccountIdToPreference(DATA_VALUE_TWO, customProfileId);
                                }
                            }
                        }
                    }
                }
            }
        }

        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_ALLOCATE_MEMORY_SEAT_PROFILES_ONE_ASSIGNED, isMemorySeatOneAssigned);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_ALLOCATE_MEMORY_SEAT_PROFILES_TWO_ASSIGNED, isMemorySeatTwoAssigned);
    }

    /**
     * @brief Method to check memory seat availability after proxi push
     * @param accountId account id
     * @param memorySeat memory seat position
     * @return boolean : Memory seat availability
     */
    private boolean memorySeatAllocationAfterProxiPush(int accountId, int memorySeat) {
        boolean isMemorySeatAssigned;
        if (setAccountMemorySeat(memorySeat, accountId) == DB_FAILURE) {
            isMemorySeatAssigned = false;
        } else {
            isMemorySeatAssigned = true;
        }
        return isMemorySeatAssigned;
    }

    /**
     * @brief Method to add new account.
     * @param personalAccountData : Instance of PersonalAccountData.
     * @return int : Status of operation.
     */
    public int addAccount(PersonalAccountData personalAccountData) {
        long status = DB_FAILURE;
        if (personalAccountData != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ADD_ACCOUNT_DATA_NOT_NULL);
            ContentValues values = new ContentValues();
            values.put(COLUMN_ACCOUNT_ID, personalAccountData.getId());
            values.put(COLUMN_ACCOUNT_NAME, personalAccountData.getName());
            values.put(COLUMN_AVATAR_ID, personalAccountData.getAvatarData().getAvatarId());
            values.put(COLUMN_POPUP_SIZE, personalAccountData.getPopUpSize());
            values.put(COLUMN_MEMORY_SEAT_POSITION, personalAccountData.getMemorySeat());
            values.put(COLUMN_ACCOUNT_STATUS, personalAccountData.getAccountStatus());
            values.put(COLUMN_TUTORIAL_STATUS, personalAccountData.getTutorialStatus());
            values.put(COLUMN_CPA_STATUS, personalAccountData.getCpaConnect());

            status = sSqLiteDatabase.insertWithOnConflict(TABLE_NAME_ACCOUNT_DETAILS,
                    null, values, SQLiteDatabase.CONFLICT_REPLACE);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ADD_ACCOUNT_DATA_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_ADD_ACCOUNT_STATUS, (int) status);
        return (int) status;
    }

    /**
     * @brief Method to get number of memory seat available in vehicle.
     * @return int : Number of memory seats available.
     */
    public int getAvailableMemorySeatCount() {
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_MAX_COUNT, null);
        int count = NO_MEMORY_SEAT;
        if (cursor != null) {
            cursor.moveToFirst();
            count = cursor.getInt(FIRST_INDEX);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_AVAILABLE_MEMORY_SEAT_COUNT_CURSOR_NULL);
        }
        return count;
    }

    /**
     * @brief Method to get count of accounts in account details table.
     * @return int : Count of accounts in account details table.
     */
    public int accountCount() {
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_ACCOUNT_COUNT, null);
        int status = DB_FAILURE;
        if (cursor != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ACCOUNT_COUNT_CURSOR_NOT_NULL);
            cursor.moveToFirst();
            status = cursor.getInt(FIRST_INDEX);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ACCOUNT_COUNT_CURSOR_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_ADD_ACCOUNT_STATUS, status);
        return status;
    }

    /**
     * @brief Method to all get account data of given account id.
     * @param accountId : id of account.
     * @return PersonalAccountData : Instance of personal account data.
     */
    public PersonalAccountData getAccountData(int accountId) {
        PersonalAccountData personalAccountData = null;
        if (accountId != INVALID_ACCOUNT_ID) {
            personalAccountData = new PersonalAccountData();
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_ACCOUNT_DATA_VALID_ACCOUNT_ID);
            String[] selectionArguments = new String [] {String.valueOf(accountId)};
            Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_GET_ACCOUNT_DATA, selectionArguments);
            if (cursor != null && cursor.moveToFirst()) {
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_ACCOUNT_DATA_CURSOR_NOT_NULL);
                setAccountData(cursor, personalAccountData);
                cursor.close();
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_GET_ACCOUNT_DATA_CURSOR_IS_NULL);
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_ACCOUNT_DATA_INVALID_ACCOUNT_ID);
        }
        return personalAccountData;
    }

    /**
     * @brief Method to all get account data of given account id.
     * @param memorySeat : memorySeat of account.
     * @return PersonalAccountData : Instance of personal account data.
     */
    public PersonalAccountData getAccountDataByMemorySeat(int memorySeat) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ACCOUNT_DATA_ENTRY);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        String[] selectionArguments = new String [] {String.valueOf(memorySeat)};
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_GET_MEMORY_SEAT, selectionArguments);
        if (cursor != null && cursor.moveToFirst()) {
            setAccountData(cursor, personalAccountData);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_ACCOUNT_DATA_CURSOR_IS_NULL);
        }
        return personalAccountData;
    }


    /**
     * @brief Method to get language set for the current profile
     * @param accountId Profile Id
     */
    private synchronized int getAccountLanguage(int accountId) {
        int langId = PersonalAccountServiceConstants.INVALID_LANG_ID;
        if (accountId != INVALID_ACCOUNT_ID) {
            String[] selectionArguments = new String[]{String.valueOf(accountId),
                    String.valueOf(PersonalAccountServiceConstants
                            .MODULE_VEHICLE), PersonalAccountServiceConstants.LANGUAGE_KEY};
            String info = "AccId:" + accountId + " LangId:" + langId;
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_ACCOUNT_LANG_ACCOUNT_ID,
                    info);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_ACCOUNT_LANG_SELECTION_ARGUMENT,
                    Arrays.toString((selectionArguments)));
            Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_PROFILE_LANGUAGE, selectionArguments);
            if (cursor != null && cursor.moveToFirst()) {
                langId = Integer.parseInt(cursor.getString(cursor.getColumnIndex(COLUMN_DATA_VALUE)));
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_ACCOUNT_LANG_ID,
                        langId);
            } else {
                langId = PersonalAccountServiceConstants.getDefaultLanguageId();
                sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_ACCOUNT_LANG_DEF_LANG_ID,
                        langId);
            }
            if (cursor != null) {
                cursor.close();
            }
        }
        if (!PersonalAccountServiceConstants.getAvailableLanguages().contains(langId)) {
            langId = PersonalAccountServiceConstants.getLanguageConstantValue(langId);
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_ACCOUNT_LANG_CONST_LANG_ID,
                    langId);
        }
        return langId;
    }

    /**
     * @brief Method to delete account from account details table and account data table.
     * @param accountId : id of account.
     * @return int : Status of operation; 0 if failure, 1 if success
     */
    public int deleteAccount(int accountId) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_DELETE_ACCOUNT_ID,
                accountId);
        int deletionStatus = DELETION_FAILURE;
        if (accountId != INVALID_ACCOUNT_ID) {
            int statusFromAccountDetailsDeletion = sSqLiteDatabase
                    .delete(TABLE_NAME_ACCOUNT_DETAILS,
                    COLUMN_ACCOUNT_ID + " = " + accountId, null);
            // Deleting account linked preferences form account data table
            int statusFromAccountDataDeletion = sSqLiteDatabase.delete(TABLE_NAME_ACCOUNT_DATA,
                    COLUMN_ACCOUNT_ID + " = " + accountId, null);

            sSqLiteDatabase.delete(TABLE_NAME_CLOUD_ACCOUNT_DATA,
                    COLUMN_ACCOUNT_ID + " = " + accountId, null);
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_MANAGER_DELETE_ACCOUNT_STATUS_ACCOUNT_DATA_DELETION,
                    statusFromAccountDataDeletion);
            if (statusFromAccountDetailsDeletion == DELETION_SUCCESS) {
                deletionStatus = DELETION_SUCCESS;
            } else {
                deletionStatus = DELETION_FAILURE;
            }
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_DELETE_ACCOUNT_NAME_INVALID);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_DELETE_ACCOUNT_STATUS,
                deletionStatus);
        return deletionStatus;
    }

    /**
     * @brief Method to copy current account data settings to new account.
     * @param oldAccountId : Id of old account.
     * @param newAccountId : Id of new account.
     */
    public void copyCurrentAccountDataToNewAccount(int oldAccountId, int newAccountId) {
        String ids = "NewId:" + newAccountId + " OldId:" + oldAccountId;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_COPY_CURRENT_TO_NEW_OLD_ID,
                ids);
        String copyQuery = String.format(QUERY_TO_COPY_CURRENT_DATA, TABLE_NAME_ACCOUNT_DATA,
                COLUMN_ACCOUNT_ID,
                COLUMN_MODULE_ID, COLUMN_DATA_KEY, COLUMN_DATA_VALUE, newAccountId,
                COLUMN_MODULE_ID, COLUMN_DATA_KEY, COLUMN_DATA_VALUE, TABLE_NAME_ACCOUNT_DATA,
                COLUMN_ACCOUNT_ID, oldAccountId);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_COPY_CURRENT_TO_NEW_COPY_QUERY, copyQuery);
        sSqLiteDatabase.execSQL(copyQuery);
        deleteProfileIcon(newAccountId);
        deleteSiriusXmKey(newAccountId);
        deleteCpaEvents(newAccountId);
    }

    /**
     * @brief Method to copy current cloud data settings to new account.
     * @param oldAccountId : Id of old account.
     * @param newAccountId : Id of new account.
     */
    public void copyCurrentCloudDataToNewAccount(int oldAccountId, int newAccountId) {
        String ids = "NewId:" + newAccountId + " OldId:" + oldAccountId;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_CLOUD_COPY_CURRENT_TO_NEW_OLD_ID,
                ids);
        String copyQuery = String.format(QUERY_TO_COPY_CURRENT_CLOUD_DATA, TABLE_NAME_CLOUD_ACCOUNT_DATA,
                COLUMN_ACCOUNT_ID,
                COLUMN_MODULE_ID, COLUMN_DATA_KEY, COLUMN_DATA_VALUE, newAccountId,
                COLUMN_MODULE_ID, COLUMN_DATA_KEY, COLUMN_DATA_VALUE, TABLE_NAME_CLOUD_ACCOUNT_DATA,
                COLUMN_ACCOUNT_ID, oldAccountId);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_CLOUD_COPY_CURRENT_TO_NEW_COPY_QUERY, copyQuery);
        sSqLiteDatabase.execSQL(copyQuery);
    }

    /**
     * @brief Method to delete profile icon of status bar
     * @param newAccountId : new account id
     */
    private void deleteProfileIcon(int newAccountId) {
        SQLiteStatement statement = sSqLiteDatabase.compileStatement(QUERY_TO_DELETE_STATUS_PROFILE_ICON);
        statement.bindLong(1, newAccountId);
        statement.bindString(2, KEY_OF_PROFILE_ICON);
        statement.execute();
    }

    /**
     * @brief Method to delete sirius xm key
     */
    private void deleteSiriusXmKey(int accountId) {
        SQLiteStatement statement = sSqLiteDatabase.compileStatement(QUERY_TO_DELETE_SIRIUS_XM_PROFILE);
        statement.bindLong(1, accountId);
        statement.bindString(2, PersonalAccountServiceConstants.SXM_KEY);
        statement.execute();
    }

    /**
     * @brief Method to delete event notification key
     */
    private void deleteCpaEvents(int accountId) {
        SQLiteStatement statement = sSqLiteDatabase.compileStatement(QUERY_TO_DELETE_CPA_EVENTS_PROFILE);
        statement.bindLong(1, accountId);
        statement.bindString(2, PersonalAccountServiceConstants.KEY_EVENT_NOTIFICATION);
        statement.execute();
    }

    /**
     * @brief Method to delete language settings
     */
    public void deleteLangSettings() {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_CLEAR_LANGUAGE_SETTINGS,
                QUERY_TO_DELETE_A_SETTINGS_FROM_ALL_PROFILE);
        if (sSqLiteDatabase != null && sSqLiteDatabase.isOpen()) {
            SQLiteStatement statement = sSqLiteDatabase.compileStatement(QUERY_TO_DELETE_A_SETTINGS_FROM_ALL_PROFILE);
            statement.bindString(1, LANGUAGE_KEY);
            statement.execute();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_DELETE_LANGUAGE_SQLITE_NULL);
        }
    }

    /**
     * @brief Method to delete settings for all profiles
     * @param settingsKey : Key of the settings.
     */
    public void deleteSettingsForAllProfiles(String settingsKey) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_CLEAR_SETTINGS_DB,
                settingsKey + QUERY_TO_DELETE_A_SETTINGS_FROM_ALL_PROFILE);
        if (sSqLiteDatabase != null && sSqLiteDatabase.isOpen()) {
            SQLiteStatement statement = sSqLiteDatabase.compileStatement(QUERY_TO_DELETE_A_SETTINGS_FROM_ALL_PROFILE);
            statement.bindString(1, settingsKey);
            statement.execute();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_DELETE_SETTINGS_FOR_ALL_PROFILES_SQLITE_NULL);
        }
    }

    /**
     * @brief Method to set personal account name.
     * @param accountId : account id
     * @param newName : new account name
     * @return int : Status of operation.
     */
    public int setAccountName(int accountId, String newName) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_SET_ACCOUNT_NAME_ID, accountId);
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMN_ACCOUNT_NAME, newName);
        contentValues.put(COLUMN_ACCOUNT_STATUS, CUSTOM_ACCOUNT);
        int status = sSqLiteDatabase.update(TABLE_NAME_ACCOUNT_DETAILS, contentValues,
                COLUMN_ACCOUNT_ID + " = " + accountId, null);
        if (status != DB_FAILURE) {
            PersonalAccountManager personalAccountManager = PersonalAccountManager
                    .getAccountManagerInstance();
            if (personalAccountManager.isValidConnectedProfileModel()) {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_SET_ACCOUNT_NAME_INSIDE_VALID_CONNECTED_MODEL, accountId);
                PersonalAccountData personalAccountData = personalAccountManager.getActiveAccount();
                if (personalAccountData.getCpaConnect() == CONNECTED_ACCOUNT) {
                    personalAccountManager.processNotifySettingsChangeToCloud();
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_DATABASE_SET_ACCOUNT_NAME_CONNECTED_ACCOUNT, CONNECTED_ACCOUNT);
                }
                personalAccountManager.notifyAllProfileChangeToCloud(personalAccountData, OPERATION_FALSE);
            }
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_SET_ACCOUNT_NAME_STATUS, status);
        return status;
    }

    /**
     * @brief Method to set memory seat.
     * @param seatNumber : Memory seat number.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    public int setAccountMemorySeat(int seatNumber, int accountId) {
        return updateAccountDatabase(COLUMN_MEMORY_SEAT_POSITION, seatNumber, accountId, OPERATION_FALSE);
    }

    /**
     * @brief To set welcome pop up size.
     * @param popUpSize : Size of welcome pop up.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    public int setPopupSize(int popUpSize, int accountId) {
        return updateAccountDatabase(COLUMN_POPUP_SIZE, popUpSize, accountId, OPERATION_FALSE);
    }

    /**
     * @brief To set tutorial status.
     * @param tutorialStatus : tutorialStatus.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    public int setTutorialStatus(int tutorialStatus, int accountId) {
        return updateAccountDatabase(COLUMN_TUTORIAL_STATUS, tutorialStatus, accountId, OPERATION_FALSE);
    }

    /**
     * @brief To set tutorial remove status.
     * @param tutorialStatus : tutorialStatus.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    public int setTutorialRemoveStatus(int tutorialStatus, int accountId) {
        return updateAccountDatabase(COLUMN_TUTORIAL_STATUS, tutorialStatus, accountId, OPERATION_FALSE);
    }

    /**
     * @brief To set cpa status.
     * @param tutorialStatus : CPAStatus.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    public int setCpaStatus(int tutorialStatus, int accountId) {
        return updateAccountDatabase(COLUMN_CPA_STATUS, tutorialStatus, accountId, OPERATION_FALSE);
    }

    /**
     * @brief To set cpa remove status.
     * @param tutorialStatus : CPAStatus.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    public int setCpaRemoveStatus(int tutorialStatus, int accountId) {
        return updateAccountDatabase(COLUMN_CPA_STATUS, tutorialStatus, accountId, OPERATION_FALSE);
    }

    /**
     * @brief To set personal account avatar.
     * @param avatarId : Avatar id.
     * @param accountId : id of account.
     * @return int : Status of operation.
     */
    public int setAccountAvatar(int avatarId, int accountId) {
        return updateAccountDatabase(COLUMN_AVATAR_ID, avatarId, accountId, OPERATION_FALSE);
    }

    /**
     * @brief Method to get account avatar data of a given avatar id
     * @param avatarId : id of avatar
     * @return PersonalAvatarData : Instance of personal avatar data
     */
    public PersonalAvatarData getAccountAvatarData(int avatarId) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ACCOUNT_AVATAR_DATA_ID, avatarId);
        String[] selectionArguments = new String [] {String.valueOf(avatarId)};
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ACCOUNT_AVATAR_DATA_QUERY, selectionArguments.toString());
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_AVATAR_DATA, selectionArguments);
        PersonalAvatarData personalAvatarData = new PersonalAvatarData();
        if (avatarId != INVALID_AVATAR_ID && cursor != null && cursor.moveToFirst()) {
            setAvatarData(cursor, personalAvatarData);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_ACCOUNT_AVATAR_DATA_CURSOR_NULL);
        }
        return personalAvatarData;
    }

    /**
     * @brief Method to get available avatar.
     * @return List&lt;PersonalAvatarData&gt; : Array of personal avatar data instance.
     */
    public List<PersonalAvatarData> getAvailableAvatar() {

        String[] selectionArguments = new String [] {String.valueOf(AVATAR_TYPE_COLOR)};

        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_AVAILABLE_AVATAR_QUERY, selectionArguments.toString());
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_AVAILABLE_AVATAR, selectionArguments);
        List<PersonalAvatarData> personalAvatarDataList = new ArrayList<>();
        if (cursor != null && cursor.moveToFirst()) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_AVAILABLE_AVATAR_CURSOR_NOT_NULL);
            do {
                PersonalAvatarData personalAvatarData = new PersonalAvatarData();
                setAvatarData(cursor, personalAvatarData);
                personalAvatarDataList.add(personalAvatarData);
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_AVAILABLE_AVATAR_CURSOR_NULL);
        }
        return personalAvatarDataList;
    }

    /**
     * @brief Method to all get account data of given account id.
     * @param memorySeat : memorySeat of account.
     * @return PersonalAccountData : Instance of personal account data.
     */
    public PersonalAccountData getPersonalAccountDataByMemorySeat(int memorySeat) {
        PersonalAccountData personalAccountData = new PersonalAccountData();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ACCOUNT_DATA_MEMORY_SEAT, memorySeat);
        String[] selectionArguments = new String[]{String.valueOf(memorySeat)};
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_GET_ACCOUNT_DATA_BY_MEMORY_SEAT,
                selectionArguments);
        if (cursor != null && cursor.moveToFirst()) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_ACCOUNT_DATA_MEMORY_SEAT_CURSOR_NOT_NULL);
            setAccountData(cursor, personalAccountData);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_ACCOUNT_DATA_MEMORY_SEAT_CURSOR_IS_NULL);
        }
        return personalAccountData;
    }

    /**
     * @brief Method to get memory seat.
     * @param memorySeat : seat number of account.
     * @return int : Status of operation.
     */
    public int getMemorySeat(int memorySeat) {
        int status = DB_FAILURE;
        String[] selectionArguments = new String [] {String.valueOf(memorySeat)};
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_MEMORY_SEAT, selectionArguments);
        if (cursor != null) {
            cursor.moveToFirst();
            status = cursor.getInt(FIRST_INDEX);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_MEMORY_SEAT_CURSOR_NULL);
        }
        return status;
    }

    /**
     * @brief Method to get list of all personal accounts.
     * @return List&lt;PersonalAccountData&gt; : List of all accounts.
     */
    public List<PersonalAccountData> getAllAccounts() {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ALL_ACCOUNTS_ENTRY);
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_ALL_ACCOUNTS, null);
        return addDataToAccountList(cursor);
    }

    /**
     * @brief Method to get list of all avatar categories.
     * @return List&lt;PersonalAccountData&gt; : List of all avatar categories.
     */
    public List<PersonalAvatarData> getAllAvatarCategory(boolean editAvatarFlag, int selectedAvatarId) {
        String queryToGetAllCategory = QUERY_TO_GET_ALL_AVATAR_CATEGORY_EDIT_AVATAR;
        String avatarDetails = "AvatarFlag:" + editAvatarFlag + " AvatarId:" + selectedAvatarId;
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ALL_AVATAR_CATEGORY_EDIT_AVATAR_FLAG, avatarDetails);
        Cursor cursor = sSqLiteDatabase.rawQuery(queryToGetAllCategory, null);
        List<PersonalAvatarData> personalAccountDataList = addAllCategoryData(cursor);
        return personalAccountDataList;
    }

    /**
     * @brief Method to get list of all avatars based on a category.
     * @param category of avatar
     * @return personalAccountDataList : List of all accounts.
     */
    public List<PersonalAvatarData> getAllAvatarsByCategory(String category) {
        String queryToGetAllAvatarsByCategory;
        String[] selectionArguments = new String[1];
        if (category.equals(TEXT_ICONS)) {
            queryToGetAllAvatarsByCategory = ALL_AVATARS_BY_CATEGORY_QUERY;
            selectionArguments[0] = TEXT_VALUE;
        } else {
            selectionArguments[0] = category;
            queryToGetAllAvatarsByCategory = QUERY_GET_AVATAR_BY_CATEGORY;
        }
        Cursor cursor = sSqLiteDatabase.rawQuery(queryToGetAllAvatarsByCategory, selectionArguments);
        List<PersonalAvatarData> personalAccountDataList = addAllAvatarDataByCategory(cursor);
        return personalAccountDataList;
    }

    /**
     * @brief Method to get list of all personal accounts by account status.
     * @param status of account
     * @return personalAccountDataList : List of all accounts.
     */
    public List<PersonalAccountData> getAllAccountsByAccountStatus(int status) {
        String[] selectionArguments = new String [] {String.valueOf(status)};
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ALL_ACCOUNTS_BY_ACCOUNT_STATUS_QUERY, selectionArguments.toString());
        Cursor cursor = sSqLiteDatabase.rawQuery(COMMON_QUERY, selectionArguments);
        return addDataToAccountList(cursor);
    }

    /**
     * @brief Method to get current maximum account id in account details table.
     * @return int : max account id.
     */
    public int getCurrentMaxAccountId() {
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_CURRENT_MAX_ACCOUNT_ID, null);
        int status = INVALID_ACCOUNT_ID;
        if (cursor != null) {
            cursor.moveToFirst();
            status = cursor.getInt(FIRST_INDEX);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_CURRENT_MAX_CURSOR_NULL);
        }
        return status;
    }

    /**
     * @brief Method to initialise account details table.
     * @param sqLiteDatabase : Instance of SQLiteDatabase.
     */
    private void initAccountDetailsTable(SQLiteDatabase sqLiteDatabase) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_INIT_ACCOUNT_DETAILS_TABLE_ENTRY);
        SQLiteStatement statement = sqLiteDatabase.compileStatement(QUERY_INSERT_ACCOUNT_TABLE);
        statement.bindLong(DATA_VALUE_ONE, DEFAULT_ACCOUNT_ID);
        statement.bindString(DATA_VALUE_TWO, DEFAULT_ACCOUNT_NAME);
        statement.bindLong(DATA_VALUE_THREE, DEFAULT_AVATAR);
        statement.bindLong(DATA_VALUE_FOUR, DEFAULT_POP_UP_SIZE);
        statement.bindLong(DATA_VALUE_FIVE, DEFAULT_MEMORY_SEAT);
        statement.bindLong(DATA_VALUE_SIX, DEFAULT_ACCOUNT);
        statement.bindLong(DATA_VALUE_SEVEN, TUTORIAL_COMPLETED);
        statement.bindLong(DATA_VALUE_EIGHT, INVALID_EVENT_STATUS);
        statement.executeInsert();
    }

    /**
     * @brief Method to initialize account details table.
     *        create default accounts based on vehicle model.
     *        In G_CHEROKEE(WL) model creating accounts(default 2 accounts) based on memory seat buttons in hard key
     * @param sqLiteDatabase : Instance of SQLiteDatabase.
     */
    private int initWlAccountDetailsToDb(SQLiteDatabase sqLiteDatabase) {
        //mAccountId = WL_SECOND_ACCOUNT, mMemorySeat = WL_SECOND_ACCOUNT, mAccount = DEFAULT_ACCOUNT
        SQLiteStatement statement = sqLiteDatabase.compileStatement(QUERY_INSERT_ACCOUNT_TABLE);
        statement.bindLong(DATA_VALUE_ONE, WL_SECOND_ACCOUNT);
        statement.bindString(DATA_VALUE_TWO, DEFAULT_SECOND_ACCOUNT_NAME);
        statement.bindLong(DATA_VALUE_THREE, DEFAULT_AVATAR_TWO);
        statement.bindLong(DATA_VALUE_FOUR, DEFAULT_POP_UP_SIZE);
        statement.bindLong(DATA_VALUE_FIVE, WL_SECOND_ACCOUNT);
        statement.bindLong(DATA_VALUE_SIX, DEFAULT_ACCOUNT);
        statement.bindLong(DATA_VALUE_SEVEN, TUTORIAL_COMPLETED);
        statement.bindLong(DATA_VALUE_EIGHT, INVALID_EVENT_STATUS);
        statement.executeInsert();
        updateAccountDatabase(COLUMN_MEMORY_SEAT_POSITION, FIRST_MEMORY_SEAT, DEFAULT_ACCOUNT_ID, OPERATION_TRUE);
        return OPERATION_SUCCESS;
    }


    /**
     * @brief Method to update account database.
     * @param columnName : Name of column.
     * @param columnValue : Value of column.
     * @param accountId : id of account.
     * @param isInitWlAccountDetailsToDb : status of second account creation in WL device.
     * @return int : Status of operation.
     */
    private int updateAccountDatabase(String columnName, int columnValue, int accountId,
                                      boolean isInitWlAccountDetailsToDb) {
        String details = "ColumnName:" + columnName + " ColumnValue:" + columnValue + " AccId:" + accountId;
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_UPDATE_ACCOUNT_DATABASE_COLUMN_NAME,
                details);
        ContentValues contentValues = new ContentValues();
        contentValues.put(columnName, columnValue);
        if (accountId != VALET_ACCOUT_ID) {
            if (!isInitWlAccountDetailsToDb
                    && (!(columnName.equalsIgnoreCase(COLUMN_POPUP_SIZE)
                    || columnName.equalsIgnoreCase(COLUMN_MEMORY_SEAT_POSITION)))) {
                contentValues.put(COLUMN_ACCOUNT_STATUS, CUSTOM_ACCOUNT);
            }
        }

        int status = sSqLiteDatabase.update(TABLE_NAME_ACCOUNT_DETAILS, contentValues,
                COLUMN_ACCOUNT_ID + " = " + accountId, null);
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_UPDATE_ACCOUNT_DATABASE_STATUS,
                status);
        return status;
    }

    /**
     * @brief Method to set cursor value to account data.
     * @param cursor : Cursor object.
     * @param personalAccountData : Instance of PersonalAccountData.
     * @return PersonalAccountData : Instance of PersonalAccountData after assigning value from cursor.
     */
    private PersonalAccountData setAccountData(Cursor cursor, PersonalAccountData personalAccountData) {
        if (cursor != null && personalAccountData != null) {
            personalAccountData.setId(cursor
                    .getInt(cursor.getColumnIndex(COLUMN_ACCOUNT_ID)));
            personalAccountData.setName(cursor
                    .getString(cursor.getColumnIndex(COLUMN_ACCOUNT_NAME)));
            int avatarId = cursor.getInt(cursor.getColumnIndex(COLUMN_AVATAR_ID));
            PersonalAvatarData personalAvatarData = getAccountAvatarData(avatarId);
            if (personalAvatarData != null) {
                personalAccountData.setAvatarData(personalAvatarData);
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_SET_ACCOUNT_DATA_AVATAR_DATA_NULL);
            }
            personalAccountData.setMemorySeat(cursor
                    .getInt(cursor.getColumnIndex(COLUMN_MEMORY_SEAT_POSITION)));
            personalAccountData.setPopUpSize(cursor
                    .getInt(cursor.getColumnIndex(COLUMN_POPUP_SIZE)));
            personalAccountData.setAccountStatus(cursor
                    .getInt(cursor.getColumnIndex(COLUMN_ACCOUNT_STATUS)));
            personalAccountData.setCpaConnect(cursor
                    .getInt(cursor.getColumnIndex(COLUMN_CPA_STATUS)));
            personalAccountData.setTutorialStatus(cursor
                    .getInt(cursor.getColumnIndex(COLUMN_TUTORIAL_STATUS)));
            int langId = PersonalAccountProviderManager.getInstance().getLanguage();
            if (langId == INVALID_LANG_ID) {
                langId = getAccountLanguage(personalAccountData.getId());
            }
            personalAccountData.setProfileLanguage(langId);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_SET_ACCOUNT_DATA_AVATAR_DATA_CURSOR_NULL);
        }
        return personalAccountData;
    }

    /**
     * @brief Method to set avatar data.
     * @param cursor : Cursor object.
     * @param personalAvatarData : Instance of PersonalAvatarData.
     * @return PersonalAvatarData : Instance of PersonalAvatarData after assigning value from cursor.
     */
    private void setAvatarData(Cursor cursor, PersonalAvatarData personalAvatarData) {
        if (cursor != null && personalAvatarData != null) {
            personalAvatarData.setAvatarId(cursor.getInt(cursor.getColumnIndex(COLUMN_AVATAR_ID)));
            personalAvatarData.setAvatarType(cursor.getInt(cursor.getColumnIndex(COLUMN_AVATAR_TYPE)));
            personalAvatarData.setFirstResourceId(cursor.getString(cursor.getColumnIndex(COLUMN_FIRST_RESOURCE_ID)));
            personalAvatarData.setSecondResourceId(cursor.getString(cursor.getColumnIndex(COLUMN_SECOND_RESOURCE_ID)));
            personalAvatarData.setCategoryType(cursor.getString(cursor.getColumnIndex(COLUMN_CATEGORY_TYPE)));
            personalAvatarData.setCategoryName(cursor.getString(cursor.getColumnIndex(COLUMN_CATEGORY_NAME)));
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_SET_AVATAR_DATA_CURSOR_NULL);
        }
    }

    /**
     * @brief Method to add data from cursor to personal account list.
     * @param cursor : cursor data.
     * @return List&lt;PersonalAccountData&gt; : List of account data from cursor.
     */
    private List<PersonalAccountData> addDataToAccountList(Cursor cursor) {
        List<PersonalAccountData> personalAccountDataList = new ArrayList<>();
        if (cursor != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ADD_DATA_TO_ACCOUNT_CURSOR_NOT_NULL);
            if (cursor.moveToFirst()) {
                do {
                    PersonalAccountData personalAccountData = new PersonalAccountData();
                    personalAccountDataList.add(setAccountData(cursor, personalAccountData));
                } while (cursor.moveToNext());
            }
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_ADD_DATA_TO_ACCOUNT_LIST_CURSOR_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ADD_TO_ACCOUNT_LIST_SIZE,
                personalAccountDataList.size());
        return personalAccountDataList;
    }

    /**
     * @brief Method to add category data from cursor to personal account list.
     * @param cursor : cursor data.
     * @return List&lt;PersonalAccountData&gt; : List of categories from cursor.
     */
    private List<PersonalAvatarData> addAllCategoryData(Cursor cursor) {
        List<PersonalAvatarData> personalAccountDataList = new ArrayList<>();
        if (cursor != null) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ADD_DATA_TO_ACCOUNT_CURSOR_NOT_NULL);
            if (cursor.moveToFirst()) {
                do {
                    PersonalAvatarData personalAvatarData = new PersonalAvatarData();
                    personalAvatarData.setCategoryType(cursor.getString(cursor.getColumnIndex(COLUMN_CATEGORY_TYPE)));
                    personalAvatarData.setCategoryName(cursor.getString(cursor.getColumnIndex(COLUMN_CATEGORY_NAME)));
                    personalAccountDataList.add(personalAvatarData);
                } while (cursor.moveToNext());
            }
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_ADD_ALL_CATEGORY_DATA_CURSOR_NULL);

        }
        return personalAccountDataList;
    }

    /**
     * @brief Method to add avatar data  by category from cursor to personal account avatar list.
     * @param cursor : cursor data.
     * @return List&lt;PersonalAvatardata&gt; : List of avatars from cursor.
     */
    private List<PersonalAvatarData> addAllAvatarDataByCategory(Cursor cursor) {
        List<PersonalAvatarData> personalAvatarDataList = new ArrayList<>();
        if (cursor != null && cursor.moveToFirst()) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_AVAILABLE_AVATAR_CURSOR_NOT_NULL);
            do {
                PersonalAvatarData personalAvatarData = new PersonalAvatarData();
                setAvatarData(cursor, personalAvatarData);
                personalAvatarDataList.add(personalAvatarData);
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_AVAILABLE_AVATAR_CURSOR_NULL);
        }
        return personalAvatarDataList;
    }

    /**
     * @brief Method used to get database value for personal account.
     * @param mSortedAccountOrder : Sorted account order.
     * @param mAccountActiveHistory : Active account history.
     * @return String : json String.
     */
    public String getAccountDataValueForEngineeringMode(String mSortedAccountOrder, String
            mAccountActiveHistory) {
        JSONArray orderArray = new JSONArray();
        JSONArray valueArray = new JSONArray();
        String searchQuery = PersonalAccountServiceConstants.QUERY_FOR_ALL_DATA
                    + TABLE_NAME_ACCOUNT_DETAILS;
        Cursor cursor = sSqLiteDatabase.rawQuery(searchQuery, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            JSONObject rowObject = getRowObject(cursor);
            valueArray.put(rowObject);
            cursor.moveToNext();
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put(PersonalAccountServiceConstants
                        .TAG_ACCOUNT_ORDER, mSortedAccountOrder);
                jsonObject.put(PersonalAccountServiceConstants
                        .TAG_ACCOUNT_HISTORY, mAccountActiveHistory);
            } catch (JSONException jsonException) {
                sLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_GET_ACCOUNT_DATA_VALUE_JSON_EXCEPTION);
            }
            orderArray.put(jsonObject);
        }
        JSONArray resultSet = new JSONArray();
        resultSet.put(valueArray);
        resultSet.put(orderArray);
        cursor.close();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ACCOUNT_DATA_RETURN_VALUE, resultSet.toString());
        return resultSet.toString();
    }

    /**
     * @brief Method used to get database value for other modules.
     * @return String : json String.
     */
    public String getSettingsDataValuesForEngineeringMode() {
        JSONArray resultSet = new JSONArray();
        String searchQuery = PersonalAccountServiceConstants.QUERY_FOR_ALL_DATA
                    + TABLE_NAME_ACCOUNT_DATA;
        Cursor cursor = sSqLiteDatabase.rawQuery(searchQuery, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            JSONObject rowObject = getRowObject(cursor);
            resultSet.put(rowObject);
            cursor.moveToNext();
        }
        cursor.close();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_SETTINGS_DATA_RETURN_VALUE, resultSet.toString());
        return resultSet.toString();
    }

    /**
     * @brief Method used to get database value for other modules.
     * @param accountId : current account id
     * @return String : json String.
     */
    public String getOtherModulesSettingsDataValuesForDealerMode(int accountId) {
        JSONArray resultSet = new JSONArray();

        String[] selectionArguments = new String[]{String.valueOf(accountId),
                String.valueOf(MODULE_MEDIA), String.valueOf(accountId), String.valueOf(MODULE_RADIO)};
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_OTHER_MODULES_SETTINGS_DEALER_MODE_QUERY, selectionArguments.toString());
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_MODULE_VALUES, selectionArguments);
        if (cursor != null && cursor.moveToFirst()) {
            while (!cursor.isAfterLast()) {
                JSONObject rowObject = getRowObject(cursor);
                resultSet.put(rowObject);
                cursor.moveToNext();
            }
            cursor.close();
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_OTHER_MODULES_SETTINGS_DEALER_MODE_RESULT,
                resultSet.toString());
        return resultSet.toString();
    }

    /**
     * @brief Method used to insert or update settings data value to db.
     * @param moduleId : id of module.
     * @param accountId : id of account
     * @param dataKey : key used to save the values of the modules
     * @param dataValue : value of other modules used to save in db
     * @return long : Status of insertion or update.
     */
    public int insertUpdateSettingsDataValueToDb(int moduleId, int accountId,
                                                 String dataKey, String dataValue) {
        int emptyCursor = 0;
        int count;
        int failedOperation = -1;
        String[] selectionArguments = new String [] {String.valueOf(accountId), String.valueOf(moduleId), dataKey};
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_SETTINGS_VALU_TO_DB_QUERY, selectionArguments.toString());
        Cursor cursor = sSqLiteDatabase
                .query(TABLE_NAME_ACCOUNT_DATA, null, SELECT_ACCOUNT_DATA,
                        selectionArguments, null, null,
                        null, null);

        if (moduleId != PersonalAccountServiceConstants.INVALID_MODULE
                && accountId != PersonalAccountServiceConstants.INVALID_MODULE) {
            if (cursor != null) {
                if (cursor.getCount() == emptyCursor) {
                    // insert data to account data table
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(COLUMN_ACCOUNT_ID, accountId);
                    contentValues.put(COLUMN_MODULE_ID, moduleId);
                    contentValues.put(COLUMN_DATA_KEY, dataKey);
                    contentValues.put(COLUMN_DATA_VALUE, dataValue);
                    count = (int) sSqLiteDatabase.insertWithOnConflict(TABLE_NAME_ACCOUNT_DATA,
                            null, contentValues, SQLiteDatabase.CONFLICT_REPLACE);
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_DATABASE_SETTINGS_VALU_TO_DB_CURSOR_EMPTY, count);
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_DATABASE_SETTINGS_VALU_TO_DB_NEW_CONTENT_VALUE,
                            "empty cursor : " + contentValues);
                } else {
                    //update account data table
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(COLUMN_DATA_VALUE, dataValue);
                    count = sSqLiteDatabase.update(TABLE_NAME_ACCOUNT_DATA, contentValues,
                            SELECT_ACCOUNT_DATA, selectionArguments);
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_DATABASE_SETTINGS_VALU_TO_DB_CURSOR_NOT_EMPTY, count);
                    sLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_DATABASE_SETTINGS_VALU_TO_DB_EXIST_CONTENT_VALUE,
                            "cursor : " + contentValues);
                }
                cursor.close();
            } else {
                count = failedOperation;
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_SETTINGS_VALU_TO_DB_CURSOR_NULL);
            }
        } else {
            count = failedOperation;
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_SETTINGS_VALU_TO_DB_COUNT, count);
        return count;
    }

    /**
     * @brief Method used to insert settings data value to db.
     * @param contentValues : Instance of Content values.
     * @return long : Status of insertion.
     */
    public long insertSettingsDataValueToDb(ContentValues contentValues) {
        long status = sSqLiteDatabase
                .insert(TABLE_NAME_ACCOUNT_DATA, null, contentValues);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_INSERT_SETTINGS_DATA_STATUS, ((int) status));
        return status;
    }

    /**
     * @brief Method used to insert account data value to db.
     * @param contentValues : Instance of Content values.
     * @return long : Status of insertion.
     */
    public long insertAccountDataValueToDb(ContentValues contentValues) {
        long result = sSqLiteDatabase
                .insert(TABLE_NAME_ACCOUNT_DETAILS, null, contentValues);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_INSERT_ACCOUNT_DATA_STATUS, (int) result);
        return result;
    }

    /**
     * @brief Method used to clear settings data from db.
     * @return int : Status.
     */
    public int clearSettingsDataFromDb() {
        int status = sSqLiteDatabase.delete(TABLE_NAME_ACCOUNT_DATA, null, null);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_CLEAR_SETTINGS_DATA_STATUS, status);
        return status;
    }

    /**
     * @brief Method used to clear settings data from db.
     * @return int : Status.
     */
    public int clearSecondPartyAppFromDb() {
        int status = sSqLiteDatabase.delete(TABLE_NAME_CLOUD_ACCOUNT_DATA, null, null);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_CLEAR_CLOUD_DATA_STATUS, status);
        return status;
    }

    /**
     * @brief Method used to clear all data from db for vehicle module.
     * @return int : Status.
     */
    public int clearAccountDataFromDbForVehicleModule() {
        int clearStatus = PersonalAccountServiceConstants.OPERATION_FAILURE;
        int clearStatusForAccountData = clearAccountDataFromDb();
        int clearStatusForSettings = clearSettingsDataFromDb();
        int clearStatusForCloudSettings = clearSecondPartyAppFromDb();
        if (clearStatusForAccountData != PersonalAccountServiceConstants.INVALID_VALUE
                || clearStatusForSettings != PersonalAccountServiceConstants.INVALID_VALUE
                || clearStatusForCloudSettings != PersonalAccountServiceConstants.INVALID_VALUE) {
            clearStatus = PersonalAccountServiceConstants.OPERATION_SUCCESS;
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_CLEAR_ACCOUNT_DATA_STATUS, clearStatus);
        return clearStatus;
    }

    /**
     * @brief Method used to clear account data from db.
     * @return int : Status.
     */
    public int clearAccountDataFromDb() {
        int status = sSqLiteDatabase
                .delete(TABLE_NAME_ACCOUNT_DETAILS, null, null);
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_CLEAR_ACCOUNT_DATA_DB_STATUS, status);
        return status;
    }

    /**
     * @brief Method used to clear vehicle data from db.
     */
    public void clearAccountVehicleDataFromDb() {
        SQLiteStatement statement = sSqLiteDatabase.compileStatement(QUERY_TO_DELETE_ACCOUNT_DATA_FOR_VEHICLE_MODULE);
        statement.bindLong(1, PersonalAccountServiceConstants.MODULE_VEHICLE);
        statement.execute();
    }

    /**
     * @brief This method is used to restore all settings to default profile.
     * @param accountId : currently active account.
     * @return int : status of operation; return 1 for failure, 0 for success
     */
    public int restoreVehicleModuleSettingsToDefault(int accountId) {
        int status = PersonalAccountListenerConstants.RESTORE_ACCOUNT_TO_DEFAULT_STATUS_FAILURE;
        if (accountId >= INVALID_ACCOUNT_ID) {
            SQLiteStatement statement = sSqLiteDatabase
                    .compileStatement(QUERY_TO_DELETE_ACCOUNT_DATA_EXCEPT_ONE_CONDITION);
            statement.bindLong(DATA_VALUE_ONE, accountId);
            statement.bindLong(DATA_VALUE_TWO, PersonalAccountServiceConstants.MODULE_STATUS_BAR);
            statement.bindString(DATA_VALUE_THREE, KEY_OF_PROFILE_ICON);
            statement.execute();
            status = PersonalAccountListenerConstants.RESTORE_ACCOUNT_TO_DEFAULT_STATUS_SUCCESS;
            PersonalAccountProviderManager.getInstance().clearData();
            PersonalAccountProviderManager.getInstance().clearCloudAccountData();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_RESTORE_VEHICLE_DATA_INVALID_ACC_ID);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_RESTORE_VEHICLE_DATA_DEFAULT_STATUS, status);
        return status;
    }

    /**
     * @brief Method to get row object
     * @param cursor : Instance of cursor
     * @return JSONObject : Instance of JSONObject
     */
    private JSONObject getRowObject(Cursor cursor) {
        int totalColumn = cursor.getColumnCount();
        JSONObject rowObject = new JSONObject();
        for (int i = PersonalAccountServiceConstants.STARTING_INDEX_ZERO; i < totalColumn; i++) {
            if (cursor.getColumnName(i) != null) {
                try {
                    if (cursor.getString(i) != null) {
                        rowObject.put(cursor.getColumnName(i), cursor.getString(i));
                    } else {
                        rowObject.put(cursor.getColumnName(i), PersonalAccountServiceConstants
                                .EMPTY_STRING);
                    }
                } catch (JSONException exception) {
                    sLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_DATABASE_GET_ACCOUNT_DATA_VALUE_JSON_EXCEPTION, exception.toString());
                }
            }
        }
        return rowObject;
    }

    /**
     * @brief Method to get sirius xm profile name
     * @param activeAccountId : active account id
     * @return String : Profile name
     */
    public String getSiriusXmProfile(int activeAccountId) {
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_SIRIUS_XM_PROFILE_ACTIVE_ACCOUNT_ID,
                activeAccountId);
        String[] selectionArguments = new String[]{String.valueOf(activeAccountId),
                String.valueOf(MODULE_RADIO), PersonalAccountServiceConstants.SXM_KEY};
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_SIRIUS_XM_PROFILE, selectionArguments);
        String value = null;
        if (cursor != null && cursor.moveToFirst()) {
            value = cursor.getString(FIRST_INDEX);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_SIRIUS_XM_PROFILE_CURSOR_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_SIRIUS_XM_PROFILE_NAME, value);
        return value;
    }

    /**
     * @brief Method to get account name
     * @param accountId : account id
     * @return String : account name
     */
    public String getAccountName(int accountId) {
        String accountName = DEFAULT_ACCOUNT_NAME;
        String[] selectionArguments = new String[]{String.valueOf(accountId)};
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_ACCOUNT_NAME, selectionArguments);
        if (cursor != null && cursor.moveToFirst()) {
            sLogUtility.info(PersonalAccountLogUtilityConstants.PA_DATABASE_GET_ACCOUNT_NAME_CURSOR_NOT_NULL);
            accountName = cursor.getString(FIRST_INDEX);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_ACCOUNT_NAME_CURSOR_IS_NULL);
        }
        return accountName;
    }


    /**
     * @brief Method to get getAllAccountDataListByAccountId
     * @param accountId : account id
     * @return personalAccountModuleInfoList : account name
     */
    public synchronized List<PersonalAccountModuleInfo> getAllAccountDataListByAccountId(int accountId) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ALL_ACCOUNTS_ENTRY);

        String[] selectionArguments = new String [] {String.valueOf(accountId)};

        Cursor cursor;
        cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_ALL_ACCOUNT_DATA, selectionArguments);
        List<PersonalAccountModuleInfo> personalAccountModuleInfoList = new ArrayList<>();

        if (cursor != null) {
            personalAccountModuleInfoList = processPersonalAccountModuleInfo(cursor);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_ALL_ACC_DATA_CURSOR_NULL);
        }
        return personalAccountModuleInfoList;
    }

    /**
     * @brief Method to get modules data by account id
     * @param accountId : id of account
     * @return personalAccountModuleInfoList : list other modules data
     */
    public synchronized List<PersonalAccountModuleInfo> getModuleDataListByAccountId(int accountId) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_MODULE_DATA_LIST_ENTRY);

        String[] selectionArguments = new String [] {String.valueOf(accountId),
                String.valueOf(MODULE_MEDIA), String.valueOf(accountId), String.valueOf(MODULE_RADIO)};

        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_MODULE_DATA_LIST_SEARCH_QUERY, selectionArguments.toString());
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_MODULE_VALUES, selectionArguments);
        List<PersonalAccountModuleInfo> personalAccountModuleInfoList = new ArrayList<>();
        if (cursor != null) {
            personalAccountModuleInfoList = processPersonalAccountModuleInfo(cursor);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_MODULE_DATA_LIST_CURSOR_NULL);
        }
        return personalAccountModuleInfoList;
    }

    /**
     * @brief Method to get getAllAccountDataListByAccountId
     * @param accountId : account id
     * @return personalAccountModuleInfoList : account name
     */
    public synchronized List<PersonalAccountModuleInfo> getAllSecondPartyAppDataListByAccountId(int accountId) {
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DB_GET_ALL_SECOND_APP_DATA_LIST_BY_ID, accountId);
        String[] selectionArguments = new String[]{String.valueOf(accountId)};
        Cursor cursor;
        cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_ALL_SECOND_PARTY_APP_ACCOUNT_DATA, selectionArguments);
        List<PersonalAccountModuleInfo> personalAccountModuleInfoList = new ArrayList<>();
        if (cursor != null) {
            personalAccountModuleInfoList = processPersonalAccountModuleInfo(cursor);
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_ALL_SCND_PART_APPDATA_CURSOR_NULL);
        }
        return personalAccountModuleInfoList;
    }

    /**
     * @brief Method to add data from cursor to personal account list.
     * @param cursor : cursor data.
     * @return List&lt;PersonalAccountData&gt; : List of account data from cursor.
     */
    private synchronized List<PersonalAccountModuleInfo> processPersonalAccountModuleInfo(Cursor cursor) {
        List<PersonalAccountModuleInfo> personalAccountModuleInfoList = new ArrayList<>();
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    PersonalAccountModuleInfo personalAccountModuleInfo = new PersonalAccountModuleInfo();
                    personalAccountModuleInfoList
                            .add(setAccountDataForPersonalAccountModuleInfo(cursor, personalAccountModuleInfo));
                    count = count + 1;
                } while (cursor.moveToNext());
            } else {
                sLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_DATABASE_NOT_MOVETOFIRST);
            }
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_COUNT, "Count" + count);
            cursor.close();
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_ADD_DATA_TO_ACCOUNT_LIST_CURSOR_NULL);
        }
        return personalAccountModuleInfoList;
    }

    /**
     * @brief Method to set cursor value to account data.
     * @param cursor : Cursor object.
     * @param personalAccountModuleInfo : Instance of PersonalAccountModuleInfo.
     * @return personalAccountModuleInfo : Instance of PersonalAccountModuleInfo after assigning value from cursor.
     */
    private synchronized PersonalAccountModuleInfo setAccountDataForPersonalAccountModuleInfo(Cursor cursor,
                                               PersonalAccountModuleInfo personalAccountModuleInfo) {
        if (cursor != null && personalAccountModuleInfo != null) {
            personalAccountModuleInfo.setAccountId(cursor
                    .getInt(cursor.getColumnIndex(COLUMN_ACCOUNT_DATA_ACCOUNT_ID)));
            personalAccountModuleInfo.setModuleId(cursor
                    .getInt(cursor.getColumnIndex(COLUMN_ACCOUNT_DATA_MODULE_ID)));

            personalAccountModuleInfo.setSettingKey(cursor
                    .getString(cursor.getColumnIndex(COLUMN_ACCOUNT_DATA_DATA_KEY)));
            personalAccountModuleInfo.setSettingValue(cursor
                    .getString(cursor.getColumnIndex(COLUMN_ACCOUNT_DATA_DATA_VALUE)));
        } else {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_SET_ACCOUNT_DATA_AVATAR_DATA_CURSOR_NULL);
        }
        return personalAccountModuleInfo;
    }

    /**
     * @brief Method write first avatars to DB
     * @param context : instance of Context
     * @param avatarDataList : list of PersonalAvatarData
     */
    public void writeAvatarDataToTable(List<PersonalAvatarData> avatarDataList, Context context) {
        String insertRowValues = "";
        String insertSqlQuery = " INSERT INTO " + TABLE_NAME_AVATAR + " ("
                + COLUMN_AVATAR_ID + ","
                + COLUMN_AVATAR_TYPE + ","
                + COLUMN_FIRST_RESOURCE_ID + ","
                + COLUMN_SECOND_RESOURCE_ID + ","
                + COLUMN_CATEGORY_TYPE + ","
                + COLUMN_CATEGORY_NAME + ") VALUES ";

        int index = DATA_VALUE_ONE;
        for (PersonalAvatarData avatarData : avatarDataList) {
            insertRowValues += "('" + index + "',"
                    + "'" + avatarData.getAvatarType() + "',"
                    + "'" + avatarData.getFirstResourceId() + "',"
                    + "'" + avatarData.getSecondResourceId() + "',"
                    + "'" + avatarData.getCategoryType() + "',"
                    + "'" + avatarData.getCategoryName() + "')";
            insertRowValues += ",";
            index++;
        }
        sSqLiteDatabase.beginTransaction();
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_WRITE_AVATAR_DATA_TO_TABLE_BEGIN_TRANS);
        try {
            insertRowValues = PersonalAccountServiceConstants.removeLastChar(insertRowValues);
            insertRowValues += ";";
            String mQuery = insertSqlQuery + insertRowValues;
            SQLiteStatement statement = sSqLiteDatabase.compileStatement(mQuery);
            statement.execute();
            sSqLiteDatabase.setTransactionSuccessful();
        } catch (SQLException e) {
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_WRITE_AVATAR_DATA_TO_TABLE_TRANS_EXCEPTION, e.getMessage());
        } finally {
            sSqLiteDatabase.endTransaction();
            sLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_WRITE_AVATAR_DATA_TO_TABLE_END_TRANS);
        }
    }

    /**
     * @brief fetching all account id's
     * @return list of account id
     */
    public List<Integer> getAllAccountsId() {
        List<Integer> idList = new ArrayList<>();
        Cursor cursor = sSqLiteDatabase.rawQuery(QUERY_TO_GET_ALL_ACCOUNT_IDS, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    idList.add(Integer.parseInt(cursor.getString(STARTING_INDEX_ZERO)));
                } while (cursor.moveToNext());
            }
            cursor.close();
        } else {
            sLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_DATABASE_GET_ALL_ACCOUNT_ID_CURSOR_NULL);
        }
        sLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_DATABASE_GET_ALL_ACCOUNT_ID_SIZE, idList.size());
        return idList;
    }

    /**
     * @brief This method used to allocating memory seat and accountId to preference
     * @param memorySeat memory seat value
     * @param accountId id of an account
     */
    private void allocateMemorySeatAccountIdToPreference(int memorySeat, int accountId) {
        PersonalAccountManager.getAccountManagerInstance().addMemorySeatIdToPreference(memorySeat, accountId);
    }
}