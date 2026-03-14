/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    PopupWindowData.java
/// @brief   PopupWindowData.
/// @details PopupWindowData.
/// @version 1.0
/// @author  songbing
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-10-09               songbing         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.data;

import android.bluetooth.BluetoothDevice;

/**
 * Data of popup.
 */
public class PopupWindowData {

    private int mPairCode;
    private String mBtDeviceName;
    private BluetoothDevice mBtDevice;

    /**
     * Set BT PairCode.
     *
     * @param pairCode  Pair code of current BT device.
     */
    public void setBtPairCode(int pairCode) {
        mPairCode = pairCode;
    }

    /**
     * Get BT PairCode.
     *
     * @return int  Pair code of current BT device.
     */
    public int getBtPairCode() {
        return mPairCode;
    }

    /**
     * Set BT device name.
     *
     * @param deviceName  current BT device name.
     */
    public void setBtDeviceName(String deviceName) {
        mBtDeviceName = deviceName;
    }

    /**
     * Get BT device name.
     *
     * @return String current BT device name.
     */
    public String getBtDeviceName() {
        return mBtDeviceName;
    }

    /**
     * Set BT device.
     *
     * @param device  current BT device.
     */
    public void setBtDevice(BluetoothDevice device) {
        mBtDevice = device;
    }

    /**
     * Get BT device.
     *
     * @return BluetoothDevice current BT device.
     */
    public BluetoothDevice getBtDevice() {
        return mBtDevice;
    }

}
