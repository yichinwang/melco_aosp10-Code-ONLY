/**
 * @file       IClimatePopUpController.java
 * @brief      IClimatePopUpController class provides all functionality related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.StatusUpdateException;

/**
 * @breif Interface class to provide the structure data.
 */
public interface IClimatePopUpController {

    /**
     * @brief Method to app visibility in foreground.
     * @param isVisible Visible or not.
     */
    void setClimateVisibility(boolean isVisible);

    /**
     * @brief Method to app visibility in foreground.
     * @param isVisible Visible or not.
     */
    void setRearScreenVisibility(boolean isVisible);

    /**
     * @brief Method to set the context value.
     * @param context Current context.
     */
    void setContext(Context context);

    /**
     * @brief Method update the climate power status.
     */
    void onClimatePowerStatusChanged(int hvacPowerZone, int status,
                                     int lastHavcPowerStatus) throws StatusUpdateException;

    /**
     * @brief Method to update blower mode.
     */
    void onBlowerModeChanged(int zone, int mode, int speed) throws StatusUpdateException;

    /**
     * @breif Method to update the auto status.
     * @param status int status.
     */
    void onAutoStatusChanged(int zone, int status) throws StatusUpdateException;

    /**
     * @brief method to show the max pop up change status.
     * @param type Max def type.
     */
    void onMaxDefStatusChanged(int type) throws StatusUpdateException;

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param temp Temp change value.
     */
    void onTempChanged(int zone, int temp, boolean isPopupNotRequired) throws StatusUpdateException;

    /**
     * @brief Method to update the unit change changed.
     * @param zone Zone.
     * @param temp Temp change value.
     */
    void onUnitChanged(int zone, int temp) throws StatusUpdateException;

    /**
     * @brief Method to update the sync status.
     * @param status Status.
     */
    void onSyncStateChange(int status) throws StatusUpdateException;

    /**
     * @brief Method to open the blower speed pop up.
     * @param speed blower speed.
     */
    void onBlowerSpeedChanged(int zone, int speed) throws StatusUpdateException;

    /**
     * @brief This interface notify the change in heated seat status.
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : Value of the status.
     * @param isPopupRequired : Value to show popup.
     */
    void notifyHeatedSeatStatus(int seatZone, int heatedSeatStatus,
                                boolean isPopupRequired) throws StatusUpdateException;

    /**
     * @brief This interface notify the change in heated seat status.
     * @param seatZone : seat zone.
     * @param errorStatus : Value of the status.
     */
    void notifyHeatedSeatErrorStatus(int seatZone, int errorStatus) throws StatusUpdateException;

    /**
     * @brief This interface notify the change in vented sat status.
     * @param isWorking : status value.
     */
    void notifyHeatedSeatWorkingStatus(boolean isWorking);

    /**
     * @brief This interface notify the change in vented seat .
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : value of the status.
     * @param isPopupRequired : Value to show popup.
     */
    void notifyVentedSeatStatus(int seatZone, int heatedSeatStatus,
                                boolean isPopupRequired) throws StatusUpdateException;

    /**
     * @brief This interface notify the change in vented seat .
     * @param seatZone : seat zone.
     * @param errorStatus : value of the status.
     */
    void notifyVentedSeatErrorStatus(int seatZone, int errorStatus) throws StatusUpdateException;

    /**
     * @brief This interface notify the change in vented sat status.
     * @param isWorking : status value.
     */
    void notifyVentedSeatWorkingStatus(boolean isWorking);

    /**
     * @brief This interface notify the change in heated steering status.
     * @param heatedSteeringStatus : status value.
     */
    void notifyHeatedSteeringStatus(int heatedSteeringStatus, boolean isPopupRequired) throws StatusUpdateException;

    /**
     * @brief This interface notify the change in heated steering status.
     * @param errorStatus : status value.
     */
    void notifyHeatedSteeringErrorStatus(int errorStatus) throws StatusUpdateException;

    /**
     * @brief This interface notify the change in heated steering status.
     * @param isWorking : status value.
     */
    void notifyHeatedSteeringWorkingStatus(boolean isWorking);

    /**
     * @brief This interface notify the change in heated steering status.
     * @param isWorking : status value.
     */
    void notifyHvacWorkingStatus(boolean isWorking);

    /**
     * @brief Method to cancel all climate pop up.
     */
    void cancelClimatePopup();

    /**
     * @breif Method to update the climate and temp view.
     * @param zone Current zone.
     */
    void openStatusClimateOffPopUp(int zone);

    /**
     * @breif Method to open the climate temp view on the given
     *        temp zone.
     * @param zone Current driver zone.
     * @param isHardKey flag to check call is from hard key or from status bar.
     */
    void openClimateTempView(int zone, boolean isHardKey);

    /**
     * @breif Method to open the climate temp view on the given
     *        temp zone.
     * @param zone Current driver zone.
     */
    void openComfortDetailsPager(int zone);

    /**
     * @brief Method to update the Comfort completed.
     */
    void notifyComfortAvailabilityComplete();

    /**
     * @brief Method to update the temp changed.
     * @param zone Zone.
     * @param temp Temp change value.
     */
    void onStatusTempChanged(int zone, int temp) throws StatusUpdateException;

    /**
     * @brief This interface notify the change in vented seat to Status bar only.
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : value of the status.
     */
    void notifyStatusBarVentedSeatStatus(int seatZone, int heatedSeatStatus) throws StatusUpdateException;

    /**
     * @brief This interface notify the change in heated seat status to status Bar only.
     * @param seatZone : seat zone.
     * @param heatedSeatStatus : Value of the status.
     */
    void notifyStatusBarHeatedSeatStatus(int seatZone, int heatedSeatStatus) throws StatusUpdateException;

    /**
     * @brief This interface notify the when alternate rear blower is available.
     */
    void notifyAlternateRearBlowerAvailability() throws StatusUpdateException;

}
