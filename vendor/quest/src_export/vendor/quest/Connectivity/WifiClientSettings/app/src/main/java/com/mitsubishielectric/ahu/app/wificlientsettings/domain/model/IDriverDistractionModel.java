/**
 * @file      IDriverDistractionModel.java
 * @brief     Interface class for DriverDistractionModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import android.content.Context;

import java.util.Map;

/**
 * @brief Interface class for DriverDistractionModel
 */
public interface IDriverDistractionModel {

    /**
     * @brief Method used to initialize the services.
     * @param context : Instance of Context.
     */
    void initialize(Context context);

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param map : The service data
     */
    void onVehicleMotionStateChanged(Map map);

    /**
     * @brief Method to get driver distraction status.
     * @return int : Restriction state RESTRICTED/NOT_RESTRICTED
     */
    int getDriverDistractionStatus();
}
