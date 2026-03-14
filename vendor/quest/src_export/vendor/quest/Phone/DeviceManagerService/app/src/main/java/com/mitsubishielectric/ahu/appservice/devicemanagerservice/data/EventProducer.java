/**
 * @file        EventProducer.java
 * @brief       This file handles the notifications for HMI.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerConnectionCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerVehicleCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IProjectionDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.ITbmDeviceManagerCallBacks;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief This file handles the notifications for HMI.
 */
public class EventProducer {

    /**
     * Constant for repeating literal 'notificationType = '.
     */
    private static final String EVE_PROD_NOTIF_TYPE =  "notificationType = ";

    /**
     * Constant for repeating literal 'broadCastCallbacks case not handled'.
     */
    private static final String BCC_CASE_NOT_HANDLED =  "broadCastCallbacks case not handled";

    /**
     * Constant for repeating literal 'Exception = '.
     */
    private static final String EP_EXCEPTION =  "Exception = ";

    /**
     * This is package name of AlexaAdapter
     */
    private static final String ALEXA_ADAPTER_PACKAGE_NAME
        = "com.mitsubishielectric.ahu.appservice.alexaadapterservice";

    /**
     * This is intent action name for "Active phone change" to AlexaAdapter
     */
    private static final String INTENT_ACTION_ALEXA = ALEXA_ADAPTER_PACKAGE_NAME + ".ACTION_NOTIFY_ACTIVE_PHONE";

    /**
     * Constant for storing alexa adapter intent extra  key
     */
    private static final String INTENT_EXTRA_KEY_ALEXA = "KEY_DEVICE_ID";

    /**
     * Constant for repeating literal "No Receivers found'.
     */
    private static final String NO_RCVR_FOUND =  "No Receivers found";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Handler instance to handle broadcast messages from callbacks.
     */
    private Handler mDeviceManagerCallBackEventHandler;

    /**
     * Saves the list of callbacks to send notifications to HMI.
     */
    private final RemoteCallbackList<IDeviceManagerCallbacks> mCallbacks
            = new RemoteCallbackList<>();

    /**
     * Saves the list of callbacks to send notifications to Media HMI.
     */
    private final RemoteCallbackList<IDeviceManagerMediaCallbacks> mMediaCallbacks
            = new RemoteCallbackList<>();

    /**
     * Saves the list of callbacks to send notifications to Vehicle HMI.
     */
    private final RemoteCallbackList<IDeviceManagerVehicleCallbacks> mVehicleCallbacks
            = new RemoteCallbackList<>();

    /**
     * Saves the list of projection callbacks to send notifications to Media.
     */
    private final RemoteCallbackList<IProjectionDeviceManagerCallbacks> mProjectionCallbacks
            = new RemoteCallbackList<>();

    /**
     * Saves the list of device connection callbacks to send notifications to Shortcut.
     */
    private final RemoteCallbackList<IDeviceManagerConnectionCallbacks> mConnectionCallbacks
            = new RemoteCallbackList<>();
    /**
     * Saves the list of Tbm DeviceManager Callbacks .
     */
    private final RemoteCallbackList<ITbmDeviceManagerCallBacks> mTbmCallbacks
            = new RemoteCallbackList<>();

    /**
     * @brief Constructor for EventProducer
     * @param context : Instance of Context
     * @param deviceManagerCallBackEventHandler : Instance of DeviceManagerCallBackEventHandler
     */
    public EventProducer(Context context, Handler deviceManagerCallBackEventHandler) {
        mContext = context;
        mDeviceManagerCallBackEventHandler = deviceManagerCallBackEventHandler;
    }

    /**
     * @brief Method for broadcast callbacks to consumers
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    private synchronized void broadCastCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setCallbackDatas(notificationType, bundle);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.PHONE_BROADCAST_KEY_DATA,
                deviceManagerData);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.PHONE_BROADCAST_CALLBACK,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast media callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    private synchronized void broadCastMediaCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setCallbackDatas(notificationType, bundle);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.MEDIA_BROADCAST_KEY_DATA,
                deviceManagerData);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.MEDIA_BROADCAST_CALLBACK,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast device connection callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    private synchronized void broadCastShortcutDeviceConnectionCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_NOTIFICATION_TYPE, notificationType);
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setCallbackDatas(notificationType, bundle);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DEVICE_CONNECTION_BROADCAST_KEY_DATA,
                deviceManagerData);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_CALL_BACKS,
                "broadCastDeviceConnectionCallbacks invoked");
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.DEVICE_CONNECTION_CALLBACK,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast Vehicle callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    private synchronized void broadCastVehicleCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setCallbackDatas(notificationType, bundle);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.VEHICLE_BROADCAST_KEY_DATA,
                deviceManagerData);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.VEHICLE_BROADCAST_CALLBACK,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast.
     * @param bundle           : Instance of Bundle
     */
    private synchronized void broadCastProjectionCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        int broadcastCount = mProjectionCallbacks.beginBroadcast();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "broadCastProjectionCallbacks broadcastCount = "
                        + broadcastCount + EVE_PROD_NOTIF_TYPE + notificationType);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_CALLBACKS_BROADCAST_COUNT, broadcastCount);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_CALLBACKS_NOTIFICATION_TYPE, notificationType);
        for (int i = 0; i < broadcastCount; i++) {
            try {
                switch (notificationType) {
                    case DeviceServiceConstants.NOTIFY_PROJECTION_STATUS_CHANGE:
                        if (bundle != null) {
                            DeviceData deviceData = bundle.getParcelable(DeviceServiceConstants
                                    .KEY_PROJECTION_DEVICE);
                            int connectionStatus = bundle.getInt(DeviceServiceConstants
                                    .KEY_PROFILE_STATUS);
                            mProjectionCallbacks.getBroadcastItem(i)
                                    .onProjectionDeviceStatusChanged(deviceData,
                                            connectionStatus);
                            if (deviceData != null) {
                                int connectionManagerId = deviceData.getConnectionManagerDevId();
                                int lastConnectionType = deviceData.getLastConnectionType();
                                sLogUtility.info(DeviceManagerServiceLogIds
                                                .CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_STATUS,
                                        new Integer[]{connectionManagerId, connectionStatus, lastConnectionType});
                            } else {
                                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceData is null");
                            }
                        }
                        break;

                    case DeviceServiceConstants.NOTIFY_PROJECTION_DEVICE_CHANGE:
                        if (bundle != null) {
                            DeviceData addedDeviceData = bundle.getParcelable(DeviceServiceConstants
                                    .KEY_ADDED_PROJECTION_DEVICE);
                            DeviceData removedDeviceData = bundle.getParcelable(DeviceServiceConstants
                                    .KEY_REMOVED_PROJECTION_DEVICE);
                            mProjectionCallbacks.getBroadcastItem(i)
                                    .onProjectionDeviceChanged(addedDeviceData, removedDeviceData);
                        }
                        break;

                    default:
                        TraceLog.log(Log.INFO,
                                DeviceServiceConstants.TAG, BCC_CASE_NOT_HANDLED);
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_CALLBACKS_UNHANDLED,
                                "Unhandled projection callBack",
                                BCC_CASE_NOT_HANDLED);
                        break;
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(EP_EXCEPTION, remoteException);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_BROADCAST_PROJECTION_CALLBACKS_REMOTE_EXCEPTION,
                        EP_EXCEPTION + remoteException);
            }
        }
        mProjectionCallbacks.finishBroadcast();
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    public void notifyBroadCastCallbacks(int notificationType, Bundle bundle) {
        switch (notificationType) {
            case DeviceServiceConstants.NOTIFY_GLOBAL_DND_STATUS_CHANGED:
            case DeviceServiceConstants.NOTIFY_MULTI_PHONE_SUPPORT_CHANGED:
                broadCastVehicleCallbacks(notificationType, bundle);
                break;
            case DeviceServiceConstants.NOTIFY_HFP_CONNECTION_STATE_CHANGED:
            case DeviceServiceConstants.NOTIFY_PBAP_CONNECTION_STATE_CHANGED:
            case DeviceServiceConstants.NOTIFY_A2DP_CONNECTION_STATE_CHANGED:
            case DeviceServiceConstants.NOTIFY_AVRCP_CONNECTION_STATE_CHANGED:
            case DeviceServiceConstants.NOTIFY_PROFILE_STATUS_CHANGED:
                broadCastMediaCallbacks(notificationType, bundle);
                broadCastShortcutDeviceConnectionCallbacks(notificationType, bundle);
                break;
            default:
                broadCastCallbacks(notificationType, bundle);
                break;
        }
    }

    /**
     * @brief Method used to notify bluetooth capabilities changed
     * @param deviceId : Device MAC address.
     */
    public void notifyOnBluetoothDeviceCapabilitiesChanged(String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null && !deviceId.isEmpty()) {
            Bundle bundle = new Bundle();
            bundle.putString(DeviceServiceConstants.KEY_BLUETOOTH_DEVICE_CAPABILITY_CHANGED,
                    deviceId);
            broadCastCallbacks(DeviceServiceConstants.NOTIFY_BLUETOOTH_DEVICE_CAPABILITY_CHANGED,
                    bundle);
        } else {
            TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "deviceId is null or empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI about USB device detached.
     * @param deviceData : Instance of DeviceData
     */
    public void notifyUsbDeviceDetached(DeviceData deviceData) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putParcelable(DeviceServiceConstants.KEY_USB_DETACHED, deviceData);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_USB_DETACHED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify application stop status to HMI
     */
    public void notifyOnAppStop() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "notifyOnAppStop status");
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_NOTIFY_ON_APP_STOP, "notifyOnAppStop status");
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceServiceConstants.KEY_ON_APP_STOP_STATUS, true);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_ON_APP_STOP, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI when new device is found
     */
    public void notifyBluetoothDeviceFound(ArrayList<DeviceData> btFoundDeviceList) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList(DeviceServiceConstants.KEY_BLUETOOTH_DEVICE_FOUND,
                btFoundDeviceList);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_BLUETOOTH_DEVICE_FOUND, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI when new device is found
     */
    public void notifyBluetoothDiscoveryFinished(ArrayList<DeviceData> btFoundDeviceList) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putParcelableArrayList(DeviceServiceConstants.KEY_BLUETOOTH_DISCOVERY_FINISHED,
                btFoundDeviceList);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "notifyBluetoothDiscoveryFinished: mBluetoothFoundDeviceList - "
                        + btFoundDeviceList);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_DEVICE_START_BLUETOOTH_DEVICE_LIST,
                btFoundDeviceList.size(),
                "notifyBluetoothDiscoveryFinished: mBluetoothFoundDeviceList - "
                        + btFoundDeviceList);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_BLUETOOTH_DEVICE_DISCOVERY_FINISHED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify profile status changes.
     * @param deviceId : Device address.
     * @param profileType : Profile type.
     * @param status : profile status (Connected/Disconnected)
     */
    public void notifyProfileStatusChanged(String deviceId, int profileType, int status) {
        TraceLog.entryLog();
        if (deviceId != null && !deviceId.isEmpty()) {
            Bundle bundle = new Bundle();
            bundle.putString(DeviceServiceConstants.KEY_DEVICE_ID, deviceId);
            bundle.putInt(DeviceServiceConstants.KEY_PROFILE_TYPE, profileType);
            bundle.putInt(DeviceServiceConstants.KEY_PROFILE_STATUS, status);
            broadCastMediaCallbacks(DeviceServiceConstants.NOTIFY_PROFILE_STATUS_CHANGED, bundle);
            broadCastShortcutDeviceConnectionCallbacks(DeviceServiceConstants.NOTIFY_PROFILE_STATUS_CHANGED, bundle);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId : " + deviceId);
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_DEVICE_START_NOTIFY_PROFILE_STATUS_DEVICE_ID,
                    deviceId, "deviceId : " + deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying device details change
     * @param deviceDetails : Connected device details
     */
    public void notifyDeviceDetailsChange(DeviceData deviceDetails) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putParcelable(DeviceServiceConstants.KEY_DEVICE_DETAILS_CHANGE, deviceDetails);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_DEVICE_DETAILS_CHANGE, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI about USB device attachment
     * @param deviceData : Instance of DeviceData
     */
    public void notifyUsbDeviceAttached(DeviceData deviceData) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putParcelable(DeviceServiceConstants.KEY_USB_ATTACHED, deviceData);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_USB_ATTACHED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify projection profile status changes.
     * @param deviceData : Device details.
     * @param connectionStatus : Profile connection status.
     */
    public void notifyOnProjectionProfileStatusChanged(DeviceData deviceData, int connectionStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putParcelable(DeviceServiceConstants.KEY_PROJECTION_DEVICE, deviceData);
        bundle.putInt(DeviceServiceConstants.KEY_PROFILE_STATUS, connectionStatus);
        broadCastProjectionCallbacks(DeviceServiceConstants.NOTIFY_PROJECTION_STATUS_CHANGE, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify projection device change.
     *
     * @param addedDeviceData : DeviceData added or kept in DB
     * @param removedDeviceData : DeviceData removed from DB
     */
    public void notifyProjectionDeviceChanged(DeviceData addedDeviceData, DeviceData removedDeviceData) {
        TraceLog.entryLog();
        if (addedDeviceData != null && removedDeviceData != null) {
            Bundle bundle = new Bundle();
            bundle.putParcelable(DeviceServiceConstants.KEY_ADDED_PROJECTION_DEVICE, addedDeviceData);
            bundle.putParcelable(DeviceServiceConstants.KEY_REMOVED_PROJECTION_DEVICE, removedDeviceData);
            broadCastProjectionCallbacks(DeviceServiceConstants.NOTIFY_PROJECTION_DEVICE_CHANGE, bundle);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "addDeviceData or removedDeviceData is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .DEV_MGR_CONN_POLICY_MGR_NOTIFY_PROJECTION_DEVICE_CHANGED_ADD_OR_REMOVE_DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify Multi Phone Support Status change to HMI
     * @param status : Multi phone support status
     */
    public void notifyMultiPhoneSupportStatusChange(boolean status) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceServiceConstants.KEY_MULTI_PHONE_SUPPORT_STATUS, status);
        notifyBroadCastCallbacks(DeviceServiceConstants.NOTIFY_MULTI_PHONE_SUPPORT_CHANGED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadStatus : Represents the download status.
     */
    public void notifyDownloadStateChanged(String deviceId, int downloadStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.KEY_PBAP_CONNECTION_STATE_DEVICE_ADDRESS, deviceId);
        bundle.putInt(DeviceServiceConstants.KEY_DOWNLOAD_STATUS, downloadStatus);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_DOWNLOAD_STATUS_CHANGED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying phone book size based on path.
     * @param deviceId : device id
     * @param path : path of contact.
     * @param size : size of contact.
     */
    public void notifyDownloadPhoneBookSize(String deviceId, String path, int size) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.KEY_PBAP_CONNECTION_STATE_DEVICE_ADDRESS, deviceId);
        bundle.putString(DeviceServiceConstants.KEY_PHONE_BOOK_PATH, path);
        bundle.putInt(DeviceServiceConstants.KEY_PHONE_BOOK_SIZE, size);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_PHONE_BOOK_SIZE, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify phone number to service
     * @param deviceId : Id of device
     * @param phoneNumber : phone number of device
     */
    public void notifyDevicePhoneNumber(String deviceId, String phoneNumber) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.KEY_DEVICE_ID, deviceId);
        bundle.putString(DeviceServiceConstants.KEY_DEVICE_PHONE_NUMBER, phoneNumber);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_DEVICE_PHONE_NUMBER, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will update the sorted device arraylist
     *          and notify if there is any change in list
     * @param sortedDeviceList :  ArrayList&lt;String&gt; - Arraylist of sorted device list
     */
    public void notifySortedDeviceListChanged(ArrayList<String> sortedDeviceList) {
        TraceLog.entryLog();
        TraceLog.log(DeviceServiceConstants.TAG, "notifySortedDeviceListChanged - "
                + sortedDeviceList);
        if (sortedDeviceList != null) {
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_CONN_POLICY_MGR_NOTIF_SORTED_LIST_CHNGED_ARG_LIST,
                    sortedDeviceList.toString());
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_NOTIF_SORTED_LIST_CHNGED_SORTED_DEVICE_LIST_NULL);
        }
        Bundle bundle = new Bundle();
        bundle.putStringArrayList(DeviceServiceConstants.KEY_NOTIFY_NOTIFY_SORTED_DEVICE_LIST_CHANGED,
                sortedDeviceList);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_SORTED_DEVICE_LIST_CHANGED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Sends notification to HMI.
     * @param status : pairing status to be sent to HMI.
     * @param deviceData : Device data of the paired device.
     */
    public void notifyPairingStatus(int status, DeviceData deviceData) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceServiceConstants.KEY_PAIRING_STATUS, status);
        bundle.putParcelable(DeviceServiceConstants.KEY_PAIRING_DEVICE_DATA, deviceData);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_PAIRING_STATUS_CHANGE, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Sends notification to HMI.
     * @param status : siri status .
     */
    public void notifySiriSatusChange(boolean status) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceServiceConstants.KEY_SIRI_STATUS, status);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_SIRI_STATUS_CHANGE, bundle);
        TraceLog.exitLog();

    }

    /**
     * @brief paired device list changes sends notification to HMI.
     */
    public void notifyPairedDeviceListChanged() {
        TraceLog.entryLog();
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_PAIRED_DEVICE_LIST_CHANGED, null);
        TraceLog.exitLog();
    }

    /**
     * @brief DeviceData changed notification sends to the HMI.
     * @param deviceData : paired device Data.
     */
    public void notifyDeviceDataStatus(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(DeviceServiceConstants.TAG, "devicestatusdeviceId = " + deviceData.getDeviceId());
            sLogUtility.info(DeviceManagerServiceLogIds.NOTIFY_DEVICE_DATA, deviceData.toString());
        }
        Bundle bundle = new Bundle();
        bundle.putParcelable(DeviceServiceConstants.KEY_DEVICE_DATA_STATUS_CHANGE, deviceData);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_DEVICE_DATA_STATUS_CHANGE, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief DeviceData changed notification sends to the HMI.
     * @param deviceData : paired device Data.
     */
    public void notifySupportedProfilesChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putParcelable(DeviceServiceConstants.KEY_SUPPORTED_PROFILES_DATA_CHANGE, deviceData);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_SUPPORTED_PROFILES_DATA_CHANGE, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Notify favorite device list change to HMI.
     * @param favoriteList : Represents list with favorite device ids.
     */
    public void notifyFavoriteDeviceListChanged(List<String> favoriteList) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        TraceLog.log(DeviceServiceConstants.TAG, "Favorite List - " + favoriteList);
        ArrayList<String> deviceFavoriteList = new ArrayList<>(favoriteList);
        bundle.putStringArrayList(DeviceServiceConstants.KEY_DEVICE_FAVORITE_DATA_CHANGES,
                deviceFavoriteList);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_DEVICE_FAVORITE_DETAILS_CHANGE, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the connection state change to device service
     * @param device : BluetoothDevice object instance
     * @param hfpStatus : The connection status of HFP
     */
    public void notifyHfpConnectionStateChanged(BluetoothDevice device, int hfpStatus) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.HFP_CONN_STATE_CHANGE, hfpStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.HFP_CONN_STATE_DEVICE, device.getAddress());
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "hfpstatus = " + hfpStatus);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId = " + device.getAddress());
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceServiceConstants.KEY_HFP_CONNECTION_STATE_STATUS, hfpStatus);
        bundle.putString(DeviceServiceConstants.KEY_HFP_CONNECTION_STATE_DEVICE_ADDRESS,
                device.getAddress());
        broadCastMediaCallbacks(DeviceServiceConstants.NOTIFY_HFP_CONNECTION_STATE_CHANGED, bundle);
        broadCastShortcutDeviceConnectionCallbacks(DeviceServiceConstants.NOTIFY_HFP_CONNECTION_STATE_CHANGED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify a2dp connection state change to device service
     * @param device : BluetoothDevice object instance
     * @param a2dpStatus : The connection status of A2dp
     */
    public void notifyA2dpConnectionStateChanged(BluetoothDevice device, int a2dpStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceServiceConstants.KEY_A2DP_CONNECTION_STATE_STATUS, a2dpStatus);
        bundle.putString(DeviceServiceConstants.KEY_A2DP_CONNECTION_STATE_DEVICE_ADDRESS,
                device.getAddress());
        broadCastMediaCallbacks(DeviceServiceConstants.NOTIFY_A2DP_CONNECTION_STATE_CHANGED, bundle);
        broadCastShortcutDeviceConnectionCallbacks(DeviceServiceConstants.NOTIFY_A2DP_CONNECTION_STATE_CHANGED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the avrcp connection state change to device service
     * @param device : BluetoothDevice object instance
     * @param avrcpStatus : The connection status of Avrcp
     */
    public void notifyAvrcpConnectionStateChanged(BluetoothDevice device, int avrcpStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceServiceConstants.KEY_AVRCP_CONNECTION_STATE_STATUS, avrcpStatus);
        bundle.putString(DeviceServiceConstants.KEY_AVRCP_CONNECTION_STATE_DEVICE_ADDRESS,
                device.getAddress());
        broadCastMediaCallbacks(DeviceServiceConstants.NOTIFY_AVRCP_CONNECTION_STATE_CHANGED, bundle);
        broadCastShortcutDeviceConnectionCallbacks(
                DeviceServiceConstants.NOTIFY_AVRCP_CONNECTION_STATE_CHANGED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the connection state change to device service
     * @param device : BluetoothDevice object instance
     * @param pbapStatus : The connection status of PBAP
     */
    public void notifyPbapConnectionStateChanged(BluetoothDevice device, int pbapStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceServiceConstants.KEY_PBAP_CONNECTION_STATE_STATUS, pbapStatus);
        bundle.putString(DeviceServiceConstants.KEY_PBAP_CONNECTION_STATE_DEVICE_ADDRESS,
                device.getAddress());
        broadCastMediaCallbacks(DeviceServiceConstants.NOTIFY_PBAP_CONNECTION_STATE_CHANGED, bundle);
        broadCastShortcutDeviceConnectionCallbacks(DeviceServiceConstants.NOTIFY_PBAP_CONNECTION_STATE_CHANGED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update "add device" button state.
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    public void updateAddDeviceButtonState(boolean enableStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Add device button enable status : "
                + enableStatus);
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceServiceConstants.KEY_ADD_DEVICE_BUTTON_STATE,
                enableStatus);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_ADD_DEVICE_BUTTON_STATE_CHANGED,
                bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief notify pairing request to HMI.
     * @param pairCode : pairing request paircode
     * @param deviceData : Instance of DeviceData contains paired device details.
     */
    public void notifyPairRequest(int pairCode, DeviceData deviceData) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceServiceConstants.KEY_PAIR_REQUEST_CODE, pairCode);
        bundle.putParcelable(DeviceServiceConstants.KEY_PAIR_CODE_DEVICE_DATA, deviceData);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_PAIR_REQUEST, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify Global DND status change
     * @param anyProjectionActive : Projection active status
     * @param globalDndStatus : Global DND status
     */
    public void notifyGlobalDndStatusChanged(boolean anyProjectionActive, boolean globalDndStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceServiceConstants.KEY_GLOBAL_DND_STATUS, globalDndStatus);
        broadCastVehicleCallbacks(DeviceServiceConstants.NOTIFY_GLOBAL_DND_STATUS_CHANGED, bundle);
        // broadcast  global dnd status change to hmi.
        //CACDF-44889 fix for DND issue.
        sLogUtility.info(DeviceManagerServiceLogIds.EP_NOTIFY_GLOBAL_DND_STATUS_CHANGED,
                anyProjectionActive);
        sLogUtility.info(DeviceManagerServiceLogIds.EP_NOTIFY_GLOBAL_DND_STATUS,
                globalDndStatus);
        broadCastDndProjectionStatusToHmi(anyProjectionActive, globalDndStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify device deletion to HMI and other service
     * @param deviceId : The deleted device id
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false.
     * @param deviceData : The deleted device data
     */
    public void notifyDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.KEY_DEVICE_ID_DEVICE_DELETION, deviceId);
        bundle.putBoolean(DeviceServiceConstants.KEY_IS_LEAST_USED_DEVICE, isLeastUsedDevice);
        // passing the deleted device data diretcly to HMI
        bundle.putParcelable(DeviceServiceConstants.KEY_DEVICE_DATA_DEVICE_DELETION, deviceData);
        notifyBroadCastCallbacks(DeviceServiceConstants.NOTIFY_DEVICE_DELETION, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to broadcast the dnd status change or projection ongoing status changes to hmi.
     */
    public void broadCastDndProjectionStatusToHmi(boolean isAnyProjectionActive, boolean globalDndStatus) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceConstants.MenuBarSupport.KEY_GLOBAL_DND_STATUS, globalDndStatus);
        bundle.putBoolean(DeviceConstants.MenuBarSupport.KEY_IS_PROJECTION_ENABLED,
                isAnyProjectionActive);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_DEVICE_GLOBAL_DND_STATUS, globalDndStatus);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_DEVICE_PROJECTION_ACTIVE_STATUS,
                isAnyProjectionActive);
        if (mContext != null) {
            Intent intent = new Intent();
            intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
            PackageManager pm = mContext.getPackageManager();
            List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                    PhoneConstants.PopupFlags.FLAG_ZERO);
            if (resolveInfoList == null || resolveInfoList.size() != PhoneConstants.PopupFlags.FLAG_ONE) {
                sLogUtility.info(DeviceManagerServiceLogIds.DVC_MNGR_SERVICE_NO_RECEIVER_FOUND,
                        NO_RCVR_FOUND);
            } else {
                for (ResolveInfo resolveInfo : resolveInfoList) {
                    Intent explicitIntent = new Intent();
                    ComponentName componentName = new
                            ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                            resolveInfo.activityInfo.name);
                    explicitIntent.setComponent(componentName);
                    explicitIntent.putExtra(DeviceConstants.MenuBarSupport.EXTRA_DND_PROJECTION_STATUS,
                            bundle);
                    explicitIntent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
                    mContext.sendBroadcast(explicitIntent, DeviceServiceConstants
                            .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
                }
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONN_POLICY_MGR_BROADCAST_PROJECTION_STATUS_TO_HMI_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify when an active wired projection device detached.
     * @param profile : Last active profile.
     * @param data : DeviceData to notify.
     */
    public void notifyProjectionProfileDisconnected(int profile, DeviceData data) {
        TraceLog.entryLog();
        Intent intent = createExplicitIntent();
        if (data != null) {
            intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                    DeviceConstants.PopupType.USB_DETACHED_NOTIFICATION);
            intent.putExtra(DeviceConstants.BUNDLE_DEVICE_ID, data.getDeviceId());
            intent.putExtra(DeviceConstants.BUNDLE_PROFILE_TYPE, profile);
            mContext.sendBroadcast(intent, DeviceServiceConstants
                    .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sends broadcast notifying HMI about previous connection lost
     * @param profileTxt : connected profile text(phone/audio/both)
     * @param deviceName : deviceName of connected device
     * @param disName : Represent the disconnected Device name.
     */
    public void sendPreviousConnectionLostPopup(String profileTxt, String deviceName, String
            disName) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SEND_PREVIOUS_CONNECTION_LOST, "Connected >> "
                + deviceName + " :: Disconnected >> " + disName);
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.PREVIOUS_CONNECTION_LOST);
        intent.putExtra(DeviceConstants.BUNDLE_CONNECTED_PHONE_NAME, deviceName);
        intent.putExtra(DeviceConstants.BUNDLE_DISCONNECTED_NAME, disName);
        intent.putExtra(DeviceConstants.BUNDLE_CONNECTED_PHONE_TYPE, profileTxt);
        if (mContext != null) {
            mContext.sendBroadcast(intent, DeviceServiceConstants
                    .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mContext is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_SEND_PREVIOUS_CONNECTION_LOST_POPUP_CONTEXT_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Sends broadcast notifying HMI about technical error in connection
     * @param deviceName : device name of detached device
     * @param deviceId : device Id of detached device
     */
    public void sendTechnicalErrorPopUp(String deviceName, String deviceId) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SEND_TECHNICAL_ERROR_POPUP, "device name - "
                + deviceName, "device ID - " + deviceId);
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.TECHNICAL_ERROR);
        intent.putExtra(DeviceConstants.BUNDLE_CONNECTED_PHONE_NAME, deviceName);
        intent.putExtra(DeviceConstants.BUNDLE_CONNECTED_PHONE_ID, deviceId);
        mContext.sendBroadcast(intent, DeviceServiceConstants
                .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Sends broadcast notifying HMI about Max_device_paired
     * @param leastUsedDeviceName : device name of least used device
     * @param leastUsedDeviceId : device Id of least used device
     * @param newDeviceId : device Id of newly added device
     * @param isWired : represents whether the connection is wired or wireless
     */
    public void sendMaxPairedDevicePopup(String leastUsedDeviceName, String leastUsedDeviceId,
                                         String newDeviceId, boolean isWired) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.EP_SEND_MAX_PAIRED_DEVICE_POPUP);
        sLogUtility.info(DeviceManagerServiceLogIds.EP_LEAST_USED_DEVICE_NAME, leastUsedDeviceName);
        sLogUtility.info(DeviceManagerServiceLogIds.EP_NEWLY_ADDED_DEVICE_ID, newDeviceId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ep_least_used_device_name"
                + leastUsedDeviceName + "least_device_Id" + leastUsedDeviceId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ep_newly_added_device_Id"
                + newDeviceId);
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.MAX_PAIRED_DEVICE);
        intent.putExtra(DeviceConstants.BUNDLE_LEAST_CONNECTED_DEVICE_NAME, leastUsedDeviceName);
        intent.putExtra(DeviceConstants.BUNDLE_LEAST_CONNECTED_DEVICE_ID, leastUsedDeviceId);
        intent.putExtra(DeviceConstants.BUNDLE_NEWLY_CONNECTED_DEVICE_ID, newDeviceId);
        intent.putExtra(DeviceConstants.BUNDLE_CHECK_IS_WIRED, isWired);
        mContext.sendBroadcast(intent, DeviceServiceConstants
                .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify bond state changed as Bond bonded
     * @param deviceId : Device Id of bond bonded device
     */
    public void notifyBondBondedToHmi(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Bonded_Dev_Id_" + deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.EP_BONDED_DEVICE_ID, deviceId);
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.KEY_BOND_BONDED_DEVICE_ID, deviceId);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_BOND_BONDED_STATUS, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     */
    private Intent createExplicitIntent() {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent intent = new Intent();
        intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                DeviceServiceConstants.DEFAULT_INDEX_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != DeviceServiceConstants.INDEX_ONE) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, NO_RCVR_FOUND);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_NO_RCEIVERS_FOUND,
                    NO_RCVR_FOUND, NO_RCVR_FOUND);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                intent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                intent.setComponent(componentName);
                intent.setAction(DeviceServiceConstants.DEVICE_BROADCAST_ACTION);
            }
        }
        TraceLog.exitLog();
        return intent;
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     */
    private Intent createExplicitIntentForAlexa() {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent intent = new Intent();
        intent.setAction(INTENT_ACTION_ALEXA);
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent,
                DeviceServiceConstants.DEFAULT_INDEX_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != DeviceServiceConstants.INDEX_ONE) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, NO_RCVR_FOUND);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_CONNECTION_MANAGER_NO_RCEIVERS_FOUND);
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                intent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                intent.setComponent(componentName);
                intent.setAction(INTENT_ACTION_ALEXA);
            }
        }
        TraceLog.exitLog();
        return intent;
    }

    /**
     * @brief Function used to handle broadCast callbacks.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    public synchronized void handleBroadCastCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        if (mCallbacks != null) {

            int broadcastCount = mCallbacks.beginBroadcast();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "broadCastCallbacks broadcastCount = "
                            + broadcastCount + EVE_PROD_NOTIF_TYPE + notificationType);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_BROADCAST_COUNT,
                    broadcastCount,
                    "broadCastallbacks broadcastCount = " + broadcastCount);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_NOTIFICATION_TYPE,
                    notificationType,
                    "broadCastCallbacks notificationType = " + notificationType);

            for (int i = 0; i < broadcastCount; i++) {
                try {
                    if (mCallbacks.getBroadcastItem(i) != null) {
                        switch (notificationType) {

                            case DeviceServiceConstants.NOTIFY_DEVICE_DETAILS_CHANGE:
                                DeviceData deviceDetails = bundle
                                        .getParcelable(DeviceServiceConstants.KEY_DEVICE_DETAILS_CHANGE);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyDeviceDetailsChange(deviceDetails);
                                break;

                            case DeviceServiceConstants.NOTIFY_PAIRING_STATUS_CHANGE:
                                int status = bundle.getInt(DeviceServiceConstants.KEY_PAIRING_STATUS);
                                DeviceData pairingDeviceData = bundle
                                        .getParcelable(DeviceServiceConstants.KEY_PAIRING_DEVICE_DATA);
                                mCallbacks.getBroadcastItem(i).pairingStatus(status, pairingDeviceData);
                                break;

                            case DeviceServiceConstants.NOTIFY_PAIRED_DEVICE_LIST_CHANGED:
                                mCallbacks.getBroadcastItem(i).notifyPairedDeviceListChanged();
                                break;

                            case DeviceServiceConstants.NOTIFY_DEVICE_DATA_STATUS_CHANGE:
                                DeviceData deviceData = bundle
                                        .getParcelable(DeviceServiceConstants.KEY_DEVICE_DATA_STATUS_CHANGE);
                                if (deviceData != null) {
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData :"
                                            + deviceData.toString());
                                    sLogUtility.info(DeviceManagerServiceLogIds
                                                    .CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_DEVICE_DATA,
                                            deviceData.getDeviceId());
                                } else {
                                    sLogUtility.info(DeviceManagerServiceLogIds
                                            .CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_DEVICE_DATA_NULL);
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Deviceid null");
                                }
                                mCallbacks.getBroadcastItem(i)
                                        .notifyDeviceDataStatusChanged(deviceData);
                                break;

                            case DeviceServiceConstants.NOTIFY_PAIR_REQUEST:
                                int pairCode = bundle.getInt(DeviceServiceConstants.KEY_PAIR_REQUEST_CODE);
                                DeviceData pairDeviceData = bundle
                                        .getParcelable(DeviceServiceConstants.KEY_PAIR_CODE_DEVICE_DATA);
                                mCallbacks.getBroadcastItem(i).pairRequest(pairCode, pairDeviceData);
                                break;

                            case DeviceServiceConstants.NOTIFY_AUDIO_STATE_CHANGED:
                                int stateAudio = bundle
                                        .getInt(DeviceServiceConstants.KEY_NOTIFY_AUDIO_STATE_CHANGED_STATE);
                                String deviceAddressAudio = bundle
                                        .getString(DeviceServiceConstants
                                                .KEY_NOTIFY_AUDIO_STATE_CHANGED_DEVICE_ADDRESS);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyAudioStateChanged(deviceAddressAudio, stateAudio);
                                break;

                            case DeviceServiceConstants.NOTIFY_ACTIVE_PHONE_CHANGED:
                                String deviceId = bundle.getString(DeviceServiceConstants.KEY_DEVICE_ID);
                                mCallbacks.getBroadcastItem(i).notifyActivePhoneChanged(deviceId);
                                break;

                            case DeviceServiceConstants.NOTIFY_SORTED_DEVICE_LIST_CHANGED:
                                List<String> sortedList = bundle
                                        .getStringArrayList(DeviceServiceConstants
                                                .KEY_NOTIFY_NOTIFY_SORTED_DEVICE_LIST_CHANGED);

                                mCallbacks.getBroadcastItem(i)
                                        .notifySortedDeviceListChanged(sortedList);
                                break;

                            case DeviceServiceConstants.NOTIFY_DEVICE_FAVORITE_DETAILS_CHANGE:
                                List<String> favoriteList = bundle
                                        .getStringArrayList(DeviceServiceConstants
                                                .KEY_DEVICE_FAVORITE_DATA_CHANGES);
                                TraceLog.log(DeviceServiceConstants.TAG, "Favorite List - "
                                        + favoriteList);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyFavoriteDeviceListChanged(favoriteList);
                                break;

                            case DeviceServiceConstants.NOTIFY_SUPPORTED_PROFILES_DATA_CHANGE:
                                DeviceData deviceDataProfiles = bundle
                                        .getParcelable(DeviceServiceConstants
                                                .KEY_SUPPORTED_PROFILES_DATA_CHANGE);
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData :"
                                        + deviceDataProfiles.toString());
                                mCallbacks.getBroadcastItem(i)
                                        .notifySupportedProfilesChanged(deviceDataProfiles);
                                break;

                            case DeviceServiceConstants.NOTIFY_DEVICE_DELETION:
                                String deletedDeviceId
                                        = bundle
                                        .getString(DeviceServiceConstants.KEY_DEVICE_ID_DEVICE_DELETION);
                                boolean isLeastUsedDevice = bundle
                                        .getBoolean(DeviceServiceConstants.KEY_IS_LEAST_USED_DEVICE);
                                TraceLog.log(DeviceServiceConstants.TAG, "NOTIFY_DEVICE_DELETION - "
                                        + deletedDeviceId);
                                DeviceData deletedDeviceData = bundle.getParcelable(DeviceServiceConstants
                                        .KEY_DEVICE_DATA_DEVICE_DELETION);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyDeviceDeletion(deletedDeviceId, isLeastUsedDevice, deletedDeviceData);
                                break;

                            case DeviceServiceConstants.NOTIFY_USB_ATTACHED: {
                                DeviceData usbAttachedDeviceData = bundle.getParcelable(
                                        DeviceServiceConstants.KEY_USB_ATTACHED);
                                mCallbacks.getBroadcastItem(i).notifyUsbDeviceAttached(
                                        usbAttachedDeviceData);
                                break;
                            }

                            case DeviceServiceConstants.NOTIFY_USB_DETACHED: {
                                DeviceData usbDeviceDetails = bundle.getParcelable(
                                        DeviceServiceConstants.KEY_USB_DETACHED);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyUsbDeviceDetached(usbDeviceDetails);
                                break;
                            }

                            case DeviceServiceConstants.NOTIFY_BLUETOOTH_DEVICE_FOUND: {
                                ArrayList<DeviceData> deviceFoundData = bundle
                                        .getParcelableArrayList(DeviceServiceConstants
                                                .KEY_BLUETOOTH_DEVICE_FOUND);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyBluetoothDeviceFound(deviceFoundData);
                                break;
                            }
                            case DeviceServiceConstants.NOTIFY_BLUETOOTH_DEVICE_DISCOVERY_FINISHED: {
                                ArrayList<DeviceData> deviceFoundData = bundle
                                        .getParcelableArrayList(DeviceServiceConstants
                                                .KEY_BLUETOOTH_DISCOVERY_FINISHED);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyBluetoothDiscoveryFinished(deviceFoundData);
                                break;
                            }

                            case DeviceServiceConstants.NOTIFY_DOWNLOAD_STATUS_CHANGED:
                                String deviceAdd = bundle.getString(DeviceServiceConstants
                                        .KEY_PBAP_CONNECTION_STATE_DEVICE_ADDRESS);
                                int downloadStatus = bundle.getInt(DeviceServiceConstants
                                        .KEY_DOWNLOAD_STATUS);
                                mCallbacks.getBroadcastItem(i).notifyDownloadStateChanged(
                                        deviceAdd, downloadStatus);
                                break;

                            case DeviceServiceConstants.NOTIFY_PHONE_BOOK_SIZE:
                                String deviceAddress = bundle.getString(DeviceServiceConstants
                                        .KEY_PBAP_CONNECTION_STATE_DEVICE_ADDRESS);
                                String path = bundle.getString(DeviceServiceConstants
                                        .KEY_PHONE_BOOK_PATH);
                                int size = bundle.getInt(DeviceServiceConstants
                                        .KEY_PHONE_BOOK_SIZE);
                                mCallbacks.getBroadcastItem(i).notifyDownloadPhoneBookSize(
                                        deviceAddress, path, size);
                                break;

                            case DeviceServiceConstants.NOTIFY_BLUETOOTH_DEVICE_CAPABILITY_CHANGED: {
                                String deviceMacAddress = bundle
                                        .getString(DeviceServiceConstants.KEY_BLUETOOTH_DEVICE_CAPABILITY_CHANGED);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyBtDeviceCapabilitiesChanged(deviceMacAddress);
                                break;

                            }
                            case DeviceServiceConstants.NOTIFY_ADD_DEVICE_BUTTON_STATE_CHANGED:
                                boolean buttonState = bundle
                                        .getBoolean(DeviceServiceConstants.KEY_ADD_DEVICE_BUTTON_STATE);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyAddDeviceButtonStateChanged(buttonState);
                                break;
                            case DeviceServiceConstants.NOTIFY_ON_APP_STOP: {
                                boolean onAppStopStatus = bundle
                                        .getBoolean(DeviceServiceConstants.KEY_ON_APP_STOP_STATUS);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyOnAppStopStatus(onAppStopStatus);
                                break;
                            }
                            case DeviceServiceConstants.NOTIFY_DEVICE_PHONE_NUMBER: {
                                String id = bundle
                                        .getString(DeviceServiceConstants.KEY_DEVICE_ID);
                                String phoneNumber = bundle
                                        .getString(DeviceServiceConstants.KEY_DEVICE_PHONE_NUMBER);
                                mCallbacks.getBroadcastItem(i)
                                        .notifyDevicePhoneNumber(id, phoneNumber);
                                break;
                            }

                            case DeviceServiceConstants.NOTIFY_PROJECTION_SCREEN_SHOWING:
                                boolean isShowing = bundle.getBoolean(DeviceServiceConstants.KEY_IS_PROJECTION_SHOWING);
                                mCallbacks.getBroadcastItem(i).notifyProjectionScreenShowing(isShowing);
                                break;

                            case DeviceServiceConstants.NOTIFY_PACKAGE_NAME_SHOWING:
                                // CR-9706 : Receives packagename from the bundle during top activity changed
                                String packageName = bundle
                                        .getString(DeviceServiceConstants.KEY_PACKAGE_NAME);
                                mCallbacks.getBroadcastItem(i).notifyPackageNameOnTopActivityChange(packageName);
                                break;

                            case DeviceServiceConstants.NOTIFY_SIRI_STATUS_CHANGE:
                                boolean siriStatus = bundle
                                        .getBoolean(DeviceServiceConstants.KEY_SIRI_STATUS);
                                mCallbacks.getBroadcastItem(i)
                                        .notifySiriStatusChange(siriStatus);
                                break;

                            case DeviceServiceConstants.NOTIFY_CL_CONNECTING_SCREEN_SHOWING:
                                boolean isClConnectingShowing = bundle.getBoolean(
                                        DeviceServiceConstants.KEY_IS_CL_CONNECTING_SHOWING);
                                mCallbacks.getBroadcastItem(i).notifyCarLifeConnectingScreenShowing(
                                        isClConnectingShowing);
                                break;

                            case DeviceServiceConstants.NOTIFY_ACTIVE_CALL_AVAILABLE:
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "NOTIFY_ACTIVE_CALL_AVAILABLE");
                                mCallbacks.getBroadcastItem(i).notifyActiveCallInProgress();
                                break;

                            case DeviceServiceConstants.NOTIFY_BOND_BONDED_STATUS:
                                String bondedDeviceId = bundle.getString(
                                        DeviceServiceConstants.KEY_BOND_BONDED_DEVICE_ID);
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "BONDED_STATUS connectedDeviceId :"
                                        + bondedDeviceId);
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .EP_BROADCAST_CALLBACKS_BONDED_DEVICE_ID, bondedDeviceId);
                                mCallbacks.getBroadcastItem(i).notifyBondBondedToHmi(bondedDeviceId);
                                break;

                            case DeviceServiceConstants.NOTIFY_HU_NAME:
                                String huName = bundle.getString(DeviceServiceConstants.KEY_HU_NAME);
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "HU_Name: "
                                        + huName);
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .EP_BROADCAST_CALLBACKS_HU_NAME, "HU_Name: " + huName);
                                mCallbacks.getBroadcastItem(i).notifyHeadUnitName(huName);
                                break;

                            case DeviceServiceConstants.NOTIFY_MENUBAR_HIGHLIGHT_PACKAGE:
                                String highlightPackageName = bundle
                                        .getString(DeviceServiceConstants.KEY_MENUBAR_HIGHLIGHT_PACKAGE_NAME);
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "EP_Menubar Package: "
                                        + highlightPackageName);
                                sLogUtility.info(DeviceManagerServiceLogIds
                                        .EP_SET_MENUBAR_HIGHLIGHT_PCKG_NAME, "package_name" + highlightPackageName);
                                mCallbacks.getBroadcastItem(i).notifyMenuBarHighlight(highlightPackageName);
                                break;

                            case DeviceServiceConstants.NOTIFY_GLOBAL_DND_UPON_PER_DEVICE:
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Global_DND_Upon_Per_Device");
                                sLogUtility.info(DeviceManagerServiceLogIds.EP_GLOBAL_DND_UPON_PER_DEVICE);
                                mCallbacks.getBroadcastItem(i).notifyGlobalDndUponPerDeviceChange();
                                break;

                            default:
                                TraceLog.log(Log.INFO,
                                        DeviceServiceConstants.TAG,
                                        BCC_CASE_NOT_HANDLED);
                                sLogUtility.warn(DeviceManagerServiceLogIds
                                                .CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_UNHANDLED,
                                        "Unhandled callBack",
                                        BCC_CASE_NOT_HANDLED);
                                break;
                        }
                    } else {
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .EP_BROADCAST_CALLBACKS_NULL);
                    }
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog(EP_EXCEPTION, remoteException);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_REMOTE_EXCEPTION,
                            EP_EXCEPTION + remoteException);
                }
            }
            mCallbacks.finishBroadcast();
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mCallbacks is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_BROADCAST_CALLBACKS_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast media callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle           : Bundle object
     */
    public synchronized void handleBroadCastMediaCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        int mediaBroadcastCount = mMediaCallbacks.beginBroadcast();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "broadCastMediaCallbacks broadcastCount = "
                        + mediaBroadcastCount + EVE_PROD_NOTIF_TYPE + notificationType);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_MEDIA_CALLBACKS_BROADCAST_COUNT,
                mediaBroadcastCount,
                "broadCastMediaCallbacks broadcastCount = " + mediaBroadcastCount);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_MEDIA_CALLBACKS_NOTIFICATION_TYPE,
                notificationType,
                "broadCastMediaCallbacks notificationType = " + notificationType);
        for (int i = 0; i < mediaBroadcastCount; i++) {
            try {
                switch (notificationType) {
                    case DeviceServiceConstants.NOTIFY_HFP_CONNECTION_STATE_CHANGED:
                        int state = bundle
                                .getInt(DeviceServiceConstants.KEY_HFP_CONNECTION_STATE_STATUS);
                        String deviceAddress = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_HFP_CONNECTION_STATE_DEVICE_ADDRESS);
                        mMediaCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(deviceAddress,
                                        DeviceConstants.PROFILE_HFP, state);
                        break;

                    case DeviceServiceConstants.NOTIFY_PBAP_CONNECTION_STATE_CHANGED:
                        int pbapState = bundle
                                .getInt(DeviceServiceConstants.KEY_PBAP_CONNECTION_STATE_STATUS);
                        String pbapDeviceAddress = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_PBAP_CONNECTION_STATE_DEVICE_ADDRESS);
                        mMediaCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(pbapDeviceAddress,
                                        DeviceConstants.PROFILE_PBAP, pbapState);
                        break;

                    case DeviceServiceConstants.NOTIFY_A2DP_CONNECTION_STATE_CHANGED:
                        int a2dpState = bundle
                                .getInt(DeviceServiceConstants
                                        .KEY_A2DP_CONNECTION_STATE_STATUS);
                        String a2dpDeviceAddress = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_A2DP_CONNECTION_STATE_DEVICE_ADDRESS);
                        mMediaCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(a2dpDeviceAddress,
                                        DeviceConstants.PROFILE_A2DP, a2dpState);
                        break;
                    case DeviceServiceConstants.NOTIFY_AVRCP_CONNECTION_STATE_CHANGED:
                        int avrcpState = bundle
                                .getInt(DeviceServiceConstants
                                        .KEY_AVRCP_CONNECTION_STATE_STATUS);
                        String avrcpDeviceAddress = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_AVRCP_CONNECTION_STATE_DEVICE_ADDRESS);
                        mMediaCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(avrcpDeviceAddress,
                                        DeviceConstants.PROFILE_AVRCP, avrcpState);
                        break;

                    case DeviceServiceConstants.NOTIFY_PROFILE_STATUS_CHANGED: {
                        String devId = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_DEVICE_ID);
                        int profileType = bundle.getInt(DeviceServiceConstants.KEY_PROFILE_TYPE);
                        int profileStatus = bundle.getInt(DeviceServiceConstants.KEY_PROFILE_STATUS);
                        mMediaCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(devId,
                                        profileType, profileStatus);
                        break;
                    }

                    default:
                        TraceLog.log(Log.INFO,
                                DeviceServiceConstants.TAG,
                                "broadCastMediaCallbacks case not handled");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_BROADCAST_MEDIA_CALLBACKS_UNHANDLED,
                                "Unhandled Media callBack",
                                "broadCastMediaCallbacks case not handled");
                        break;
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(EP_EXCEPTION, remoteException);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_BROADCAST_MEDIA_CALLBACKS_REMOTE_EXCEPTION,
                        EP_EXCEPTION + remoteException);
            }
        }
        mMediaCallbacks.finishBroadcast();
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast device connection callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    public synchronized void handleShortcutDeviceConnectionCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        int deviceConnectionBroadcastCount = mConnectionCallbacks.beginBroadcast();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "handleDeviceConnectionCallbacks broadcastCount = "
                        + deviceConnectionBroadcastCount + EVE_PROD_NOTIF_TYPE + notificationType);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_CALLBACKS_BROADCAST_DETAILS,
                new Integer[]{deviceConnectionBroadcastCount, notificationType});
        for (int i = DeviceServiceConstants.ARRAY_INDEX_ZERO; i < deviceConnectionBroadcastCount; i++) {
            try {
                switch (notificationType) {
                    case DeviceServiceConstants.NOTIFY_HFP_CONNECTION_STATE_CHANGED:
                        int state = bundle
                                .getInt(DeviceServiceConstants.KEY_HFP_CONNECTION_STATE_STATUS);
                        String deviceAddress = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_HFP_CONNECTION_STATE_DEVICE_ADDRESS);
                        mConnectionCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(deviceAddress,
                                        DeviceConstants.PROFILE_HFP, state);
                        break;

                    case DeviceServiceConstants.NOTIFY_PBAP_CONNECTION_STATE_CHANGED:
                        int pbapState = bundle
                                .getInt(DeviceServiceConstants.KEY_PBAP_CONNECTION_STATE_STATUS);
                        String pbapDeviceAddress = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_PBAP_CONNECTION_STATE_DEVICE_ADDRESS);
                        mConnectionCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(pbapDeviceAddress,
                                        DeviceConstants.PROFILE_PBAP, pbapState);
                        break;

                    case DeviceServiceConstants.NOTIFY_A2DP_CONNECTION_STATE_CHANGED:
                        int a2dpState = bundle
                                .getInt(DeviceServiceConstants
                                        .KEY_A2DP_CONNECTION_STATE_STATUS);
                        String a2dpDeviceAddress = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_A2DP_CONNECTION_STATE_DEVICE_ADDRESS);
                        mConnectionCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(a2dpDeviceAddress,
                                        DeviceConstants.PROFILE_A2DP, a2dpState);
                        break;
                    case DeviceServiceConstants.NOTIFY_AVRCP_CONNECTION_STATE_CHANGED:
                        int avrcpState = bundle
                                .getInt(DeviceServiceConstants
                                        .KEY_AVRCP_CONNECTION_STATE_STATUS);
                        String avrcpDeviceAddress = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_AVRCP_CONNECTION_STATE_DEVICE_ADDRESS);
                        mConnectionCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(avrcpDeviceAddress,
                                        DeviceConstants.PROFILE_AVRCP, avrcpState);
                        break;

                    case DeviceServiceConstants.NOTIFY_PROFILE_STATUS_CHANGED:
                        String devId = bundle
                                .getString(DeviceServiceConstants
                                        .KEY_DEVICE_ID);
                        int profileType = bundle.getInt(DeviceServiceConstants.KEY_PROFILE_TYPE);
                        int profileStatus = bundle.getInt(DeviceServiceConstants.KEY_PROFILE_STATUS);
                        mConnectionCallbacks.getBroadcastItem(i)
                                .notifyProfileStatusChanged(devId,
                                        profileType, profileStatus);
                        break;

                    default:
                        TraceLog.log(Log.INFO,
                                DeviceServiceConstants.TAG,
                                "handleDeviceConnectionCallbacks case not handled");
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_CALLBACKS_UNHANDLED,
                                "Unhandled Connection callBack");
                        break;
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(EP_EXCEPTION, remoteException);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_BROADCAST_DEVICE_CONNECTION_CALLBACKS_REMOTE_EXCEPTION,
                        EP_EXCEPTION + remoteException);
            }
        }
        mConnectionCallbacks.finishBroadcast();
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast Vehicle callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    public synchronized void handleBroadCastVehicleCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        int vehicleBroadcastCount = mVehicleCallbacks.beginBroadcast();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "broadCastVehicleCallbacks broadcastCount = "
                        + vehicleBroadcastCount + EVE_PROD_NOTIF_TYPE + notificationType);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_VEHICLE_CALLBACKS_BROADCAST_COUNT, vehicleBroadcastCount);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_VEHICLE_CALLBACKS_NOTIFICATION_TYPE, notificationType);
        for (int i = 0; i < vehicleBroadcastCount; i++) {
            try {
                switch (notificationType) {
                    case DeviceServiceConstants.NOTIFY_GLOBAL_DND_STATUS_CHANGED:
                        boolean globalDndStatus = bundle
                                .getBoolean(DeviceServiceConstants.KEY_GLOBAL_DND_STATUS);
                        mVehicleCallbacks.getBroadcastItem(i)
                                .notifyGlobalDndStatusChanged(globalDndStatus);
                        break;


                    case DeviceServiceConstants.NOTIFY_MULTI_PHONE_SUPPORT_CHANGED:
                        boolean multiPhoneSupportStatus = bundle.getBoolean(DeviceServiceConstants
                                .KEY_MULTI_PHONE_SUPPORT_STATUS);
                        mVehicleCallbacks.getBroadcastItem(i).notifyMultiPhoneSupportChanged(
                                multiPhoneSupportStatus);
                        break;

                    default:
                        TraceLog.log(Log.INFO,
                                DeviceServiceConstants.TAG,
                                BCC_CASE_NOT_HANDLED);
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_BROADCAST_VEHICLE_CALLBACKS_UNHANDLED,
                                "Unhandled Vehicle callBack",
                                "broadCastVehicleCallbacks case not handled");
                        break;
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(EP_EXCEPTION, remoteException);
                sLogUtility.warn(DeviceManagerServiceLogIds
                                .CONNECTION_POLICY_MANAGER_BROADCAST_VEHICLE_CALLBACKS_REMOTE_EXCEPTION,
                        remoteException.toString());
            }
        }
        mVehicleCallbacks.finishBroadcast();
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast Tbm device manager callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : represent the Bundle object
     */
    public synchronized void handleBroadCastTbmCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        int tbmBroadcastCount = mTbmCallbacks.beginBroadcast();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "broadCastTbmCallbacks broadcastCount = "
                        + tbmBroadcastCount + EVE_PROD_NOTIF_TYPE + notificationType);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_TBM_CALLBACKS_NOTIFICATION_TYPE,
                new Integer[]{tbmBroadcastCount, notificationType});
        for (int i = DeviceServiceConstants.ARRAY_INDEX_ZERO; i < tbmBroadcastCount; i++) {
            try {
                if (notificationType == DeviceServiceConstants.NOTIFY_TBM_DEVICE_MANAGER_CALL_STATUS_CHANGED) {
                    int eCallStatus = bundle
                            .getInt(DeviceServiceConstants.KEY_E_CALL_DATA);
                    mTbmCallbacks.getBroadcastItem(i)
                            .notifyTbmCallStateChanged(eCallStatus);
                } else {
                    TraceLog.log(Log.INFO,
                            DeviceServiceConstants.TAG,
                            BCC_CASE_NOT_HANDLED);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                            .CONNECTION_POLICY_MANAGER_BROADCAST_TBM_CALLBACKS_UNHANDLED);
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(EP_EXCEPTION, remoteException);
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_TBM_CALLBACKS_REMOTE_EXCEPTION,
                        remoteException.toString());
            }
        }
        mTbmCallbacks.finishBroadcast();
        TraceLog.exitLog();
    }

    /**
     * @brief Registers callbacks from HMI.
     *        Using this object, the service can send notifications to HMI.
     * @param callback : callback object to send notification to HMI.
     * @exception RemoteException : to catch remote exception.
     */
    public void registerCallbacks(IDeviceManagerCallbacks callback) throws RemoteException {
        TraceLog.entryLog();
        mCallbacks.register(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregisters callbacks.
     * @param callback : callback object to send notification to HMI.
     */
    public void unregisterCallbacks(IDeviceManagerCallbacks callback) {
        TraceLog.entryLog();
        mCallbacks.unregister(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief register media callback method to HMI
     * @param mediaCallback :  callback object to send notification to HMI.
     */
    public void registerMediaCallbacks(IDeviceManagerMediaCallbacks mediaCallback) {
        TraceLog.entryLog();
        mMediaCallbacks.register(mediaCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregister media callback method to HMI
     * @param mediaCallback :  callback object to send notification to HMI.
     */
    public void unregisterMediaCallbacks(IDeviceManagerMediaCallbacks mediaCallback) {
        TraceLog.entryLog();
        mMediaCallbacks.unregister(mediaCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief register vehicle callback method to HMI
     * @param vehicleCallback : callback object to send notification to HMI.
     */
    public void registerVehicleCallbacks(IDeviceManagerVehicleCallbacks vehicleCallback) {
        TraceLog.entryLog();
        mVehicleCallbacks.register(vehicleCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregister vehicle callback method to HMI
     * @param vehicleCallback : callback object to send notification to HMI.
     */
    public void unregisterVehicleCallbacks(IDeviceManagerVehicleCallbacks vehicleCallback) {
        TraceLog.entryLog();
        mVehicleCallbacks.unregister(vehicleCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register device connection callback method to HMI
     * @param connectionCallback : instance of IDeviceManagerConnectionCallbacks
     * @throws RemoteException : throws RemoteException
     */
    public void registerDeviceConnectionCallbacks(IDeviceManagerConnectionCallbacks connectionCallback)
            throws RemoteException {
        TraceLog.entryLog();
        mConnectionCallbacks.register(connectionCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregister device connection callback method to HMI
     * @param connectionCallback : instance of IDeviceManagerConnectionCallbacks
     * @throws RemoteException : throws RemoteException
     */
    public void unregisterDeviceConnectionCallbacks(IDeviceManagerConnectionCallbacks connectionCallback)
            throws RemoteException {
        TraceLog.entryLog();
        mConnectionCallbacks.unregister(connectionCallback);
        TraceLog.exitLog();
    }


    /**
     * @brief Register callback method from Media Service.
     * @param callback : Instance of IProjectionDeviceManagerCallbacks.
     * @throws RemoteException : throws RemoteException
     */
    public void registerProjectionCallbacks(IProjectionDeviceManagerCallbacks callback) throws
            RemoteException {
        TraceLog.entryLog();
        mProjectionCallbacks.register(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregister callback method from Media Service.
     * @param callback : Instance of IProjectionDeviceManagerCallbacks.
     * @throws RemoteException : throws RemoteException
     */
    public void unregisterProjectionCallbacks(IProjectionDeviceManagerCallbacks callback) throws
            RemoteException {
        TraceLog.exitLog();
        mProjectionCallbacks.unregister(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief register tbm callback method to HMI
     * @param tbmCallback : callback object to send notification to HMI.
     */
    public void registerTbmDeviceManagerCallbacks(ITbmDeviceManagerCallBacks tbmCallback) throws RemoteException {
        mTbmCallbacks.register(tbmCallback);
    }

    /**
     * @brief unregister tbm callback method to HMI
     * @param tbmCallback : callback object to send notification to HMI.
     */
    public void unregisterTbmDeviceManagerCallbacks(ITbmDeviceManagerCallBacks tbmCallback) throws RemoteException {
        mTbmCallbacks.unregister(tbmCallback);
    }

    /**
     * @brief Method used to notify when the projection screen showing.
     * @param isShowing : true if projection screen is in foreground
     */
    public void notifyProjectionScreenShowing(boolean isShowing) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceServiceConstants.KEY_IS_PROJECTION_SHOWING, isShowing);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_PROJECTION_SCREEN_SHOWING, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify when the carlife connecting screen showing.
     * @param isShowing : true if carlife connecting screen is in foreground
     */
    public void notifyCarLifeConnectingScreenShowing(boolean isShowing) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putBoolean(DeviceServiceConstants.KEY_IS_CL_CONNECTING_SHOWING, isShowing);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_CL_CONNECTING_SCREEN_SHOWING, bundle);
        sLogUtility.info(DeviceManagerServiceLogIds
                .EP_CL_CONNECTING_SHOWING, "isShowing " + isShowing);
    }

    /**
     * @brief Method used to send package name when top activity changed.
     * @param packageName : package name
     */
    public void notifyPackageNameOnTopActivityChange(String packageName) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.KEY_PACKAGE_NAME, packageName);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_PACKAGE_NAME_SHOWING, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify active phone changed
     * @param activePhone : active phone.
     */
    public void notifyActivePhoneChanged(String activePhone) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.KEY_DEVICE_ID, activePhone);
        notifyBroadCastCallbacks(DeviceServiceConstants.NOTIFY_ACTIVE_PHONE_CHANGED, bundle);
        notifyActivePhoneChangeToAlexa(activePhone);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify active phone changed to AlexaAdapter
     * @param activePhone : active phone.
     */
    protected void notifyActivePhoneChangeToAlexa(String activePhone) {
        TraceLog.entryLog();
        if (mContext != null) {
            sLogUtility.info(DeviceManagerServiceLogIds
                    .EP_NOTIFY_ALEXA_ON_ACTIVE_PHONE_CHANGE, activePhone);
            Intent intent = createExplicitIntentForAlexa();
            intent.setPackage(ALEXA_ADAPTER_PACKAGE_NAME);
            intent.putExtra(INTENT_EXTRA_KEY_ALEXA, activePhone);
            mContext.sendBroadcast(intent, DeviceServiceConstants
                    .BROADCAST_PERMISSION_ALEXA_ADAPTER);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .EP_NOTIFY_ALEXA_ON_ACTIVE_PHONE_CHANGE_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify HU Name to HMI
     * @param huName : represents the HU Name
     */
    public void notifyHeadUnitName(String huName) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.EP_HU_NAME, "HU_Name: " + huName);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "EP_HU_Name: " + huName);
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.KEY_HU_NAME, huName);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_HU_NAME, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show device unavailable popup.
     */
    public void notifyDeviceUnAvailablePopup() {
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SHOW_DEVICE_UNAVAILABLE_POPUP);
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.DEVICE_UNAVAILABLE);
        intent.putExtra(DeviceConstants.BUNDLE_PROFILE_TYPE, DeviceConstants.PROFILE_HFP);
        mContext.sendBroadcast(intent, DeviceServiceConstants
                .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
    }

    /**
     * @brief Method used to notify Ecall status changes
     * @param eCallStatus : represents the E Call status
     */
    public void notifyTbmCallStatusChanged(int eCallStatus) {
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceServiceConstants.KEY_E_CALL_DATA, eCallStatus);
        broadCastTbmCallbacks(DeviceServiceConstants.NOTIFY_TBM_DEVICE_MANAGER_CALL_STATUS_CHANGED,
                bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast Tbm device manager callbacks to consumers.
     * @param notificationType : Type of the notification to be broadcast
     * @param bundle : Bundle object
     */
    private void broadCastTbmCallbacks(int notificationType, Bundle bundle) {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setCallbackDatas(notificationType, bundle);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.TBM_DEVICE_MANAGER_KEY_DATA,
                deviceManagerData);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.TBM_DEVICE_MANAGER_CALLBACK,
                        hashMap));
    }

    /**
     * @brief Method used to send broadcast to HMI when call status changed in carlife device.
     */
    public void sendBroadcastToHmi() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.BROADCAST_SEND_TO_HMI);
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.SHOW_CALL_SCREEN);
        mContext.sendBroadcast(intent, DeviceServiceConstants
                .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief This function broadcast HMI to show the Function not available popup .
     * @param callType : Type of the call.
     * @param sosStatus : Proxi value of Ecall
     */
    public void notifyTbmFunctionNotAvailablePopup(int callType, int sosStatus) {
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SHOW_FUNCTION_NOT_AVAILABLE, callType);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_SHOW_FUNCTION_NOT_AVAILABLE, sosStatus);
        if (mContext != null) {
            // CACAQ-12047 : Help call popup; Proxi applicable only for ecall
            if (callType == DeviceConstants.EPhoneCallType.E_CALL) {
                Intent intent = createExplicitIntent();
                intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.FUNCTION_NOT_AVAILABLE);
                intent.putExtra(DeviceConstants.BUNDLE_POPUP_MESSAGE, callType);
                intent.putExtra(DeviceConstants.BUNDLE_POPUP_MESSAGE_PROXY, sosStatus);
                mContext.sendBroadcast(intent, DeviceServiceConstants
                        .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
            } else if (callType == DeviceConstants.EPhoneCallType.ASSIST_CALL
                    || callType == DeviceConstants.EPhoneCallType.IVA_CALL) {
                Intent intent = createExplicitIntent();
                intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.FUNCTION_NOT_AVAILABLE);
                intent.putExtra(DeviceConstants.BUNDLE_POPUP_MESSAGE, DeviceConstants.EPhoneCallType.ASSIST_CALL);
                mContext.sendBroadcast(intent, DeviceServiceConstants
                        .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
            } else {
                //Do Nothing
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "NO CALL TYPE");
            }
        }

    }

    /**
     * @brief Method used to send the carlife request projection status to PhoneHMI
     */
    public void notifyCarLifeRequestStatusToHmi() {
        sLogUtility.info(DeviceManagerServiceLogIds.EP_CARLIFE_REQ_PROJECTION_STATUS_TO_HMI);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "notifyCarLifeRequestStatusToHmi "
                + "triggered");
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.CLOSE_CARLIFE_ACTIVITY);
        mContext.sendBroadcast(intent, DeviceServiceConstants
                .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
    }

    /**
     * @brief Method used to notify HMI when connecting status for a profile is received.
     * @param profile : profile type.
     * @param deviceId : device id.
     */
    public void checkAndSendConnectingBroadcastToHmi(int profile, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "sendConnectingBroadcastToHmi "
                + "triggered");
        sLogUtility.info(DeviceManagerServiceLogIds.EP_SND_CNCTG_STATUS_TO_HMI_TRGRD);
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.BUNDLE_PROFILE_TYPE, profile);
        intent.putExtra(DeviceConstants.BUNDLE_DEVICE_ID, deviceId);
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.PROFILE_CONNECTING_STATUS);
        mContext.sendBroadcast(intent, DeviceServiceConstants
                .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify Active call status changes
     */
    public void notifyActiveCallInProgress() {
        TraceLog.entryLog();
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_ACTIVE_CALL_AVAILABLE, null);
        sLogUtility.info(DeviceManagerServiceLogIds.DMS_EVEVNT_PRODUCER_NOTIFY_ACTIVE_CALL_IN_PROGRESS);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify currently loaded package name
     * @param topActivity : package name
     */
    public void broadcastPackageNameToHmi(String topActivity) {
        TraceLog.entryLog();
        Intent intent = createExplicitIntent();
        intent.putExtra(DeviceConstants.TOP_ACTIVITY_NAME,
                topActivity);
        intent.putExtra(DeviceConstants.BUNDLE_POPUP_TYPE,
                DeviceConstants.PopupType.TOP_ACTIVITY);
        mContext.sendBroadcast(intent, DeviceServiceConstants
                .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "send broadcastPackageNameToHmi");
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set highlight to Menubar icon and launch DM
     * @param packageName : indicates the package name
     */
    public void notifyMenuBarHighlight(String packageName) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(DeviceServiceConstants.KEY_MENUBAR_HIGHLIGHT_PACKAGE_NAME, packageName);
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_MENUBAR_HIGHLIGHT_PACKAGE, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to broadcast Menubar highlight package name and launch DM
     * @param packageName : indicates the package name
     */
    public void broadCastMenuBarHighlight(String packageName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "EP_notifyFakeHighlightToHmi: " + packageName);
        if (mContext != null) {
            Intent menuBarHighlightIntent = createExplicitIntent();
            menuBarHighlightIntent.putExtra(DeviceConstants.EXTRA_MENUBAR_HIGHLIGHT_PACKAGE, packageName);
            mContext.sendBroadcast(menuBarHighlightIntent, DeviceServiceConstants
                    .BROADCAST_PERMISSION_DEVICE_MANAGER_SERVICE);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mContext is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.EP_BROADCAST_MBH_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set Global DND status upon per device dnd changes
     */
    public void updateGlobalDndUponPerDevice() {
        TraceLog.entryLog();
        broadCastCallbacks(DeviceServiceConstants.NOTIFY_GLOBAL_DND_UPON_PER_DEVICE, null);
        TraceLog.exitLog();
    }
}
