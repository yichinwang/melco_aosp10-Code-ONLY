/**
 * @file        PersonalAccountManager.java
 * @brief       This file is used to handle personal account connection functionality.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar.A.V
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class is used to handle personal account connection functionality.
 */
public class PersonalAccountManager extends IPersonalAccountListener.Stub {

    /**
     * Content resolver for Personal account.
     */
    private ContentResolver mContentResolver;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of Context class.
     */
    private final Context mContext;

    /**
     * Instance of {@link IPersonalAccountListenerService}
     */
    private IPersonalAccountListenerService mIPersonalAccountListenerService;

    /**
     * Instance of IPersonalAccountCallBacks
     */
    private IPersonalAccountCallBacks mPersonalAccountCallbacks;

    /**
     * @breif Constructor used to initialize objects.
     * @param context : represents the current context.
     * @param personalAccountCallBacks : represents IPersonalAccountCallBacks.
     */
    public PersonalAccountManager(Context context, IPersonalAccountCallBacks personalAccountCallBacks) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        mContext = context;
        if (mContext != null) {
            mContentResolver = mContext.getContentResolver();
            mPersonalAccountCallbacks = personalAccountCallBacks;
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_PAM_CONSTRUCTOR_CONTEXT_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to bind to personal account service.
     * @param context : Holds current application context.
     */
    public void bindPersonalAccountService(Context context) {
        TraceLog.entryLog();
        try {
            PersonalAccountServiceConnection personalAccountServiceConnection = new PersonalAccountServiceConnection();
            Intent profileServiceIntent = new Intent();
            profileServiceIntent.setAction(PersonalAccountListenerConstants.SERVICE_BIND_ACTION);
            profileServiceIntent.setClassName(PersonalAccountListenerConstants
                            .PROFILE_SERVICE_PACKAGE_NAME,
                    PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                            + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
            profileServiceIntent.putExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                    PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);

            boolean bindResult = context.bindService(profileServiceIntent,
                    personalAccountServiceConnection, Context.BIND_AUTO_CREATE);

            if (bindResult) {
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_BIND_SUCCESSFUL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Bind successful");
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_BIND_UNSUCCESSFUL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Bind unsuccessful");
            }
        } catch (SecurityException securityException) {
            TraceLog.exceptionLog("SecurityException : ", securityException);
            mLogerInstance.error(PhoneServiceLogIds.PS_PAM_BIND_PERSONAL_ACCOUNT_SERVICE_SECURITY_EXCEPTION,
                    securityException.getMessage(), "SecurityException : " + securityException);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method used to get emergency numbers which is set by current user.
     * @return List&lt;String&gt; : returns emergency number set by the user.
     * @throws JSONException : Throws JSON Exception
     */
    public List<String> getEmergencyNumbers() throws JSONException {
        TraceLog.entryLog();
        List<String> emergencyNumbers = new ArrayList<>();

        if (mContentResolver != null) {
            String personalActUrl = PhoneServiceConstants.PERSONAL_ACT_URL_CONTENT
                    + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                    + PhoneServiceConstants.PERSONAL_ACT_URL_SLASH
                    + PersonalAccountListenerConstants.PATH_PHONE;
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_PERSONAL_ACT_URL, personalActUrl,
                    "get - personalActUrl : " + personalActUrl);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "get - personalActUrl : "
                    + personalActUrl);
            Uri uri = Uri.parse(personalActUrl);

            try (Cursor personalAccountCursor = mContentResolver.query(uri, null, null,
                    new String[]{PhoneServiceConstants.PERSONAL_ACT_KEY_FOR_EMGNCY_DATA},
                    null)) {

                if ((personalAccountCursor != null) && (personalAccountCursor.moveToFirst())) {
                    String emergencyData = personalAccountCursor.getString(
                            personalAccountCursor.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                    if (emergencyData != null) {
                        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_GET_EMERGENCY_DATA, emergencyData,
                                "get - emergencydata : " + emergencyData);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "get - emergencydata : "
                                + emergencyData);
                        emergencyNumbers = parseJsonData(emergencyData);
                    } else {
                        mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_GET_EMERGENCY_DATA_NULL);
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                "get - emergencyData is null");
                    }
                } else {
                    mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_GET_PERSONAL_ACCOUNT_CURSOR_NULL);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            "get - personalAccountCursor is null");
                }
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_GET_CONTENT_RESOLVER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "get - ContentResolver is null");
        }
        TraceLog.exitLog();
        return emergencyNumbers;
    }

    /**
     * @breif Method to set current user emergency number and  towing assistance to personal DB.
     * @param emergencyNumbers : represents the emergency numbers.
     * @throws JSONException : Throws JSON Exception
     */
    public boolean setEmergencyNumbers(List<String> emergencyNumbers) throws JSONException {
        TraceLog.entryLog();
        boolean isUpdateSuccessful = false;
        if (mContentResolver != null) {
            String personalActFavData = createJsonData(emergencyNumbers);

            String personalActUrl = PhoneServiceConstants.PERSONAL_ACT_URL_CONTENT
                    + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                    + PhoneServiceConstants.PERSONAL_ACT_URL_SLASH
                    + PersonalAccountListenerConstants.PATH_PHONE;
            Uri uri = Uri.parse(personalActUrl);
            ContentValues contentValues = new ContentValues();
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                    PhoneServiceConstants.PERSONAL_ACT_KEY_FOR_EMGNCY_DATA);
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, personalActFavData);

            int updateStatus = mContentResolver.update(uri, contentValues,
                    null, null);
            if (updateStatus == PhoneServiceConstants.PERSONAL_ACT_INVALID_RESULT_INDEX) {
                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DATA_UPDATE_FAILED);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Data update failed");
            } else {
                isUpdateSuccessful = true;
                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DATA_UPDATE_SUCCESSFUL,
                        "Data update successful");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Data update successful");
            }

        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_CONTENT_RESOLVER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "ContentResolver is null");
        }
        TraceLog.exitLog();
        return  isUpdateSuccessful;
    }

    /**
     * @brief Method used to convert emergency list in Json object and then Json object to string
     * @param emergencyNumbers : List which holds emergency numbers.
     * @return String : Returns value as string.
     * @throws JSONException : Throws JSON Exception
     */
    private String createJsonData(List<String> emergencyNumbers) throws JSONException {
        TraceLog.entryLog();
        JSONArray jsonArr = new JSONArray();
        JSONObject jsonObj = new JSONObject();
        if (emergencyNumbers != null && emergencyNumbers.size() > PhoneServiceConstants.DEFAULT_INDEX_ZERO) {
            for (int index = PhoneServiceConstants.DEFAULT_INDEX_ZERO;
                 index < emergencyNumbers.size(); index++) {
                jsonArr.put(emergencyNumbers.get(index));
            }
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_LENGTH, jsonArr.length(),
                    "length" + jsonArr.length());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "length" + jsonArr.length());
        }
        jsonObj.put(PhoneServiceConstants.PERSONAL_ACT_KEY_FOR_EMGNCY_DATA, jsonArr);
        String emergencyString = jsonObj.toString();
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_EMERGENCY_STRING, emergencyString,
                "emergencyString : " + emergencyString);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "emergencyString : "
                + emergencyString);
        TraceLog.exitLog();
        return emergencyString;
    }

    /**
     * @brief This method is used to parse Json object data in to emergency number list.
     * @param emergencyData : emergency data string retrieved from personal account DB.
     * @return List&lt;String&gt; : List which holds emergency numbers retrieved from DB.
     * @throws JSONException : Throws Json Exception
     */
    private List<String> parseJsonData(String emergencyData) throws JSONException {
        TraceLog.entryLog();
        List<String> emergencyNumbers = new ArrayList<>();
        if (emergencyData != null && !emergencyData.isEmpty()) {
            JSONObject jsonObject = new JSONObject(emergencyData);
            JSONArray jsonArray = jsonObject.getJSONArray(
                    PhoneServiceConstants.PERSONAL_ACT_KEY_FOR_EMGNCY_DATA);
            if (jsonArray != null) {
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_JSON_ARRAY_SIZE,  jsonArray.length(),
                        "jsonArray size" + jsonArray.length());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "jsonArray size" + jsonArray.length());
                for (int i = PhoneServiceConstants.DEFAULT_INDEX_ZERO; i < jsonArray.length(); i++) {
                    emergencyNumbers.add(jsonArray.get(i).toString());
                }
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_FAVORITE_LIST_SIZE, emergencyNumbers.size(),
                        "favoriteList size" + emergencyNumbers.size() + " : "
                        + emergencyNumbers.toString());
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "favoriteList size" + emergencyNumbers.size() + " : "
                                + emergencyNumbers.toString());
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_JSON_ARRAY_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "JsonArray is null");
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_FAVORITE_DATA_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "favoriteData is null / empty");
        }
        TraceLog.exitLog();
        return emergencyNumbers;
    }


    /**
     * @breif Method invoked when user switches the user profile.
     * @param updateStatus : Variable to indicate the status of update.
     * @throws RemoteException : throws RemoteException.
     */
    @Override
    public void notifyPersonalAccountChange(int updateStatus) throws RemoteException {
        TraceLog.entryLog();
        mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_NOTIFY_PERSONAL_ACCOUNT_CHANGE, updateStatus,
                "notifyPersonalAccountChange" + updateStatus);
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "notifyPersonalAccountChange"
                + updateStatus);

        if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGING) {
            //Do nothing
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
            mPersonalAccountCallbacks.notifyPersonalAccountChanged();
        } else {
            // do nothing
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
                mLogerInstance.warn(PhoneServiceLogIds.PS_PAM_ON_SERVICE_CONNECTED_REMOTE_EXCEPTION,
                        remoteException.getMessage(), "RemoteException : " + remoteException);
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
