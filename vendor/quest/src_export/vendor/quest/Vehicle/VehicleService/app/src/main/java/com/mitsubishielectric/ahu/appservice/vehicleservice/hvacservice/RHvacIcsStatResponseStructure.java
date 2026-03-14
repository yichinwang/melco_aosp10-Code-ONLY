/**
 * @file RHvacIcsStatResponseStructure.java
 * @brief This class represents the structure for R_Hvac_Ics_Stat status getting request.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Resmi T M
 */


package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class RHvacIcsStatResponseStructure {

    /**
     * Variable to store rear hvac power
     */
    private byte mRearHvacCtrlStat;

    /**
     * Variable to store rear auto
     */
    private byte mRearAuto;

    /**
     * Variable to store fan speed
     */
    private byte mFanSpeed;

    /**
     * Variable to store rear lock
     */
    private byte mRearLock;

    /**
     * Variable to store rear mode
     */
    private byte mRearMode;

    /**
     * Variable to store Atc temperature
     */
    private byte mRAtcTemp;

    /**
     * Variable to store rMtc temperature
     */
    private byte mRMtcTemp;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public RHvacIcsStatResponseStructure() {
        TraceLog.entryLog();
        mFanSpeed = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearMode = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRAtcTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRMtcTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearLock = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearAuto = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearHvacCtrlStat = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get rear hvac power
     * @return
     */
    public byte getRearHvacCtrlStat() {
        return mRearHvacCtrlStat;
    }

    /**
     * @brief Method to set rear hvac power
     * @param rearPower : rear power
     */
    public void setRearHvacCtrlStat(byte rearPower) {
        mRearHvacCtrlStat = rearPower;
    }

    /**
     * @brief Method to get rear auto
     * @return byte
     */
    public byte getRearAuto() {
        return mRearAuto;
    }

    /**
     * @brief Method to set rear auto
     * @param rearAuto : rear auto
     */
    public void setRearAuto(byte rearAuto) {
        mRearAuto = rearAuto;
    }

    /**
     * @return
     */
    public byte getFanSpeed() {
        return mFanSpeed;
    }

    /**
     * @param fanSpeed : fan speed
     */
    public void setFanSpeed(byte fanSpeed) {
        mFanSpeed = fanSpeed;
    }

    /**
     * @param rearLock :rear lock
     */
    public void setRearLock(byte rearLock) {
        mRearLock = rearLock;
    }

    /**
     * @return byte
     */
    public byte getRearLock() {
        return mRearLock;
    }

    /**
     * @return
     */
    public byte getRearMode() {
        return mRearMode;
    }

    /**
     * @param rearMode : rear mode
     */
    public void setRearMode(byte rearMode) {
        this.mRearMode = rearMode;
    }

    /**
     * @brief Method to get rear atc temp
     * @return byte : rear mtc temp
     */
    public byte getRearAtcTemp() {
        return mRAtcTemp;
    }

    /**
     * @brief Method to set rear atc temp
     * @param rearAtcTemp : rear atc temp
     */
    public void setRearAtcTemp(byte rearAtcTemp) {
        this.mRAtcTemp = rearAtcTemp;
    }

    /**
     * @brief Method to get rearmtc temp
     * @return byte : rear mtc temp
     */

    public byte getRearMtcTemp() {
        return mRMtcTemp;
    }

    /**
     * @brief Method to set rear auto
     * @param rearMtcTemp :rearMtcTemp
     */
    public void setRearMtcTemp(byte rearMtcTemp) {
        this.mRMtcTemp = rearMtcTemp;
    }

}
