/**
 * @file      SharedPreferenceManager.java
 * @brief     This class helps to manage sharedPreference activities.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    AKSHAY K B
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.preferancemanager;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;

/**
 * @brief This class helps to manage sharedPreference activities.
 */
public class SharedPreferenceManager {

    /**
     * @brief Static variable to store SharedPreferenceManager object.
     */
    private static SharedPreferenceManager sPreference;

    /**
     * @brief Member variable to hold SharedPreferences.
     */
    private SharedPreferences mPreferences;

    /**
     *  @brief Member variable to hold Application Context.
     */
    private Context mContext;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Private constructor to make class singleton.
     * @param context application context to get sharedPreference.
     */
    private SharedPreferenceManager(Context context) {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        if (context != null) {
            mLoggerInstance.info(IpcServiceManagerConstants.SHARED_PREFERENCE_MANAGER_CREATED);
            mContext = context;
            mPreferences = context.getSharedPreferences(IpcServiceManagerConstants.SHARED_PREFERENCE_NAME,
                    Context.MODE_PRIVATE);
        } else {
            sPreference = null;
            mLoggerInstance.info(IpcServiceManagerConstants.SHARED_PREFERENCE_MANAGER_CONTEXT_NULL);
        }

    }

    /**
     * @brief Method to get Instance of this class.
     * @param context application context to get sharedPreference.
     * @return SharedPreferenceManager object.
     */
    public static SharedPreferenceManager getInstance(Context context) {
        synchronized (SharedPreferenceManager.class) {
            if (sPreference == null && context != null) {
                sPreference = new SharedPreferenceManager(context);
            }
        }
        return sPreference;
    }

    /**
     * @brief Method to convert hashMap to JsonString and store to sharedPreference.
     * @param map HashMap to store to sharedPreference.
     */
    public void storeDataToPreference(HashMap<String, Integer> map) {
        JSONObject jsonObject = new JSONObject(map);
        String jsonString = jsonObject.toString();
        mPreferences = mContext.getSharedPreferences(IpcServiceManagerConstants.SHARED_PREFERENCE_NAME,
                Context.MODE_PRIVATE);
        if (mPreferences != null) {
            SharedPreferences.Editor editor = mPreferences.edit();
            editor.remove(IpcServiceManagerConstants.PREFERENCE_JSON_STRING_KEYWORD)
                    .putString(IpcServiceManagerConstants.PREFERENCE_JSON_STRING_KEYWORD,
                            jsonString).apply();
            mLoggerInstance.info(IpcServiceManagerConstants.SHARED_PREFERENCE_MANAGER_STORE_DATA);
        }
    }

    /**
     * @brief Method to get stored value in SharedPreference.
     * @return HashMap which is stored in SharedPreference.
     */
    public HashMap<String, Integer> getAllDataFromPreference() {
        HashMap<String, Integer> map = new HashMap<>();
        try {
            mPreferences = mContext.getSharedPreferences(IpcServiceManagerConstants.SHARED_PREFERENCE_NAME,
                    Context.MODE_PRIVATE);
            if (mPreferences != null) {
                String jsonString = mPreferences.getString(IpcServiceManagerConstants.PREFERENCE_JSON_STRING_KEYWORD,
                        (new JSONObject()).toString());
                if (jsonString != null) {
                    JSONObject jsonObject = new JSONObject(jsonString);
                    Iterator<String> keysItr = jsonObject.keys();
                    while (keysItr.hasNext()) {
                        String key = keysItr.next();
                        int value = jsonObject.getInt(key);
                        map.put(key, value);
                    }
                }
            }
        } catch (JSONException e) {
            mLoggerInstance.info(IpcServiceManagerConstants.SHARED_PREFERENCE_MANAGER_GET_STORED_DATA_JSON_EXCEPTION,
                    e.toString());
        }
        mLoggerInstance.info(IpcServiceManagerConstants.SHARED_PREFERENCE_MANAGER_GET_STORED_DATA,
                map.toString());
        return map;
    }

    /**
     * @brief Method to know if sharedPreference contain any stored values.
     * @return boolean true if sharedPreference contain any stored values.
     */
    public boolean isStoredValuePresent() {
        boolean isValuePresent = false;
        mPreferences = mContext.getSharedPreferences(IpcServiceManagerConstants.SHARED_PREFERENCE_NAME,
                Context.MODE_PRIVATE);
        if (mPreferences != null) {
            String jsonString = mPreferences.getString(IpcServiceManagerConstants.PREFERENCE_JSON_STRING_KEYWORD,
                    (new JSONObject()).toString());
            if (!jsonString.isEmpty() && !jsonString.substring(1, jsonString.length() - 1).isEmpty()) {
                isValuePresent = true;
            }
        }
        mLoggerInstance.info(IpcServiceManagerConstants.SHARED_PREFERENCE_MANAGER_IS_STORED_VALUE_PRESENT,
                isValuePresent);
        return isValuePresent;
    }
}
