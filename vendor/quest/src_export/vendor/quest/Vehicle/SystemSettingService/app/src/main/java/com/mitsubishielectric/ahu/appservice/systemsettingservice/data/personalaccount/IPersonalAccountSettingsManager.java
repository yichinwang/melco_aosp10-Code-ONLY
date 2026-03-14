/**
 * @file      IPersonalAccountSettingsManager.java
 * @brief     Interface of PersonalAccountSettingsManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Vivek V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount;

/**
 * @brief Interface of PersonalAccountSettingsManager class.
 */
public interface IPersonalAccountSettingsManager {

    /**
     * @brief Clears user Personal Account Data.
     * @param requestType :Clear Personal Data request type
     */
    void clearPersonalAccountData(int requestType);

    /**
     * @brief Restores user account to Default Settings.
     */
    void restoreToDefaultSettings();
}
