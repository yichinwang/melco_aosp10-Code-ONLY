/**
 * @file        IPersonalAccountAllTabPresenter.java
 * @brief       This Class provides Interface details of Profile All-Tab Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile All-Tab Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile All-Tab Fragment Class.
 */
public interface IPersonalAccountAllTabPresenter {

    /**
     * @brief Interface to load contents in All profiles.
     */
    void loadAllProfileView();

    /**
     * @brief Interface to switch active account.
     * @param accountId : Id of account.
     */
    void switchAccount(int accountId);

    /**
     * @brief Interface to set profile order
     * @param profileOrder : List of profile name
     * @return int : Set profile order status
     */
    int setProfileOrder(List<String> profileOrder);

    /**
     * @brief Interface to get Driver Distraction status..
     */
    int getDriverDistractionStatus();

    /**
     * @brief Interface to start observe profile properties.
     */
    void startObserving();

    /**
     * @brief Interface to stop observe profile properties.
     */
    void stopObserving();

    /**
     * @brief Method to play bonk tone.
     */
    void playBonkTone();

    /**
     * @brief Method to get vehicle model
     * @return int : vehicle model
     */
    int getVehicleModel();

    /**
     * @brief Method to get valet mode status
     * @return int : status of valet mode
     */
    int getValetModeStatus();

    /**
     * @brief Method to get cloud connection status
     */
    boolean getCloudConnectionStatus();

    /**
     * @brief Method to get account switch status
     * @return int : status of account switch
     */
    int getAccountSwitchStatus();


    /**
     * @brief Method to get restriction state
     * @return boolean : restriction state
     */
    boolean getRestrictionStatus();

    /**
     * @brief Method to get restriction state
     * @param status : restriction state
     */
    void setRestrictionStatus(boolean status);

    /**
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    String getTopActivity();

    /**
     * @brief Interface to change memory seat of current account using hard key
     * @param accountId : Id of account.
     * @param memorySeat : new memory seat
     * @return status
     */
    int setHardKeyMemorySeatToAccount(int accountId, int memorySeat);


    /**
     * @brief This Interface to get current cloud account name
     */
    String getCurrentCpaAccountName();

    /**
     * @brief Interface to load contents in All profiles.
     */
    void updateProfileViewWithMemorySeat();

    /**
     * @brief Interface to set lastActiveProfileScreen id
     * @param lastActiveProfileScreen : Id of lastActiveProfileScreen
     */
    void setLastActiveProfileScreen(int lastActiveProfileScreen);

    /**
     * @brief method to get memory seat feature availability
     * @return memory seat availability
     */
    boolean isMemorySeatAvailable();

}
