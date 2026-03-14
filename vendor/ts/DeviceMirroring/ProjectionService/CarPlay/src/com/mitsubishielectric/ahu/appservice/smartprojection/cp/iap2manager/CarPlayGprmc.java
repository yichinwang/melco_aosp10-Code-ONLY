/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayGPRMC.java
/// @brief    CarPlayGPRMC.
/// @details  CarPlayGPRMC.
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

public class CarPlayGprmc {

    private static CarPlayGprmc mCarPlayGprmc = new CarPlayGprmc();

    private String sentenceId;

    private String utcTime;

    private char dataStatus;

    private String latitudeNumber;

    private char latitudePosition;

    private String longitudeNumber;

    private char longitudePosition;

    private double groundSpeedInKnots;

    private float trackMadeGoodInDegreeTrue;

    private String utcDate;

    private double magneticVariationInDegrees;

    private char magneticVariation;

    private char modeIndicator;

    private String checksum;

    private CarPlayGprmc() {

    }

    public static CarPlayGprmc getInstance() {
        return mCarPlayGprmc;
    }

    public String getSentenceId() {
        return sentenceId;
    }

    public void setSentenceId(String sentenceId) {
        this.sentenceId = sentenceId;
    }

    public String getUtcTime() {
        return utcTime;
    }

    public void setUtcTime(String utcTime) {
        this.utcTime = utcTime;
    }

    public char getDataStatus() {
        return dataStatus;
    }

    public void setDataStatus(char dataStatus) {
        this.dataStatus = dataStatus;
    }

    public String getLatitudeNumber() {
        return latitudeNumber;
    }

    public void setLatitudeNumber(String latitudeNumber) {
        this.latitudeNumber = latitudeNumber;
    }

    public char getLatitudePosition() {
        return latitudePosition;
    }

    public void setLatitudePosition(char latitudePosition) {
        this.latitudePosition = latitudePosition;
    }

    public String getLongitudeNumber() {
        return longitudeNumber;
    }

    public void setLongitudeNumber(String longitudeNumber) {
        this.longitudeNumber = longitudeNumber;
    }

    public char getLongitudePosition() {
        return longitudePosition;
    }

    public void setLongitudePosition(char longitudePosition) {
        this.longitudePosition = longitudePosition;
    }

    public double getGroundSpeedInKnots() {
        return groundSpeedInKnots;
    }

    public void setGroundSpeedInKnots(double groundSpeedInKnots) {
        this.groundSpeedInKnots = groundSpeedInKnots;
    }

    public double getTrackMadeGoodInDegreeTrue() {
        return trackMadeGoodInDegreeTrue;
    }

    public void setTrackMadeGoodInDegreeTrue(float trackMadeGoodInDegreeTrue) {
        this.trackMadeGoodInDegreeTrue = trackMadeGoodInDegreeTrue;
    }

    public String getUtcDate() {
        return utcDate;
    }

    public void setUtcDate(String utcDate) {
        this.utcDate = utcDate;
    }

    public double getMagneticVariationInDegrees() {
        return magneticVariationInDegrees;
    }

    public void setMagneticVariationInDegrees(double magneticVariationInDegrees) {
        this.magneticVariationInDegrees = magneticVariationInDegrees;
    }

    public char getMagneticVariation() {
        return magneticVariation;
    }

    public void setMagneticVariation(char magneticVariation) {
        this.magneticVariation = magneticVariation;
    }

    public char getModeIndicator() {
        return modeIndicator;
    }

    public void setModeIndicator(char modeIndicator) {
        this.modeIndicator = modeIndicator;
    }

    public String changeLatitude(double latitude) {
        String result = String.format("%.6f",latitude);
        return result;
    }

    @Override
    public String toString() {
        return sentenceId + "," + utcTime + "," + dataStatus + "," + latitudeNumber
            + "," + latitudePosition + "," + longitudeNumber + "," + longitudePosition
            + "," + groundSpeedInKnots + "," + trackMadeGoodInDegreeTrue + "," + utcDate
            + "," + "," + "," + "E";
    }
}