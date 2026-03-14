/**
 * @file      ISeatLevelTextUpdater.java
 * @brief     This is class for climate temp view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

/**
 * @breif Class to provide the passenger seat update.
 */
public interface ISeatLevelTextUpdater {

    /**
     * @brief Method to update the seat  level text.
     * @param level status level.
     */
    Bundle updateSeatLevelText(int level);
}
