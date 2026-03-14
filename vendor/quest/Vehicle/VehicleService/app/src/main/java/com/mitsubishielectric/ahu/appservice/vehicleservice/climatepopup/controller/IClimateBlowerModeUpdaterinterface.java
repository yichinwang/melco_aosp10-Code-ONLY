package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.os.Bundle;

public interface IClimateBlowerModeUpdaterinterface {

    /**
     * @brief Method to update the color.
     * @param zone Current zone.
     * @param  mode Current mode
     */
    Bundle updateColor(int mode, int zone);

    /**
     * @brief Method to update the Iconcolor.
     * @param  mode Current mode
     */
    Bundle updateIconColor(int mode);
}
