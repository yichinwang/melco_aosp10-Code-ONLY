/**
 * @file        IPersonalAccountAllTabPresenter.java
 * @brief       This Class provides Interface details of Profile All-Tab Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Binil S
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile All-Tab Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile All-Tab Fragment Class.
 */
public interface IPersonalAccountCustomWelcomePresenter {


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
     * @brief Interface to get Driver Distraction status..
     */
    int getDriverDistractionStatus();

    /**
     * @brief Interface to set profile order
     * @param profileOrder : List of profile name
     * @return int : Set profile order status
     */
    int setProfileOrder(List<String> profileOrder);

    /**
     * @brief Method to play bonk tone.
     */
    void playBonkTone();

    /**
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    String getTopActivity();

    /**
     * @brief Method to get vehicle model
     * @return int : vehicle model
     */
    int getVehicleModel();

    /**
     * @brief method to get memory seat feature availability
     * @return memory seat availability
     */
    boolean isMemorySeatApplicable();

    /**
     * @brief method used to clear instance.
     */
    void nullifyInstance();
}
