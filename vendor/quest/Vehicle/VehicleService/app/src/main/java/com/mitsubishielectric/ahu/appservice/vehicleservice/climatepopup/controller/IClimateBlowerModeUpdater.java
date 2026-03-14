/**
 * @file       IClimateBlowerModeUpdater.java
 * @brief      IClimateBlowerModeUpdater class provides all functionality related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

/**
 * @brief Interface class for the blower mode update.
 */
public interface IClimateBlowerModeUpdater {

    /**
     * @breif Method to update the nav bar blower mode.
     * @param mode Blower mode.
     * @param zone Blower zone
     */
    Bundle updateBlowerModeBitmap(int mode, int zone);
}
