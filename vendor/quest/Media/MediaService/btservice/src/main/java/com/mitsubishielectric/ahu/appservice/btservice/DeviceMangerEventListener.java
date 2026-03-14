/**
 * @file        DeviceServiceEventListener.java
 * @brief       This file contains the device service event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rajan Peter
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_A2DP;
import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_AVRCP;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.LinkedHashSet;
import java.util.Set;


/**
 * @brief Implementation for DeviceServiceEventHandler class.DeviceServiceEventHandler contains
 *        the implementations for listening the events from Service.
 */
public class DeviceMangerEventListener extends IDeviceManagerMediaCallbacks.Stub {

    /**
     * Member variable for keeping the instance of IBtServiceNotification.
     */
    private IBtServiceNotification mBtServiceNotification;

    /**
     * IDeviceNotifyHMi class instance to manage callbacks
     */
    private IDeviceManagerService mDeviceManagerInterface;

    /**
     * Member variable for keeping the instance of BtServiceManager
     */
    private BtServiceManager mBtServiceManager = BtServiceManager.getBtServiceManager();

    /**
     * Member variable for keeping the instance of Avrcp device list.
     */
    private final Set<String> mAvrcpDeviceList = new LinkedHashSet<>();

    /**
     * Member variable for keeping the instance of a2dp device list.
     */
    private final Set<String> mA2dpDeviceList = new LinkedHashSet<>();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of  DeviceConnectionInfo.
     */
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * @brief DeviceMangerEventListener constructor.
     * @param btServiceNotification : IBtServiceNotification object.
     */
    public DeviceMangerEventListener(IBtServiceNotification btServiceNotification,
                                     IDeviceManagerService deviceService) {
        mBtServiceNotification = btServiceNotification;
        mDeviceManagerInterface = deviceService;
        mDeviceConnectionInfo = new DeviceConnectionInfo(Constants.SourceType.BTA);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Overridden method received when profile status changed.
     * @param deviceId : Contains the device id of the changed device
     * @param profileType : Contains the profile type.
     * @param profileStatus : Contains the profile status
     */
    @Override
    public void notifyProfileStatusChanged(String deviceId, int profileType, int profileStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "profile Status :" + profileStatus
                + "profile type : " + profileType);
        mLogUtility.info(BtServiceLogIds.BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_AND_PROF_TYPE,
                new Integer[]{profileStatus, profileType});
        mLogUtility.info(BtServiceLogIds.BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_DEV_ID, deviceId);
        if (TextUtils.isEmpty(deviceId)) {
            deviceId = "";
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DeviceMangerEventListener notifyProfileStatusChanged deviceId");
        }
        if (profileType == PROFILE_AVRCP || profileType == PROFILE_A2DP) {
            if (profileStatus == BluetoothProfile.STATE_CONNECTED) {
                handleDeviceConnection(deviceId, profileType, false);
            } else if (profileStatus == BluetoothProfile.STATE_DISCONNECTED) {
                handleDeviceDisconnection(deviceId, profileType);
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid connection status " + profileStatus);
                mLogUtility.warn(BtServiceLogIds
                                .BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_INVALID_CONNECTN_STATUS,
                        profileStatus);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "Invalid profile type " + profileType);
            mLogUtility.warn(BtServiceLogIds
                    .BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_INVALID_PROF_TYPE, profileType);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to handle device disconnection events.
     * @param deviceId : disconnected device id.
     * @param profileType : profile type.
     */
    private void handleDeviceDisconnection(String deviceId, int profileType) {
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(deviceId)) {
            TraceLog.log(Log.WARN, TAG, "Profile DisConnected");
            boolean a2dpConnectionStatus = mA2dpDeviceList.contains(deviceId);
            boolean avrcpConnectionStatus = mAvrcpDeviceList.contains(deviceId);
            if (a2dpConnectionStatus || avrcpConnectionStatus) {
                if (profileType == PROFILE_A2DP) {
                    mA2dpDeviceList.remove(deviceId);
                } else if (profileType == PROFILE_AVRCP) {
                    mAvrcpDeviceList.remove(deviceId);
                } else {
                    TraceLog.log(Log.WARN, TAG, "handleDeviceDisconnection: " + profileType);
                }
                if (a2dpConnectionStatus && avrcpConnectionStatus) {
                    mLogUtility.info(BtServiceLogIds.BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_DISCONNECTED);
                    mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
                    mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.NONE);
                    mDeviceConnectionInfo.setDeviceName("");
                    mDeviceConnectionInfo.setSerialNumber(null);
                    mBtServiceManager.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED,
                            null, null);
                    mBtServiceNotification.notifyBtDeviceConnection(mDeviceConnectionInfo);
                    checkForAnotherDeviceConnection(deviceId);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Not a connected device ");
                mLogUtility.warn(BtServiceLogIds
                        .BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_DEV_ID_NOT_CONNECTED, deviceId);
            }

        } else {
            TraceLog.log(Log.WARN, TAG, "handleDeviceDisconnection device id is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "handleDeviceDisconnection device id is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if any other device is connected or not.
     * @param deviceId : device id.
     */
    private void checkForAnotherDeviceConnection(String deviceId) {
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(deviceId)) {
            for (String id : mA2dpDeviceList) {
                if (!deviceId.equals(id) && mAvrcpDeviceList.contains(id)) {
                    mLogUtility.info(BtServiceLogIds
                            .BT_SRV_DEV_MGR_RECONNECTION_RECEIVED, id);
                    handleDeviceConnection(id, PROFILE_A2DP, true);
                    break;
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "device id is empty");
            TraceLog.log(Log.WARN, TAG, "checkForAnotherDeviceConnection: device id");
        }
        TraceLog.exitLog();
    }

    /**
     * Method to handle device connection events.
     * @param deviceId : connected device id.
     * @param profileType : profile type.
     * @param isReconnection : is reconnected.
     */
    private void handleDeviceConnection(String deviceId, int profileType, boolean isReconnection) {
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(deviceId) && !isReconnection) {
            if (profileType == PROFILE_AVRCP) {
                mAvrcpDeviceList.add(deviceId);
                TraceLog.log(Log.WARN, TAG, "AVRCP profile Connected ");
                mLogUtility.info(BtServiceLogIds
                        .BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_AVRCP_CONNECTED);

            } else {
                mA2dpDeviceList.add(deviceId);
                TraceLog.log(Log.WARN, TAG, "A2DP profile Connected ");
                mLogUtility.info(BtServiceLogIds
                        .BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_A2DP_CONNECTED);

            }
        }
        boolean a2dpConnectionStatus = mA2dpDeviceList.contains(deviceId);
        boolean avrcpConnectionStatus = mAvrcpDeviceList.contains(deviceId);
        if ((a2dpConnectionStatus && avrcpConnectionStatus)
                && !TextUtils.isEmpty(deviceId)) {
            mLogUtility.info(BtServiceLogIds
                    .BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_BOTH_PROFILES_CONNECTED);
            BluetoothDevice bluetoothDevice = BluetoothAdapter.getDefaultAdapter()
                    .getRemoteDevice(deviceId);
            String deviceName = "";
            try {
                deviceName = mDeviceManagerInterface.getDeviceData(deviceId).getDeviceName();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("Get device name exception", exception);
                mLogUtility.info(BtServiceLogIds
                                .BT_SRV_DEV_MGR_NOTIFY_PROF_STATUS_DEV_NAME_EXECPTN,
                        exception.getMessage());
            }
            mBtServiceManager.setConnectionStatus(Constants.ConnectionStatus.CONNECTED,
                    bluetoothDevice, deviceId);
            mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
            mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.NONE);
            mDeviceConnectionInfo.setDeviceName(deviceName);
            mDeviceConnectionInfo.setSerialNumber(deviceId);
            mBtServiceNotification.notifyBtDeviceConnection(mDeviceConnectionInfo);
        }
        TraceLog.exitLog();
    }
}
