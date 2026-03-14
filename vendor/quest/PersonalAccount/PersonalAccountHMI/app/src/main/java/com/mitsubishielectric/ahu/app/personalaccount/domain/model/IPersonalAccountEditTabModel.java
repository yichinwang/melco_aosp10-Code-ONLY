/**
 * @file        IProfileEditTabView.java
 * @brief       This Class provides Interface details of Profile Edit-Tab Model Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile Edit-Tab Model Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Edit-Tab Fragment Class.
 */
public interface IPersonalAccountEditTabModel extends
        IPersonalAccountModelInterface<IPersonalAccountEditTabModelNotify> {

    /**
     * @brief Interface to get active profile details from service
     * @return PersonalAccountData: Profile data class which contains all info of profile.
     */
    PersonalAccountData getActiveProfile();

    /**
     * @brief Interface to get Driver Distraction status.
     * @return int : Status of distraction.
     */
    int getDriverDistractionStatus();

    /**
     * @brief Method to register tune knob service.
     */
    void tuneKnobRegisterService();

    /**
     * @brief Method to unregister tune knob service.
     */
    void tuneKnobUnRegisterService();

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
     * @brief Method to set last active profile screen
     */
    void setLastActiveProfileScreen(int lastActiveProfileScreen);

    /**
     * Method to fetch profile list
     * @return profile list
     */
    List<PersonalAccountData> getAllAccounts();

    /**
     * @brief method to get memory seat feature availability
     * @param vehicleModel : The Vehicle Model
     * @return memory seat availability
     */
    boolean isMemorySeatAvailable(int vehicleModel);

    /**
     * @brief Method to notify an event top service
     * @param eventType : Event type
     */
    void notifyAppEvent(int eventType);

    /**
     * @brief Fetch avatar shape flag
     */
    boolean isAvatarShapeSquare();

}
