/**
 * @file        SharedPreferenceManager.java
 * @brief       This class is used to manage SharedPreferenceManager storage in PhoneService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Abins Shaji
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * @brief Class for SharedPreference management.
 */
public class SharedPreferenceManager {
    /**
     * SharedPreference constants for phone service.
     */
    private static final String PHONE_SERVICE_SHARED_PREFERENCE
            = "PHONE_SERVICE_SHARED_PREFERENCE";
    private static final String PHONE_SERVICE_SHARED_PREFERENCE_MAX_CONTACT_DATA
            = "PHONE_SERVICE_SHARED_PREFERENCE_MAX_CONTACT_DATA";

    /**
     * Constant String for JSONException.
     */
    private static final String LOG_JSON_EXCEPTION = "JSONException has occurred";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * @brief Constructor for SharedPreferenceManager.
     */
    private SharedPreferenceManager() {
        // Empty constructor to hide the implicit public one(SonarQube).
    }

    /**
     * @brief Method to get SharedPreference object.
     * @return SharedPreferences : sharedPreference object.
     */
    private static SharedPreferences getSharedPreferenceObject(Context context) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return context
                .getSharedPreferences(PHONE_SERVICE_SHARED_PREFERENCE,
                        Context.MODE_PRIVATE);
    }

    /**
     * @brief Method to save MaxContactStatus map
     * @param context : Application context.
     * @return outputMapData : output map data.
     */
    public static Map<String, Integer> getMaxContactsLimitData(Context context) {
        TraceLog.entryLog();
        Map<String, Integer> outputMapData = new HashMap<>();
        JSONObject outPutJsonData;
        SharedPreferences preferences = getSharedPreferenceObject(context);
        if (preferences != null) {
            String outputStringData = preferences
                    .getString(PHONE_SERVICE_SHARED_PREFERENCE_MAX_CONTACT_DATA,
                            (new JSONObject()).toString());
            try {
                outPutJsonData = new JSONObject(outputStringData);
                Iterator iterator = outPutJsonData.keys();
                while (iterator.hasNext()) {
                    String key = (String) iterator.next();
                    outputMapData.put(key, (Integer) outPutJsonData.get(key));
                }
            } catch (JSONException exception) {
                String exceptionMessage = LOG_JSON_EXCEPTION + exception;
                sLogerInstance.warn(PhoneServiceLogIds.PS_SPM_GET_MAX_CONTACT_EXCEPTION);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "Exception" + exceptionMessage);
            }

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_SPM_GET_MAX_CONTACT_PREF_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "preferences is null");
        }
        TraceLog.exitLog();
        return outputMapData;
    }

    /**
     * @brief Method to save MaxContactStatus map
     * @param maxLimitStatusMap : maxLimitStatus map data.
     * @param context : Application context.
     */
    public static void saveMaxContactsLimitData(Map maxLimitStatusMap, Context context) {
        TraceLog.entryLog();
        JSONObject jsonObject = new JSONObject(maxLimitStatusMap);
        String data = jsonObject.toString();
        SharedPreferences.Editor editor = getSharedPreferenceObject(context)
                .edit();
        editor.remove(PHONE_SERVICE_SHARED_PREFERENCE_MAX_CONTACT_DATA)
                .apply();
        editor.putString(PHONE_SERVICE_SHARED_PREFERENCE_MAX_CONTACT_DATA, data)
                .apply();
        TraceLog.exitLog();
    }

}
