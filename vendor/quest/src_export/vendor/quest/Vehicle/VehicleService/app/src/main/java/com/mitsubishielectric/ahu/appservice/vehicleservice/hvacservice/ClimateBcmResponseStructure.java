/**
 * @file ClimateBcmResponseStructure.java
 * @brief This class represents the structure for Climate BCM response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;

/**
 * @brief This class represents the structure for Climate BCM response.
 */
public class ClimateBcmResponseStructure {

    /**
     * Variable to store the value of rear blower decrement button.
     */
    private byte mRearBlowerDecrementBtn;

    /**
     * Variable to store the value of rear blower increment button.
     */
    private byte mRearBlowerIncrementBtn;

    /**
     * Variable to store the value of rear blower status.
     */
    private byte mRearBlowerStatus;

    /**
     * Variable to store the value of rear blower lock status.
     */
    private byte mRearBlowerLockStatus;

    /**
     * Variable to store the value of rear blower speed.
     */
    private byte mRearBlowerSpeed;

    /**
     * @brief Default constructor to initialize variables to default value.
     */

    public ClimateBcmResponseStructure() {
        mRearBlowerDecrementBtn = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearBlowerIncrementBtn = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearBlowerStatus = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearBlowerLockStatus = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearBlowerSpeed = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
    }

    /**
     * @brief Getter method to get the value of rear blower decrement button .
     * @return byte[] : rear blower decrement button value.
     */
    public byte getRearBlowerDecrementBtn() {
        return mRearBlowerDecrementBtn;
    }

    /**
     * @brief Setter method to set the value of rear blower decrement button.
     * @param mRearBlowerDecrementBtn : rear blower decrement button value.
     */
    public void setRearBlowerDecrementBtn(byte mRearBlowerDecrementBtn) {
        this.mRearBlowerDecrementBtn = mRearBlowerDecrementBtn;
    }

    /**
     * @brief Getter method to get the value of rear blower increment button .
     * @return byte[] : rear blower increment button value.
     */
    public byte getRearBlowerIncrementBtn() {
        return mRearBlowerIncrementBtn;
    }

    /**
     * @brief Setter method to set the value of rear blower increment button.
     * @param mRearBlowerIncrementBtn : rear blower increment button value.
     */
    public void setRearBlowerIncrementBtn(byte mRearBlowerIncrementBtn) {
        this.mRearBlowerIncrementBtn = mRearBlowerIncrementBtn;
    }

    /**
     * @brief Getter method to get the value of rear blower status.
     * @return byte[] : rear blower status value.
     */
    public byte getRearBlowerStatus() {
        return mRearBlowerStatus;
    }

    /**
     *  @brief Setter method to set the value of rear blower status.
     * @param  mRearBlowerStatus : rear blower status value.
     */
    public void setRearBlowerStatus(byte mRearBlowerStatus) {
        this.mRearBlowerStatus = mRearBlowerStatus;
    }

    /**
     *  @brief Getter method to get the value of rear blower lock status.
     * @return byte[] : rear blower lock status value.
     */
    public byte getRearBlowerLockStatus() {
        return mRearBlowerLockStatus;
    }

    /**
     *  @brief Setter method to set the value of rear blower lock status.
     * @param  mRearBlowerLockStatus : rear blower lock status.
     */
    public void setRearBlowerLockStatus(byte mRearBlowerLockStatus) {
        this.mRearBlowerLockStatus = mRearBlowerLockStatus;
    }

    /**
     *  @brief Getter method to get the value of blower speed.
     * @return byte[] : blower speed value .
     */
    public byte getRearBlowerSpeed() {
        return mRearBlowerSpeed;
    }

    /**
     *  @brief Setter method to set the value of blower speed.
     * @param  mRearBlowerSpeed : blower speed value.
     */
    public void setRearBlowerSpeed(byte mRearBlowerSpeed) {
        this.mRearBlowerSpeed = mRearBlowerSpeed;
    }
}
