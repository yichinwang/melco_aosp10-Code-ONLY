/**
 * @file        IPersonalAccountAllTabModel.java
 * @brief       This Class provides Interface details of Profile All Profile model Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Binil S.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile All Profile Tab Model Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile All-Tab Model Class.
 */
public interface IPersonalAccountCustomWelcomeModel {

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
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    String getTopActivity();

    /**
     * @brief Interface to get Driver Distraction status.
     * @return int : Distraction Status.
     */
    int getDriverDistractionStatus();

    /**
     * @brief Method to get memory seat feature availability
     * @param vehicleModel : The Vehicle Model
     * @return boolean : Memory Seat Availability
     */
    boolean isMemorySeatApplicable(int vehicleModel);
}
