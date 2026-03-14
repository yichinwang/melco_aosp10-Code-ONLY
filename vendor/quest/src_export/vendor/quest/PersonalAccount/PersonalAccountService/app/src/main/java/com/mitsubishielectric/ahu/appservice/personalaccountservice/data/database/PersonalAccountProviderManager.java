/**
 * @file        PersonalAccountProviderManager.java
 * @brief       Class which Stores the intermediate module setting values before saving into the database.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Al Ameen.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CLEAR_MAP_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COLUMN_MODULE_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_ACCOUNT_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_DATA_VALUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.INVALID_LANG_ID;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_ANTI_THEFT;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_APP_DRAWER;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_CAMERA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_COMPASS;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_DEAL_MODE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_ENG_MODE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_LAUNCHER;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_MEDIA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_MENU_BAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_PHONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_RADIO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_SECOND_PARTY_APP;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_STATUS_BAR;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_SW_UPDATE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.MODULE_VEHICLE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_TRUE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TABLE_NAME_CLOUD_ACCOUNT_DATA;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility.RADIO_SETTINGS_DATA;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.COLUMN_DATA_VALUE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_ANTI_THEFT;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_APP_DRAWER;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_CAMERA;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_CLOUD;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_COMPASS;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_DEAL_MODE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_ENG_MODE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_LAUNCHER;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_MEDIA;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_MENU_BAR;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_PHONE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_RADIO;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_STATUS_BAR;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_SW_UPDATE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PATH_VEHICLE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.PA_PROVIDER_NAME;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.CONNECTED_ACCOUNT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.BULK_INSERT;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FOR_DEALER_MODE;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FROM_PROVIDER;
import static com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.SaveModuleValues.FROM_PROVIDER_UPDATE;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.ArrayMap;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp.PersonalAccountSecondPartyAppUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Class which Stores the intermediate module setting values before saving into the database.
 */
public class PersonalAccountProviderManager {

    /**
     * Static instance of the PersonalAccountProviderManager.
     */
    private static PersonalAccountProviderManager sInstance;

    /**
     * Constant to denote cursor is empty
     */
    private static final int EMPTY_CURSOR = 0;

    /**
     * DB columns array which is updated
     */
    private String[] mColumns = new String[]{COLUMN_ACCOUNT_ID, COLUMN_MODULE_ID, COLUMN_DATA_KEY, COLUMN_DATA_VALUE};

    /**
     * Boolean flag which stores the updating status.
     */
    private boolean mCanUpdate = false;

    /**
     * Array map to store module info
     */
    private ArrayMap<String, PersonalAccountModuleInfo> mModuleInfoMap;

    /**
     * Array map to store cloud account data
     */
    private ArrayMap<String, PersonalAccountModuleInfo> mCloudAccountDataInfoMap;

    /**
     * Instance of SQLiteDatabase
     */
    private SQLiteDatabase mSqLiteDatabase;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * Instance of PersonalAccountSecondPartyAppUtility
     */
    private PersonalAccountSecondPartyAppUtility mPersonalAccountSecondPartyAppUtility
            = new PersonalAccountSecondPartyAppUtility();

    /**
     * Method to get the current instance of the class.
     *
     * @return current instance.
     */
    public static PersonalAccountProviderManager getInstance() {
        if (sInstance == null) {
            sInstance = new PersonalAccountProviderManager();
        }
        return sInstance;
    }

    /**
     * Method to return a cursor with current module setting.
     *
     * @param selectionArgs selection arguments.
     * @return module cursor.
     */
    synchronized Cursor getModuleInfo(String[] selectionArgs, int accountId, int moduleId) {
        MatrixCursor cursor = null;
        if (selectionArgs != null) {
            if (selectionArgs.length > 0) {
                String key = selectionArgs[0];
                PersonalAccountModuleInfo moduleInfo = getInfoMap().get(key);
                if (moduleInfo != null) {
                    if (moduleId == moduleInfo.getModuleId()) {
                        cursor = new MatrixCursor(mColumns);
                        String value = moduleInfo.getSettingValue();
                        String infoData = "Id:" + moduleInfo.getAccountId() + ",MId:"
                                + moduleInfo.getModuleId() + ",Key:" + moduleInfo.getSettingKey()
                                + ",Value:" + value;
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_PROVIDER_MANAGER_GET_MODULE_INFO_KEY, infoData);

                        cursor.addRow(new Object[]{moduleInfo.getAccountId(), moduleInfo.getModuleId(),
                                moduleInfo.getSettingKey(), value});

                    } else {
                        String modules = "req_Mid:" + moduleId + "existing_Mid:" + moduleInfo.getModuleId();
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_MANAGER_GET_MODULE_INFO_MODULE_DETAILS, modules);
                    }
                } else {
                    String info = "moduleInfo is null"
                            + "selectionArgs:" + selectionArgs[0]
                            + ",accountId:" + accountId + ",moduleId:" + moduleId;
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_MANAGER_GET_MODULE_INFO_NULL, info);
                }
            }

        } else {
            if (moduleId == MODULE_VEHICLE) {
                cursor = getVehicleFullInfo();
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_PROVIDER_MANAGER_GET_MODULE_INFO_SEL_ARGS_NULL);
            }
        }
        return cursor;
    }

    /**
     * Method to return a cursor with current cloud module setting.
     * @param selectionArgs selection arguments.
     * @param accountId id of an account
     * @param moduleId id of module
     * @return module cursor.
     */
    synchronized Cursor getCloudAccountDataInfo(String[] selectionArgs, int accountId, int moduleId) {
        MatrixCursor cursor = null;
        if (selectionArgs != null) {
            if (selectionArgs.length > 0) {
                String key = selectionArgs[0];
                PersonalAccountModuleInfo moduleInfo = getCloudAccountDataInfoMap().get(key);
                if (moduleInfo != null) {
                    cursor = new MatrixCursor(mColumns);
                    String infoData = "CId:" + moduleInfo.getAccountId() + ",MId:"
                            + moduleInfo.getModuleId() + ",Key:" + moduleInfo.getSettingKey()
                            + ",Value:" + moduleInfo.getSettingValue();
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_MANAGER_GET_CLOUD_MODULE_INFO_KEY, infoData);

                    cursor.addRow(new Object[]{
                            moduleInfo.getAccountId(),
                            moduleInfo.getModuleId(),
                            moduleInfo.getSettingKey(),
                            moduleInfo.getSettingValue(),
                    });

                } else {
                    String info = "moduleInfo is null"
                            + "selectionArgs:" + selectionArgs[0]
                            + ",accountId:" + accountId + ",moduleId:" + moduleId;
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_MANAGER_GET_CLOUD_MODULE_INFO_NULL, info);
                }
            }
        }
        return cursor;
    }

    /**
     * @brief Method to get event list for EventNotificationManager
     * @param key key for event
     * @param accountId current account id
     * @param moduleId  module id for EventNotificationManager
     * @return
     */
    public String getModuleInfoEventListSettings(String key, int accountId, int moduleId) {
        String sEventList = null;
        PersonalAccountModuleInfo moduleInfo = getInfoMap().get(key);

        if (moduleInfo != null) {
            String sEventData = "Id:" + moduleInfo.getAccountId() + ",MId:"
                    + moduleInfo.getModuleId() + ",Key:" + moduleInfo.getSettingKey()
                    + ",Value:" + moduleInfo.getSettingValue();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_GET_MODULE_INFO_EVENT_LIST_SETNG, sEventData);
            sEventList = moduleInfo.getSettingValue();

        } else {
            String sEventData = "moduleInfo is null"
                    + "selectionArgs:" + key
                    + ",accountId:" + accountId + ",moduleId:" + moduleId;
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_GET_MODULE_INFO_EVENT_LIST_SETNG, sEventData);
        }
        return sEventList;
    }

    /**
     * @brief : Method to get all settings data related to vehicle
     * @return : return as cursor.
     */
    private MatrixCursor getVehicleFullInfo() {
        MatrixCursor cursor = new MatrixCursor(mColumns);
        int count = 0;
        Iterator<Map.Entry<String, PersonalAccountModuleInfo>> iterator = getInfoMap().entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, PersonalAccountModuleInfo> entry = iterator.next();
            if (entry.getValue().getModuleId() == MODULE_VEHICLE) {
                count = count + 1;
                PersonalAccountModuleInfo moduleInfo = entry.getValue();
                cursor.addRow(new Object[]{
                        moduleInfo.getAccountId(),
                        moduleInfo.getModuleId(),
                        moduleInfo.getSettingKey(),
                        moduleInfo.getSettingValue(),
                });
                String infoData = "getVehicleFullInfo AccountId:" + moduleInfo.getAccountId()
                        + ",ModuleId:" + moduleInfo.getModuleId() + ",Key:" + moduleInfo.getSettingKey()
                        + ",Value:" + moduleInfo.getSettingValue();
                mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_PROVIDER_MANAGER_GET_VEHICLE_FULL_INFO_DETAILS,
                        infoData);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_MANAGER_GET_VEHICLE_FULL_INFO_OTHER_MODULE);
            }
        }
        return cursor;
    }


    /**
     * @brief Method to return ModuleInfoMap array
     * @return : array of ModuleInfoMap
     */
    public synchronized ArrayMap<String, PersonalAccountModuleInfo> getInfoMap() {
        if (mModuleInfoMap == null) {
            mModuleInfoMap = new ArrayMap<>();
        }
        return mModuleInfoMap;
    }

    /**
     * @brief Method to return CloudAccountDataInfoMap array
     * @return  array of CloudAccountDataInfoMap
     */
    public synchronized ArrayMap<String, PersonalAccountModuleInfo> getCloudAccountDataInfoMap() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UTI_PROCESS_PA_MODULE_DETAILS, "getCloudAccountDataInfoMap " + mCloudAccountDataInfoMap);
        if (mCloudAccountDataInfoMap == null) {
            mCloudAccountDataInfoMap = new ArrayMap<>();
        }
        return mCloudAccountDataInfoMap;
    }

    /**
     * Method to update the current all module setting
     *
     * @param accountId : new account id
     */
    public synchronized void updateModuleInfoMap(int accountId) {
        for (Map.Entry<String, PersonalAccountModuleInfo> entry : getInfoMap().entrySet()) {
            PersonalAccountModuleInfo moduleInfo = entry.getValue();
            if (moduleInfo != null) {
                moduleInfo.setAccountId(accountId);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_MANAGER_UPDATE_MODULE_INFO_MAP_ACCOUNT_ID, moduleInfo.getAccountId());
                getInfoMap().put(moduleInfo.getSettingKey(), moduleInfo);

            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_MANAGER_UPDATE_MODULE_INFO_MAP_NULL);
            }
        }
    }

    /**
     * Method to update the current all module setting
     *
     * @param accountId : new account id
     */
    public synchronized void updateCloudInfoMap(int accountId) {
        for (Map.Entry<String, PersonalAccountModuleInfo> entry : getCloudAccountDataInfoMap().entrySet()) {
            PersonalAccountModuleInfo moduleInfo = entry.getValue();
            if (moduleInfo != null) {
                moduleInfo.setAccountId(accountId);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_MANAGER_UPDATE_CLOUD_INFO_MAP_ACCOUNT_ID, moduleInfo.getAccountId());
                String infoData = "updateCloudInfoMap AccountId:" + accountId + ",ModuleId:"
                        + moduleInfo.getModuleId() + ",Key:" + moduleInfo.getSettingKey()
                        + ",Value:" + moduleInfo.getSettingValue();
                getCloudAccountDataInfoMap().put(moduleInfo.getSettingKey(), moduleInfo);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_MANAGER_UPDATE_CLOUD_INFO_MAP_INFODATA, infoData);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_MANAGER_UPDATE_CLOUD_INFO_MAP_NULL);
            }
        }
    }

    /**
     * @brief get array size
     * @return array size
     */
    public int getArrayMapSize() {
        if (mModuleInfoMap == null) {
            mModuleInfoMap = new ArrayMap<>();
        }
        return mModuleInfoMap.size();
    }

    /**
     * @brief Method to set all module info
     * @param moduleInfo : moduleInfo contains key , value details of other modules
     * @param fromWhich : fromWhich is used to show action of setModuleInfo
     * @param cloudDataChangeStatus status cloud data to map
     */
    public synchronized void setModuleInfo(PersonalAccountModuleInfo moduleInfo,
                                           String fromWhich, boolean cloudDataChangeStatus) {
        if (moduleInfo != null) {
            try {
                if (moduleInfo.getAccountId() != INVALID_ACCOUNT_ID && moduleInfo.getSettingKey() != null) {
                    String infoData = "Locally_Id:" + moduleInfo.getAccountId() + ",MId:"
                            + moduleInfo.getModuleId() + ",fromWhich : " + fromWhich
                            + ",Key:" + moduleInfo.getSettingKey()
                            + ",Val:" + moduleInfo.getSettingValue()
                            + ",cl:" + cloudDataChangeStatus;
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_MANAGER_SET_MODULE_INFO_SETTING_KEY, infoData);

                    getInfoMap().put(moduleInfo.getSettingKey(), moduleInfo);
                    if (cloudDataChangeStatus) {
                        checkAllModuleKeyToCloudSettings(moduleInfo, fromWhich);
                    }
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants.PA_PROVIDER_MANAGER_SET_MODULE_INFO_NULL);
                }
            } catch (NullPointerException e) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_PROVIDER_MANAGER_SET_MODULE_INFO_NULL_POINTER_EXCEPTION);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_PROVIDER_MANAGER_SET_MODULE_INFO_NULL);
        }
    }

    /**
     * @brief Method to set all cloud module info
     * @param moduleInfo : moduleInfo contains key , value details of other modules
     * @param fromWhich : fromWhich is used to show action of setModuleInfo
     */
    public synchronized void setCloudAccountDataInfo(PersonalAccountModuleInfo moduleInfo, String fromWhich) {
        if (moduleInfo != null && moduleInfo.getSettingKey() != null) {
            String infoData = "setCloudAccountDataInfo:" + moduleInfo.getAccountId() + ",MId:"
                    + moduleInfo.getModuleId() + ",fromWhich : " + fromWhich
                    + ",Key:" + moduleInfo.getSettingKey()
                    + ",Val:" + moduleInfo.getSettingValue();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_SET_CLOUD_MODULE_INFO_SETTING_KEY, infoData);

            getCloudAccountDataInfoMap().put(moduleInfo.getSettingKey(), moduleInfo);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_SET_CLOUD_MODULE_INFO_NULL);
        }
    }

    /**
     * Method to check whether the can be saved to saved to database
     *
     * @return app status
     */
    synchronized boolean canUpdate() {
        return mCanUpdate;
    }

    /**
     * Method to set setting update flag
     *
     * @param canUpdate current status.
     */
    public synchronized void setCanUpdate(boolean canUpdate) {
        mCanUpdate = canUpdate;
    }

    /**
     * Method to write the current all module setting
     *
     * @param resolver Content resolved
     */
    public synchronized void updateAllModuleSettings(ContentResolver resolver, int clearArrayMapStatus) {
        mLogUtility.info(PersonalAccountLogUtilityConstants.A_PROVIDER_MANAGER_UPDATE_ALL_MODULE_SETTINGS_ENTRY);
        for (Map.Entry<String, PersonalAccountModuleInfo> entry : getInfoMap().entrySet()) {
            ContentValues contentValues = new ContentValues();
            PersonalAccountModuleInfo moduleInfo = entry.getValue();
            if (moduleInfo != null) {
                contentValues.put(COLUMN_ACCOUNT_ID, moduleInfo.getAccountId());
                contentValues.put(COLUMN_MODULE_ID, moduleInfo.getModuleId());
                contentValues.put(COLUMN_DATA_KEY, moduleInfo.getSettingKey());
                contentValues.put(COLUMN_DATA_VALUE, moduleInfo.getSettingValue());
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_PROVIDER_MANAGER_UPDATE_ALL_MODULE_SETTINGS_KEY,
                        moduleInfo.getSettingKey() + " ,value : " + moduleInfo.getSettingValue());
                String modulePath = getModulePath(moduleInfo.getModuleId());
                Uri uri = Uri.parse("content://" + PA_PROVIDER_NAME + "/" + modulePath);
                String accountDataQuery = "%s = '%s' AND %s = '%s' AND %s = '%s'";
                String selectionQuery = String.format(accountDataQuery,
                        COLUMN_ACCOUNT_ID, moduleInfo.getAccountId(),
                        COLUMN_MODULE_ID, moduleInfo.getModuleId(),
                        COLUMN_DATA_KEY, moduleInfo.getSettingKey());
                int rowsUpdated = resolver.update(uri, contentValues, selectionQuery, null);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PRO_MANA_UPDATE_ALL_MODULE_SETTINGS_ROWS_UPDATED, rowsUpdated);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PRO_MANA_UPDATE_ALL_MODULE_SETTI_MODULE_INFO_NULL);
            }
        }
        PersonalAccountProviderManager.getInstance().setCanUpdate(false);
        if (clearArrayMapStatus == CLEAR_MAP_SUCCESS) {
            clearData();
        }
    }


    /**
     *@brief : Method to write the current all module setting
     * @param clearArrayMapStatus : localMap clear status
     * @param context : instance of Context
     */
    public synchronized void updateAllModuleSettingsUsingTransactions(int clearArrayMapStatus, Context context) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PROVI_MANA_UPDATE_ALL_MODULE_SETTINGS_USING_TRANSACTIONS_ENTRY);

        if (mSqLiteDatabase == null) {
            mSqLiteDatabase = PersonalAccountDatabase.getDatabaseInstance(context).getSqLiteDatabase();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_DB_INITIALIZED);
        }
        String insertRowValues = "";
        List<String> queryList = new ArrayList<>();

        int activeAccountId = PersonalAccountManager
                .getAccountManagerInstance()
                .getActiveAccountId();

        for (Map.Entry<String, PersonalAccountModuleInfo> entry : getInfoMap().entrySet()) {
            PersonalAccountModuleInfo moduleInfo = entry.getValue();
            if (moduleInfo != null && moduleInfo.getSettingKey() != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_MODULE_INFO_NOT_NULL);
                String condition = " WHERE ";
                String accountDataQuery = "%s = '%s' AND %s = '%s' AND %s = '%s'";

                String updateQuery = condition + accountDataQuery;
                String updateModuleQuery = String.format(updateQuery,
                        COLUMN_ACCOUNT_ID, moduleInfo.getAccountId(),
                        COLUMN_MODULE_ID, moduleInfo.getModuleId(),
                        COLUMN_DATA_KEY, moduleInfo.getSettingKey());

                String selectionQuery = String.format(accountDataQuery,
                        COLUMN_ACCOUNT_ID, moduleInfo.getAccountId(),
                        COLUMN_MODULE_ID, moduleInfo.getModuleId(),
                        COLUMN_DATA_KEY, moduleInfo.getSettingKey());
                if (moduleInfo.getModuleId() != PersonalAccountServiceConstants.INVALID_MODULE) {

                    int moduleId = moduleInfo.getModuleId();
                    String dataKey = moduleInfo.getSettingKey();
                    String dataValue = moduleInfo.getSettingValue();

                    String accountDataDetailsInfo = "updateAllModuleSettingsUsingTransactions"
                            + " moduleId:" + moduleId + " ;activeAccountId:" + activeAccountId
                            + " ;dataKey:" + dataKey + " ;dataValue:" + dataValue;
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_ACCOUNT_DATA_DETAILS_INFO,
                            accountDataDetailsInfo);

                    if (activeAccountId != INVALID_ACCOUNT_ID) {
                        Cursor cursor = mSqLiteDatabase
                                .query(TABLE_NAME_ACCOUNT_DATA, null, selectionQuery,
                                        null, null, null,
                                        null, null);
                        if (cursor != null) {
                            if (!TextUtils.isEmpty(dataValue)) {
                                dataValue = dataValue.replaceAll("'", "\''");
                            }
                            if (cursor.getCount() == EMPTY_CURSOR) {
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_EMPTY_CURSOR);
                                // insert data to account data table

                                insertRowValues += "('" + activeAccountId + "',"
                                        + "'" + moduleId + "',"
                                        + "'" + dataKey + "',"
                                        + "'" + dataValue + "')";
                                insertRowValues += ",";

                            } else {
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_NOT_EMPTY_CURSOR);
                                //update account data table
                                String sql = " UPDATE " + TABLE_NAME_ACCOUNT_DATA + " SET "
                                        + COLUMN_DATA_VALUE + " = " + "'" + dataValue + "'" + updateModuleQuery;
                                queryList.add(sql);
                            }
                            cursor.close();

                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_CURSOR_NULL);
                        }
                    } else {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_ACCOUNT_DATA_NULL);
                    }
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_INVALID_MODULE);
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_MODULE_INFO_NULL);
            }
        }

        mSqLiteDatabase.beginTransaction();
        String insertSqlQuery = " INSERT INTO " + TABLE_NAME_ACCOUNT_DATA + " ("
                + COLUMN_ACCOUNT_ID + ","
                + COLUMN_MODULE_ID + ","
                + COLUMN_DATA_KEY + ","
                + COLUMN_DATA_VALUE + ") VALUES ";
        try {
            if (insertRowValues.length() > 3) {
                insertRowValues = removeLastChar(insertRowValues);
                insertRowValues += ";";
                String mQuery = insertSqlQuery + insertRowValues;
                SQLiteStatement statement = mSqLiteDatabase.compileStatement(mQuery);
                statement.execute();
            }

            for (String mQuery : queryList) {
                SQLiteStatement statement = mSqLiteDatabase.compileStatement(mQuery);
                statement.execute();
            }
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_SUCCESSFUL);
            mSqLiteDatabase.setTransactionSuccessful();
        } catch (SQLException e) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_NOT_SUCCESSFUL, e.getMessage());
        } finally {
            mSqLiteDatabase.endTransaction();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_END);
        }

        PersonalAccountProviderManager.getInstance().setCanUpdate(false);
        if (clearArrayMapStatus == CLEAR_MAP_SUCCESS) {
            clearData();
        }
    }

    /**
     * @brief for retrieving module path
     * @param moduleId : specify which module was it
     * @return module name
     */
    private String getModulePath(int moduleId) {
        String modulePath;
        switch (moduleId) {
            case MODULE_MEDIA:
                modulePath = PATH_MEDIA;
                break;
            case MODULE_PHONE:
                modulePath = PATH_PHONE;
                break;
            case ACCOUNT_DATA:
                modulePath = PATH_ACCOUNT;
                break;
            case MODULE_ANTI_THEFT:
                modulePath = PATH_ANTI_THEFT;
                break;
            case MODULE_CAMERA:
                modulePath = PATH_CAMERA;
                break;
            case MODULE_COMPASS:
                modulePath = PATH_COMPASS;
                break;
            case MODULE_DEAL_MODE:
                modulePath = PATH_DEAL_MODE;
                break;
            case MODULE_ENG_MODE:
                modulePath = PATH_ENG_MODE;
                break;
            case MODULE_RADIO:
                modulePath = PATH_RADIO;
                break;
            case MODULE_SW_UPDATE:
                modulePath = PATH_SW_UPDATE;
                break;
            case MODULE_VEHICLE:
                modulePath = PATH_VEHICLE;
                break;
            case MODULE_LAUNCHER:
                modulePath = PATH_LAUNCHER;
                break;
            case MODULE_MENU_BAR:
                modulePath = PATH_MENU_BAR;
                break;
            case MODULE_APP_DRAWER:
                modulePath = PATH_APP_DRAWER;
                break;
            case MODULE_STATUS_BAR:
                modulePath = PATH_STATUS_BAR;
                break;
            case MODULE_SECOND_PARTY_APP:
                modulePath = PATH_CLOUD;
                break;
            default:
                modulePath = "";
                break;
        }
        return modulePath;
    }



    /**
     * Method used to clear the locally saved data.
     * Data to be cleared in the following cases.
     * 1.Creating new profile.
     * 2.Deleting new profile.
     * 3.Switching to a profile.
     * 4.Exporting the settings to engg mode.
     */
    public void clearData() {
        if (mModuleInfoMap != null) {
            mModuleInfoMap.clear();
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_PROVIDER_MANAGER_CLEAR_DATA);
        }
        mModuleInfoMap = new ArrayMap<>();
    }


    /**
     * @brief Method used to clear the locally saved cloud data.
     *     Data to be cleared in the following cases.
     *     1.Creating new profile.
     *     2.Deleting new profile.
     *     3.Switching to a profile.
     *     4.Exporting the settings to engg mode.
     */
    public void clearCloudAccountData() {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_SEC_APP_UTI_PROCESS_PA_MODULE_DETAILS, "clearCloudAccountData " + mCloudAccountDataInfoMap);
        if (mCloudAccountDataInfoMap != null) {
            mCloudAccountDataInfoMap.clear();
        }
        mCloudAccountDataInfoMap = new ArrayMap<>();
    }

    /**
     * @brief Method to delete language settings
     */
    public void clearLanguageSettings() {
        if (mModuleInfoMap != null) {
            Iterator<Map.Entry<String, PersonalAccountModuleInfo>> iterator = mModuleInfoMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, PersonalAccountModuleInfo> entry = iterator.next();
                if (entry.getKey().equalsIgnoreCase(PersonalAccountServiceConstants.LANGUAGE_KEY)) {
                    iterator.remove();
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_MANAGER_CLEAR_LANG_FROM_LOCAL);
                }
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_CLEAR_LANG_MODULE_INFO_MAP_NULL);
        }
    }

    /**
     * @brief Method to delete language settings
     */
    public void clearSettingsForAllProfiles(String settingsKey) {
        if (mModuleInfoMap != null) {
            Iterator<Map.Entry<String, PersonalAccountModuleInfo>> iterator = mModuleInfoMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, PersonalAccountModuleInfo> entry = iterator.next();
                if (entry.getKey().equalsIgnoreCase(settingsKey)) {
                    iterator.remove();
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_MANAGER_CLEAR_FROM_LOCAL, settingsKey);
                }
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_CLEAR_SETNGS_FOR_ALLPROFILE_MODULE_INFO_MAP_NULL);
        }
    }

    /**
     * @brief Method to delete event notification
     */
    public void clearEventKey() {
        if (mModuleInfoMap != null) {
            Iterator<Map.Entry<String, PersonalAccountModuleInfo>> iterator = mModuleInfoMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, PersonalAccountModuleInfo> entry = iterator.next();
                if (entry.getKey().equalsIgnoreCase(PersonalAccountServiceConstants.KEY_EVENT_NOTIFICATION)) {
                    iterator.remove();
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_MANAGER_CLEAR_LANG_FROM_LOCAL);
                }
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_CLEAR_EVENT_KEY_MODULE_INFO_MAP_NULL);
        }
    }

    /**
     * @brief : remove last character from a string
     * @param s : value
     * @return s : returen value
     */
    private String removeLastChar(String s) {
        return s == null || s.length() == 0 ? s : s.substring(0, s.length() - 1);
    }

    /**
     * @brief : Method to access the SXM key
     * @return : value of SXM key
     */

    public String getSxmKey() {
        String sxmKey = null;
        if (mModuleInfoMap != null) {
            for (Map.Entry<String, PersonalAccountModuleInfo> entry : mModuleInfoMap.entrySet()) {
                if (entry.getValue() != null) {
                    if (entry.getValue().getSettingKey().equalsIgnoreCase(PersonalAccountServiceConstants
                            .SXM_KEY)) {
                        PersonalAccountModuleInfo moduleInfo = entry.getValue();
                        sxmKey = moduleInfo.getSettingValue();
                        mLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_PROVIDER_MANAGER_GET_SXM_KEY, sxmKey);
                    }
                }
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_GET_SXM_KEY_MODULE_INFO_MAP_NULL);
        }
        return sxmKey;
    }

    /**
     * @brief : Method to access language value
     * @return : value of language key
     */
    public int getLanguage() {
        String languageValue = String.valueOf(INVALID_LANG_ID);
        if (mModuleInfoMap != null) {
            for (Map.Entry<String, PersonalAccountModuleInfo> entry : mModuleInfoMap.entrySet()) {
                if (entry.getValue() != null) {
                    if (entry.getValue().getSettingKey()
                            .equalsIgnoreCase(PersonalAccountServiceConstants.LANGUAGE_KEY)) {
                        PersonalAccountModuleInfo moduleInfo = entry.getValue();
                        languageValue = moduleInfo.getSettingValue();
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_PROVIDER_MANAGER_GET_LANG_VALUE, languageValue);
                        break;
                    }
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_MANAGER_GET_VALUE_NULL);
                }
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_GET_LANG_MODULE_INFO_NULL, languageValue);
        }
        return convertStringToInt(languageValue, INVALID_LANG_ID);
    }

    /**
     * @brief convert the value to integer
     * @param value : value to convert
     * @param defaultVal : default integer value
     * @return integer value
     */
    private int convertStringToInt(String value, int defaultVal) {
        int data;
        try {
            data = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            data = defaultVal;
        }
        return data;
    }

    /**
     * Method to store the module information locally
     * @param module Module name
     * @param dataKey Data key
     * @param dataValue Data value
     * @param activeAccountId Active account id
     */
    public void saveEventSettingsModuleInfoLocally(int module, String dataKey, String dataValue,
                                       int activeAccountId, String fromWhich) {
        PersonalAccountModuleInfo info = new PersonalAccountModuleInfo();
        info.setAccountId(activeAccountId);
        info.setModuleId(module);
        info.setSettingKey(dataKey);
        info.setSettingValue(dataValue);
        setModuleInfo(info, fromWhich, OPERATION_TRUE);
    }

    /**
     * @brief Method to get settings value from module info
     * @param activeAccountId account id
     * @param key key value
     * @return int sync type
     */
    public int getModulesSettingsValue(int activeAccountId, String key) {
        int syncType = INVALID_DATA_VALUE;
        if (mModuleInfoMap != null) {
            for (Map.Entry<String, PersonalAccountModuleInfo> entry : mModuleInfoMap.entrySet()) {
                if (entry.getValue() != null) {
                    if (entry.getValue().getSettingKey().equalsIgnoreCase(key)) {
                        PersonalAccountModuleInfo moduleInfo = entry.getValue();
                        if (activeAccountId == moduleInfo.getAccountId()) {
                            syncType = Integer.parseInt(moduleInfo.getSettingValue());
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_PROVIDER_MANAGER_GET_MODULE_SETTINGS_VALUES_SYNC_TYPE, syncType);
                            break;
                        }

                    }
                }
            }
        } else {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_PROVIDER_MANAGER_GET_MODULES_SETTINGS_VALUE_MODULE_INFO_MAP_NULL);
        }
        return syncType;
    }

    /**
     * @brief This method is used to check data key is cloud data related
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @param fromWhich variable to show which fn invoked this method
     */
    public synchronized void checkAllModuleKeyToCloudSettings(PersonalAccountModuleInfo moduleInfo,
                                                              String fromWhich) {
        PersonalAccountManager personalAccountManager = PersonalAccountManager.getAccountManagerInstance();
        new Handler(Looper.getMainLooper()).post(() -> {
            boolean isValidConnectedProfileModel = personalAccountManager.isValidConnectedProfileModel();
            if (isValidConnectedProfileModel) {
                if (isCloudDataRelated(fromWhich)) {
                    boolean cloudValueChange;
                    switch (moduleInfo.getModuleId()) {
                        case MODULE_VEHICLE:
                            cloudValueChange = processVehicleModuleInfo(moduleInfo, fromWhich);
                            break;
                        case MODULE_MEDIA:
                            cloudValueChange = processMediaModuleInfo(moduleInfo, fromWhich);
                            break;
                        case MODULE_RADIO:
                            cloudValueChange = processRadioModuleInfo(moduleInfo, fromWhich);
                            break;
                        case MODULE_APP_DRAWER:
                            cloudValueChange = processCommonModuleInfo(moduleInfo, fromWhich);
                            break;
                        default:
                            cloudValueChange = false;
                    }
                    if (cloudValueChange) {
                        if (personalAccountManager.getCurrentActiveProfile()
                                .getCpaConnect() == CONNECTED_ACCOUNT) {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_PRO_MANA_CHECK_ALL_MODULE_CLOUD_VALUE_CHANGE);
                            personalAccountManager
                                    .processNotifySettingsChangeToCloud();
                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_PRO_MANA_CHECK_ALL_MODULE_CLOUD_NOT_CONNECTED_ACC);

                        }
                    }
                }
            }
        });
    }


    /**
     * @brief checking the cloud data from which operation
     * @param fromWhich it is showing the name function
     * @return status of cloudData relation
     */
    private synchronized boolean isCloudDataRelated(String fromWhich) {
        boolean status = false;
        if (fromWhich.equalsIgnoreCase(FROM_PROVIDER) || fromWhich
                .equalsIgnoreCase(BULK_INSERT) || fromWhich.equalsIgnoreCase(FROM_PROVIDER_UPDATE)
                || fromWhich.equalsIgnoreCase(FOR_DEALER_MODE)) {
            status = true;
        }
        return status;
    }

    /**
     * @brief processVehicleModule cloud data
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @param fromWhich it is showing the name function
     * @return cloudValueChange
     */
    private synchronized boolean processVehicleModuleInfo(PersonalAccountModuleInfo moduleInfo,
                                                          String fromWhich) {
        PersonalAccountModuleInfo moduleInfoData = generatePersonalAccountModuleInfo(moduleInfo
                        .getAccountId(), moduleInfo.getModuleId(),
                moduleInfo.getSettingKey(),
                moduleInfo.getSettingValue());
        boolean cloudValueChange = false;
        boolean isCloudSettingsKey = mPersonalAccountSecondPartyAppUtility
                .isVehicleCloudDataKey(moduleInfoData);

        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PRO_MANA_PROCESS_VF_MODULE_IS_CLOUD_KEY, isCloudSettingsKey);

        if (isCloudSettingsKey) {
            PersonalAccountModuleInfo vehicleModuleInfo = mPersonalAccountSecondPartyAppUtility
                    .getVehicleCloudDataKey(moduleInfoData);
            if (vehicleModuleInfo != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PRO_MANA_PROCESS_VF_MODULE_INFO_NOT_NULL);
                cloudValueChange = updateCloudDataValues(vehicleModuleInfo, fromWhich);
            }
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PRO_MANA_PROCESS_VF_MODULE_CLOUD_VALUE_CHANGE, cloudValueChange);
        return cloudValueChange;
    }

    /**
     * @brief processMediaModule Cloud Data
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @param fromWhich it is showing the name function
     * @return cloudValueChange
     */
    private synchronized boolean processMediaModuleInfo(PersonalAccountModuleInfo moduleInfo,
                                                        String fromWhich) {
        PersonalAccountModuleInfo moduleInfoData = generatePersonalAccountModuleInfo(moduleInfo
                        .getAccountId(), moduleInfo.getModuleId(),
                moduleInfo.getSettingKey(),
                moduleInfo.getSettingValue());
        boolean cloudValueChange = false;
        List<PersonalAccountModuleInfo> mediaValuesList =
                mPersonalAccountSecondPartyAppUtility
                        .getMediaModuleSecondPartyAppDataKeyValueList(moduleInfoData);
        int size = mediaValuesList.size();
        if (size > 0) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PRO_MANA_PROCESS_MEDIA_MODULE_VALUE_LIST, size);
            List<PersonalAccountModuleInfo> mediaModuleInfoKeySetList = new ArrayList<>();
            for (PersonalAccountModuleInfo mediaInfo : mediaValuesList) {
                if (mPersonalAccountSecondPartyAppUtility
                        .isKeySet(mediaInfo.getSettingKey(), moduleInfoData.getModuleId())) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PRO_MANA_PROCESS_MEDIA_MODULE_IS_KEY_SET, mediaInfo.getSettingKey());
                    mediaModuleInfoKeySetList.add(mediaInfo);
                } else {
                    mediaInfo = mPersonalAccountSecondPartyAppUtility
                            .getSecondPartyAppCloudDataKey(mediaInfo);
                    if (mediaInfo != null) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_PRO_MANA_PROCESS_MEDIA_MODULE_INFO_NOT_NULL, mediaInfo.getSettingKey());
                        cloudValueChange = updateCloudDataValues(mediaInfo, fromWhich);
                    }
                }
            }
            //keySet
            if (mediaModuleInfoKeySetList.size() > 0) {
                PersonalAccountModuleInfo mediaModuleKeySetInfo = mPersonalAccountSecondPartyAppUtility
                        .processMediaModuleCloudDataKeySet(mediaModuleInfoKeySetList);
                if (mediaModuleKeySetInfo != null) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PRO_MANA_PROCESS_MEDIA_MODULE_KEY_SET_NOT_NULL);
                    cloudValueChange = updateCloudDataValues(mediaModuleKeySetInfo, fromWhich);
                }
            }
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PRO_MANA_PROCESS_MEDIA_MODULE_CLOUD_VALUE_CHANGE, cloudValueChange);
        return cloudValueChange;
    }

    /**
     * @brief processRadioModule Cloud Data
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @param fromWhich it is showing the name function
     * @return cloudValueChange
     */
    private synchronized boolean processRadioModuleInfo(PersonalAccountModuleInfo moduleInfo,
                                                        String fromWhich) {
        PersonalAccountModuleInfo moduleInfoData = generatePersonalAccountModuleInfo(moduleInfo
                        .getAccountId(), moduleInfo.getModuleId(),
                moduleInfo.getSettingKey(),
                moduleInfo.getSettingValue());
        boolean cloudValueChange = false;
        if (mPersonalAccountSecondPartyAppUtility.isPresetKeys(moduleInfoData.getSettingKey())) {
            PersonalAccountModuleInfo currentInfoMap = getCloudAccountDataInfoMap()
                    .get(PersonalAccountSecondPartyAppUtility.SecondPartyAppRadioCloudKeys.PRESET_01_TO_PRESET_50);
            // presetdata,isPresetDefault,radio_station_preset_count these 3 treat separate
            if (currentInfoMap != null) {
                if (currentInfoMap.getAccountId() != INVALID_ACCOUNT_ID) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PROVIDER_MANAGER_PROCESS_RADIO_MODULE_CURRENT_INFO_MAP, currentInfoMap.getSettingKey());
                    PersonalAccountModuleInfo currentModuleInfo = mPersonalAccountSecondPartyAppUtility
                            .updateRadioPresetKeySet(moduleInfoData, currentInfoMap);
                    if (currentModuleInfo != null) {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_PROVIDER_MANAGER_PROCESS_RADIO_MODULE_CURRENT_MODULE_INFO_NOT_NULL);
                        cloudValueChange = true;
                        setCloudAccountDataInfo(currentModuleInfo, fromWhich);
                    }

                }
            } else {
                PersonalAccountModuleInfo personalAccountModuleInfo = mPersonalAccountSecondPartyAppUtility
                        .generateCloudAccountDataInfo(moduleInfoData);
                if (personalAccountModuleInfo != null) {
                    cloudValueChange = true;
                    setCloudAccountDataInfo(personalAccountModuleInfo, fromWhich);
                }
            }
        } else {
            String radioKey = moduleInfoData.getSettingKey();
            if (radioKey.equalsIgnoreCase(RADIO_SETTINGS_DATA)) {
                List<PersonalAccountModuleInfo> radioValuesList =
                        mPersonalAccountSecondPartyAppUtility
                                .getRadioModuleSecondPartyAppDataKeyValueList(moduleInfoData);
                if (radioValuesList.size() > 0) {
                    List<PersonalAccountModuleInfo> radioModuleInfoKeySetList = new ArrayList<>();
                    for (PersonalAccountModuleInfo radioInfo : radioValuesList) {
                        if (mPersonalAccountSecondPartyAppUtility
                                .isKeySet(radioInfo.getSettingKey(), radioInfo.getModuleId())) {
                            radioModuleInfoKeySetList.add(radioInfo);
                        } else {
                            radioInfo = mPersonalAccountSecondPartyAppUtility
                                    .getRadioCloudDataKey(radioInfo);
                            if (radioInfo != null) {
                                cloudValueChange = updateCloudDataValues(radioInfo, fromWhich);
                            }
                        }
                    }
                    //keySet
                    if (radioModuleInfoKeySetList.size() > 0) {
                        PersonalAccountModuleInfo radioModuleKeySetInfo = mPersonalAccountSecondPartyAppUtility
                                .getRadioModuleDabKeySetInfo(radioModuleInfoKeySetList);
                        if (radioModuleKeySetInfo != null) {
                            cloudValueChange = updateCloudDataValues(radioModuleKeySetInfo, fromWhich);
                        }
                    }
                }
            }
        }
        return cloudValueChange;
    }

    /**
     * @brief processCommonModule cloud data
     * @param moduleInfo instance of PersonalAccountModuleInfo
     * @param fromWhich it is showing the name function
     * @return cloudValueChange
     */
    private synchronized boolean processCommonModuleInfo(PersonalAccountModuleInfo moduleInfo,
                                                         String fromWhich) {
        PersonalAccountModuleInfo moduleInfoData = generatePersonalAccountModuleInfo(moduleInfo
                        .getAccountId(), moduleInfo.getModuleId(),
                moduleInfo.getSettingKey(),
                moduleInfo.getSettingValue());
        boolean cloudValueChange = false;
        boolean isCloudSettingsKey = mPersonalAccountSecondPartyAppUtility
                .isCommonCloudDataKey(moduleInfoData);
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PRO_MANA_PROCESS_COMMON_MODULE_IS_CLOUD_KEY, isCloudSettingsKey);
        if (isCloudSettingsKey) {
            PersonalAccountModuleInfo commonModuleInfo = mPersonalAccountSecondPartyAppUtility
                    .getCommonCloudDataKey(moduleInfoData);
            if (commonModuleInfo != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PRO_MANA_PROCESS_COMMON_MODULE_INFO_NOT_NULL);
                cloudValueChange = updateCloudDataValues(commonModuleInfo, fromWhich);
            }
        }
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PRO_MANA_PROCESS_COMMON_MODULE_CLOUD_VALUE_CHANGE, cloudValueChange);
        return cloudValueChange;
    }


    /**
     * @brief updating the cloud values to cloudInfoMap
     * @param moduleInfo instance of moduleInfo
     * @param fromWhich from which fn this method invoked
     */
    private boolean updateCloudDataValues(PersonalAccountModuleInfo moduleInfo, String fromWhich) {
        boolean cloudValueChange = false;
        PersonalAccountModuleInfo currentInfoMap = getCloudAccountDataInfoMap()
                .get(moduleInfo.getSettingKey());
        if (currentInfoMap != null) {
            if (currentInfoMap.getAccountId() != INVALID_ACCOUNT_ID) {
                if (!currentInfoMap.getSettingValue().equalsIgnoreCase(moduleInfo.getSettingValue())) {
                    cloudValueChange = true;
                    setCloudAccountDataInfo(moduleInfo, fromWhich);
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PRO_MANA_UPDATE_CLOUD_DATA_VALUE_INFO_MAP_INVALID_ACCOUNT_ID);
                cloudValueChange = true;
                setCloudAccountDataInfo(moduleInfo, fromWhich);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PRO_MANA_UPDATE_CLOUD_DATA_VALUE_INFO_MAP_NULL);

            cloudValueChange = true;
            setCloudAccountDataInfo(moduleInfo, fromWhich);
        }
        return cloudValueChange;
    }


    /**
     * @brief : Method to write the current all cloud module setting
     * @param clearArrayMapStatus : localMap clear status
     * @param context : instance of Context
     */
    public synchronized void updateAllSecondPartyAppModuleSettingsUsingTransactions(int clearArrayMapStatus,
                                                                                    Context context) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_ENTRY);
        if (mSqLiteDatabase == null) {
            mSqLiteDatabase = PersonalAccountDatabase.getDatabaseInstance(context).getSqLiteDatabase();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PROVI_MANA_UPDATE_ALL_USING_TRANSACTIONS_DB_INITIALIZED);
        }
        String insertRowValues = "";
        List<String> queryList = new ArrayList<>();

        for (Map.Entry<String, PersonalAccountModuleInfo> entry : getCloudAccountDataInfoMap().entrySet()) {
            PersonalAccountModuleInfo moduleInfo = entry.getValue();
            if (moduleInfo != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_MODULE_INFO_NOT_NULL);

                String condition = " WHERE ";
                String accountDataQuery = "%s = '%s' AND %s = '%s' AND %s = '%s'";

                String updateQuery = condition + accountDataQuery;
                String updateModuleQuery = String.format(updateQuery,
                        COLUMN_ACCOUNT_ID, moduleInfo.getAccountId(),
                        COLUMN_MODULE_ID, moduleInfo.getModuleId(),
                        COLUMN_DATA_KEY, moduleInfo.getSettingKey());

                String selectionQuery = String.format(accountDataQuery,
                        COLUMN_ACCOUNT_ID, moduleInfo.getAccountId(),
                        COLUMN_MODULE_ID, moduleInfo.getModuleId(),
                        COLUMN_DATA_KEY, moduleInfo.getSettingKey());
                if (moduleInfo.getModuleId() != PersonalAccountServiceConstants.INVALID_MODULE) {

                    int moduleId = moduleInfo.getModuleId();
                    String dataKey = moduleInfo.getSettingKey();
                    String dataValue = moduleInfo.getSettingValue();
                    int activeAccountId = PersonalAccountManager
                            .getAccountManagerInstance()
                            .getActiveAccountId();
                    String accountDataDetailsInfo = "updateAllSecondPartyAppModuleSettingsUsingTransactions"
                            + " moduleId:" + moduleId + " ;activeAccountId:" + activeAccountId
                            + " ;dataKey:" + dataKey + " ;dataValue:" + dataValue;
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_ACCOUNT_DATA_DETAILS,
                            accountDataDetailsInfo);
                    if (activeAccountId != INVALID_ACCOUNT_ID) {
                        Cursor cursor = mSqLiteDatabase
                                .query(TABLE_NAME_CLOUD_ACCOUNT_DATA, null, selectionQuery,
                                        null, null, null,
                                        null, null);
                        if (cursor != null) {
                            if (!TextUtils.isEmpty(dataValue)) {
                                dataValue = dataValue.replaceAll("'", "\''");
                            }
                            if (cursor.getCount() == EMPTY_CURSOR) {
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_EMPTY_CURSOR);
                                // insert data to account data table

                                insertRowValues += "('" + activeAccountId + "',"
                                        + "'" + moduleId + "',"
                                        + "'" + dataKey + "',"
                                        + "'" + dataValue + "')";
                                insertRowValues += ",";

                            } else {
                                mLogUtility.info(PersonalAccountLogUtilityConstants
                                        .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_NOT_EMPTY_CURSOR);
                                //update account data table
                                String sql = " UPDATE " + TABLE_NAME_CLOUD_ACCOUNT_DATA + " SET "
                                        + COLUMN_DATA_VALUE + " = " + "'" + dataValue + "'" + updateModuleQuery;
                                queryList.add(sql);
                            }
                            cursor.close();

                        } else {
                            mLogUtility.info(PersonalAccountLogUtilityConstants
                                    .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_CURSOR_NULL);
                        }
                    } else {
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_ACCOUNT_DATA_NULL);
                    }
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_INVALID_MODULE);
                }
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_MODULE_INFO_NULL);
            }
        }

        mSqLiteDatabase.beginTransaction();
        String insertSqlQuery = " INSERT INTO " + TABLE_NAME_CLOUD_ACCOUNT_DATA + " ("
                + COLUMN_ACCOUNT_ID + ","
                + COLUMN_MODULE_ID + ","
                + COLUMN_DATA_KEY + ","
                + COLUMN_DATA_VALUE + ") VALUES ";
        try {
            if (insertRowValues.length() > 3) {
                insertRowValues = removeLastChar(insertRowValues);
                insertRowValues += ";";
                String mQuery = insertSqlQuery + insertRowValues;
                SQLiteStatement statement = mSqLiteDatabase.compileStatement(mQuery);
                statement.execute();
            }

            for (String mQuery : queryList) {
                SQLiteStatement statement = mSqLiteDatabase.compileStatement(mQuery);
                statement.execute();
            }
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_SUCCESSFUL);
            mSqLiteDatabase.setTransactionSuccessful();
        } catch (SQLException e) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_NOT_SUCCESSFUL, e.getMessage());
        } finally {
            mSqLiteDatabase.endTransaction();
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_PRO_MANA_UPDATE_CLOUD_MAP_TRANSACTION_END);
        }
        if (clearArrayMapStatus == CLEAR_MAP_SUCCESS) {
            clearCloudAccountData();
        }
    }

    /**
     * @brief generate object of PersonalAccountModuleInfo
     * @param accountId id of account
     * @param moduleId id of a module
     * @param key data key
     * @param value data value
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
