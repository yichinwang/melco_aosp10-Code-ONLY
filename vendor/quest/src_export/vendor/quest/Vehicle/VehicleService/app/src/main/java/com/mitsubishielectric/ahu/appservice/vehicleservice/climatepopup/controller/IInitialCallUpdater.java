/**
 * @file       ClimatePopUpController.java
 * @brief      ClimatePopUpController class provides all functionality related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

/**
 * @breif Interface class to check that the changes the initial call status.
 */
public interface IInitialCallUpdater {

    /**
     * @brief Method to update the initial call.
     * @param isInitialCall Initial call status.
     */
    void updateInitialCall(boolean isInitialCall);
}
