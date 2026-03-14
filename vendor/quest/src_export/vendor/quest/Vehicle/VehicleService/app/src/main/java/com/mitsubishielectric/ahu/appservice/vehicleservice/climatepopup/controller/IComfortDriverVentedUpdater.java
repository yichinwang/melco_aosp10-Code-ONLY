/**
 * @file      IComfortDriverVentedUpdater.java
 * @brief     This is class for comfort driver vented view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

/**
 * @brief Class to updated the vented seat*/
public interface IComfortDriverVentedUpdater {

    /**
     * @brief Method to update the vented seat level.
     * @param level status level.
     */
    Bundle updateDriverVentedSeat(int level);

    /**
     * @brief Method to update the vented seat level.
     * @param level status level.
     */
    Bundle updateDriverVentedTextSeat(int level);

    /**
     * @brief Method to update the vented seat level.
     * @param level status level.
     */
    Bundle updateDriverVentedColorSeat(int level);
}
