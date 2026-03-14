/**
 * @file      IPersonalAccountSettingsManager.java
 * @brief     Interface of PersonalAccountSettingsManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Susmita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount;

/**
 * @brief Interface of PersonalAccountSettingsManager class.
 */
public interface IPersonalAccountSettingsManager {

    /**
     * @brief Update setting value in CAN when there is a account switched.
     */
    void updateCanOnAccountChange();

    /**
     * @brief When setting value change, it will update to personal account database after
     *        getting notify from CAN
     * @param settingId : Setting Id.
     * @param settingValue : Setting Value.
     */
    void setDataToPersonalAccountDb(int settingId, int settingValue);

    /**
     * @brief Update saved Comfort properties when there is a account switched.
     */
    void updateComfortSeatsOnAccountChange();

    /**
     * @brief When Comfort property value change, it will update to personal account database
     * @param settingId : Setting Id.
     * @param settingValue : Setting Value.
     */
    void setComfortSeatsDataToPersonalAccountDb(int settingId, int settingValue);
}
