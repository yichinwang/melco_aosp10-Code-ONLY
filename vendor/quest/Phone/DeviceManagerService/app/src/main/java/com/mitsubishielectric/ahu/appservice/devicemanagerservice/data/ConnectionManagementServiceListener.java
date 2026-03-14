/**
 * @file        ConnectionManagementServiceListener.java
 * @brief       This file contains the connection management service event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Implementation for PhoneServiceEventListener class. PhoneServiceEventListener contains
 *          the implementations for listening the events from Service.
 */
public class ConnectionManagementServiceListener extends IConnectionManagementServiceListener.Stub {

    /**
     * Constant for repeating literal 'device = ['.
     */
    private static final String CONN_MGMT_SRV_LISTENER_DVC_ID = "device = [";

    /**
     * Constant for repeating literal 'BluetoothDevice is null'.
     */
    private static final String CONN_MGMT_SRV_LISTENER_BT_DEVICE_IS_NULL = "BluetoothDevice is null";

    /**
     * Instance of logdog utility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Variable to store object of ConnectionManager
     */
    private final ConnectionManagerEventHandler mConnectionManagerEventHandler;

    /**
     * @brief ConnectionManagementServiceListener constructor
     * @param connectionManagerEventHandler : object of ConnectionManagerEventHandler
     */
    public ConnectionManagementServiceListener(ConnectionManagerEventHandler connectionManagerEventHandler) {
        mConnectionManagerEventHandler = connectionManagerEventHandler;
    }

    /**
     * @brief Notifies when a USB device is disconnected
     *        Event &lt;Detached device [Dev:A]&gt;
     * @param deviceId : is the number of device in the deviceList
     * @param device : is a {@link UsbDevice} which is detached
     * @param isRoleSwitchOrReset : this flag will be true if
     *        USB Role Switch or USB reset processes are active
     * @param portNum : media hub port number
     */
    @Override
    public void onUsbDeviceAttach(int deviceId, UsbDevice device, boolean isRoleSwitchOrReset,
                                  int portNum)
            throws RemoteException {
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setUsbDeviceAttachAndDisattach(deviceId, device, isRoleSwitchOrReset, portNum);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CMS_ON_USB_ATTACH_KEY_DATA,
                deviceManagerData);
        mConnectionManagerEventHandler.sendMessage(mConnectionManagerEventHandler.obtainMessage(
                DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_USB_ATTACH, hashMap));
    }

    /**
     * @brief Notifies when a USB device is disconnected
     *        Event &lt;Detached device [Dev:A]&gt;
     * @param deviceId : is the number of device in the deviceList
     * @param device : is a {@link UsbDevice} which is detached
     * @param isRoleSwitchOrReset : this flag will be true if
     *        USB Role Switch or USB reset processes are active
     * @param portNum : media hub port number
     */
    @Override
    public void onUsbDeviceDetach(int deviceId, UsbDevice device, boolean isRoleSwitchOrReset,
                                  int portNum)
            throws RemoteException {
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setUsbDeviceAttachAndDisattach(deviceId, device,
                isRoleSwitchOrReset, portNum);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CMS_ON_USB_DEATTACH_KEY_DATA,
                deviceManagerData);
        mConnectionManagerEventHandler.sendMessage(mConnectionManagerEventHandler.obtainMessage(
                DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_ON_USB_DEATTACH, hashMap));
    }


    /**
     * @brief Notify when bluetooth device is connected
     *        Notify&lt;Connect VS-SPP device successful&gt;
     * @param deviceId : is the number of device in the deviceList
     * @param device : is a {@link BluetoothDevice} which is connected
     */
    @Override
    public void onBluetoothDeviceAttach(int deviceId, BluetoothDevice device) throws
            RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify if bluetooth device is disconnected
     *        Event&lt;Detached device [Dev:A]&gt;
     * @param deviceId : is the number of device in the deviceList
     * @param device : is a {@link BluetoothDevice} which is disconnected
     */
    @Override
    public void onBluetoothDeviceDetach(int deviceId, BluetoothDevice device) throws
            RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify about configuration of started hotspot
     * @param config : is a {@link WifiConfiguration} of the hotspot
     */
    //  @Override
    public void notifyWifiApInfo(WifiConfiguration config, int status) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @deprecated use {@link #notifyWifiApClientConnected} and
     * {@link #notifyWifiApClientDisconnected} instead.
     *
     * @brief Notify about connected device to local hotspot
     * @param mac : of device
     * @param status : of connection. The status value can be
     */
    @Override
    @Deprecated
    public void notifyWifiConnectStatus(String mac, int status) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify about connected device to local hotspot
     * @param mac of device
     * @param txMac of WifiAp
     */
    @Override
    public void notifyWifiApClientConnected(String mac, String txMac) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify about disconnected device from a local hotspot
     * @param mac of device
     * @param txMac can be HU's MAC or telephone's MAC
     * @param reason of disconnecting from a local hotspot. The values can be
     * {@link Constants.DISCONNECT_REASON_OOR} or {@link Constants.DISCONNECT_REASON_DISASSOCIATION}
     */
    @Override
    public void notifyWifiApClientDisconnected(String mac, String txMac, int reason) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify about connection of BluetoothDevice status after
     *        {@link ConnectionManagementServiceManager#disconnectOtherBtDevices} is called
     *        Notify&lt;Bluetooth with other devices disconnected&gt;
     * @param device : is a string with mac addresses separated by space
     */
    @Override
    public void notifyOtherBtDevicesStatus(String device) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify if device is unpaired.
     *        Notify&lt;The device with lowest priority is deleted&gt;
     * @param device : which is unpaired See
     *        {@link ConnectionManagementServiceManager#device}
     */
    @Override
    public void notifyBtDeviceDeleted(BluetoothDevice device) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify if bluetooth visibility mode is changed
     *        Notify&lt;Bluetooth visible for pairing & connecting&gt;
     * @param scanMode : Scan mode
     */
    @Override
    public void notifyBtVisibleStatus(int scanMode) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "scanMode = [" + scanMode + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Notify if some device asks for pairing with passKey
     *        Notify&lt;Bluetooth pairing request (MAC)&gt;
     * @param mac : of device which asks for pairing
     * @param passKey : is key which is passed for pairing
     */
    @Override
    public void notifyBluetoothPairingRequest(String mac, String passKey) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mac = [" + mac + "], passKey = [" + passKey + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Inform about accepted bluetooth pairing request
     * @param deviceAddress : mac address of successfully paired device which was asking for pairing
     */
    @Override
    public void notifyAboutSuccessfulBluetoothPairingRequest(String deviceAddress) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceAddress = [" + deviceAddress + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Notify if some bluetooth device connected with hfp profile
     *        Notify&lt;Bluetooth HFP is connected (MAC)&gt;
     * @param device : is a connected devices
     */
    @Override
    public void notifyBluetoothHfpConnected(BluetoothDevice device) throws RemoteException {
        TraceLog.entryLog();
        if (device != null) {

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CONN_MGMT_SRV_LISTENER_DVC_ID + device.toString() + "]");
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_MGMT_SRV_LISTENER_BT_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify if bluetooth discovery is finished
     *        Notify&lt;Bluetooth service discovery (Inquiry) done&gt;
     */
    @Override
    public void notifyDiscoveryFinished() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify if bluetooth device is disconnected
     *        Notify&lt;Bluetooth disconnected&gt;
     * @param device : BluetoothDevice.
     * @param status : Status of disconnecting device.
     *        The value can be {@link com.mitsubishielectric.ahu.efw.lib.cms.Constants#SUCCESS_STATUS}
     *        or {@link com.mitsubishielectric.ahu.efw.lib.cms.Constants#FAILURE_STATUS}
     */
    @Override
    public void notifyBtDisconnected(BluetoothDevice device, int status) throws RemoteException {
        TraceLog.entryLog();
        if (device != null) {

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CONN_MGMT_SRV_LISTENER_DVC_ID + device.toString()
                    + "], status = [" + status + "]");
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_MGMT_SRV_LISTENER_BT_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify if Oob pair completed or not.
     * @param device : BluetoothDevice
     * @param status : Status of OobPair.
     */
    @Override
    public void notifyOobPairComplete(BluetoothDevice device, int status) throws RemoteException {
        TraceLog.entryLog();
        if (device != null) {

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, CONN_MGMT_SRV_LISTENER_DVC_ID + device.toString()
                    + "], status = [" + status + "]");
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, CONN_MGMT_SRV_LISTENER_BT_DEVICE_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify about invocation of
     * {@link ConnectionManagementServiceManager#disconnectOtherBtDevices} is done.
     */
    @Override
    public void notifyOtherBtDevicesDisconnected() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify when projection is done
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public void notifyProjectionDone() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify about changes and device list. This callback will be called when a
     *        new device added or existent removed .
     * @param deviceEvent : Contains details about device event
     */
    @Override
    public void changedDeviceList(DeviceEvent deviceEvent) throws RemoteException {
        HashMap<String, DeviceEvent> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData
                .CMS_CHANGED_DEVICE_LIST_KEY_DATA, deviceEvent);
        mConnectionManagerEventHandler.sendMessage(mConnectionManagerEventHandler.obtainMessage(
                DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_CHANGED_DEVICE_LIST, hashMap));
    }

    /**
     * @brief Method to notify about Device Status Change.
     * @param deviceId : Device Address.
     * @param reason : Reason from Device Status Change.
     */
    @Override
    public void changedDeviceStatus(int deviceId, int reason, DeviceInformation info) {
        sLogUtility.info(DeviceManagerServiceLogIds.CMSL_CHANGED_DEVICE_STATUS, "deviceId=" + deviceId + ", reason="
                + reason + ", info=" + info);
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setChangedDeviceStatus(deviceId, reason, info);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CMS_CHANGED_DEVICE_STATUS_KEY_DATA,
                deviceManagerData);
        mConnectionManagerEventHandler.sendMessage(mConnectionManagerEventHandler.obtainMessage(
                DeviceServiceConstants.ConnectionManagerHandlerCallback.CMS_CHANGED_DEVICE_STATUS, hashMap));
    }

    /**
     * @brief Method to notify Actfail.
     * @param deviceId : Device Address.
     * @throws RemoteException : RemoteException.
     */
    @Override
    public void notifyActFail(int deviceId) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Notify all listeners than they should provide infomration to update device capabilities.
     *       If operation was done then listeners should invoke callback and pass status.
     * @param deviceId is the id of DeviceInformation for capabilities update
     * @param callback should be called then capabilities update will be done.
     */
    @Override
    public void requestCapabilitiesUpdate(int deviceId, IConnectionManagementServiceCallback
            callback) throws RemoteException {
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setRequestCapabilitiesUpdate(deviceId, callback);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData
                .CMS_ON_REQUEST_CAPABILITIES_UPDATE_KEY_DATA, deviceManagerData);
        mConnectionManagerEventHandler.sendMessage(mConnectionManagerEventHandler.obtainMessage(
                DeviceServiceConstants.ConnectionManagerHandlerCallback
                        .CMS_ON_REQUEST_CAPABILITIES_UPDATE, hashMap));
    }

    /**
     * @brief Notify status of operation. Will send successful status
     *        only if all listeners pass successful result to the requestCapabilitiesUpdate's callback.
     * @param deviceId : is the id of DeviceInformation which should be updated.
     * @param status : is a status of the operation.
     */
    @Override
    public void notifyRequestCapabilitiesUpdateDone(int deviceId, int status)
            throws RemoteException {
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setRequestCapabilitiesUpdateDone(deviceId, status);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData
                .CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE_KEY_DATA, deviceManagerData);
        mConnectionManagerEventHandler.sendMessage(mConnectionManagerEventHandler.obtainMessage(
                DeviceServiceConstants.ConnectionManagerHandlerCallback
                        .CMS_ON_REQUEST_CAPABILITIES_UPDATE_DONE, hashMap));

    }
}
