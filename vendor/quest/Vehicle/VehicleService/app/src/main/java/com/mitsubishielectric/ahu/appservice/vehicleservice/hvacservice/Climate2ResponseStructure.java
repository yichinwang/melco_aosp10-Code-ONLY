/**
 * @file      Climate2ResponseStructure.java
 * @brief     This class represents the structure for Climate2 response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;

/**
 * @brief This class represents the structure for Climate2 response.
 */
public class Climate2ResponseStructure {

    /**
     * Variable to store the value of Air Condition.
     */
    private byte mAirCondition;

    /**
     * Variable to store the value of Max Air Condition.
     */
    private byte mMaxAirCondition;

    /**
     * Variable to store the value of Max Air Condition.
     */
    private byte mSyncStatus;

    /**
     * Variable to store the value of HVAC Front Power status.
     */
    private byte mHvacPower;

    /**
     * Variable to store the value of Front Defrost status.
     */
    private byte mFrontDefrost;

    /**
     * Variable to store the value of Rear Defrost status.
     */
    private byte mRearDefrost;

    /**
     * Variable to store the value of Front Auto Temperature.
     */
    private byte mFrontAutoTemp;

    /**
     * Variable to store the value of Recirculation.
     */
    private byte mRecirc;

    /**
     * Variable to store the value of Mode.
     */
    private byte mModeSts;

    /**
     * Variable to store the value of Front Blower speed.
     */
    private byte mFtBlwSpeed;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public Climate2ResponseStructure() {
        entryLog();
        mAirCondition = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mMaxAirCondition = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFrontAutoTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRecirc = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mModeSts = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSyncStatus = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHvacPower = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFrontDefrost = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearDefrost = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFtBlwSpeed = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();

    }

    /**
     * @brief Getter method to get the value of Air Condition.
     * @return byte[] : Air Condition value.
     */
    public byte getAirCondition() {
        entryLog();
        exitLog();
        return mAirCondition;
    }

    /**
     * @brief Setter method to set the value of Air Condition.
     * @param airCondition : Air Condition value.
     */
    public void setAirCondition(byte airCondition) {
        entryLog();
        this.mAirCondition = airCondition;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Max Air Condition.
     * @return byte[] : Max Air Condition value.
     */
    public byte getMaxAirCondition() {
        entryLog();
        exitLog();
        return mMaxAirCondition;
    }

    /**
     * @brief Setter method to set the value of Max Air Condition.
     * @param maxAirCondition : Max Air Condition value.
     */
    public void setMaxAirCondition(byte maxAirCondition) {
        entryLog();
        this.mMaxAirCondition = maxAirCondition;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Front Auto Temperature.
     * @return byte[] : Front Auto Temperature value.
     */
    public byte getFrontAutoTemperature() {
        entryLog();
        exitLog();
        return mFrontAutoTemp;
    }

    /**
     * @brief Setter method to set the value of Front Auto Temperature.
     * @param frontAutoTemperature : Front Auto Temperature value.
     */
    public void setFrontAutoTemperature(byte frontAutoTemperature) {
        entryLog();
        this.mFrontAutoTemp = frontAutoTemperature;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Recirculation.
     * @return byte[] : Recirculation value.
     */
    public byte getRecirculation() {
        entryLog();
        exitLog();
        return mRecirc;
    }

    /**
     * @brief Setter method to set the value of Recirculation.
     * @param recric : Recirculation value.
     */
    public void setRecirculation(byte recric) {
        entryLog();
        this.mRecirc = recric;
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
     * @brief Getter method to get the value of Sync.
     * @return byte : Sync status value.
     */
    public byte getSyncStatus() {
        entryLog();
        exitLog();
        return mSyncStatus;
    }

    /**
     * @brief Setter method to set the value of Sync.
     * @param syncStatus : Sync status value.
     */
    public void setSyncStatus(byte syncStatus) {
        entryLog();
        this.mSyncStatus = syncStatus;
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
     * @brief Getter method to get the value of Rear Defrost status.
     * @return byte : Rear Defrost status value.
     */
    public byte getRearDefrost() {
        entryLog();
        exitLog();
        return mRearDefrost;
    }

    /**
     * @brief Setter method to set the value of Rear Defrost status.
     * @param rearDefrost : Rear Defrost status value.
     */
    public void setRearDefrost(byte rearDefrost) {
        entryLog();
        this.mRearDefrost = rearDefrost;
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

}
