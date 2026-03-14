/**
 * @file      IDriverDistractionView.java
 * @brief     Interface class for Driver Distraction notification
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

/**
 * @brief Interface class for Driver Distraction notification
 */
public interface IDriverDistractionView {

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    void onVehicleMotionStateChanged(ERestrictionState state);
}
