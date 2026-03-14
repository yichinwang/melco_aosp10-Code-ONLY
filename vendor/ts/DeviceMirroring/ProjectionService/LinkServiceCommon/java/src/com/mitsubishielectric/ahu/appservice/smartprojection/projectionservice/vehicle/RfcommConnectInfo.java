/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    RfcommConnectInfo.java
/// @brief    RfcommConnectInfo.
/// @details  Rfcomm connection info of Hu.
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

public class RfcommConnectInfo {
    private int mRfcommVersion;
    private int mSupportedWifiChannels;
    private int mChannelFrequencies;

    /**
     * Get rfcomm version.
     * @return mRfcommVersion.
     */
    public int getRfcommVersion() {
        return mRfcommVersion;
    }

    /**
     * Set rfcomm version.
     * @param rfcommVersion.
     */
    public void setRfcommVersion(int rfcommVersion) {
        this.mRfcommVersion = rfcommVersion;
    }

    /**
     * Get supported wifi channels.
     * @return mSupportedWifiChannels.
     */
    public int getSupportedWifiChannels() {
        return mSupportedWifiChannels;
    }

    /**
     * Set supported wifi channels.
     * @param supportedWifiChannels.
     */
    public void setSupportedWifiChannels(int supportedWifiChannels) {
        this.mSupportedWifiChannels = supportedWifiChannels;
    }

    /**
     * Get channel frequencies.
     * @return mChannelFrequencies.
     */
    public int getChannelFrequencies() {
        return mChannelFrequencies;
    }

    /**
     * Set channelFrequencies.
     * @param channelFrequencies.
     */
    public void setChannelFrequencies(int channelFrequencies) {
        this.mChannelFrequencies = channelFrequencies;
    }

}
