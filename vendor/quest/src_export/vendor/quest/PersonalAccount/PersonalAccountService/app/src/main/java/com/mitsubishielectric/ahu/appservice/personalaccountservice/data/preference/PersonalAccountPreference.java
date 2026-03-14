/**
 * @file        PersonalAccountPreference.java
 * @brief       This PersonalAccountPreferenceWrapper class for managing preference values.
 * @copyright   COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.preference;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;



/**
 * @brief This PersonalAccountPreference class for managing preference values.
 *        Inserting and retrieving values from preference.
 */
public class PersonalAccountPreference {


    /**
     * The PersonalAccountPreferenceWrapper
     */
    private PersonalAccountPreferenceWrapper mPersonalAccountPreferenceWrapper;

    /**
     * @brief PersonalAccountPreference constructor
     * @param context : instance of Context
     */
    public PersonalAccountPreference(Context context) {
        mPersonalAccountPreferenceWrapper = new PersonalAccountPreferenceWrapper(context);
    }

    /**
     * @param lastActiveScreen : save last active profile screen
     * @brief function used to save last active profile screen
     */
    public void saveLastActiveProfileScreen(int lastActiveScreen) {
        mPersonalAccountPreferenceWrapper
                .putIntPref(PersonalAccountServiceConstants
                        .LAST_ACTIVE_PROFILE_SCREEN, lastActiveScreen, DATA_VALUE_ONE);
    }

    /**
     * @brief function used to return last active profile screen
     * @return last active profile screen
     */
    public int getLastActiveProfileScreen() {
        return mPersonalAccountPreferenceWrapper.getIntPref(PersonalAccountServiceConstants
                .LAST_ACTIVE_PROFILE_SCREEN, PersonalAccountServiceConstants.DATA_VALUE_ZERO, DATA_VALUE_ONE);
    }

    /**
     * @brief : Method read contry code rom preference
     * @return : value stored in pref
     */
    public int getPrevCountryConfig() {
        int countryCode = mPersonalAccountPreferenceWrapper.getIntPref(PersonalAccountServiceConstants
                .LAST_KNOWN_COUNTRY_CODE, PersonalAccountServiceConstants.INVALID_DATA_VALUE, DATA_VALUE_ZERO);
        return countryCode;
    }

    /**
     * @brief : Method to updated the country code.
     * @param countryCodeVehicleConfig : latest country code value
     */
    public void updateCountryCode(int countryCodeVehicleConfig) {
        mPersonalAccountPreferenceWrapper
                .putIntPref(PersonalAccountServiceConstants
                        .LAST_KNOWN_COUNTRY_CODE, countryCodeVehicleConfig, DATA_VALUE_ZERO);
    }

    /**
     * @param accountId : save last created account id
     * @brief function used to save last created account id
     */
    public void saveLastCreatedAccountId(int accountId) {
        mPersonalAccountPreferenceWrapper
                .putIntPref(PersonalAccountServiceConstants
                        .LAST_ACCOUNT_ID, accountId, DATA_VALUE_ZERO);
    }

    /**
     * @brief function used to return last created account id
     * @return last created account id
     */
    public int getLastCreatedAccountId() {
        return mPersonalAccountPreferenceWrapper.getIntPref(PersonalAccountServiceConstants
                .LAST_ACCOUNT_ID, PersonalAccountServiceConstants.DATA_VALUE_ZERO, DATA_VALUE_ZERO);
    }
}
