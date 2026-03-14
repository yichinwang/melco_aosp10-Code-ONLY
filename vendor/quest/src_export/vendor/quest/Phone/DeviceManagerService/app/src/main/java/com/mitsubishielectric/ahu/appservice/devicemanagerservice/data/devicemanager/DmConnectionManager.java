/**
 * @file         DmConnectionManager.java
 * @brief        Class handles the DeviceMirrorManager Service connection.
 * @copyright    COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author       Joshua Gomez
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceUtility;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;
import java.util.List;

/**
 * Class handles the DeviceMirrorManager Service connection
 */
public class DmConnectionManager {

    /**
     * Constant for repeating literal 'mDeviceMirrorManager is null'.
     */
    private static final String DMCM_NULL = "mDeviceMirrorManager is null";

    /**
     * String constant for package name of Device Mirror Manager
     */
    private static final String DEVICE_MIRROR_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.smartprojection";

    /**
     * String constant holding DeviceMirrorManager package name
     */
    private static final String DEVICE_MIRROR_SERVICE_NAME
        = "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkService";

    /**
     * Service connection object to connect the DeviceMirrorManager
     */
    private DeviceMirrorManagerServiceConnection mServiceConnection = null;

    /**
     * Instance of DeviceMirrorManager
     */
    private DeviceMirrorManager mDeviceMirrorManager;

    /**
     * Object declaration to handle vehicle power manager related functions
     */
    private DevicePowerManager mDevicePowerManager;

    /**
     * Instance of Context.
     */
    private Context mContext;
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Handler DMM connection timer
     */
    private Handler mDmmConnectionTimerHandler = new Handler();

    /**
     * Runnable instance for 300 ms timer .
     */
    private Runnable mDmmConnectionTimerRunnable;

    /**
     * @brief Constructor
     * @param context : Context
     */
    public DmConnectionManager(Context context) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mContext = context;
        mDevicePowerManager = DevicePowerManager.getInstance();
        bindService();
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when there is change in favorite status of carplay device.
     */
    public void notifyChangeFavorite() {
        TraceLog.entryLog();
        if (mDeviceMirrorManager != null) {
            mDeviceMirrorManager.changeFavorite();
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DMCM_NULL);
            mLogUtility.info(DeviceManagerServiceLogIds.DCM_NOTIFY_CHANGE_FAVORITE_ACTION_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify BT support to DMM
     * @param connectionManagerId : DeviceId of device
     * @param supportedProfileList List of supporting profiles
     */
    public void notifyBtSupport(int connectionManagerId, List<Integer> supportedProfileList) {
        mLogUtility.info(DeviceManagerServiceLogIds.DCM_NOTIFY_BT_SUPPORT, connectionManagerId);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DMC notifyBtSupport entry id=" + connectionManagerId);
        if (mDeviceMirrorManager != null && supportedProfileList != null
                && connectionManagerId != DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID) {
            int[] profileArray = DeviceUtility.getIntegerArray(supportedProfileList);
            String params = "id=" + connectionManagerId + " " + Arrays.toString(profileArray);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DMC notifyBtSupport invoked: " + params);
            mLogUtility.info(DeviceManagerServiceLogIds.DCM_NOTIFY_BT_SUPPORT_TO_DMM, params);
            mDeviceMirrorManager.notifyBtSupportChange(connectionManagerId, profileArray);
        } else {
            mLogUtility.warn(DeviceManagerServiceLogIds.DCM_NOTIFY_BT_SUPPORT_INVALID);
        }
    }

    /**
     * @brief Notify call State to DMM
     * @param isCallActive : represent CallActive state
     */
    public void notifyCallStateToDmm(boolean isCallActive) {
        TraceLog.entryLog();
        if (mDeviceMirrorManager != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DCM notifyCallStateToDMM: " + isCallActive);
            mLogUtility.info(DeviceManagerServiceLogIds.DCM_NOTIFY_CALL_STATE_TO_DMM, isCallActive);
            mDeviceMirrorManager.notifyPhoneCallStateToDMM(isCallActive);
        } else {
            mLogUtility.warn(DeviceManagerServiceLogIds.DCM_NOTIFY_CALL_STATE_DMM_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Class for DeviceMirrorManager ServiceConnection.
     */
    private class DeviceMirrorManagerServiceConnection implements ServiceConnection {

        /**
         * @brief This function is called when a connection to the Service has been established.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *                 now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            DeviceMirrorManager.setBinder(service);
            mDeviceMirrorManager = DeviceMirrorManager.getInstance();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DeviceMirrorManager : onServiceConnected");
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DM_CONNECTION_MANAGER_DEVICE_MIRROR_SERVICE_CONNECTED,
                    "DeviceMirrorManager onServiceConnected",
                    "DeviceMirrorManager : onServiceConnected");
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mDeviceMirrorManager = null;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "DeviceMirrorManager : onServiceDisconnected");
            mLogUtility.info(DeviceManagerServiceLogIds
                            .DEV_MGR_SRV_DM_CONNECTION_MANAGER_DEVICE_MIRROR_SERVICE_DISCONNECTED,
                    "DeviceMirrorManager onServiceDisconnected",
                    "DeviceMirrorManager : onServiceDisconnected");
            TraceLog.exitLog();
        }

    }

    /**
     * @brief Method to bind device service
     */
    public void bindService() {
        TraceLog.entryLog();
        if (mContext != null) {
            //CACDF-148308:Bind DMM only when DMM is started by VPS
            if (mDevicePowerManager != null) {
                if (mDevicePowerManager.isDmmServiceStarted()) {
                    mServiceConnection = new DeviceMirrorManagerServiceConnection();
                    Intent intent = new Intent();
                    intent.setClassName(DEVICE_MIRROR_PACKAGE_NAME, DEVICE_MIRROR_SERVICE_NAME);
                    boolean bindServiceStatus = mContext.bindService(intent,
                            mServiceConnection, Context.BIND_AUTO_CREATE);
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "bindServiceStatus = " + bindServiceStatus);
                    mLogUtility.info(DeviceManagerServiceLogIds
                                    .DEV_MGR_SRV_DM_CONNECTION_MANAGER_BIND_SERVICE_STATUS,
                            bindServiceStatus,
                            "bindServiceStatus = " + bindServiceStatus);
                } else {
                    mLogUtility.info(DeviceManagerServiceLogIds.DCM_DMM_SERVICE_NOT_STARTED);
                    if (mDmmConnectionTimerHandler != null) {
                        // Removes all pending post runnables and messages, if any.
                        mDmmConnectionTimerHandler.removeCallbacksAndMessages(null);
                        mDmmConnectionTimerRunnable = new DmmConnectionTimerRunnable();
                        mDmmConnectionTimerHandler.postDelayed(mDmmConnectionTimerRunnable,
                                DeviceServiceConstants.DMM_CONNECTION_DELAY);
                    } else {
                        mLogUtility.warn(DeviceManagerServiceLogIds.DM_DMM_HANDLER_NULL);
                    }
                }
            } else {
                mLogUtility.warn(DeviceManagerServiceLogIds.DCM_PM_NULL);
            }
        } else {
            mLogUtility.warn(DeviceManagerServiceLogIds.DM_CM_BS_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind device service
     * @param context : context
     */
    public void unbindService(Context context) {
        TraceLog.entryLog();
        context.unbindService(mServiceConnection);
        TraceLog.exitLog();
    }

    /**
     * @brief Show Projection
     * @param showHmiRequestMode : Show Hmi request mode
     */
    public void showMirrorHmi(int showHmiRequestMode) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DM_CONNECTION_MANAGER_SHOW_MIRROR_HMI,
                showHmiRequestMode);
        DeviceMirrorConst.HmiLastMode lastMode = null;
        switch (showHmiRequestMode) {
            case DeviceConstants.ProjectionLastMode.MIRROR_DEFAULT:
                lastMode = DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT;
                break;
            case DeviceConstants.ProjectionLastMode.MIRROR_HOME:
                lastMode = DeviceMirrorConst.HmiLastMode.MIRROR_HOME;
                break;
            case DeviceConstants.ProjectionLastMode.MIRROR_MEDIA:
                lastMode = DeviceMirrorConst.HmiLastMode.MIRROR_MEDIA;
                break;
            case DeviceConstants.ProjectionLastMode.MIRROR_NAVI:
                lastMode = DeviceMirrorConst.HmiLastMode.MIRROR_NAVI;
                break;
            case DeviceConstants.ProjectionLastMode.MIRROR_PHONE:
                lastMode = DeviceMirrorConst.HmiLastMode.MIRROR_PHONE;
                break;
            default:
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Unhandled projection last mode");
                mLogUtility.warn(DeviceManagerServiceLogIds
                                .DEV_MGR_SRV_DM_CONNECTION_MANAGER_UNHANDLED_PROJECTION_LAST_MODE,
                        "UnhandledProjection",
                        "Unhandled projection last mode");
                break;
        }
        if (mDeviceMirrorManager != null && lastMode != null) {
            mDeviceMirrorManager.showMirrorHmi(lastMode);
            int lastModeValue = lastMode.ordinal();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "ProjectionLastMode : "
                    + lastModeValue);
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_DM_CONNECTION_MANAGER_PROJECTION_LAST_MODE,
                    lastModeValue);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DMCM_NULL);
            mLogUtility.warn(DeviceManagerServiceLogIds.DM_CM_SMH_MDEVICE_MIRROR_MANAGER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify Switch popup click action to DMM
     * @param clickType : Type of click
     */
    public void notifySwitchPopupClick(int clickType) {
        mLogUtility.info(DeviceManagerServiceLogIds.DCM_NOTIFY_SWITCH_POPUP_ACTION, clickType);
        if (mDeviceMirrorManager != null) {
            mDeviceMirrorManager.switchDevPopupAction(clickType);
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, DMCM_NULL);
            mLogUtility.info(DeviceManagerServiceLogIds.DCM_NOTIFY_SWITCH_POPUP_ACTION_NULL);
        }
    }

    /**
     * Runnable class to check whether DMM is started or not using timer with 300ms delay
     */
    private class DmmConnectionTimerRunnable implements Runnable {

        /**
         * @brief Constructor for {@link DmConnectionManager.DmmConnectionTimerRunnable}
         */
        public DmmConnectionTimerRunnable() {
            TraceLog.entryLog();
            mLogUtility.info(DeviceManagerServiceLogIds.DCM_START_DMM_CONNECTION_TIMER);
            TraceLog.exitLog();
        }

        /**
         * @brief Check DMM started or not in every 300ms
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            mLogUtility.info(DeviceManagerServiceLogIds.DCM_DMM_CONNECTION_TIMER_EXPIRED);
            bindService();
            TraceLog.exitLog();
        }
    }
}
