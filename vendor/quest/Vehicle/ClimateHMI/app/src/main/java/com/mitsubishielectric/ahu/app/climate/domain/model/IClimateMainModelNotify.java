/**
 * @file IClimateMainModelNotify.java
 * @brief IClimateMainModelNotify class provides notify interface definitions
 * of ClimateMainModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Navaneeth K. R.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

/**
 * @brief IClimateMainModelNotify class provides interface definitions of ClimateMainModel class.
 */
public interface IClimateMainModelNotify {
    /**
     * @brief Interface to notify service connection status.
     * @param status Service connection status.
     */
    void onHvacAvailabilityComplete(int status);

    /**
     * @brief Interface to get the Climate Power status.
     * @param climateStatus Front climate status.
     */
    void onClimateStatusChanged(int climateStatus);
}
