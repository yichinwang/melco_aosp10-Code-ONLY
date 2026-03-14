/**
 * @file      SettingResponseStructurePNet.java
 * @brief     This class represents the structure for setting response
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Swarna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

/**
 * @brief This class represents the structure for setting response.
 */
public class SettingResponseStructurePNet {

    /**
     * Variable to store the value of Forward Collision Warning state.
     */
    private byte mFcwState;

    /**
     * Variable to store the value of Forward Collision Warning Brake On Status.
     */
    private byte mFcwBrkOn;

    /**
     * Variable to store the value of Forward Collision Sensitivity value.
     */
    private byte mFsFcwPlusActivationMode;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public SettingResponseStructurePNet() {
        entryLog();
        mFcwState = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFcwBrkOn = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFsFcwPlusActivationMode = VsmServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();
    }

    /**
     * @brief Method to get Forward Collision Warning state.
     * @return byte : Forward Collision Warning state value.
     */
    public byte getFcwState() {
        return mFcwState;
    }

    /**
     * @brief Method to set Forward Collision Warning state.
     * @param fcwState : Forward Collision Warning state value.
     */
    public void setFcwState(byte fcwState) {
        this.mFcwState = fcwState;
    }

    /**
     * @brief Method to get Forward Collision Warning Brake On Status.
     * @return byte : Forward Collision Warning Brake On Status.
     */
    public byte getFcwBrkOn() {
        return mFcwBrkOn;
    }

    /**
     * @brief Method to set Forward Collision Warning Brake On Status.
     * @param fcwBrkOn : Forward Collision Warning Brake On Status.
     */
    public void setFcwBrkOn(byte fcwBrkOn) {
        this.mFcwBrkOn = fcwBrkOn;
    }

    /**
     * @brief Method to get Forward Collision Sensitivity value.
     * @return byte : Forward Collision Sensitivity value.
     */
    public byte getFsFcwPlusActivationMode() {
        return mFsFcwPlusActivationMode;
    }

    /**
     * @brief Method to set Forward Collision Sensitivity value.
     * @param fsFcwPlusActivationMode : Forward Collision Sensitivity value.
     */
    public void setFsFcwPlusActivationMode(byte fsFcwPlusActivationMode) {
        this.mFsFcwPlusActivationMode = fsFcwPlusActivationMode;
    }
}