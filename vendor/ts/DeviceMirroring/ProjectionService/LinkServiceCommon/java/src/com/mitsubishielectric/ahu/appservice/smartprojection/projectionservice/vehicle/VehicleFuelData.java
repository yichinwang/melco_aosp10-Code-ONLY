/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    VehicleFuelData.java
/// @brief    Vehicle Fuel Data.
/// @details  Vehicle Fuel Data.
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

/**
 * Vehicle Fuel Data.
 */
public class VehicleFuelData {

    public static final int MAX_FUEL_STATUS_VALUE = 100;

    public static final int HASH_CODE_NUM = 31;

    /**
     * The Fuel Status info of the Vehicle.
     */
    private int mFuelStatus = MAX_FUEL_STATUS_VALUE;

    /**
     * The Fuel Warning info of the Vehicle.
     */
    private boolean mLowFuelStatus = false;

    /**
     * Get Fuel Status info.
     *
     * @return Fuel Status.
     */
    public int getFuelStatus() {
        return mFuelStatus;
    }

    /**
     * Get Low fuel status warning.
     *
     * @return Z axis Acceleration speed.
     */
    public boolean getLowFuelStatus() {
        return mLowFuelStatus;
    }

    /**
     * Set Fuel Status info.
     *
     * @param status
     *         Fuel Status info.
     */
    public void setFuelStatus(int status) {
        this.mFuelStatus = status;
    }

    /**
     * Set Low Fuel Status info.
     *
     * @param warning
     *         Low Fuel Status info.
     */
    public void setLowFuelStatus(boolean warning) {
        this.mLowFuelStatus = warning;
    }

    /**
     * Set Fuel data info.
     */
    public void setFuelData(VehicleFuelData value) {
        this.mFuelStatus = value.getFuelStatus();
        this.mLowFuelStatus = value.getLowFuelStatus();
    }

    @Override
    public boolean equals(Object other) {
        boolean result = false;
        if (other == null) {
            return result;
        }
        if (this.getClass() == other.getClass()) {
            VehicleFuelData otherObj = (VehicleFuelData) other;
            if (this.mFuelStatus == otherObj.getFuelStatus()
                && this.mLowFuelStatus == otherObj.getLowFuelStatus()) {
                result = true;
            }
        }
        return result;
    }

    @Override
    public int hashCode() {
        int result = mFuelStatus;
        result = result * HASH_CODE_NUM + (mLowFuelStatus == true ? 1 : 0);
        return result;
    }
}
