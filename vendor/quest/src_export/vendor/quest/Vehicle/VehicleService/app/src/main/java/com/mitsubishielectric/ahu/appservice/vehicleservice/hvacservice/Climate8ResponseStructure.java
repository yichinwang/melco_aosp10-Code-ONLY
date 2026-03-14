/**
 * @file      Climate8ResponseStructure.java
 * @brief     This class represents the structure for Climate8 response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;

/**
 * @brief This class represents the structure for Climate8 response.
 */
public class Climate8ResponseStructure {

    /**
     * Variable to store the value of Rear Hvac Ctrl Stat.
     */
    private byte mRearHvacCtrlStat;

    /**
     * Variable to store the value of Rear Hvac Md Stat.
     */
    private byte mRearHvacMdStat;

    /**
     * Variable to store the value of Rear Hvac Blower.
     */
    private byte mRearBlower;

    /**
     * Variable to store the value of Rear Hvac Left temp.
     */
    private byte mRearHvacLeftTemp;

    /**
     * Variable to store the value of Rear Hvac right temp.
     */
    private byte mRearHvacRightTemp;

    /**
     * Variable to store the value of Rear Hvac lock.
     */
    private byte mRearHvacLock;

    /**
     * Variable to store the value of Rear Hvac auto stat.
     */
    private byte mRearHvacAutoStat;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public Climate8ResponseStructure() {
        entryLog();
        mRearHvacCtrlStat = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearHvacMdStat = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearBlower = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearHvacLeftTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearHvacRightTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearHvacLock = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearHvacAutoStat = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();

    }

    /**
     * @brief Getter method to get the value of Rear Hvac Ctrl stat.
     * @return byte[] : Rear hvac ctrl stat value.
     */
    public byte getRearHvacCtrlStat() {
        entryLog();
        exitLog();
        return mRearHvacCtrlStat;
    }

    /**
     * @brief Setter method to set the value of Rear Hvac Ctrl stat.
     * @param rearHvacCtrlStat : Rear hvac ctrl stat.
     */
    public void setRearHvacCtrlStat(byte rearHvacCtrlStat) {
        entryLog();
        this.mRearHvacCtrlStat = rearHvacCtrlStat;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Rear hvac md stat.
     * @return byte[] : rear hvac md stat value.
     */
    public byte getRearHvacMdStat() {
        entryLog();
        exitLog();
        return mRearHvacMdStat;
    }

    /**
     * @brief Setter method to set the value of Rear hvac md stat.
     * @param rearHvacMdStat : rear hvac md stat value.
     */
    public void setRearHvacMdStat(byte rearHvacMdStat) {
        entryLog();
        this.mRearHvacMdStat = rearHvacMdStat;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Rear blower.
     * @return byte[] : rear blower value.
     */
    public byte getRearBlower() {
        entryLog();
        exitLog();
        return mRearBlower;
    }

    /**
     * @brief Setter method to set the value of Rear blower.
     * @param rearBlower : rear blower value.
     */
    public void setRearBlower(byte rearBlower) {
        entryLog();
        this.mRearBlower = rearBlower;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Rear Left Temp.
     * @return byte[] : rear left temp value.
     */
    public byte getRearLeftTemp() {
        entryLog();
        exitLog();
        return mRearHvacLeftTemp;
    }

    /**
     * @brief Setter method to set the value of Rear left temp.
     * @param rearLeftTemp : rear left temp value.
     */
    public void setRearLeftTemp(byte rearLeftTemp) {
        entryLog();
        this.mRearHvacLeftTemp = rearLeftTemp;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Rear right temp.
     * @return byte[] : rear right temp value.
     */
    public byte getRearRightTemp() {
        entryLog();
        exitLog();
        return mRearHvacRightTemp;
    }

    /**
     * @brief Setter method to set the value of Rear right temp.
     * @param rearRightTemp : rear right temp value.
     */
    public void setRearRightTemp(byte rearRightTemp) {
        entryLog();
        this.mRearHvacRightTemp = rearRightTemp;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Rear lock.
     * @return byte[] : rear lock temp value.
     */
    public byte getRearLock() {
        entryLog();
        exitLog();
        return mRearHvacLock;
    }

    /**
     * @brief Setter method to set the value of Rear lock.
     * @param rearLock : rear lock temp value.
     */
    public void setRearLock(byte rearLock) {
        entryLog();
        this.mRearHvacLock = rearLock;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Rear auto stat.
     * @return byte[] : rear auto stat temp value.
     */
    public byte getRearAutoStat() {
        entryLog();
        exitLog();
        return mRearHvacAutoStat;
    }

    /**
     * @brief Setter method to set the value of Rear auto stat.
     * @param rearAutoStat : rear auto stat temp value.
     */
    public void setRearAutoStat(byte rearAutoStat) {
        entryLog();
        this.mRearHvacAutoStat = rearAutoStat;
        exitLog();
    }

}
