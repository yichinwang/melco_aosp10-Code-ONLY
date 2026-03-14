/**
 * @file      Cswma1StatusResponseStructure.java
 * @brief     This class represents the structure for Status CSWM_A1 response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Dhanya T
 */


package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

/**
 * @brief This class represents the structure for Status CSWM_A1 response.
 */
public class Cswma1StatusResponseStructure {

    /**
     * Variable to store the value of Heated seat left status.
     */
    private byte mHeatedSeatFlStatus;

    /**
     * Variable to store the value of Heated seat right status.
     */
    private byte mHeatedSeatFrStatus;

    /**
     * Variable to store the value of vented seat left status.
     */
    private byte mVentedSeatFlStatus;

    /**
     * Variable to store the value of vented seat right status.
     */
    private byte mVentedSeatFrStatus;

    /**
     * Variable to store the value of heat steering status.
     */
    private byte mHeatedSteeringStatus;

    /**
     * Variable to store the value of heat steering status2.
     */
    private byte mHeatedSteeringStatus2;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public Cswma1StatusResponseStructure() {
        entryLog();
        mHeatedSeatFlStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeatedSeatFrStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mVentedSeatFlStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mVentedSeatFrStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeatedSteeringStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeatedSteeringStatus2 = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        exitLog();
    }

    /**
     * @brief Method to get Heated seat fl status.
     * @return byte : heated seat fl status.
     */
    public byte getHeatedSeatFlStatus() {
        entryLog();
        exitLog();
        return mHeatedSeatFlStatus;
    }

    /**
     * @brief Method to set Heated seat fl status.
     * @param heatedSeatFlStatus : heated seat fl status.
     */
    public void setHeatedSeatFlStatus(byte heatedSeatFlStatus) {
        entryLog();
        this.mHeatedSeatFlStatus = heatedSeatFlStatus;
        exitLog();
    }

    /**
     * @brief Method to get Heated seat fr status.
     * @return byte : heated seat fr status.
     */
    public byte getHeatedSeatFrStatus() {
        entryLog();
        exitLog();
        return mHeatedSeatFrStatus;
    }

    /**
     * @brief Method to set Heated seat fr status.
     * @param heatedSeatFrStatus : heated seat fr status.
     */
    public void setHeatedSeatFrStatus(byte heatedSeatFrStatus) {
        entryLog();
        this.mHeatedSeatFrStatus = heatedSeatFrStatus;
        exitLog();
    }

    /**
     * @brief Method to get Vented seat fl status.
     * @return byte : vented seat fl status.
     */
    public byte getVentedSeatFlStatus() {
        entryLog();
        exitLog();
        return mVentedSeatFlStatus;
    }

    /**
     * @brief Method to set Vented seat fl status.
     * @param ventedSeatFlStatus : vented seat fl status.
     */
    public void setVentedSeatFlStatus(byte ventedSeatFlStatus) {
        entryLog();
        exitLog();
        this.mVentedSeatFlStatus = ventedSeatFlStatus;
    }

    /**
     * @brief Method to get Vented seat fr status.
     * @return byte : vented seat fr status.
     */
    public byte getVentedSeatFrStatus() {
        entryLog();
        exitLog();
        return mVentedSeatFrStatus;
    }

    /**
     * @brief Method to set Vented seat fr status.
     * @param ventedSeatFrStatus : vented seat fr status.
     */
    public void setVentedSeatFrStatus(byte ventedSeatFrStatus) {
        entryLog();
        this.mVentedSeatFrStatus = ventedSeatFrStatus;
        exitLog();
    }

    /**
     * @brief Method to get Heated steering status.
     * @return byte : heated steering status.
     */
    public byte getHeatedSteeringStatus() {
        entryLog();
        exitLog();
        return mHeatedSteeringStatus;
    }

    /**
     * @brief Method to set Heated steering status.
     * @param heatedSteeringStatus : heated steering status.
     */
    public void setHeatedSteeringStatus(byte heatedSteeringStatus) {
        entryLog();
        this.mHeatedSteeringStatus = heatedSteeringStatus;
        exitLog();
    }

    /**
     * @brief Method to get Heated steering status.
     * @return byte : heated steering status.
     */
    public byte getHeatedSteeringStatus2() {
        entryLog();
        exitLog();
        return mHeatedSteeringStatus2;
    }

    /**
     * @brief Method to set Heated steering status.
     * @param heatedSteeringStatus : heated steering status.
     */

    public void setHeatedSteeringStatus2(byte heatedSteeringStatus) {
        entryLog();
        this.mHeatedSteeringStatus2 = heatedSteeringStatus;
        exitLog();
    }

}

