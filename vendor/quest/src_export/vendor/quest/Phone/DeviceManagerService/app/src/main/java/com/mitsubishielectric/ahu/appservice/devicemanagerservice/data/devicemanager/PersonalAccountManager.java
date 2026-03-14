/**
 * @file        PersonalAccountManager.java
 * @brief       Class handles personal account connection functionality
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vijay Anand R
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Class handles personal account connection functionality
 */
public class PersonalAccountManager extends IPersonalAccountListener.Stub {

    /**
     * Constant for repeating literal 'Bind success'.
     */
    private static final String PAM_BIND_SUCCESS = "Bind success";

    /**
     * Constant for repeating literal 'Bind un success'.
     */
    private static final String PAM_BIND_UNSUCCESS = "Bind un success";

    /**
     * Constant for repeating literal 'Data update failed'.
     */
    private static final String PAM_DATA_UPD_FAIL = "Data update failed";

    /**
     * Constant for repeating literal 'Data update successful'.
     */
    private static final String PAM_DATA_UPD_SUC = "Data update successful";

    /**
     * Contant for device manager shared preference name
     */
    private static final String DEVICE_MANAGER_PREFERENCE = "DeviceManagerPreference";

    /**
     * Contant for last mode data key
     */
    private static final String LAST_MODE_DATA = "lastModeData";

    /**
     * Content resolver for Personal account.
     */
    private static ContentResolver sContentResolver;

    /**
     * Instance of Context class.
     */
    private final Context mContext;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of {@link IPersonalAccountListenerService}
     */
    private IPersonalAccountListenerService mIPersonalAccountListenerService;

    /**
     * Instance of {@link PersonalAccountServiceConnection}
     */
    private PersonalAccountServiceConnection mPersonalAccountServiceConnection;

    /**
     * Instance of IDeviceListCallbacks
     */
    private IPersonalAccountCallbacks mPersonalAccountCallbacks;

    /**
     * @brief Constructor of PersonalAccountManager class
     * @param personalAccountCallbacks : Holds personalAccountCallbacks instance.
     * @param context context : Holds current context instance.
     */
    public PersonalAccountManager(IPersonalAccountCallbacks personalAccountCallbacks,
                                  Context context) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mContext = context;
        if (mContext != null) {
            sContentResolver = mContext.getContentResolver();
            bindPersonalAccountService(mContext);
            mPersonalAccountCallbacks = personalAccountCallbacks;
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Context is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.PAM_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to bind to personal account service.
     * @param context : Holds current application context.
     */
    private void bindPersonalAccountService(Context context) {
        TraceLog.entryLog();
        try {
            mPersonalAccountServiceConnection = new PersonalAccountServiceConnection();
            Intent profileServiceIntent = new Intent();
            profileServiceIntent.setAction(PersonalAccountListenerConstants.SERVICE_BIND_ACTION);
            profileServiceIntent.setClassName(PersonalAccountListenerConstants
                            .PROFILE_SERVICE_PACKAGE_NAME,
                    PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                            + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
            profileServiceIntent.putExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                    PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);

            boolean bindResult = context.bindService(profileServiceIntent,
                    mPersonalAccountServiceConnection, Context.BIND_AUTO_CREATE);

            if (bindResult) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PAM_BIND_SUCCESS);
                mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_BIND_SUCCESS,
                        PAM_BIND_SUCCESS, PAM_BIND_SUCCESS);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PAM_BIND_UNSUCCESS);
                mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_BIND_UNSUCCESS,
                        PAM_BIND_UNSUCCESS, PAM_BIND_UNSUCCESS);
            }
        } catch (SecurityException securityException) {
            TraceLog.exceptionLog("SecurityException : ", securityException);
            mLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_SECURITY_EXCEPTION,
                    securityException.getMessage(), "SecurityException : " + securityException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to retrieve stored devices data from Personal Account DB.
     * @return List&lt;String&gt; : List which holds favorite device id retrieved from DB.
     * @throws JSONException : This methods throws JSON exception.
     */
    public List<String> getPersonalAccountDeviceData() throws JSONException {
        TraceLog.entryLog();
        List<String> favoriteList = new ArrayList<>();

        //Add null check for ContentResolver as part of crash isue fix.
        if (sContentResolver != null) {
            String personalActUrl = DeviceServiceConstants.PERSONAL_ACT_URL_CONTENT
                    + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                    + DeviceServiceConstants.PERSONAL_ACT_URL_SLASH
                    + PersonalAccountListenerConstants.PATH_PHONE;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "get - personalActUrl : "
                    + personalActUrl);
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_GET_PERSONAL_ACCOUNT_URL,
                    personalActUrl, "get - personalActUrl : "
                            + personalActUrl);
            Uri uri = Uri.parse(personalActUrl);


            Cursor personalAccountCursor = sContentResolver.query(uri, null, null,
                    new String[]{DeviceServiceConstants.PERSONAL_ACT_KEY_FOR_FAV_DATA},
                    null);

            if ((personalAccountCursor != null) && (personalAccountCursor.moveToFirst())) {
                String favDataValue = personalAccountCursor.getString(
                        personalAccountCursor.getColumnIndex(
                                PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                if (favDataValue != null) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "get - favDataValue : "
                            + favDataValue);
                    mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_GET_FAV_DATA_VALUE,
                            favDataValue, "get - favDataValue : "
                                    + favDataValue);
                    favoriteList = parseJsonData(favDataValue);
                } else {
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            "get - favDataValue is null");
                    mLogUtility.warn(DeviceManagerServiceLogIds.PAM_GPADD_FAVDATA_VALUE_NULL);
                }
                personalAccountCursor.close();
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "get - personalAccountCursor is null");
                mLogUtility.warn(DeviceManagerServiceLogIds.PAM_GPADD_GET_PERSONAL_ACCOUNT_CURSOR_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "get - ContentResolver is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.PAM_GPADD_CONTENT_RESOLVER_NULL);
        }

        TraceLog.exitLog();
        return favoriteList;
    }

    /**
     * @brief Method to update devices data to Personal account db.
     * @param favoriteList : List which holds the favorite devices.
     */
    public void setPersonalAccountDeviceData(List<String> favoriteList) throws JSONException {
        TraceLog.entryLog();
        //Add null check for ContentResolver as part of crash isue fix.
        if (sContentResolver != null) {
            String personalActFavData = createJsonData(favoriteList);

            String personalActUrl = DeviceServiceConstants.PERSONAL_ACT_URL_CONTENT
                    + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                    + DeviceServiceConstants.PERSONAL_ACT_URL_SLASH
                    + PersonalAccountListenerConstants.PATH_PHONE;
            Uri uri = Uri.parse(personalActUrl);
            ContentValues contentValues = new ContentValues();
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                    DeviceServiceConstants.PERSONAL_ACT_KEY_FOR_FAV_DATA);
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, personalActFavData);

            int favDataUpdateResult = sContentResolver.update(uri, contentValues,
                    null, null);
            if (favDataUpdateResult == DeviceServiceConstants.PERSONAL_ACT_INVALID_RESULT_INDEX) {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, PAM_DATA_UPD_FAIL);
                mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_DATA_UPDATE_FAILED,
                        PAM_DATA_UPD_FAIL, PAM_DATA_UPD_FAIL);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, PAM_DATA_UPD_SUC);
                mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_DATA_UPDATE_SUCCESS,
                        PAM_DATA_UPD_SUC, PAM_DATA_UPD_SUC);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "ContentResolver is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.PAM_SPADD_CONTENT_RESOLVER_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set Last active state
     * @param deviceId :  Device address
     * @param profile : connected/disconnected profile
     * @param state : Connected or disconnected
     * @param connectionType :  Connection type of the device
     * @param activeCapability : Active capability of the device
     * @throws JSONException : Json exception will be thrown
     */
    public void setLastActiveState(int deviceId, int profile, int state, int connectionType,
                                   String activeCapability) throws JSONException {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.PAM_SET_LAST_ACTIVE_STATE,
                new Integer[]{deviceId, profile, state, connectionType});
        mLogUtility.info(DeviceManagerServiceLogIds.PAM_SET_LAST_ACTIVE_STATE_CAPABILITY, activeCapability);
        String lastActiveJsonData = createJsonDataForLastActiveState(deviceId, profile, state, connectionType,
                activeCapability);
        SharedPreferences sharedpreferences = mContext
                .getSharedPreferences(DEVICE_MANAGER_PREFERENCE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedpreferences.edit();
        editor.putString(LAST_MODE_DATA, lastActiveJsonData);
        editor.apply();
        TraceLog.exitLog();
    }

    /**
     * @brief Clear last active state data
     */
    public void clearLastActiveState() {
        mLogUtility.info(DeviceManagerServiceLogIds.PAM_CLEAR_LAST_ACTIVE_STATE);
        SharedPreferences sharedpreferences = mContext.getSharedPreferences(
                DEVICE_MANAGER_PREFERENCE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedpreferences.edit();
        editor.remove(LAST_MODE_DATA);
        editor.apply();
    }


    /**
     * @brief Method to retrieve the
     * @return List&lt;String&gt; : List which holds favorite device id retrieved from DB.
     * @throws JSONException : This methods throws JSON exception.
     */
    public Map<String, Object> getLastActiveState() {
        TraceLog.entryLog();
        SharedPreferences sharedpreferences = mContext
                .getSharedPreferences(DEVICE_MANAGER_PREFERENCE, Context.MODE_PRIVATE);
        Map<String, Object> lastActiveStateMap = new HashMap<>();
        try {
            lastActiveStateMap = parseLastActiveStateJson(sharedpreferences.getString(LAST_MODE_DATA,
                    DeviceServiceConstants.CONST_EMPTY));
        } catch (JSONException jsonException) {
            TraceLog.exceptionLog("Exception in getLastActiveState ", jsonException);
        }
        TraceLog.exitLog();
        return lastActiveStateMap;
    }

    /**
     * @brief Method used to convert favorite list in Json object and then Json object to string
     * @param favoriteList : List which holds current favorite data.
     * @return String : Returns Favorite data value as string.
     * @throws JSONException : Throws JSON Exception
     */
    private String createJsonData(List<String> favoriteList) throws JSONException {
        TraceLog.entryLog();
        String favoriteData = "";
        JSONArray jsonArr = new JSONArray();
        JSONObject jsonObj = new JSONObject();
        if (favoriteList != null
                && favoriteList.size() > DeviceServiceConstants.DEFAULT_INDEX_ZERO) {
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_SET_FAVORITE_LIST,
                    favoriteList.toString());
            for (int index = DeviceServiceConstants.DEFAULT_INDEX_ZERO;
                 index < favoriteList.size(); index++) {
                jsonArr.put(favoriteList.get(index));
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "length" + jsonArr.length());
        }
        jsonObj.put(DeviceServiceConstants.PERSONAL_ACT_KEY_FOR_FAV_DATA, jsonArr);
        favoriteData = jsonObj.toString();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "favoriteData : "
                + favoriteData);
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_FAVORITE_DATA,
                favoriteData, "favoriteData : "
                        + favoriteData);
        TraceLog.exitLog();
        return favoriteData;
    }

    /**
     * @brief Method used to convert last active state data to json object
     * @param deviceId : device id of the device
     * @param profile : Profile of the connected/disconnected device
     * @param status : Status Connected /disconnected
     * @param activeCapability : Last active capability of the device
     * @return String : Returns Last active state data value as string.
     * @throws JSONException : Throws JSON Exception
     */
    private String createJsonDataForLastActiveState(int deviceId, int profile, int status,
                                                    int connectionType, String activeCapability) throws JSONException {
        TraceLog.entryLog();
        JSONObject jsonObj = new JSONObject();
        jsonObj.put(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID, deviceId);
        jsonObj.put(DeviceServiceConstants.COLUMN_PROFILE, profile);
        jsonObj.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE, status);
        jsonObj.put(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE, connectionType);
        jsonObj.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY, activeCapability);
        String lastActiveStateData = jsonObj.toString();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "LastActiveStateData : "
                + lastActiveStateData);
        TraceLog.exitLog();
        return lastActiveStateData;
    }

    /**
     * @brief This method is used to parse Json object data in to favorite list.
     * @param favoriteData : Favorite data retrieved from personal account DB
     * @return List&lt;String&gt; : List which holds favorite device id retrieved from DB.
     * @throws JSONException : Throws Json Exception
     */
    private List<String> parseJsonData(String favoriteData) throws JSONException {
        TraceLog.entryLog();
        List<String> favoriteList = new ArrayList<>();
        if (favoriteData != null && !favoriteData.isEmpty()) {
            JSONObject jsonObject = new JSONObject(favoriteData);
            JSONArray jsonArray = jsonObject.getJSONArray(
                    DeviceServiceConstants.PERSONAL_ACT_KEY_FOR_FAV_DATA);

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "jsonArray size" + jsonArray.length());

            for (int i = DeviceServiceConstants.DEFAULT_INDEX_ZERO; i < jsonArray.length(); i++) {
                favoriteList.add(jsonArray.get(i).toString());
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "favoriteList size" + favoriteList.size() + " : "
                            + favoriteList.toString());
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_GET_FAVORITE_LIST,
                    favoriteList.toString());
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_FAVORITE_LIST_SIZE,
                    favoriteList.size(), "favoriteList size" + favoriteList.size());
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                    "favoriteData is null / empty");
            mLogUtility.warn(DeviceManagerServiceLogIds.PAM_PJD_FAVORITE_DATA_NULL);
        }
        TraceLog.exitLog();
        return favoriteList;
    }


    /**
     * @brief This method is used to parse Json object data in to last mode map.
     * @param lastActiveStateData : Last active state data retrieved from personal account DB
     * @return Map: Map which holds all the attributes in last active state
     * @throws JSONException : Throws Json Exception
     */
    private Map<String, Object> parseLastActiveStateJson(String lastActiveStateData) throws JSONException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "lastActiveStateData = " + lastActiveStateData);
        Map<String, Object> lastActiveStateMap = new HashMap<>();
        if (lastActiveStateData != null && !lastActiveStateData.isEmpty()) {
            JSONObject jsonObject = new JSONObject(lastActiveStateData);

            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_PROFILE,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_PROFILE));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE,
                    jsonObject.getInt(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE));
            lastActiveStateMap.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY,
                    jsonObject.getString(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY));

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "lastActiveStateMap = " + lastActiveStateMap);

        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                    "favoriteData is null / empty");
        }
        TraceLog.exitLog();
        return lastActiveStateMap;
    }


    /**
     * @brief Method triggered when user profile changes.
     * @param updateStatus : Variable to indicate the status of update.
     * @throws RemoteException : Remote Exception
     */
    @Override
    public void notifyPersonalAccountChange(int updateStatus) throws RemoteException {
        TraceLog.entryLog();

        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "notifyPersonalAccountChange :"
                + updateStatus);
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_UPDATE_STATUS,
                updateStatus, "notifyPersonalAccountChange :"
                        + updateStatus);

        if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING) {
            //do nothing.
        } else if (updateStatus
                == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_ACCOUNT_HMI
                || updateStatus
                == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_MEMORY_SEAT
                || updateStatus
                == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETION
                || updateStatus
                == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL
                || updateStatus
                == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET) {
            mPersonalAccountCallbacks.notifyPersonalAccountChanged(updateStatus);
        } else {
            //Do nothing.
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This class handles the personal account service Connection callbacks.
     */
    private class PersonalAccountServiceConnection implements ServiceConnection {

        /**
         * @brief This function is called when a connection to the Service has been established,
         *        with the of the communication channel to the Service.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel,
         *                    which you can now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mIPersonalAccountListenerService =
                    IPersonalAccountListenerService.Stub.asInterface(service);
            try {
                mIPersonalAccountListenerService.registerCallBack(PersonalAccountManager.this);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("RemoteException : ", remoteException);
                mLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_PERSONAL_ACCOUNT_MANAGER_ON_SERVICE_CONNECTED_EXCEPTION,
                        remoteException.getMessage(),
                        "RemoteException : " + remoteException.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mIPersonalAccountListenerService = null;
            TraceLog.exitLog();
        }
    }
}