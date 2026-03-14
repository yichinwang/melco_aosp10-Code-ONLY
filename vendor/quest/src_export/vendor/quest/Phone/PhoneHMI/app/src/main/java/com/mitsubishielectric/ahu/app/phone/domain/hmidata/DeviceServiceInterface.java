/**
 * @file        DeviceServiceInterface.java
 * @brief       This file contains the device service interface method implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Alen
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProjectionDetailsView;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Implementation for DeviceServiceInterface class.
 *        DeviceServiceInterface contains the implementations required for the communication
 *        with service.
 */
public class DeviceServiceInterface {
    /**
     * Repeating message used in tracelog
     */
    private static final String LOG_MSG_SERVICE_NULL = "mDeviceService is null";
    private static final String LOG_MSG_EXCEPTION = "Exception occurred!!";
    private static final String LOG_MSG_REMOTE_EXCEPTION = "RemoteException";
    private static final String LOG_MSG_PROJECTION_SERVICE_NULL = "getActiveProjectionProfile mDeviceService is null";

    /**
     * variable to store object of DeviceServiceInterface
     */
    private static DeviceServiceInterface sDeviceServiceInterface = null;
    /**
     * if device service is connected this flag will became true.
     */
    private static boolean sDeviceServiceConnected = false;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * variable to store object of DeviceServiceEventListener
     */
    private final DeviceServiceEventListener mDeviceServiceEventListener;

    /**
     * variable to store object of DeviceServiceMediaEventListener
     */
    private final DeviceServiceMediaEventListener mDeviceServiceMediaEventListener;

    /**
     * variable to store object of DeviceServiceVehicleEventListener
     */
    private final DeviceServiceVehicleEventListener mDeviceServiceVehicleEventListener;

    /**
     * variable to store object of DeviceServiceTbmEventListener
     */
    private final DeviceServiceTbmEventListener mDeviceServiceTbmEventListener;

    /**
     * variable to store object of DeviceServiceEventHandler
     */
    private final DeviceServiceEventHandler mDeviceServiceEventHandler;

    /**
     * variable to store object of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mCallbackManager;

    /**
     * Interface instance of IDeviceService service
     */
    private IDeviceManagerService mDeviceService;

    /**
     * Service connection object to connect the device service
     */
    private DeviceManagerServiceConnection mDeviceManagerServiceConnection = null;

    /**
     * Variable to denote the instance of Context.
     */
    private Context mContext;

    /**
     * Variable to denote bind success or not.
     */
    private boolean mBindSuccess = false;

    /**
     * Variable to denote bind requested or not.
     */
    private boolean mBindRequested = false;

    /**
     * Variable to denote unbind completed or not.
     */
    private boolean mUnbindComplete = false;

    /**
     * Instance of IProjectionDetailsView.
     */
    private IProjectionDetailsView mProjectionDetailsView;

    /**
     * @brief DeviceServiceInterface constructor
     */
    private DeviceServiceInterface() {
        mCallbackManager = PhoneCallbackManagerModel.getInstance();
        mDeviceServiceEventHandler = new DeviceServiceEventHandler(mCallbackManager);
        mDeviceServiceEventListener = new DeviceServiceEventListener(mDeviceServiceEventHandler);
        mDeviceServiceMediaEventListener = new DeviceServiceMediaEventListener(mDeviceServiceEventHandler);
        mDeviceServiceVehicleEventListener = new DeviceServiceVehicleEventListener(mDeviceServiceEventHandler);
        mDeviceServiceTbmEventListener = new DeviceServiceTbmEventListener(mDeviceServiceEventHandler);
    }

    /**
     * @brief Method to get the singleton instance of service interface class
     * @return ServiceInterfaceManager : service interface manager singleton instance
     */
    public static synchronized DeviceServiceInterface getInstance() {
        TraceLog.entryLog();
        if (sDeviceServiceInterface == null) {
            sDeviceServiceInterface = new DeviceServiceInterface();
        }
        TraceLog.exitLog();
        return sDeviceServiceInterface;
    }

    /**
     * @brief Method get the device service connected status
     * @return boolean : DeviceServiceConnectedStatus
     */
    public static boolean getDeviceServiceConnected() {
        return sDeviceServiceConnected;
    }

    /**
     * @brief Method set the device service connected status
     * @param status : Boolean connected status
     */
    private void setDeviceServiceConnected(boolean status) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status: " + status);
        sLogUtility.info(PhoneHmiLogIds.DSI_DEVICE_SERVICE_CONNECTED_STATUS,
                status);
        sDeviceServiceConnected = status;
    }

    /**
     * @brief Method to get the singleton instance of service interface class
     * @return ServiceInterfaceManager : service interface manager singleton instance
     */
    private synchronized void setDeviceServiceObject(IDeviceManagerService deviceService) {
        TraceLog.entryLog();
        mDeviceService = deviceService;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind device service
     * @param context : context
     */
    private void processBindService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        if (mContext != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mBindRequested : " + mBindRequested);
                sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_BIND_SERVICE_ISREQUESTED,
                        mBindRequested);
                if (!mBindRequested) {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "binding-DeviceSI, binding service");
                    mDeviceManagerServiceConnection = new DeviceManagerServiceConnection();
                    ComponentName componentName = new ComponentName(PhoneHmiConstants
                            .DEVICE_SERVICE_PACKAGE, PhoneHmiConstants.DEVICE_SERVICE_CLASS);
                    Intent intent = new Intent().setComponent(componentName);
                    mBindRequested = true;
                    mContext.bindService(intent, mDeviceManagerServiceConnection, Context
                            .BIND_AUTO_CREATE);
                } else {
                    // Do nothing
                }

            } catch (SecurityException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null in bindService");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "DeviceConnectionErrorHandler showPopup", "context null in bindService");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind device service
     * @param context : context
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        handleBindToService(true, context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind device service
     */
    public void unbindService() {
        TraceLog.entryLog();
        handleBindToService(false, null);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset Bind Request Status
     */
    public void resetBindRequestStatus() {
        mBindRequested = false;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DSI resetBindRequestStatus false");
        sLogUtility.info(PhoneHmiLogIds.DSI_RESET_BIND_REQUEST_STATUS);
    }

    /**
     * @brief Method to unbind device service
     */
    private synchronized void handleBindToService(boolean bindAction, Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "bindAction status : " + bindAction);
        sLogUtility.info(PhoneHmiLogIds.DSI_BIND_ACTION_STATUS, bindAction);
        if (bindAction) {
            processBindService(context);
        } else {
            processUnbindService();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to unbind device service
     */
    private void processUnbindService() {
        TraceLog.entryLog();
        mBindRequested = false;
        sLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_SERVICE_UNBIND_BIND_STATUS,
                    mBindSuccess);
        if (mContext != null && mBindSuccess) {
            try {
                mUnbindComplete = true;
                if (mDeviceManagerServiceConnection != null) {
                    mContext.unbindService(mDeviceManagerServiceConnection);
                }
                setDeviceServiceConnected(false);
                if (mDeviceService != null) {
                    mDeviceService.unregisterCallbacks(mDeviceServiceEventListener);
                    mDeviceService.unregisterMediaCallbacks(mDeviceServiceMediaEventListener);
                    mDeviceService.unregisterVehicleCallbacks(mDeviceServiceVehicleEventListener);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                }

            } catch (IllegalArgumentException exception) {
                TraceLog.exceptionLog("Illegalargumentexception in processUnbindService ", exception);
                sLogUtility.warn(PhoneHmiLogIds.PHONE_DEVICE_SERVICE_UNBIND_EXCEPTION,
                    "Service may not be registered");
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("Remote exception", exception);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "context null");
            sLogUtility.warn(PhoneHmiLogIds.SHOW_POPUP_CONTEXT_NULL,
                    "DeviceConnectionErrorHandler showPopup", "context null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get connected devices.
     * @param profile : The profile for which connected devices to be obtained.
     * @return List&lt;DeviceData&gt; : Return connected device list.
     */
    public List<DeviceData> getConnectedDeviceList(int profile) {
        TraceLog.entryLog();
        List<DeviceData> deviceList = null;
        if (mDeviceService != null) {
            try {
                sLogUtility.info(PhoneHmiLogIds.PH_DSI_GET_CONNECTED_DEVICE_SERVICE, profile);
                deviceList = mDeviceService.getConnectedDeviceList(profile);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Method used to get the carlife supported devices
     * @return List : carlife devices
     */
    public List<DeviceData> getCarLifeSupportedDevices() {
        TraceLog.entryLog();
        List<DeviceData> deviceList = null;
        if (mDeviceService != null) {
            try {
                deviceList = mDeviceService.getCarLifeSupportedDeviceList();
                sLogUtility.info(PhoneHmiLogIds.PHONE_CARLIFE_DEVICE_LIST_SIZE,
                        deviceList.size());
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return deviceList;
    }

    /**
     * @brief Overridden function used to get paired device list.
     * @return Map&lt;String, DeviceData&gt; : Returns the paired device list
     *         in Map format
     */
    public Map<String, DeviceData> getPairedDeviceList() {
        Map<String, DeviceData> deviceDataListMap = null;
        // Paired list should be fetched only when BT is turned ON.
        // Else device list will be empty.
        if (mDeviceService != null && getBtStatusForHmi()) {
            try {
                deviceDataListMap = mDeviceService.getAllDeviceList();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DSI_GET_PAIRED_MAP_BT_OFF);
        }
        return deviceDataListMap;
    }

    /**
     * @brief Function used to get the favorite device list Ids.
     * @return List&lt;String&gt; : Returns the device id of favorite devices.
     */
    public List<String> getFavoriteDeviceListIds() {
        TraceLog.entryLog();
        List<String> favoriteDeviceList = null;
        if (mDeviceService != null) {
            try {
                favoriteDeviceList = mDeviceService.getFavoriteList();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return favoriteDeviceList;
    }

    /**
     * @brief Function used to get the sorted devices list.
     * @return List&lt;String&gt; : Sorted device list.
     */
    public List<String> getSortedDeviceList() {
        TraceLog.entryLog();
        List<String> sortedDeviceList = null;
        if (mDeviceService != null) {
            try {
                sortedDeviceList = mDeviceService.getSortedDeviceList();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return sortedDeviceList;
    }

    /**
     * @brief Function used to replace the connected device.
     * @param deviceIdToDisconnect : Contains the deviceId which is to be disconnected.
     * @param deviceIdToConnect : Contains the deviceId which is to be connected.
     * @param profile : The profile for which connected devices to be obtained.
     */
    public void replaceDevice(String deviceIdToDisconnect,
                              String deviceIdToConnect, int profile) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceIdToDisconnect: "
                        + deviceIdToDisconnect + "   deviceIdToConnect: " + deviceIdToConnect);
                mDeviceService.replaceDevice(deviceIdToDisconnect, deviceIdToConnect, profile);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set the favorite device.
     * @param favoriteIndex : Contains the favorite index.
     * @param deviceId : Contains the deviceId.
     */
    public void setFavoriteDevice(int favoriteIndex, String deviceId) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "favoriteIndex: " + favoriteIndex
                        + "deviceId: " + deviceId);
                mDeviceService.setDeviceFavorite(favoriteIndex, deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get head unit device name.
     * @return String : head unit device name
     */
    public String getHeadUnitDeviceName() {
        String deviceName = null;
        if (mDeviceService != null) {
            try {
                deviceName = mDeviceService.getHeadUnitDeviceName();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        return deviceName;
    }

    /**
     * @brief Overridden function used to start discovery of devices.
     */
    public boolean startDiscoveryMode() {
        TraceLog.entryLog();
        boolean discoveryStatus = false;
        if (mDeviceService != null) {
            try {
                discoveryStatus = mDeviceService.setScanMode(true, false);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return discoveryStatus;
    }

    /**
     * @brief Overridden function used start device search
     */
    public boolean startDeviceSearch() {
        TraceLog.entryLog();
        boolean discoveryStatus = false;
        if (mDeviceService != null) {
            try {
                discoveryStatus = mDeviceService.setDiscoveryMode(true);
                mDeviceService.setScanMode(false, false);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return discoveryStatus;
    }

    /**
     * @brief Overridden function used to cancel discovery of devices.
     * @param closeButtonStatus : true if called on close button click
     */
    public boolean cancelDiscovery(boolean closeButtonStatus) {
        TraceLog.entryLog();
        boolean discoveryStatus = false;
        if (mDeviceService != null) {
            try {
                discoveryStatus = mDeviceService.setDiscoveryMode(false);
                if (closeButtonStatus) {
                    mDeviceService.setScanMode(true, false);
                }

            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return discoveryStatus;
    }

    /**
     * @brief Overridden function used to start discovery of devices.
     */
    public void createBond(String deviceId) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.createBond(deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to stop discovery of devices.
     * @param requestAutoConnection : boolean to request autoconnection
     */
    public boolean stopDiscoveryMode(boolean requestAutoConnection) {
        TraceLog.entryLog();
        boolean discoveryStatus = false;
        if (mDeviceService != null) {
            try {
                discoveryStatus = mDeviceService.setScanMode(false,
                        requestAutoConnection);

            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return discoveryStatus;
    }

    /**
     * @brief Overridden function used to stop pairing of device.
     */
    public void stopPairing() {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.stopPairing();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to stop pairing of device.
     */
    public void cancelBonding() {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.cancelBond();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to send SSP pairing request accept status.
     */
    public void pairingSspAccept() {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.pairRequestAccept(true);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to send SSP pairing request reject status.
     */
    public void pairingSspReject() {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.pairRequestAccept(false);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to change the profile state
     * @param deviceId : ID of the device
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     * @param isManualChange : Used to identify the connection status whether manual or not
     */
    public void deviceConnectionStatusChange(String deviceId, int functionType, int state,
                                             boolean isManualChange) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId : " + deviceId
                + ", functionType : " + functionType + ", state : " + state
                + ", isManualChange : " + isManualChange);
        if (mDeviceService != null) {
            try {
                mDeviceService.deviceConnectionStatusChange(deviceId, functionType, state,
                        isManualChange);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to change the profile state
     * @param deviceId : ID of the device
     * @param functionType : The type of the function Phone/Media/Projection
     * @param state : Status of the profile
     */
    public void changeFunctionIconState(String deviceId, int functionType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId : " + deviceId
                + ", functionType : " + functionType + ", state : " + state);
        if (mDeviceService != null) {
            try {
                mDeviceService.changeProfileConnectionState(deviceId, functionType, state);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get the audio state
     * @param deviceId : Contains the bluetooth device address
     * @return int : Status TRANSFER_SPEAKER or TRANSFER_PHONE
     */
    public int getAudioState(String deviceId) {
        int audioStatus = PhoneHmiConstants.STATE_AUDIO_INVALID;
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                audioStatus = mDeviceService.getAudioState(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Audio state : " + audioStatus);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return audioStatus;
    }

    /**
     * @brief Overridden function used to disconnect the speaker audio and transfer audio to phone.
     * @param deviceId : Contains the bluetooth device address
     * @return boolean : Return the audio disconnect status
     */
    public boolean disconnectAudio(String deviceId) {
        boolean disconnectAudioStatus = false;
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                disconnectAudioStatus = mDeviceService.disconnectAudio(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DisconnectAudio status : "
                        + disconnectAudioStatus);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return disconnectAudioStatus;
    }

    /**
     * @brief Overridden function used to disconnect the phone audio and transfer audio to device.
     * @param deviceId : Contains the bluetooth device address
     * @return boolean : Return the audio disconnect status
     */
    public boolean connectAudio(String deviceId) {
        boolean connectAudioStatus = false;
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                connectAudioStatus = mDeviceService.connectAudio(deviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectAudio status : "
                        + connectAudioStatus);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return connectAudioStatus;
    }

    /**
     * @brief Method used for notifying device connection status change to device service.
     * @param deviceId : Represents the device id.
     * @param connectionStatus : Represents the connection status.
     */
    public void changeDeviceConnectionStatus(@NonNull String deviceId, boolean connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device id->"
                + deviceId + "__connectionStatus-> " + connectionStatus);
        if (mDeviceService != null) {
            try {
                mDeviceService.changeDeviceConnectionStatus(deviceId, connectionStatus);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting the paired device.
     * @param deviceId : Id of the device
     */
    public void unPairDevice(String deviceId) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId is : " + deviceId);
                mDeviceService.unPairDevice(deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying device enable status service.
     * @param deviceId : Represents the device id.
     * @param  profileType : profile type of a device.
     * @param status : Represents enable status of profile.
     * @param isFromSettings : true is it is called from settings screen
     */
    public void changeProfileEnableStatus(String deviceId, int profileType, boolean status,
                                          boolean isFromSettings) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceID: " + deviceId
                        + "status : " + status);
                mDeviceService.changeProfileEnableStatus(deviceId, profileType, status, isFromSettings);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying device charge only mode status service.
     * @param deviceId : Represents the device id.
     * @param status : Represents charge only mode status.
     * @param isComFrmSettings : Represents whether the changed entry of COM is from setting or not.
     */
    public void changeChargeOnlyMode(String deviceId, boolean status, boolean isComFrmSettings) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceID: " + deviceId
                        + "status : " + status + "isComFrmSettings :" + isComFrmSettings);
                mDeviceService.changeChargeOnlyMode(deviceId, status, isComFrmSettings);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when DND status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : DND status for a particular device.
     */
    public void setDndStatus(@NonNull String deviceId, boolean status) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.setDndStatus(deviceId, status);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when auto reply status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : Auto reply status for a particular device.
     */
    public void setAutoReplyStatus(@NonNull String deviceId, boolean status) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.setAutoReplyStatus(deviceId, status);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when auto reply option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyOption : Auto reply option for a particular device.(Call/Text/Both)
     */
    public void setAutoReplyType(@NonNull String deviceId, int autoReplyOption) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.setAutoReplyType(deviceId, autoReplyOption);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when auto reply message option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyMsgOption : Auto reply option for a particular device.(Default / Custom)
     */
    public void setAutoReplyMsgOptionStatus(@NonNull String deviceId, int autoReplyMsgOption) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "autoReplyMsgOption: "
                        + autoReplyMsgOption);
                mDeviceService.setAutoReplyMsgOptionStatus(deviceId, autoReplyMsgOption);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get global DND status.
     * @return boolean : Represents global DND status.
     */
    public boolean getGlobalDndStatus() {
        TraceLog.entryLog();
        boolean status = false;
        if (mDeviceService != null) {
            try {
                status = mDeviceService.getGlobalDndStatus();
            } catch (RemoteException exception) {
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DSI_GGDS_SRVC_NULL);
        }

        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Overridden function used to set global DND status to device service.
     * @param status : Represents the global DND status.
     */
    public void setGlobalDndStatus(boolean status) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.setGlobalDndStatus(status);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set global DND status to device service forcefully.
     * @param status : Represents the global DND status.
     */
    public void setGlobalDndForceStatus(boolean status) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.setGlobalDndForceStatus(status);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                        exception.getLocalizedMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DSI_SGFS_DSRVC_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to update custom message for a particular device.
     * @param deviceData : Device data
     */
    public void setCustomAutoReplyMessage(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.setCustomAutoReplyMessage(deviceData);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to request Pbap connection status of a device
     *  @param deviceId : Device address
     *  @param connectionStatus : Pbap connection status
     */
    public void requestPbapConnectionChange(@NonNull String deviceId, boolean connectionStatus) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceId " + deviceId);
                mDeviceService.requestPbapConnectionChange(deviceId,
                        connectionStatus);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Active Phone.
     * @param deviceId : Device address.
     */
    public void setActivePhone(String deviceId) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId " + deviceId);
                mDeviceService.setActivePhone(deviceId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the Active phone address
     * @return String : Device Address of the active phone
     */
    public String getActivePhoneId() {
        String activePhoneId = null;
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                activePhoneId = mDeviceService.getActivePhone();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "activePhoneId " + activePhoneId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return activePhoneId;
    }

    /**
     * @brief Method used to get connected device details.
     * @param deviceId : Device address
     * @return deviceData : Instance of DeviceData.
     */
    public DeviceData getConnectedDeviceDetails(@NonNull String deviceId) {
        TraceLog.entryLog();
        DeviceData deviceData = new DeviceData();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceId " + deviceId);
                deviceData = mDeviceService.getConnectedDeviceDetails(deviceId);
                if (deviceData != null) {
                    sLogUtility.info(PhoneHmiLogIds.DSI_GET_CONNECTED_DEVICE_DATA_DETAILS,
                            deviceData.deviceDetailsToString());
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.DSI_GET_CONNECTED_DEVICE_DATA_DETAILS,
                            "OwnPhoneNumber: " + deviceData.deviceDataValues(), Log.INFO);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.DSI_GET_CONNECTED_DEVICE_DATA_NULL);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return deviceData;
    }

    /**
     * @brief Method used to set multi phone support status.
     * @param status : status of multi phone support
     */
    public void setMultiPhoneSupport(boolean status) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status :" + status);
                mDeviceService.setMultiPhoneSupport(status);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get multi phone support status.
     * @return multiPhoneStatus : returns multi phone support status
     */
    public boolean isMultiPhoneSupportEnabled() {
        TraceLog.entryLog();
        boolean multiPhoneStatus = false;
        if (mDeviceService != null) {
            try {
                multiPhoneStatus = mDeviceService.isMultiPhoneSupportEnabled();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
        return multiPhoneStatus;
    }

    /**
     * @brief Function used to start the projection request to service.
     * @param deviceData : Contains the device details of projection requested device.
     * @param projectionProfileType : Contains the projection profile type.
     *                                This profile type represents either
     *                                Android Auto (KEY_ANDROID_AUTO_PROFILE) or
     *                                Apple CarPlay (KEY_CAR_PLAY_PROFILE) or
     *                                Baidu CarLife (KEY_CAR_LIFE_PROFILE)
     */
    public void startProjection(DeviceData deviceData, int projectionProfileType) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projectionProfileType :"
                        + projectionProfileType);
                mDeviceService.startProjection(deviceData, projectionProfileType);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Disconnects current active projection
     */
    public void stopActiveProjection() {
        if (mDeviceService != null) {
            try {
                mDeviceService.stopActiveProjection();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                sLogUtility.warn(PhoneHmiLogIds.DSI_STOP_ACTIVE_PROJECTION_EXCEPTION, exception.getMessage());
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mDeviceService is null");
        }
    }

    /**
     * @brief Method used to start projection with ConnectionManager Id.
     * @param deviceId : ConnectionManager Id
     * @param profileType : Profile type.
     */
    public void startProjectionWithId(int deviceId, int profileType) {
        TraceLog.entryLog();
        try {
            if (mDeviceService != null) {
                mDeviceService.startProjectionWithId(deviceId, profileType);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when switch projection popup is clicked
     * @param deviceId : DeviceId of device
     * @param profileType : Profile type of device
     * @param clickType : Yes, No, Close(X), Outside touch
     */
    public void onSwitchProjectionPopupClick(int deviceId, int profileType, int clickType) {
        try {
            if (mDeviceService != null) {
                mDeviceService.onSwitchProjectionPopupClick(deviceId, profileType, clickType);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DSI_SWITCH_POPUP_CLICK_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
            sLogUtility.warn(PhoneHmiLogIds.DEV_SRV_INT_DM_REMOTE_EXCEPTION, remoteException.getLocalizedMessage());
        }
    }

    /**
     * @brief Function used to notify the service to stop the active projection for the device.
     * @param deviceData : Contains the device details of projection declined device.
     * @param projectionProfileType : Contains the projection profile type
     */
    public void stopProjection(DeviceData deviceData, int projectionProfileType) {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "projectionProfileType :"
                        + projectionProfileType);
                mDeviceService.stopProjection(deviceData, projectionProfileType);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when Call transfer popup yes is pressed
     * @param connectionManagerId : ConnectionManager Id
     * @param profileType : Profile type.
     */
    public void onCallTransferPopupWaitPressed(int connectionManagerId, int profileType) {
        TraceLog.entryLog();
        try {
            mDeviceService.onCallTransferPopupWaitPressed(connectionManagerId, profileType);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to reset the auto connection.
     */
    public void resetAutoConnection() {
        TraceLog.entryLog();
        if (mDeviceService != null) {
            try {
                mDeviceService.resetAutoConnection();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set the pairing status.
     * @param isPairing : Contains the pairing status.
     */
    public void setDevicePairStatus(boolean isPairing) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isPairing :" + isPairing);
        try {
            if (mDeviceService != null) {
                mDeviceService.setDevicePairStatus(isPairing);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked to remove least used device
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    public void performClickYesMaxPaired(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        try {
            if (mDeviceService != null) {
                mDeviceService.performClickYesMaxPaired(deviceId, isWired);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked so that newly paired device is not added
     *        and least used device is not removed
     * @param deviceId : represents the deviceId of newly paired device
     * @param isWired : represents whether the connection is wired or wireless
     */
    public void performClickNoMaxPaired(String deviceId, boolean isWired) {
        TraceLog.entryLog();
        try {
            if (mDeviceService != null) {
                mDeviceService.performClickNoMaxPaired(deviceId, isWired);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get dnd status for a given device.
     * @param deviceId : represents the device id
     * @return boolean : returns dnd status.
     */
    public boolean getDndStatus(String deviceId) {
        boolean status = false;
        try {
            if (mDeviceService != null && deviceId != null) {
                status = mDeviceService.getDndStatus(deviceId);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DSI_GDS_MDVC_SRVC_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        return status;
    }

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    public boolean isAnyProjectionActive() {
        boolean status = false;
        try {
            if (mDeviceService != null) {
                status = mDeviceService.isAnyProjectionDeviceActive();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DEVCE_SERVICE_INTERFACE_IS_PRJN_ACTIVE,
                        "isAnyProjectionActive mDeviceService null");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isAnyProjectionDeviceActive: " + status);
        sLogUtility.info(PhoneHmiLogIds.DSI_IS_ANY_PRJCTN_DEVICE_ACTIVE, status);
        return status;
    }

    /**
     * @brief Method to get device discovery popup display status.
     * @param displayStatus : display status.
     */
    public void setDiscoveryPopupDisplayStatus(int displayStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Discovery popup "
                + displayStatus);
        sLogUtility.warn(PhoneHmiLogIds.PH_DSI_DISCOVERY_POPUP_STATUS, displayStatus);
        try {
            if (mDeviceService != null) {
                mDeviceService.setDiscoveryPopupDisplayStatus(displayStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                sLogUtility.warn(PhoneHmiLogIds.PH_DSI_DISCOVERY_POPUP_STATUS_SERVICE_NULL,
                        "setDiscoveryPopupDisplayStatus mDeviceService null");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check status of projection screen
     * @return boolean : returns Projection screen status.
     */
    public boolean isProjectionScreenShown() {
        boolean status = false;
        try {
            if (mDeviceService != null) {
                status = mDeviceService.isProjectionScreenOnTop();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_IS_PRJN_SCREEN_SHOWN_NULL,
                        "isProjectionScreenShown mDeviceService is null");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "isProjectionScreenShown: " + status);
        sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_IS_PRJN_SCREEN_SHOWN_STATUS,
                status);
        return status;
    }

    /**
     * @brief Method to show or hide projection screen
     * @param show : status to show or hide projection screen.
     */
    public void showOrHideProjectionScreen(boolean show) {
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                "showOrHideProjectionScreen statu : " + show);
        sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_SHOW_HIDE_PRJN_SCREEN,
                show);
        try {
            if (mDeviceService != null) {
                mDeviceService.showOrHideProjectionScreen(show);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_SHOW_HIDE_PRJN_SCREEN,
                        "showOrHideProjectionScreen mDeviceService is null");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
    }

    /**
     * @brief Method to show projection.
     * @param mirrorPhone : screen in projection.
     */
    public void showProjection(int mirrorPhone) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_DSI_SHOW_PROJECTION_SCREEN, mirrorPhone);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " mirrorPhone "
                + mirrorPhone);
        try {
            if (mDeviceService != null) {
                mDeviceService.showProjection(mirrorPhone);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    public boolean isAnyProjectionActiveForMenuBarIconStatus() {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (mDeviceService != null) {
                status = mDeviceService.isAnyProjectionActiveForMenuBarIconStatus();
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to get active projection profile
     * @return int : Active projection profile.
     */
    public int getActiveProjectionProfile() {
        TraceLog.entryLog();
        int profile = PhoneHmiConstants.KEY_PROJECTION_INVALID;
        try {
            if (mDeviceService != null) {
                profile = mDeviceService.getActiveProjectionProfile();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_ACTIVE_PROJ_PROFILE,
                        LOG_MSG_PROJECTION_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_PROJ_PROFILE, profile);
        return profile;
    }

    /**
     * @breif Method to notify call screen status to service
     * @param screenTransitionStatus : Call status for carlife
     */
    public void checkAndNotifyCallScreenShowStatusToService(boolean screenTransitionStatus) {
        TraceLog.entryLog();

        try {
            if (mDeviceService != null) {
                sLogUtility.info(PhoneHmiLogIds.DSI_SCREEN_TRSTN_STATUS,
                        screenTransitionStatus);
                mDeviceService
                        .checkAndNotifyCallScreenShowStatusToService(screenTransitionStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceService is null");
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_ACTIVE_PROJ_PROFILE,
                        LOG_MSG_PROJECTION_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check if wireless CP active or not and CP have 2.4 ghz support only.
     * @return boolean : Status for the same.
     */
    public boolean isWirelessCpWifeModeSupportedDeviceActive() {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (mDeviceService != null) {
                status = mDeviceService.isWirelessCpWifeModeSupportedDeviceActive();
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
        }
        return status;
    }

    /**
     * @brief Method to get the TBM E call status
     * @return int : returns the current Tbm call status.
     */
    public int getECallStatus() {
        int eCallStatus = DeviceConstants.EPhoneCallStatus.TERMINATED;
        try {
            if (mDeviceService != null) {
                eCallStatus = mDeviceService.getECallStatus();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceService is null");
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_ACTIVE_PROJ_PROFILE,
                        LOG_MSG_PROJECTION_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_REMOTE_EXCEPTION, remoteException.getLocalizedMessage());
        }
        sLogUtility.info(PhoneHmiLogIds.DSI_GET_E_CALL_STATUS, eCallStatus);
        return eCallStatus;
    }

    /**
     * @brief Method to get the TBM E call Type
     * @return int : returns the current Tbm call type.
     */
    public int getECallType() {
        TraceLog.entryLog();
        int eCallType = DeviceConstants.EPhoneCallType.NO_CALL;
        try {
            if (mDeviceService != null) {
                eCallType = mDeviceService.getECallType();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceService is null");
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_ACTIVE_PROJ_PROFILE,
                        LOG_MSG_PROJECTION_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_REMOTE_EXCEPTION, remoteException.getLocalizedMessage());
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DSI_CallType :: " + eCallType);
        sLogUtility.info(PhoneHmiLogIds.DSI_GET_E_CALL_STATUS, eCallType);
        TraceLog.exitLog();
        return eCallType;
    }

    /**
     * @brief Method to get show the "Function not Available" popup
     * @param module : represents the module in which this api is called.
     */
    public void showFunctionNotAvailablePopup(int module) {
        sLogUtility.info(PhoneHmiLogIds.DSI_GET_E_CALL_SHOW_FUNCTION_NOT_AVAILABLE_POPUP, module);
        try {
            if (mDeviceService != null) {
                mDeviceService.showFunctionNotAvailablePopup(module);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceService is null");
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_ACTIVE_PROJ_PROFILE,
                        LOG_MSG_PROJECTION_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_REMOTE_EXCEPTION, remoteException.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get device manager started status.
     * @return Boolean : returns true, if binding is successful
     */
    public boolean isDeviceManagerStarted() {
        boolean isDeviceManagerStarted = false;
        if (mBindSuccess && mBindRequested) {
            isDeviceManagerStarted  = (mDeviceService != null);
        }
        sLogUtility.info(PhoneHmiLogIds.DEV_SRV_INT_DM_STARTED_STATUS, isDeviceManagerStarted);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isDeviceManagerStarted :: " + isDeviceManagerStarted);
        return  isDeviceManagerStarted;
    }

    /**
     * @brief Method used to BT on status for HMI
     * @return Boolean : returns true, if BT is ON
     */
    public boolean getBtStatusForHmi() {
        TraceLog.entryLog();
        boolean btStatus = false;
        try {
            if (mDeviceService != null) {
                btStatus = mDeviceService.getBtStatusForHMI();
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_SERVICE_INTERFACE_REMOTE_EXCEPTION,
                    remoteException.getLocalizedMessage());
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "BT ON STATUS :: " + btStatus);
        sLogUtility.info(PhoneHmiLogIds.PHONEHMI_BT_ON_STATUS, btStatus);
        TraceLog.exitLog();
        return btStatus;
    }

    /**
     * @brief Method to get device id
     * @return String : Device id of the device
     */
    public String getActiveProjectionDeviceId() {
        String deviceId = null;
        if (mDeviceService != null) {
            try {
                deviceId = mDeviceService.getActiveProjectionDeviceId();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            sLogUtility.error(PhoneHmiLogIds.DEVICE_SRV_INT_DIV_ID_REMOTE_EXCEPTION);
        }
        sLogUtility.info(PhoneHmiLogIds.DSI_DEVICE_ID, deviceId);
        return deviceId;
    }

    /**
     * @brief Method used to reset pairing progress status so that auto-connection happen properly.
     */
    public void resetPairingProgressStatus() {
        TraceLog.entryLog();
        sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_RESET_PAIRING_PRGRSS);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "resetPairingProgressStatus!!");

        if (mDeviceService != null) {
            try {
                mDeviceService.resetPairingProgressStatus();
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_REMOTE_EXCEPTION, exception.getMessage());
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Function used to set Menubar icon highlight and launch DM
     * @param packageName : indicates the package name
     */
    public void launchDeviceManager(String packageName) {
        TraceLog.entryLog();
        try {
            if (mDeviceService != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DSI_SFH_invoked");
                mDeviceService.launchDeviceManager(packageName);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_REMOTE_EXCEPTION, remoteException.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set DM Phone bind status
     * @param bindStatus : bind status
     */
    public void setDmPhoneBindStatus(boolean bindStatus) {
        TraceLog.entryLog();
        try {
            if (mDeviceService != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DSI_Bind_Status: " + bindStatus);
                sLogUtility.info(PhoneHmiLogIds.DSI_PHONE_BIND_STATUS, bindStatus);
                mDeviceService.setDmPhoneBindStatus(bindStatus);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
            sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_INT_REMOTE_EXCEPTION, remoteException.getLocalizedMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Implementation for DeviceManagerServiceConnection
     *        class DeviceManagerServiceConnection contains the
     *        implementations required for interfacing the communication with service.
     */
    private class DeviceManagerServiceConnection implements ServiceConnection {

        /**
         * @brief This function is called when a connection to the Service has been established.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *               now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onServiceConnected!!");
            handleServiceConnection(true, service);
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been established.
         * @param service : The IBinder of the Service's communication channel, which you can
         *               now make calls on.
         */
        private void processOnServiceConnected(IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onServiceConnected!!");
            setDeviceServiceConnected(true);
            mBindSuccess = true;
            mBindRequested = true;
            setDeviceServiceObject(IDeviceManagerService.Stub.asInterface(service));
            if (mProjectionDetailsView != null) {
                // CACDF-85388 : If service binding is success notify to CarLife activity
                mProjectionDetailsView.notifyServiceConnected();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "processOnServiceConnected"
                        + " mProjectionDetailsView null");
                sLogUtility.warn(PhoneHmiLogIds.DEVICE_SRV_PROJN_DETAILS_VIEW_NULL);
            }
            try {
                mDeviceService.registerCallbacks(mDeviceServiceEventListener);
                mDeviceService.registerMediaCallbacks(mDeviceServiceMediaEventListener);
                mDeviceService.registerVehicleCallbacks(mDeviceServiceVehicleEventListener);
                mDeviceService.registerTbmDeviceManagerCallbacks(mDeviceServiceTbmEventListener);

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mUnbindComplete: "
                        + mUnbindComplete);
                sLogUtility.info(PhoneHmiLogIds.DSI_ON_SC_UNBINDCOMPLETE_STATUS, mUnbindComplete);
                if (mUnbindComplete) {
                    notifyRebindStatus();
                    mUnbindComplete = false;
                }

                if (PhoneServiceInterface.getPhoneServiceConnected()) {
                    notifyBindStatus();
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onServiceDisconnected Device!!");
            handleServiceConnection(false, null);
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         */
        private void processOnServiceDisconnected() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onServiceDisconnected Device!!");

            mBindSuccess = false;
            mBindRequested = false;

            try {
                //Added null check as part of crash issue fix.
                if (mDeviceService != null) {
                    mDeviceService.unregisterCallbacks(mDeviceServiceEventListener);
                    mDeviceService.unregisterMediaCallbacks(mDeviceServiceMediaEventListener);
                    mDeviceService.unregisterVehicleCallbacks(mDeviceServiceVehicleEventListener);
                    mDeviceService.unregisterTbmDeviceManagerCallbacks(mDeviceServiceTbmEventListener);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_SERVICE_NULL);
                }
                setDeviceServiceConnected(false);
                mBindSuccess = false;
                mBindRequested = false;

                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "onServiceDisconnected-DeviceSI, trying to rebind service");
                sLogUtility.warn(PhoneHmiLogIds.DSI_ON_SRVC_DSCNTCD_DEVICESI_TRY_TO_REBIND);


                //rebinding service
                bindService(mContext);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog(LOG_MSG_REMOTE_EXCEPTION, remoteException);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to notify bind success
         * @param connectionStatus : DSI service connection status
         * @param service : The IBinder of the Service's communication channel, which you can
         *               now make calls on.
         */
        private synchronized void handleServiceConnection(boolean connectionStatus, IBinder service) {
            TraceLog.entryLog();
            sLogUtility.info(PhoneHmiLogIds.DSI_SERVICE_CONNECTED_STATUS, connectionStatus);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "connectionStatus :: " + connectionStatus);
            if (connectionStatus) {
                processOnServiceConnected(service);
            } else {
                processOnServiceDisconnected();
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to notify bind success
         */
        private void notifyBindStatus() {
            TraceLog.entryLog();

            HashMap<String, Boolean> hashMap = new HashMap<>();
            Boolean bindStatus = true;
            hashMap.put(PhoneHmiConstants.KEY_SERVICE_BIND_DATA, bindStatus);

            Message msg = mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS, hashMap);
            mDeviceServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to notify rebind success
         */
        private void notifyRebindStatus() {
            TraceLog.entryLog();

            HashMap<String, Integer> hashMap = new HashMap<>();
            Integer boundService = PhoneHmiConstants.SERVICE_BIND_DEVICE_MANAGER;
            hashMap.put(PhoneHmiConstants.KEY_SERVICE_UNBIND_DATA, boundService);

            Message msg = mDeviceServiceEventHandler.obtainMessage(
                    PhoneHmiConstants.TYPE_SERVICE_REBIND_COMPLETE, hashMap);
            mDeviceServiceEventHandler.sendMessage(msg);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to set IProjectionDetailsView Listener.
     * @param iProjectionDetailsView : IProjectionDetailsView.
     */
    public void setListener(IProjectionDetailsView iProjectionDetailsView) {
        mProjectionDetailsView = iProjectionDetailsView;
    }

    /**
     * @brief Method to get instance of IDeviceService service.
     */
    public IDeviceManagerService getDeviceServiceInstance() {
        return mDeviceService;
    }
}
