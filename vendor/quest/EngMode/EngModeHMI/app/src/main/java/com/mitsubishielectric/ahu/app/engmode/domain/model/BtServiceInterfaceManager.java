/**
 * @file       BTServiceInterfaceManager.java
 * @brief      BTServiceInterfaceManager This class creates a connection with DeviceManager
 *             service class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.DEVICEMANAGER_SERVICE;
import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_A2DP;
import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_HFP;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerMediaCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief   BTServiceInterfaceManager This class creates a connection with DeviceManager
 *          service class
 */
public class BtServiceInterfaceManager implements ServiceConnection {

    /**
     * Instance variable for BTServiceInterfaceManager.
     */
    private static BtServiceInterfaceManager sInstance
            = new BtServiceInterfaceManager();

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Member variable for service bound check
     */
    private boolean mIsBound = false;


    /**
     * Instance of IRadioServiceInterface.
     */
    private IDeviceManagerService mDeviceManagerService = null;

    /**
     * Instance of IRadioServiceCallback.
     */
    private IDeviceManagerMediaCallbacks mDeviceManagerCallbacks = new IDeviceManagerMediaCallbacks.Stub() {

        @Override
        public void notifyProfileStatusChanged(String deviceId, int profileType, int profileStatus)
                throws RemoteException {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_BTSERVICE_DEVICEMANAGER_MEDIA_CALLBACK_IS_CALLED);
        }
    };

    /**
     * @brief Constructor of BtServiceInterfaceManager class.
     */
    private BtServiceInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of EngModeBTServiceInterfaceManager.
     * @return Instance of EngModeBTServiceInterfaceManager.
     */
    public static BtServiceInterfaceManager getInstance() {
        return sInstance;
    }

    /**
     * @brief Get Instance of EngModeMainModel
     * @param engModeMainModel : Instance of EngModeMainModel.
     */
    public void addMainModelNotifyListener(EngModeMainModel engModeMainModel) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * Method to Bind with device service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (!mIsBound) {
            Intent btServiceIntent = new Intent();
            btServiceIntent.setClassName(EngModeHmiConstants.ENG_MODE_BT_SERVICE_PACKAGE_NAME,
                    EngModeHmiConstants.ENG_MODE_BT_SERVICE_PACKAGE_NAME
                            + EngModeHmiConstants.ENG_MODE_BT_SERVICE_CLASS_NAME);
            log("class name", EngModeHmiConstants.ENG_MODE_BT_SERVICE_PACKAGE_NAME
                    + EngModeHmiConstants.ENG_MODE_BT_SERVICE_CLASS_NAME);
            btServiceIntent.putExtra(EngModeHmiConstants.ENG_MODE_BINDER_TYPE,
                    EngModeHmiConstants.DEFAULT_BUNDLE_INT_VALUE);
            if (context.bindService(btServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mIsBound = true;
                mLogerInstance.info(EngModeLogIds
                                .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_SERVICE_BINDING_SUCCESSFUL);
            } else {
                mLogerInstance.info(EngModeLogIds
                                .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_SERVICE_BINDING_FAILED);
            }
        } else {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_BTSERVICE_INTERFACE_MANAGER_SERVICE_NOT_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_ONSERVICECONNECTED_COMPONENTNAME_SERVICE,
                "" + name + "-" + service);
        if (mIsBound && service != null) {
            mDeviceManagerService = IDeviceManagerService.Stub.asInterface(service);
            try {
                mDeviceManagerService.registerMediaCallbacks(mDeviceManagerCallbacks);
                mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_SERVICE_CONNECTION_SUCCESSFUL);
            } catch (RemoteException remoteException) {
                String exception = "Service interface not found" + remoteException;
                mLogerInstance.warn(EngModeLogIds
                                .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_SERVICE_INTERFACE_NOT_FOUND_EXCEPTION,
                        exception);
                TraceLog.exceptionLog("Service interface not found", remoteException);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        mDeviceManagerService = null;
        mLogerInstance.info(EngModeLogIds
                        .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_ONSERVICE_DISCONNECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Bluetooth paired device list
     * @return List of DeviceData
     */
    public List<DeviceData> getBtPairedDeviceList() {
        List<DeviceData> mBtDevicelist = new ArrayList<>();
        try {
            mBtDevicelist = mDeviceManagerService
                    .geSupportedDeviceList(PROFILE_HFP);
        } catch (RemoteException remoteException) {
            String exception = DEVICEMANAGER_SERVICE + remoteException;
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_GET_BT_PAIRED_DEVICELIST_EXCEPTION,
                    exception);
        }
        return mBtDevicelist;
    }

    /**
     * @brief Method to get Bluetooth connected device list
     * @return List of DeviceData
     */
    public List<DeviceData> getBtConnectedDeviceList() {
        List<DeviceData> mBtConnectedDevicelist = new ArrayList<>();
        try {
            mBtConnectedDevicelist = mDeviceManagerService
                    .getConnectedDeviceList(PROFILE_HFP);
        } catch (RemoteException remoteException) {
            String exception = DEVICEMANAGER_SERVICE + remoteException;
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_GET_BT_CONNECTED_DEVICELIST_EXCEPTION,
                    exception);
        }
        return mBtConnectedDevicelist;
    }

    /**
     * @brief Method to get Bluetooth connected device strength
     * @return List of DeviceData
     */
    public DeviceData getBtConnectedDeviceStrength(String deviceId) {
        DeviceData mBtConnectedDevicestrength = null;
        try {
            mBtConnectedDevicestrength = mDeviceManagerService
                    .getConnectedDeviceDetails(deviceId);
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_BT_DEVICE_NAME_AND_SIGNAL_STRENGTH_API_VALUE, mBtConnectedDevicestrength + "API");
        } catch (RemoteException remoteException) {
            String exception = DEVICEMANAGER_SERVICE + remoteException;
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_GET_BT_CONNECTED_DEVICE_SIGNAL_EXCEPTION,
                    exception);
        }
        return mBtConnectedDevicestrength;
    }

    /**
     * @brief Method to get Bluetooth Audio Streaming device list
     * @return List of DeviceData
     */
    public List<DeviceData> getBtAudioStreamingConnectedDeviceList() {
        List<DeviceData> mBtDevicelist = new ArrayList<>();
        try {
            mBtDevicelist = mDeviceManagerService
                    .getConnectedDeviceList(PROFILE_A2DP);
        } catch (RemoteException remoteException) {
            String exception = DEVICEMANAGER_SERVICE + remoteException;
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_GETBTAUDIOSTREAMING_CONNECTED_DEVICELIST_EXCEPTION,
                    exception);
        }
        return mBtDevicelist;
    }

    /**
     * @brief Method to get Bluetooth Audio Streaming device list
     * @return List of DeviceData
     */
    public List<DeviceData> getBtAudioStreamingPairedDeviceList() {
        List<DeviceData> mBtDevicelist = new ArrayList<>();
        try {
            mBtDevicelist = mDeviceManagerService
                    .geSupportedDeviceList(PROFILE_A2DP);
        } catch (RemoteException remoteException) {
            String exception = DEVICEMANAGER_SERVICE + remoteException;
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_GETBTAUDIOSTREAMING_PAIRED_DEVICELIST_EXCEPTION,
                    exception);
        }
        return mBtDevicelist;
    }

    /**
     * @brief Method to set the vehicle proxy byte array.
     * @param context : Context of current Activity/Fragment.
     */
    public void unbindService(Context context) {
        TraceLog.entryLog();
        try {
            if (mIsBound) {
                if (mDeviceManagerService != null) {
                    mDeviceManagerService.unregisterMediaCallbacks(mDeviceManagerCallbacks);
                }
                mLogerInstance.info(EngModeLogIds
                        .BTSERVICE_INTERFACE_MANAGER_UNREGISTERED_CALLBACKS);
                mDeviceManagerService = null;
                mIsBound = false;
                context.unbindService(this);
            }
        } catch (RemoteException remoteException) {
            String exception = "Service connection error" + remoteException;
            mLogerInstance.warn(EngModeLogIds
                            .ENG_MODE_BTSERVICE_INTERFACE_MANAGER_UNREGISTERMEDIACALLBACKS_EXCEPTION,
                    exception);
            TraceLog.exceptionLog("Service connection error", remoteException);
        }
        TraceLog.exitLog();
    }

}
