/**
 * @file        DeviceStatusManager.java
 * @brief       Class handles connected device status
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.EXTRA_BATTERY_LEVEL;
import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.EXTRA_NETWORK_ROAMING;
import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.EXTRA_NETWORK_SIGNAL_STRENGTH;
import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.EXTRA_NETWORK_STATUS;
import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.EXTRA_OPERATOR_NAME;
import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.EXTRA_SUBSCRIBER_INFO;

import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;


/**
 * @brief Class used to handles connected device status
 */
public class DeviceStatusManager {

    /**
     * Constant for repeating literal 'No need for disconnection'.
     */
    private static final String DSM_DS_MAP = "deviceStatusMap== ";

    /**
     * HashMap for storing connected device status
     * HashMap for storing connected device status
     */
    private final HashMap<String, DeviceData> mDeviceStatusMap = new HashMap<>();
    /**
     * Instance of IDeviceConnectionStatus to notify device status change
     */
    private final IDeviceConnectionStatus mDeviceConnectionStatus;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     *
     * @brief Constructor
     * @param deviceConnectionStatus : Listener object for transferring device connection status
     */
    public DeviceStatusManager(IDeviceConnectionStatus deviceConnectionStatus) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mDeviceConnectionStatus = deviceConnectionStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify connected device details
     * @param intent : The intent being received
     */
    public void notifyDeviceDetailsChange(Intent intent) {
        TraceLog.entryLog();

        if (intent != null) {
            Bundle bundle = intent.getExtras();
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            mLogUtility.info(DeviceManagerServiceLogIds
                    .DEVICE_STATUS_MANAGER_NOTIFY_DEVICE_DETAILS_CHANGED,
                    "notifyDeviceDetailsChange callDataList : " + device.toString());
            notifyAgEventsChange(bundle, device);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Intent null");
            mLogUtility.warn(DeviceManagerServiceLogIds.DSM_NDDC_INTENT_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method for notify connected device details
     * @param bundle : Details of connected devices
     * @param bluetoothDevice : Instance of bluetooth device
     */
    public void notifyAgEventsChange(Bundle bundle, BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();

        if (bundle != null && bluetoothDevice != null) {
            String operatorName = bundle.getString(EXTRA_OPERATOR_NAME);
            int networkStrength = bundle.getInt(EXTRA_NETWORK_SIGNAL_STRENGTH,
                    DeviceServiceConstants.DEFAULT_AG_EVENT_STATUS);
            int batteryLevel = bundle.getInt(EXTRA_BATTERY_LEVEL, DeviceServiceConstants
                    .DEFAULT_AG_EVENT_STATUS);
            int netWorkStatus = bundle.getInt(EXTRA_NETWORK_STATUS, DeviceServiceConstants
                    .DEFAULT_AG_EVENT_STATUS);
            int roamingStatus = bundle.getInt(EXTRA_NETWORK_ROAMING, DeviceServiceConstants
                    .DEFAULT_AG_EVENT_STATUS);
            String subscriberInfo = bundle.getString(EXTRA_SUBSCRIBER_INFO,
                    DeviceServiceConstants.STRING_EMPTY);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Operator Name :" + operatorName
                    + "Network Strength: " + networkStrength + "Network status: " + netWorkStatus
                    + "Battery Level: " + batteryLevel + "Roaming Status: " + roamingStatus
                    + " " + "subscriberInfo: " + subscriberInfo);
            mLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_DEVICE_STATUS_MANAGER_CONNECTED_DEVICE_SUBSCRIBER_INFO,
                    subscriberInfo);
            mLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_DEVICE_STATUS_MANAGER_CONNECTED_DEVICE_OPERATOR_NAME,
                    operatorName, "Operator Name :" + operatorName);
            mLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_DEVICE_STATUS_MANAGER_CONNECTED_DEVICE_DETAILS, new
                    Integer[]{networkStrength, netWorkStatus, batteryLevel, roamingStatus},
                    "Network Strength: " + networkStrength + "Network status: "
                            + netWorkStatus + "Battery Level: " + batteryLevel
                            + "Roaming Status: " + roamingStatus);
            DeviceData deviceDetails = getDeviceDetails(bluetoothDevice);
            if (operatorName != null) {
                deviceDetails.setOperatorName(operatorName);
            }
            if (DeviceServiceConstants.DEFAULT_AG_EVENT_STATUS != networkStrength) {
                deviceDetails.setSignalStrength(networkStrength);
            }
            if (DeviceServiceConstants.DEFAULT_AG_EVENT_STATUS != batteryLevel) {
                deviceDetails.setBatteryLevel(batteryLevel);
            }
            if (DeviceServiceConstants.DEFAULT_AG_EVENT_STATUS != netWorkStatus) {
                deviceDetails.setSignalStatus(netWorkStatus);
            }
            if (DeviceServiceConstants.DEFAULT_AG_EVENT_STATUS != roamingStatus) {
                deviceDetails.setRoamingStatus(roamingStatus);
            }
            if (subscriberInfo != null && !subscriberInfo.isEmpty()) {
                deviceDetails.setOwnPhoneNumber(subscriberInfo);
                mDeviceConnectionStatus.notifyDevicePhoneNumber(deviceDetails.getDeviceId(),
                        deviceDetails.getOwnPhoneNumber());
            } else {
                deviceDetails.setOwnPhoneNumber(DeviceServiceConstants.STRING_EMPTY);
            }
            mDeviceStatusMap.put(bluetoothDevice.getAddress(), deviceDetails);
            if (mDeviceConnectionStatus != null) {
                mDeviceConnectionStatus.notifyDeviceDetailsChange(deviceDetails);
            } else {
                mLogUtility.warn(DeviceManagerServiceLogIds.DSM_NAEC_DEVICE_DETAILS_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method is used to get the details of connected device
     * @param device : Connected device
     * @return DeviceData : Instance of DeviceData
     */
    private DeviceData getDeviceDetails(BluetoothDevice device) {
        TraceLog.entryLog();

        DeviceData deviceDetails = null;
        if (device != null) {
            String deviceId = device.getAddress();
            deviceDetails = mDeviceStatusMap.get(deviceId);
            if (deviceDetails == null) {
                deviceDetails = new DeviceData();
                deviceDetails.setDeviceName(device.getName());
                deviceDetails.setDeviceId(device.getAddress());
            } else {
                //CACDF-89419 : Fix for device name updation in bottom bar
                deviceDetails.setDeviceName(device.getName());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device status not null ");
                mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_STATUS_MANAGER_DEVICE_STATUS_NOT_NULL, "device status"
                        + " not null", "device status not null ");
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device null");
            mLogUtility.warn(DeviceManagerServiceLogIds.DSM_GDD_DEVICE_NULL);
        }
        if (deviceDetails != null) {
            mLogUtility.info(DeviceManagerServiceLogIds.DEVICE_STATUS_MANAGER_GET_DEVICE_DETAILS,
                    "getDeviceDetails deviceDetails : " + deviceDetails.toString());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "getDeviceDetails:deviceDetails" + deviceDetails.toString());
        }
        TraceLog.exitLog();
        return deviceDetails;
    }

    /**
     * @brief Method to get the connected device details
     * @param deviceId : Device address
     * @return DeviceData : Instance of DeviceData contains connected device details.
     */
    public DeviceData getConnectedDeviceDetails(String deviceId) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds
                .DEVICE_STATUS_MANAGER_GET_CONNECTED_DEVICE_DETAILS, "getConnectedDeviceDetails "
                + "deviceId : " + deviceId);
        DeviceData deviceDetails = null;
        if (!mDeviceStatusMap.isEmpty()) {
            deviceDetails = mDeviceStatusMap.get(deviceId);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DSM_DS_MAP
                    + mDeviceStatusMap);
            mLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_DEVICE_STATUS_MANAGER_DEVICE_STATUS_MAP_EMPTY, mDeviceStatusMap
                    .isEmpty(), DSM_DS_MAP + mDeviceStatusMap);
        }
        if (deviceDetails != null) {
            mLogUtility.info(DeviceManagerServiceLogIds
                    .DEVICE_STATUS_MANAGER_GET_CONNECTED_DEVICE_DETAILS, "getDeviceDetails "
                    + "deviceDetails : " + deviceDetails.toString());
        }
        TraceLog.exitLog();
        return deviceDetails;
    }

    /**
     * @brief Method for remove device from deviceStatusMap
     * @param deviceId : Bluetooth device Id
     */
    public void removeDeviceFromStatusMap(String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null) {
            if (!mDeviceStatusMap.isEmpty()) {
                mDeviceStatusMap.remove(deviceId);
                mLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_DEVICE_STATUS_MANAGER_REMOVE_DEVICE_STATUS_MAP);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DSM_DS_MAP
                        + mDeviceStatusMap);
                mLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DEVICE_STATUS_MANAGER_REMOVE_DEVICE_STATUS_MAP_EMPTY,
                        mDeviceStatusMap.isEmpty(),
                        DSM_DS_MAP
                                + mDeviceStatusMap);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device: Null");
            mLogUtility.warn(DeviceManagerServiceLogIds.RDFSM_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }
}