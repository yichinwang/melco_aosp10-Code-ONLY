/**
 * @file      StatusCswmResponseStructure.java
 * @brief     This class represents the structure for Status CSWM response.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

/**
 * @brief This class represents the structure for Status CSWM response.
 */
public class StatusCswmResponseStructure {

    /**
     * Variable to store the value of Heated seat left status.
     */
    private byte mHeatedSeatFlStatus;

    /**
     * Variable to store the value of Heated seat left fail status.
     */
    private byte mHeatedSeatFlFailStatus;

    /**
     * Variable to store the value of Heated seat right status.
     */
    private byte mHeatedSeatFrStatus;

    /**
     * Variable to store the value of Heated seat right fail status.
     */
    private byte mHeatedSeatFrFailStatus;

    /**
     * Variable to store the value of vented seat left status.
     */
    private byte mVentedSeatFlStatus;

    /**
     * Variable to store the value of vented seat left fail status.
     */
    private byte mVentedSeatFlFailStatus;

    /**
     * Variable to store the value of vented seat right status.
     */
    private byte mVentedSeatFrStatus;

    /**
     * Variable to store the value of vented seat right fail status.
     */
    private byte mVentedSeatFrFailStatus;

    /**
     * Variable to store the value of heat steering status.
     */
    private byte mHeatedSteeringStatus;

    /**
     * Variable to store the value of heated steering fail status.
     */
    private byte mHeatedSteeringFailStatus;

    /**
     * @brief Default constructor to initialize variables to default value.
     */
    public StatusCswmResponseStructure() {
        entryLog();
        mHeatedSeatFlStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeatedSeatFlFailStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeatedSeatFrStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeatedSeatFrFailStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mVentedSeatFlStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mVentedSeatFlFailStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mVentedSeatFrStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mVentedSeatFrFailStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeatedSteeringStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
        mHeatedSteeringFailStatus = ComfortSeatServiceConstants.DEFAULT_BYTE_VALUE_FF;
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
     * @brief Method to get Heated seat fl fail status.
     * @return byte : heated seat fl fail status.
     */
    public byte getHeatedSeatFlFailStatus() {
        entryLog();
        exitLog();
        return mHeatedSeatFlFailStatus;
    }

    /**
     * @brief Method to set Heated seat fl fail status.
     * @param heatedSeatFlFailStatus : heated seat fl fail status.
     */
    public void setHeatedSeatFlFailStatus(byte heatedSeatFlFailStatus) {
        entryLog();
        this.mHeatedSeatFlFailStatus = heatedSeatFlFailStatus;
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
     * @brief Method to get Heated seat fr fail status.
     * @return byte : heated seat fr fail status.
     */
    public byte getHeatedSeatFrFailStatus() {
        entryLog();
        exitLog();
        return mHeatedSeatFrFailStatus;
    }

    /**
     * @brief Method to set Heated seat fr fail status.
     * @param heatedSeatFrFailStatus : heated seat fr fail status.
     */
    public void setHeatedSeatFrFailStatus(byte heatedSeatFrFailStatus) {
        entryLog();
        this.mHeatedSeatFrFailStatus = heatedSeatFrFailStatus;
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
     * @brief Method to get Vented seat fl fail status.
     * @return byte : vented seat fl fail status.
     */
    public byte getVentedSeatFlFailStatus() {
        entryLog();
        exitLog();
        return mVentedSeatFlFailStatus;
    }

    /**
     * @brief Method to set Vented seat fl fail status.
     * @param ventedSeatFlFailStatus : vented seat fl fail status.
     */
    public void setVentedSeatFlFailStatus(byte ventedSeatFlFailStatus) {
        entryLog();
        this.mVentedSeatFlFailStatus = ventedSeatFlFailStatus;
        exitLog();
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
     * @brief Method to get Vented seat fr fail status.
     * @return byte : vented seat fr fail status.
     */
    public byte getVentedSeatFrFailStatus() {
        entryLog();
        exitLog();
        return mVentedSeatFrFailStatus;
    }

    /**
     * @brief Method to set Vented seat fr fail status.
     * @param ventedSeatFrFailStatus : vented seat fr fail status.
     */
    public void setVentedSeatFrFailStatus(byte ventedSeatFrFailStatus) {
        entryLog();
        this.mVentedSeatFrFailStatus = ventedSeatFrFailStatus;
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
     * @brief Method to get Heated steering fail status.
     * @return byte : heated steering fail status.
     */
    public byte getHeatedSteeringFailStatus() {
        entryLog();
        exitLog();
        return mHeatedSteeringFailStatus;
    }

    /**
     * @brief Method to set heated steering fail status.
     * @param heatedSteeringFailStatus : heated steering fail status.
     */
    public void setHeatedSteeringFailStatus(byte heatedSteeringFailStatus) {
        entryLog();
        exitLog();
        this.mHeatedSteeringFailStatus = heatedSteeringFailStatus;
    }

}
