/**
 * @file      IClimateTempUpdater.java
 * @brief     This is class for climate temp view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

/**
 * @brief Class to provide the structure for sync change update.
 */
public interface IClimateSyncStateUpdater {

    /**
     * @brief Method to update the sync state.
     * @param state driver or passenger.
     */
    Bundle updateSyncState(int state);
}
