/**
 * @file IClimateMainPresenter.java
 * @brief IClimateMainPresenter class contains the interface from main presenter to main model
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Ramzi
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter;

import android.content.Context;

/**
 * @brief IClimateMainPresenter class contains the interface from main presenter to main model
 */
public interface IClimateMainPresenter {

    /**
     * Method to Initialize service.
     */
    void initialize(Context context);

    /**
     * Method to register observers.
     */
    void start();

    /**
     * @brief Method to unregister observers.
     */
    void stop();

    /**
     * @brief Method to unbind service.
     */
    void unBindService(Context context);

    /**
     * @brief Method to check rear tab availability.
     */
    boolean isRearTabAvailable();

    /**
     * @breif Method to update the page index.
     */
    void updatePageIndex(int index);

    /**
     * @brief Method to check rear blower tab availability.
     */
    boolean isRearBlowerTabAvailable();

    /**
     * @brief  Method to get the front power status.
     * @return int : Status value.
     */
    int getFrontHvacPowerStatus();

    /**
     * @brief Interface to get the Climate Power status.
     * @return boolean : Status of power.
     */
    boolean isPowerStatusChanged();

    /**
     * @brief Interface to get the Climate Power status.
     */
    void updateNewPowerChange();

    /**
     * @brief Interface to set the Climate visibility
     */
    void setClimateVisibility(boolean status);

    /**
     * @brief Interface to check the hvac availability complete status.
     */
    void updateHvacAvailabilityComplete();

    /**
     * @brief Interface to check service is connected or not
     */
    boolean isServiceConnected();

}
