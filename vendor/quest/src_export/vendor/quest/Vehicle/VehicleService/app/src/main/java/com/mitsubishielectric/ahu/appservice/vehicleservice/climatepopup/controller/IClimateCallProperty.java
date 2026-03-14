/**
 * @file       ClimatePopUpController.java
 * @brief      ClimatePopUpController class provides all functionality related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

/**
 * @breif Interface class to provide the method structure.
 */
public interface IClimateCallProperty {

    /**
     * @breif Method to get the status.
     * @return status.
     */
    boolean ismIsInitialCall();

    /**
     * @return status.
     * @breif Method to get the status.
     */
    boolean isSeatInitialCall();

    /**
     * @breif Method to reset Seat initialization status.
     */
    void resetSeatInitialCallStatus();

    /**
     * @breif Method to set the current index.
     * @param index current page index.
     */
    void setUserCurrentIndex(int index);

    /**
     * @breif Method to set the rear tab available or not.
     * @param isAvailable rear tab available or not.
     */
    void setRearTabAvailable(boolean isAvailable);

    /**
     * @breif Method to set the seat tab available or not.
     * @param isAvailable seat tab available or not.
     */
    void setSeatTabAvailable(boolean isAvailable);

    /**
     * @breif Method to show the popup in screen.
     * @return Current screen check.
     */
    boolean showInScreen();

    /**
     * @breif Method to get the status for HVAC-Popup.
     * @return status.
     */
    boolean isPopupInitialCall();

    /**
     * @breif Method to reset the timer.
     */
    void resetTimerDuringIgnition();

}
