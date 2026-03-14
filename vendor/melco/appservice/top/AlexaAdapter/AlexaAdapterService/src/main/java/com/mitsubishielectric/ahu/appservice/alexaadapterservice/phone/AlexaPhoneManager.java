/**
 * @file        AlexaPhoneManager.java
 * Class used to handle all phone related alexa operations.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.phone;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CarPlayConnectionState;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.IAlexaPhoneListener;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * Class used to handle all phone related alexa operations.
 */
public class AlexaPhoneManager {

    /**
     * Instance of media notification.
     */
    private final AlexaPhoneNotification mAlexaPhoneNotification = new AlexaPhoneNotification();

    /**
     * Variable to store the instance of log utility.
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of device manager.
     */
    private IDeviceManagerService mDeviceManagerService;

    /**
     * Variable to store the object of connection status.
     */
    private final HashMap<String, CarPlayConnectionState> mConnectionStateHashMap = new HashMap<>();

    /**
     * Variable to store the object of bluetooth adapter.
     */
    private final BluetoothAdapter mBluetoothAdapter;

    /**
     * Member variable is used to keep the instance of ServiceConnection for DeviceManager
     */
    private final ServiceConnection mDeviceManagerConnection = new ServiceConnection() {
        /**
         * @brief This function is called when a connection to the Service has been established,
         *        with the of the communication channel to the Service.
         * @param name    : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel,
         *                which you can now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mDeviceManagerService = IDeviceManagerService.Stub.asInterface(service);
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_DEV_MGR_SRV_CONNECTED);
            try {
                if (mDeviceManagerService != null) {
                    mDeviceManagerService.registerMediaCallbacks(mDeviceManagerMediaCallbacks);
                    notifyCarPlayConnectionStatus(false);
                    String activePhone = mDeviceManagerService.getActivePhone();
                    if (!TextUtils.isEmpty(activePhone)) {
                        AlexaAdapterServiceManager.getInstance()
                                .onPrimaryPhoneChanged(activePhone);
                    }
                } else {
                    mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                            "onServiceConnected mDeviceManagerConnection mDeviceManagerService is null");
                }
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_DEV_MGR_SRV_CONNECTED_EXCEPTION,
                        Constants.TAG + "AlexaDeviceManager onServiceConnected", e);
            }
        }

        /**
         * @brief Call back method onServiceDisconnected
         * @param name : component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_DEV_MGR_SRV_DISCONNECTED);
            try {
                mDeviceManagerService.unregisterMediaCallbacks(
                        mDeviceManagerMediaCallbacks);
                mDeviceManagerService = null;
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_DEV_MGR_SRV_DISCONN_EXCEPTN,
                        Constants.TAG + "AlexaDeviceManager onServiceDisconnected", e);
            }
        }
    };

    /**
     * Interface used to check device manager callback.
     */
    private final IDeviceManagerMediaCallbacks mDeviceManagerMediaCallbacks = new IDeviceManagerMediaCallbacks.Stub() {
        @Override
        public void notifyProfileStatusChanged(String deviceId, int profileType,
                                               int profileStatus) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_DEV_MGR_SRV_PROFILE_STATUS_CHANGED,
                    "deviceId :" + deviceId + " profileType:" + profileType
                            + "profileStatus :" + profileStatus);
            if (profileType == DeviceConstants.PROFILE_CAR_PLAY
                    && (profileStatus == DeviceConstants.ConnectionState.CONNECTED
                    || profileStatus == DeviceConstants.ConnectionState.DISCONNECTED)) {
                CarPlayConnectionState connectionState = profileStatus == DeviceConstants.ConnectionState.CONNECTED
                        ? CarPlayConnectionState.CONNECTED : CarPlayConnectionState.DISCONNECTED;
                CarPlayConnectionState state = mConnectionStateHashMap.get(deviceId);
                AlexaAdapterServiceManager serviceManager = AlexaAdapterServiceManager.getInstance();
                if (!connectionState.equals(state) && serviceManager.isServiceReady()) {
                    serviceManager.onCarPlayConnectionStateChanged(deviceId, connectionState);
                    mConnectionStateHashMap.put(deviceId, connectionState);
                }
            }
        }
    };

    /**
     * Variable to store the object of context.
     */
    private Context mContext;

    /**
     * Constructor for the alexa phone manager.
     */
    public AlexaPhoneManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    /**
     * Method to init phone device manager.
     * @param context : context.
     */
    public void init(Context context) {
        mContext = context;
        if (mDeviceManagerService == null) {
            bindDeviceManager();
        } else {
            notifyCarPlayConnectionStatus(true);
        }
    }

    /**
     * Method to register alexa phone listener.
     * @param listener : listener
     */
    public void registerAlexaPhoneListener(IAlexaPhoneListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_REGISTER_ALEXA_PHONE_LISTENER);
        mAlexaPhoneNotification.registerAlexaPhoneListener(listener);
    }

    /**
     * Method to un-register alexa phone listener.
     * @param listener : listener
     */
    public void unRegisterAlexaPhoneListener(IAlexaPhoneListener listener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_UNREGISTER_ALEXA_PHONE_LISTENER);
        mAlexaPhoneNotification.unRegisterAlexaPhoneListener(listener);
    }

    /**
     * Method to de initialize phone manager.
     */
    public void deInit() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_DEINIT_DEVICE_MANAGER);
        mConnectionStateHashMap.clear();
    }

    /**
     * Method to check if is device is connected.
     * @return true if device is connected.
     */
    public boolean isBtDeviceConnected() {
        Set<BluetoothDevice> bondedDevices = mBluetoothAdapter.getBondedDevices();
        mLogUtility.info(AlexaAdapterServiceLogId.ASS_BT_CLINT_MGR_CONNECTED_DEVICE,
                "bondedDevices :" + bondedDevices);
        return bondedDevices != null && !bondedDevices.isEmpty();
    }

    /**
     * Method to bind the device manager service.
     */
    private void bindDeviceManager() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_BIND_DEVICE_MANAGER);
        if (mContext != null) {
            Intent intentMedia = new Intent(Constants.DEVICE_SERVICE_PACKAGE);
            intentMedia.setClassName(Constants.DEVICE_SERVICE_PACKAGE, Constants.DEVICE_SERVICE_CLASS);
            boolean status = mContext.bindService(intentMedia, mDeviceManagerConnection,
                    Context.BIND_AUTO_CREATE);
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_PHONE_DEV_MGR_SRV_BIND, status);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaPhoneManager bindDeviceManager context null");
        }
    }

    /**
     * Method to update the existing car play device connection status.
     * @param isInit : true if called from init callback.
     */
    private void notifyCarPlayConnectionStatus(boolean isInit) {
        try {
            AlexaAdapterServiceManager serviceManager = AlexaAdapterServiceManager.getInstance();
            if (mDeviceManagerService != null && serviceManager.isServiceReady()) {
                List<DeviceData> deviceList = mDeviceManagerService.getConnectedDeviceList(
                        DeviceConstants.PROFILE_CAR_PLAY);
                if (deviceList != null && !deviceList.isEmpty()) {
                    String deviceId = deviceList.get(0).getDeviceId();
                    CarPlayConnectionState state = CarPlayConnectionState.CONNECTED;
                    if (!state.equals(mConnectionStateHashMap.get(deviceId)) || isInit) {
                        serviceManager.onCarPlayConnectionStateChanged(deviceId, state);
                        mConnectionStateHashMap.put(deviceId, state);
                    }
                }
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaPhoneManager notifyCarPlayConnectionStatus mDeviceManagerService is null");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_DEV_MGR_SRV_DISCONN_EXCEPTN,
                    Constants.TAG + "AlexaDeviceManager notifyCarPlayConnectionStatus", e);
        }
    }
}
