/**
 * @file        MediaServiceSharedPrefs.java
 * @brief       This class is an implementation of {@link android.content.SharedPreferences}
 *              for storing static information
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Media Service shared preference is a common is a common
 *        shared preferences container for Media service
 */
public class MediaServiceSharedPrefs {

    /**
     * Constant to define the media shared preference name
     */
    private static final String MEDIA_SERVICE_SHARED_PREF = "media_service_shared_pref";

    /**
     * Member variable to hold the static instance of MediaServiceSharedPrefs.
     */
    private static MediaServiceSharedPrefs sInstance;

    /**
     * Variable to keep the object of SharedPreferences
     */

    private SharedPreferences mSharedPref;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor
     */
    private MediaServiceSharedPrefs() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of MediaServiceSharedPrefs.
     * @return MediaServiceSharedPrefs : Instance of MediaServiceSharedPrefs.
     */
    public static synchronized MediaServiceSharedPrefs getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaServiceSharedPrefs();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize MediaServiceSharedPrefs
     * @param context : application context
     */
    public void init(Context context) {
        TraceLog.entryLog();
        mSharedPref = context.getSharedPreferences(MEDIA_SERVICE_SHARED_PREF, Context
                .MODE_PRIVATE);
        String lastActiveServiceType = getSharedPrefString(Constants.SharedPrefKeys.PREF_KEY_LAST_SRV_TYPE,
                Constants.ServiceType.INVALID);
        MediaCommonData.getMediaCommonData().setLastActiveServiceType(lastActiveServiceType);
        TraceLog.exitLog();
    }

    /**
     * @brief puts a integer value to shared preference
     * @param key :   shared preference key
     * @param value : shared preference input value
     */
    public void setSharedPrefInt(String key, int value) {
        TraceLog.entryLog();
        if (mSharedPref != null) {
            if (key != null) {
                SharedPreferences.Editor sharedPreferencesEditor = mSharedPref.edit();
                sharedPreferencesEditor.putInt(key, value);
                sharedPreferencesEditor.apply();
                TraceLog.log(Log.INFO, TAG, "shared pref put :" + key + ", " + value);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_KEY, key);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_VALUE, value);
            } else {
                TraceLog.log(Log.INFO, TAG, "Received key for integer value is null");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_KEY_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setSharedPrefInt mSharedPref is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaServiceSharedPrefs "
                    + "setSharedPrefInt mSharedPref");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To retrieve a integer value from shared preference
     * @param key : shared preference key
     * @return shared preference integer value
     */
    public int getSharedPrefInt(String key, int defaultValue) {
        TraceLog.entryLog();
        int value = defaultValue;
        if (mSharedPref != null) {
            value = mSharedPref.getInt(key, defaultValue);
        } else {
            TraceLog.log(Log.INFO, TAG, "setSharedPrefInt mSharedPref is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaServiceSharedPrefs "
                    + "getSharedPrefInt mSharedPref");
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief puts a integer string to shared preference
     * @param key :   shared preference key
     * @param value : shared preference input value
     */
    public void setSharedPrefString(String key, String value) {
        TraceLog.entryLog();
        if (mSharedPref != null) {
            if (key != null) {
                SharedPreferences.Editor sharedPreferencesEditor = mSharedPref.edit();
                sharedPreferencesEditor.putString(key, value);
                sharedPreferencesEditor.apply();
                TraceLog.log(Log.INFO, TAG, "shared pref put : " + key + ", " + value);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_KEY, key);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_VALUE, value);
            } else {
                TraceLog.log(Log.INFO, TAG, "Received key for string value is null");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_KEY_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "mSharedPref is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaServiceSharedPrefs init mSharedPref");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To retrieve a string value from shared preference
     * @param key : shared preference key
     * @return shared preference integer value
     */
    public String getSharedPrefString(String key, String defaultValue) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_KEY,
                "getSharedPrefString:" + key);
        String value = defaultValue;
        if (mSharedPref != null) {
            value = mSharedPref.getString(key, defaultValue);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_VALUE,
                    "getSharedPrefString:" + value);
        } else {
            TraceLog.log(Log.INFO, TAG, "mSharedPref is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaServiceSharedPrefs init mSharedPref");
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief puts a boolean value to shared preference
     * @param key :   shared preference key
     * @param value : shared preference input value
     */
    public void setSharedPrefBoolean(String key, boolean value) {
        TraceLog.entryLog();
        if (mSharedPref != null) {
            if (key != null) {
                SharedPreferences.Editor sharedPreferencesEditor = mSharedPref.edit();
                sharedPreferencesEditor.putBoolean(key, value);
                sharedPreferencesEditor.apply();
                TraceLog.log(Log.INFO, TAG, "shared pref put " + key + ", " + value);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_KEY, key);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_VALUE, value);
            } else {
                TraceLog.log(Log.INFO, TAG, "Received key for boolean is null");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_SHARED_PREFS_KEY_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setSharedPrefBoolean mSharedPref is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "setSharedPrefBoolean MediaServiceSharedPrefs init mSharedPref");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To retrieve a boolean value from shared preference
     * @param key : shared preference key
     * @return shared preference integer value
     */
    public boolean getSharedPrefBoolean(String key, boolean defaultValue) {
        TraceLog.entryLog();
        boolean value = defaultValue;
        if (mSharedPref != null) {
            value = mSharedPref.getBoolean(key, defaultValue);
        } else {
            TraceLog.log(Log.INFO, TAG, "getSharedPrefBoolean mSharedPref is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "getSharedPrefBoolean MediaServiceSharedPrefs init mSharedPref");
        }
        TraceLog.exitLog();
        return value;
    }
}