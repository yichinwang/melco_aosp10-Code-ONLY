/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AapWifiConnectInfo.java
/// @brief    AapWifiConnectInfo.
/// @details  Wifi connection info of Hu.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-28
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-28               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle;

public class WifiConnectInfo {
    private String mWifiSsid;
    private String mWifiPassword;
    private int mPort;
    private int mWifiSecurityType;
    private String mHostIp;
    private String mHostBssid;
    private int mApChannel;

    /**
     * Get wifi ssid.
     * @return mWifiSsid.
     */
    public String getWifiSsid() {
        return mWifiSsid;
    }

    /**
     * Set wifi ssid.
     * @param wifiSsid.
     */
    public void setWifiSsid(String wifiSsid) {
        this.mWifiSsid = wifiSsid;
    }

    /**
     * Get wifi password.
     * @return mWifiPassword.
     */
    public String getWifiPassword() {
        return mWifiPassword;
    }

    /**
     * Set wifi password.
     * @param wifiPassword.
     */
    public void setWifiPassword(String wifiPassword) {
        this.mWifiPassword = wifiPassword;
    }

    /**
     * Get port.
     * @return port.
     */
    public int getPort() {
        return mPort;
    }

    /**
     * Set port.
     * @param port.
     */
    public void setPort(int port) {
        this.mPort = port;
    }

    /**
     * Get AP channel.
     */
    public int getApChannel() {
        return mApChannel;
    }

    /**
     * Set AP channel.
     */
    public void setApChannel(int apChannel) {
        this.mApChannel = apChannel;
    }

    /**
     * Get wifi security type.
     * @return mWifiSecurityType.
     */
    public int getWifiSecurityType() {
        return mWifiSecurityType;
    }

    /**
     * Set wifi security type.
     * @param wifiSecurityType.
     */
    public void setWifiSecurityType(int wifiSecurityType) {
        this.mWifiSecurityType = wifiSecurityType;
    }

    /**
     * Get host ip.
     * @return mHostIp.
     */
    public String getHostIp() {
        return mHostIp;
    }

    /**
     * Set host ip.
     * @param hostIp.
     */
    public void setHostIp(String hostIp) {
        this.mHostIp = hostIp;
    }

    /**
     * Get hu bssid.
     * @return mHostBssid.
     */
    public String getHostBssid() {
        return mHostBssid;
    }

    /**
     * Set hu bssid.
     * @param hostBssid.
     */
    public void setHostBssid(String hostBssid) {
        this.mHostBssid = hostBssid;
    }

    /**
     * wifi info toString.
     * @return wifi info string.
     */
    public String toString() {
        StringBuffer sb = new StringBuffer();
        sb.append(mWifiSsid).append(" ");
        // .append(mWifiPassword).append(" ");
        return sb.toString();
    }
}
