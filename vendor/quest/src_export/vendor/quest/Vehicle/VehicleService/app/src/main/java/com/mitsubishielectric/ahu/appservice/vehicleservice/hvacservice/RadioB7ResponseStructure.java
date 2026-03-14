/**
 * @file      RadioB7ResponseStructure.java
 * @brief     This class represents the structure for RadioB7 response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;

/**
 * @brief This class represents the structure for RadioB7 response.
 */
public class RadioB7ResponseStructure {

    /**
     * Variable to store the value of Rear auto.
     */
    private byte mRearAuto;

    /**
     * Variable to store the value of Rear hvac.
     */
    private byte mRearHvacSwRq;

    /**
     * Variable to store the value of Rear Mode Panel.
     */
    private byte mRearModePanel;

    /**
     * Variable to store the value of Rear Mode Floor.
     */
    private byte mRearModeFloor;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public RadioB7ResponseStructure() {
        entryLog();
        mRearAuto = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearHvacSwRq = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearModePanel = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mRearModeFloor = HvacServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();

    }

    /**
     * @brief Getter method to get the value of Rear Auto status.
     * @return byte[] : Rear Auto value.
     */
    public byte getRearAutoStatus() {
        entryLog();
        exitLog();
        return mRearAuto;
    }

    /**
     * @brief Setter method to set the value of Rear Auto.
     * @param rearAuto : Rear Auto value.
     */
    public void setRearAuto(byte rearAuto) {
        entryLog();
        this.mRearAuto = rearAuto;
        exitLog();
    }

    /**
     * @brief Getter method to get the value of Rear Hvac status.
     * @return byte[] : Rear Hvac value.
     */
    public byte getRearHvacSwRq() {
        return mRearHvacSwRq;
    }

    /**
     * @brief Setter method to set the value of Rear Hvac status.
     * @param rearHvacSwRq : Rear Hvac value.
     */
    public void setRearHvacSwRq(byte rearHvacSwRq) {
        this.mRearHvacSwRq = rearHvacSwRq;
    }

    /**
     * @brief Getter method to get the value of Rear Mode panel status.
     * @return byte[] : Rear Auto value.
     */
    public byte getRearModePanel() {
        return mRearModePanel;
    }

    /**
     * @brief Setter method to set the value of Rear mode panel.
     * @param rearModePanel : Rear Mode panel value.
     */
    public void setRearModePanel(byte rearModePanel) {
        this.mRearModePanel = rearModePanel;
    }

    /**
     * @brief Getter method to get the value of Rear mode floor status.
     * @return byte[] : Rear Auto value.
     */
    public byte getRearModeFloor() {
        return mRearModeFloor;
    }

    /**
     * @brief Setter method to set the value of Rear mode floor.
     * @param rearModeFloor : Rear Mode Floor value.
     */
    public void setRearModeFloor(byte rearModeFloor) {
        this.mRearModeFloor = rearModeFloor;
    }
}
