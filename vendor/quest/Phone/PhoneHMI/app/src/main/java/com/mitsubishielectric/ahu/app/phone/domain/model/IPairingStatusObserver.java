/**
 * @file        IPairingStatusObserver.java
 * @brief       Observer class for handling device pairing status change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import java.util.List;

/**
 * @brief This Interface class is used to handle pairing status change.
 */
public interface IPairingStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Function used to check the pairing of device.
     * @param status : Device pairing status.
     * @param deviceData : Paired device details.
     * @param isSspComplete : SSP pairing completion status.
     */
    void onPairingStatusChanged(int status, DeviceData deviceData, boolean isSspComplete);

    /**
     * @brief Function used to update the SSP pairing request screen.
     * @param pairCode : SSP pair-code from service.
     * @param deviceData : Paired device details.
     */
    void onSspPairRequest(int pairCode, DeviceData deviceData);

    /**
     * @brief This method will be invoked when a paired device details change is received
     *        from Phone service.
     */
    void onPairedDeviceListChanged();

    /**
     * @brief This method will be invoked when a paired device details change is received
     *        from Phone service.
     */
    void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList);

    /**
     * @brief This method will be invoked when a device is found
     *        from Device Manager service.
     * @param foundDeviceList : List to hold found devices during device inquiry.
     */
    void onBluetoothDeviceFound(List<DeviceData> foundDeviceList);
}
