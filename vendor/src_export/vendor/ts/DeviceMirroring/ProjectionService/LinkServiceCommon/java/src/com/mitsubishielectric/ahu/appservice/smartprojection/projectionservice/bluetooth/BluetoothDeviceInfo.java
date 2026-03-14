///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    BluetoothDevice.java
/// @brief   BluetoothDevice.
/// @details The Bluetooth device info.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-12
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-12                  zhangshuo                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth;

import android.bluetooth.BluetoothDevice;

public class BluetoothDeviceInfo {
    private boolean mA2dpConnected;
    private boolean mHfpConnected;
    private boolean mIsPaired;
    private String mAddress;
    private BluetoothConst.BtPhoneStatus mCallState;
    private BluetoothDevice mBluetoothDevice;

    /**
     * Get call state.
     *
     * @return callState.
     */
    public BluetoothConst.BtPhoneStatus getCallState() {
        return mCallState;
    }

    /**
     * set Call State.
     *
     * @param callState Call status of phone.
     */
    public void setCallState(
            BluetoothConst.BtPhoneStatus callState) {
        this.mCallState = callState;
    }

    /**
     * Check A2dp connected state.
     *
     * @return boolean.
     */
    public boolean isA2dpConnected() {
        return mA2dpConnected;
    }

    /**
     * Set A2dp connected state.
     *
     * @param a2dpConnected Whether a2dp connected.
     */
    public void setA2dpConnected(boolean a2dpConnected) {
        this.mA2dpConnected = a2dpConnected;
    }

    /**
     * Check Hfp connected state.
     *
     * @return hfpConnected.
     */
    public boolean isHfpConnected() {
        return mHfpConnected;
    }

    /**
     * Set Hfp Connected state.
     *
     * @param hfpConnected Whether hfp connected.
     */
    public void setHfpConnected(boolean hfpConnected) {
        this.mHfpConnected = hfpConnected;
    }

    /**
     * Check paired state.
     *
     * @return isPaired.
     */
    public boolean isPaired() {
        return mIsPaired;
    }

    /**
     * Set paired state.
     *
     * @param isPaired Whether bluetooth device paired.
     */
    public void setPaired(boolean isPaired) {
        this.mIsPaired = isPaired;
    }

    /**
     * Get BT address.
     *
     * @return address.
     */
    public String getAddress() {
        return mAddress;
    }

    /**
     * Set BT address.
     *
     * @param address The bluetooth device address.
     */
    public void setAddress(String address) {
        this.mAddress = address;
    }

    public BluetoothDevice getBluetoothDevice() {
        return mBluetoothDevice;
    }

    public void setBluetoothDevice(BluetoothDevice bluetoothDevice) {
        this.mBluetoothDevice = bluetoothDevice;
    }
}

