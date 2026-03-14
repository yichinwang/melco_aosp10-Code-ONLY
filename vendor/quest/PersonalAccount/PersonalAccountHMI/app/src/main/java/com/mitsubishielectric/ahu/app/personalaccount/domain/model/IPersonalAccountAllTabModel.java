/**
 * @file        IPersonalAccountAllTabModel.java
 * @brief       This Class provides Interface details of Profile All Profile model Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile All Profile Tab Model Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile All-Tab Model Class.
 */
public interface IPersonalAccountAllTabModel extends IPersonalAccountModelInterface<IPersonalAccountAllTabModelNotify> {

    /**
     * @brief Interface to get active profile details from service
     * @return PersonalAccountData: Profile data class which contains all info of profile.
     */
    PersonalAccountData getActiveProfile();

    /**
     * @brief Interface to get details of all accounts available.
     * @return List&lt;PersonalAccountData&gt; : List of profile data (which contains info of accounts).
     */
    List<PersonalAccountData> getAllAccounts();

    /**
     * @brief Interface to switch active account.
     * @param accountId : Id of the account to activate.
     * @return int : Profile switching status.
     */
    int switchAccount(int accountId);

    /**
     * @brief Interface to get Driver Distraction status.
     * @return int : Distraction Status.
     */
    int getDriverDistractionStatus();

    /**
     * @brief Interface to set Profile Order.
     * @param profileOrder : List of profile names in order.
     * @return int : Profile set order status.
     */
    int setProfileOrder(List<String> profileOrder);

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
     * @brief This Interface to get current cloud account name
     */
    String getCurrentCpaAccountName();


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
     * @brief lastAct
     * @param lastActiveProfileScreen : Id of lastActiveProfileScreen
     */
    void setLastActiveProfileScreen(int lastActiveProfileScreen);

    /**
     * @brief method to get memory seat feature availability
     * @param vehicleModel : The Vehicle Model
     * @return Memory Seat Availability
     */
    boolean isMemorySeatApplicable(int vehicleModel);
}
