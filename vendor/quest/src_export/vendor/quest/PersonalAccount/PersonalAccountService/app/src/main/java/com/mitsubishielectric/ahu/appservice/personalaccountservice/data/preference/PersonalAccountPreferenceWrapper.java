/**
 * @file PersonalAccountPreferenceWrapper.java
 * @brief This PersonalAccountPreferenceWrapper class for managing preference values.
 * @copyright COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.preference;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.ACCOUNT_PREFERENCE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.COMMON_PREFERENCE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.PRIVATE_MODE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.UTIL_PREFERENCE;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief This PersonalAccountPreferenceWrapper class for managing preference values.
 *     Inserting and retrieving values from preference.
 */
public class PersonalAccountPreferenceWrapper {

    /**
     * Instance of account shared preference.
     */
    private SharedPreferences mAccountSharedPreferences;

    /**
     * Instance of util shared preference.
     */
    private SharedPreferences mUtilSharedPreferences;

    /**
     * Instance of common shared preference.
     */
    private SharedPreferences mCommonPreferences;

    /**
     * The Shared account preference editor.
     */
    private SharedPreferences.Editor mAccountEditor;

    /**
     * The Shared util preference editor.
     */
    private SharedPreferences.Editor mUtilEditor;

    /**
     * The Shared common preference editor.
     */
    private SharedPreferences.Editor mCommonEditor;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * @param context : Instance of Context
     * @brief Instantiates a new application preference.
     */
    public PersonalAccountPreferenceWrapper(Context context) {
        super();
        mAccountSharedPreferences = context.getSharedPreferences(ACCOUNT_PREFERENCE, PRIVATE_MODE);
        if (mAccountSharedPreferences != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_P_WRAPPER_SHARED_PREFERENCES);
            mAccountEditor = mAccountSharedPreferences.edit();
        }

        mUtilSharedPreferences = context.getSharedPreferences(UTIL_PREFERENCE, PRIVATE_MODE);
        if (mUtilSharedPreferences != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_P_WRAPPER_SHARED_PREFERENCES);
            mUtilEditor = mUtilSharedPreferences.edit();
        }

        mCommonPreferences = context.getSharedPreferences(COMMON_PREFERENCE, PRIVATE_MODE);
        if (mCommonPreferences != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_P_WRAPPER_SHARED_PREFERENCES);
            mCommonEditor = mCommonPreferences.edit();
        }
    }

    /**
     * @param key   the key used to save particular value
     * @param value the value to save in preference
     * @param type  the type to save in preference
     * @brief Put the String value in Preference
     */
    public void putStringPref(String key, String value, int type) {
        if (type == DATA_VALUE_ZERO) {
            mUtilEditor.putString(key, value);
            mUtilEditor.commit();
        } else {
            mAccountEditor.putString(key, value);
            mAccountEditor.commit();
        }
    }

    /**
     * @param key      : the key used to retrieve particular value
     * @param defValue : the default value to saved in preference
     * @param type     : the type to check preference
     * @return value : return the value mapped to key
     * @brief Get the String value from Preference
     */
    public String getStringPref(String key, String defValue, int type) {
        String preferenceData;
        if (type == DATA_VALUE_ZERO) {
            preferenceData = mUtilSharedPreferences.getString(key, defValue);
        } else {
            preferenceData = mAccountSharedPreferences.getString(key, defValue);
        }
        return preferenceData;
    }

    /**
     * @param key   : the key used to save particular value
     * @param value : the value to save in preference
     * @param type  : the type to check preference
     * @brief Put the Int value in Preference
     */
    public void putIntPref(String key, int value, int type) {
        if (type == DATA_VALUE_ZERO) {
            mUtilEditor.clear();
            mUtilEditor.putInt(key, value);
            mUtilEditor.commit();
        } else if (type == DATA_VALUE_ONE) {
            mCommonEditor.putInt(key, value);
            mCommonEditor.commit();
        } else {
            mAccountEditor.putInt(key, value);
            mAccountEditor.commit();
        }
    }

    /**
     * @brief Get the Int value from Preference
     * @param key      the key used to retrieve particular value
     * @param defValue the default value to saved in preference
     * @param type     the preference type
     * @return the value of preference
     */
    public int getIntPref(String key, int defValue, int type) {
        int preferenceData;
        if (type == DATA_VALUE_ZERO) {
            preferenceData = mUtilSharedPreferences.getInt(key, defValue);
        } else if (type == DATA_VALUE_ONE) {
            preferenceData = mCommonPreferences.getInt(key, defValue);
        } else {
            preferenceData = mAccountSharedPreferences.getInt(key, defValue);
        }
        return preferenceData;
    }
}
