/**
 * @file      IPersonalAccountManager.java
 * @brief     Interface of PersonalAccountManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount;

/**
 * @brief Interface of PersonalAccountManager class.
 */
public interface IPersonalAccountManager {

    /**
     * @brief Update setting value in CAN when there is a account switched.
     * @param mIsFromInitialAccountLoaded : Is the method called after reboot
     */
    void updateCanOnAccountChange(boolean mIsFromInitialAccountLoaded);

    /**
     * @brief When setting value change, it will update to personal account database after
     *        getting notify from CAN
     * @param settingId : Setting Id.
     * @param settingValue : Setting Value.
     */
    void setDataToPersonalAccountDb(int settingId, int settingValue);

    /**
     * @brief Method to get status of the account is loaded.
     * @return boolean : Status of the account is loaded.
     */
    boolean checkAccountIsLoaded();

    /**
     * @brief Method to get Valet Mode status value.
     * @return int : Valet Mode
     */
    int getValetModeStatus();


}
