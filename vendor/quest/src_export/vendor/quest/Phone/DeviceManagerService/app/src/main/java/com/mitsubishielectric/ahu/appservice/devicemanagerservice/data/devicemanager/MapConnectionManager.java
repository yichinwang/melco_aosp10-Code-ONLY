/**
 * @file        MapConnectionManager.java
 * @brief       Class handles MAP connection functionality
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceUtility;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/**
 * @brief Class used to handle MAP connection functionality
 */
public class MapConnectionManager {

    /**
     * Constant for repeating literal 'Map profile  : '.
     */
    private static final String MCM_MAP_PROFILE = "Map profile  : ";

    /**
     * Constant for repeating literal 'State Disconnecting.'.
     */
    private static final String MCM_STATE_DISCONN = "State Disconnecting.";

    /**
     * Constant for repeating literal 'Unhandled state'.
     */
    private static final String MCM_UNHNDLED_STATE = "Unhandled state";

    /**
     * Constant for repeating literal 'PendingMessageList : '.
     */
    private static final String MCM_PMSG_LIST = "PendingMessageList : ";

    /**
     * Constant for repeating literal 'mPendingMessageMap : Item removed'.
     */
    private static final String MCM_PMM_ITEM_RMV = "mPendingMessageMap : Item removed";

    /**
     * Constant for repeating literal 'Unhandled type'.
     */
    private static final String MCM_UNHNDLD_TYPE = "Unhandled type";

    /**
     * Constant for repeating literal 'Unhandled Event'.
     */
    private static final String MCM_UNHNDLD_EVENT = "Unhandled Event";

    /**
     * Instance of LogUtility
     */
    private static  LogUtility sLogUtility;

    /**
     * Application context instance
     */
    private final Context mContext;

    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IDeviceConnectionStatus mDeviceConnectionListener;

    /**
     * Instance of IDeviceConnectionStatus to notify profile connection change
     */
    private final IProfileConnectionStatus mProfileConnectionListener;

    /**
     * Receiver object for listening MAP events
     */
    private final MapEventReceiver mMapEventReceiver;

    /**
     * Handler instance to handle broadcast messages from MapEventReceiver
     */
    private final MapEventHandler mMapEventHandler;

    /**
     * HashMap to store MAP profile connected devices
     */
    private final HashMap<String, BluetoothDevice> mConnectedDeviceMap = new HashMap<>();

    /**
     * HashMap to store pending message requests
     */
    private final HashMap<String, ArrayList<Intent>> mPendingMessageMap = new HashMap<>();

    /**
     * Instance to store MAP profile proxy object
     */
    private Object mMapProfileProxy;

    /**
     * Instance of bluetooth profile
     */
    private BluetoothProfile mBluetoothProfile;

    /**
     * @brief Constructor
     * @param context : Application context instance
     * @param deviceConnectionListener : Listener object for transferring profile connection status
     */
    public MapConnectionManager(Context context, IDeviceConnectionStatus deviceConnectionListener,
                                IProfileConnectionStatus profileConnectionStatus) {
        TraceLog.entryLog();
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mContext = context;
        mDeviceConnectionListener = deviceConnectionListener;
        mProfileConnectionListener = profileConnectionStatus;
        mMapEventReceiver = new MapEventReceiver();
        mMapEventHandler = new MapEventHandler(this);
        getProfileProxy();
        registerReceiver();

        TraceLog.exitLog();
    }


    /**
     * @brief Method used to register MAP events
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter filter = new IntentFilter();
        filter.addAction(DeviceServiceConstants.MAP_CONNECTION_STATE_CHANGED);
        filter.addAction(DeviceServiceConstants.ACTION_AUTO_REPLY_SEND_MESSAGE);
        mContext.registerReceiver(mMapEventReceiver, filter);

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the profile proxy object of MAP
     */
    private void getProfileProxy() {
        TraceLog.entryLog();
        final BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        MapServiceConnection profileListener = new MapServiceConnection();
        int mapClientProfile = DeviceServiceConstants.PROFILE_MAP_CLIENT;
        btAdapter.getProfileProxy(mContext, profileListener, mapClientProfile);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "getProfileProxy : "
                + mapClientProfile);
        sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_MAP_CONNECTION_MANAGER_GET_PROFILE_PROXY,
                mapClientProfile,
                "getProfileProxy : "
                        + mapClientProfile);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to connect MAP profile
     * @param device : Bluetooth device object, which needs to be connected
     */
    public void connect(@Nullable BluetoothDevice device) {

        TraceLog.entryLog();
        new Thread(() -> {
            if (mMapProfileProxy != null && device != null) {
                try {
                    mMapProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_CONNECT,
                            BluetoothDevice.class).invoke(mMapProfileProxy, device);
                } catch (IllegalAccessException | InvocationTargetException
                        | NoSuchMethodException exception) {
                    TraceLog.exceptionLog("Exception in MAP profile connect()", exception);
                    sLogUtility.error(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_MAP_PROFILE_CONNECT_EXCEPTION,
                            exception.getMessage(),
                            "Exception in MAP profile connect()" + exception.getMessage());
                }
            }
        }).start();


        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disconnect Message Access Profile
     * @param device : Bluetooth device object, which needs to be disconnected
     */
    public void disconnect(@Nullable BluetoothDevice device) {
        TraceLog.entryLog();
        new Thread(() -> {
            if (mMapProfileProxy != null && device != null) {
                try {
                    mMapProfileProxy.getClass().getMethod(DeviceServiceConstants.METHOD_DISCONNECT,
                            BluetoothDevice.class).invoke(mMapProfileProxy, device);
                } catch (IllegalAccessException | InvocationTargetException
                        | NoSuchMethodException exception) {
                    TraceLog.exceptionLog("Exception in MAP profile disconnect()", exception);
                    sLogUtility.error(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_MAP_PROFILE_DISCONNECT_EXCEPTION,
                            exception.getMessage(),
                            "Exception in MAP profile disconnect()" + exception.getMessage());
                }
            }
        }).start();

        TraceLog.exitLog();

    }

    /**
     * @brief Method used to send message to a number
     * @param intent : The Intent being received.
     * @return boolean : True if the message is enqueued, false on error
     */
    private boolean sendMessage(@Nullable Intent intent) {
        TraceLog.entryLog();

        boolean messageStatus = false;
        if (mMapProfileProxy != null && intent != null && intent.getExtras() != null) {
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_INTENT,
                    intent.toString());
            Bundle extras = intent.getExtras();
            String deviceId = extras.getString(DeviceServiceConstants.EXTRA_DEVICE_ADDRESS);
            String number = extras.getString(DeviceServiceConstants.EXTRA_TEL_NUMBER);
            String message = extras.getString(DeviceServiceConstants.EXTRA_MESSAGE);

            BluetoothDevice device = getDeviceFromId(deviceId);

            if (device != null && number != null && message != null) {

                try {

                    Uri uri = Uri.fromParts(DeviceServiceConstants.MESSAGE_SCHEME,
                            number, null);
                    Method method = mMapProfileProxy.getClass()
                            .getMethod(DeviceServiceConstants.METHOD_SEND_MESSAGE,
                                    BluetoothDevice.class,
                                    Uri[].class,
                                    String.class,
                                    PendingIntent.class,
                                    PendingIntent.class);
                    messageStatus = (boolean) method.invoke(mMapProfileProxy,
                            device, new Uri[]{uri}, message, null, null);

                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "SendMessageStatus : "
                            + messageStatus);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_STATUS,
                            messageStatus,
                            "SendMessageStatus : "
                                    + messageStatus);

                } catch (IllegalAccessException | InvocationTargetException
                        | NoSuchMethodException exception) {
                    TraceLog.exceptionLog("Exception", exception);
                }

            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceId : " + deviceId
                        + "number : " + number + "message : " + message);
                sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_SM_DEVICE_OR_NUMBER_OR_MESSAGE_NULL);
            }

        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_SM_INTENT_NULL);
        }
        TraceLog.exitLog();
        return messageStatus;
    }

    /**
     * @brief Function used to get connected MAP device list
     * @return List&lt;BluetoothDevice&gt; : list of BluetoothDevices
     */
    public List<BluetoothDevice> getConnectedDeviceList() {
        TraceLog.entryLog();

        List<BluetoothDevice> deviceList = new ArrayList<>(mConnectedDeviceMap.values());

        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Method to remove a device from connected device map
     * @param bluetoothDevice : Bluetooth device instance
     */
    public void removeDeviceFromMap(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        mConnectedDeviceMap.remove(bluetoothDevice.getAddress());
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the MAP connected BluetoothDevice list from BT stack
     * @return List&lt;BluetoothDevice&gt; : List of BluetoothDevice objects
     */
    @Nullable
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
                                .onProfileStatusChanged(DeviceConstants.PROFILE_MAP,
                                        BluetoothProfile.STATE_CONNECTED, device.getAddress());
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "device Name "
                                + device.getName());
                        sLogUtility.info(DeviceManagerServiceLogIds
                                        .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_DEVICE_NAME,
                                device.getName(),
                                "device Name "
                                        + device.getName());
                    } else {
                        disconnect(device);
                    }
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mConnectedDeviceMap : "
                        + mConnectedDeviceMap.size());
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_CONNECTED_DEVICE_SIZE,
                        mConnectedDeviceMap.size(),
                        "mConnectedDeviceMap : "
                                + mConnectedDeviceMap.size());
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectedDevices is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_ICDL_CONNECTED_DEVICES_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mBluetoothProfile is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_ICDL_MBLUETOOTH_PROFILE_NULL);
        }

        TraceLog.exitLog();
        return connectedDevices;
    }

    /**
     * @brief Function used to handle MAP state connection changes
     */
    private void handleMapConnectionStateChange(@Nullable Intent intent) {
        TraceLog.entryLog();

        if (intent != null) {
            int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE,
                    DeviceConstants.ConnectionState.DISCONNECTED);

            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "handleMapConnectionStateChange :"
                    + state);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_HANDLE_MAP_CONNECTION_STATE,
                    state,
                    "handleMapConnectionStateChange :"
                            + state);

            switch (state) {
                case DeviceConstants.ConnectionState.CONNECTED:
                    handleConnectedMapConnectionStateChange(state, device);
                    break;
                case DeviceConstants.ConnectionState.DISCONNECTED:
                    notifyProfileStatusChanged(device, DeviceConstants.PROFILE_MAP, state);
                    removePendingMessagesFromMap(device);
                    break;
                case DeviceConstants.ConnectionState.DISCONNECTING:
                    removePendingMessagesFromMap(device);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, MCM_MAP_PROFILE
                            + MCM_STATE_DISCONN);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_HANDLE_MAP_PROFILE,
                            MCM_STATE_DISCONN,
                            MCM_MAP_PROFILE
                                    + MCM_STATE_DISCONN);
                    break;
                default:
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, MCM_UNHNDLED_STATE);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_UNHANDLED_STATE,
                            MCM_UNHNDLED_STATE,
                            MCM_UNHNDLED_STATE);
                    break;
            }


        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Intent is null : "
                    + intent);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Connected Map Connection State Change
     * @param state : Connection State
     * @param device : Bluetooth device object
     */
    private void handleConnectedMapConnectionStateChange(int state, BluetoothDevice device) {
        TraceLog.entryLog();
        if (!mPendingMessageMap.isEmpty()) {
            SendMessageAsyncTask sendMessageAsyncTask = new SendMessageAsyncTask();
            sendMessageAsyncTask.execute(device);
        }
        notifyProfileStatusChanged(device, DeviceConstants.PROFILE_MAP, state);
        disconnect(device);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify profile status changes
     * @param device : BluetoothDevice
     * @param profileMap : Profile type
     * @param state : Connection state
     */
    private void notifyProfileStatusChanged(@Nullable BluetoothDevice device,
                                            int profileMap, int state) {
        TraceLog.entryLog();
        if (device != null) {
            updateConnectedDeviceMap(state, device);
            mProfileConnectionListener.onProfileStatusChanged(profileMap,
                    state, device.getAddress());
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, MCM_MAP_PROFILE
                    + state);
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_MAP_PROFILE_STATE,
                    state,
                    MCM_MAP_PROFILE
                            + state);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_NPSC_DEVICE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Class AsyncTask used to send message
     */
    private class SendMessageAsyncTask extends AsyncTask<BluetoothDevice, Void, Void> {

        /**
         * @brief This method contains the code which is executed before the
         *        background processing starts
         */
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "SendMessageAsyncTask onPreExecute");
        }

        /**
         * @brief Method used to send messages from mPendingMessageMap
         * @param params : Array of BluetoothDevice
         */
        @Override
        protected Void doInBackground(BluetoothDevice...params) {

            if (params != null
                    && params.length > DeviceServiceConstants.DEFAULT_ARRAY_INDEX) {

                sendMessagesFromMap(params[DeviceServiceConstants.DEFAULT_ARRAY_INDEX]);

                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "SendMessageAsyncTask doInBackground");
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_DO_IN_BACKGROUND,
                        "doInBackground",
                        "SendMessageAsyncTask doInBackground");
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Bluetooth device is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_DIB_BLUETOOTH_DEVICE);
            }
            return null;
        }

        /**
         * @brief This method is called after doInBackground method completes processing
         * @param result : Result from doInBackground method
         */
        @Override
        protected void onPostExecute(Void result) {
            super.onPostExecute(result);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "SendMessageAsyncTask onPostExecute");
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_ON_POST_EXECUTE,
                    "onPostExecute",
                    "SendMessageAsyncTask onPostExecute");
        }
    }

    /**
     * @brief method used to send messages from  mPendingMessageMap
     * @param device : Bluetooth device
     */
    private void sendMessagesFromMap(@Nullable BluetoothDevice device) {
        TraceLog.entryLog();

        if (device != null) {
            String deviceId = device.getAddress();
            ArrayList<Intent> pendingMessageList = mPendingMessageMap.get(deviceId);

            if (pendingMessageList != null && !pendingMessageList.isEmpty()) {
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_PENDING_MSG_LIST_SIZE,
                        pendingMessageList.size(),
                        MCM_PMSG_LIST
                                + pendingMessageList.size());

                Iterator<Intent> intentIterator = pendingMessageList.iterator();
                while (intentIterator.hasNext()) {
                    Intent intent = intentIterator.next();

                    boolean sendMessageStatus = sendMessage(intent);
                    pendingMessageList.remove(intent);

                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "sendMessage status : "
                            + sendMessageStatus);
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_FROM_MAP_STATUS,
                            sendMessageStatus,
                            "sendMessage status : "
                                    + sendMessageStatus);

                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, MCM_PMSG_LIST
                            + pendingMessageList.size());
                    sLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_PENDING_MSG_LIST,
                            pendingMessageList.size(),
                            MCM_PMSG_LIST
                                    + pendingMessageList.size());
                }

                if (pendingMessageList.isEmpty()) {
                    mPendingMessageMap.remove(deviceId);
                } else {
                    mPendingMessageMap.put(deviceId, pendingMessageList);
                }
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "PendingMessageMap : "
                        + mPendingMessageMap.size());
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SEND_MESSAGE_PENDING_MSG_MAP_SIZE,
                        mPendingMessageMap.size(),
                        "PendingMessageMap : "
                                + mPendingMessageMap.size());
            } else {

                sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_SMFM_PENDING_MESSAGE_LIST_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device is null : ");
            sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_SMFM_DEVICE_NULL);

        }

        TraceLog.exitLog();

    }

    /**
     * @brief Function used to get connected MAP connection map
     * @return HashMap&lt;String, BluetoothDevice&gt; : Map of BluetoothDevices
     */
    public HashMap<String, BluetoothDevice> getMapConnectionMap() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mConnectedDeviceMap;
    }

    /**
     * @brief Method used to remove pending messages from mPendingMessageMap
     * @param bluetoothDevice : BluetoothDevice
     */
    public void removePendingMessagesFromMap(BluetoothDevice bluetoothDevice) {
        TraceLog.entryLog();
        if (bluetoothDevice != null) {
            String deviceId = bluetoothDevice.getAddress();
            if (!mPendingMessageMap.isEmpty() && mPendingMessageMap.containsKey(deviceId)) {
                mPendingMessageMap.remove(bluetoothDevice.getAddress());
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        MCM_PMM_ITEM_RMV);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_REMOVE_MESSAGE_PENDING_MSG,
                        MCM_PMM_ITEM_RMV,
                        MCM_PMM_ITEM_RMV);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mPendingMessageMap : "
                        + mPendingMessageMap.size() + "device :  " + bluetoothDevice.getName());
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_REMOVE_MESSAGE_PENDING_DEVICE,
                        bluetoothDevice.getName(),
                        "device :  " + bluetoothDevice.getName());
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Device is null : ");
            sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_RPMFM_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to updated MAP profile connected device list
     *        based on its connection state
     * @param state : Current connection state of MAP profile
     * @param device : Bluetooth device object
     */
    private void updateConnectedDeviceMap(int state, BluetoothDevice device) {
        TraceLog.entryLog();

        if (device != null) {

            if (state == DeviceConstants.ConnectionState.CONNECTED) {
                mConnectedDeviceMap.put(device.getAddress(), device);
            } else {
                mConnectedDeviceMap.remove(device.getAddress());
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for add message request to a map
     * @param intent : Intent being received
     */
    private void addToPendingMessageMap(@Nullable Intent intent) {
        TraceLog.entryLog();
        String deviceId = extractDeviceIdFromIntent(intent);
        if (intent != null && deviceId != null) {
            ArrayList<Intent> pendingMessageList = mPendingMessageMap.get(deviceId);
            if (pendingMessageList == null) {
                pendingMessageList = new ArrayList<>();
            }
            pendingMessageList.add(intent);
            mPendingMessageMap.put(deviceId, pendingMessageList);
            BluetoothDevice device = getDeviceFromId(deviceId);
            if (device != null) {
                if (mDeviceConnectionListener.getConnectionStatus(device.getAddress(),
                        DeviceConstants.PROFILE_MAP) == BluetoothProfile.STATE_CONNECTED) {
                    SendMessageAsyncTask sendMessageAsyncTask = new SendMessageAsyncTask();
                    sendMessageAsyncTask.execute(device);
                } else {
                    connect(getDeviceFromId(deviceId));
                }
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "intent : "
                    + intent + "deviceId :" + deviceId);
            sLogUtility.warn(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_ADD_TO_PENDING_MESSAGE_DEVICE_ID,
                    deviceId,
                    "deviceId :" + deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for extract deviceId from Intent
     * @param intent : Intent being received
     * @return boolean : deviceId
     */
    @Nullable
    private String extractDeviceIdFromIntent(@Nullable Intent intent) {
        TraceLog.entryLog();
        String deviceId = null;
        if (intent != null) {
            Bundle extras = intent.getExtras();
            if (extras != null) {
                deviceId = extras.getString(DeviceServiceConstants.EXTRA_DEVICE_ADDRESS);
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Bundle extras is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_EDIFL_BUNDLE_EXTRAS_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "intent is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_EDIFL_INTENT_NULL);
        }
        TraceLog.exitLog();
        return deviceId;
    }

    /**
     * @brief Function used to get device object from device id
     * @param deviceId : Bluetooth device ID
     * @return BluetoothDevice: Instance of BluetoothDevice
     */
    @Nullable
    private BluetoothDevice getDeviceFromId(String deviceId) {
        TraceLog.entryLog();

        BluetoothDevice device = null;
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter != null) {
            device = bluetoothAdapter.getRemoteDevice(deviceId);
        }
        TraceLog.exitLog();
        return device;
    }

    /**
     * @brief Handler class to handle events from MapEventReceiver
     */
    private static class MapEventHandler extends Handler {
        /**
         * WeakReference for MapConnectionManager instance
         */
        private final WeakReference<MapConnectionManager> mMapConnectionManager;

        /**
         * @brief Constructor
         * @param mapConnectionManager : MapConnectionManager instance
         */
        public MapEventHandler(MapConnectionManager mapConnectionManager) {
            mMapConnectionManager = new WeakReference<>(mapConnectionManager);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();

            MapConnectionManager mapConnectionManagerInstance = mMapConnectionManager.get();

            if (mapConnectionManagerInstance == null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "MapConnectionManager"
                        + " instance is null");
                sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_HM_INSTANCE_NULL);
                return;
            }

            int type = msg.what;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_HANDLE_MESSAGE_TYPE,
                     type,
                    "type = " + type);

            switch (type) {
                case DeviceServiceConstants.MAP_CONNECTION_CHANGED:
                    mapConnectionManagerInstance.handleMapConnectionStateChange((Intent) msg.obj);
                    break;

                case DeviceServiceConstants.SEND_AUTO_REPLY_MESSAGE:
                    mapConnectionManagerInstance.addToPendingMessageMap((Intent) msg.obj);
                    break;

                default:
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, MCM_UNHNDLD_TYPE);
                    sLogUtility.warn(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_HANDLE_MESSAGE_UNHANDLED_TYPE,
                            MCM_UNHNDLD_TYPE,  MCM_UNHNDLD_TYPE);
                    break;
            }

            TraceLog.exitLog();
        }
    }

    /**
     * @brief ServiceConnection class for Message Access Profile
     */
    private class MapServiceConnection implements BluetoothProfile.ServiceListener {

        /**
         * @brief Called to notify the client when the proxy object
         *        has been connected to the service.
         * @param profile : FIELD_MAP_CLIENT profile
         * @param proxy : proxy object
         */
        @Override
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            TraceLog.entryLog();
            mMapProfileProxy = proxy;
            mBluetoothProfile = proxy;
            initializeConnectedDeviceList();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "MAP profile onServiceConnected : "
                    + proxy);
            sLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_MAP_PROFILE_ON_SERVICE_CONNECTED,
                    proxy.toString(),
                    "MAP profile onServiceConnected : "
                            + proxy);
            TraceLog.exitLog();

        }

        /**
         * @brief Called to notify the client that this proxy
         *        object has been disconnected from the service.
         * @param profile : FIELD_MAP_CLIENT profile
         */
        @Override
        public void onServiceDisconnected(int profile) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onServiceDisconnected");
            sLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_MAP_CONNECTION_MANAGER_SERVICE_DISCONNECTED,
                    "onServiceDisconnected");
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Receiver class used to handle Message Access Profile events
     */
    private class MapEventReceiver extends BroadcastReceiver {

        /**
         * @brief Constructor of MAPEventReceiver class
         */
        public MapEventReceiver() {
            super();
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method receives MAP events
         * @param context : The Context in which the receiver is running.
         * @param intent : The Intent being received.
         */
        @Override
        public void onReceive(@Nullable Context context, @Nullable Intent intent) {
            TraceLog.entryLog();

            if (context != null && intent != null) {
                String action = intent.getAction();
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Action : " + action);
                sLogUtility.info(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_ONRECEIVE_ACTION,
                        action,
                        "Action : " + action);

                if (action != null) {
                    switch (action) {
                        case DeviceServiceConstants.MAP_CONNECTION_STATE_CHANGED:
                            mMapEventHandler.sendMessage(mMapEventHandler
                                    .obtainMessage(DeviceServiceConstants.MAP_CONNECTION_CHANGED,
                                            intent));

                            break;
                        case DeviceServiceConstants.ACTION_AUTO_REPLY_SEND_MESSAGE:
                            mMapEventHandler.sendMessage(mMapEventHandler
                                    .obtainMessage(DeviceServiceConstants.SEND_AUTO_REPLY_MESSAGE,
                                            intent));
                            break;
                        default:
                            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, MCM_UNHNDLD_EVENT);
                            sLogUtility.warn(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRV_MAP_CONNECTION_MANAGER_ONRECEIVE_UNHANDLED_EVENT,
                                    MCM_UNHNDLD_EVENT,
                                    MCM_UNHNDLD_EVENT);
                            break;
                    }
                } else {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Action : Null");
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Context : " + context
                        + "Intent :" + intent);
                sLogUtility.warn(DeviceManagerServiceLogIds.M_CM_OR_INTENT_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to re-get the profile proxy object of MAP
     */
    public void getProfileProxyWhenBtOn() {
        TraceLog.entryLog();
        if (mMapProfileProxy != null) {
            getProfileProxy();
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_MAP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to close the profile proxy object of MAP
     */
    public void closeProfileProxy() {
        TraceLog.entryLog();
        if (mMapProfileProxy != null) {
            DeviceUtility.closeProfileProxy(mMapProfileProxy, DeviceServiceConstants.PROFILE_MAP_CLIENT);
        } else {
            sLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_MAP_CONNECTION_MANAGER_PROFILE_PROXY_NULL);
        }
        TraceLog.exitLog();
    }
}
