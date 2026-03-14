/**
 * @file       IhvacAutoBaseModel.java
 * @brief      IhvacAutoBaseModel model class to provide HVAC android auto page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.androidauto;

import android.content.Context;

/**
 * @breif Interface class to provide the structure.
 */
public interface IhvacAutoBaseModel {

    /**
     * @brief Method to listener.
     * @param listener Listener reference.
     */
    void addListener(IhvacAutoModelNotifier listener);

    /**
     * @breif Method to load the feature availability status.
     */
    void loadFeatureAvailabilityStatus();

    /**
     * @brief Method to disable listener.
     */
    void disabledListener();

    /**
     * @brief Method to register observer.
     */
    void onRegisterObserver();

    /**
     * @brief Method to register un_observer.
     */
    void unRegisterObserver();

    /**
     * @brief Method to bind service.
     */
    void bindService(Context context);

    /**
     * @brief Method to un-bind service.
     */
    void unBindService(Context context);

    /**
     * @brief Method to get the current HVAC power status.
     * @return Power status.
     */
    int getHvacPowerStatus();
}
