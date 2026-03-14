/**
 * @file      WiFiData.java
 * @brief     WiFiData Class define the wifi data properties.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Roney Joseph
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief WiFiData Class define the wifi data properties.
 */
public class WiFiData {

    /**
     * Available network name.
     */
    private String mNetworkName;

    /**
     * Available network security.
     */
    private int mNetworkSecurity;

    /**
     * Available network strength level.
     */
    private int mNetWorkLevel;

    /**
     * Available network strength level.
     */
    private boolean mNetworkConnectionStatus;

    /**
     * Available network strength level.
     */
    private boolean mNetworkSavedStatus;

    /**
     * Available network strength level.
     */
    private String mNetworkId;

    /**
     * @brief Constructor of WiFiData class.
     */
    public WiFiData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to get the network name.
     * @return String network name.
     */
    public String getNetworkName() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNetworkName;
    }

    /**
     * @brief Method for storing network name.
     * @param networkName : Network name.
     */
    public void setNetworkName(String networkName) {
        TraceLog.entryLog();
        this.mNetworkName = networkName;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to get the network signal strength level.
     * @return String network strength level.
     */
    public int getNetWorkLevel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNetWorkLevel;
    }

    /**
     * @brief Method for storing network strength level.
     * @param networkLevel : Network strength level.
     */
    public void setNetWorkLevel(int networkLevel) {
        TraceLog.entryLog();
        this.mNetWorkLevel = networkLevel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to get the network signal strength level.
     * @return String network strength level.
     */
    public boolean getNetWorkConnectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNetworkConnectionStatus;
    }

    /**
     * @brief Method for storing network strength level.
     * @param netWorkConnectionStatus : Network strength level.
     */
    public void setNetWorkConnectionStatus(boolean netWorkConnectionStatus) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        this.mNetworkConnectionStatus = netWorkConnectionStatus;
    }

    /**
     * @brief Method is used to get the network signal strength level.
     * @return String network strength level.
     */
    public boolean getNetworkSavedStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNetworkSavedStatus;
    }

    /**
     * @brief Method for storing network strength level.
     * @param networkSavedStatus : Network strength level.
     */
    public void setNetworkSavedStatus(boolean networkSavedStatus) {
        TraceLog.entryLog();
        this.mNetworkSavedStatus = networkSavedStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to get the network id.
     * @return String network id.
     */
    public String getNetworkId() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNetworkId;
    }

    /**
     * @brief Method for storing network strength level.
     * @param networkId : Network strength level.
     */
    public void setNetworkId(String networkId) {
        TraceLog.entryLog();
        this.mNetworkId = networkId;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to get the network security.
     * @return int network security.
     */
    public int getNetworkSecurity() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mNetworkSecurity;
    }

    /**
     * @brief Method for storing network security.
     * @param mNetworkSecurity : Network security.
     */
    public void setNetworkSecurity(int mNetworkSecurity) {
        TraceLog.entryLog();
        this.mNetworkSecurity = mNetworkSecurity;
        TraceLog.exitLog();
    }

    @Override
    public String toString() {
        return "WiFiData{"
                + "mNetworkName='" + mNetworkName + '\''
                + ", mNetWorkLevel=" + mNetWorkLevel
                + ", mNetworkConnectionStatus=" + mNetworkConnectionStatus
                + ", mNetworkSavedStatus=" + mNetworkSavedStatus
                + ", mNetworkSecurity=" + mNetworkSecurity
                + ", mNetworkId='" + mNetworkId + '\''
                + '}';
    }
}
