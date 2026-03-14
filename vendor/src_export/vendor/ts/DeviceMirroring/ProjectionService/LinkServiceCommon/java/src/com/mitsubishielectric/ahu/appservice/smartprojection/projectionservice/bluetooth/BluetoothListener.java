///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    BluetoothListener.java
/// @brief   The interface of BluetoothController.
/// @details The interface is used to callback LinkController.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-20
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-20                 bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

import java.util.List;

/**
 * The interface of BluetoothController.
 */
public interface BluetoothListener {

    /**
     * Returns the list of device.
     *
     * @return The list of device.
     */
    public List<DeviceMirrorDevice> getDeviceList();

    /**
     * Send Pair request to Phone.
     *
     * @param address Vechile address.
     * @param pinCode Pairing pinCode.
     */
    public boolean onPairRequest(String address, String pinCode);

    /**
     * Bt Phone status change.
     *
     * @param status Bt phone status.
     */
    public void onPhoneStatusChange(String address, BluetoothConst.BtPhoneStatus status);

    /**
     * Bt profile change.
     *
     * @param address bt address.
     * @param profile bt profile.
     * @param status  connect state.
     */
    public void onProfileChange(String address, String profile,
                                BluetoothConst.ProfileStatus status);

    /**
     * Bt merge device name and mac.
     *
     * @param devName bt deviceName.
     * @param devMac bt device Mac.
     */
    public void onMergeDevice(String devName, String devMac);

    /**
     * Update Bt device name.
     *
     * @param devName bt deviceName.
     * @param devMac bt device Mac.
     */
    public void onUpdateBtDevice(String devName, String devMac);

    /**
     * Return deviceId of remote device.
     * @param mac The bluetooth address of remote device.
     * @return DeviceId of remote device.
     */
    public int getDeviceIdByBluetoothMac(String mac);

    /**
     * Returns the current connected device.
     *
     * @return The current connected device.
     */
    public List<DeviceMirrorDevice> getCurrConnectedDevice();

    /**
     * Md auth failed or timeout.
     *
     */
    public void onMdAuthFailed();
}
