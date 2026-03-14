/**
 * @file      FtHvacIcsStatResponseStructure.java
 * @brief     This class represents the structure for Ft_Hvac_Ics_Stat response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Dhanya T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;

public class FtHvacIcsStatResponseStructure {

    /**
     * Variable to store the value of Front Defrost status.
     */
    private byte mFrontDefrost;

    /**
     * Variable to store the value of Mode.
     */
    private byte mModeSts;

    /**
     * Variable to store the value of HVAC Front Power status.
     */
    private byte mHvacPower;

    /**
     * Variable to store the value of Front Blower speed.
     */
    private byte mFtBlwSpeed;

    /**
     * Variable to store the value of Driver Temp.
     */
    private byte mDriverTemp;

    /**
     * Variable to store the value of Passenger Temp.
     */
    private byte mPassengerTemp;

    /**
     * Variable to store the value of Driver MTC temp.
     */
    private byte mMtcDriverTemp;

    /**
     * Variable to store the value of Passenger MTC temp.
     */
    private byte mMtcPassengerTemp;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public FtHvacIcsStatResponseStructure() {
        entryLog();
        mModeSts = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFrontDefrost = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHvacPower = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFtBlwSpeed = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mDriverTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mPassengerTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mMtcDriverTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mMtcPassengerTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Mode.
     * @return byte[] : mode value.
     */
    public byte getModeSts() {
        entryLog();
        exitLog();
        return mModeSts;
    }

    /**
     * @brief Setter method to set the value of Mode.
     * @param modeStatus : mode value.
     */
    public void setModeSts(byte modeStatus) {
        entryLog();
        this.mModeSts = modeStatus;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Front Defrost status.
     * @return byte : Front Defrost status value.
     */
    public byte getFrontDefrost() {
        entryLog();
        exitLog();
        return mFrontDefrost;
    }

    /**
     * @brief Setter method to set the value of Front Defrost status.
     * @param frontDefrost : Front Defrost status value.
     */
    public void setFrontDefrost(byte frontDefrost) {
        entryLog();
        this.mFrontDefrost = frontDefrost;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of HVAC Power Front status.
     * @return byte : HVAC Power status value.
     */
    public byte getHvacPower() {
        entryLog();
        exitLog();
        return mHvacPower;
    }

    /**
     * @brief Setter method to set the value of HVAC Power Front status.
     * @param hvacPower : HVAC Power status value.
     */
    public void setHvacPower(byte hvacPower) {
        entryLog();
        this.mHvacPower = hvacPower;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Front Blower.
     * @return byte[] : front blower speed.
     */
    public byte getFrontBlowerSpeed() {
        entryLog();
        exitLog();
        return mFtBlwSpeed;
    }

    /**
     * @brief Setter method to set the value of Front Blower.
     * @param ftBlwSpeed : front blower speed.
     */
    public void setFrontBlowerSpeed(byte ftBlwSpeed) {
        entryLog();
        this.mFtBlwSpeed = ftBlwSpeed;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Driver temp.
     * @return byte[] : Driver Temp value.
     */
    public byte getDriverTemp() {
        entryLog();
        exitLog();
        return mDriverTemp;
    }

    /**
     * @brief Setter method to set the value of Driver temp.
     * @param driverTemp : Driver Temp value.
     */
    public void setDriverTemp(byte driverTemp) {
        entryLog();
        this.mDriverTemp = driverTemp;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Passenger temp.
     * @return byte[] : Passenger value.
     */
    public byte getPassTemp() {
        entryLog();
        exitLog();
        return mPassengerTemp;
    }

    /**
     * @brief Setter method to set the value of Passenger temp.
     * @param passTemp : Passenger value.
     */
    public void setPassTemp(byte passTemp) {
        entryLog();
        this.mPassengerTemp = passTemp;
        exitLog();
    }

    /**
     * @brief  Method to get the value of MTC driver temp.
     * @return byte[] : MTC driver value.
     */
    public byte getMtcDriverTemp() {
        entryLog();
        exitLog();
        return mMtcDriverTemp;
    }

    /**
     * @brief Method to set MTC driver temp.
     * @param mtcDriverTemp : MTC driver value.
     */
    public void setMtcDriverTemp(byte mtcDriverTemp) {
        entryLog();
        mMtcDriverTemp = mtcDriverTemp;
        exitLog();
    }

    /**
     * @brief  Method to get the value of MTC passenger temp.
     * @return byte[] : MTC passenger value.
     */
    public byte getMtcPassengerTemp() {
        entryLog();
        exitLog();
        return mMtcPassengerTemp;
    }

    /**
     * @brief Method to set MTC passenger temp.
     * @param mtcPassengerTemp : MTC passenger value.
     */
    public void setMtcPassengerTemp(byte mtcPassengerTemp) {
        entryLog();
        mMtcPassengerTemp = mtcPassengerTemp;
        exitLog();
    }

}
