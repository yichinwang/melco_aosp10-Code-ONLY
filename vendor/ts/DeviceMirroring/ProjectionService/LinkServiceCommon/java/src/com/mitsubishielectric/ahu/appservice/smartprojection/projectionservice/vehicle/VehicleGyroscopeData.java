/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    VehicleGyroscopeData.java
/// @brief    Vehicle Gyroscope Data.
/// @details  Vehicle Gyroscope Data.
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
 * Vehicle Gyroscope Data.
 */
public class VehicleGyroscopeData {

    /**
     * X axis rotation speed.
     */
    private float mRotationSpeedX;

    /**
     * Y axis rotation speed.
     */
    private float mRotationSpeedY;

    /**
     * Z axis rotation speed.
     */
    private float mRotationSpeedZ;

    /**
     * Get X axis rotation speed.
     *
     * @return X axis rotation speed.
     */
    public float getRotationSpeedX() {
        return mRotationSpeedX;
    }

    /**
     * Get Y axis rotation speed.
     *
     * @return Z axis rotation speed.
     */
    public float getRotationSpeedY() {
        return mRotationSpeedY;
    }

    /**
     * Get Z axis rotation speed.
     *
     * @return Z axis rotation speed.
     */
    public float getRotationSpeedZ() {
        return mRotationSpeedZ;
    }

    /**
     * Set X axis rotation speed.
     *
     * @param rotationSpeedX
     *         X axis rotation speed.
     */
    public void setRotationSpeedX(float rotationSpeedX) {
        this.mRotationSpeedX = rotationSpeedX;
    }

    /**
     * Set Y axis rotation speed.
     *
     * @param rotationSpeedY
     *         Y axis rotation speed.
     */
    public void setRotationSpeedY(float rotationSpeedY) {
        this.mRotationSpeedY = rotationSpeedY;
    }

    /**
     * Set Z axis rotation speed.
     *
     * @param rotationSpeedZ
     *         Z axis rotation speed.
     */
    public void setRotationSpeedZ(float rotationSpeedZ) {
        this.mRotationSpeedZ = rotationSpeedZ;
    }
}
