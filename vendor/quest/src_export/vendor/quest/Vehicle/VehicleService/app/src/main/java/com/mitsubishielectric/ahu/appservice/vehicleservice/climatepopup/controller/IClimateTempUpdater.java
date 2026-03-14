/**
 * @file      IClimateTempUpdater.java
 * @brief     This is class for climate temp view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

/**
 * @brief Class to provide the structure for temp change update.
 */
public interface IClimateTempUpdater {

    /**
     * @brief Method to update the blower speed.
     * @param zone driver or passenger.
     * @param tempIndex index value of value.
     */
    Bundle updateClimateTempText(int zone, int tempIndex);

    /**
     * @brief Method to update the blower speed.
     * @param zone driver or passenger.
     * @param tempIndex index value of value.
     */
    Bundle updateClimateTempProgress(int zone, int tempIndex);
}
