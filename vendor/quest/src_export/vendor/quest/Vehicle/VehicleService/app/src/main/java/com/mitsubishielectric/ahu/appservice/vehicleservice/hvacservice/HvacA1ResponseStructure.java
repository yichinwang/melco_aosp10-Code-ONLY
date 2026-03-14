/**
 * @file HvacA1ResponseStructure.java
 * @brief This class represents the structure for Hvac_A1 response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Dhanya T
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;


public class HvacA1ResponseStructure {

    /**
     * Variable to store the value of Air Condition.
     */
    private byte mAirCondition;
    /**
     * Variable to store the value of Max Air Condition.
     */
    private byte mMaxAirCondition;

    /**
     * Variable to store the value of Front Auto Temperature.
     */
    private byte mFrontAutoTemp;

    /**
     * Variable to store the value of Rear Defrost status.
     */
    private byte mRearDefrost;

    /**
     * Variable to store the value of Recirculation.
     */
    private byte mRecirc;

    /**
     * Variable to store the value of Sync Status.
     */
    private byte mSyncStatus;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public HvacA1ResponseStructure() {
        entryLog();
        mAirCondition = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mMaxAirCondition = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mFrontAutoTemp = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearDefrost = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRecirc = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mSyncStatus = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();
    }

    /**
     * @return byte[] : Air Condition value.
     * @brief Getter method to get the value of Air Condition.
     */
    public byte getAirCondition() {
        entryLog();
        exitLog();
        return mAirCondition;
    }

    /**
     * @param airCondition : Air Condition value.
     * @brief Setter method to set the value of Air Condition.
     */
    public void setAirCondition(byte airCondition) {
        entryLog();
        this.mAirCondition = airCondition;
        exitLog();
    }

    /**
     * @return byte[] : Max Air Condition value.
     * @brief Getter method to get the value of Max Air Condition.
     */
    public byte getMaxAirCondition() {
        entryLog();
        exitLog();
        return mMaxAirCondition;
    }

    /**
     * @param maxAirCondition : Max Air Condition value.
     * @brief Setter method to set the value of Max Air Condition.
     */
    public void setMaxAirCondition(byte maxAirCondition) {
        entryLog();
        this.mMaxAirCondition = maxAirCondition;
        exitLog();
    }

    /**
     * @return byte[] : Front Auto Temperature value.
     * @brief Getter method to get the value of Front Auto Temperature.
     */
    public byte getFrontAutoTemperature() {
        entryLog();
        exitLog();
        return mFrontAutoTemp;
    }

    /**
     * @param frontAutoTemperature : Front Auto Temperature value.
     * @brief Setter method to set the value of Front Auto Temperature.
     */
    public void setFrontAutoTemperature(byte frontAutoTemperature) {
        entryLog();
        this.mFrontAutoTemp = frontAutoTemperature;
        exitLog();
    }

    /**
     * @return byte : Rear Defrost status value.
     * @brief Getter method to get the value of Rear Defrost status.
     */
    public byte getRearDefrost() {
        entryLog();
        exitLog();
        return mRearDefrost;
    }

    /**
     * @param rearDefrost : Rear Defrost status value.
     * @brief Setter method to set the value of Rear Defrost status.
     */
    public void setRearDefrost(byte rearDefrost) {
        entryLog();
        this.mRearDefrost = rearDefrost;
        exitLog();
    }

    /**
     * @return byte[] : Recirculation value.
     * @brief Getter method to get the value of Recirculation.
     */
    public byte getRecirculation() {
        entryLog();
        exitLog();
        return mRecirc;
    }

    /**
     * @param recric : Recirculation value.
     * @brief Setter method to set the value of Recirculation.
     */
    public void setRecirculation(byte recric) {
        entryLog();
        this.mRecirc = recric;
        exitLog();
    }


    /**
     * @return byte : Sync status value.
     * @brief Getter method to get the value of Sync.
     */
    public byte getSyncStatus() {
        entryLog();
        exitLog();
        return mSyncStatus;
    }

    /**
     * @param syncStatus : Sync status value.
     * @brief Setter method to set the value of Sync.
     */
    public void setSyncStatus(byte syncStatus) {
        entryLog();
        this.mSyncStatus = syncStatus;
        exitLog();
    }

}
