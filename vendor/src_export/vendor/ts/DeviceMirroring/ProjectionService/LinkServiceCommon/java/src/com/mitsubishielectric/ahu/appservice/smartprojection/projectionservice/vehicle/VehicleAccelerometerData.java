/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    VehicleAccelerometerData.java
/// @brief    Vehicle Accelerometer Data.
/// @details  Vehicle Accelerometer Data.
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
 * Vehicle Accelerometer Data.
 */
public class VehicleAccelerometerData {

    /**
     * X axis Acceleration speed.
     */
    private float mAccelerationX;

    /**
     * Y axis Acceleration speed.
     */
    private float mAccelerationY;

    /**
     * Z axis Acceleration speed.
     */
    private float mAccelerationZ;

    /**
     * Get X axis Acceleration speed.
     *
     * @return X axis Acceleration speed.
     */
    public float getAccelerationX() {
        return mAccelerationX;
    }

    /**
     * Get Y axis Acceleration speed.
     *
     * @return Z axis Acceleration speed.
     */
    public float getAccelerationY() {
        return mAccelerationY;
    }

    /**
     * Get Z axis Acceleration speed.
     *
     * @return Z axis Acceleration speed.
     */
    public float getAccelerationZ() {
        return mAccelerationZ;
    }

    /**
     * Set X axis Acceleration speed.
     *
     * @param accelerationX
     *         X axis Acceleration speed.
     */
    public void setAccelerationX(float accelerationX) {
        this.mAccelerationX = accelerationX;
    }

    /**
     * Set Y axis Acceleration speed.
     *
     * @param accelerationY
     *         Y axis Acceleration speed.
     */
    public void setAccelerationY(float accelerationY) {
        this.mAccelerationY = accelerationY;
    }

    /**
     * Set Z axis Acceleration speed.
     *
     * @param accelerationZ
     *         Z axis Acceleration speed.
     */
    public void setAccelerationZ(float accelerationZ) {
        this.mAccelerationZ = accelerationZ;
    }
}
