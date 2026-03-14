/**
 * @file      SiriusxmSharedPreference.java
 * @brief     This class is for handling shared preference methods.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SiriusxmSharedPreference class.
 *        SiriusxmSharedPreference class contains the implementations for the Shared Preferences.
 */
public class SiriusxmSharedPreference {

    /**
     * Member variable for keeping the instance of SiriusxmSharedPreference.
     */
    private static SiriusxmSharedPreference sSiriusxmSharedPreference;

    /**
     * Member variable to store Shared Preference key.
     */
    private static final String PREFS_FILE = "RadioHistoricalData";

    /**
     * Member to hold class context.
     */
    private Context mContext;

    /**
     * @brief  This method is called for getting the SiriusxmServiceManager instance.
     * @return SiriusxmServiceManager : SiriusxmServiceManager instance.
     */
    public static synchronized SiriusxmSharedPreference getInstance() {
        TraceLog.entryLog();
        if (sSiriusxmSharedPreference == null) {
            synchronized (SiriusxmSharedPreference.class) {
                if (sSiriusxmSharedPreference == null) {
                    sSiriusxmSharedPreference = new SiriusxmSharedPreference();
                }
            }
        }
        TraceLog.exitLog();
        return sSiriusxmSharedPreference;
    }

    /**
     * @brief This method is called when the SiriusXM service starts for resume the playback.
     * @param context : The context of the application.
     */
    public void init(Context context) {
        mContext = context;
    }

    /**
     * @brief Method to set integer value to shared preference.
     * @param key : Shared preference key value.
     * @param value : The value to store in Shared Preference.
     */
    public void setSiriusXmSharedPrefInt(String key, int value) {
        final SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                PREFS_FILE, Context.MODE_PRIVATE);
        sharedPreferences.edit().putInt(key, value).apply();
    }

    /**
     * @brief Method to set integer value to shared preference.
     * @param key : Shared preference key value.
     * @param value : The value to store in Shared Preference.
     */
    public void setSiriusXmSharedPrefLong(String key, long value) {
        final SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                PREFS_FILE, Context.MODE_PRIVATE);
        sharedPreferences.edit().putLong(key, value).apply();
    }

    /**
     * @brief Method to get integer value to shared preference.
     * @param key : Shared Preference key value.
     * @return int : Returns value from Shared Preference.
     */
    public int getSiriusXmSharedPrefInt(String key) {
        final SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                PREFS_FILE, Context.MODE_PRIVATE);
        return sharedPreferences.getInt(key, SiriusxmConstants.INVALID_VALUE);
    }

    /**
     * @brief Method to get integer value to shared preference.
     * @param key : Shared Preference key value.
     * @return long : Returns value from Shared Preference.
     */
    public long getSiriusXmSharedPrefLong(String key) {
        final SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                PREFS_FILE, Context.MODE_PRIVATE);
        return sharedPreferences.getLong(key, SxmConstants.DEFAULT_TIMER_VALUE);
    }

    /**
     * @brief This method will save string value for key.
     * @param key : Key.
     * @param value : Value.
     */
    public void putString(String key, String value) {
        SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                PREFS_FILE, Context.MODE_PRIVATE);
        sharedPreferences.edit().putString(key, value).apply();
    }

    /**
     * @brief Ths method get the value for key.
     * @param key : Key.
     * @return String : Value.
     */
    public String getString(String key) {
        SharedPreferences sharedPreferences = mContext.getSharedPreferences(
                PREFS_FILE, Context.MODE_PRIVATE);
        return sharedPreferences.getString(key, null);
    }
}
