/**
 * @file      PersonalAccountSettingConstants.java
 * @brief     Defining constants for PersonalAccountSetting.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.constant;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

/**
 * @brief Defining constants for PersonalAccountSetting.
 */
public class PersonalAccountSettingConstants {

    /**
     * Constant defining for Vehicle personal account db URI.
     */
    public static final String URI = "content://"
            + PersonalAccountListenerConstants.PA_PROVIDER_NAME
            + "/" + PersonalAccountListenerConstants.PATH_VEHICLE;

    /**
     * Constant defining for App Drawer personal account db URI.
     */
    public static final String URI_PA = "content://"
            + PersonalAccountListenerConstants.PA_PROVIDER_NAME
            + "/" + PersonalAccountListenerConstants.PATH_APP_DRAWER;

    /**
     * Constant defining for cloud profile data no change.
     */
    public static final Integer CLOUD_PROFILE_NO_CHANGE = 1;

    /**
     * Constant defining for cloud profile data update successful.
     */
    public static final Integer CLOUD_PROFILE_UPDATE_SUCCESS = 2;

    /**
     * Constant defining for cloud profile data loaded.
     */
    public static final Integer CLOUD_ACCOUNT_DATA_LOADED = 21;

    /**
     * Constant defining for system settings module ID.
     */
    public static final Integer MODULE_SYSTEM_SETTINGS_SERVICE = 11;

    /**
     * Constant defining for Connected profile waiting time.
     */
    public static final int CPA_WAITING_TIME = 12000;

    private PersonalAccountSettingConstants() {

    }


}
