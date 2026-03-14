/**
 * @file      IComfortDriverWheelUpdater.java
 * @brief     This is class for comfort driver heated steering wheel view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

/**
 * @brief Class to updated the heated steering wheel seat*/
public interface IComfortDriverWheelUpdater {

    /**
     * @brief Method to update the heated wheal level.
     * @param level status level.
     */
    Bundle updateHeatedWheal(int level);

    /**
     * @brief Method to update the heated wheal level.
     * @param level status level.
     */
    Bundle updateHeatedTextWheal(int level);

    /**
     * @brief Method to update the heated wheal level.
     * @param level status level.
     */
    Bundle updateHeatedColorWheal(int level);
}
