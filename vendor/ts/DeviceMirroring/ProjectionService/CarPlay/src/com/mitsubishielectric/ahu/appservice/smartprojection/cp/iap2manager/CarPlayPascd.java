/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayPASCD.java
/// @brief    CarPlayPASCD.
/// @details  CarPlayPASCD.
/// @version 1.0
/// @author  xiongalong
/// @date    2018-09-01
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-01               xiongalong      Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager;

public class CarPlayPascd {

    private static CarPlayPascd mCarPlayPascd = new CarPlayPascd();

    private String sentenceId;

    private String timestamp;

    private char sensorType;

    private char transmissionState;

    private int slipDetect;

    private int sampleCount;

    private String timeOffSet;

    private String mSpeed;

    private String checksum;

    /**
     * constract of CarPlayPascd.
     */
    private CarPlayPascd() {

    }

    public static CarPlayPascd getInstance() {
        return mCarPlayPascd;
    }

    public String getSentenceId() {
        return sentenceId;
    }

    public void setSentenceId(String sentenceId) {
        this.sentenceId = sentenceId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public char getSensorType() {
        return sensorType;
    }

    public void setSensorType(char sensorType) {
        this.sensorType = sensorType;
    }

    public char getTransmissionState() {
        return transmissionState;
    }

    public void setTransmissionState(char transmissionState) {
        this.transmissionState = transmissionState;
    }

    public int getSlipDetect() {
        return slipDetect;
    }

    public void setSlipDetect(int slipDetect) {
        this.slipDetect = slipDetect;
    }

    public int getSampleCount() {
        return sampleCount;
    }

    public void setSampleCount(int sampleCount) {
        this.sampleCount = sampleCount;
    }

    public String getTimeOffset_i() {
        return timeOffSet;
    }

    public void setTimeOffSet(String timeOffSet) {
        this.timeOffSet = timeOffSet;
    }

    public String getSpeed_i() {
        return mSpeed;
    }

    public void setSpeed(String speed) {
        this.mSpeed = speed;
    }

    @Override
    public String toString() {
        return sentenceId + "," + timestamp + "," + sensorType + "," + transmissionState
            + "," + slipDetect + "," + sampleCount + "," + timeOffSet + "," + mSpeed;
    }
}
