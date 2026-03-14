/**
 * @file        HfpConnectionManager.java
 * @brief       Class handles HFP connection functionality
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceUtility;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.SoftReference;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @brief Class used to handle HFP connection functionality
 */
public class HfpConnectionManager {

    /**
     * Constant for repeating literal 'Device status'.
     */
    private static final String HFPCM_DEV_STATUS = "Device status";

    /**
     * Constant for repeating literal 'else mHeadSetClient '.
     */
    private static final String HFPCM_ELSE_HS_CLIENT = "else mHeadSetClient ";

    /**
     * Constant for repeating literal ' device- '.
     */
    private static final String HFPCM_DEVICE = " device- ";

    /**
     * Constant for repeating literal 'getProfileProxy() for HFP called '.
     */
    private static final String HFPCM_GPP_HFP_CALLED = "getProfileProxy() for HFP called ";

    /**
     * Constant for repeating literal 'Unhandled type'.
     */
    private static final String HFPCM_UNHANDLE_TYPE = "Unhandled type";

    /**
     * Instance of LogUtility
     */
    private static  LogUtility sLogUtility;
    /**
     * Application context instance
     */
    private final Context mContext;
    /**
     * Receiver object for listening HFP events
     */
    private final HfpEventReceiver mHfpEventReceiver;
    /**
     * Handler instance to handle broadcast messages from PbapEventReceiver
     */
    private final HfpEventHandler mHfpEventHandler;
    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IProfileConnectionStatus mProfileConnectionListener;
    /**
     * HashMap to store HFP profile connected devices
     */
    private final HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();
    /**
     * Instance to store HFP profile proxy object
     */
    private Object mHfpProfileProxy;

    /**
     * Instance of DeviceStatusManager
     */
    private DeviceStatusManager mDeviceStatusManager;

    /**
     * Instance of bluetooth profile
     */
    private BluetoothProfile mBluetoothProfile;

    /**
     * @brief Constructor
     * @param context : Application context instance
     * @param deviceConnectionListener : Listener object for transferring profile connection status
     */
    public HfpConnectionManager(Context context, IDeviceConnectionStatus deviceConnectionListener,
                                IProfileConnectionStatus profileConnectionStatus) {
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mContext = context;
        mDeviceConnectionListener = deviceConnectionListener;
        mProfileConnectionListener = profileConnectionStatus;
        mHfpEventReceiver = new HfpEventReceiver();
        mHfpEventHandler = new HfpEventHandler(this);
        mDeviceStatusManager = new DeviceStatusManager(deviceConnectionListener);
        getProfileProxy();
        registerReceiver();

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get connected HFP device list
     * @return List&lt;BluetoothDevice&gt; : list of BluetoothDevices
     */
    public List<BluetoothDevice> getConnectedDeviceList() {
        TraceLog.entryLog();
        List<BluetoothDevice> deviceList = new ArrayList<>(mConnectedDeviceMap.values());
        if (deviceList.size() > DeviceServiceConstants.DEVICE_COUNT_ONE) {
            deviceList = mDeviceConnectionListener.getSortedConnectedDeviceList(deviceList);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    " Hfp device list have only connected device");
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONLY_CONNECTED_DEVICE_IN_HFP_CONNECTED_LIST,
                    "Only connected device",
                    " Hfp device list have only connected device");
        }
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Function used to check and update the current HFP status from
     *        BluetoothHeadsetClient service.
     */
    public void updateHfpProfilesCurrentStatus() {
        TraceLog.entryLog();
        List<BluetoothDevice> connectedDevices;
        if (mBluetoothProfile != null) {
            connectedDevices = mBluetoothProfile.getConnectedDevices();
            if (connectedDevices != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " connectedDevices : " + connectedDevices);

                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECTED_DEVICES_SERVICE,
                        connectedDevices.size(),
                        "Device connectedDevices.size() : " + connectedDevices.size());

                List<BluetoothDevice> connectedDevicesListFromMap = getConnectedDeviceList();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        " connectedDevicesListFromMap : " + connectedDevicesListFromMap);

                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECTED_DEVICES_MAP,
                        connectedDevicesListFromMap.size(),
                        "Device connectedDevices.size() : "
                                + connectedDevicesListFromMap.size());
                if (connectedDevices.isEmpty() && !connectedDevicesListFromMap.isEmpty()) {
                    for (BluetoothDevice device : connectedDevicesListFromMap) {
                        updateConnectedDeviceMap(DeviceConstants.ConnectionState.DISCONNECTED, device);
                        mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_HFP,
                                DeviceConstants.ConnectionState.DISCONNECTED, device.getAddress());
                    }
                } else {
                    // Do nothing
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectedDevices is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_UPDATE_HPCS_CONNECTED_DEVICES_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBluetoothProfile is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_UPDATE_HPCS_MBLUETOOTH_PROFILE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove a device from connected device map
     * @param bluetoothDevice : Bluetooth device instance
     */
    public void removeDeviceFromMap(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        if (bluetoothDevice != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "removeDeviceFromMap :HFP " + bluetoothDevice.getAddress());
            sLogUtility.info(DeviceManagerServiceLogIds.HFP_CONN_MGR_REMOVE_DEVICE, bluetoothDevice.getAddress());
            mConnectedDeviceMap.remove(bluetoothDevice.getAddress());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get connected HFP connection map
     * @return HashMap&lt;String, BluetoothDevice&gt; : Map of BluetoothDevices
     */
    public HashMap<String, BluetoothDevice> getHfpConnectionMap() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mConnectedDeviceMap;
    }

    /**
     * @brief Function used to connect HFP profile
     * @param device : Bluetooth device object, which needs to be connected
     */
    public void connect(BluetoothDevice device) {
        TraceLog.entryLog();
        new Thread(() -> {
            if (mHfpProfileProxy != null && device != null) {
                try {
                    sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_CONNECT,
                            device.getAddress());
                    mHfpProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_CONNECT,
                            BluetoothDevice.class).invoke(mHfpProfileProxy, device);
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    TraceLog.exceptionLog("Exception in HFP profile connect()", e);
                    sLogUtility.error(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_CONNECT_EXCEPTION,
                            e.getMessage(),
                            "Exception in HFP profile connect()" + e.getMessage());
                }
            }
        }).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disconnect HFP profile
     * @param device : Bluetooth device object, which needs to be disconnected
     */
    public void disconnect(BluetoothDevice device) {
        TraceLog.entryLog();
        new Thread(() -> {
            if (mHfpProfileProxy != null && device != null) {
                try {
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_DISCONNECT,
                            device.getAddress());
                    mHfpProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_DISCONNECT,
                            BluetoothDevice.class).invoke(mHfpProfileProxy, device);
                } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                    TraceLog.exceptionLog("Exception in HFP profile disconnect()", e);
                    sLogUtility.error(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_DISCONNECT_EXCEPTION,
                            e.getMessage(),
                            "Exception in HFP profile disconnect()" + e.getMessage());
                }
            }
        }).start();
        TraceLog.exitLog();

    }


    /**
     * @brief Method to get the connected device details
     * @param deviceId : Device address
     * @return DeviceData : Instance of DeviceData contains connected device details.
     */
    public DeviceData getConnectedDeviceDetails(String deviceId) {
        TraceLog.entryLog();
        DeviceData deviceDetails = null;
        if (mDeviceStatusManager != null) {
            deviceDetails = mDeviceStatusManager.getConnectedDeviceDetails(deviceId);
            if (deviceDetails != null) {
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_DEVICE_STATUS,
                        deviceDetails.toString(),
                        HFPCM_DEV_STATUS + deviceDetails);
            } else {
                sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_GCDD_DEVICE_DETAILS_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDeviceStatusManage null");
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_GCDD_MDEVICE_STATUS_MANAGER_NULL);
        }
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, HFPCM_DEV_STATUS + deviceDetails);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_DEVICE_STATUS, deviceId,
                HFPCM_DEV_STATUS + deviceDetails);
        TraceLog.exitLog();
        return deviceDetails;
    }

    /**
     * @brief Method to get the current audio state of Audio Gateway
     * @param device : Bluetooth device
     * @return int : Current audio state of device
     */
    public int getAudioState(BluetoothDevice device) {
        TraceLog.entryLog();
        int state = DeviceServiceConstants.DEFAULT_AUDIO_STATE;

        if (mHfpProfileProxy != null && device != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Get audio state:"
                    + device.getName());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_AUDIO_STATE,
                    device.getName(),
                    "Get audio state:"
                            + device.getName());
            try {
                state = (int) mHfpProfileProxy.getClass()
                        .getMethod(DeviceServiceConstants.METHOD_GET_AUDIO_STATE, BluetoothDevice.class)
                        .invoke(mHfpProfileProxy, device);

                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Get Audio State return "
                        + state);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_AUDIO_STATE_RETURN,
                        state,
                        "Get Audio State return "
                                + state);
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog(" Get audio state", e);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_AUDIO_STATE_EXCEPTION,
                        e.getMessage(),
                        " Get audio state" + e.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "getAudioState else mHeadSetClient "
                            + mHfpProfileProxy + " device " + device);
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_GET_AS_MHFP_PROFILE_PROXY_OR_DEVICE_NULL);
        }
        TraceLog.exitLog();
        return state;
    }

    /**
     * @brief Method for connect audio channel
     * @param device : Bluetooth device
     * @return boolean : True if the operation was success otherwise false
     */
    public boolean connectAudio(BluetoothDevice device) {
        TraceLog.entryLog();
        boolean ret = false;

        if ((mHfpProfileProxy != null) && (device != null)) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connect audio :"
                    + device.getName());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECT_AUDIO,
                    device.getName(),
                    "Connect audio :"
                            + device.getName());
            try {
                ret = (boolean) mHfpProfileProxy.getClass()
                        .getMethod(DeviceServiceConstants.METHOD_CONNECT_AUDIO, BluetoothDevice.class)
                        .invoke(mHfpProfileProxy, device);

                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connect audio return "
                        + ret);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECT_AUDIO_RETURN,
                        ret,
                        "Connect audio return "
                                + ret);
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog(" Connect audio ", e);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_CONNECT_AUDIO_EXCEPTION,
                        e.getMessage(),
                        " Connect audio " + e);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, HFPCM_ELSE_HS_CLIENT
                    + mHfpProfileProxy
                    + HFPCM_DEVICE + device);
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_CA_MHFP_PROFILE_PROXY_OR_DEVICE_NULL);
        }
        TraceLog.exitLog();
        return ret;
    }

    /**
     * @brief Method for connect audio channel
     * @param device : Bluetooth device
     * @return Bundle : Details of connected devices
     */
    public Bundle getCurrentAgEvents(BluetoothDevice device) {
        TraceLog.entryLog();
        Bundle bundle = null;

        if ((mHfpProfileProxy != null) && (device != null)) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getCurrentAgEvents :"
                    + device.getName());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_CURRENT_AGEVENTS,
                    device.getName(),
                    "getCurrentAgEvents :"
                            + device.getName());
            try {
                bundle = (Bundle) mHfpProfileProxy.getClass()
                        .getMethod(DeviceServiceConstants.METHOD_GET_CURRENT_AG_EVENTS,
                                BluetoothDevice.class)
                        .invoke(mHfpProfileProxy, device);
                if (bundle != null) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getCurrentAgEvents return "
                            + bundle.toString());
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_CURRENT_AGEVENTS_RETURN,
                            bundle.toString(),
                            "getCurrentAgEvents return:"
                                    + bundle.toString());
                }
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog(" getCurrentAgEvents ", e);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_GET_CURRENT_AGEVENTS_EXCEPTION,
                        e.getMessage(),
                        " getCurrentAgEvents " + e);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, HFPCM_ELSE_HS_CLIENT
                    + mHfpProfileProxy
                    + HFPCM_DEVICE + device);
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_GET_CAGE_MHFP_PROFILE_PROXY_NULL_OR_DVC_NULL);
        }
        TraceLog.exitLog();
        return bundle;
    }


    /**
     * @brief Method for sending AT commands
     * @param device : Bluetooth device
     * @param  command : Details of AT command
     * @return boolean : AT commands return type
     */
    public boolean sendSiriEyesFreeAtCommands(BluetoothDevice device, String command) {
        TraceLog.entryLog();
        boolean result = false;
        sLogUtility.info(DeviceManagerServiceLogIds
                .DEV_MGR_SRV_SIRI_VENDOR_COMMAND, command);
        if ((mHfpProfileProxy != null) && (device != null)) {
            try {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Siri_vendor_commands" + command);
                result = (boolean) mHfpProfileProxy.getClass()
                        .getMethod(DeviceServiceConstants.METHOD_SEND_VENDOR_ATCOMMAND,
                                BluetoothDevice.class, String.class).invoke(mHfpProfileProxy, device, command);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Siri_vendor_command_result" + result);
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog(" siri_vendor_cmd_exception ", e);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_SIRI_VENDOR_COMMAND_EXCEPTION,
                        e.getMessage(),
                        " Atcommand " + e);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Siri_Ble_VendorException" + e.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, HFPCM_ELSE_HS_CLIENT
                    + mHfpProfileProxy
                    + HFPCM_DEVICE + device);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Method for disconnect audio channel
     * @param device : Bluetooth device
     * @return boolean : True if the operation was success otherwise false
     */
    public boolean disconnectAudio(BluetoothDevice device) {
        TraceLog.entryLog();
        boolean ret = false;

        if ((mHfpProfileProxy != null) && (device != null)) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Disconnect audio :"
                    + device.getName());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_DISCONNECT_AUDIO,
                    device.getName(),
                    "Disconnect audio :"
                            + device.getName());
            try {
                ret = (boolean) mHfpProfileProxy.getClass()
                        .getMethod(DeviceServiceConstants.METHOD_DISCONNECT_AUDIO, BluetoothDevice.class)
                        .invoke(mHfpProfileProxy, device);

                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Disconnect audio return "
                        + ret);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_DISCONNECT_AUDIO_RETURN,
                        ret,
                        "Disconnect audio return "
                                + ret);
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                TraceLog.exceptionLog(" Disconnect audio ", e);
                sLogUtility.error(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_DISCONNECT_AUDIO_EXCEPTION,
                        e.getMessage(),
                        " Disconnect audio " + e.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, HFPCM_ELSE_HS_CLIENT
                    + mHfpProfileProxy
                    + " device" + device);
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_DA_MHFP_PROFILE_PROXY_NULL_OR_DVC_NULL);
        }
        TraceLog.exitLog();
        return ret;
    }

    /**
     * @brief Function used to get the profile proxy object of HFP
     */
    private void getProfileProxy() {
        TraceLog.entryLog();
        final BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        HfpServiceConnection profileListener = new HfpServiceConnection();
        btAdapter.getProfileProxy(mContext, profileListener, DeviceServiceConstants.PROFILE_HFP_CLIENT);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, HFPCM_GPP_HFP_CALLED);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_CALLED_FOR_GETPROFILE_PROXY,
                HFPCM_GPP_HFP_CALLED,
                HFPCM_GPP_HFP_CALLED);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to register HFP events
     */
    private void registerReceiver() {
        TraceLog.entryLog();

        IntentFilter filter = new IntentFilter();
        filter.addAction(DeviceServiceConstants.HFP_CONNECTION_STATE_CHANGED);
        filter.addAction(DeviceServiceConstants.ACTION_AG_EVENT);
        filter.addAction(DeviceServiceConstants.ACTION_AUDIO_STATE_CHANGED);
        filter.addAction(DeviceServiceConstants.ACTION_VENDOR_SPECIFIC_HEADSETCLIENT_EVENT);
        mContext.registerReceiver(mHfpEventReceiver, filter);

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle HFP state connection changes
     */
    private void handleHfpConnectionStateChange(Intent intent) {
        TraceLog.entryLog();

        int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                DeviceConstants.ConnectionState.DISCONNECTED);
        boolean disconnectStatus = false;
        BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "HFP Connection status : " + state);
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_CONNECTION_STATUS,
                state,
                "HFP Connection status : " + state);
        if (device != null) {
            String deviceId = device.getAddress();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Dev_Name:" + device.getName());
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_HCM_HFP_STATE_DEVICE_NAME, device.getName());
            switch (state) {
                case DeviceConstants.ConnectionState.CONNECTED:
                case DeviceConstants.ConnectionState.CONNECTING:
                    boolean isRequestInQueue = mDeviceConnectionListener
                            .isDevicePresentInHfpConnectedMap(deviceId);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "isDevicePresentInHfpConnectedMap -"
                                    + isRequestInQueue
                                    + "isProjectionActive for that device -"
                                    + mDeviceConnectionListener.isProjectionActive(deviceId)
                                    + "isSameProfileProcessingInQueue for that device-"
                                    + mDeviceConnectionListener.isSameProfileProcessingInQueue(deviceId)
                                    + "isHFPProfileEnabled for that device-"
                                    + mDeviceConnectionListener.isDeviceProfileEnabled(deviceId,
                                    DeviceConstants.PROFILE_HFP));
                    // CACAQ-3992 - Disconnection behavior for non requested connected status.
                    // CACDF-50652 - HFP is not connected for third phone.
                    // if HFP is not requested from DM side
                    // & is projection is not active for same device
                    // & projection request not in progress for same device
                    // & hfp connection request not in the request queue
                    // & if any other profile is not connected to HU
                    // DM will reject the connection.
                    //If any other Projection active then need to reject unwanted HFP connection.
                    //If ecall is active, then need to reject unwanted HFP connection
                    // CACDF-90882: isRequestInQueue should have higher priority than
                    // isAnyOtherProjectionActiveOrOngoing,
                    // because even if another projection is ongoing, HFP should be allowed for pairing devices so that
                    // Wifi_AA capability will be received in time.
                    //CACDF-139457:Fix for BT phone mismanagement while in Projection
                    // HFP connection should be disconnected if projection is active
                    // and pairing is not in progress state
                    if ((!isRequestInQueue
                            && !mDeviceConnectionListener.isProjectionActive(deviceId)
                            && !mDeviceConnectionListener.isSameProfileProcessingInQueue(deviceId)
                            && !mDeviceConnectionListener.isAnyProjectionRequestOngoingForDevice(deviceId)
                            && checkEnabledOrMaxLimitReached(deviceId))
                            || (mDeviceConnectionListener.isAnyOtherProjectionActiveOrOngoing(deviceId)
                            && !mDeviceConnectionListener.getPairingProgress())
                            || mDeviceConnectionListener.getIsECallInProgress()) {

                        mDeviceConnectionListener.forceDisconnectProfile(deviceId, DeviceServiceConstants
                                .PROFILE_TYPE_HFP);
                        disconnectStatus = true;
                    }
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                            "Disconnect status of HFP: -" + disconnectStatus);
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_DISCONNECTION_STATUS, disconnectStatus);
                    // CACDF-70469 : Connected device map for HFP should be properly updated
                    // irrespective of the disconnnection status
                    updateConnectedDeviceMap(state, device);
                    if (!disconnectStatus) {
                        mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_HFP,
                                state, device.getAddress());
                    }
                    break;
                case DeviceConstants.ConnectionState.DISCONNECTING:
                    updateConnectedDeviceMap(state, device);
                    mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_HFP,
                            state, device.getAddress());
                    break;
                case DeviceConstants.ConnectionState.DISCONNECTED:
                    mDeviceConnectionListener.removeDeviceFromHfpMap(deviceId);
                    updateConnectedDeviceMap(state, device);
                    mProfileConnectionListener.onProfileStatusChanged(DeviceConstants.PROFILE_HFP,
                            state, deviceId);
                    break;
                default:
                    TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                            "Unhandled HFP connection state : " + state);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_UNHANDLED_HFP_CONNECTION_STATE,
                            state,
                            "Unhandled HFP connection state : " + state);
                    break;
            }
        } else {
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Device is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_H_HFP_CSC_HFP_DEVICE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @breif Method to check whether Max limit is reached Or Enabled connection
     * @param deviceId : represents the device.
     * @return return true, if this is a valid connection.
     */
    private boolean checkEnabledOrMaxLimitReached(String deviceId) {
        //fix for CACDF-62588
        //if any other profile is already connected and  if max limit is not reached and enable
        // status is true.then DM can accept the connection
        return (mDeviceConnectionListener.isMaximumHfpConnected()
                || !mDeviceConnectionListener.isEnabledAndValidConnection(deviceId, DeviceConstants.PROFILE_HFP));
    }

    /**
     * @brief Function used to updated HFP profile connected device list
     *        based on its connection state
     * @param state : Current connection state of HFP profile
     * @param device : Bluetooth device object
     */
    private void updateConnectedDeviceMap(int state, BluetoothDevice device) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_UPDATE_CONNECTION_STATE, state);
        if (device != null) {
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_HCM_UCDM_DEVICE_ID, device.getAddress());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connected_Map_Dev_Id" + device.getAddress());
            if (state == DeviceConstants.ConnectionState.CONNECTED) {
                mConnectedDeviceMap.put(device.getAddress(), device);
                // on connected status, clear the request map.
                mDeviceConnectionListener.removeDeviceFromHfpMap(device.getAddress());
            } else {
                mConnectedDeviceMap.remove(device.getAddress());
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device : Null");
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_UCDM_DEVICE_NULL);
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_HCM_UCDM_HFP_CMAP_DEV_IDS,
                this.mConnectedDeviceMap.keySet().toString());
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectedDeviceMap Count: "
                + mConnectedDeviceMap.size());
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_HCM_UCDM_COUNT, mConnectedDeviceMap.size());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove device status details from map
     * @param deviceId deviceId
     */
    public void removeDeviceStatusMapEntry(String deviceId) {
        TraceLog.entryLog();
        if (mDeviceStatusManager != null) {
            mDeviceStatusManager.removeDeviceFromStatusMap(deviceId);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDeviceStatusManager : Null");
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_REM_DEV_STS_MGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the HFP connected BluetoothDevice list from BT stack
     * @return List&lt;BluetoothDevice&gt; : List of BluetoothDevice objects
     */
    public List<BluetoothDevice> initializeConnectedDeviceList() {
        TraceLog.entryLog();
        List<BluetoothDevice> connectedDevices = null;

        if (mBluetoothProfile != null) {
            connectedDevices = mBluetoothProfile.getConnectedDevices();
            if (connectedDevices != null && !connectedDevices.isEmpty()) {
                for (BluetoothDevice device : connectedDevices) {
                    if (mDeviceConnectionListener.isDeviceProfileEnabled(device.getAddress(),
                            DeviceConstants.PROFILE_HFP)
                            && !mDeviceConnectionListener.isChargeOnlyModeEnabled(device.getAddress())) {
                        mConnectedDeviceMap.put(device.getAddress(), device);
                        mProfileConnectionListener
                                .onProfileStatusChanged(DeviceConstants.PROFILE_HFP,
                                        BluetoothProfile.STATE_CONNECTED, device.getAddress());
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device Name "
                                + device.getName());
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_INTIALIZE_CONNECTED_DEVICE,
                                device.getName(),
                                "device Name "
                                        + device.getName());
                        Bundle bundle = getCurrentAgEvents(device);
                        notifyAgEventsChange(bundle, device);
                    } else {
                        disconnect(device);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectedDevices is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_ICDL_CONNECTED_DEVICES_NULL);
            }

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "HFP Profile connected devices : " + mConnectedDeviceMap.size());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_CONNECTED_DEVICES,
                    mConnectedDeviceMap.size(),
                    "HFP Profile connected devices : " + mConnectedDeviceMap.size());
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBluetoothProfile is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_ICDL_MBLUETOOTH_PROFILE_NULL);
        }

        TraceLog.exitLog();
        return connectedDevices;
    }

    /**
     * @brief Method for notify connected device details.
     * @param intent : The intent being received
     */
    private void notifyDeviceDetailsChange(Intent intent) {
        TraceLog.entryLog();

        if (mDeviceStatusManager != null) {
            mDeviceStatusManager.notifyDeviceDetailsChange(intent);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDeviceStatusManager: Null");
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_NDDC_MDEVICE_STATUS_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify connected device details.
     * @param bundle : Details of connected devices
     */
    private void notifyAgEventsChange(Bundle bundle, BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();

        if (mDeviceStatusManager != null) {
            mDeviceStatusManager.notifyAgEventsChange(bundle, bluetoothDevice);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mDeviceStatusManager: Null");
            sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_NAEC_MDEVICE_STATUS_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify Hfp connection status.
     * @param intent : The intent being received
     */
    private void notifyHfpconnectionChanged(Intent intent) {
        TraceLog.entryLog();

        BluetoothDevice device = intent
                .getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
        Bundle bundle = getCurrentAgEvents(device);
        notifyAgEventsChange(bundle, device);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying audio state changes.
     * @param device : Bluetooth device
     * @param state : Current audio state of device
     */
    private void notifyAudioStateChanged(BluetoothDevice device, int state) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceServiceConstants.KEY_NOTIFY_AUDIO_STATE_CHANGED_STATE, state);
        bundle.putString(DeviceServiceConstants.KEY_NOTIFY_AUDIO_STATE_CHANGED_DEVICE_ADDRESS,
                device.getAddress());
        mDeviceConnectionListener.notifyBroadCastCallbacks(DeviceServiceConstants
                .NOTIFY_AUDIO_STATE_CHANGED, bundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from HfpEventReceiver
     */
    private static class HfpEventHandler extends Handler {
        /**
         * SoftReference for HfpConnectionManager instance
         */
        private final SoftReference<HfpConnectionManager> mHfpConnectionManager;

        /**
         * @brief Constructor
         * @param hfpConnectionManager : HfpConnectionManager instance
         */
        public HfpEventHandler(HfpConnectionManager hfpConnectionManager) {
            mHfpConnectionManager = new SoftReference<>(hfpConnectionManager);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();

            HfpConnectionManager hfpConnectionManagerInstance = mHfpConnectionManager.get();

            if (hfpConnectionManagerInstance == null) {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG,
                        "HfpConnectionManager instance is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.HFP_CM_HM_HFP_CONNECTION_MANAGER_NULL);
                return;
            }

            int type = msg.what;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HANDLE_MESSAGE_TYPE,
                    type,
                    "type = " + type);

            if (type == DeviceServiceConstants.HFP_CONNECTION_CHANGED) {
                hfpConnectionManagerInstance.handleHfpConnectionStateChange((Intent) msg.obj);
            } else {
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, HFPCM_UNHANDLE_TYPE);
                sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_UNHANDLE_MESSAGE_TYPE,
                        HFPCM_UNHANDLE_TYPE,
                        HFPCM_UNHANDLE_TYPE);
            }

            TraceLog.exitLog();
        }
    }

    /**
     * @brief ServiceConnection class for HFP profile
     */
    private class HfpServiceConnection implements BluetoothProfile.ServiceListener {

        /**
         * @brief Called to notify the client when the proxy object has been
         *        connected to the service.
         * @param profile : FIELD_HEADSET_CLIENT profile
         * @param proxy : proxy object
         */
        @Override
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            TraceLog.entryLog();

            mHfpProfileProxy = proxy;
            mBluetoothProfile = proxy;
            initializeConnectedDeviceList();

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "HFP Profile proxy obtained : "
                    + mHfpProfileProxy.toString());
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HFP_PROFILE_PROXY_OBTAINED,
                    mHfpProfileProxy.toString(),
                    "HFP Profile proxy obtained : "
                            + mHfpProfileProxy.toString());
            mDeviceConnectionListener.onHfpProxyObtained();
            TraceLog.exitLog();
        }

        /**
         * @brief Called to notify the client that this proxy object has been
         *        disconnected from the service.
         * @param profile : FIELD_HEADSET_CLIENT profile
         */
        @Override
        public void onServiceDisconnected(int profile) {
            TraceLog.entryLog();
            TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "onServiceDisconnected");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_HFP_CONNECTION_MANAGER_SERVICE_DISCONNECTED,
                    "onServiceDisconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Receiver class used to handle HFP profile events
     */
    private class HfpEventReceiver extends BroadcastReceiver {

        /**
         * @brief Constructor of HfpEventReceiver class
         */
        public HfpEventReceiver() {
            super();
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method receives HFP events
         * @param context : The Context in which the receiver is running.
         * @param intent : The Intent being received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();

            if (context != null && intent != null) {
                String action = intent.getAction();
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_INTENT,
                        intent.toString(),
                        "Intent :" + intent);
                TraceLog.qLog(Log.WARN, DeviceServiceConstants.TAG, "Siri_vendor_intent" + action);
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Siri_device : " + device);
                if (action != null) {
                    sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_ACTION, action);

                    switch (action) {
                        case DeviceServiceConstants.HFP_CONNECTION_STATE_CHANGED:
                            mHfpEventHandler.sendMessage(mHfpEventHandler
                                    .obtainMessage(DeviceServiceConstants
                                            .HFP_CONNECTION_CHANGED, intent));
                            notifyHfpconnectionChanged(intent);
                            break;

                        case DeviceServiceConstants.ACTION_AG_EVENT:
                            notifyDeviceDetailsChange(intent);
                            break;

                        case DeviceServiceConstants.ACTION_AUDIO_STATE_CHANGED:
                            handleAudioStateChanged(intent);
                            break;

                        case DeviceServiceConstants.ACTION_VENDOR_SPECIFIC_HEADSETCLIENT_EVENT:
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Siri_vendor_response"
                                    + intent.getStringExtra(DeviceServiceConstants
                                    .ACTION_VENDOR_SPECIFIC_HEADSETCLIENT_EVENT));
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Siri_vendor_response_eventcode"
                                    + intent.getStringExtra(DeviceServiceConstants.EXTRA_VENDOR_EVENT_CODE));
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Siri_vendor_response_event_fullargs"
                                    + intent.getStringExtra(DeviceServiceConstants.EXTRA_VENDOR_EVENT_FULL_ARGS));
                            String eventresponse = intent.getStringExtra(DeviceServiceConstants
                                    .EXTRA_VENDOR_EVENT_FULL_ARGS);
                            String eventcode = intent
                                    .getStringExtra(DeviceServiceConstants.EXTRA_VENDOR_EVENT_CODE);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_SIRI_VENDOR_EVENT_CODE, eventcode);
                            sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_SIRI_VENDOR_EVENT_RESPONSE, eventresponse);
                            if (eventresponse != null && eventcode != null) {
                                if (eventcode.equals(DeviceConstants.SIRI_XAMPL)) {
                                    boolean siriAvaialable
                                            = eventresponse.contains(DeviceConstants.SIRI_AVAILABLE_STATUS);
                                    if (siriAvaialable) {
                                        mDeviceConnectionListener.initializeSiriEnableAtCommand(device);
                                    }
                                } else if (eventcode.equals(DeviceConstants.SIRI_APLSIRI)) {
                                    switch (eventresponse) {
                                        case DeviceConstants.SIRI_ENABLED:
                                            mDeviceConnectionListener.initializeSiriEyeFreeAtCommand(device);
                                            mDeviceConnectionListener
                                                    .notifySiriAvaialbleOrNot(device, DeviceConstants.SIRI_STATUS_TRUE);
                                            break;
                                        case DeviceConstants.SIRI_DISABLED:
                                        case DeviceConstants.SIRI_NOT_SUPPORTED:
                                            mDeviceConnectionListener
                                                    .notifySiriAvaialbleOrNot(
                                                            device, DeviceConstants.SIRI_STATUS_FALSE);
                                            break;
                                        default:
                                            //Do nothing
                                            break;
                                    }
                                } else {
                                    //Do nothing.
                                }
                            }
                            break;
                        default:
                            sLogUtility.warn(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_UNHANDLED_EVENT,
                                    "Unhandled Event",
                                    "Unhandled Event");
                            break;
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Action : Null");
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_ACTION_NULL,
                            "Action is null");
                }
            } else {
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_ONRECEIVE_INTENT_NULL,
                        "Intent is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle audio State Changed
         * @param intent : Instance of Intent from onreceive method
         */
        private void handleAudioStateChanged(Intent intent) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "ACTION_AUDIO_STATE_CHANGED");
            BluetoothDevice device = intent
                    .getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "state " + state);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_HFP_CONNECTION_MANAGER_HANDLE_AUDIO_STATE,
                    state,
                    "state " + state);
            notifyAudioStateChanged(device, state);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to re-get the profile proxy object of HFP
     */
    public void getProfileProxyWhenBtOn() {
        TraceLog.entryLog();
        if (mHfpProfileProxy != null) {
            getProfileProxy();
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_HFP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to close the profile proxy object of Avrcp
     */
    public void closeProfileProxy() {
        TraceLog.entryLog();
        if (mHfpProfileProxy != null) {
            DeviceUtility.closeProfileProxy(mHfpProfileProxy, DeviceServiceConstants.PROFILE_HFP_CLIENT);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_HFP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }
}
