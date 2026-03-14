/**
 * @file      IPersonalAccountConnectedProfileManager.java
 * @brief     Interface of PersonalAccountConnectedProfileManager class.
 * @copyright COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Shelly K Sunny
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount;

import android.content.Context;

/**
 * @brief Interface of PersonalAccountManager class.
 */
public interface IPersonalAccountConnectedProfileManager {

    /**
     * @brief Update settings value in CAN when user profile loaded form the cloud.
     *
     */
    void updateCanOnCloudProfileLoaded();

    /**
     * @brief It will update to personal account database when getting a different value
     *        from cloud profile.
     * @param settingId : Setting Id.
     * @param settingValue : Setting Value.
     */
    void notifySettingValueDatabaseUpdate(int settingId, int settingValue);

    /**
     * @brief This method is used to parse the profile Data.
     * @param profilePropertyData : cloud profile data.
     */
    void parseProfilePropertyData(String profilePropertyData);

    /**
     * @brief This methods is used for register cloud profile data callbacks from personal account.
     * @param context : instance of Context
     */
    void registerCloudProfileDataCallback(Context context);

    /**
     * @brief this method is used for unregister cloud profile data callbacks from personal account.
     */
    void unregisterCloudProfileDataCallback();

    /**
     * @brief this method is used for update the user profile using cloud profile data.
     */
    void updateProfileSettings();

    /**
     * @brief this method is used for check settings update from cloud profile.
     * @return boolean: is setting update from cloud profile.
     */
    boolean isFromPersonalAccountCloudProfile();
}
