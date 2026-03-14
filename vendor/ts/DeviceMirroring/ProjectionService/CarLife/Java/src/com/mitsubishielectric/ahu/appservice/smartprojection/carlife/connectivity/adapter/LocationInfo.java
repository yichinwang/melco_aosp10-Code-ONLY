///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LocationInfo.java
/// @brief   LocationInfo.
/// @details LocationInfo
/// @version 1.0
/// @author  yinyn
/// @date    2019-06-13
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-06-13                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter;

public class LocationInfo {
    // antennaState gps moudle valid 1,invalid -1
    private int antennaState;
    private int latitude;
    private int longitude;
    private int altitude;
    private int speed;
    private int heading;
    // pdop Position accuracy factor
    private int pdop;
    // satsUsed The number of satellites used for positioning
    private int satsUsed;
    // statsVisible The number of satellites that have been searched
    private int statsVisible;

    /**
     * get antennaState.
     * 
     * @return the antennaState.
     */
    public int getAntennaState() {
        return antennaState;
    }

    /**
     * set setAntennaState.
     * @param antennaState the antennaState to set.
     */
    public void setAntennaState(int antennaState) {
        this.antennaState = antennaState;
    }

    /**
     * get latitude.
     * @return the latitude.
     */
    public int getLatitude() {
        return latitude;
    }

    /**
     * set latitude.
     * @param latitude the latitude to set.
     */
    public void setLatitude(int latitude) {
        this.latitude = latitude;
    }

    /**
     * get longitude.
     * @return the longitude.
     */
    public int getLongitude() {
        return longitude;
    }

    /**
     * set longitude.
     * @param longitude the longitude to set.
     */
    public void setLongitude(int longitude) {
        this.longitude = longitude;
    }

    /**
     * get altitude.
     * @return the altitude.
     */
    public int getAltitude() {
        return altitude;
    }

    /**
     * set altitude.
     * @param altitude the altitude to set.
     */
    public void setAltitude(int altitude) {
        this.altitude = altitude;
    }

    /**
     * get speed.
     * @return the speed.
     */
    public int getSpeed() {
        return speed;
    }

    /**
     * set speed.
     * @param speed the speed to set.
     */
    public void setSpeed(int speed) {
        this.speed = speed;
    }

    /**
     * get heading.
     * @return the heading.
     */
    public int getHeading() {
        return heading;
    }

    /**
     * set heading.
     * @param heading the heading to set.
     */
    public void setHeading(int heading) {
        this.heading = heading;
    }

    /**
     * get pdop.
     * @return the pdop.
     */
    public int getPdop() {
        return pdop;
    }

    /**
     * set pdop.
     * @param pdop the pdop to set.
     */
    public void setPdop(int pdop) {
        this.pdop = pdop;
    }

    /**
     * get satsUsed.
     * @return the satsUsed.
     */
    public int getSatsUsed() {
        return satsUsed;
    }

    /**
     * set satsUsed.
     * @param satsUsed the satsUsed to set.
     */
    public void setSatsUsed(int satsUsed) {
        this.satsUsed = satsUsed;
    }

    /**
     * get statsVisible.
     * @return the statsVisible.
     */
    public int getStatsVisible() {
        return statsVisible;
    }

    /**
     * set statsVisible.
     * @param statsVisible the statsVisible to set.
     */
    public void setStatsVisible(int statsVisible) {
        this.statsVisible = statsVisible;
    }
}