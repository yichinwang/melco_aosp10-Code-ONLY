/**
 * @file DeviceInfoDbHandler.java
 * @brief Sqlite helper class to manage Device DB.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Alen John Abraham
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerData;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerDbEventHandler;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceUtility;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief Sqlite helper class to manage DB.
 */
public class DeviceInfoDbHandler extends SQLiteOpenHelper {

    /**
     * Constant for repeating literal 'Cursor is null or empty'.
     */
    private static final String DIDH_CURSOR_NULL_EMPTY = "Cursor is null or empty";

    /**
     * Constant for repeating literal 'onUpgrade'.
     */
    private static final String DIDH_ON_UPGRADE = "onUpgrade";

    /**
     * Constant for repeating literal 'Data insertion failed'.
     */
    private static final String DIDH_DATA_INS_FAIL = "Data insertion failed";

    /**
     * Constant for repeating literal 'Data insertion successful'.
     */
    private static final String DIDH_DATA_INS_SUCCESS = "Data insertion successful";

    /**
     * Constant for repeating literal 'No Data Deleted'.
     */
    private static final String DIDH_NO_DATA_DELETED = "No Data Deleted";

    /**
     * Constant for repeating literal 'deleteDeviceFavorite SQLException : '.
     */
    private static final String DIDH_DDF_SQL_EXCE = "deleteDeviceFavorite SQLException : ";

    /**
     * Constant for repeating literal 'No Data updated'.
     */
    private static final String DIDH_NO_DATA_UPD = "No Data updated";

    /**
     * Constant for repeating literal 'No Data updated'.
     */
    private static final String DIDH_CDIID_SQL_EXE = "checkDeviceIdInDb  SQLException ";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;

    /**
     * Contains DB name.
     */
    private static final String DB_NAME = DeviceServiceConstants.DEVICE_DB_NAME;

    /**
     * Contains query to create device table.
     */
    private static final String QUERY_CREATE_DEVICE_TABLE
            = "create table %s (%s VARCHAR PRIMARY KEY )";

    /**
     * Contains query to create HeadUnit name table.
     */
    private static final String QUERY_CREATE_HU_NAME_TABLE
            = "create table %s (%s VARCHAR PRIMARY KEY )";

    /**
     * Query structure to drop table
     */
    private static final String QUERY_DROP_TABLE = "DROP TABLE IF EXISTS %s";

    /**
     * Query structure to search all tables.
     */
    private static final String QUERY_ALL_TABLE_LIST = "SELECT %s FROM %s WHERE TYPE = '%s'";

    /**
     * Contains query to create favorites table.
     */
    private static final String QUERY_CREATE_FAVORITES_TABLE
            = "create table %s (%s INTEGER PRIMARY KEY AUTOINCREMENT , %s VARCHAR  ,"
            + "%s VARCHAR  UNIQUE  , "
            + "FOREIGN KEY (%s) REFERENCES %s(%s) ON DELETE CASCADE )";

    /**
     * Contains query to create settings table.
     */
    private static final String QUERY_CREATE_SETTINGS_TABLE
            = "create table %s(%s INTEGER  "
            + "PRIMARY KEY  AUTOINCREMENT  ,%s VARCHAR  UNIQUE ,"
            + "%s INTEGER  ,%s VARCHAR  ,%s VARCHAR  ,%s INTEGER  ,"
            + "%s INTEGER  ,%s VARCHAR  ,%s INTEGER  ,%s INTEGER ,"
            + "%s INTEGER  ,%s INTEGER  , "
            + "%s INTEGER  ,%s INTEGER  , %s VARCHAR ,"
            + "%s VARCHAR,  %s VARCHAR,%s INTEGER  ,"
            + "FOREIGN KEY (%s) REFERENCES %s(%s) "
            + "ON DELETE CASCADE )";

    /**
     * Contains Query to create supported profile table.
     */
    private static final String QUERY_CREATE_SUPPORTED_PROFILES_TABLE =
            "create table %s(%s INTEGER  "
                    + ",%s INTEGER  "
                    + ", FOREIGN KEY (%s) REFERENCES "
                    + "%s(%s) ON DELETE CASCADE )";

    /**
     * Contains Query to connected profiles table.
     */
    private static final String QUERY_CONNECTED_PROFILES_TABLE =
            "create table %s(%s INTEGER "
                    + ",%s INTEGER  "
                    + ", FOREIGN KEY (%s) REFERENCES "
                    + "%s(%s) ON DELETE CASCADE )";

    /**
     * Contains Query to create global settings table.
     */
    private static final String QUERY_CREATE_GLOBAL_SETTINGS_TABLE =
            "create table %s(%s INTEGER PRIMARY KEY "
                    + ",%s VARCHAR  "
                    + ",%s INTEGER )";

    /**
     * contains Query to insert value to global settings table.
     */
    private static final String QUERY_INSERT_GLOBAL_SETTINGS_TABLE =
            "insert into %s (%s,%s,%s) values (%s, '%s',%s)";

    /**
     * Contains query to get sorted device list.
     */
    private static final String QUERY_GET_SORTED_DEVICE_LIST
            = "SELECT * FROM (SELECT * FROM "
            + "(SELECT * FROM (SELECT  %s.%s , %s.%s , "
            + "%s.%s ,%s.%s ,%s.%s ,%s.%s FROM %s %s "
            + "LEFT JOIN %s %s ON  %s.%s= %s.%s) "
            + "ORDER BY %s  DESC) ORDER BY %s  DESC) "
            + "ORDER BY  CASE WHEN %s IS  NULL  THEN  %s ELSE  %s   END  ,%s";

    /**
     * Contains query to get favorite list.
     */
    private static final String QUERY_GET_FAVORITE_LIST
            = "SELECT %s FROM %s where %s='%s' ";

    /**
     * Contains query to get settings id from device.
     */
    private static final String QUERY_GET_SETTINGS_ID_FROM_DEVICE
            = "SELECT %s FROM %s WHERE %s='%s'";

    /**
     * Contains query to get favorite index from device id
     */
    private static final String QUERY_FAVORITE_UNIQUE_ID_FROM_DEVICE_ID
            = "SELECT %s FROM %s WHERE %s='%s' AND %s='%s'";

    /**
     * Contains query to get current active state
     */
    private static final String QUERY_GET_CURRENT_ACTIVE_STATE
            = "SELECT %s FROM %s WHERE %s='%s'";

    /**
     * Contains query to get current active state
     */
    private static final String QUERY_GET_PROFILE_ENABLE_STATUS
            = "SELECT %s FROM %s WHERE %s='%s'";

    /**
     * Contains query to get supported profile list.
     */
    private static final String QUERY_GET_SUPPORTED_PROFILE
            = "SELECT %s FROM %s WHERE %s=";

    /**
     * Contains query to get supported profile list.
     */
    private static final String QUERY_GET_CONNECTED_PROFILE
            = "SELECT %s FROM %s WHERE %s=";

    /**
     * Contains query to check device id in db.
     */
    private static final String QUERY_CHECK_DEVICE_ID_IN_DB
            = "SELECT * FROM %s WHERE %s = '%s'";

    /**
     * Contains query to check device id in db.
     */
    private static final String QUERY_CHECK_CONNECTION_ID_IN_DB
            = "SELECT * FROM %s WHERE %s = '%s'";

    /**
     * Contains query to check device id in db.
     */
    private static final String QUERY_ALL_DEVICE_ID_IN_DB
            = "SELECT * FROM %s ";

    /**
     * Contains query to check device id in db.
     */
    private static final String QUERY_GET_GLOBAL_SETTINGS
            = "SELECT * FROM %s WHERE %s = '%s' AND %s = %s";

    /**
     * Contains query to check device favorite in db.
     */
    private static final String QUERY_CHECK_DEVICE_FAVORITE_IN_DB
            = "SELECT * FROM %s WHERE %s = '%s' AND %s = '%s'";

    /**
     * Contains Query to create total count disconnection.
     */
    private static final String QUERY_CREATE_DISCONNECTION_COUNTER_TABLE =
            "create table %s(%s INTEGER PRIMARY KEY "
                    + ",%s INTEGER )";

    /**
     * Contains query to check ignitionId in db.
     */
    private static final String QUERY_GET_MAX_ID_FROM_DISCONNECTION_COUNTER
            = "SELECT MAX (%s) FROM %s";

    /**
     * Contains query to check ignitionId in db.
     */
    private static final String QUERY_GET_DISCONNECTION_COUNT
            = "SELECT %s FROM %s ORDER BY %s DESC LIMIT %s";

    /**
     * Contains Query to create last pairing status.
     */
    private static final String QUERY_CREATE_LAST_PAIRING_STATUS_TABLE =
            "create table %s(%s VARCHAR , %s INTEGER)";

    /**
     * Contains query to check last pairing status in db.
     */
    private static final String QUERY_GET_LAST_PAIRING_STATUS
            = "SELECT * FROM %s ";

    /**
     * Contains query to get HeadUnit name from HeadUnit name table.
     */
    private static final String QUERY_GET_HU_NAME
            = "SELECT * FROM %s ";

    /**
     * Contains query to get deviceId from Settings table.
     */
    private static final String QUERY_GET_DEVICE_ID_FROM_SETTINGS_TABLE
            = "SELECT %s FROM %s where %s='%s' ";

    /**
     * Contains query to check largest device active time in db.
     */
    private static final String QUERY_GET_LARGEST_ACTIVE_DEVICE_TIME
            = "SELECT MAX (%s) FROM %s";

    /**
     * Contains query to reset device active time in db.
     */
    private static final String QUERY_RESET_ACTIVE_DEVICE_TIME
            = "UPDATE %s SET %s = (%s - (SELECT MIN(%s) FROM %s))";

    /**
     * DeviceInfoDbHandler instance
     */
    private static DeviceInfoDbHandler sInstance;

    /**
     *  Instance of SQLiteDatabase.
     */
    private static SQLiteDatabase sSqLiteDatabase;

    /**
     * Handler instance to handle database messages from callbacks.
     */
    private DeviceManagerDbEventHandler mDeviceManagerDbEventHandler;

    /**
     * Instance of IDeviceListManagerListener
     */
    private IDeviceListManagerListener mDeviceListListener = null;

    /**
     * Instance of defaultCounter
     */
    private long mDefaultCounter;

    /**
     * @brief DeviceInfoDbHandler default Constructor
     * @param context : Context Instance
     * @param deviceListManager : Instance of IDeviceListManagerListener.
     */
    private DeviceInfoDbHandler(Context context, IDeviceListManagerListener deviceListManager) {
        super(context, DB_NAME, null, DeviceServiceConstants.DEVICE_DB_VERSION);
        mDefaultCounter = DeviceServiceConstants.CONST_LARGEST_ACTIVE_TIME_INVALID;
        sSqLiteDatabase = getSqLiteDbInstance();
        mDeviceListListener = deviceListManager;
        mDeviceManagerDbEventHandler = new DeviceManagerDbEventHandler(this);
    }

    /**
     * @brief To get the instance of DeviceInfoDbHandler.
     * @param context : Context Instance
     * @param deviceListManager : Instance of IDeviceListManagerListener.
     * @return DeviceInfoDbHandler : DeviceInfoDbHandler instance.
     */
    public static synchronized DeviceInfoDbHandler getInstance(Context context,
                                                               IDeviceListManagerListener deviceListManager) {
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        if (sInstance == null) {
            sInstance = new DeviceInfoDbHandler(context, deviceListManager);
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "sInstance is not null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DIDH_GI_INSTANCE);
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to convert string to map
     * @param mapData : Map as string
     * @return Map&lt;Integer,Boolean&gt; : ProfileStatusMap
     */
    public static Map<Integer, Boolean> getMapFromString(String mapData) {

        Properties props = new Properties();
        try {
            props.load(new StringReader(mapData.substring(DeviceServiceConstants.ARRAY_INDEX_ONE,
                    mapData.length() - DeviceServiceConstants.ARRAY_INDEX_ONE)
                    .replace(", ", "\n")));
        } catch (IOException ioException) {
            TraceLog.exceptionLog("Exception in getMapFromString", ioException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_MAP_FROM_STRING_EXCEPTION,
                    ioException.getMessage(), "Exception in getMapFromString" + ioException.getMessage());
        }

        Map<Integer, Boolean> profileStatusMap = new HashMap<>();
        for (Map.Entry<Object, Object> object : props.entrySet()) {
            Boolean value = Boolean.valueOf((String) object.getValue());
            profileStatusMap.put(Integer.valueOf((String) object.getKey()), value);
        }
        return profileStatusMap;
    }

    /**
     * @brief Creates the DB.
     * @param db : DB object.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {

        TraceLog.entryLog();

        String createDeviceTable = String.format(QUERY_CREATE_DEVICE_TABLE,
                DeviceServiceConstants.TABLE_NAME_DEVICE,
                DeviceServiceConstants.COLUMN_DEVICE_ID);
        db.execSQL(createDeviceTable);

        String createFavoritesTableQuery = String.format(QUERY_CREATE_FAVORITES_TABLE,
                DeviceServiceConstants.TABLE_NAME_FAVORITES,
                DeviceServiceConstants.COLUMN_UNIQUE_ID,
                DeviceServiceConstants.COLUMN_USER_PROFILE,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                DeviceServiceConstants.TABLE_NAME_DEVICE,
                DeviceServiceConstants.COLUMN_DEVICE_ID);
        db.execSQL(createFavoritesTableQuery);

        String createSettingsTableQuery = String.format(QUERY_CREATE_SETTINGS_TABLE,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                DeviceServiceConstants.COLUMN_SETTINGS_ID,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                DeviceServiceConstants.COLUMN_CHARGE_ONLY_MODE,
                DeviceServiceConstants.COLUMN_ENABLE_PROFILE_STATUS,
                DeviceServiceConstants.COLUMN_DEVICE_NAME,
                DeviceServiceConstants.COLUMN_DND_AUTO_REPLY_STATUS,
                DeviceServiceConstants.COLUMN_DND_AUTO_REPLY_MSG_OPTION_STATUS,
                DeviceServiceConstants.COLUMN_CUSTOM_AUTO_REPLY_MESSAGE,
                DeviceServiceConstants.COLUMN_DND_AUTO_REPLY_OPTION,
                DeviceServiceConstants.COLUMN_DEVICE_IPHONE_STATUS,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID,
                DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE,
                DeviceServiceConstants.COLUMN_USB_SERIAL_NO,
                DeviceServiceConstants.COLUMN_PROJECTION_CAPABILITIES,
                DeviceServiceConstants.COLUMN_BLUETOOTH_DEVICE_ADDRESS,
                DeviceServiceConstants.COLUMN_DEVICE_TYPE,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                DeviceServiceConstants.TABLE_NAME_DEVICE,
                DeviceServiceConstants.COLUMN_DEVICE_ID
        );
        db.execSQL(createSettingsTableQuery);

        String createSupportedProfilesTableQuery = String
                .format(QUERY_CREATE_SUPPORTED_PROFILES_TABLE,
                        DeviceServiceConstants.TABLE_NAME_SUPPORTED_PROFILES,
                        DeviceServiceConstants.COLUMN_PROFILE,
                        DeviceServiceConstants.COLUMN_SETTINGS_ID,
                        DeviceServiceConstants.COLUMN_SETTINGS_ID,
                        DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                        DeviceServiceConstants.COLUMN_SETTINGS_ID
                );
        db.execSQL(createSupportedProfilesTableQuery);


        String createConnectedProfilesTableQuery = String
                .format(QUERY_CONNECTED_PROFILES_TABLE,
                        DeviceServiceConstants.TABLE_NAME_CONNECTED_PROFILES,
                        DeviceServiceConstants.COLUMN_PROFILE,
                        DeviceServiceConstants.COLUMN_SETTINGS_ID,
                        DeviceServiceConstants.COLUMN_SETTINGS_ID,
                        DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                        DeviceServiceConstants.COLUMN_SETTINGS_ID
                );
        db.execSQL(createConnectedProfilesTableQuery);

        String createGlobalSettingsTableQuery = String
                .format(QUERY_CREATE_GLOBAL_SETTINGS_TABLE,
                        DeviceServiceConstants.TABLE_NAME_GLOBAL_SETTINGS,
                        DeviceServiceConstants.COLUMN_SETTING_TYPE,
                        DeviceServiceConstants.COLUMN_USER_PROFILE,
                        DeviceServiceConstants.COLUMN_ENABLED
                );
        db.execSQL(createGlobalSettingsTableQuery);

        //enable multi-phone support.
        String insertValueToGlobalSettingsTable = String
                .format(QUERY_INSERT_GLOBAL_SETTINGS_TABLE,
                        DeviceServiceConstants.TABLE_NAME_GLOBAL_SETTINGS,
                        DeviceServiceConstants.COLUMN_SETTING_TYPE,
                        DeviceServiceConstants.COLUMN_USER_PROFILE,
                        DeviceServiceConstants.COLUMN_ENABLED,
                        DeviceServiceConstants.COLUMN_SETTINGS_TYPE_MULTIPHONE,
                        DeviceServiceConstants.USER_PROFILE_DEFAULT_ID,
                        DeviceServiceConstants.CONST_ENABLED
                );
        db.execSQL(insertValueToGlobalSettingsTable);

        String createDisconnectionCounterTableQuery = String
                .format(QUERY_CREATE_DISCONNECTION_COUNTER_TABLE,
                        DeviceServiceConstants.TABLE_NAME_DISCONNECTION_COUNTER,
                        DeviceServiceConstants.COLUMN_IGNITION_ID,
                        DeviceServiceConstants.COLUMN_PHONE_COUNTER
                );
        db.execSQL(createDisconnectionCounterTableQuery);

        String createLastPairingStatusTableQuery = String
                .format(QUERY_CREATE_LAST_PAIRING_STATUS_TABLE,
                        DeviceServiceConstants.TABLE_NAME_LAST_PAIRING_STATUS,
                        DeviceServiceConstants.COLUMN_DEVICE_ID,
                        DeviceServiceConstants.COLUMN_PAIRING_STATUS
                );
        db.execSQL(createLastPairingStatusTableQuery);

        String createHuNameTableQuery = String
                .format(QUERY_CREATE_HU_NAME_TABLE,
                        DeviceServiceConstants.TABLE_NAME_HU_NAME,
                        DeviceServiceConstants.COLUMN_HU_NAME
                );
        db.execSQL(createHuNameTableQuery);

        TraceLog.exitLog();
    }

    /**
     * @brief Configure the db.
     * @param db : DB to be updated
     */
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        TraceLog.entryLog();
        db.setForeignKeyConstraintsEnabled(true);
        TraceLog.exitLog();
    }

    /**
     * @brief Upgrades the db.
     * @param db : DB to be updated
     * @param oldVersion : old version
     * @param newVersion : new version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        sLogUtility.info(DeviceManagerServiceLogIds.DEVICE_INFO_DB_ON_UPGRADED_VERSION,
                new Integer[]{oldVersion, newVersion});
        dropAllTables(db);
        onCreate(db);
        if (mDeviceListListener != null) {
            mDeviceListListener.getBondedDeviceListFromHu();
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_INFO_DEVICE_LIST_LISTENER_NULL);
        }
    }

    /**
     * @brief method to upgrade DB to version 2
     * @param db : DB to be updated.
     */
    private void dropAllTables(SQLiteDatabase db) {
        sLogUtility.info(DeviceManagerServiceLogIds.DEVICE_DB_UPGRADED_TO_VERSION_TWO);
        String tableQuery = String.format(QUERY_ALL_TABLE_LIST, DeviceServiceConstants
                        .TABLE_NAME, DeviceServiceConstants.CONST_SQLITE_MASTER,
                DeviceServiceConstants.CONST_TABLE);
        Cursor cursor = db.rawQuery(tableQuery, null);
        try {
            if (cursor != null && !cursor.isClosed() && cursor.moveToFirst()) {
                do {
                    String tableName = cursor.getString(cursor.getColumnIndex(DeviceServiceConstants
                            .TABLE_NAME));
                    if (!tableName.equals(DeviceServiceConstants.TABLE_SQLITE_SEQUENCE)
                            && !tableName.equals(DeviceServiceConstants.TABLE_ANDROID_METADATA)) {
                        String dropDeviceTable = String.format(QUERY_DROP_TABLE,
                                tableName);
                        db.execSQL(dropDeviceTable);
                    }
                } while (cursor.moveToNext());
            } else {
                TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
            }
        }
    }

    /**
     * @brief Creates Query for getSortedDeviceListQuery
     * @return String : SortedDeviceListQuery query
     */
    public String getSortedDeviceListQuery() {
        return String.format(QUERY_GET_SORTED_DEVICE_LIST,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS_SHORT,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS_SHORT,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS_SHORT,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS_SHORT,
                DeviceServiceConstants.COLUMN_BLUETOOTH_DEVICE_ADDRESS,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS_SHORT,
                DeviceServiceConstants.COLUMN_PROJECTION_CAPABILITIES,
                DeviceServiceConstants.TABLE_NAME_FAVORITES_SHORT,
                DeviceServiceConstants.COLUMN_UNIQUE_ID,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS_SHORT,
                DeviceServiceConstants.TABLE_NAME_FAVORITES,
                DeviceServiceConstants.TABLE_NAME_FAVORITES_SHORT,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS_SHORT,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                DeviceServiceConstants.TABLE_NAME_FAVORITES_SHORT,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                DeviceServiceConstants.COLUMN_UNIQUE_ID,
                DeviceServiceConstants.CONST_ENABLED,
                DeviceServiceConstants.CONST_DISABLED,
                DeviceServiceConstants.COLUMN_UNIQUE_ID
        );
    }

    /**
     * @brief Creates Query for getFavoriteDeviceListQuery
     * @param userProfileId : Profile id for a particular user.
     * @return String : FavoriteDeviceList
     */
    public String getFavoriteDeviceListQuery(String userProfileId) {

        String favoriteSelectionQuery = String.format(QUERY_GET_FAVORITE_LIST,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                DeviceServiceConstants.TABLE_NAME_FAVORITES,
                DeviceServiceConstants.COLUMN_USER_PROFILE,
                userProfileId);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "favoriteQuery : " + favoriteSelectionQuery);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_SELECTION_QUERY,
                favoriteSelectionQuery, "favoriteQuery");
        return favoriteSelectionQuery;

    }

    /**
     * @brief Creates Query for getSettingsIdFromDeviceIdQuery
     * @param deviceId : device id of the device
     * @return String : query to get settings id from device id
     */
    public String getSettingsIdFromDeviceIdQuery(String deviceId) {
        return String.format(QUERY_GET_SETTINGS_ID_FROM_DEVICE,
                DeviceServiceConstants.COLUMN_SETTINGS_ID,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
    }

    /**
     * @brief Creates Query for getFavoriteIndexFromDeviceId
     * @param deviceId : device id of the device
     * @param userProfileId : Profile id of the user
     * @return String : query to get favorite index from device id
     */
    public String checkUniqueIdFavoriteDbQuery(String deviceId, String userProfileId) {
        return String.format(QUERY_FAVORITE_UNIQUE_ID_FROM_DEVICE_ID,
                DeviceServiceConstants.COLUMN_UNIQUE_ID,
                DeviceServiceConstants.TABLE_NAME_FAVORITES,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                deviceId,
                DeviceServiceConstants.COLUMN_USER_PROFILE,
                userProfileId);
    }

    /**
     * @brief Creates Query for getCurrentActiveState
     * @param deviceId : device id of the device
     * @return String : Query for getCurrentActiveState
     */
    public String getCurrentActiveStateQuery(String deviceId) {
        return String.format(QUERY_GET_CURRENT_ACTIVE_STATE,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                deviceId);
    }


    /**
     * @brief Creates Query for getSupportedProfiles Query
     * @return String : Supported Profiles query
     */
    public String getSupportedProfilesQuery() {
        return String.format(QUERY_GET_SUPPORTED_PROFILE,
                DeviceServiceConstants.COLUMN_PROFILE,
                DeviceServiceConstants.TABLE_NAME_SUPPORTED_PROFILES,
                DeviceServiceConstants.COLUMN_SETTINGS_ID);
    }

    /**
     * @brief Creates Query for getCurrentActiveState
     * @param deviceId : device id of the device
     * @return String : Query for getCurrentActiveState
     */
    private String getProfileEnableStatusQuery(String deviceId) {
        return String.format(QUERY_GET_PROFILE_ENABLE_STATUS,
                DeviceServiceConstants.COLUMN_ENABLE_PROFILE_STATUS,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                deviceId);
    }

    /**
     * @brief Creates Query for getConnectedProfiles Query
     * @return String : Supported Profiles query
     */
    private String getConnectedProfilesQuery() {
        return String.format(QUERY_GET_CONNECTED_PROFILE,
                DeviceServiceConstants.COLUMN_PROFILE,
                DeviceServiceConstants.TABLE_NAME_CONNECTED_PROFILES,
                DeviceServiceConstants.COLUMN_SETTINGS_ID);
    }

    /**
     * @brief Creates Query for getAllDeviceSettingsQuery
     * @return String : query for getting all device settings
     */
    public String getAllDeviceSettingsQuery() {
        return DeviceServiceConstants.CONST_SELECT_ALL_FROM
                + DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS;

    }

    /**
     * @brief Creates Query for isDeviceIdInDb
     * @param deviceId : device id of the device
     * @return String : query for checkDeviceIdInDbQuery method
     */
    public String checkDeviceIdInDbQuery(String deviceId) {
        return String.format(QUERY_CHECK_DEVICE_ID_IN_DB,
                DeviceServiceConstants.TABLE_NAME_DEVICE,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                deviceId);
    }

    /**
     * @brief Creates Query for checkConnectionManagerIdInDb
     * @param connectionManagerDevId : connection Manager id of the device
     * @return String : query for check connection Manager id In Db Query method
     */
    public String checkConnectionIdInDbQuery(int connectionManagerDevId) {
        return String.format(QUERY_CHECK_CONNECTION_ID_IN_DB,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID,
                connectionManagerDevId);
    }

    /**
     * @brief Creates Query for isDeviceIdInDb
     * @return String : query for checkDeviceIdInDbQuery method
     */
    public String getAllDevices() {
        return String.format(QUERY_ALL_DEVICE_ID_IN_DB,
                DeviceServiceConstants.TABLE_NAME_DEVICE);
    }

    /**
     * @brief Creates Query for isDeviceIdInDb
     * @param userProfile : String user profile id
     * @param settingsType : Integer settings type
     * @return String : query for checkDeviceIdInDbQuery method
     */
    private String getGlobalSettingsQuery(String userProfile, int settingsType) {
        return String.format(QUERY_GET_GLOBAL_SETTINGS,
                DeviceServiceConstants.TABLE_NAME_GLOBAL_SETTINGS,
                DeviceServiceConstants.COLUMN_USER_PROFILE,
                userProfile,
                DeviceServiceConstants.COLUMN_SETTING_TYPE,
                settingsType);
    }

    /**
     * @brief Creates Query for checkDeviceFavoriteInDb
     * @param deviceId : device id of the device
     * @param userProfile : userprofile id
     * @return String : query for checkDeviceIdInDbQuery method
     */
    public String checkDeviceFavoriteInDbQuery(String deviceId, String userProfile) {
        return String.format(QUERY_CHECK_DEVICE_FAVORITE_IN_DB,
                DeviceServiceConstants.TABLE_NAME_FAVORITES,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                deviceId,
                DeviceServiceConstants.COLUMN_USER_PROFILE,
                userProfile);
    }

    /**
     * @brief Creates Query for get deviceId from settings table
     * @param usbSerialNumber : USB serial number
     * @return String : query to get device id from settings table.
     */
    private String getDeviceIdFromUsbSerialNumberQuery(String usbSerialNumber) {
        return String.format(QUERY_GET_DEVICE_ID_FROM_SETTINGS_TABLE,
                DeviceServiceConstants.COLUMN_DEVICE_ID,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                DeviceServiceConstants.COLUMN_USB_SERIAL_NO, usbSerialNumber);
    }

    /**
     * @brief Creates conditions for favorite value update and delete.
     * @return String : returns Favorite index update / delete where conditions
     */
    public String getFavoriteConditions() {

        String favoriteConditions = DeviceServiceConstants.COLUMN_USER_PROFILE
                + DeviceServiceConstants.CONST_EQUALS_WHERE
                + DeviceServiceConstants.QUERY_AND
                + DeviceServiceConstants.COLUMN_DEVICE_ID
                + DeviceServiceConstants.CONST_EQUALS_WHERE;

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "favoriteConditions : " + favoriteConditions);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_CONDITIONS,
                favoriteConditions, "favoriteConditions");


        return favoriteConditions;

    }

    /**
     * @brief Creates conditions for favorite value update conditions.
     * @return String : returns Favorite index update where conditions
     */
    public String getFavoriteUpdateConditions() {

        String favoriteUpdateConditions = DeviceServiceConstants.COLUMN_USER_PROFILE
                + DeviceServiceConstants.CONST_EQUALS_WHERE
                + DeviceServiceConstants.QUERY_AND
                + DeviceServiceConstants.COLUMN_UNIQUE_ID
                + DeviceServiceConstants.CONST_EQUALS_WHERE;

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "favoriteUpdateConditions : " + favoriteUpdateConditions);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_UPDATE_CONDITIONS,
                favoriteUpdateConditions, "favoriteUpdateConditions");

        return favoriteUpdateConditions;

    }

    /**
     * @brief This method will return the sorted list of device ID's
     * @return ArrayList&lt;String&gt; : Sorted Device List as a string array
     */
    public ArrayList<String> getSortedDeviceList() {
        TraceLog.entryLog();
        ArrayList<String> sortedList = new ArrayList<>();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            String sortingQuery = getSortedDeviceListQuery();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "sortingQuery : "
                    + sortingQuery);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_SORTED_DEVICE_LIST,
                    sortingQuery);
            Cursor cursor = database.rawQuery(sortingQuery, null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    while (cursor.moveToNext()) {
                        String bluetoothAddress = cursor.getString(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_BLUETOOTH_DEVICE_ADDRESS));
                        String projectionCap = cursor.getString(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_PROJECTION_CAPABILITIES));
                        if ((bluetoothAddress != null && !bluetoothAddress.isEmpty())
                                || DeviceUtility.isWiredAaCpAvailable(projectionCap)) {
                            sortedList.add(cursor.getString(cursor.getColumnIndex(
                                    DeviceServiceConstants.COLUMN_DEVICE_ID)));
                        }
                        String deviceDetails = "DId : " + cursor.getString(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_DEVICE_ID));
                        deviceDetails += " state : " + cursor.getString(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE));
                        deviceDetails += " time : " + cursor.getString(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME));
                        deviceDetails += " BT A : " + cursor.getString(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_BLUETOOTH_DEVICE_ADDRESS));
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceDetails : "
                                + deviceDetails);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_DI_DB_HANDLER_GET_SORTED_DEVICE_LIST_DEVICE,
                                deviceDetails);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getSortedDeviceList SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SORTED_DEVICE_LIST_SQL_EXCEPTION,
                    sqlException.toString(), "getSortedDeviceList SQLException");

        }
        TraceLog.exitLog();
        return sortedList;
    }


    /**
     * @brief Method to add favorite data to the table.
     * @param userProfileId : User profile ID.
     * @param deviceId : Device id of a particular device.
     * @return boolean : Returns True if favorite insert is success or else false.
     */
    public boolean insertDeviceFavorite(String userProfileId, String deviceId) {
        TraceLog.entryLog();
        boolean insertStatus = false;
        if (deviceId != null && !deviceId.equals(DeviceServiceConstants.CONST_EMPTY)) {
            ContentValues insertFavoriteValues = new ContentValues();
            insertFavoriteValues.put(DeviceServiceConstants.COLUMN_USER_PROFILE,
                    userProfileId != null ? userProfileId :
                            DeviceServiceConstants.USER_PROFILE_DEFAULT_ID);
            insertFavoriteValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);

            try {
                SQLiteDatabase sqLiteDatabase = getSqLiteDbInstance();
                long result;

                result = sqLiteDatabase.insert(DeviceServiceConstants.TABLE_NAME_FAVORITES,
                        null, insertFavoriteValues);

                if (result == DeviceServiceConstants.INDEX_MINUS_ONE) {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DIDH_DATA_INS_FAIL);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DATA_INSERTION_FAIL,
                            DIDH_DATA_INS_FAIL, DIDH_DATA_INS_FAIL);
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            DIDH_DATA_INS_SUCCESS);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DATA_INSERTION_SUCCESS,
                            "Data inserted", DIDH_DATA_INS_SUCCESS);
                    insertStatus = true;
                }
            } catch (SQLException sqlException) {
                TraceLog.exceptionLog("insertDeviceFavorite SQLException : ", sqlException);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_INSERT_DEVICE_FAVORITE_SQL_EXCEPTION,
                        sqlException.toString(), "insertDeviceFavorite SQLException");
            }

        }
        TraceLog.exitLog();
        return insertStatus;
    }

    /**
     * @brief Method to add  insertIphoneStatus data to the table.
     * @param info : Iphone or android device info
     * @param deviceId : DeviceId of the device
     * @return boolean : Returns True if deviceinfo insert is success or else false.
     */
    public boolean updateIphoneStatusDb(boolean info, String deviceId) {
        TraceLog.entryLog();
        boolean insertStatus = false;

        int iphoneStatus = (info) ? DeviceServiceConstants.CONST_ENABLED
                : DeviceServiceConstants.CONST_DISABLED;
        ContentValues insertIphoneStatus = new ContentValues();
        insertIphoneStatus.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
        insertIphoneStatus.put(DeviceServiceConstants.COLUMN_DEVICE_IPHONE_STATUS, iphoneStatus);
        try {
            SQLiteDatabase sqLiteDatabase = getSqLiteDbInstance();
            long result;
            result = sqLiteDatabase.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    insertIphoneStatus, DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});

            if (result == DeviceServiceConstants.INDEX_MINUS_ONE) {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, DIDH_DATA_INS_FAIL);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        DIDH_DATA_INS_SUCCESS);
                insertStatus = true;
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("insertIphoneStatus SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_INSERT_DEVICE_INFO_SQL_EXCEPTION,
                    sqlException.toString(), "insertIphoneStatus SQLException");
        }
        TraceLog.exitLog();
        return insertStatus;
    }

    /**
     * @brief Method to update / replace favorite data to the table.
     * @param userProfileId : User profile ID.
     * @param favUniqueId : Favorite unique id of a particular device.
     * @param deviceId : Device id of a particular device.
     * @return boolean : Returns True if favorite update is success or else false.
     */
    public boolean updateDeviceFavorite(String userProfileId, String deviceId,
                                        int favUniqueId) {
        TraceLog.entryLog();
        boolean updateStatus
                = updateFavoriteData(userProfileId, favUniqueId, deviceId);
        TraceLog.exitLog();
        return updateStatus;
    }

    /**
     * @brief Method to remove favorite one data from the table.
     * @param userProfileId : User profile ID.
     * @param deviceId : Device id of a particular device.
     * @return boolean : Returns True if favorite delete is success or else false.
     */
    public boolean deleteDeviceFavorite(String userProfileId, String deviceId) {
        TraceLog.entryLog();
        boolean deleteStatus = false;
        try {
            SQLiteDatabase sqLiteDatabase = getSqLiteDbInstance();
            int result;
            String deleteFilterColumns = getFavoriteConditions();

            result = sqLiteDatabase.delete(DeviceServiceConstants.TABLE_NAME_FAVORITES,
                    deleteFilterColumns, new String[]
                    {userProfileId, deviceId});

            if (result > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Data Deleted Successfully");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DATA_DELETION_SUCCESS,
                        "Data Deleted ", "Data Deleted Successfully");
                deleteStatus = true;
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DIDH_NO_DATA_DELETED);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_NO_DATA_DELETED,
                        DIDH_NO_DATA_DELETED, DIDH_NO_DATA_DELETED);
            }

        } catch (SQLException sqlException) {
            TraceLog.exceptionLog(DIDH_DDF_SQL_EXCE, sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DELETE_DEVICE_FAVORITE_SQL_EXCEPTION,
                    sqlException.getMessage(), DIDH_DDF_SQL_EXCE + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return deleteStatus;
    }

    /**
     * @brief Method to update favorite data to the table.
     * @param userProfileId : User profile ID.
     * @param favUniqueId : Favorite unique of a particular device.
     * @param deviceId : Device id of a particular device.
     * @return boolean : Returns True if favorite update is success or else false.
     */
    private boolean updateFavoriteData(String userProfileId, int favUniqueId, String deviceId) {
        TraceLog.entryLog();
        boolean updateStatus = false;
        if (deviceId != null && !deviceId.equals(DeviceServiceConstants.CONST_EMPTY)) {

            try {
                SQLiteDatabase sqLiteDatabase = getSqLiteDbInstance();
                int result;
                ContentValues updateFavoriteValues = new ContentValues();
                updateFavoriteValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);

                String updateFilterColumns = getFavoriteUpdateConditions();

                result = sqLiteDatabase.update(DeviceServiceConstants.TABLE_NAME_FAVORITES,
                        updateFavoriteValues, updateFilterColumns, new String[]
                        {userProfileId, Integer.toString(favUniqueId)});

                if (result > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Data updated Successfully");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DATA_UPDATE_SUCCESS,
                            "Data updated", "Data updated Successfully");
                    updateStatus = true;
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DIDH_NO_DATA_UPD);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_NO_DATA_UPDATED,
                            DIDH_NO_DATA_UPD, DIDH_NO_DATA_UPD);
                }

            } catch (SQLException sqlException) {
                TraceLog.exceptionLog("updateFavoriteData SQLException : ", sqlException);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_UPDATE_FAVORITE_DATA_SQL_EXCEPTION,
                        sqlException.getMessage(),
                        "updateFavoriteData SQLException" + sqlException.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "deviceId is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DIDH_UFD_DEVICE_ID_NULL);
        }


        TraceLog.exitLog();
        return updateStatus;
    }

    /**
     * @brief This method will add the device to
     *        device table and settings table
     * @param deviceData : DeviceData instance.
     */
    public long addDevice(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        long result = 0;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceData.getDeviceId());
            int settingsId = getSettingsIdFromDeviceId(deviceData.getDeviceId());
            //Checking weather the device id already inserted to the db or not
            if (settingsId == DeviceServiceConstants.ARRAY_INDEX_ZERO) {
                database.insert(DeviceServiceConstants.TABLE_NAME_DEVICE,
                        null, contentValues);
            }
            ContentValues contentValuesSettings = new ContentValues();
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceData.getDeviceId());
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_BLUETOOTH_DEVICE_ADDRESS,
                    deviceData.getBluetoothAddress());
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_DEVICE_NAME,
                    deviceData.getDeviceName());
            Map<Integer, Boolean> profileEnableStatus = deviceData.getProfileEnableStatus();
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_CHARGE_ONLY_MODE,
                    deviceData.getChargeOnlyMode() ? DeviceServiceConstants.CONST_ENABLED :
                            DeviceServiceConstants.CONST_DISABLED);
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_ENABLE_PROFILE_STATUS,
                    profileEnableStatus.toString());
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_CUSTOM_AUTO_REPLY_MESSAGE,
                    deviceData.getCustomAutoReplyMessage());
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_DND_AUTO_REPLY_OPTION,
                    deviceData.getAutoReplyOption());
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_DND_AUTO_REPLY_MSG_OPTION_STATUS,
                    deviceData.getAutoReplyMsgOption());
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_DEVICE_IPHONE_STATUS,
                    deviceData.isAppleorNot() ? DeviceServiceConstants.CONST_ENABLED :
                            DeviceServiceConstants.CONST_DISABLED);
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID,
                    deviceData.getConnectionManagerDevId());
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE,
                    deviceData.getConnectionType());
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_USB_SERIAL_NO,
                    deviceData.getUsbSerialNumber());
            // Set the last active time and state for new device to avoid
            // the device order mismatching issue
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME,
                    getActiveStateCount());
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                    DeviceConstants.ConnectionState.DISCONNECTED);
            contentValuesSettings.put(DeviceServiceConstants.COLUMN_DEVICE_TYPE,
                    deviceData.getDeviceType());

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData : " + deviceData);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DMS_DEVICE_INFO_DB_HANDLER_SET_LARGEST_ACTIVE_TIME_DEVICE,
                    deviceData.toString());
            //Checking weather the device id already inserted to the db or not
            if (settingsId == DeviceServiceConstants.ARRAY_INDEX_ZERO) {
                result = database.insert(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                        null, contentValuesSettings);
            } else {
                database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                        contentValuesSettings, DeviceServiceConstants.COLUMN_DEVICE_ID
                                + DeviceServiceConstants.CONST_EQUALS_WHERE,
                        new String[]{deviceData.getDeviceId()});
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("addDevice SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_ADD_DEVICE_SQL_EXCEPTION,
                    sqlException.getMessage(), "addDevice SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method used to get active device default counter value
     * @return long: Contains the active state counter.
     */
    private long getActiveStateCount() {
        TraceLog.entryLog();
        if (mDefaultCounter == DeviceServiceConstants.CONST_LARGEST_ACTIVE_TIME_INVALID) {
            resetDeviceActiveTime();
            mDefaultCounter = getLargestActiveTime();
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDefaultCounter: "
                + mDefaultCounter);

        sLogUtility.info(DeviceManagerServiceLogIds
                        .DMS_DEVICE_INFO_DB_HANDLER_GET_ACTIVE_STATE_COUNT_DEFAULT,
                Long.toString(mDefaultCounter));

        mDefaultCounter++;
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "  Final mDefaultCounter: "
                + mDefaultCounter);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DMS_DEVICE_INFO_DB_HANDLER_GET_ACTIVE_STATE_COUNT_DEFAULT_FINAL,
                Long.toString(mDefaultCounter));
        TraceLog.exitLog();
        return mDefaultCounter;
    }

    /**
     * @brief This method will new global settings to db
     * @param userProfile : String User profile id.
     * @param settingsType : Integer Settings type.
     * @param settingsValue : Integer if it is enabled 1 else 0
     */
    public long addSettings(String userProfile, int settingsType, int settingsValue) {
        TraceLog.entryLog();
        long result = 0;
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_USER_PROFILE, userProfile);
            contentValues.put(DeviceServiceConstants.COLUMN_SETTING_TYPE, settingsType);
            contentValues.put(DeviceServiceConstants.COLUMN_ENABLED, settingsValue);
            SQLiteDatabase database = getSqLiteDbInstance();


            if (getGlobalSettings(userProfile, settingsType)
                    == DeviceServiceConstants.CONST_INSERT_ERROR) {
                result = database.insert(DeviceServiceConstants.TABLE_NAME_GLOBAL_SETTINGS,
                        null, contentValues);
            } else {
                result = database.update(DeviceServiceConstants.TABLE_NAME_GLOBAL_SETTINGS, contentValues,
                        DeviceServiceConstants.COLUMN_SETTING_TYPE
                                + DeviceServiceConstants.CONST_EQUALS + settingsType, null);
            }

        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("addSettings SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_ADD_SETTINGS_SQL_EXCEPTION,
                    sqlException.getMessage(), "addSettings SQLException" + sqlException.getMessage());
        }

        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method get global settings from db
     * @param userProfile : String User profile id.
     * @param settingsType : Integer Settings type.
     * @return int: Global settings value 1 for enabled 0 for disabled.
     */
    public int getGlobalSettings(String userProfile, int settingsType) {
        TraceLog.entryLog();
        int enabled = DeviceServiceConstants.CONST_INSERT_ERROR;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getGlobalSettingsQuery(userProfile, settingsType),
                    null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    while (cursor.moveToNext()) {
                        enabled = cursor.getInt(cursor.getColumnIndex(DeviceServiceConstants.COLUMN_ENABLED));
                    }
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getGlobalSettings SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_GLOBAL_SETTINGS_SQL_EXCEPTION,
                    sqlException.getMessage(), "getGlobalSettings SQLException" + sqlException.getMessage());
        }

        TraceLog.exitLog();
        return enabled;
    }


    /**
     * @brief Method for getting the Favorite List.
     * @param userProfileId : Profile Id of the particular user.
     * @return &lt;ArrayList&gt; : Represents the list of favorite device ids.
     */
    public CopyOnWriteArrayList<String> getFavoriteList(String userProfileId) {
        TraceLog.entryLog();
        CopyOnWriteArrayList<String> favoriteList = new CopyOnWriteArrayList<>();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getFavoriteDeviceListQuery(userProfileId),
                    null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                        cursor.moveToFirst();
                        while (!cursor.isAfterLast()) {
                            favoriteList.add(cursor.getString(cursor
                                    .getColumnIndex(DeviceServiceConstants.COLUMN_DEVICE_ID)));
                            cursor.moveToNext();
                        }
                    }
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "favoriteList size : " + favoriteList.size());
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_LIST_SIZE,
                            favoriteList.size(), "favoriteList size : ");
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
                }
            } catch (SQLException sqlException) {
                TraceLog.exceptionLog("getFavoriteList SQLException : ", sqlException);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_LIST_SQL_EXCEPTION,
                        sqlException.getMessage(), "getFavoriteList SQLException" + sqlException.getMessage());
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getFavoriteList getSqLiteDbInstance SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_FAVORITE_LIST_SQLITE_DB_INSTANCE_SQL_EXCEPTION,
                    sqlException.getMessage(),
                    "getFavoriteList getSqLiteDbInstance SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();

        return favoriteList;
    }

    /** @brief This method will remove the device to
     *         device table and settings table
     * @param deviceId : Device Id of the device
     */
    public void removeDevice(String deviceId) {
        TraceLog.entryLog();
        int settingsId = getSettingsIdFromDeviceId(deviceId);
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            database.delete(DeviceServiceConstants.TABLE_NAME_DEVICE,
                    DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
            database.delete(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
            database.delete(DeviceServiceConstants.TABLE_NAME_SUPPORTED_PROFILES,
                    DeviceServiceConstants.COLUMN_SETTINGS_ID
                            + DeviceServiceConstants.CONST_EQUALS + settingsId, null);
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("removeDevice  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_REMOTE_DEVICE_SQL_EXCEPTION,
                    sqlException.getMessage(), "removeDevice  SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the last active state
     * @param deviceId : Device Id of the device
     * @param state : int - Active state
     * @return int : Number of affected rows
     */
    public int setLastActiveState(String deviceId, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device Id  : "
                + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DEVICE_ID,
                deviceId, "device Id ");
        int noOfAffectedRows = 0;
        if (state == DeviceConstants.ConnectionState.CONNECTED
                || (state == DeviceConstants.ConnectionState.DISCONNECTED
                && getCurrentActiveState(deviceId) == DeviceConstants.ConnectionState.CONNECTED)) {
            try {
                SQLiteDatabase database = getSqLiteDbInstance();
                ContentValues contentValues = new ContentValues();
                contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
                contentValues.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE, state);
                noOfAffectedRows = database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                        contentValues, DeviceServiceConstants.COLUMN_DEVICE_ID
                                + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
                noOfAffectedRows += setLastActiveTime(deviceId, System.currentTimeMillis());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "noOfAffectedRows  : "
                        + noOfAffectedRows);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_AFFECTED_ROW_NUM,
                        noOfAffectedRows, "noOfAffectedRows");
            } catch (SQLException sqlException) {
                TraceLog.exceptionLog("setLastActiveState  SQLException : ",
                        sqlException);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_LAST_ACTIVE_STATE_SQL_EXCEPTION,
                        sqlException.getMessage(), "setLastActiveState  SQLException " + sqlException.getMessage());
            }
        }


        TraceLog.exitLog();
        return noOfAffectedRows;
    }

    /**
     * @brief This method will get the last active state
     * @param deviceId : Device Id of the device
     * @return int : current active state
     */
    public int getCurrentActiveState(String deviceId) {
        TraceLog.entryLog();
        int currentActiveState = 0;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getCurrentActiveStateQuery(deviceId),
                    null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                        cursor.moveToFirst();
                        while (!cursor.isAfterLast()) {
                            currentActiveState = cursor.getInt(cursor
                                    .getColumnIndex(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE));
                            TraceLog.log(DeviceServiceConstants.TAG, "currentActiveState - "
                                    + currentActiveState);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CURRENT_ACTIVE_STATE,
                                    currentActiveState, "currentActiveState");
                            cursor.moveToNext();
                        }
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.DEVICE_INFO_HANDLER_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getCurrentActiveState  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_CURRENT_ACTIVE_STATE_SQL_EXCEPTION,
                    sqlException.getMessage(), "getCurrentActiveState  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return currentActiveState;
    }

    /**
     * @brief This method will set the last active state
     * @param  deviceId : Device Id of the device
     * @param timeStamp : long - timeStamp
     * @return int : Number of affected rows
     */
    public int setLastActiveTime(String deviceId, long timeStamp) {
        TraceLog.entryLog();
        int noOfAffectedRows = 0;
        // Start - counter implementation(instead of time stamp) Please don't remove this code
        long defaultCount = getActiveStateCount();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId : " + deviceId
                + "  Final mDefaultCounter: " + mDefaultCounter + " defaultCount : " + defaultCount);
        sLogUtility.info(DeviceManagerServiceLogIds
                .DMS_DEVICE_INFO_DB_HANDLER_SET_LAST_ACTIVE_TIME_DEFAULT_COUNT,
                Long.toString(defaultCount));
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DMS_DEVICE_INFO_DB_HANDLER_SET_LARGEST_ACTIVE_TIME_DEFAULT_FINAL,
                Long.toString(mDefaultCounter));
        // End - counter implementation(instead of time stamp) Please don't remove this code

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId : " + deviceId
                + "  timeStamp: " + timeStamp);
        sLogUtility.info(DeviceManagerServiceLogIds
                .DMS_DEVICE_INFO_DB_HANDLER_SET_LARGEST_ACTIVE_TIME_DEVICE, deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DMS_DEVICE_INFO_DB_HANDLER_SET_LARGEST_ACTIVE_TIME_STAMP,
                Long.toString(timeStamp));

        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
            contentValues.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME, mDefaultCounter);
            //contentValues.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME, timeStamp);
            noOfAffectedRows = database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    contentValues, DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setLastActiveTime  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_LAST_ACTIVE_TIME_SQL_EXCEPTION,
                    sqlException.getMessage(), "setLastActiveTime  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return noOfAffectedRows;
    }

    /**
     * @brief This method used to reset the device active time.
     */
    private void resetDeviceActiveTime() {
        TraceLog.entryLog();
        int noOfAffectedRows = 0;
        SQLiteDatabase database = getSqLiteDbInstance();
        String query = String.format(QUERY_RESET_ACTIVE_DEVICE_TIME,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "query: " + query);
        Cursor cursor = database.rawQuery(query, null);
        try {
            if (cursor != null && !cursor.isClosed()) {
                while (cursor.moveToNext()) {
                    noOfAffectedRows = cursor.getInt(DeviceServiceConstants.ARRAY_INDEX_ZERO);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Cursor entered noOfAffectedRows: " + noOfAffectedRows);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DMS_DI_DB_HANDLER_RESET_ACTIVE_TIME_AFFECTED_ROWS_ENTER,
                            noOfAffectedRows);
                }
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        DIDH_CURSOR_NULL_EMPTY);
                sLogUtility.warn(DeviceManagerServiceLogIds.DIDH_RDAT_CURSOR_NULL_OR_EMPTY);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.DIDH_RDAT_CURSOR_NULL);
            }
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "noOfAffectedRows: "
                + noOfAffectedRows);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DMS_DEVICE_INFO_DB_HANDLER_RESET_ACTIVE_TIME_AFFECTED_ROWS,
                noOfAffectedRows);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the supported profiles for a device
     * @param deviceId : Device Id of the device
     * @param supportedProfiles : List&lt;Integer&gt; - Supported profiles as a list
     */
    public void setSupportedProfiles(String deviceId, List<Integer> supportedProfiles) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setSupportedProfiles(deviceId, supportedProfiles);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DB_HANDLER_SET_SUPPORTED_PROFILES,
                deviceManagerData);
        mDeviceManagerDbEventHandler.sendMessage(mDeviceManagerDbEventHandler
                .obtainMessage(DeviceServiceConstants.DbHandlerCallbackState.SET_SUPPORTED_PROFILES,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the DND AutoReplyStatus
     * @param deviceId : Device Id of the device
     * @param dndAutoReplyStatus : boolean - DND AutoReplyStatus
     */
    public void setDndAutoReplyStatus(String deviceId, boolean dndAutoReplyStatus) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setDndAutoReplyStatus(deviceId, dndAutoReplyStatus);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DB_HANDLER_SET_DND_AUTO_REPLY_STATUS,
                deviceManagerData);
        mDeviceManagerDbEventHandler.sendMessage(mDeviceManagerDbEventHandler
                .obtainMessage(DeviceServiceConstants.DbHandlerCallbackState.SET_DND_AUTO_REPLY_STATUS,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the DND AutoReplyMsgOption
     * @param deviceId : Device Id of the device
     * @param autoReplyMsgOption : int - DND AutoReplyMsgOption
     */
    public void setDndAutoReplyMsgOption(String deviceId, int autoReplyMsgOption) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setDndAutoReplyMsgOption(deviceId, autoReplyMsgOption);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DB_HANDLER_SET_DND_AUTO_REPLY_MESSAGE_OPTION,
                deviceManagerData);
        mDeviceManagerDbEventHandler.sendMessage(mDeviceManagerDbEventHandler
                .obtainMessage(DeviceServiceConstants.DbHandlerCallbackState.SET_DND_AUTO_REPLY_MESSAGE_OPTION,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the DND CustomAutoReplyMessage
     * @param deviceId : Device Id of the device
     * @param customAutoReplyMessage : String - DND CustomAutoReplyMessage
     */
    public void setDndCustomAutoReplyMessage(String deviceId, String customAutoReplyMessage) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setDndCustomAutoReplyMessage(deviceId, customAutoReplyMessage);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DB_HANDLER_SET_DND_CUSTOM_AUTO_REPLY_MESSAGE,
                deviceManagerData);
        mDeviceManagerDbEventHandler.sendMessage(mDeviceManagerDbEventHandler
                .obtainMessage(DeviceServiceConstants.DbHandlerCallbackState.SET_DND_CUSTOM_AUTO_REPLY_MESSAGE,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the DND autoReplyOption
     * @param deviceId : Device Id of the device
     * @param autoReplyOption : int - DND autoReplyOption
     */
    public void setDndAutoReplyOption(String deviceId, int autoReplyOption) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setDndAutoReplyOption(deviceId, autoReplyOption);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DB_HANDLER_SET_DND_AUTO_REPLY_OPTION,
                deviceManagerData);
        mDeviceManagerDbEventHandler.sendMessage(mDeviceManagerDbEventHandler
                .obtainMessage(DeviceServiceConstants.DbHandlerCallbackState.SET_DND_AUTO_REPLY_OPTION,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set charge only mode
     * @param deviceId : Device Id of the device
     * @param chargeOnlyMode : boolean - true if charge only mode is on
     *                       false - if charge only mode is off
     */
    public void setChargeOnlyMode(String deviceId, boolean chargeOnlyMode) {
        TraceLog.entryLog();
        int chargeOnlyModeInt = (chargeOnlyMode) ? DeviceServiceConstants.INDEX_ONE
                : DeviceServiceConstants.DEFAULT_INDEX_ZERO;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
            contentValues.put(DeviceServiceConstants.COLUMN_CHARGE_ONLY_MODE, chargeOnlyModeInt);
            database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    contentValues, DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setChargeOnlyMode  SQLException : ",
                    sqlException);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method will enable /disable the phone
     * @param deviceId : Device Id of the device
     * @param profileEnableStatus : Map of profile enable status
     */
    public void setProfileEnableStatus(String deviceId,
                                       HashMap<Integer, Boolean> profileEnableStatus) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setProfileEnableStatus(deviceId, profileEnableStatus);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DB_HANDLER_SET_PROFILE_ENABLE_STATUS,
                deviceManagerData);
        mDeviceManagerDbEventHandler.sendMessage(mDeviceManagerDbEventHandler
                .obtainMessage(DeviceServiceConstants.DbHandlerCallbackState.SET_PROFILE_ENABLE_STATUS,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set connection manager device id.
     * @param deviceId : Device address.
     * @param connectionManagerDevId : connection manager device id.
     */
    public void setConnectionManagerDevId(String deviceId, int connectionManagerDevId) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setConnectionManagerDevId(deviceId, connectionManagerDevId);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData
                .DB_HANDLER_SET_CONNECTION_MANAGER_DEVICE_ID, deviceManagerData);
        mDeviceManagerDbEventHandler.sendMessage(mDeviceManagerDbEventHandler
                .obtainMessage(DeviceServiceConstants.DbHandlerCallbackState
                        .SET_CONNECTION_MANAGER_DEVICE_ID, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the database handler.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyDbHandler(int type, HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            sLogUtility.info(
                    DeviceManagerServiceLogIds.DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_NOTIFY_TYPE, type);
            DeviceManagerData deviceManagerData;
            switch (type) {
                case DeviceServiceConstants.DbHandlerCallbackState.SET_SUPPORTED_PROFILES:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.DB_HANDLER_SET_SUPPORTED_PROFILES);
                    handleSetSupportedProfiles(deviceManagerData.getDeviceId(),
                            deviceManagerData.getSupportedProfiles());
                    break;

                case DeviceServiceConstants.DbHandlerCallbackState.SET_DND_AUTO_REPLY_STATUS:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .DB_HANDLER_SET_DND_AUTO_REPLY_STATUS);
                    handleSetDndAutoReplyStatus(deviceManagerData.getDeviceId(),
                            deviceManagerData.getDndAutoReplyStatus());
                    break;

                case DeviceServiceConstants.DbHandlerCallbackState.SET_DND_AUTO_REPLY_MESSAGE_OPTION:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .DB_HANDLER_SET_DND_AUTO_REPLY_MESSAGE_OPTION);
                    handleSetDndAutoReplyMsgOption(deviceManagerData.getDeviceId(),
                            deviceManagerData.getDndAutoReplyMessageOption());
                    break;

                case DeviceServiceConstants.DbHandlerCallbackState.SET_DND_CUSTOM_AUTO_REPLY_MESSAGE:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .DB_HANDLER_SET_DND_CUSTOM_AUTO_REPLY_MESSAGE);
                    handleSetDndCustomAutoReplyMessage(deviceManagerData.getDeviceId(),
                            deviceManagerData.getDndCustomAutoReplyMessage());
                    break;

                case DeviceServiceConstants.DbHandlerCallbackState.SET_DND_AUTO_REPLY_OPTION:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .DB_HANDLER_SET_DND_AUTO_REPLY_OPTION);
                    handleSetDndAutoReplyOption(deviceManagerData.getDeviceId(),
                            deviceManagerData.getDndAutoReplyOption());
                    break;

                case DeviceServiceConstants.DbHandlerCallbackState.SET_PROFILE_ENABLE_STATUS:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .DB_HANDLER_SET_PROFILE_ENABLE_STATUS);
                    handleSetProfileEnableStatus(deviceManagerData.getDeviceId(),
                            deviceManagerData.getProfileEnableStatus());
                    break;

                case DeviceServiceConstants.DbHandlerCallbackState.SET_CONNECTION_MANAGER_DEVICE_ID:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .DB_HANDLER_SET_CONNECTION_MANAGER_DEVICE_ID);
                    handleSetConnectionManagerDevId(deviceManagerData.getDeviceId(),
                            deviceManagerData.getConnectionManagerDevId());
                    break;

                default:
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_NOTIFY_INVALID_TYPE,
                            type, "Invalid type : " + type);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            "Invalid type : " + type);
                    break;
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "hashMap value is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.DIDH_NDH_HASHMAP_VALUE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the supported profiles for a device
     * @param deviceId : Device Id of the device
     * @param supportedProfiles : List&lt;Integer&gt; - Supported profiles as a list
     */
    public void handleSetSupportedProfiles(String deviceId, List<Integer> supportedProfiles) {
        TraceLog.entryLog();

        int settingsId = getSettingsIdFromDeviceId(deviceId);
        removeSupportedProfiles(deviceId);
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            for (Integer profile : supportedProfiles) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(DeviceServiceConstants.COLUMN_SETTINGS_ID, settingsId);
                contentValues.put(DeviceServiceConstants.COLUMN_PROFILE, profile);
                database.insert(DeviceServiceConstants.TABLE_NAME_SUPPORTED_PROFILES,
                        null, contentValues);
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setSupportedProfiles  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_SUPPORT_PROFILE_SQL_EXCEPTION,
                    sqlException.getMessage(), "setSupportedProfiles  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the DND AutoReplyStatus
     * @param deviceId : Device Id of the device
     * @param dndAutoReplyStatus : boolean - DND AutoReplyStatus
     */
    public void handleSetDndAutoReplyStatus(String deviceId, boolean dndAutoReplyStatus) {
        TraceLog.entryLog();
        int dndStatusInt = (dndAutoReplyStatus) ? DeviceServiceConstants.CONST_ENABLED
                : DeviceServiceConstants.CONST_DISABLED;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
            contentValues.put(DeviceServiceConstants.COLUMN_DND_AUTO_REPLY_STATUS, dndStatusInt);
            database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    contentValues, DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setDndAutoReplyStatus  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_DND_AUTO_PLAY_STATUS_SQL_EXCEPTION,
                    sqlException.getMessage(), "setDndAutoReplyStatus  SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the DND AutoReplyMsgOption
     * @param deviceId : Device Id of the device
     * @param autoReplyMsgOption : int - DND AutoReplyMsgOption
     */
    public void handleSetDndAutoReplyMsgOption(String deviceId, int autoReplyMsgOption) {
        TraceLog.entryLog();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
            contentValues.put(DeviceServiceConstants.COLUMN_DND_AUTO_REPLY_MSG_OPTION_STATUS,
                    autoReplyMsgOption);
            database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    contentValues, DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setDndAutoReplyMsgOption  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_DND_AUTO_PLAY_MSG_OPTION_SQL_EXCEPTION,
                    sqlException.getMessage(), "setDndAutoReplyMsgOption  SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the DND CustomAutoReplyMessage
     * @param deviceId : Device Id of the device
     * @param customAutoReplyMessage : String - DND CustomAutoReplyMessage
     */
    public void handleSetDndCustomAutoReplyMessage(String deviceId, String customAutoReplyMessage) {
        TraceLog.entryLog();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
            contentValues.put(DeviceServiceConstants.COLUMN_CUSTOM_AUTO_REPLY_MESSAGE,
                    customAutoReplyMessage);
            database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    contentValues, DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setDndCustomAutoReplyMessage  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_DND_CUSTOMER_AUTO_REPLAY_MSG_SQL_EXCEPTION,
                    sqlException.getMessage(),
                    "setDndCustomAutoReplyMessage  SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the DND autoReplyOption
     * @param deviceId : Device Id of the device
     * @param autoReplyOption : int - DND autoReplyOption
     */
    public void handleSetDndAutoReplyOption(String deviceId, int autoReplyOption) {
        TraceLog.entryLog();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
            contentValues.put(DeviceServiceConstants.COLUMN_DND_AUTO_REPLY_OPTION, autoReplyOption);
            database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    contentValues, DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setDndAutoReplyOption  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_DND_AUTO_REPLAY_OPTION_SQL_EXCEPTION,
                    sqlException.getMessage(), "setDndAutoReplyOption  SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will enable /disable the phone
     * @param deviceId : Device Id of the device
     * @param profileEnableStatus : Map of profile enable status
     */
    public void handleSetProfileEnableStatus(String deviceId,
                                             HashMap<Integer, Boolean> profileEnableStatus) {
        TraceLog.entryLog();
        String enablePhoneStatusString = profileEnableStatus.toString();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_ENABLE_PROFILE_STATUS,
                    enablePhoneStatusString);
            database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    contentValues, DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setProfileEnableStatus  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_PROFILE_ENABLE_STATUS_SQL_EXCEPTION,
                    sqlException.getMessage(), "setProfileEnableStatus  SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will return profile enable status map
     * @param deviceId : Device Id of the device
     * @return Map&lt;Integer, Boolean&gt; : profile enable status map
     */
    public Map<Integer, Boolean> getProfileEnableStatus(String deviceId) {

        TraceLog.entryLog();

        Map<Integer, Boolean> profileEnableStatus = new HashMap<>();

        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getProfileEnableStatusQuery(deviceId),
                    null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                        cursor.moveToFirst();
                        while (!cursor.isAfterLast()) {
                            String profileStatus = cursor.getString(cursor
                                    .getColumnIndex(DeviceServiceConstants.COLUMN_ENABLE_PROFILE_STATUS));
                            if (profileStatus != null) {
                                profileEnableStatus = getMapFromString(profileStatus);
                                TraceLog.log(DeviceServiceConstants.TAG, "profileEnableStatus - "
                                        + profileStatus);
                                cursor.moveToNext();
                            } else {
                                TraceLog.log(Log.WARN, "Db enable profile null",
                                         "error reading enable profile coloumn");
                            }
                        }
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_GET_PROFILE_ENABLE_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_GET_PROFILE_ENABLE_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getProfileEnableStatus  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_PROFILE_ENABLE_STATUS_SQL_EXCEPTION,
                    sqlException.getMessage(), "getProfileEnableStatus  SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return profileEnableStatus;

    }

    /**
     * @brief Method to set connection manager device id.
     * @param deviceId : Device address.
     * @param connectionManagerDevId : connection manager device id.
     */
    public void handleSetConnectionManagerDevId(String deviceId, int connectionManagerDevId) {
        TraceLog.entryLog();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
            contentValues.put(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID, connectionManagerDevId);
            database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    contentValues, DeviceServiceConstants.COLUMN_DEVICE_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setOperatorName  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_OPERATOR_NAME_SQL_EXCEPTION,
                    sqlException.getMessage(), "setOperatorName" + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will set the connected profiles for a device
     * @param deviceId : Device Id of the device
     * @param connectedProfile : connected Profile type
     */
    public void setConnectedProfile(String deviceId, int connectedProfile) {
        TraceLog.entryLog();
        int settingsId = getSettingsIdFromDeviceId(deviceId);
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_SETTINGS_ID, settingsId);
            contentValues.put(DeviceServiceConstants.COLUMN_PROFILE, connectedProfile);
            if (!getConnectedProfiles(deviceId).contains(connectedProfile)) {
                database.insert(DeviceServiceConstants.TABLE_NAME_CONNECTED_PROFILES,
                        null, contentValues);
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setSupportedProfiles  SQLException : ",
                    sqlException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will remove the supported profiles for a device
     * @param deviceId : Device Id of the device
     */
    public void removeSupportedProfiles(String deviceId) {
        TraceLog.entryLog();
        int settingsId = getSettingsIdFromDeviceId(deviceId);
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            database.delete(DeviceServiceConstants.TABLE_NAME_SUPPORTED_PROFILES,
                    DeviceServiceConstants.COLUMN_SETTINGS_ID
                            + DeviceServiceConstants.CONST_EQUALS + settingsId, null);
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("removeSupportedProfiles  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_REMOVE_SUPPORT_PROFILE_SQL_EXCEPTION,
                    sqlException.getMessage(), "removeSupportedProfiles  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will remove the connected profiles for a device
     * @param deviceId : Device Id of the device
     * @param profile : Profile type
     */
    public void removeConnectedProfiles(String deviceId, int profile) {
        TraceLog.entryLog();
        int settingsId = getSettingsIdFromDeviceId(deviceId);
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            database.delete(DeviceServiceConstants.TABLE_NAME_CONNECTED_PROFILES,
                    DeviceServiceConstants.COLUMN_SETTINGS_ID
                            + DeviceServiceConstants.CONST_EQUALS + settingsId + " AND "
                            + DeviceServiceConstants.COLUMN_PROFILE + DeviceServiceConstants.CONST_EQUALS
                            + profile, null);
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("removeSupportedProfiles  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_REMOVE_CONNECTED_PROFILE_SQL_EXCEPTION,
                    sqlException.getMessage(), "removeConnectedProfiles  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will get the supported profiles
     * @param deviceId : Device Id of the device
     * @return List&lt;Integer&gt; :  Supported profiles as a list
     */
    public List<Integer> getSupportedProfiles(String deviceId) {
        TraceLog.entryLog();
        int settingsId = getSettingsIdFromDeviceId(deviceId);
        List<Integer> supportedProfiles = new ArrayList<>();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getSupportedProfilesQuery()
                    + settingsId, null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    while (cursor.moveToNext()) {
                        supportedProfiles.add(cursor
                                .getInt(cursor.getColumnIndex(DeviceServiceConstants.COLUMN_PROFILE)));
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_GET_SUPPORT_PROFILES_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_GET_SUPPORT_PROFILES_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getSupportedProfiles  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_SUPPORT_PROFILE_SQL_EXCEPTION,
                    sqlException.getMessage(), "getSupportedProfiles  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return supportedProfiles;
    }

    /**
     * @brief This method will get the connected profiles
     * @param deviceId : Device Id of the device
     * @return List&lt;Integer&gt; :  Supported profiles as a list
     */
    public List<Integer> getConnectedProfiles(String deviceId) {
        TraceLog.entryLog();
        int settingsId = getSettingsIdFromDeviceId(deviceId);
        List<Integer> connectedProfiles = new ArrayList<>();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getConnectedProfilesQuery()
                    + settingsId, null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                        while (cursor.moveToNext()) {
                            connectedProfiles.add(cursor
                                    .getInt(cursor.getColumnIndex(DeviceServiceConstants.COLUMN_PROFILE)));
                        }
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_CONN_PROFILES_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_CONN_PROFILES_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getSupportedProfiles  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_CONNECTED_PROFILE_SQL_EXCEPTION,
                    sqlException.getMessage(), "getConnectedProfiles  SQLException "
                            + sqlException.getMessage());
        }

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "connectedProfiles: " + connectedProfiles);
        sLogUtility.info(DeviceManagerServiceLogIds
                .DMS_DI_DB_HANDLER_GET_CONNECTED_PROFILES, connectedProfiles.toString());
        TraceLog.exitLog();
        return connectedProfiles;
    }

    /**
     * @brief This method will fetch the settings id from device id
     * @param deviceId : Device Id of the device
     * @return int : settings id as integer
     */
    private int getSettingsIdFromDeviceId(String deviceId) {
        TraceLog.entryLog();
        int settingsId = 0;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getSettingsIdFromDeviceIdQuery(deviceId),
                    null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                        cursor.moveToFirst();
                        while (!cursor.isAfterLast()) {
                            settingsId = cursor.getInt(cursor
                                    .getColumnIndex(DeviceServiceConstants.COLUMN_SETTINGS_ID));
                            TraceLog.log(DeviceServiceConstants.TAG, "settingsId - " + settingsId);
                            cursor.moveToNext();
                        }
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_GET_SETTINGS_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_GET_SETTINGS_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getSettingsIdFromDeviceId  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_GLOBAL_SETTINGS_ID_FROM_DEVICE_ID_SQL_EXCEPTION,
                    sqlException.getMessage(), "getSettingsIdFromDeviceId  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return settingsId;
    }

    /**
     * @brief This method will fetch the favorite index from device id
     * @param deviceId : Device Id of the device
     * @param userProfileId : particular user profile id.
     * @return int : favorite index as integer
     */
    public boolean checkDeviceInFavorite(String deviceId, String userProfileId) {
        TraceLog.entryLog();
        boolean status = false;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(
                    checkUniqueIdFavoriteDbQuery(deviceId, userProfileId), null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                        status = true;
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "device not available ");
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DEVICE_NOT_AVAILABLE,
                                "device unavailable", "device not available ");
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_CHECK_FAV_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_CHECK_FAV_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("checkDeviceInFavorite  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CHECK_DEVICE_IN_FAVORITE_SQL_EXCEPTION,
                    sqlException.getMessage(), "checkDeviceInFavorite  SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method will fetch the all deviceSettings stored in the DB
     * @return ArrayList&lt;DeviceData&gt; : ArrayList for DeviceData
     */
    public ArrayList<DeviceData> getAllDeviceSettings() {
        resetLastActiveState();
        ArrayList<DeviceData> allDeviceList = new ArrayList<>();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getAllDeviceSettingsQuery(), null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    while (cursor.moveToNext()) {
                        DeviceData deviceData = new DeviceData();
                        String deviceId = cursor
                                .getString(cursor.getColumnIndex(DeviceServiceConstants.COLUMN_DEVICE_ID));
                        deviceData.setDeviceId(deviceId);
                        String bluetoothDeviceAddress = cursor
                                .getString(cursor.getColumnIndex(
                                        DeviceServiceConstants.COLUMN_BLUETOOTH_DEVICE_ADDRESS));
                        deviceData.setBluetoothAddress(bluetoothDeviceAddress);
                        String profileStatus = cursor
                                .getString(cursor.getColumnIndex(DeviceServiceConstants
                                        .COLUMN_ENABLE_PROFILE_STATUS));
                        if (profileStatus != null) {
                            Map<Integer, Boolean> profileEnableStatus = getMapFromString(profileStatus);

                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_HFP,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_HFP));
                            TraceLog.log("setProfileEnableStatus - HFP - "
                                    + profileEnableStatus.get(DeviceConstants.PROFILE_HFP));
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_PROFILE_ENABLE_STATUS_HFP,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_HFP),
                                    "setProfileEnableStatus - HFP - ");

                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_PBAP,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_PBAP));

                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_MAP,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_MAP));

                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_ANDROID_AUTO,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_ANDROID_AUTO));

                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_CAR_PLAY,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_CAR_PLAY));

                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_CAR_LIFE,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_CAR_LIFE));

                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_A2DP,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_A2DP));
                            TraceLog.log("setProfileEnableStatus - A2DP - "
                                    + profileEnableStatus.get(DeviceConstants.PROFILE_A2DP));
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_SET_PROFILE_ENABLE_STATUS_A2DP,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_A2DP),
                                    "setProfileEnableStatus - A2DP - ");

                            deviceData.setProfileEnableStatus(DeviceConstants.PROFILE_AVRCP,
                                    profileEnableStatus.get(DeviceConstants.PROFILE_AVRCP));
                        }

                        deviceData.setDndStatus(false);
                        deviceData.setDeviceName(cursor
                                .getString(cursor.getColumnIndex(DeviceServiceConstants.COLUMN_DEVICE_NAME)));
                        int chargeOnlyMode = cursor
                                .getInt(cursor.getColumnIndex(
                                        DeviceServiceConstants.COLUMN_CHARGE_ONLY_MODE));
                        deviceData.setChargeOnlyMode(chargeOnlyMode == DeviceServiceConstants.CONST_ENABLED);
                        int iphoneStatus = cursor.getInt(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_DEVICE_IPHONE_STATUS));
                        sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_CHECK_IPHONE_STATUS_DB, iphoneStatus);
                        TraceLog.qLog(Log.WARN, "IphoneStatus", "IphoneStatus from devicesetting table" + iphoneStatus);
                        if (iphoneStatus == DeviceServiceConstants.CONST_ENABLED) {
                            deviceData.setAppleorNot(true);
                        } else {
                            deviceData.setAppleorNot(false);
                        }
                        int dndAutoReplyAtatus = cursor
                                .getInt(cursor.getColumnIndex(DeviceServiceConstants
                                        .COLUMN_DND_AUTO_REPLY_STATUS));
                        deviceData.setAutoReplyStatus(dndAutoReplyAtatus
                                == DeviceServiceConstants.CONST_ENABLED);
                        deviceData.setAutoReplyMsgOption(cursor
                                .getInt(cursor.getColumnIndex(DeviceServiceConstants
                                        .COLUMN_DND_AUTO_REPLY_MSG_OPTION_STATUS)));
                        deviceData.setAutoReplyOption(cursor.getInt(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_DND_AUTO_REPLY_OPTION)));
                        deviceData.setCustomAutoReplyMessage(cursor
                                .getString(cursor.getColumnIndex(DeviceServiceConstants
                                        .COLUMN_CUSTOM_AUTO_REPLY_MESSAGE)));

                        deviceData.setUsbSerialNumber(cursor
                                .getString(cursor.getColumnIndex(DeviceServiceConstants.COLUMN_USB_SERIAL_NO)));
                        deviceData.setConnectionManagerDevId(cursor.getInt(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID)));
                        deviceData.setProjectionCapabilities(cursor.getString(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_PROJECTION_CAPABILITIES)));
                        deviceData.setConnectionType(cursor.getInt(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE)));
                        deviceData.setSupportingProfiles(getSupportedProfiles(deviceId));
                        deviceData.setConnectedProfiles(getConnectedProfiles(deviceId));
                        //FRCR-1424,CACDF-147398:Temp device not updated while deleting a permanent device
                        deviceData.setDeviceType(cursor.getInt(cursor.getColumnIndex(
                                DeviceServiceConstants.COLUMN_DEVICE_TYPE)));
                        allDeviceList.add(deviceData);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_GET_DEVICE_LIST_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_GET_DEVICE_LIST_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getAllDeviceSettings  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_ALL_DEVICE_SETTINGS_SQL_EXCEPTION,
                    sqlException.getMessage(), "getAllDeviceSettings  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return allDeviceList;
    }

    /**
     * @brief This method will check a specific device id is in device table.
     * @param deviceId : The deviceId to be passed.
     * @return boolean : true or false.
     */
    public boolean checkDeviceIdInDb(String deviceId) {
        boolean status = false;
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CHECK_DEVICEID_IN_DB_DEVICEID, deviceId);
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(checkDeviceIdInDbQuery(deviceId), null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.ARRAY_INDEX_ZERO) {
                        status = true;
                    } else {
                        TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, "cursor.getCount() less than zero");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEVICE_INFO_HANDLER_CHECK_DEVICE_IN_DB_COUNT_LESS);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_CHECK_DEVICE_IN_DB_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_CHECK_DEVICE_IN_DB_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("checkDeviceIdInDb  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CHECK_DEVICE_ID_IN_DB_SQL_EXCEPTION,
                    sqlException.getMessage(), DIDH_CDIID_SQL_EXE + sqlException.getMessage());
        }
        return status;
    }

    /**
     * @brief This method will check a specific connectionManagerDevId is in device settings table.
     * @param connectionManagerDevId : The connectionManagerDevId to be passed.
     * @return boolean : true or false.
     */
    public boolean checkConnectionManagerIdInDb(int connectionManagerDevId) {
        boolean status = false;
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_CHECK_CONNECTION_MANAGER_ID_IN_DB_DEVICEID, connectionManagerDevId);
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(checkConnectionIdInDbQuery(connectionManagerDevId), null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.ARRAY_INDEX_ZERO) {
                        status = true;
                    } else {
                        TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, "cursor.getCount() less than zero");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .DEVICE_INFO_HANDLER_CHECK_CONNECTION_MANAGER_ID_IN_DB_COUNT_LESS);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_CHECK_CONNECTION_MANAGER_ID_IN_DB_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_CHECK_CONNECTION_MANAGER_ID_IN_DB_CURSOR_IS_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("checkConnectionManagerIdInDb  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CHECK_CONNECTION_MANAGER_ID_ID_IN_DB_SQL_EXCEPTION,
                    sqlException.getMessage(), DIDH_CDIID_SQL_EXE + sqlException.getMessage());
        }
        return status;
    }

    /**
     * @brief This method will return all the device from devices table.
     * @return List&lt;String&gt; : list of bluetooth addresses
     */
    public List<String> getAllDeviceListInDb() {
        List<String> deviceList = new ArrayList<>();
        Cursor cursor = null;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            cursor = database.rawQuery(getAllDevices(), null);
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    deviceList.add(cursor
                            .getString(cursor.getColumnIndex(DeviceServiceConstants
                                    .COLUMN_DEVICE_ID)));
                }
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.DIDH_GADLID_CURSOR_NULL);
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("checkDeviceIdInDb  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CHECK_DEVICE_ID_IN_DB_SQL_EXCEPTION,
                    sqlException.getMessage(), DIDH_CDIID_SQL_EXE + sqlException.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return deviceList;
    }

    /**
     * @brief This method will check a specific device id is in device table.
     * @param deviceId : The deviceId to be passed.
     * @param userProfile : The user profile to be passed.
     * @return boolean : true or false.
     */
    public boolean checkDeviceFavoriteInDb(String deviceId, String userProfile) {
        boolean status = false;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(checkDeviceFavoriteInDbQuery(deviceId, userProfile),
                    null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.ARRAY_INDEX_ZERO) {
                        status = true;
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_DEVICE_FAV_IN_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_DEVICE_FAV_IN_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("checkDeviceFavoriteInDb  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_CHECK_FAVORITE_IN_DB_SQL_EXCEPTION,
                    sqlException.getMessage(), "checkDeviceFavoriteInDb  SQLException " + sqlException.getMessage());
        }
        return status;
    }


    /**
     * @brief This method will reset last active to disconnected
     */
    private void resetLastActiveState() {
        TraceLog.entryLog();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                    DeviceConstants.ConnectionState.DISCONNECTED);
            int noOfAffectedRows = database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS,
                    contentValues, null, null);
            TraceLog.log(DeviceServiceConstants.TAG, "Updated rows count - " + noOfAffectedRows);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_AFFECTED_ROW_NUM_UPDATED,
                    noOfAffectedRows, "Updated rows count");
            // Remove all entries from connected profile table(after ignition and cold boot)
            resetConnectedProfiles();
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("resetLastActiveState  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_RESET_LAST_ACTIVE_STATE_SQL_EXCEPTION,
                    sqlException.getMessage(), "resetLastActiveState  SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will reset all connected profiles entries from connectedProfile table
     */
    private void resetConnectedProfiles() {
        TraceLog.entryLog();
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            int noOfAffectedRows = database.delete(
                    DeviceServiceConstants.TABLE_NAME_CONNECTED_PROFILES,
                    null, null);
            TraceLog.log(DeviceServiceConstants.TAG, "Updated rows count - "
                    + noOfAffectedRows);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DI_DB_HANDLER_AFFECTED_ROW_NUM_RESET_CONNECTED_PROFILES,
                    noOfAffectedRows, "Updated rows count");
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("resetConnectedProfiles  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_RESET_CONN_PROF_SQL_EXCEPTION,
                    sqlException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will fetch the favorite index from device id
     * @param  deviceId : Device Id of the device
     * @return int : favorite index as integer
     */
    public int getUniqueIdFromFavorite(String deviceId, String userProfileId) {
        TraceLog.entryLog();
        int uniqueId = 0;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(checkUniqueIdFavoriteDbQuery(deviceId, userProfileId),
                    null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                        cursor.moveToFirst();
                        while (!cursor.isAfterLast()) {
                            uniqueId = cursor.getInt(cursor
                                    .getColumnIndex(DeviceServiceConstants.COLUMN_UNIQUE_ID));
                            TraceLog.log(DeviceServiceConstants.TAG, "uniqueId - " + uniqueId);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_UNIQUE_ID_FROM_FAVORITE,
                                    uniqueId, "uniqueId");
                            cursor.moveToNext();
                        }
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_UNIQUE_ID_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_UNIQUE_ID_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getUniqueIdFromFavorite  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_UNIQUE_ID_FROM_FAVORITE_SQL_EXCEPTION,
                    sqlException.getMessage(), "getUniqueIdFromFavorite  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return uniqueId;
    }

    /**
     * @brief This method will fetch the device id from USB serial number
     * @param usbSerialNumber : USB serial number.
     * @return String : Device Id.
     */
    public String getDeviceIdFromUsbSerialNumber(String usbSerialNumber) {
        TraceLog.entryLog();
        String deviceId = DeviceServiceConstants.STRING_EMPTY;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getDeviceIdFromUsbSerialNumberQuery(usbSerialNumber),
                    null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    if (cursor.getCount() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
                        cursor.moveToFirst();
                        while (!cursor.isAfterLast()) {
                            deviceId = cursor.getString(cursor
                                    .getColumnIndex(DeviceServiceConstants.COLUMN_DEVICE_ID));
                            TraceLog.log(DeviceServiceConstants.TAG, "deviceId - " + deviceId);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_DEVICE_FROM_USB_SERIAL_NUMBER,
                                    deviceId, "getDeviceIdFromUsbSerialNumber");
                            cursor.moveToNext();
                        }
                    }
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_USB_SERIAL_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_USB_SERIAL_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getDeviceIdFromUsbSerialNumber  SQLException : ",
                    sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_DEVICE_FROM_USB_SERIAL_NUMBER_SQL_EXCEPTION,
                    sqlException.getMessage(),
                    "getDeviceIdFromUsbSerialNumber  SQLException " + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief This method will new Disconnection count to db
     * @param  ignitionId : Integer Ignition ID
     * @param  count :  Integer disconnection count
     * @return result: long updated result success or fail
     */
    public long addDisconnectionCount(int ignitionId, int count) {
        TraceLog.entryLog();
        long result = 0;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_IGNITION_ID, ignitionId);
            contentValues.put(DeviceServiceConstants.COLUMN_PHONE_COUNTER, count);
            result = database.insert(DeviceServiceConstants.TABLE_NAME_DISCONNECTION_COUNTER,
                    null, contentValues);
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("addDisconnectionCount SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_ADD_DISCONNECTION_COUNT_SQL_EXCEPTION,
                    sqlException.getMessage(), "addDisconnectionCount  SQLException " + sqlException.getMessage());
        }

        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method will update Disconnection count to db
     * @param  count : Integer disconnection count
     * @return result: long updated result success or fail
     */
    public long updateDisconnectionCount(int ignitionId, int count) {
        TraceLog.entryLog();
        long result = 0;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_PHONE_COUNTER, count);
            result = database.update(DeviceServiceConstants.TABLE_NAME_DISCONNECTION_COUNTER,
                    contentValues, DeviceServiceConstants.COLUMN_IGNITION_ID
                            + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{String.valueOf(ignitionId)});
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("updateDisconnectionCount SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_UPDATE_DISCONNECTION_COUNT_SQL_EXCEPTION,
                    sqlException.getMessage(), "updateDisconnectionCount  SQLException " + sqlException.getMessage());
        }

        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Creates Query for Max IgnitionId from the db
     * @return String : return Max IgnitionId
     */
    public int getMaxIgnitionId() {
        int maxId = DeviceConstants.DEFAULT_INITIALIZE_VALUE;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();

            String query =
                    String.format(QUERY_GET_MAX_ID_FROM_DISCONNECTION_COUNTER,
                            DeviceServiceConstants.COLUMN_IGNITION_ID,
                            DeviceServiceConstants.TABLE_NAME_DISCONNECTION_COUNTER);
            Cursor cursor = database.rawQuery(query, null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    while (cursor.moveToNext()) {
                        maxId = cursor.getInt(DeviceServiceConstants.ARRAY_INDEX_ZERO);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_MAX_IGNITION_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_MAX_IGNITION_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getDisconnectionCountFromDbSQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_MAX_IGNITION_ID_FROM_DB_SQL_EXCEPTION,
                    sqlException.getMessage(), "getMaxIgnitionId SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return maxId;
    }

    /**
     * @brief Creates Query for disconnection count from the db
     * @return int[] : return Disconnection Count of last 4
     */
    public int[] getDisconnectionCountFromDb() {
        TraceLog.entryLog();
        int[] countArray = new int[DeviceServiceConstants.ROW_LIMIT_TABLE];
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            int idx = DeviceConstants.DEFAULT_INITIALIZE_VALUE;
            String query = String.format(QUERY_GET_DISCONNECTION_COUNT,
                    DeviceServiceConstants.COLUMN_PHONE_COUNTER,
                    DeviceServiceConstants.TABLE_NAME_DISCONNECTION_COUNTER,
                    DeviceServiceConstants.COLUMN_IGNITION_ID,
                    DeviceServiceConstants.ROW_LIMIT_TABLE);
            // CACDF-7494 read  value from DB
            Cursor cursor = database.rawQuery(query, null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    while (cursor.moveToNext()) {
                        countArray[idx] = cursor.getInt(cursor
                                .getColumnIndex(DeviceServiceConstants.COLUMN_PHONE_COUNTER));
                        idx++;
                    }
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "countArray : "
                            + Arrays.toString(countArray));

                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_DEVICE_INFO_GET_TOTAL_NUM_DISCONNECTIONS_ARRAY,
                            Arrays.toString(countArray));
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_DISCONN_COUNT_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_DISCONN_COUNT_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getDisconnectionCountFromDb SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_DISCONNECTION_COUNT_FROM_DB_SQL_EXCEPTION,
                    sqlException.getMessage(), "getDisconnectionCountFromDbSQLException" + sqlException.getMessage());
        }
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_DISCONNECTION_COOUNT_FROM_DB_COUNT_ARRAY,
                Arrays.toString(countArray), "countArray" + Arrays.toString(countArray));
        TraceLog.exitLog();

        return countArray;
    }

    /**
     * @brief This method will new and update the last pairing status to db
     * @param deviceId : String the device id
     * @param  pairingStatus :  Integer last pairing status
     * @return long: updated result success or fail
     */
    public long addLastPairingStatus(String deviceId, int pairingStatus) {
        TraceLog.entryLog();
        long result = DeviceConstants.DEFAULT_INITIALIZE_VALUE;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            ContentValues contentValues = new ContentValues();
            contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_ID, deviceId);
            contentValues.put(DeviceServiceConstants.COLUMN_PAIRING_STATUS, pairingStatus);
            if (getLastPairingStatus() == DeviceServiceConstants.CONST_INSERT_ERROR) {
                result = database.insert(DeviceServiceConstants.TABLE_NAME_LAST_PAIRING_STATUS,
                        null, contentValues);
            } else {
                result = database.update(DeviceServiceConstants.TABLE_NAME_LAST_PAIRING_STATUS,
                        contentValues, null, null);
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("addDisconnectionCount SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_ADD_DISCONNECTION_COUNT_LAST_PAIRED_SQL_EXCEPTION,
                    sqlException.getMessage(),
                    "last paired addDisconnectionCount SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method used to get pairing status from db
     * @return int: Pairing status value
     */
    public int getLastPairingStatus() {
        TraceLog.entryLog();
        int enabled = DeviceServiceConstants.CONST_INSERT_ERROR;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getLastPairingStatusQuery(), null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    while (cursor.moveToNext()) {
                        enabled = cursor.getInt(cursor.getColumnIndex(DeviceServiceConstants.COLUMN_PAIRING_STATUS));
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "enabled:" + enabled);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_LAST_PAIRING_STATUS,
                                enabled, "enabled");
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_LAST_PAIRING_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_LAST_PAIRING_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getLastPairingStatus SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_LAST_PAIRING_STATUS_SQL_EXCEPTION,
                    sqlException.getMessage(), "getLastPairingStatus SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return enabled;
    }

    /**
     * @brief This method will delete the entire favorite table data
     * @return boolean : Returns true if favorite table deletion is success or else false.
     */
    public boolean deleteDeviceFavoriteData() {
        TraceLog.entryLog();
        boolean deleteStatus = false;
        try {
            SQLiteDatabase sqLiteDatabase = getSqLiteDbInstance();
            int result;

            result = sqLiteDatabase.delete(DeviceServiceConstants.TABLE_NAME_FAVORITES,
                    null, null);

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "result:" + result);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DELETE_DEVICE_FAVORITE_DATA,
                    result, "result");
            deleteStatus = true;

        } catch (SQLException sqlException) {
            TraceLog.exceptionLog(DIDH_DDF_SQL_EXCE, sqlException);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_DELETE_DEVICE_FAVORITE_DATA_SQL_EXCEPTION,
                    sqlException.getMessage(), "deleteDeviceFavorite SQLException" + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return deleteStatus;
    }

    /**
     * @brief Creates Query for get last pairing status
     * @return String : query for get last pairing status method
     */
    public String getLastPairingStatusQuery() {
        return String.format(QUERY_GET_LAST_PAIRING_STATUS,
                DeviceServiceConstants.TABLE_NAME_LAST_PAIRING_STATUS);
    }

    /**
     * @brief Creates Query to get HU Name
     * @return String : query to get get HU Name
     */
    public String getHuNameQuery() {
        return String.format(QUERY_GET_HU_NAME,
                DeviceServiceConstants.TABLE_NAME_HU_NAME);
    }

    /**
     * @brief Creates Query for get largest active time query
     * @return String : query for get largest active time
     */
    public String getLargestActiveTimeQuery() {
        return String.format(QUERY_GET_LARGEST_ACTIVE_DEVICE_TIME,
                DeviceServiceConstants.COLUMN_LAST_ACTIVE_TIME,
                DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS);
    }

    /**
     * @brief Method to get SQLiteDatabase instance.
     * @return SQLiteDatabase: instance of SQLiteDatabase.
     */
    private synchronized SQLiteDatabase getSqLiteDbInstance() {
        if (null == sSqLiteDatabase) {
            sSqLiteDatabase = this.getWritableDatabase();
        }
        return sSqLiteDatabase;
    }

    /**
     * @brief Method to close SQLiteDatabase connection.
     */
    public void closeDb() {
        TraceLog.entryLog();
        if (null != sSqLiteDatabase) {
            sSqLiteDatabase.close();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update Projection capabilities of device
     * @param deviceData : Instance of {@link DeviceData}
     * @return long : result of update method
     */
    public long updateProjectionCapabilities(DeviceData deviceData) {
        TraceLog.entryLog();
        long result = 0;
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            String projectionCapabilities = deviceData.getProjectionCapabilities();
            if (deviceId != null && !deviceId.isEmpty() && projectionCapabilities != null) {
                SQLiteDatabase database = getSqLiteDbInstance();
                ContentValues contentValues = new ContentValues();
                contentValues.put(DeviceServiceConstants.COLUMN_PROJECTION_CAPABILITIES, projectionCapabilities);
                result = database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS, contentValues,
                        DeviceServiceConstants.COLUMN_DEVICE_ID
                                + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId is null or empty or capability is "
                        + "null");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
        }

        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Update device name of device
     * @param deviceData : Instance of {@link DeviceData}
     * @return long : result of update method
     */
    public long updateDeviceName(DeviceData deviceData) {
        TraceLog.entryLog();
        long result = 0;
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            String deviceName = deviceData.getDeviceName();
            if (deviceId != null && !deviceId.isEmpty() && deviceName != null
                    && !deviceName.isEmpty()) {
                SQLiteDatabase database = getSqLiteDbInstance();
                ContentValues contentValues = new ContentValues();
                contentValues.put(DeviceServiceConstants.COLUMN_DEVICE_NAME, deviceName);
                result = database.update(DeviceServiceConstants.TABLE_NAME_DEVICE_SETTINGS, contentValues,
                        DeviceServiceConstants.COLUMN_DEVICE_ID
                                + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{deviceId});
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId is null or empty"
                        + " or device name is null or empty");
            }
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method used to get largest active device time from db
     * @return int: Pairing status value
     */
    public long getLargestActiveTime() {
        TraceLog.entryLog();
        long largestActiveTime = DeviceServiceConstants.CONST_LARGEST_ACTIVE_TIME_ERROR;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getLargestActiveTimeQuery(), null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    while (cursor.moveToNext()) {
                        largestActiveTime = cursor.getLong(DeviceServiceConstants.ARRAY_INDEX_ZERO);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                "largestActiveTime: " + largestActiveTime);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_LARGEST_ACTIVE_TIME,
                                Long.toString(largestActiveTime));
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds.DIDH_GLAT_CURSOR_NULL_OR_EMPTY);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds.DIDH_GLAT_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getLastPairingStatus SQLException : ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                    .DMS_DEVICE_INFO_DB_HANDLER_GET_LARGEST_ACTIVE_TIME_SQL_EXCEPTION);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "Final largestActiveTime: " + largestActiveTime);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_LARGEST_ACTIVE_TIME_VALUE,
                Long.toString(largestActiveTime));
        TraceLog.exitLog();
        return largestActiveTime;
    }

    /**
     * @brief This method used to insert/update HeadUnit name to db
     * @return long : result of update method
     */
    public long setHuName(String huName) {
        TraceLog.entryLog();
        long result = DeviceServiceConstants.DEFAULT_VALUE;
        try {
            if (huName != null) {
                SQLiteDatabase database = getSqLiteDbInstance();
                ContentValues contentValues = new ContentValues();
                contentValues.put(DeviceServiceConstants.COLUMN_HU_NAME, huName);
                if (getHuName().equals(DeviceServiceConstants.STRING_EMPTY)) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_HU_NAME_INSERTED);
                    result = database.insert(DeviceServiceConstants.TABLE_NAME_HU_NAME,
                            null, contentValues);
                } else {
                    result = database.update(DeviceServiceConstants.TABLE_NAME_HU_NAME, contentValues,
                            DeviceServiceConstants.COLUMN_HU_NAME
                                    + DeviceServiceConstants.CONST_EQUALS_WHERE, new String[]{huName});
                }
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("setHuName SQLException: ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DIDH_SET_HU_NAME_SQL_EXCEPTION, sqlException.getMessage(),
                    "setHuName SQLException: " + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method used to get HU Name from db
     * @return String: HU Name from DB
     */
    public String getHuName() {
        TraceLog.entryLog();
        String huNameInDb  = DeviceServiceConstants.STRING_EMPTY;
        try {
            SQLiteDatabase database = getSqLiteDbInstance();
            Cursor cursor = database.rawQuery(getHuNameQuery(), null);
            try {
                if (cursor != null && !cursor.isClosed()) {
                    while (cursor.moveToNext()) {
                        huNameInDb = cursor.getString(cursor.getColumnIndex(DeviceServiceConstants.COLUMN_HU_NAME));
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "huNameInDb:" + huNameInDb);
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_HU_NAME, huNameInDb);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, DIDH_ON_UPGRADE, DIDH_CURSOR_NULL_EMPTY);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_HU_NAME_CURSOR_NULL);
                }
            } finally {
                if (cursor != null) {
                    cursor.close();
                } else {
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEVICE_INFO_HANDLER_HU_NAME_CURSOR_NULL);
                }
            }
        } catch (SQLException sqlException) {
            TraceLog.exceptionLog("getHuName SQLException: ", sqlException);
            sLogUtility.error(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DEVICE_INFO_DB_HANDLER_GET_HU_NAME_SQL_EXCEPTION,
                    sqlException.getMessage(), "getHuName SQLException: " + sqlException.getMessage());
        }
        TraceLog.exitLog();
        return huNameInDb;
    }
}
