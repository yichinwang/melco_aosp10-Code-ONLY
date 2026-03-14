/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayGpgga.java
/// @brief    CarPlayGpgga.
/// @details  CarPlayGpgga.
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

public class CarPlayGpgga {

    private static CarPlayGpgga mCarPlayGpgga = new CarPlayGpgga();

    private String sentenceId;

    private String utcTime;

    private String latitudeNumber;

    private char latitudePosition;

    private String longitudeNumber;

    private char longitudePosition;

    private int indicator;

    private int satellitesNumber;

    private double horizontalPrecision;

    private String seaAltitude;

    private char unitsAltitude;

    private double geoidalSeparation;

    private char unitsGeoidalSeparation;

    private double ageOfDifferentialGpsDataInSeconds;

    private String differentialReferenceStationId;

    private String checksum;

    private CarPlayGpgga() {

    }

    public static CarPlayGpgga getInstance() {
        return mCarPlayGpgga;
    }

    public String getSentenceId() {
        return sentenceId;
    }

    public void setSentenceId(String sentenceId) {
        this.sentenceId = sentenceId;
    }

    public String getUtctime() {
        return utcTime;
    }

    public void setUtctime(String utcTime) {
        this.utcTime = utcTime;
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

    public int getIndicator() {
        return indicator;
    }

    public void setIndicator(int indicator) {
        this.indicator = indicator;
    }

    public int getSatellitesNumber() {
        return satellitesNumber;
    }

    public void setSatellitesNumber(int satellitesNumber) {
        this.satellitesNumber = satellitesNumber;
    }

    public double getHorizontalPrecision() {
        return horizontalPrecision;
    }

    public void setHorizontalPrecision(double horizontalPrecision) {
        this.horizontalPrecision = horizontalPrecision;
    }

    public String getSeaAltitude() {
        return seaAltitude;
    }

    public void setSeaAltitude(String seaAltitude) {
        this.seaAltitude = seaAltitude;
    }

    public char getUnitsAltitude() {
        return unitsAltitude;
    }

    public void setUnitsAltitude(char unitsAltitude) {
        this.unitsAltitude = unitsAltitude;
    }

    public double getGeoidalSeparation() {
        return geoidalSeparation;
    }

    public void setGeoidalSeparation(double geoidalSeparation) {
        this.geoidalSeparation = geoidalSeparation;
    }

    public char getUnitsGeoidalSeparation() {
        return unitsGeoidalSeparation;
    }

    public void setUnitsGeoidalSeparation(char unitsGeoidalSeparation) {
        this.unitsGeoidalSeparation = unitsGeoidalSeparation;
    }

    public double getAgeOfDifferentialGpsDataInSeconds() {
        return ageOfDifferentialGpsDataInSeconds;
    }

    public void setAgeOfDifferentialGpsDataInSeconds(double ageOfDifferentialGpsDataInSeconds) {
        this.ageOfDifferentialGpsDataInSeconds = ageOfDifferentialGpsDataInSeconds;
    }

    public String getDifferentialReferenceStationId() {
        return differentialReferenceStationId;
    }

    public void setDifferentialReferenceStationId(String differentialReferenceStationId) {
        this.differentialReferenceStationId = differentialReferenceStationId;
    }

    public String changeLatitude(double latitude) {
        String result = String.format("%.6f",latitude);
        return result;
    }

    @Override
    public String toString() {
        return sentenceId + "," + utcTime + "," + latitudeNumber + "," + latitudePosition
            + "," + longitudeNumber + "," + longitudePosition + "," + indicator + ","
            + "," + horizontalPrecision + "," + seaAltitude + ","
            + unitsAltitude + "," + "," + unitsGeoidalSeparation
            + "," + ",";
    }
}
