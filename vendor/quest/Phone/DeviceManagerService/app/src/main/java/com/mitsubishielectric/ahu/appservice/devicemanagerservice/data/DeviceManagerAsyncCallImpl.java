
/**
 * @file        DeviceManagerAsyncCallImpl.java
 * @brief       This file handles the common methods in DeviceServiceImpl and CPM.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.INTEGER_FALSE;
import static com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants.INTEGER_TRUE;

import android.content.Intent;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * @brief This file handles the common methods in DeviceServiceImpl and CPM.
 */
public class DeviceManagerAsyncCallImpl implements IDeviceManagerAsyncCallListener {

    /**
     * Constant for repeating literal 'deviceId = ['.
     */
    private static final String DM_ASYNC_CALL_DEV_ID = "deviceId = [";

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);

    /**
     * Instance of DeviceManagerCallBackEventHandler.
     */
    private Handler mDeviceManagerCallBackEventHandler;

    /**
     * Instance of ConnectionPolicyManager
     */
    private ConnectionPolicyManager mConnectionPolicyManager;

    /**
     * Instance for Handle projection timer
     */
    private boolean mHandleProjectionEventReceived = false;

    /**
     * Instance of periodic runner.
     */
    private ScheduledFuture<?> mScheduledFuture = null;

    /**
     * Variable to set projection request handled device Id
     */
    private int mProjectionHandledConnectionManagerId = DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID;

    /**
     * Variable to set projection request handled Profile Type
     */
    private int mProjectionHandledProfileType = DeviceServiceConstants.INVALID_PROFILE_TYPE;

    /**
     * Runnable instance for handle projection timer
     */
    private Runnable mRunnable;

    /**
     * @brief Constructor for DeviceManagerAsyncCallImpl
     */
    public DeviceManagerAsyncCallImpl(Handler deviceManagerCallBackEventHandler,
                                      ConnectionPolicyManager connectionPolicyManager) {
        mDeviceManagerCallBackEventHandler = deviceManagerCallBackEventHandler;
        mConnectionPolicyManager = connectionPolicyManager;
        mConnectionPolicyManager.setDeviceServiceInterfaceListener(this);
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
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,  DM_ASYNC_CALL_DEV_ID + deviceId + "], profileType = ["
                + profileType + "], enableStatus = [" + enableStatus + "], isFromSettings = [" + isFromSettings + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_ENABLE_STATUS,
                new Integer[]{profileType, enableStatus ? 1 : 0, isFromSettings ? 1 : 0});
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_ENABLE_STATUS_DEVICE,
                deviceId);
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setChangeProfileEnableStatus(deviceId, profileType, enableStatus, isFromSettings);
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CHANGE_PROFILE_ENABLE_STATUS, deviceManagerData);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.CHANGE_PROFILE_ENABLE_STATUS_CALLBACK, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set MultiPhoneSupport option
     * @param status : True if MultiPhone support enable otherwise false
     */
    @Override
    public void setMultiPhoneSupport(boolean status) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performSetMultiPhoneSupport(status)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Add projection start event to Handler
     * @param connectionManagerId : Connection Manager Id.
     * @param profileType : profile type.
     */
    @Override
    public void startProjectionWithId(int connectionManagerId, int profileType) {
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "connectionManagerId = ["
                + connectionManagerId + "], profileType = [" + profileType + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_START_PROJECTION_WITH_ID,
                new Integer[]{connectionManagerId, profileType});
        HashMap<String, Integer> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CPM_START_PROJECTION_CONN_ID,
                connectionManagerId);
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CPM_START_PROJECTION_PROFILE, profileType);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.START_PROJECTION_WITH_ID_CALLBACK, hashMap));
        //CACDF-166239 : Fix for event not received in handleMessage
        startHandleProjectionTimer(connectionManagerId, profileType);
    }

    /**
     * @brief Method used to start Handle Projection timer
     * @param connectionManagerId : Connection Manager Id.
     * @param profileType : profile type.
     */
    private void startHandleProjectionTimer(int connectionManagerId, int profileType) {
        TraceLog.entryLog();
        //2 sec Timer
        sLogUtility.info(DeviceManagerServiceLogIds
                .DM_AIMPL_START_HANDLE_PROJECTION_TIMER, new Integer[]{connectionManagerId,
                    profileType, mHandleProjectionEventReceived ? INTEGER_TRUE : INTEGER_FALSE});
        resetHandleProjectionVariables();
        ScheduledExecutorService scheduledExecutorService =
                Executors.newScheduledThreadPool(DeviceServiceConstants.DEFAULT_VALUE_ONE);
        mRunnable = new HandleProjectionTimer(connectionManagerId, profileType);
        mScheduledFuture = scheduledExecutorService.schedule(mRunnable,
                DeviceServiceConstants.TWO_SECOND_DELAY, TimeUnit.MILLISECONDS);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel Handle Projection timer
     */
    private void cancelHandleProjectionTimer() {
        TraceLog.entryLog();
        if (mScheduledFuture != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "cancelHandleProjectionTimer");
            sLogUtility.info(DeviceManagerServiceLogIds.DM_AIMPL_START_HANDLE_PROJECTION_TIMER_CANCELLED);
            mScheduledFuture.cancel(true);
            mScheduledFuture = null;
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "mScheduledFuture Null");
            sLogUtility.info(DeviceManagerServiceLogIds.DM_AIMPL_START_HANDLE_PROJECTION_TIMER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to disconnect device from a profile
     * @param deviceId : Device Address
     * @param profile : Profile type
     */
    @Override
    public void disconnectDevice(String deviceId, int profile) {
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setConnectionState(deviceId, profile,
                DeviceConstants.ConnectionState.DISCONNECTED, false);
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DISCONNECT_DEVICE, deviceManagerData);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.DISCONNECT_DEVICE_CALLBACK, hashMap));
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
    public void changeProfileConnectionState(String deviceId, int functionType, int functionState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DM_ASYNC_CALL_DEV_ID + deviceId + "], "
                + "functionType = [" + functionType + "], functionState = [" + functionState + "]");
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_CONNECTION_STATE_DEVICE, deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds
                .CONNECTION_POLICY_MANAGER_CHANGE_PROFILE_CONNECTION_STATE, new
                Integer[]{functionType, functionState});
        new Thread(() ->
            mConnectionPolicyManager.performChangeProfileConnectionState(deviceId, functionType,
                    functionState, true)
        ).start();
        TraceLog.exitLog();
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
    public void deviceConnectionStatusChange(String deviceId, int functionType, int functionState,
                                             boolean isManualChange) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DM_ASYNC_CALL_DEV_ID
                + deviceId + "], functionType = ["
                + functionType + "], functionState = [" + functionState + "], isManualChange = ["
                + isManualChange + "]");
        new Thread(() ->
            mConnectionPolicyManager
                    .performChangeProfileConnectionState(deviceId, functionType,
                            functionState, isManualChange)
        ).start();
        TraceLog.exitLog();
    }

    /**
     *  @brief Method to change the charge only mode of a device
     *  @param deviceId : Device address from DeviceData
     *  @param chargeOnlyMode : charge only mode / not
     *  @param isComFrmSettings : Represents whether the changed entry of COM is from setting or not.
     */
    public void changeChargeOnlyMode(String deviceId, boolean chargeOnlyMode, boolean isComFrmSettings) {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHANGE_CHARGE_ONLY_MODE_DEVICE, deviceId);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHANGE_CHARGE_ONLY_MODE, chargeOnlyMode);
        sLogUtility.info(DeviceManagerServiceLogIds.CPM_CHANGE_CHARGE_ONLY_MODE_ENTRY, isComFrmSettings);
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setComMode(deviceId, chargeOnlyMode);
        deviceManagerData.setComEntry(deviceId, isComFrmSettings);
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.CHANGE_COM, deviceManagerData);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.CHANGE_COM_CALLBACK, hashMap));
        TraceLog.exitLog();


    }

    /**
     * @brief Method to change the device connection status of a device
     *  @param deviceId : Device address
     *  @param connectionStatus : phone connection status
     */
    public void changeDeviceConnectionStatus(String deviceId, boolean connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DM_ASYNC_CALL_DEV_ID + deviceId + "], connectionStatus = ["
                + connectionStatus + "]");
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CHANGE_DEVICE_CONNECTION_STATUS,
                connectionStatus);
        sLogUtility.info(DeviceManagerServiceLogIds.CONNECTION_POLICY_MANAGER_CHANGE_DEVICE_CONNECTION_STATUS_DEVICE,
                deviceId);
        new Thread(() ->
            mConnectionPolicyManager.performChangeDeviceConnectionStatus(deviceId, connectionStatus)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request to change Pbap connection of a device
     *  @param deviceId : Device address
     *  @param connectionStatus : Pbap connection status
     */
    public void requestPbapConnectionChange(String deviceId, boolean connectionStatus) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performRequestPbapConnectionChange(deviceId, connectionStatus)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set device DND status
     * @param deviceId : Device address
     * @param dndStatus : DND status
     */
    public void setDndStatus(String deviceId, boolean dndStatus) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performSetDndStatus(deviceId, dndStatus)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto reply status of device
     * @param deviceId : Device address
     * @param autoReplyStatus : Auto reply status
     */
    public void setAutoReplyStatus(String deviceId, boolean autoReplyStatus) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performSetAutoReplyStatus(deviceId, autoReplyStatus)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto reply option
     * @param deviceId : Device address
     * @param autoReplyOption : Auto reply option
     */
    public void setAutoReplyType(String deviceId, int autoReplyOption) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performSetAutoReplyType(deviceId, autoReplyOption)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set custom auto reply message
     * @param deviceData : DeviceData
     */
    public void setCustomAutoReplyMessage(DeviceData deviceData) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performSetCustomAutoReplyMessage(deviceData)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set / remove favorite for a particular device.
     * @param favoriteIndex : Index to represent the favorite 1/favorite 2 /etc.
     * @param deviceId : Device id of the particular device.
     */
    public void setDeviceFavorite(int favoriteIndex, String deviceId) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performSetDeviceFavorite(favoriteIndex, deviceId)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to replace connected device during pairing or function icon press.
     * @param deviceIdToDisconnect : Device id which needs to be disconnected
     * @param deviceIdToConnect : Device id which needs to be connected
     * @param profile : Device Connection profile.
     */
    public void replaceDevice(String deviceIdToDisconnect, String deviceIdToConnect, int profile) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performReplaceDevice(deviceIdToDisconnect, deviceIdToConnect, profile)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set ActivePhone
     * @param deviceId : Device address
     */
    public void setActivePhone(String deviceId) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performSetActivePhone(deviceId)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for start Projection.
     * @param deviceData : Device information.
     * @param profileType : Profile type DeviceConstants.PROFILE_ANDROID_AUTO,
     *                  DeviceConstants.PROFILE_CAR_PLAY, DeviceConstants.PROFILE_CAR_LIFE.
     */
    public void startProjection(DeviceData deviceData, int profileType) {
        TraceLog.entryLog();
        DeviceManagerData deviceManagerData = new DeviceManagerData();
        deviceManagerData.setStartProjection(deviceData, profileType);
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.START_PROJECTION, deviceManagerData);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.START_PROJECTION_CALLBACK, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset the auto connection.
     */
    public void resetAutoConnection() {
        TraceLog.entryLog();
        HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.RESET_AUTO_CONNECTION_CALLBACK, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set Global DND status
     * @param dndStatus : DND status
     */
    public void setGlobalDndStatus(boolean dndStatus) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performSetGlobalDndStatus(dndStatus)
        ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set Global DND status
     * @param dndStatus : DND status
     */
    public void setGlobalDndForceStatus(boolean dndStatus) {
        TraceLog.entryLog();
        mConnectionPolicyManager.updateGlobalDndStatus(dndStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto reply message option
     * @param deviceId : Device address
     * @param autoReplyMsgOption : Auto reply message option
     */
    public void setAutoReplyMsgOptionStatus(String deviceId, int autoReplyMsgOption) {
        TraceLog.entryLog();
        new Thread(() ->
            mConnectionPolicyManager.performSetAutoReplyMsgOptionStatus(deviceId, autoReplyMsgOption)
            ).start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle Bt receiver action changes
     * @param intent : Intent
     */
    public void handleBtReceiverActions(Intent intent) {
        TraceLog.entryLog();
        HashMap<String, Intent> hashMap = new HashMap<>();
        hashMap.put(DeviceServiceConstants.DeviceManagerHandlerKeyData.DEVICE_ACTION_CHANGED_KEY_DATA,
                intent);
        mDeviceManagerCallBackEventHandler.sendMessage(mDeviceManagerCallBackEventHandler
                .obtainMessage(DeviceServiceConstants.CallbackState.DEVICE_ACTION_CHANGED_CALLBACK,
                        hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief For switching the connection of a device from projection to HFP profile. DM settings should be
     *        updated accordingly.
     * @param connectionManagerId : DeviceId to switch connection
     */
    public void switchToHfp(int connectionManagerId) {
        sLogUtility.info(DeviceManagerServiceLogIds.SWITCH_TO_HFP, connectionManagerId);
        DeviceData deviceData = mConnectionPolicyManager.getDeviceDataFromDevId(connectionManagerId);
        if (deviceData != null) {
            String deviceId = deviceData.getDeviceId();
            //CACDF-128102 : Fix for enabling HFP profile when press on caret icon->Uconnect phone
            changeProfileEnableStatus(deviceId, DeviceConstants.PROFILE_HFP, true, false);
            // If HFP is already connected, then just disconnect active projection. Else, proceed to connect HFP.
            // When connecting HFP, active projection will be disconnected as well.
            if (DeviceUtility.isConnected(deviceData, DeviceConstants.PROFILE_HFP)) {
                mConnectionPolicyManager.stopActiveProjection();
            } else {
                changeProfileConnectionState(deviceId, DeviceConstants.PROFILE_HFP,
                        DeviceConstants.ConnectionState.CONNECTED);
            }
            mConnectionPolicyManager.notifySwitchToHfp(deviceData);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "deviceData is null");
            sLogUtility.warn(DeviceManagerServiceLogIds.SWITCH_TO_HFP_NULL_DEVICE, connectionManagerId);
        }
    }

    /**
     * @brief Method to set handle projection event received status
     * @param eventReceivedStatus : True if event received in handleMessage
     */
    public void setHandleProjectionEventReceived(boolean eventReceivedStatus) {
        mHandleProjectionEventReceived = eventReceivedStatus;
        sLogUtility.info(DeviceManagerServiceLogIds.DM_AIMPL_SET_PROJECTION_EVENT_RECEIVED,
                mHandleProjectionEventReceived);
        if (mHandleProjectionEventReceived) {
            cancelHandleProjectionTimer();
        }
    }

    /**
     * @brief Method to check if projection request is already handled or not
     * @param connectionManagerId : Connection Manager Id.
     * @param profileType : profile type.
     * @return boolean : true if projection request already handled
     */
    public boolean isProjectionRequestHandled(int connectionManagerId, int profileType) {
        TraceLog.entryLog();
        boolean isProjectionAlreadyHandled = false;
        sLogUtility.info(DeviceManagerServiceLogIds
                .DM_AIMPL_IS_PROJECTION_ALREADY_HANDLED_ENTRY, new Integer[]{mProjectionHandledConnectionManagerId,
                    mProjectionHandledProfileType, connectionManagerId, profileType});
        if (mProjectionHandledConnectionManagerId == connectionManagerId
                && mProjectionHandledProfileType == profileType) {
            isProjectionAlreadyHandled = true;
            resetHandleProjectionVariables();
        }
        sLogUtility.info(DeviceManagerServiceLogIds.DM_AIMPL_IS_PROJECTION_ALREADY_HANDLED,
                isProjectionAlreadyHandled);
        TraceLog.exitLog();
        return isProjectionAlreadyHandled;
    }

    /**
     * @brief Method to reset handle projection variables
     */
    public void resetHandleProjectionVariables() {
        TraceLog.entryLog();
        sLogUtility.info(DeviceManagerServiceLogIds.DM_AIMPL_RESET_HANDLE_PROJECTION_VARIABLES);
        mHandleProjectionEventReceived = false;
        mProjectionHandledConnectionManagerId = DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID;
        mProjectionHandledProfileType = DeviceServiceConstants.INVALID_PROFILE_TYPE;
        TraceLog.exitLog();
    }

    /**
     * Runnable class to handle projection when 2 sec timer expired
     */
    private class HandleProjectionTimer implements Runnable {

        private int mConnectionManagerId;
        private int mProfileType;

        /**
         * @brief Constructor for {@link DeviceManagerAsyncCallImpl.HandleProjectionTimer}
         */
        public HandleProjectionTimer(int connectionManagerId, int profileType) {
            mConnectionManagerId = connectionManagerId;
            mProfileType = profileType;
        }

        /**
         * @brief Method executed when 2 sec timer expired
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            sLogUtility.info(DeviceManagerServiceLogIds
                    .DM_AIMPL_HANDLE_PROJECTION_TIMER_EXPIRED, new Integer[]{mConnectionManagerId,
                        mProfileType, mHandleProjectionEventReceived ? INTEGER_TRUE : INTEGER_FALSE});
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "startHandleProjectionTimer");
            if (!mHandleProjectionEventReceived) {
                mProjectionHandledConnectionManagerId = mConnectionManagerId;
                mProjectionHandledProfileType = mProfileType;
                mConnectionPolicyManager.handleStartProjectionWithId(mConnectionManagerId, mProfileType);
            } else {
                resetHandleProjectionVariables();
            }
            cancelHandleProjectionTimer();
            TraceLog.exitLog();
        }
    }
}


