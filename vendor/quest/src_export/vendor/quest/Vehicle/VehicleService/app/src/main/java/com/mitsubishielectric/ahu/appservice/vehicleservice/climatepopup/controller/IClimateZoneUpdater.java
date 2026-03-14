/**
 * @file      IClimateZoneUpdater.java
 * @brief     This is class for climate aone view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

/**
 * @brief Class to provide the one update method.
 */
public interface IClimateZoneUpdater {

    /**
     * @brief Method to update the zone.
     * @param zone Current zone.
     */
    Bundle updateZone(int zone);
}

