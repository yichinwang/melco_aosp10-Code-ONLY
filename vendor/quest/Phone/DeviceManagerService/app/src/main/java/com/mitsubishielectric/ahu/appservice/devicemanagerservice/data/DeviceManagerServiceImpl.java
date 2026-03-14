/**
 * @file        DeviceManagerServiceImpl.java
 * @brief       This file handles Bluetooth connection and pairing.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */


package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.SdpDipRecord;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Binder;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IAvrcpController;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerConnectionCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerVehicleCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IProjectionDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IStartOobPairingCallback;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.ITbmDeviceManagerCallBacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class DeviceManagerServiceImpl extends IDeviceManagerService.Stub {


    /**
     * Constant for repeating literal 'data is null'.
     */
    private static final String DMS_DATA_IS_NULL =  "data is null";

    /**
     * Constant String for RemoteException.
     */
    private static final String LOG_CLASS_CAST_EXCEPTION = "ClassCast Exception has occurred";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Variable to store exception text
     */
    private static final String EXCEPTION_TEXT = "Permission required ACCESS_MELCO_DEVICEMANAGER_SERVICE";

    /**
     * This object interacts with HMI.
     */
    private ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Event Producer Instance
     */
    private EventProducer mEventProducer = null;

    /**
     * Saves the Context.
     */
    private Context mContext = null;

    /**
     * Instance of DeviceManagerAsyncCallImpl
     */
    private DeviceManagerAsyncCallImpl mDeviceManagerAsyncCallImpl;

    /**
     * Variable to store exception Message.
     */
    private String mExceptionMessage;

    /**
     * @brief Receives the broadcast requests for pairing actions.
     */
    private final BroadcastReceiver mBtReceiver = new BroadcastReceiver() {

        /**
         * @param context The Context in which the receiver is running.
         * @param intent  The Intent being received.
         * @brief Method receives bootUp event and starts phone service.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANANGER_ON_RECIEVE_ENTRY);
            if (context != null && intent != null) {
                mDeviceManagerAsyncCallImpl.handleBtReceiverActions(intent);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "context or intent is null");
                sLogUtility.warn(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANANGER_ON_RECIEVE_INTENT_OR_CONTEXT_NULL);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor performs initialisation and registers intent filter.
     * @param context : Service context.
     */
    public DeviceManagerServiceImpl(Context context) {
        TraceLog.entryLog();
        mContext = context;
        DeviceManagerCallBackEventHandler deviceManagerCallBackEventHandler = new
                DeviceManagerCallBackEventHandler(this);
        mEventProducer = new EventProducer(mContext, deviceManagerCallBackEventHandler);
        mConnectionPolicyManager = new ConnectionPolicyManager(context, mEventProducer);
        mDeviceManagerAsyncCallImpl = new DeviceManagerAsyncCallImpl(deviceManagerCallBackEventHandler,
                mConnectionPolicyManager);
        registerIntentFilters();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize ConnectionManager.
     */
    public void initializeOnExtServiceConnection() {
        mConnectionPolicyManager.initializeOnExtServiceConnection(this);
    }

    /**
     * @brief Registers pairing intent filters.
     */
    private void registerIntentFilters() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(BluetoothDevice.ACTION_PAIRING_REQUEST);
        filter.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        filter.addAction(BluetoothDevice.ACTION_UUID);
        filter.addAction(BluetoothDevice.ACTION_FOUND);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED);
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        filter.addAction(DeviceServiceConstants.ACTION_SDP);
        /* CACDF-7494 Increment counter for when any BT Profile is disconnected.
           CACAQ-2933 Handle ACTION_ACL_DISCONNECTED Bluetooth Disconnections",
                    instead of BT Profile (HFP, PBAP, MAP, A2DP).*/
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
        filter.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
        mContext.registerReceiver(mBtReceiver, filter);
    }

    /**
     * @brief Intent filters are unregistered when not needed.
     */
    public void onDestroy() {
        mContext.unregisterReceiver(mBtReceiver);
        mConnectionPolicyManager.onDestroy();
    }

    /**
     * @brief Method to check and clear mIgnitionStatus variable
     * @param ignitionStatus : Current ignition Status
     */
    public void setIgnitionStatus(boolean ignitionStatus) {
        mConnectionPolicyManager.setIgnitionStatus(ignitionStatus);
    }

    /**
     * @brief Method used to onApp events.
     * @param ignitionStatus : Status of ignition.
     */
    public void handleOnAppEvents(boolean ignitionStatus) {
        mConnectionPolicyManager.handleOnAppEvents(ignitionStatus);
    }

    /**
     *@brief Method used to insert the Disconnection count into the table
     *       CACDF-7494 function called from onAppStart
     */
    public void insertDisconnectionsCountTable() {
        mConnectionPolicyManager.insertDisconnectionsCountTable();
    }

    /**
     * @brief Method to reset Diag Disconnection counter value
     */
    public void resetDisconnectionCount() {
        mConnectionPolicyManager.resetDisconnectionCount();
    }

    /**
     * @brief Method to clear DB resource.
     */
    public void releaseResources() {
        mConnectionPolicyManager.releaseResources();
    }

    /**
     * @brief Registers callbacks from HMI.
     *        Using this object, the service can send notifications to HMI.
     * @param callback : callback object to send notification to HMI.
     * @exception RemoteException : to catch remote exception.
     */
    @Override
    public void registerCallbacks(IDeviceManagerCallbacks callback) throws RemoteException {
        TraceLog.entryLog();
        enforcePersonalInfoPermission("DMSImpl registerCallbacks");
        mEventProducer.registerCallbacks(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for protecting personal information
     * @param methodName : Contains method name
     */
    private void enforcePersonalInfoPermission(String methodName) {
        TraceLog.entryLog();
        if (mContext != null) {
            try {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " Called from : " + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                                + "; caller PID: "
                                + Binder.getCallingPid());
                sLogUtility.warn(DeviceManagerServiceLogIds.PSU_CALL_INFO, " Called from : "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
                mContext.enforceCallingOrSelfPermission(DeviceServiceConstants.ACCESS_MELCO_DEVICEMANAGER_SERVICE,
                        EXCEPTION_TEXT + methodName);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " methodName after : " + methodName);
            } catch (SecurityException e) {
                TraceLog.exceptionLog("ACCESS_PHONE_APP PI permission denied", e);
                sLogUtility.warn(DeviceManagerServiceLogIds.DMSI_ENFORCE_PERMISSION_EXCEPTION,
                        e.getMessage());
                throw e;
            }
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.EP_ENFORCE_PERSONAL_INFO_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief unregisters callbacks.
     * @param callback : callback object to send notification to HMI.
     */
    @Override
    public void unregisterCallbacks(IDeviceManagerCallbacks callback) {
        TraceLog.entryLog();
        mEventProducer.unregisterCallbacks(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief register media callback method to HMI
     * @param mediaCallback :  callback object to send notification to HMI.
     */
    @Override
    public void registerMediaCallbacks(IDeviceManagerMediaCallbacks mediaCallback) {
        TraceLog.entryLog();
        mEventProducer.registerMediaCallbacks(mediaCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregister media callback method to HMI
     * @param mediaCallback :  callback object to send notification to HMI.
     */
    @Override
    public void unregisterMediaCallbacks(IDeviceManagerMediaCallbacks mediaCallback) {
        TraceLog.entryLog();
        mEventProducer.unregisterMediaCallbacks(mediaCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief register vehicle callback method to HMI
     * @param vehicleCallback : callback object to send notification to HMI.
     */
    @Override
    public void registerVehicleCallbacks(IDeviceManagerVehicleCallbacks vehicleCallback) {
        TraceLog.entryLog();
        mEventProducer.registerVehicleCallbacks(vehicleCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregister vehicle callback method to HMI
     * @param vehicleCallback : callback object to send notification to HMI.
     */
    @Override
    public void unregisterVehicleCallbacks(IDeviceManagerVehicleCallbacks vehicleCallback) {
        TraceLog.entryLog();
        mEventProducer.unregisterVehicleCallbacks(vehicleCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief register tbm callback method to HMI
     * @param tbmCallback : callback object to send notification to HMI.
     */
    @Override
    public void registerTbmDeviceManagerCallbacks(ITbmDeviceManagerCallBacks tbmCallback) throws RemoteException {
        mEventProducer.registerTbmDeviceManagerCallbacks(tbmCallback);
    }

    /**
     * @brief unregister tbm callback method to HMI
     * @param tbmCallback : callback object to send notification to HMI.
     */
    @Override
    public void unregisterTbmDeviceManagerCallbacks(ITbmDeviceManagerCallBacks tbmCallback) throws RemoteException {
        mEventProducer.unregisterTbmDeviceManagerCallbacks(tbmCallback);
    }

    /**
     * @brief Changes the primary phone to the specified phone.
     * @param deviceId : deviceId of the new primary phone.
     * @exception RemoteException : to catch remote exception.
     */
    @Override
    public void changePrimaryPhone(String deviceId) throws RemoteException {
        //TODO Function will be implemented later
    }

    /**
     * @brief Changes the secondary phone to the specified phone.
     * @param deviceId : deviceId of the new secondary phone.
     * @exception RemoteException : to catch remote exception.
     */
    @Override
    public void changeSecondaryPhone(String deviceId) throws RemoteException {

        //TODO Function will be implemented later
    }

    /**
     * @brief Changes the setting of the specified phone.
     * @param setting : the setting to be changed.
     * @param deviceId : deviceId of the phone whose settings are to be changed.
     * @param value : true/false
     * @exception RemoteException : to catch remote exception.
     */
    @Override
    public void enableSettings(int setting, String deviceId, boolean value) throws RemoteException {

        //TODO Function will be implemented later
    }


    /**
     * @brief Function used to change the function icon state
     * @param deviceId : Device id whose function icon state needs to be changed
     * @param functionType : Function type which needs to connect or disconnect
     * @param functionState : Function icon state, can have values
     *        DeviceConstants.FUNCTION_STATE_CONNECT: User wants to connect to the specific function
     *        DeviceConstants.FUNCTION_STATE_DISCONNECT: User wants to disconnect from the
     *                                             specific function
     */
    @Override
    public void changeProfileConnectionState(String deviceId, int functionType, int functionState) {
        mDeviceManagerAsyncCallImpl.changeProfileConnectionState(deviceId, functionType, functionState);
    }

    /**
     * @brief Function used to change the function icon state
     * @param deviceId : Device id whose function icon state needs to be changed
     * @param functionType : Function type which needs to connect or disconnect
     * @param functionState : Function icon state, can have values
     *        DeviceConstants.FUNCTION_STATE_CONNECT: User wants to connect to the specific function
     *        DeviceConstants.FUNCTION_STATE_DISCONNECT: User wants to disconnect from the
     *                                             specific function
     * @param isManualChange : Used to identify the connection status whether manual or not
     */
    @Override
    public void deviceConnectionStatusChange(String deviceId, int functionType, int functionState,
                                             boolean isManualChange) {
        mDeviceManagerAsyncCallImpl.deviceConnectionStatusChange(deviceId, functionType,
                functionState, isManualChange);
    }

    /**
     * @brief Method for get Active Phone DND status
     * @return boolean : DND status
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public boolean getActivePhoneDndStatus() throws RemoteException {
        //TODO will implement later.
        return false;
    }

    /**
     * @brief Method for set Active Phone DND status
     * @param dndStatus : DND status
     * @throws RemoteException : To catch remote exception.
     */
    @Override
    public void setActivePhoneDndStatus(boolean dndStatus) throws RemoteException {
        //TODO will implement later.
    }

    /**
     * @brief Method to get the current audio state of Audio Gateway
     * @param deviceId : Device address
     * @return int : Current audio state of device
     * @throws RemoteException : To catch remote exception
     */
    @NonNull
    @Override
    public int getAudioState(String deviceId) throws RemoteException {
        return mConnectionPolicyManager.getAudioState(deviceId);
    }

    /**
     * @brief This function used to handle the device action changes.
     * @param intent : Contains the Intent object
     */
    private void handleDeviceActionChanges(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Action  : " + intent.getAction());
            sLogUtility.info(DeviceManagerServiceLogIds.DMSI_HANDLE_DEVICE_ACTION_CHANGES, intent.getAction());
            BluetoothDevice bluetoothDevice = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (bluetoothDevice != null) {
                sLogUtility.info(DeviceManagerServiceLogIds.DMSI_HANDLE_DEVICE_ACTION_CHANGES_DEVICE,
                        bluetoothDevice.getAddress());
            }
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "bluetoothDevice = [" + bluetoothDevice + "]");

            String action = intent.getAction();
            if (action != null) {
                switch (action) {
                    case BluetoothAdapter.ACTION_STATE_CHANGED:
                        mConnectionPolicyManager.handleBluetoothAdapterActionChanges(intent);
                        break;

                    case BluetoothDevice.ACTION_PAIRING_REQUEST:
                        mConnectionPolicyManager.handleActionPairingRequest(intent, bluetoothDevice);
                        break;

                    case BluetoothDevice.ACTION_BOND_STATE_CHANGED:
                        mConnectionPolicyManager.handleActionBondStateChanged(intent, bluetoothDevice);
                        break;

                    case BluetoothDevice.ACTION_UUID:
                        mConnectionPolicyManager.handleActionUuid(bluetoothDevice);
                        break;
                    case BluetoothDevice.ACTION_FOUND:
                        mConnectionPolicyManager.actionBluetoothDeviceFound(bluetoothDevice);
                        break;
                    case BluetoothAdapter.ACTION_DISCOVERY_FINISHED:
                        mConnectionPolicyManager.notifyBluetoothDiscoveryFinished();
                        break;
                    /* CACDF-7494 Increment counter for when any BT Profile is disconnected.
                       CACAQ-2933 Handle ACTION_ACL_DISCONNECTED Bluetooth Disconnections",
                                  instead of BT Profile (HFP, PBAP, MAP, A2DP).*/

                    case BluetoothDevice.ACTION_ACL_CONNECTED:
                        if (bluetoothDevice != null) {
                            mConnectionPolicyManager.handleAclStateChange(action,
                                    bluetoothDevice.getAddress());
                        }
                        break;

                    case BluetoothDevice.ACTION_ACL_DISCONNECTED:
                        if (bluetoothDevice != null) {
                            mConnectionPolicyManager.handleAclStateChange(action,
                                    bluetoothDevice.getAddress());
                        }
                        mConnectionPolicyManager.handleActionAclDisconnected();
                        break;

                    case DeviceServiceConstants.ACTION_SDP:
                        if (bluetoothDevice != null) {
                            try {
                                boolean phoneStatus = false;
                                SdpDipRecord record = intent.getParcelableExtra(DeviceServiceConstants
                                        .EXTRA_SDP_RECORD);
                                if (record != null) {
                                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                            "VendorId" + record.getVendorId());
                                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_SDP_VENDOR_ID,
                                            record.getVendorId());
                                    if (record.getVendorId() == DeviceConstants.IPHONE_SDP) {
                                        //device is iphone
                                        phoneStatus = true;
                                        mConnectionPolicyManager.initializeSiriForSdp(bluetoothDevice);
                                    } else {
                                        //device is Android
                                        phoneStatus = false;
                                    }
                                    mConnectionPolicyManager.notifyIphoneStatus(phoneStatus, bluetoothDevice);
                                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "PhoneStatus " + phoneStatus);
                                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_PHONE_STATUS,
                                            phoneStatus);
                                } else {
                                    sLogUtility.warn(DeviceManagerServiceLogIds.CPM_SDPDIPRECORD_IS_NULL);
                                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "SdpDipRecord is null");
                                }
                                String deviceId = bluetoothDevice.getAddress();
                                if (deviceId != null && record != null) {
                                    mConnectionPolicyManager.updateIphoneStatusDb(phoneStatus, deviceId);
                                } else {
                                    TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Action sdp deviceId is null:");
                                }
                            } catch (ClassCastException exception) {
                                mExceptionMessage = LOG_CLASS_CAST_EXCEPTION + exception;
                                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Siri_sdp_record_exception"
                                        + mExceptionMessage);
                                sLogUtility.info(DeviceManagerServiceLogIds.CLASS_CAST_EXCEPTION_OCCURRED);
                            }
                        }

                        break;

                    default:
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                        .CONNECTION_POLICY_MANAGER_BROADCAST_INVALID_ACTION,
                                "invalid", "Invalid Value");
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Invalid Value");
                        break;
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Intent action is null");
                sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_BROADCAST_INTENT_ACTION_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Intent is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_BROADCAST_INTENT_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to transfer the audio from HU to connected phone
     * @param deviceId : Device address
     * @return boolean : True if the operation was success otherwise false
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public boolean disconnectAudio(String deviceId) throws RemoteException {
        return mConnectionPolicyManager.disconnectAudio(deviceId);
    }

    /**
     * @brief Method for transfer back the audio from connected phone to HU
     * @param deviceId : Device address
     * @return boolean : True if the operation was success otherwise false
     * @throws RemoteException To catch remote exception
     */
    @Override
    public boolean connectAudio(String deviceId) throws RemoteException {
        return mConnectionPolicyManager.connectAudio(deviceId);
    }

    /**
     * @brief Returns the head unit device name.
     * @return String : head unit device name.
     * @exception RemoteException : to catch remote exception.
     */
    @Override
    public String getHeadUnitDeviceName() throws RemoteException {
        return mConnectionPolicyManager.getHeadUnitDeviceName();
    }

    /**
     * @brief Function used to notify the broadCast callbacks.
     * @param type : Type of status
     * @param hashMap : Collection of object contains status
     */
    public void notifyCallbacks(int type, HashMap hashMap) {
        TraceLog.entryLog();
        if (hashMap != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type + ", "
                    + "hashMap = " + hashMap.toString());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type :" + type);
            sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_HANDLE_BROADCAST_TYPE, type);
            DeviceManagerData deviceManagerData;
            Intent intent;
            switch (type) {
                case DeviceServiceConstants.CallbackState.PHONE_BROADCAST_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.PHONE_BROADCAST_KEY_DATA);
                    mEventProducer.handleBroadCastCallbacks(deviceManagerData.getCallbackNotificationType(),
                            deviceManagerData.getCallbackBundle());
                    break;
                case DeviceServiceConstants.CallbackState.MEDIA_BROADCAST_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.MEDIA_BROADCAST_KEY_DATA);
                    mEventProducer.handleBroadCastMediaCallbacks(deviceManagerData.getCallbackNotificationType(),
                            deviceManagerData.getCallbackBundle());
                    break;

                case DeviceServiceConstants.CallbackState.DEVICE_CONNECTION_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.DEVICE_CONNECTION_BROADCAST_KEY_DATA);
                    mEventProducer.handleShortcutDeviceConnectionCallbacks(
                            deviceManagerData.getCallbackNotificationType(), deviceManagerData.getCallbackBundle());
                    break;
                case DeviceServiceConstants.CallbackState.VEHICLE_BROADCAST_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.VEHICLE_BROADCAST_KEY_DATA);
                    mEventProducer.handleBroadCastVehicleCallbacks(deviceManagerData.getCallbackNotificationType(),
                            deviceManagerData.getCallbackBundle());
                    break;
                case DeviceServiceConstants.CallbackState.DEVICE_ACTION_CHANGED_CALLBACK:
                    intent = (Intent) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.DEVICE_ACTION_CHANGED_KEY_DATA);
                    handleDeviceActionChanges(intent);
                    break;
                case DeviceServiceConstants.CallbackState.START_PROJECTION_WITH_ID_CALLBACK:
                    int connectionManagerId = (Integer) hashMap.get(DeviceServiceConstants.DeviceManagerHandlerKeyData
                            .CPM_START_PROJECTION_CONN_ID);
                    int profileType = (Integer) hashMap.get(DeviceServiceConstants.DeviceManagerHandlerKeyData
                            .CPM_START_PROJECTION_PROFILE);
                    //CACDF-166239 : Notify event received in handleMessage and check
                    // projection already handled or not when timer expired
                    if (!mDeviceManagerAsyncCallImpl.isProjectionRequestHandled(connectionManagerId, profileType)) {
                        mDeviceManagerAsyncCallImpl.setHandleProjectionEventReceived(true);
                        mConnectionPolicyManager.handleStartProjectionWithId(connectionManagerId, profileType);
                    } else {
                        sLogUtility.warn(DeviceManagerServiceLogIds
                                .DMS_IMPL_PROJECTION_ALREADY_HANDLED);
                    }
                    break;
                case DeviceServiceConstants.CallbackState.CHANGE_PROFILE_ENABLE_STATUS_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData
                                    .CHANGE_PROFILE_ENABLE_STATUS);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performChangeProfileEnableStatus(deviceManagerData.getDeviceId(),
                                deviceManagerData.getProfileType(), deviceManagerData.isEnableStatus(),
                                deviceManagerData.isFromSettings());
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DMS_DATA_IS_NULL);
                        sLogUtility.warn(DeviceManagerServiceLogIds.CPM_NOTIFY_CALLBACKS_NULL_DATA);
                    }
                    break;
                case DeviceServiceConstants.CallbackState.START_PROJECTION_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.START_PROJECTION);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performStartProjection(deviceManagerData.getDeviceData(),
                                deviceManagerData.getProfileType());
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DMS_DATA_IS_NULL);
                        sLogUtility.warn(DeviceManagerServiceLogIds.CPM_NOTIFY_CALLBACKS_NULL_DATA);
                    }
                    break;
                case DeviceServiceConstants.CallbackState.RESET_AUTO_CONNECTION_CALLBACK:
                    mConnectionPolicyManager.performResetAutoConnection();
                    break;
                case DeviceServiceConstants.CallbackState.CHANGE_PROFILE_CONNECTION_STATUS_CALLBACK:
                case DeviceServiceConstants.CallbackState.DEVICE_CONNECTION_STATUS_CHANGE_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.CHANGE_PROFILE_CONNECTION_STATUS);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performChangeProfileConnectionState(deviceManagerData.getDeviceId(),
                                deviceManagerData.getProfileType(), deviceManagerData.getFunctionState(),
                                deviceManagerData.isManualChange());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.SET_CUSTOM_AUTOREPLY_MESSAGE_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_CUSTOM_AUTO_REPLY_MSG);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performSetCustomAutoReplyMessage(deviceManagerData.getDeviceData());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.SET_DEVICE_FAVORITE_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_DEVICE_FAVORITE);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performSetDeviceFavorite(deviceManagerData.getFavoriteIndex(),
                                deviceManagerData.getDeviceId());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.REPLACE_DEVICE_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.REPLACE_DEVICE);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performReplaceDevice(deviceManagerData.getDeviceIdToDisconnect(),
                                deviceManagerData.getDeviceIdToConnect(), deviceManagerData.getProfileType());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.SET_ACTIVE_PHONE_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_ACTIVE_PHONE);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performSetActivePhone(deviceManagerData.getDeviceId());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.DISCONNECT_DEVICE_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.DISCONNECT_DEVICE);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performDisconnectDevice(deviceManagerData.getDeviceId(),
                            deviceManagerData.getProfileType());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.SET_MULTIPHONE_SUPPORT_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_MULTIPHONE_SUPPORT);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performSetMultiPhoneSupport(deviceManagerData.getMultiPhoneSupport());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.SET_AUTOCONNECTION_FROM_QUE_CALLBACK:
                    mConnectionPolicyManager.startAutoConnection(DeviceConstants.PROFILE_HFP,
                                DeviceConstants.ConnectionState.DISCONNECTED);
                    break;
                case DeviceServiceConstants.CallbackState.CHANGE_COM_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.CHANGE_COM);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performChangeChargeOnlyMode(deviceManagerData.getDeviceId(),
                                deviceManagerData.getComStatus(), deviceManagerData.getComEntry());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.CHANGE_DEV_CONN_STATUS_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.CHANGE_DEV_CONNECTION_STATUS);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performChangeDeviceConnectionStatus(deviceManagerData.getDeviceId(),
                                deviceManagerData.getConnectionStatus());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.REQUEST_PBAP_CONN_CHANGE_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.REQ_PBAP_CONN_STATE_CHANGE);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performRequestPbapConnectionChange(deviceManagerData.getDeviceId(),
                                deviceManagerData.getConnectionStatus());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.SET_DND_STATUS_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_DEVICE_DND_STATUS);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performSetDndStatus(deviceManagerData.getDeviceId(),
                                deviceManagerData.getDndAutoReplyStatus());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.SET_AUTOREPLY_STATUS_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_AUTO_REPLY_STATUS);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performSetAutoReplyStatus(deviceManagerData.getDeviceId(),
                                deviceManagerData.getDndAutoReplyStatus());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.SET_AUTOREPLY_TYPE_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.SET_AUTO_REPLY_TYPE);
                    if (deviceManagerData != null) {
                        mConnectionPolicyManager.performSetAutoReplyType(deviceManagerData.getDeviceId(),
                                deviceManagerData.getDndAutoReplyOption());
                    }
                    break;
                case DeviceServiceConstants.CallbackState.TBM_DEVICE_MANAGER_CALLBACK:
                    deviceManagerData = (DeviceManagerData) hashMap.get(
                            DeviceServiceConstants.DeviceManagerHandlerKeyData.TBM_DEVICE_MANAGER_KEY_DATA);
                    if (deviceManagerData != null) {
                        mEventProducer.handleBroadCastTbmCallbacks(deviceManagerData
                                .getCallbackNotificationType(), deviceManagerData
                                .getCallbackBundle());
                    } else {
                        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, DMS_DATA_IS_NULL);
                        sLogUtility.warn(DeviceManagerServiceLogIds.CPM_NOTIFY_CALLBACKS_NULL_DATA);
                    }
                    break;
                default:
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .CONNECTION_POLICY_MANAGER_HANDLE_BROADCAST_INVALID_TYPE,
                            type, "Invalid type : " + type);
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            "Invalid type : " + type);
                    break;
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "hashMap value is null");
            sLogUtility.warn(DeviceManagerServiceLogIds
                    .CONNECTION_POLICY_MANAGER_HANDLE_BROADCAST_HASP_MAP_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Changes device scan mode.
     * @param enable : true : device scan mode is enabled.
     *                false : device scan mode is disabled.
     * @return boolean : if the scan mode was set or not.
     */
    @Override
    public boolean setScanMode(boolean enable, boolean requestAutoConnection) {
        return mConnectionPolicyManager.setScanMode(enable, requestAutoConnection);
    }

    /**
     * @brief Requests to stop the ongoing pairing activity.
     * @exception RemoteException : to catch remote exception.
     */
    @Override
    public void stopPairing() throws RemoteException {
        mConnectionPolicyManager.stopPairing();
    }

    /**
     * @brief Returns the list of paired device list.
     * @return HashMap&lt;String, DeviceData&gt; : List of paired device
     * @exception RemoteException : to catch remote exception.
     */
    @NonNull
    @Override
    public HashMap<String, DeviceData> getAllDeviceList() throws RemoteException {
        return mConnectionPolicyManager.getAllDeviceList();
    }

    /**
     * @brief :  Method to set discovery mode
     * @param discoveryStatus : Boolean discoveryStatus
     * @return true on success, false on error
     */
    @Override
    public boolean setDiscoveryMode(boolean discoveryStatus) {
        return mConnectionPolicyManager.setDiscoveryMode(discoveryStatus);
    }

    /**
     * @brief Register callback method from Media Service.
     * @param callback : Instance of IProjectionDeviceManagerCallbacks.
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public void registerProjectionCallbacks(IProjectionDeviceManagerCallbacks callback) throws
            RemoteException {
        TraceLog.entryLog();
        mEventProducer.registerProjectionCallbacks(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief unregister callback method from Media Service.
     * @param callback : Instance of IProjectionDeviceManagerCallbacks.
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public void unregisterProjectionCallbacks(IProjectionDeviceManagerCallbacks callback) throws
            RemoteException {
        TraceLog.exitLog();
        mEventProducer.unregisterProjectionCallbacks(callback);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register device connection callback method to HMI
     * @param connectionCallback : instance of IDeviceManagerConnectionCallbacks
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public void registerDeviceConnectionCallbacks(IDeviceManagerConnectionCallbacks connectionCallback)
            throws RemoteException {
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_REGISTER_DEVICE_CONNECTION_CALLBACKS,
                "registerDeviceConnectionCallbacks invoked");
        mEventProducer.registerDeviceConnectionCallbacks(connectionCallback);
    }

    /**
     * @brief unregister device connection callback method to HMI
     * @param connectionCallback : instance of IDeviceManagerConnectionCallbacks
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public void unregisterDeviceConnectionCallbacks(IDeviceManagerConnectionCallbacks connectionCallback)
            throws RemoteException {
        sLogUtility.info(DeviceManagerServiceLogIds
                        .CONNECTION_POLICY_MANAGER_UNREGISTER_DEVICE_CONNECTION_CALLBACKS,
                "unregisterDeviceConnectionCallbacks invoked");
        mEventProducer.unregisterDeviceConnectionCallbacks(connectionCallback);
    }

    /**
     * @brief Add projection start event to Handler
     * @param connectionManagerId : Connection Manager Id.
     * @param profileType : profile type.
     */
    @Override
    public void startProjectionWithId(int connectionManagerId, int profileType) {
        TraceLog.entryLog();
        mDeviceManagerAsyncCallImpl.startProjectionWithId(connectionManagerId, profileType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for start Projection.
     * @param deviceData : Device information.
     * @param profileType : Profile type DeviceConstants.PROFILE_ANDROID_AUTO,
     *                  DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.PROFILE_CAR_LIFE.
     * @throws RemoteException : To catch RemoteException.
     */
    @Override
    public void startProjection(DeviceData deviceData, int profileType) throws RemoteException {
        mDeviceManagerAsyncCallImpl.startProjection(deviceData, profileType);
    }

    /**
     * @brief Method for stop Projection.
     * @param deviceData : Device information.
     * @param profileType : Profile type DeviceConstants.PROFILE_ANDROID_AUTO,
     *                  DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.PROFILE_CAR_LIFE
     * @throws RemoteException : To catch RemoteException.
     */
    @Override
    public void stopProjection(DeviceData deviceData, int profileType) throws RemoteException {
        mConnectionPolicyManager.stopProjection(deviceData, profileType);
    }

    /**
     * @brief Method called to accept pairing request from Connection Management Service.
     * @param device : Instance of BluetoothDevice
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public void acceptPairingRequest(BluetoothDevice device) throws RemoteException {
        mConnectionPolicyManager.acceptPairingRequest(device);
    }

    /**
     * @brief Method for set Global DND status
     * @param dndStatus : DND status
     * @throws RemoteException : To catch remote exception.
     */
    @Override
    public void setGlobalDndStatus(boolean dndStatus) throws RemoteException {
        mDeviceManagerAsyncCallImpl.setGlobalDndStatus(dndStatus);
    }

    /**
     * @brief Method for set Global DND status
     * @param dndStatus : DND status
     * @throws RemoteException : To catch remote exception.
     */
    public void setGlobalDndForceStatus(boolean dndStatus) throws RemoteException {
        mDeviceManagerAsyncCallImpl.setGlobalDndForceStatus(dndStatus);
    }

    /**
     * @brief Method for get global DND status
     * @return boolean : DND status
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public boolean getGlobalDndStatus() throws RemoteException {
        return mConnectionPolicyManager.getGlobalDndStatus();
    }

    /**
     * @brief Method to set auto reply message option
     * @param deviceId : Device address
     * @param autoReplyMsgOption : Auto reply message option
     * @throws RemoteException : To catch remote exception.
     */
    @Override
    public void setAutoReplyMsgOptionStatus(@Nullable String deviceId, int autoReplyMsgOption)
            throws RemoteException {
        mDeviceManagerAsyncCallImpl.setAutoReplyMsgOptionStatus(deviceId, autoReplyMsgOption);
    }

    /**
     * @brief Method to set auto reply option
     * @param deviceId : Device address
     * @param autoReplyOption : Auto reply option
     * @throws RemoteException : To catch remote exception.
     */
    @Override
    public void setAutoReplyType(@Nullable String deviceId, int autoReplyOption)
            throws RemoteException {
        mDeviceManagerAsyncCallImpl.setAutoReplyType(deviceId, autoReplyOption);
    }

    /**
     * @brief Method to set auto reply status of device
     * @param deviceId : Device address
     * @param autoReplyStatus : Auto reply status
     * @throws RemoteException : To catch remote exception.
     */
    @Override
    public void setAutoReplyStatus(@Nullable String deviceId, boolean autoReplyStatus)
            throws RemoteException {
        mDeviceManagerAsyncCallImpl.setAutoReplyStatus(deviceId, autoReplyStatus);
    }

    /**
     * @brief Method to set device DND status
     * @param deviceId : Device address
     * @param dndStatus : DND status
     * @throws RemoteException : To catch remote exception.
     */
    @Override
    public void setDndStatus(@Nullable String deviceId, boolean dndStatus) throws RemoteException {
        mDeviceManagerAsyncCallImpl.setDndStatus(deviceId, dndStatus);
    }

    /**
     * @brief Method to delete the paired device
     * @param deviceId : deviceId of a paired device
     */
    @Override
    public void unPairDevice(String deviceId) throws RemoteException {
        mConnectionPolicyManager.unPairDevice(deviceId);
    }

    /**
     * @brief Method to set Auto Download status of a device
     * @param autoDownloadStatus : Auto Download Status status true/ false
     */
    @Override
    public void setAutoDownloadStatus(boolean autoDownloadStatus)
            throws RemoteException {
        mConnectionPolicyManager.setAutoDownloadStatus(autoDownloadStatus);
    }

    /**
     * @brief Method to request to change Pbap connection of a device
     *  @param deviceId : Device address
     *  @param connectionStatus : Pbap connection status
     */
    @Override
    public void requestPbapConnectionChange(String deviceId, boolean connectionStatus) {
        mDeviceManagerAsyncCallImpl.requestPbapConnectionChange(deviceId, connectionStatus);
    }

    /**
     * @brief Set current information into bluetooth adapter.
     * @param name : BluetoothOobInfo name.
     * @param linkKey : Link key.
     * @param mac : Mac address.
     * @param linkKeyType : Link key type.
     * @return True: Set BluetoothOobInfo is success.
     *         False: Set BluetoothOobInfo failed.
     */
    @Override
    public boolean setBluetoothOobInfo(String name, String mac, String linkKey, int linkKeyType)
            throws RemoteException {
        return mConnectionPolicyManager.setBluetoothOobInfo(name, mac, linkKey, linkKeyType);
    }

    /**
     * @brief Method to change the device connection status of a device
     *  @param deviceId : Device address
     *  @param connectionStatus : phone connection status
     */
    @Override
    public void changeDeviceConnectionStatus(String deviceId, boolean connectionStatus) {
        mDeviceManagerAsyncCallImpl.changeDeviceConnectionStatus(deviceId, connectionStatus);
    }

    /**
     *  @brief Method to change the charge only mode of a device
     *  @param deviceId : Device address from DeviceData
     *  @param chargeOnlyMode : charge only mode / not
     *  @param isComFrmSettings : Represents whether the changed entry of COM is from setting or not.
     */
    @Override
    public void changeChargeOnlyMode(String deviceId, boolean chargeOnlyMode, boolean isComFrmSettings) {
        mDeviceManagerAsyncCallImpl.changeChargeOnlyMode(deviceId, chargeOnlyMode, isComFrmSettings);
    }

    /**
     *  @brief Method to change the profile enable/disable status on the basis of deviceId
     *  @param deviceId : Device address from DeviceData
     *  @param profileType : Profile type of Device
     *  @param enableStatus : profile enabled or not
     *  @param isFromSettings : true is it is called from settings screen
     */
    @Override
    public void changeProfileEnableStatus(String deviceId, int profileType, boolean enableStatus,
                                          boolean isFromSettings) {
        TraceLog.entryLog();
        mDeviceManagerAsyncCallImpl.changeProfileEnableStatus(deviceId, profileType, enableStatus, isFromSettings);
        TraceLog.exitLog();
    }

    /**
     *  @brief to get pairRequestAccept for pair request
     *  @param confirmation : boolean
     *  @exception RemoteException : to catch remote exception.
     */
    @Override
    public void pairRequestAccept(boolean confirmation) throws RemoteException {
        mConnectionPolicyManager.pairRequestAccept(confirmation);
    }

    /**
     * @brief Method to get the connected device details
     * @param deviceId : Device address
     * @return DeviceData : Instance of DeviceData contains connected device details.
     * @throws RemoteException : To catch remote exception
     */
    @NonNull
    @Override
    public DeviceData getConnectedDeviceDetails(String deviceId) throws RemoteException {
        return mConnectionPolicyManager.getConnectedDeviceDetails(deviceId);
    }

    /**
     * @brief Function to get the connection status of a particular device
     * @param  deviceId : deviceId of the device
     * @return int : Connection status
     */
    @Override
    public int getHfpConnectionStatus(String deviceId) {
        return mConnectionPolicyManager.getHfpConnectionStatus(deviceId);
    }

    /**
     * @brief Method for check MultiPhoneSupport Enable/Disable
     * @return boolean : True if MultiPhone support enable otherwise false
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public boolean isMultiPhoneSupportEnabled() throws RemoteException {
        return mConnectionPolicyManager.isMultiPhoneSupportEnabled();
    }

    /**
     * @brief Method to set MultiPhoneSupport option
     * @param status : True if MultiPhone support enable otherwise false
     */
    @Override
    public void setMultiPhoneSupport(boolean status) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_SRV_IMPL_CALLING_ID, Binder.getCallingUid());
        mDeviceManagerAsyncCallImpl.setMultiPhoneSupport(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get paired device List
     * @return list: paired device list
     * @throws RemoteException : throws RemoteException
     */
    @NonNull
    @Override
    public List<DeviceData> getPairedDeviceList() throws RemoteException {
        return mConnectionPolicyManager.getPairedDeviceList();
    }

    /**
     * @brief This method is to get IAvrcpController object
     * @return IAvrcpController: Avrcp controller object
     */
    @Override
    public IAvrcpController getIAvrcpController() throws RemoteException {
        return mConnectionPolicyManager.getIAvrcpController();
    }

    /**
     * @brief Method to cancel bond with a device
     */
    @Override
    public void cancelBond() throws RemoteException {
        mConnectionPolicyManager.cancelBond();
    }

    /**
     * @brief This method returns the host address of the BluetoothAdapter.
     * @return String: The BT host address returned by BTAdapter
     */
    @Override
    public String getBtMacAddress() throws RemoteException {
        return mConnectionPolicyManager.getBtMacAddress();
    }

    /**
     * @brief This method returns the last pairing status.
     * @return int : Last pairing status
     *              0 - Ok
     *              1 - Timeout
     *              2 - PIN Failed
     */
    @Override
    public int getLastPairingStatus() throws RemoteException {
        return mConnectionPolicyManager.getLastPairingStatus();
    }

    /**
     * @brief This method returns the total number of disconnections.
     * @return byte[]:
     *         Index 0 - Bluetooth Disconnections Counter : during current IgnitionON
     *         (Counter (1byte))
     *         Index 1 - Bluetooth Disconnections Counter : during previous IgnitionON
     *         (Counter (1byte))
     *         Index 2 - Bluetooth Disconnections Counter : during the 2nd previous IgnitionON
     *         (Counter (1byte))
     *         Index 3 - Bluetooth Disconnections Counter :during the 3rd previous IgnitionON
     *         (Counter (1byte))
     */
    @Override
    public byte[] getTotalNumberOfDisconnections() throws RemoteException {
        return mConnectionPolicyManager.getTotalNumberOfDisconnections();
    }

    /**
     * @brief Function used to get Bluetooth device from device id
     * @param deviceId : Bluetooth device ID
     * @return BluetoothDevice : Instance of BluetoothDevice
     */
    @Override
    public BluetoothDevice getBluetoothDeviceFromId(String deviceId) throws RemoteException {
        return mConnectionPolicyManager.getBluetoothDeviceFromId(deviceId);
    }

    /**
     * @brief Method to set ActivePhone
     * @param deviceId : Device address
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public void setActivePhone(String deviceId) throws RemoteException {
        mDeviceManagerAsyncCallImpl.setActivePhone(deviceId);
    }

    /**jn
     * @brief Implementation for getSortedDeviceList
     * @return HashMap&lt;String, DeviceData&gt; - HashMap with device id and DeviceData
     */
    @Override
    public List<String> getSortedDeviceList() throws RemoteException {
        return mConnectionPolicyManager.getSortedDeviceList();
    }

    /**
     * @brief Method to replace connected device during pairing or function icon press.
     * @param deviceIdToDisconnect : Device id which needs to be disconnected
     * @param deviceIdToConnect : Device id which needs to be connected
     * @param profile : Device Connection profile.
     * @exception RemoteException : To catch remote exception
     */
    @Override
    public void replaceDevice(String deviceIdToDisconnect, String deviceIdToConnect, int profile)
            throws RemoteException {
        mDeviceManagerAsyncCallImpl.replaceDevice(deviceIdToDisconnect, deviceIdToConnect, profile);
    }

    /**
     * @brief Method to set / remove favorite for a particular device.
     * @param favoriteIndex : Index to represent the favorite 1/favorite 2 /etc.
     * @param deviceId : Device id of the particular device.
     * @exception RemoteException : To catch remote exception
     */
    @Override
    public void setDeviceFavorite(int favoriteIndex, String deviceId) throws RemoteException {
        mDeviceManagerAsyncCallImpl.setDeviceFavorite(favoriteIndex, deviceId);
    }

    /**
     * @brief Method to set custom auto reply message
     * @param deviceData : DeviceData
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public void setCustomAutoReplyMessage(DeviceData deviceData) throws RemoteException {
        mDeviceManagerAsyncCallImpl.setCustomAutoReplyMessage(deviceData);
    }

    /**
     * @breif Method to show projection
     * @param projectionLastMode : projection last mode.
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public void showProjection(int projectionLastMode) throws RemoteException {
        mConnectionPolicyManager.showProjection(projectionLastMode);
    }

    /**
     * @brief Method for check Projection is Active or not.
     * @param deviceId : Device Mac address.
     * @return boolean : If Projection connection status is Active it will return true
     *                   otherwise false.
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public boolean isProjectionActive(String deviceId) {
        return mConnectionPolicyManager.isProjectionActive(deviceId);
    }

    /**
     * @brief Method for get available wireless projection devices.
     * @return List&lt;DeviceData&gt; : Wireless projection device list. If projection devices
     *                            are not in the range it will return empty list.
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public List<DeviceData> getAvailableWirelessProjectionDevices() throws RemoteException {
        return mConnectionPolicyManager.getAvailableWirelessProjectionDevices();
    }

    /**
     * @brief Method for get available wired projection devices.
     * @return List&lt;DeviceData&gt; : List of device details. If wired projection devices
     *                            are not available it will return empty list.
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public List<DeviceData> getAvailableWiredProjectionDevices() throws RemoteException {
        return mConnectionPolicyManager.getAvailableWiredProjectionDevices();
    }

    /**
     * @brief Method to show or hide projection screen
     * @return int : Active projection profile.
     */
    @Override
    public int getActiveProjectionProfile() throws RemoteException {
        return mConnectionPolicyManager.getActiveProjectionProfile();
    }

    /**
     * @brief Method used to check if any projection active for menubar icon change.
     * @return boolean : Status of projection
     */
    @Override
    public boolean isAnyProjectionActiveForMenuBarIconStatus() throws RemoteException {
        return mConnectionPolicyManager.isAnyProjectionActiveForMenuBarIconStatus();
    }

    /**
     * @brief Method to get the TBM E call status
     * @return Integer : Returns ECall started or terminated status.
     * @throws RemoteException : To catch RemoteException.
     */
    @Override
    public int getECallStatus() throws RemoteException {
        TraceLog.entryLog();
        int callStatus = DeviceConstants.EPhoneCallStatus.TERMINATED;
        if (mConnectionPolicyManager != null) {
            callStatus = (mConnectionPolicyManager.getECallStatus() == DeviceConstants.EPhoneCallType.NO_CALL)
                    ? DeviceConstants.EPhoneCallStatus.TERMINATED : DeviceConstants.EPhoneCallStatus.STARTED;
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DMS_IMP_GET_E_CALL_STATUS, callStatus);
        TraceLog.exitLog();
        return callStatus;
    }

    /**
     * @brief Method to get the TBM call type
     * @return Integer : Returns TBM Call type.
     * @throws RemoteException : To catch RemoteException.
     */
    @Override
    public int getECallType() throws RemoteException {
        TraceLog.entryLog();
        int callType = DeviceConstants.EPhoneCallType.NO_CALL;
        if (mConnectionPolicyManager != null) {
            callType = mConnectionPolicyManager.getECallStatus();
        }
        TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "DMSI_CALLtYPE:" + callType);
        sLogUtility.info(DeviceManagerServiceLogIds.DMS_IMP_GET_E_CALL_STATUS, callType);
        TraceLog.exitLog();
        return callType;
    }

    /**
     * @brief Method to get show the "Function not Available" popup
     * @param module : represents the module in which this api is called.
     */
    @Override
    public void showFunctionNotAvailablePopup(int module) throws RemoteException {
        sLogUtility.info(DeviceManagerServiceLogIds.DEVICE_SERVICE_SHOW_FUNCTION_NOT_AVAILABLE, module);
        if (mEventProducer != null && mConnectionPolicyManager != null) {
            int callType = mConnectionPolicyManager.getECallStatus();
            if (callType == DeviceConstants.EPhoneCallType.E_CALL
                    || callType == DeviceConstants.EPhoneCallType.ASSIST_CALL
                    || callType == DeviceConstants.EPhoneCallType.IVA_CALL) {
                int sosStatus = mConnectionPolicyManager.getSosStatus();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "SOS_STATUS:" + sosStatus);
                mEventProducer.notifyTbmFunctionNotAvailablePopup(callType, sosStatus);
            }
        }
    }

    /**
     * @brief Method used to get the carlife supported devices
     * @return List : carlife devices
     */
    @Override
    public List<DeviceData> getCarLifeSupportedDeviceList() throws RemoteException {
        return mConnectionPolicyManager.getCarLifeSupportedDeviceList();
    }

    /**
     * @brief Method used to Notify call screen show status
     * @param status : Call screen show status.
     */
    @Override
    public void checkAndNotifyCallScreenShowStatusToService(boolean status)
            throws RemoteException {
        sLogUtility.info(DeviceManagerServiceLogIds.DSPL_CALL_SCRN_STATUS, status);
        mConnectionPolicyManager.setScreenTransitionStatus(status);
    }

    /**
     * @brief Method used to check current connected CP device is favorite or not.
     * @return : status of the same. 1 - registered, 0 - Not registered
     */
    @Override
    public int getCarplayFavortieStatus() throws RemoteException {
        return mConnectionPolicyManager.getCarplayFavortieStatus();
    }

    /**
     * @brief Method used to check if wireless CP active or not.
     * @return boolean : Status for the same.
     */
    @Override
    public boolean isWirelessCpWifeModeSupportedDeviceActive() throws RemoteException {
        return mConnectionPolicyManager.isWirelessCpWifeModeSupportedDeviceActive();
    }

    /**
     * @brief Method used to get if projection request ongoing or not.
     * @param deviceId : Device id
     * @return boolean : Returns true if projection request ongoing else false
     */
    @Override
    public boolean isProjectionRequestOngoingForDevice(String deviceId) throws RemoteException {
        return mConnectionPolicyManager.isProjectionRequestOngoingForDevice(deviceId);
    }

    /**
     * @brief Method used to get if projection ongoing or active on any device..
     * @return boolean : Returns true if projection request ongoing or active else false
     */
    @Override
    public boolean isProjectionActiveOrRequestOngoingForAnyDevice() throws RemoteException {
        return mConnectionPolicyManager.isProjectionActiveOrRequestOngoingForAnyDevice();
    }

    /**
     * @brief Method to createBond with a device
     * @param deviceId : Device address
     * @return false on immediate error, true if bonding will begin
     * @throws RemoteException remoteException will be thrown
     */
    @Override
    public boolean createBond(String deviceId) throws RemoteException {
        return mConnectionPolicyManager.createBond(deviceId);
    }

    /**
     * @brief Method to show or hide projection screen
     * @param show : status to show or hide projection screen
     */
    @Override
    public void showOrHideProjectionScreen(boolean show) throws RemoteException {
        mConnectionPolicyManager.showOrHideProjectionScreen(show);
    }

    /**
     * @brief Method to check whether projection is top screen or not
     * @return : true if projection is currently shown
     */
    @Override
    public boolean isProjectionScreenOnTop() throws RemoteException {
        return mConnectionPolicyManager.isProjectionScreenOnTop();
    }

    /**
     *  @brief To get phone number of requested device
     *  @param deviceId : Device id of requested device
     *  @return string : Phone number of requested device
     */
    @Override
    public String getOwnPhoneNumber(String deviceId) throws RemoteException {
        return mConnectionPolicyManager.getOwnPhoneNumber(deviceId);
    }

    /**
     * @brief Method to notify DM when user pressed on the NO button of switch projection popup.
     */
    public void onProjectionSwitchPopupNoPressed() throws RemoteException {
        mConnectionPolicyManager.onProjectionSwitchPopupNoPressed();
    }

    /**
     * @brief Method to get device discovery popup display status.
     * @param displayStatus : display status.
     */
    @Override
    public void setDiscoveryPopupDisplayStatus(int displayStatus) throws RemoteException {
        mConnectionPolicyManager.setDiscoveryPopupDisplayStatus(displayStatus);
    }

    /**
     * @brief Invoked when switch projection popup is clicked
     * @param deviceId    : DeviceId of device
     * @param profileType : Profile type of device
     * @param clickType   : Yes, No, Close(X), Other(Outside touch)
     */
    @Override
    public void onSwitchProjectionPopupClick(int deviceId, int profileType, int clickType) throws RemoteException {
        mConnectionPolicyManager.onSwitchProjectionPopupClick(deviceId, profileType, clickType);
    }

    /**
     * @brief : Method to get supported device list
     * @param profileType : profile type
     * @return list: list of supported device
     */
    @Override
    public List<DeviceData> geSupportedDeviceList(int profileType) throws RemoteException {
        return mConnectionPolicyManager.geSupportedDeviceList(profileType);
    }

    /**
     * @brief : Method to check if any projection is active or not
     * @return : true if projection active
     */
    @Override
    public boolean isAnyProjectionDeviceActive() throws RemoteException {
        return mConnectionPolicyManager.isAnyProjectionDeviceActive();
    }

    /**
     * @brief Method for check  Dnd  Enable/Disable status for a given device id.
     * @param deviceId : represents the device id.
     * @return boolean :  return dnd status.
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public boolean getDndStatus(String deviceId) throws RemoteException {
        return mConnectionPolicyManager.getDndStatus(deviceId);
    }

    /**
     * @brief Function used to set the pairing status.
     * @param isPairing : Contains the pairing status.
     * @throws RemoteException : throws RemoteException
     */
    @Override
    public void setDevicePairStatus(boolean isPairing) throws RemoteException {
        mConnectionPolicyManager.setDevicePairStatus(isPairing);
    }

    /**
     * @brief Method to reset the auto connection.
     */
    @Override
    public void resetAutoConnection() throws RemoteException {
        mDeviceManagerAsyncCallImpl.resetAutoConnection();
    }

    /**
     * @brief Method used to get Device information.
     * @param deviceId : Device address.
     * @return int : Return the Usb port number.
     */
    @Override
    public int getDevicePortNumber(int deviceId) throws RemoteException {
        return mConnectionPolicyManager.getDevicePortNumber(deviceId);
    }

    /**
     * @brief Invoked when Projection switch popup yes is pressed
     * @param connectionManagerId : Device id
     * @param profile : Profile for projection
     * @throws RemoteException : throws {@link RemoteException}
     */
    public void onProjectionSwitchPopupYesPressed(int connectionManagerId, int profile) throws RemoteException {
        mConnectionPolicyManager.onProjectionSwitchPopupYesPressed(connectionManagerId, profile);
    }

    /**
     * @brief Invoked when Call transfer popup yes is pressed
     * @param deviceId : Device id
     * @param profile : Profile for projection
     * @throws RemoteException : throws {@link RemoteException}
     */
    @Override
    public void onCallTransferPopupWaitPressed(int deviceId, int profile) throws RemoteException {
        mConnectionPolicyManager.onCallTransferPopupWaitPressed(deviceId, profile);
    }

    /**
     * @brief : Method to set HCI command for Enable/Disable btsnoop logging
     * @param isEnable :  Enabled/Disable Bluetooth HCI Log
     */
    @Override
    public void setHCICommandLog(boolean isEnable) throws RemoteException {
        mConnectionPolicyManager.setHciCommandLog(isEnable);
    }

    /**
     * @brief : Method to get current state for btsnoop logging.
     * @return If returned value is true, Enable(ON) for HCI comamnd log.
     *         If Argument is false, Disable(OFF) for HCI comamnd log.
     */
    @Override
    public boolean getHCICommandLog() throws RemoteException {
        return mConnectionPolicyManager.getHciCommandLog();
    }

    /**
     * @brief Method for getting the favorite List.
     * @return List : Represents the list of favorite device ids.
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public List<String> getFavoriteList() throws RemoteException {
        return mConnectionPolicyManager.getFavoriteList();
    }

    /**
     * @brief Function used to get the DeviceData from the Device list Map.
     * @param deviceId : DeviceId of a connected device
     * @return deviceData : Instance of DeviceData.
     */
    @Override
    public DeviceData getDeviceData(String deviceId) {
        return mConnectionPolicyManager.getDeviceData(deviceId);
    }

    /**
     * @brief Method to get Active Phone
     * @return String : Device Address
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public String getActivePhone() throws RemoteException {
        return mConnectionPolicyManager.getActivePhone();
    }

    /**
     *  @brief to get connected device list
     *  @param profile : Profile type
     *  @return List&lt;DeviceData&gt; : list of device
     */
    @NonNull
    @Override
    public List<DeviceData> getConnectedDeviceList(int profile) throws RemoteException {
        return mConnectionPolicyManager.getConnectedDeviceList(profile);
    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean : true if btsa supported devices present else false
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public boolean getBtsaSupport() throws RemoteException {
        return mConnectionPolicyManager.getBtsaSupport();
    }

    /**
     * @brief Disconnects current active projection
     */
    public void stopActiveProjection() {
        sLogUtility.info(DeviceManagerServiceLogIds.DMSI_STOP_ACTIVE_PROJECTION);
        mConnectionPolicyManager.stopActiveProjection();
    }

    /** @brief Invoked when WiFi of a MD is turned on
     * @param deviceId : ID of device
     */
    @Override
    public void onWifiTurnedOn(int deviceId) throws RemoteException {
        mConnectionPolicyManager.onWifiTurnedOn(deviceId);
    }

    /**
     * @brief Method used to BT on status for HMI
     * @return Boolean : returns true, if BT is ON
     * @throws RemoteException : throws remote exception.
     */
    @Override
    public boolean getBtStatusForHMI() throws RemoteException {
        return (mConnectionPolicyManager.getBtOnStatus() && mConnectionPolicyManager
                .getDeviceListFetched());
    }

    /**
     * @brief Method used to get Device Id.
     * @return String : Device id of the device
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public String getActiveProjectionDeviceId() throws RemoteException {
        return mConnectionPolicyManager.getActiveProjectionDeviceId();
    }

    /**
     * @brief This method invoked to remove least used device
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public void performClickYesMaxPaired(String deviceId, boolean isWired) throws RemoteException {
        mConnectionPolicyManager.performClickYesMaxPaired(deviceId, isWired);
    }

    /**
     * @brief This method invoked so that newly paired device is not added
     *        and least used device is not removed
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public void performClickNoMaxPaired(String deviceId, boolean isWired) throws RemoteException {
        mConnectionPolicyManager.performClickNoMaxPaired(deviceId, isWired);
    }

    /**
     * @brief Method used to reset pairing progress status so that auto-connection happen properly.
     */
    @Override
    public void resetPairingProgressStatus() throws RemoteException {
        mConnectionPolicyManager.resetPairingProgressStatus();
    }

    /**
     * @brief For switching the connection of a device from projection to HFP profile. DM settings should be
     *        updated accordingly.
     * @param deviceId : DeviceId to switch connection
     * @throws RemoteException : Exception during API call
     */
    @Override
    public void switchToHfp(int deviceId) throws RemoteException {
        sLogUtility.info(DeviceManagerServiceLogIds.DMSI_SWITCH_TO_HFP, deviceId);
        mDeviceManagerAsyncCallImpl.switchToHfp(deviceId);
        // CACAQ-16826, FRCR-855: When 'Launch Uconnect' is pressed in popup, HU should switch to PhoneHMI
        launchPhoneHmi();
    }

    /**
     * @brief Launch PhoneHmi activity
     */
    private void launchPhoneHmi() {
        Intent activityIntent = mContext.getPackageManager()
                .getLaunchIntentForPackage(DeviceServiceConstants.PACKAGE_PHONE_HMI);
        mContext.getApplicationContext().startActivity(activityIntent);
    }

    /**
     * @brief Return list of supported profiles of a device
     * @param deviceId : Integer CMS of device
     * @return Integer : List of supporting profiles
     */
    @Override
    public int[] getSupportedProfiles(int deviceId) {
        List<Integer> supportingProfiles = new ArrayList<>();
        DeviceData deviceData = mConnectionPolicyManager.getDeviceDataFromDevId(deviceId);
        if (deviceData != null) {
            supportingProfiles = deviceData.getSupportingProfiles();
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DMSI_GET_SUPPORTED_PROFILE_LIST_NULL_DEVICE);
        }
        int[] profileArray = DeviceUtility.getIntegerArray(supportingProfiles);
        String params = "id=" + deviceId + " " + Arrays.toString(profileArray);
        sLogUtility.info(DeviceManagerServiceLogIds.DMSI_GET_SUPPORTED_PROFILE_LIST, params);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getSupportedProfileList " + params);
        return profileArray;
    }

    /**
     * @brief This method invoked when wireless Android Auto projection requested from MD
     * @param deviceId : DeviceId of the projection requested device
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public void startWifiAaFromMd(int deviceId) throws RemoteException {
        sLogUtility.info(DeviceManagerServiceLogIds.DMSI_START_WIFI_AA_FROM_MD, deviceId);
        mConnectionPolicyManager.startWifiAaFromMd(deviceId);
    }

    /**
     * @brief Notify call State to DMM
     * @param isCallActive : represent Call Active state
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public void notifyCallStateToDMM(boolean isCallActive) throws RemoteException {
        sLogUtility.info(DeviceManagerServiceLogIds.DMSI_NOTIFYCALLSTATE_TO_DMM, isCallActive);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DMSI notifyCallStateToDMM : " + isCallActive);
        mConnectionPolicyManager.notifyCallStateToDmm(isCallActive);
    }

    /**
     * @brief Function used to set highlight to Menubar icon and launch DM
     * @param packageName : indicates the package name
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public void launchDeviceManager(String packageName) throws RemoteException {
        mConnectionPolicyManager.launchDeviceManager(packageName);
    }

    /**
     * @brief Function used to set DM Phone bind status
     * @param bindStatus : indicates the bind status
     * @throws RemoteException : To catch remote exception
     */
    @Override
    public void setDmPhoneBindStatus(boolean bindStatus) throws RemoteException {
        mConnectionPolicyManager.setDmPhoneBindStatus(bindStatus);
    }

    /**
     * @brief Checks current state of system
     * @return true if current system state is SLEEP/STANDBY
     */
    public boolean isSystemSleepOrStandby() {
        return mConnectionPolicyManager.isSystemSleepOrStandby();
    }

    /**
     * @brief Method to start auto-connection of projection devices
     */
    public void checkUsbConnectionStatusProjection() {
        mConnectionPolicyManager.checkUsbConnectionStatusProjection();
    }

    /**
     * @brief Function used by DMM to notify OOB pairing
     * @param startOobPairingCallback : instance of IStartOobPairingCallback
     * @param deviceId : DeviceId of the device which OOB pairing started
     */
    @Override
    public void startOobPairing(IStartOobPairingCallback startOobPairingCallback, int deviceId) throws RemoteException {
        mConnectionPolicyManager.startOoBPairing(startOobPairingCallback, deviceId);
    }

    /**
     * @brief Method to return the dnd status for connectionManagerId
     * @param deviceId : Integer connectionManagerId
     * @return boolean : Returns true if dnd is ON else false
     */
    public boolean getDeviceDndStatus(int deviceId) {
        TraceLog.entryLog();
        boolean dndStatus = false;
        DeviceData deviceData = mConnectionPolicyManager.getDeviceDataFromDevId(deviceId);
        if (deviceData != null) {
            dndStatus = deviceData.getDndStatus();
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getDndStatus DeviceData Null");
            sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_DND_STATUS_DEVICEDATA_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getDndStatus Dnd Status" + dndStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_GET_DND_STATUS_DND_STATUS, dndStatus);
        TraceLog.exitLog();
        return dndStatus;
    }
}

