/**
 * @file      IComfortDriverHeatedUpdater.java
 * @brief     This is class for comfort driver heated view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

/**
 * @brief Class to updated the heated seat*/
public interface IComfortDriverHeatedUpdater {

    /**
     * @brief Method to update the heated seat level.
     * @param level status level.
     */
    Bundle updateDriverHeatedSeat(int level);

    /**
     * @brief Method to update the heated seat level.
     * @param level status level.
     */
    Bundle updateDriverHeatedTextSeat(int level);

    /**
     * @brief Method to update the heated seat level.
     * @param level status level.
     */
    Bundle updateDriverHeatedColorSeat(int level);
}
