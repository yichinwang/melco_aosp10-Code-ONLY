/**
 * @file      PersonalAccountModel.java
 * @brief     Connect the Model to service and handling  personal account data to
 *            presenter / vice versa
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vijay Anand R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * @brief This class connect the Model to service and handling personal account data
 *        to the presenter / vice versa.
 */
public class PersonalAccountModel implements IPersonalAccountModel, IPersonalAccountObserver {

    /**
     * Constant used to store default widget size.
     */
    private static final String WIDGET_SIZE_H100_W50 = "H100_W50";

    /**
     * Constant for Shortcut Parent Widget Size Log Message
     */
    private static final String WIDGET_SIZE = "WIDGET_SIZE";

    /**
     * Constant for Shortcut Data Log Message
     */
    private static final String PHONE_SHORTCUT_DATA = "PHONE_SHORTCUT_DATA";

    /**
     * Constant used for Shortcut widget size data parsing
     */
    private static final String PHONE_SHORTCUT_WIDGET_SIZE_DATA = "PHONE_SHORTCUT_WIDGET_SIZE_DATA";

    /**
     * Singleton instance for PersonalAccountModel
     */
    private static IPersonalAccountModel sPersonalAccountModel = null;

    /**
     * Instance to hold last viewed tab index.
     */
    private static final String SHORTCUT_DATA = "SHORTCUT_DATA";
    /**
     * Constant for Contact Number Key
     */
    private static final String CONTACT_NUMBER = "CONTACT_NUMBER";
    /**
     * Constant for Contact Type Key
     */
    private static final String CONTACT_TYPE = "CONTACT_TYPE";
    /**
     * Constant for Profile Id Key
     */
    private static final String PROFILE_ID = "PROFILE_ID";
    /**
     * Constant for Device Id Key
     */
    private static final String DEVICE_ID = "DEVICE_ID";
    /**
     *Constant for Contact Id Key
     */
    private static final String CONTACT_ID = "CONTACT_ID";
    /**
     * Constant for Display Name Key
     */
    private static final String DISPLAY_NAME = "DISPLAY_NAME";
    /**
     * Constant for Shortcut Id Log Message
     */
    private static final String SHORTCUT_ID = "SHORTCUT_ID";

    /**
     * Content resolver for Personal account.
     */
    private  ContentResolver mContentResolver;

    /**
     * Instance of Context class.
     */
    private final Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance of PhoneCallbackManagerModel class.
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * Instance to hold last viewed tab index.
     */
    private int mLastViewedTabIndex = PhoneHmiConstants.TAB_ID_DEVICE;

    /**
     * Map used to store widget size against the shortcut id.
     */
    private Map<Integer, String> mWidgetSizeMap = new HashMap<>();

    /**
     * Instance to hold shortcut Datas of current profile.
     */
    private ArrayList<FavoriteContactData> mShortcutData = new ArrayList<>();

    /**
     * @brief Constructor of PersonalAccountModel class
     */
    private PersonalAccountModel(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        if (context != null) {
            mContentResolver = mContext.getContentResolver();
        }
        setListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to add listeners.
     */
    private void setListener() {
        TraceLog.entryLog();
        addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of PersonalAccountModel.
     * @return IPersonalAccountModel : Instance of personal account model
     */
    public static synchronized IPersonalAccountModel getInstance(Context context) {
        TraceLog.entryLog();
        if (sPersonalAccountModel == null) {
            sPersonalAccountModel = new PersonalAccountModel(context);
        }
        TraceLog.exitLog();
        return sPersonalAccountModel;
    }

    /**
     * @brief Method used to set the last viewed tab id.
     * @param lastViewedTabId : Last viewed tab id.
     */
    @Override
    public void setLastViewedTab(int lastViewedTabId) {
        TraceLog.entryLog();
        mLastViewedTabIndex = lastViewedTabId;
        mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_SET_LAST_VIEWED_TAB);
        setPersonalAccountData();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used update shortcut data to profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @param isAdd : represents need to add/remove data from profile
     * @param favoriteContactData : represents the shortcut data
     */
    @Override
    public void updateShortcut(int shortcutId, boolean isAdd, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.UPDATE_SHORTCUT_PROFILE, shortcutId
                + " " + isAdd);
        updateShortCutData(shortcutId, isAdd, favoriteContactData);
        //update widget size only for 10.1L variant and deleted shortcuts.In other situations
        // updating from PhoneShortcutManager.
        if (!isAdd && (PhoneUtilities.getScreenSize(mContext)
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
            updateWidgetSize(shortcutId, isAdd, WIDGET_SIZE_H100_W50);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the last viewed tab id.
     * @return int : return last viewed tab id.
     */
    @Override
    public int getLastViewedTab() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mLastViewedTabIndex : "
                + mLastViewedTabIndex);
        mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_GET_LAST_VIEWED_TAB, mLastViewedTabIndex);
        TraceLog.exitLog();
        return mLastViewedTabIndex;
    }

    /**
     * @brief This method is used to get stored phone data from personal account DB.
     */
    @Override
    public void getPersonalAccountPhoneData() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_GET_PERSONAL_ACCOUNT_PHONE_DATA);
        if (mContentResolver != null) {
            try {
                String personalActUrl = PhoneHmiConstants.PERSONAL_ACT_URL_CONTENT
                        + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                        + PhoneHmiConstants.PERSONAL_ACT_URL_SLASH
                        + PersonalAccountListenerConstants.PATH_PHONE;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "get - personalActUrl : "
                        + personalActUrl);
                mLogUtility.info(PhoneHmiLogIds.PHONE_GET_PERSONAL_ACCOUNT_URL, personalActUrl);
                Uri uri = Uri.parse(personalActUrl);

                try (Cursor personalAccountCursor = mContentResolver.query(uri, null,
                        null,
                        new String[]{PhoneHmiConstants.PERSONAL_ACT_KEY_FOR_LAST_MODE_DATA},
                        null)) {

                    if ((personalAccountCursor != null) && personalAccountCursor.moveToFirst()) {
                        String phoneLastModeData = personalAccountCursor.getString(
                                personalAccountCursor.getColumnIndex(
                                        PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        if (phoneLastModeData != null && !phoneLastModeData.isEmpty()) {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "get - phoneLastModeData"
                                    + phoneLastModeData);
                            mLogUtility.info(PhoneHmiLogIds.PHONE_GET_PERSONAL_ACCOUNT_LAST_MODE_PHONE_DATA,
                                    phoneLastModeData);
                            parseJsonData(phoneLastModeData);
                        } else {
                            mLastViewedTabIndex = PhoneHmiConstants.TAB_ID_DEVICE;
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    "phoneLastModeData is null");
                            mLogUtility.warn(PhoneHmiLogIds.PAM_GPAPD_PHN_LAST_MODE_DATA_NULL);

                        }
                    } else {
                        mLastViewedTabIndex = PhoneHmiConstants.TAB_ID_DEVICE;
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "personalAccountCursor is null");
                        mLogUtility.warn(PhoneHmiLogIds.PAM_GPAPD_PRSNL_ACCNT_CRSR_NULL);
                    }

                }

            } catch (JSONException jsonException) {
                TraceLog.exceptionLog("JsonException : ", jsonException);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "get - ContentResolver is null");
            mLogUtility.warn(PhoneHmiLogIds.PAM_GPAPD_SCONTENT_RESOLVER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to store phone screen data to personal account DB.
     */
    @Override
    public void setPersonalAccountData() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_SET_PERSONAL_ACCOUNT_DATA);
        if (mContentResolver != null) {
            try {
                String personalActUrl = PhoneHmiConstants.PERSONAL_ACT_URL_CONTENT
                        + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                        + PhoneHmiConstants.PERSONAL_ACT_URL_SLASH
                        + PersonalAccountListenerConstants.PATH_PHONE;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "get - personalActUrl : "
                        + personalActUrl);
                mLogUtility.info(PhoneHmiLogIds.PHONE_SET_PERSONAL_ACCOUNT_URL, personalActUrl);
                Uri uri = Uri.parse(personalActUrl);
                String personalActLastModeData = createJsonData();
                ContentValues contentValues = new ContentValues();
                contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                        PhoneHmiConstants.PERSONAL_ACT_KEY_FOR_LAST_MODE_DATA);
                contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE,
                        personalActLastModeData);

                int lastModeDataUpdateResult = mContentResolver.update(uri, contentValues,
                        null, null);
                if (lastModeDataUpdateResult == PhoneHmiConstants.PERSONAL_ACT_INVALID_RESULT_INDEX) {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "setPersonalAccountData:Data update failed");
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setPersonalAccountData:Data update successful");
                }
                TraceLog.exitLog();

            } catch (JSONException jsonException) {
                TraceLog.exceptionLog("JsonException : ", jsonException);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "ContentResolver is null");
            mLogUtility.warn(PhoneHmiLogIds.PAM_SPAD_SCONTENT_RESOLVER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get shortcut data corresponds current profile.
     * @return ArrayList  :  List of shortcut datas
     */
    @Override
    public ArrayList<FavoriteContactData> getPersonalAccountShortcutData() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.GET_SHORTCUTS_FROM_PROFILE, mShortcutData.toString());
        return mShortcutData;
    }

    /**
     * @brief This method is used to synct profile shortcut data to local db.
     */
    @Override
    public synchronized void syncPersonalAccountShortcutData() {
        TraceLog.entryLog();
        //exit if parent  call not from current process
        if (PhoneShortcutManager.getInstance().getProcessId() != android.os.Process.myPid()) {
            return;
        }
        //sync personal account widget size only for 10.1L variant.
        if (PhoneUtilities.getScreenSize(mContext)
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            syncPersonalShortcutWidgetSizeData();
        }
        mShortcutData = new ArrayList<>();
        if (mContentResolver != null) {
            try {
                String personalActUrl = PhoneHmiConstants.PERSONAL_ACT_URL_CONTENT
                        + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                        + PhoneHmiConstants.PERSONAL_ACT_URL_SLASH
                        + PersonalAccountListenerConstants.PATH_PHONE;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "get - personalActUrl : "
                        + personalActUrl);
                mLogUtility.info(PhoneHmiLogIds.PHONE_GET_PERSONAL_ACCOUNT_URL, personalActUrl);
                Uri uri = Uri.parse(personalActUrl);
                try (Cursor personalAccountCursor = mContentResolver.query(uri, null,
                        null,
                        new String[]{SHORTCUT_DATA},
                        null)) {

                    if ((personalAccountCursor != null) && personalAccountCursor.moveToFirst()) {
                        String shortcutData = personalAccountCursor.getString(
                                personalAccountCursor.getColumnIndex(
                                        PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        if (shortcutData != null && !shortcutData.isEmpty()) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "get - " + SHORTCUT_DATA
                                  + PhoneStringConstants.EMPTY_DEVICE_STATUS  + shortcutData);
                            mLogUtility.info(PhoneHmiLogIds.DATA_RETRIEVED_FROM_PROFILE, shortcutData);
                            mShortcutData = parseShortcutData(shortcutData);
                            PhoneShortcutManager.getInstance().onPersonalAccountDataDownloaded(mShortcutData);
                        } else {
                            mLogUtility.warn(PhoneHmiLogIds.RETRIEVED_SHORTCUT_DATA_NULL);
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    SHORTCUT_DATA + " is null");
                            //intimate shortcut manager with empty list
                            PhoneShortcutManager.getInstance().onPersonalAccountDataDownloaded(new ArrayList<>());
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "personalAccountCursor is null");
                        mLogUtility.warn(PhoneHmiLogIds.PERSONAL_ACCOUNT_CURSOR_NULL);
                        //intimate shortcut manager with empty list
                        PhoneShortcutManager.getInstance().onPersonalAccountDataDownloaded(new ArrayList<>());
                    }

                }

            } catch (JSONException jsonException) {
                TraceLog.exceptionLog("JSONException : ", jsonException);
                mLogUtility.error(PhoneHmiLogIds.PERSONAL_ACC_JSON_EXCEPTION, jsonException.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "get - ContentResolver is null");
            mLogUtility.warn(PhoneHmiLogIds.PERSONAL_ACCOUNT_CONTECT_RESOLVER_IS_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief This method is used to sync profile shortcut widget size data.
     */
    private void syncPersonalShortcutWidgetSizeData() {
        TraceLog.entryLog();
        mWidgetSizeMap = new HashMap<>();
        if (mContentResolver != null) {
            try {
                String personalActUrl = PhoneHmiConstants.PERSONAL_ACT_URL_CONTENT
                        + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                        + PhoneHmiConstants.PERSONAL_ACT_URL_SLASH
                        + PersonalAccountListenerConstants.PATH_PHONE;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "get - personalActUrl : "
                        + personalActUrl);
                mLogUtility.info(PhoneHmiLogIds.PHONE_GET_PERSONAL_ACCOUNT_URL_SPSWSD, personalActUrl);
                Uri uri = Uri.parse(personalActUrl);
                try (Cursor personalAccountCursor = mContentResolver.query(uri, null,
                        null,
                        new String[]{WIDGET_SIZE},
                        null)) {
                    if ((personalAccountCursor != null) && personalAccountCursor.moveToFirst()) {
                        String widgetSizeData = personalAccountCursor.getString(
                                personalAccountCursor.getColumnIndex(
                                        PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                        if (widgetSizeData != null && !widgetSizeData.isEmpty()) {
                            mLogUtility.info(PhoneHmiLogIds.DATA_RETRIEVED_FROM_PROFILE_SPSWSD, widgetSizeData);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "widgetsize data retrieved " + widgetSizeData);
                            parseShortcutWidgetSizeData(widgetSizeData);
                        } else {
                            mLogUtility.warn(PhoneHmiLogIds.RETRIEVED_SHORTCUT_DATA_NULL_SPSWSD);
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                    WIDGET_SIZE + " is null");
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "personalAccountCursor is null");
                        mLogUtility.warn(PhoneHmiLogIds.PERSONAL_ACCOUNT_CURSOR_NULL_SPSWSD);
                    }

                }
            } catch (JSONException jsonException) {
                TraceLog.exceptionLog("JSONException : ", jsonException);
                mLogUtility.error(PhoneHmiLogIds.PERSONAL_ACC_JSON_EXCEPTION_SPSWSD, jsonException.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "get - ContentResolver is null");
            mLogUtility.warn(PhoneHmiLogIds.PERSONAL_ACCOUNT_CONTECT_RESOLVER_IS_NULL_SPSWSD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to parse Json object data in to map of shortcut ids and its widget size.
     * @param widgetSizeData : Data which retrieved from profile
     * @throws JSONException : Throws Json Exception
     */
    private void parseShortcutWidgetSizeData(String widgetSizeData) throws JSONException {
        TraceLog.entryLog();
        mWidgetSizeMap = new HashMap<>();
        JSONObject mainObj = new JSONObject(widgetSizeData);
        JSONArray jsonArray = mainObj.getJSONArray(
                PHONE_SHORTCUT_WIDGET_SIZE_DATA);
        try {
            if (jsonArray != null && jsonArray.length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "jsonArray size" + jsonArray.length());
                for (int i = PhoneHmiConstants.CONSTANT_ZERO; i < jsonArray.length(); i++) {
                    if (jsonArray.getString(i) != null) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        mWidgetSizeMap.put(jsonObject.getInt(SHORTCUT_ID),
                                jsonObject.getString(WIDGET_SIZE));
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "jsonArray is null / empty");
                mLogUtility.warn(PhoneHmiLogIds.PROFILE_UPDATION_JAE);
            }
        } catch (ClassCastException classCastException) {
            TraceLog.exceptionLog("ClassCastException : ", classCastException);
            mLogUtility.warn(PhoneHmiLogIds.PROFILE_UPDATION_CCE);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method is used update shortcut data to profile.
     * @param id : represents corresponding shortcut id.
     * @param isAdd : represents need to add/remove data from profile
     * @param favoriteContactData : represents the shortcut data
     */
    private void updateShortCutData(int id, boolean isAdd, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_SET_PERSONAL_ACCOUNT_DATA);
        if (mContentResolver != null) {
            String personalActUrl = PhoneHmiConstants.PERSONAL_ACT_URL_CONTENT
                    + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                    + PhoneHmiConstants.PERSONAL_ACT_URL_SLASH
                    + PersonalAccountListenerConstants.PATH_PHONE;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "get - personalActUrl : "
                    + personalActUrl);
            Uri uri = Uri.parse(personalActUrl);

            //update new data with existing list
            String shortcutData = (isAdd ? addShortcutData(id, favoriteContactData) : removeShortcutData(id));
            ContentValues contentValues = new ContentValues();
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                    SHORTCUT_DATA);
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE,
                    shortcutData);
            //update final list to account
            int shortcutDataUpdateResult = mContentResolver.update(uri, contentValues,
                    null, null);
            if (shortcutDataUpdateResult == PhoneHmiConstants.PERSONAL_ACT_INVALID_RESULT_INDEX) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, SHORTCUT_DATA + " update failed");
                mLogUtility.warn(PhoneHmiLogIds.PROFILE_UPDATION_FAILED, shortcutData);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, SHORTCUT_DATA + " update successful");
                mLogUtility.info(PhoneHmiLogIds.PROFILE_UPDATION_SUCCESS, shortcutData);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "ContentResolver is null");
        }
        TraceLog.exitLog();
    }



    /**
     * @brief This method is used update widget size of shotcut data.
     * @param id : represents corresponding shortcut id.
     * @param isAdd : represents need to add/remove data from profile
     * @param size : represents the size of widget size
     */
    @Override
    public void updateWidgetSize(int id, boolean isAdd, String size) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.UPDATE_WIDGET_SIZE);
        if (mContentResolver != null) {
            String personalActUrl = PhoneHmiConstants.PERSONAL_ACT_URL_CONTENT
                    + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                    + PhoneHmiConstants.PERSONAL_ACT_URL_SLASH
                    + PersonalAccountListenerConstants.PATH_PHONE;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "get - personalActUrl : "
                    + personalActUrl);
            final Uri uri = Uri.parse(personalActUrl);
            String currentWidgetSize = mWidgetSizeMap.get(id);
            if (currentWidgetSize != null && currentWidgetSize.equals(size)) {
                //do nothing
                mLogUtility.info(PhoneHmiLogIds.WSS_EXIT, currentWidgetSize);
                return;
            }
            //update widget size with existing list
            String shortcutSize = isAdd ? createWidgetSizeJsonData(id, size) : removeWidgetSizeJsonData(id);
            ContentValues contentValues = new ContentValues();
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                    WIDGET_SIZE);
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE,
                    shortcutSize);
            //update final list to account
            int shortcutDataUpdateResult = mContentResolver.update(uri, contentValues,
                    null, null);
            if (shortcutDataUpdateResult == PhoneHmiConstants.PERSONAL_ACT_INVALID_RESULT_INDEX) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, WIDGET_SIZE + " update failed");
                mLogUtility.warn(PhoneHmiLogIds.UPDATE_WIDGET_SIZE_FAILED, shortcutSize);
            } else {
                mLogUtility.info(PhoneHmiLogIds.UPDATE_WIDGET_SIZE_SUCCESS, shortcutSize);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "ContentResolver is null at updateWidgetSize");
            mLogUtility.warn(PhoneHmiLogIds.UPDATE_WIDGET_SIZE_CRN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used get widget size from profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @return String  : represents the widget size
     */
    @Override
    public String readWidgetSizeFromProfile(int shortcutId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWidgetSizeMap.get(shortcutId);
    }

    /**
     * @brief This method is used to remove shortcutid from widgetsize map.
     * @param id : Represents Shortcut ID
     * @return  String : represents the manipulated updating string
     */
    private String removeWidgetSizeJsonData(Integer id) {
        TraceLog.entryLog();
        JSONObject jsonObj = new JSONObject();
        try {
            mWidgetSizeMap.remove(id);
            JSONArray jsonArr = new JSONArray();
            for (Map.Entry<Integer, String> entry : mWidgetSizeMap.entrySet()) {
                mLogUtility.info(PhoneHmiLogIds.PA_REMOVE_WIDGET_SIZE_JSON, entry.getKey() + ":" + entry.getValue());
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(SHORTCUT_ID, entry.getKey());
                jsonObject.put(WIDGET_SIZE, entry.getValue());
                jsonArr.put(jsonObject);
            }
            jsonObj.put(PHONE_SHORTCUT_WIDGET_SIZE_DATA, jsonArr);
        } catch (JSONException e) {
            TraceLog.exceptionLog("JsonException : ", e);
            mLogUtility.error(PhoneHmiLogIds.PERSONAL_ACC_RWSJD_JSON_EXCEPTION);
        }
        String widgetSize = jsonObj.toString();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "widgetSize : "
                + widgetSize);
        mLogUtility.info(PhoneHmiLogIds.PROFILE_WIDGET_SIZE_REMOVING_DATA, widgetSize);
        TraceLog.exitLog();
        return widgetSize;
    }

    /**
     * @brief This method is used to add new shortcutid to widgetsize map.
     * @param id : Represents Shortcut ID
     * @return  String : represents the manipulated updating string
     */
    private String createWidgetSizeJsonData(int id, String size) {
        TraceLog.entryLog();
        JSONObject jsonObj = new JSONObject();
        try {
            mWidgetSizeMap.put(id, size);
            JSONArray jsonArr = new JSONArray();
            for (Map.Entry<Integer, String> entry : mWidgetSizeMap.entrySet()) {
                mLogUtility.info(PhoneHmiLogIds.PA_CREATE_WIDGET_SIZE_JSON, entry.getKey() + ":" + entry.getValue());
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(SHORTCUT_ID, entry.getKey());
                jsonObject.put(WIDGET_SIZE, entry.getValue());
                jsonArr.put(jsonObject);
            }
            jsonObj.put(PHONE_SHORTCUT_WIDGET_SIZE_DATA, jsonArr);
        } catch (JSONException e) {
            TraceLog.exceptionLog("JsonException : ", e);
            mLogUtility.error(PhoneHmiLogIds.PERSONAL_ACC_CWSJD_JSON_EXCEPTION);
        }
        String widgetSize = jsonObj.toString();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "widgetSize : "
                + widgetSize);
        mLogUtility.info(PhoneHmiLogIds.PROFILE_WIDGET_SIZE_UPDATING_DATA, widgetSize);
        TraceLog.exitLog();
        return widgetSize;
    }

    /**
     * @brief This method is used to create string data to remove shortcut .
     * @return  String : represents the manipulated updating string
     */
    private String removeShortcutData(int id) {
        TraceLog.entryLog();
        JSONObject jsonObj = new JSONObject();
        try {
            for (FavoriteContactData favoriteContactData : new ArrayList<>(mShortcutData)) {
                if (Integer.parseInt(favoriteContactData.getShortcutId()) == id) {
                    mShortcutData.remove(favoriteContactData);
                    break;
                }
            }
            JSONArray jsonArr = new JSONArray();
            for (FavoriteContactData favoriteContactData : mShortcutData) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(CONTACT_NUMBER, favoriteContactData.getContactNumber());
                jsonObject.put(CONTACT_TYPE, favoriteContactData.getContactType());
                jsonObject.put(PROFILE_ID, favoriteContactData.getProfileId());
                jsonObject.put(DEVICE_ID, favoriteContactData.getDeviceId());
                jsonObject.put(CONTACT_ID, favoriteContactData.getContactId());
                jsonObject.put(DISPLAY_NAME, favoriteContactData.getDisplayName());
                jsonObject.put(SHORTCUT_ID, favoriteContactData.getShortcutId());
                jsonArr.put(jsonObject);
            }
            jsonObj.put(PHONE_SHORTCUT_DATA, jsonArr);
        } catch (JSONException e) {
            TraceLog.exceptionLog("JsonException : ", e);
            mLogUtility.error(PhoneHmiLogIds.PERSONAL_ACC_REMOVE_SHORTCUTS_JSON_EXCEPTION);
        }
        String shortcuts = jsonObj.toString();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "shortcuts : "
                + shortcuts);
        mLogUtility.info(PhoneHmiLogIds.PROFILE_DELETION_UPDATING_DATA, shortcuts);
        TraceLog.exitLog();
        return shortcuts;
    }

    /**
     * @brief This method is used to create string data to add shortcut .
     * @param id : Represents Shortcut ID
     * @param shortcutData : Represents corresponding shortcut data.
     * @return  String : represents the manipulated updating string
     */
    private String addShortcutData(int id, FavoriteContactData shortcutData) {
        TraceLog.entryLog();
        JSONObject jsonObj = new JSONObject();
        try {
            for (FavoriteContactData favoriteContactData : new ArrayList<>(mShortcutData)) {
                if (Integer.parseInt(favoriteContactData.getShortcutId()) == id) {
                    mShortcutData.remove(favoriteContactData);
                    break;
                }
            }
            mShortcutData.add(shortcutData);
            JSONArray jsonArr = new JSONArray();
            for (FavoriteContactData favoriteContactData : mShortcutData) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(CONTACT_NUMBER, favoriteContactData.getContactNumber());
                jsonObject.put(CONTACT_TYPE, favoriteContactData.getContactType());
                jsonObject.put(PROFILE_ID, favoriteContactData.getProfileId());
                jsonObject.put(DEVICE_ID, favoriteContactData.getDeviceId());
                jsonObject.put(CONTACT_ID, favoriteContactData.getContactId());
                jsonObject.put(DISPLAY_NAME, favoriteContactData.getDisplayName());
                jsonObject.put(SHORTCUT_ID, favoriteContactData.getShortcutId());
                jsonArr.put(jsonObject);
            }
            jsonObj.put(PHONE_SHORTCUT_DATA, jsonArr);
        } catch (JSONException e) {
            TraceLog.exceptionLog("JsonException : ", e);
            mLogUtility.error(PhoneHmiLogIds.PERSONAL_ACC_ADD_SHORTCUTS_JSON_EXCEPTION);
        }
        String shortcuts = jsonObj.toString();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "shortcuts : "
                + shortcuts);
        mLogUtility.info(PhoneHmiLogIds.PROFILE_ADDITION_UPDATING_DATA, shortcuts);
        TraceLog.exitLog();
        return shortcuts;
    }



    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public synchronized void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        if (PhoneShortcutManager.getInstance().getProcessId()  != android.os.Process.myPid()) {
            return;
        }
        mShortcutData = new ArrayList<>();
        mWidgetSizeMap = new HashMap<>();
        PhoneShortcutManager.getInstance().onPersonalAccountChanged();
        mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_STATUS, updateStatus);
        getPersonalAccountPhoneData();
        syncPersonalAccountShortcutData();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to parse Json object data in to tab value and screen value.
     * @param lastModeData : Data which contacts last viewed tab and screen details.
     * @throws JSONException : Throws Json Exception
     */
    private void parseJsonData(String lastModeData) throws JSONException {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_LAST_MODE_DATA, lastModeData);
        JSONObject jsonObject = new JSONObject(lastModeData);
        JSONArray jsonArray = jsonObject.getJSONArray(
                PhoneHmiConstants.PERSONAL_ACT_KEY_FOR_LAST_MODE_DATA);

        try {
            if (jsonArray != null && jsonArray.length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "jsonArray size" + jsonArray.length());
                mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_JSON_ARRAY_SIZE, jsonArray.length());

                if (jsonArray.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO) != null) {
                    mLastViewedTabIndex = Integer.parseInt(
                            jsonArray.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO).toString());
                } else {
                    // If Db value is null then we are setting last tab index to Devices Tab(3).
                    mLastViewedTabIndex = PhoneHmiConstants.TAB_ID_DEVICE;
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "parseJson Tab:" + mLastViewedTabIndex);
                mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_PARSE_JSON_TAB_ID, mLastViewedTabIndex);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "jsonArray is null / empty");
                mLogUtility.warn(PhoneHmiLogIds.PAM_PJD_JSON_ARRAY_NULL);
            }

        } catch (ClassCastException classCastException) {
            TraceLog.exceptionLog("ClassCastException : ", classCastException);
            mLogUtility.error(PhoneHmiLogIds.PERSONAL_ACC_CLASS_CAST_EXCEPTION);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to parse Json object data in to list of shortcuts.
     * @param shortcutData : Data which retrieved from profile
     * @return ArrayList  :  represents the parsed shortcut data list
     * @throws JSONException : Throws Json Exception
     */
    private ArrayList<FavoriteContactData> parseShortcutData(String shortcutData) throws JSONException {
        TraceLog.entryLog();
        ArrayList<FavoriteContactData> shortCutData = new ArrayList<>();
        JSONObject mainObj = new JSONObject(shortcutData);
        JSONArray jsonArray = mainObj.getJSONArray(
                PHONE_SHORTCUT_DATA);
        try {
            if (jsonArray != null && jsonArray.length() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "jsonArray size" + jsonArray.length());
                for (int i = PhoneHmiConstants.CONSTANT_ZERO; i < jsonArray.length(); i++) {
                    if (jsonArray.getString(i) != null) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        FavoriteContactData favoriteContactData = new FavoriteContactData();
                        favoriteContactData.setContactNumber(jsonObject.getString(CONTACT_NUMBER));
                        favoriteContactData.setContactType(Integer.parseInt(jsonObject.getString(CONTACT_TYPE)));
                        favoriteContactData.setProfileId(jsonObject.getString(PROFILE_ID));
                        favoriteContactData.setDeviceId(jsonObject.getString(DEVICE_ID));
                        favoriteContactData.setContactId(Integer.parseInt(jsonObject.getString(CONTACT_ID)));
                        favoriteContactData.setDisplayName(jsonObject.getString(DISPLAY_NAME));
                        favoriteContactData.setShortcutId(jsonObject.getString(SHORTCUT_ID));
                        favoriteContactData.setIsShortCut(true);
                        shortCutData.add(favoriteContactData);
                    }
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "jsonArray is null / empty");
            }
        } catch (ClassCastException classCastException) {
            TraceLog.exceptionLog("ClassCastException : ", classCastException);
        }
        TraceLog.exitLog();
        return shortCutData;
    }

    /**
     * @brief This method is used to convert last mode data in to Json object and then convert in
     *        to string value.
     * @return String : Returns last mode data as String.
     */
    private String createJsonData() throws JSONException {
        TraceLog.entryLog();
        JSONObject jsonObj = new JSONObject();

        JSONArray jsonArr = new JSONArray();
        jsonArr.put(getLastViewedTab());

        String lastModeData;
        jsonObj.put(PhoneHmiConstants.PERSONAL_ACT_KEY_FOR_LAST_MODE_DATA, jsonArr);
        lastModeData = jsonObj.toString();

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "lastModeData : "
                + lastModeData);
        mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_JSON_LAST_MODE_DATA, lastModeData);
        TraceLog.exitLog();
        return lastModeData;
    }

    /**
     * @brief Function used to add listener of CallbackManager.
     */
    public void addListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_PERSONAL_ACCOUNT_CHANGE,
                this);
        TraceLog.exitLog();
    }


}
