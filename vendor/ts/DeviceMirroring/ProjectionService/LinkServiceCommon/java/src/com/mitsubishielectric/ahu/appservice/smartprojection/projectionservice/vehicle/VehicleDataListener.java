/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    VehicleDataListener.java
/// @brief    Vehicle data listener.
/// @details  The monitor callback when the Vehicle data changes.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-07-07
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-07-07            xiaoyu-wang         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle;

import android.location.GpsSatellite;
import android.location.Location;
import android.location.GpsStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst.VehicleDrivingStatus;

/**
 * Vehicle data listener.
 */
public interface VehicleDataListener {

    /**
     * Notify the update of the night Mode when the vehicle's night Mode changes.
     *
     * @param nightMode
     *         night Mode
     */
    void onVehicleNightModeChanged(boolean nightMode);

    /**
     * Notify the vehicle info received.
     *
     * @param info
     *         vehicle info
     * @param serialNum
     *         serialNum info
     */
    void onVehicleInfoReceived(boolean info, boolean serialNum);

    /**
     * Notify the update of the gear level when the vehicle's gear position changes.
     *
     * @param gear
     *         gear level
     */
    void onVehicleGearChanged(VehicleGear gear);

    /**
     * Notify door status changed.
     */
    void onDoorStatusChanged(boolean[] doorStatus);

    /**
     * Notify tyre status changed.
     */
    void onTyreStatusChanged(float[] tyreStatus);

    /**
     * Notify the update of the parking state when the vehicle's parking break changes.
     *
     * @param parking
     *         parking
     */
    void onVehicleParkingBreakChanged(boolean parking);

    /**
     * Notify the update of the driving when the vehicle's driving state changes.
     *
     * @param status
     *         VehicleDrivingStatus
     */
    void onVehicleDrivingStatusChanged(VehicleDrivingStatus status);

    /**
     * Notify the update of the odometer when the vehicle's odometer changes.
     *
     * @param meter
     *         speed
     */
    void onVehicleOdometerChanged(int meter);

    /**
     * Notify the update of the fuel status when the vehicle's fuel status changes.
     *
     * @param fuelData
     *         fuel data
     */
    void onVehicleFuelStatusChanged(VehicleFuelData fuelData);

    /**
     * Notify hw key mic mute status by vcpu.
     *
     * @param status
     *         true press, false release
     */
    void onMicMuteHwKeyChanged(boolean status);

    /**
     * Notify hw key voice recognition status by vcpu.
     *
     * @param status
     *         true press, false release
     */
    void onVrHwKeyChanged(boolean status);

    /**
     * Notify hw key Pick Up status by vcpu.
     *
     * @param status
     *         true press, false release
     */
    void onPickUpHwKeyChanged(boolean status);

    /**
     * Notify the update of the Reverse Gear.
     *
     * @param isReverse
     *         is Reverse
     */
    void onReverseChanged(Boolean isReverse);
}
