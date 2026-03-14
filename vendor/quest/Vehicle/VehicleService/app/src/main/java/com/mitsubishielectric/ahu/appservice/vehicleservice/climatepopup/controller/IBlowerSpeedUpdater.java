/**
 * @file      IBlowerSpeedUpdater.java
 * @brief     This is class for climate blower speed view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

/**
 * @brief Class to provide the structure for speed update.
 */
public interface IBlowerSpeedUpdater {

    /**
     * @brief Method to update the blower speed.
     * @param speed integer value of speed between 1 to 7.
     * @param powerStatus Current power status
     */
    Bundle updateBlowerSpeedBitmap(int speed, int powerStatus);
}
