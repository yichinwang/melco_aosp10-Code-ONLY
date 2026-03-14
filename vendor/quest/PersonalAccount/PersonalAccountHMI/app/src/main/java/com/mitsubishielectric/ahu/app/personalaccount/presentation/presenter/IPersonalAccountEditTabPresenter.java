/**
 * @file        IProfileEditTabView.java
 * @brief       This Class provides Interface details of Profile Edit-Tab Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.graphics.Bitmap;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

import java.util.List;

/**
 * @brief This Class provides Interface details of Profile Edit-Tab Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Profile Edit-Tab Fragment Class.
 */
public interface IPersonalAccountEditTabPresenter {

    /**
     * @brief Interface to get active profile details.
     */
    void getActiveProfile();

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
     * @brief method to set last active profile screen
     * @param lastActiveProfileScreen : id of lastActiveProfileScreen
     */
    void setLastActiveProfileScreen(int lastActiveProfileScreen);

    /**
     * @brief method to get profile details
     * @return List of profiles
     */
    List<PersonalAccountData> getAllDriverDetails();

    /**
     * @brief method to get memory seat feature availability
     * @param vehicleModel : The Vehicle Model
     * @return boolean : memory seat availability
     */
    boolean isMemorySeatAvailable(int vehicleModel);

    /**
     * @brief Method to notify an event top service
     * @param eventType : Event type
     */
    void notifyAppEvent(int eventType);

    /**
     * @brief Interface to get active profile details.
     */
    PersonalAccountData getProfileData();

    /**
     * @brief Method to check avatar
     * @param colorBitmap : image
     */
    void isColorAvatarShapeSquare(Bitmap colorBitmap);
}
