/**
 * @file        DeviceServiceEventListener.java
 * @brief       This file contains the device service event listener implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;

/**
 * @brief Implementation for DeviceServiceEventHandler class.DeviceServiceEventHandler contains
 *          the implementations for listening the events from Service.
 */
public class DeviceServiceEventListener extends IDeviceManagerCallbacks.Stub {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Constant value for storing TraceLog message
     */
    private static final String DEVICE_DATA_NULL = "Device data is null";

    /**
     * Variable to store object of DeviceServiceEventHandler
     */
    private final DeviceServiceEventHandler mDeviceServiceEventHandler;

    /**
     * @brief DeviceServiceEventListener constructor
     * @param deviceServiceEventHandler : object of DeviceServiceEventHandler
     */
    DeviceServiceEventListener(DeviceServiceEventHandler deviceServiceEventHandler) {
        mDeviceServiceEventHandler = deviceServiceEventHandler;
    }

    /**
     * @brief Overridden function called when bluetooth connectivity status is changed
     * @param profile : bluetooth connectivity profile.
     * @param status : bluetooth connectivity status.
     */
    @Override
    public void bluetoothConnectivityStatus(int profile, int status) {
        // Need to implement
    }

    /**
     * @brief Overridden function called when device paired status is changed
     * @param status : pairing status.
     * @param deviceData : device data details
     */
    @Override
    public void pairingStatus(int status, DeviceData deviceData) {
        TraceLog.entryLog();
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setPairingDetails(status, deviceData);
        hashMap.put(PhoneHmiConstants.KEY_PAIRING_DATA, phoneData);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_PAIRING_STATUS, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when call audio state is changed
     * @param deviceId : Contains the connected device Id
     * @param state : Contains the audio state
     */
    @Override
    public void notifyAudioStateChanged(String deviceId, int state) {
        TraceLog.entryLog();
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setCallAudioTransferDetails(deviceId, state);
        hashMap.put(PhoneHmiConstants.KEY_CALL_TRANSFER_DATA, phoneData);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_CALL_TRANSFER_STATUS, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when details of connected device is changed
     * @param deviceDetails : Connected device details
     */
    @Override
    public void notifyDeviceDetailsChange(DeviceData deviceDetails) {
        TraceLog.entryLog();
        if (deviceDetails != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData in notifyDeviceDetailsChange: "
                    + deviceDetails.deviceDetailsToString());
            sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_DEVICE_DETAILS_CHANGE,
                    deviceDetails.deviceDetailsToString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_DEVICE_DETAILS_CHANGE,
                    "OwnPhoneNumber: " + deviceDetails.deviceDataValues(), Log.INFO);
            HashMap<String, DeviceData> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_DEVICE_DETAILS, deviceDetails);
            mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_DEVICE_DETAILS_CHANGE, hashMap));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method is invoked when paired device list is changed,
     */
    @Override
    public void notifyPairedDeviceListChanged() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyPairedDeviceListChanged "
                + "PhoneHMI");
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_PAIRD_LIST_CHNGD);
        HashMap<String, Boolean> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_PAIRED_DEVICE_LIST_CHANGED, false);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(PhoneHmiConstants
                .TYPE_PAIRED_DEVICE_LIST_CHANGED, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying Active Phone change.
     * @param deviceId : Device Address.
     */
    @Override
    public void notifyActivePhoneChanged(String deviceId) throws RemoteException {
        TraceLog.entryLog();
        if (deviceId != null) {
            sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LISTENER_ACTIVE_PHONE,  deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId: " + deviceId);
            HashMap<String, String> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, deviceId);
            mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_ACTIVE_PHONE_CHANGED, hashMap));
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Device Id is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when favorite device list is changed
     * @param favoriteDeviceList : Contains the favorite devices list
     */
    @Override
    public void notifyFavoriteDeviceListChanged(List<String> favoriteDeviceList) {
        TraceLog.entryLog();
        HashMap<String, List<String>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_FAVORITE_DEVICE_LIST, favoriteDeviceList);
        mDeviceServiceEventHandler.sendMessage(
                mDeviceServiceEventHandler.obtainMessage(
                        PhoneHmiConstants.TYPE_FAVORITE_DEVICE_LIST_CHANGED, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when sorted device list is changed
     * @param sortedDeviceList : Contains the sorted devices list
     */
    @Override
    public void notifySortedDeviceListChanged(List<String> sortedDeviceList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifySortedDeviceListChanged "
                + "list :: " + sortedDeviceList);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_SORTED_LIST_CHNGD);
        HashMap<String, List<String>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_SORTED_DEVICE_LIST, sortedDeviceList);
        mDeviceServiceEventHandler.sendMessage(
                mDeviceServiceEventHandler.obtainMessage(
                        PhoneHmiConstants.TYPE_SORTED_DEVICE_LIST_CHANGED, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when SSP pair request is triggered
     * @param pairCode : SSP pair-code from service.
     * @param deviceData : device data details
     */
    public void pairRequest(int pairCode, DeviceData deviceData) {
        TraceLog.entryLog();
        HashMap<String, PhoneData> hashMap = new HashMap<>();
        PhoneData phoneData = new PhoneData();
        phoneData.setPairingRequestDetails(pairCode, deviceData);
        hashMap.put(PhoneHmiConstants.KEY_CODE, phoneData);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_PAIRING_SSP_CODE, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method received when device data status is changed.
     * @param deviceData : Instance of DeviceData.
     */

    public void notifyDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData in notifyDeviceDataStatusChanged: "
                    + deviceData.toString());
            sLogUtility.info(PhoneHmiLogIds.DSEL_DEVICE_DATA_STATUS_CHANGED_DEV_DATA,
                    deviceData.toString());
            HashMap<String, DeviceData> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, deviceData);
            mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE, hashMap));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when supported profile is changed.
     * @param deviceData : Contains the device information
     */
    @Override
    public void notifySupportedProfilesChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData in notifySupportedProfilesChanged: "
                    + deviceData.toString());
            HashMap<String, DeviceData> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, deviceData);
            mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_SUPPORTED_PROFILES_LIST_CHANGED, hashMap));
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be notified if a device is deleted from the service.
     * @param deviceId : The deleted device id.
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device
     * @throws RemoteException : represents Remote Exception.
     */
    @Override
    public void notifyDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData)
            throws RemoteException {
        TraceLog.entryLog();
        if (deviceId != null) {
            if (deviceData != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deleted device "
                        + deviceId + "deviceData :" + deviceData.toString());
                sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_DEVICE_DELETION,
                        deviceData.toString());
                HashMap<String, PhoneData> hashMap = new HashMap<>();
                PhoneData phoneData = new PhoneData();
                phoneData.setDeletedDeviceDetails(deviceId, isLeastUsedDevice, deviceData);
                hashMap.put(PhoneHmiConstants.KEY_DELETED_DEVICE_DETAILS, phoneData);
                mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                        PhoneHmiConstants.TYPE_DELETE_DEVICE, hashMap));
            } else {

                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "devicedata is null");
            }

        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "device id is null");
        }
        TraceLog.exitLog();
    }

    /*
     * @brief Method will trigger when new nearby device is found
     * @param foundDeviceList : DeviceData list with all nearby devices
     */
    @Override
    public void notifyBluetoothDeviceFound(List<DeviceData> foundDeviceList) throws RemoteException {
        TraceLog.entryLog();
        HashMap<String, List<DeviceData>> foundDeviceHashMap = new HashMap<>();
        foundDeviceHashMap.put(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST, foundDeviceList);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_FOUND_BLUETOOTH_DEVICE_SEARCH, foundDeviceHashMap));
        for (DeviceData deviceData : foundDeviceList) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "notifyBluetoothDeviceFound: DeviceName: " + deviceData.getDeviceName()
                            + " -  Device Id :" + deviceData.getDeviceId());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will trigger when nearby device discovery finished
     * @param foundDeviceList : DeviceData list with all nearby devices
     */
    @Override
    public void notifyBluetoothDiscoveryFinished(List<DeviceData> foundDeviceList) throws RemoteException {
        TraceLog.entryLog();
        HashMap<String, List<DeviceData>> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_FOUND_DEVICE_LIST, foundDeviceList);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_FINISHED_BLUETOOTH_DEVICE_SEARCH, hashMap));
        for (DeviceData deviceData : foundDeviceList) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "notifyBluetoothDiscoveryFinished: DeviceName: " + deviceData.getDeviceName()
                            + " -  Device Id :" + deviceData.getDeviceId());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        TraceLog.entryLog();
        if (downloadState == DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_END
                || downloadState == DeviceConstants.PbapDownloadState.PH_BOOK_DOWNLOAD_START) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " deviceId_" + deviceId);
            HashMap<String, PhoneData> hashMap = new HashMap<>();
            PhoneData phoneData = new PhoneData();
            phoneData.setDownloadState(deviceId, downloadState);
            hashMap.put(PhoneHmiConstants.KEY_DOWNLOAD_STATE, phoneData);
            mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_DOWNLOAD_STATE, hashMap));
        }
    }

    /**
     * @breif Method used to notify the device contact size based on the path
     * @param deviceId : Device Address as String
     * @param path : PB contact path
     * @param size : PB contact size based on the path
     * @throws RemoteException : Remote Exception.
     */
    @Override
    public void notifyDownloadPhoneBookSize(String deviceId, String path, int size)
            throws RemoteException {
      //Do nothing
    }

    /**
     * @breif Method used to notify bluetooth device capabilities changed
     * @param deviceId : Device Address as String
     * @throws RemoteException : Remote Exception.
     */
    @Override
    public void notifyBtDeviceCapabilitiesChanged(String deviceId) throws RemoteException {
        TraceLog.entryLog();
        if (deviceId != null && !deviceId.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId : " + deviceId);
            HashMap<String, String> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_DEVICE_ID, deviceId);
            mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_BT_DEVICE_CAPABILITY_CHANGED, hashMap));
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "deviceId is null or empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify "Add Device" button state to HMI
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     */
    @Override
    public void notifyAddDeviceButtonStateChanged(boolean enableStatus) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "AddDevice button state : " + enableStatus);
        HashMap<String, Boolean> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_ADD_DEVICE_BUTTON_STATE, enableStatus);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_ADD_DEVICE_BUTTON_STATE_CHANGED, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify application stop status to HMI
     * @param stopStatus : Represents the application stop status.
     * @throws RemoteException : RemoteException
     */
    @Override
    public void notifyOnAppStopStatus(boolean stopStatus) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyOnAppStopStatus" + stopStatus);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LISTENER_ON_APP_STOP_STATUS, stopStatus);
        HashMap<String, Boolean> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_ON_APP_STOP_STATUS, stopStatus);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_ON_APP_STOP_STATUS, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify Device phone number
     * @param deviceId : Id of the device.
     * @param phoneNumber : phone number.
     */
    @Override
    public void notifyDevicePhoneNumber(String deviceId, String phoneNumber) throws RemoteException {
        //Do Nothing
    }

    /**
     * @brief Function to notify siri status
     * @param siriStatus : status of siri
     */
    @Override
    public void notifySiriStatusChange(boolean siriStatus) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifySiriStatusChange" + siriStatus);
        HashMap<String, Boolean> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEYSIRI2, siriStatus);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_SIRI_STATUS, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify when the carlife connecting screen showing.
     * @param isShowing : true if carlife connecting screen is in foreground
     */
    @Override
    public void notifyCarLifeConnectingScreenShowing(boolean isShowing) throws RemoteException {
        TraceLog.entryLog();
        HashMap<String, Boolean> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_IS_CL_CONNECTING_SHOWING, isShowing);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_CL_CONNECTING_SHOWING, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used send package name to HMI when top activity is changed
     * @param packageName : package name
     * @throws RemoteException : Exception
     */
    @Override
    public void notifyPackageNameOnTopActivityChange(String packageName) throws RemoteException {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LISTENER_SEND_PACKAGE_NAME, packageName);
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_TOP_ACTIVITY_PACKAGE_NAME, packageName);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_TOP_ACTIVITY_PACKAGE_NAME, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether the Active call is in progress
     */
    @Override
    public void notifyActiveCallInProgress() throws RemoteException {
        //Do nothing
    }

    /**
     * @brief Method used to notify bond state changed as Bond bonded
     * @param deviceId : Device Id of bond bonded device
     * @throws RemoteException : Exception
     */
    @Override
    public void notifyBondBondedToHmi(String deviceId) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Bonded_Dev_Id" + deviceId);
        sLogUtility.info(PhoneHmiLogIds.DSEL_BONDED_DEVICE_ID, deviceId);
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_BOND_BONDED_DEV_ID, deviceId);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_BOND_BONDED_STATUS, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify HeadUnit Name
     * @param huName : represents the HeadUnit Name
     * @throws RemoteException : Exception
     */
    @Override
    public void notifyHeadUnitName(String huName) throws RemoteException {
        TraceLog.entryLog();
        if (huName != null && !huName.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DSEL_HU_Name" + huName);
            sLogUtility.info(PhoneHmiLogIds.DSEL_HU_NAME, huName);
            HashMap<String, String> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_HU_NAME, huName);
            mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_HU_NAME, hashMap));
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "HuName is null or empty");
            sLogUtility.warn(PhoneHmiLogIds.DSEL_HU_NAME_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set highlight to Menubar icon and launch DM
     * @param packageName : indicates the package name
     * @throws RemoteException : Exception
     */
    @Override
    public void notifyMenuBarHighlight(String packageName) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DSEL_PackageName: " + packageName);
        sLogUtility.info(PhoneHmiLogIds.DSEL_NOTIFY_MENUBAR_PCKG_NAME,
                "DSEL_PackageName" + packageName);
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_MENUBAR_HIGHLIGHT_PACKAGE_NAME, packageName);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_MENUBAR_HIGHLIGHT_PACKAGE, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set Global DND status upon per device dnd changes
     * @throws RemoteException : Exception
     */
    @Override
    public void notifyGlobalDndUponPerDeviceChange() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DSEL_GlobalDndUponPerDeviceChange");
        sLogUtility.info(PhoneHmiLogIds.DSEL_NOTIFY_GLOBAL_DND_ON_PER_DEVICE);
        HashMap<String, String> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_GLOBAL_DND_ON_PER_DEVICE_CHANGE, "Global_Dnd_Upon_Per_Device_Change");
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(PhoneHmiConstants
                .TYPE_GLOBAL_DND_UPON_PER_DEVICE, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used notify HMI when projection screen showing
     * @param isShowing : true if projection screen is in foreground
     * @throws RemoteException : Exception
     */
    @Override
    public void notifyProjectionScreenShowing(boolean isShowing) throws RemoteException {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_EVENT_LISTENER_NOTIFY_PROJ_SHOWING, isShowing);
        HashMap<String, Boolean> hashMap = new HashMap<>();
        hashMap.put(PhoneHmiConstants.KEY_IS_PROJECTION_SHOWING, isShowing);
        mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                PhoneHmiConstants.TYPE_PROJECTION_SCREEN_SHOWING, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when USB device is inserted
     * @param deviceData : Contains the device information
     */
    @Override
    public void notifyUsbDeviceAttached(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData in notifyUsbDeviceAttached: "
                    + deviceData.toString());
            HashMap<String, DeviceData> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, deviceData);
            mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_PROJECTION_USB_ATTACHED, hashMap));
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when USB device is removed
     * @param deviceData : Contains the device information
     */
    @Override
    public void notifyUsbDeviceDetached(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceData in notifyUsbDeviceDetached: "
                    + deviceData.toString());
            HashMap<String, DeviceData> hashMap = new HashMap<>();
            hashMap.put(PhoneHmiConstants.KEY_DEVICE_DATA, deviceData);
            mDeviceServiceEventHandler.sendMessage(mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_PROJECTION_USB_DETACHED, hashMap));
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, DEVICE_DATA_NULL);
        }
        TraceLog.exitLog();
    }
}
