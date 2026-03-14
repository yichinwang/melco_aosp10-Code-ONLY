///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    RfCommInfo.java
/// @brief   The data object of RFCOMM.
/// @details The data object of RFCOMM.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-25
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-25                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth;

import android.bluetooth.BluetoothSocket;

import com.google.common.util.concurrent.ListeningExecutorService;


/**
 * The data object of RFCOMM.
 */
public class RfCommInfo {

    private ListeningExecutorService mExecutorService;
    private String mWifiSsid;
    private String mWifiPassword;
    private int mPort;
    private int mWifiSecurityType;
    private BluetoothSocket mBluetoothSocket;
    private RfCommConnectionListener mRfCommConnectionListener;

    public ListeningExecutorService getExecutorService() {
        return mExecutorService;
    }

    public void setExecutorService(ListeningExecutorService executorService) {
        this.mExecutorService = executorService;
    }

    public String getWifiSsid() {
        return mWifiSsid;
    }

    public void setWifiSsid(String wifiSsid) {
        this.mWifiSsid = wifiSsid;
    }

    public String getWifiPassword() {
        return mWifiPassword;
    }

    public void setWifiPassword(String wifiPassword) {
        this.mWifiPassword = wifiPassword;
    }

    public int getPort() {
        return mPort;
    }

    public void setPort(int port) {
        this.mPort = port;
    }

    public int getWifiSecurityType() {
        return mWifiSecurityType;
    }

    public void setWifiSecurityType(int wifiSecurityType) {
        this.mWifiSecurityType = wifiSecurityType;
    }

    public BluetoothSocket getBluetoothSocket() {
        return mBluetoothSocket;
    }

    public void setBluetoothSocket(BluetoothSocket bluetoothSocket) {
        this.mBluetoothSocket = bluetoothSocket;
    }

    public RfCommConnectionListener getRfCommConnectionListener() {
        return mRfCommConnectionListener;
    }

    public void setRfCommConnectionListener(RfCommConnectionListener rfCommConnectionListener) {
        this.mRfCommConnectionListener = rfCommConnectionListener;
    }
}
