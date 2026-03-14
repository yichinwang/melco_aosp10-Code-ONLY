/**
 * @file        SystemSettingsInterfaceManager.java
 * @brief       This class creates a connection with System Settings service class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


public class SystemSettingsInterfaceManager extends ISystemSettingServiceListener.Stub implements
        ServiceConnection {

    /**
     * Instance variable for SystemSettingsServiceInterfaceManager.
     */
    private static SystemSettingsInterfaceManager sInstance = null;

    /**
     * Instance of IVehicleServiceInterface.
     */
    private ISystemSettingServiceInterface mSystemSettingServiceInterface = null;

    /**
     * variables to store corresponding enable status of vehicle settings.
     */
    private boolean mIsMissedCallNotificationEnabled;
    private boolean mIsPopUpInClusterEnabled;
    private boolean mIsPhoneRepetitionEnabled;

    /**
     * variable to store previous value of mIsPopUpInClusterEnabled;
     */
    private boolean mPreviousPopUpInCluster = false;

    /**
     * variable to store flag to check for first time notification of phone popup in cluster
     */
    private boolean mIsPopUpInClusterNotifyFirstTime = true;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of ISystemSettingsServiceNotifications
     */
    private ISystemSettingsServiceNotifications mSystemSettingsServiceNotifications = null;

    /**
     * @brief Constructor of SystemSettingsServiceInterfaceManager class.
     */
    private SystemSettingsInterfaceManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of SystemSettingsServiceInterfaceManager.
     * @return Instance of SystemSettingsServiceInterfaceManager.
     */
    public static synchronized SystemSettingsInterfaceManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new SystemSettingsInterfaceManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * Method to Bind with System Settings service through intent.
     * @param context : Context type.
     */
    public void bindSystemSettingsService(Context context) {
        TraceLog.entryLog();
        if (mSystemSettingServiceInterface == null) {
            Intent systemSettingsServiceIntent = new Intent();
            systemSettingsServiceIntent.setClassName(SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME,
                    SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                            + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Class Name:"
                    + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                    + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
            systemSettingsServiceIntent.putExtra(PhoneServiceConstants.BINDER_TYPE,
                    PhoneServiceConstants.DEFAULT_INT_VALUE);
            if (context.bindService(systemSettingsServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Service binding successful");
                mLoggerInstance.info(PhoneServiceLogIds.PS_PSM_SSIM_BIND_SYSTEM_SETTINGS_SERVICE_SUCCESS);
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Service binding failed");
                mLoggerInstance.warn(PhoneServiceLogIds.PS_PSM_SSIM_BIND_SYSTEM_SETTINGS_SERVICE_FAILURE);
            }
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
        mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(service);
        try {
            mSystemSettingServiceInterface.subscribe(this);
            initValues();
            mSystemSettingServiceInterface.subscribeSystemSettingsListener(SysInterfaceConstant
                    .Kind.NOTIFICATION_MISSED_CALLS_MESSAGE, this);
            mSystemSettingServiceInterface.subscribeSystemSettingsListener(SysInterfaceConstant
                    .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER, this);
            mLoggerInstance.info(PhoneServiceLogIds.PS_PSM_SSIM_SUBSCRIBE_SYSTEM_SETTINGS_LISTENER);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Service interface not found", remoteException);
            mLoggerInstance.warn(PhoneServiceLogIds.PS_PSM_SSIM_SUBSCRIBE_SYSTEM_SETTINGS_LISTENER_EXCEPTION,
                    remoteException.toString());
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

        try {
            if (mSystemSettingServiceInterface != null) {

                mSystemSettingServiceInterface.unsubscribe(this);
                mSystemSettingServiceInterface = null;
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "mSystemSettingServiceInterface is null");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Service connection error", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To get notification of Setting property changes
     * @param kind : int Name of Property
     * @param value : int value of Property
     * @throws RemoteException : Remote Connection exception
     */
    @Override
    public void notifyStatus(int kind, int value) throws RemoteException {
        TraceLog.entryLog();
        if (kind != PhoneServiceConstants.INVALID_VALUE && value != PhoneServiceConstants.INVALID_VALUE) {
            boolean status = convertToBoolean(value);
            if (kind == SysInterfaceConstant.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE) {
                handleNotificationMissedCallsMessage(status);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "NotifMissCallStatus:" + status);
            } else if (kind == SysInterfaceConstant.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER) {
                handlePopUpDisplayInCluster(status);
            } else if (kind == SysInterfaceConstant.Kind.PHONE_REPETITION) {
                handlePhoneRepetitionEnableStatus(status);
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Unhandled event");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialise enabled status of settings
     */
    private void initValues() {
        TraceLog.entryLog();
        if (mSystemSettingServiceInterface != null) {
            mIsMissedCallNotificationEnabled = convertToBoolean(getStatus(SysInterfaceConstant.Kind
                    .NOTIFICATION_MISSED_CALLS_MESSAGE));
            mIsPopUpInClusterEnabled = convertToBoolean(getStatus(SysInterfaceConstant
                    .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER));
            mIsPhoneRepetitionEnabled = convertToBoolean(getStatus(SysInterfaceConstant
                    .Kind.PHONE_REPETITION));
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "NotifMissCallStatus(Init):"
                    + mIsMissedCallNotificationEnabled + ",PopUpClusterEnabled:" + mIsPopUpInClusterEnabled);
            mLoggerInstance.info(PhoneServiceLogIds
                    .PS_PSM_SSIM_INIT_PHONE_POPUP_IN_CLUSTER, mIsPopUpInClusterEnabled);
            //Notify popup display in cluster for the first time
            handlePopUpDisplayInCluster(mIsPopUpInClusterEnabled);
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "mSystemSettingServiceInterface is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert integer to  boolean
     * @param value :  corresponding integer value
     * @return boolean : enabled status
     */
    private boolean convertToBoolean(int value) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return value == PhoneServiceConstants.ITEM_ENABLED;
    }

    /**
     * @brief Method to updated notify event status for missed calls
     * @param value : status of Property
     */
    private void handleNotificationMissedCallsMessage(boolean value) {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneServiceLogIds
                .PS_SYS_SRV_MISSED_CALL_NOTIFICATION_ENABLED_STATUS, value);
        mIsMissedCallNotificationEnabled = value;
        if (mSystemSettingsServiceNotifications != null) {
            mSystemSettingsServiceNotifications.notifyMissedCallsMessageStatus(value);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to updated notify event for popUps Display in cluster.
     * @param value :  status of Property
     */
    private void handlePopUpDisplayInCluster(boolean value) {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneServiceLogIds
                .PS_SYS_SRV_POPUP_CLUSTER_ENABLED_STATUS, value);
        mLoggerInstance.info(PhoneServiceLogIds
                .PS_SYS_SRV_POPUP_CLUSTER_ENABLED_STATUS_PREVIOUS, mPreviousPopUpInCluster);
        mLoggerInstance.info(PhoneServiceLogIds
                .PS_SYS_SRV_POPUP_CLUSTER_ENABLED_FIRST_TIME, mIsPopUpInClusterNotifyFirstTime);
        mIsPopUpInClusterEnabled = value;
        if (mIsPopUpInClusterNotifyFirstTime || mIsPopUpInClusterEnabled != mPreviousPopUpInCluster) {
            //notify IpcManagerService if value changed
            //notify IpcManagerService if phone popup in cluster received for the first time
            if (mSystemSettingsServiceNotifications != null) {
                mIsPopUpInClusterNotifyFirstTime = false;
                mPreviousPopUpInCluster = mIsPopUpInClusterEnabled;
                mSystemSettingsServiceNotifications.notifyPhonePopupDisplayInCluster(value);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to updated notify event for ipc repetition enable status change.
     * @param value :  phone repetition enabled status
     */
    private void handlePhoneRepetitionEnableStatus(boolean value) {
        TraceLog.entryLog();
        mIsPhoneRepetitionEnabled = value;
        if (mIsPhoneRepetitionEnabled) {
            if (mSystemSettingsServiceNotifications != null) {
                mSystemSettingsServiceNotifications.notifySystemSettingsStateChanged();
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "mSystemSettingsServiceNotifications is null");
            }
        } else {
            //do nothing.
        }
        mLoggerInstance.info(PhoneServiceLogIds.PS_SSIM_HANDLE_REPETITION_ENABLE_STATUS,
                mIsPhoneRepetitionEnabled);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "handlePhoneRepetitionEnableStatus"
                + mIsPhoneRepetitionEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get system settings values.
     * @param propertyName : int - setting id.
     * @return value corresponding to requested property..
     */
    private int getStatus(int propertyName) {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneServiceLogIds.PS_PSM_SSIM_GET_STATUS_PROPERTY_NAME, propertyName);
        int propertyValue = PhoneServiceConstants.DEFAULT_INT_VALUE;
        try {
            if (mSystemSettingServiceInterface != null) {
                propertyValue = mSystemSettingServiceInterface.getStatus(propertyName);
            } else {
                mLoggerInstance.info(PhoneServiceLogIds.PS_SYS_SRV_GET_STATUS_REMOTE_EXCEPTION,
                        "mSystemSettingServiceInterface is NULL");
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("getStatus RemoteException", remoteException);
            mLoggerInstance.warn(PhoneServiceLogIds.PS_SYS_SRV_GET_STATUS_REMOTE_EXCEPTION,
                    remoteException.getMessage());
        }
        mLoggerInstance.info(PhoneServiceLogIds.PS_PSM_SSIM_GET_STATUS_PROPERTY_VALUE, propertyValue);
        TraceLog.exitLog();
        return propertyValue;
    }

    /**
     * @brief Method to get status of corresponding system property.
     * @param type : represents the property in system settings
     * @return boolean : returns status of system property.
     */
    public boolean getSystemStatus(int type) {
        TraceLog.entryLog();
        mLoggerInstance.info(PhoneServiceLogIds.PS_SYS_SRV_GET_SYSTEM_STATUS_TYPE, type);
        boolean status = false;
        switch (type) {
            case PhoneConstants.SystemSettings.NOTIFICATION_MISSED_CALLS_MESSAGE:
                mIsMissedCallNotificationEnabled = convertToBoolean(getStatus(SysInterfaceConstant.Kind
                        .NOTIFICATION_MISSED_CALLS_MESSAGE));
                status = mIsMissedCallNotificationEnabled;
                break;
            case PhoneConstants.SystemSettings.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
                mIsPopUpInClusterEnabled = convertToBoolean(getStatus(SysInterfaceConstant
                        .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER));
                status = mIsPopUpInClusterEnabled;
                break;
            case PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS:
                mIsPhoneRepetitionEnabled = convertToBoolean(getStatus(SysInterfaceConstant
                        .Kind.PHONE_REPETITION));
                status = mIsPhoneRepetitionEnabled;
                break;
            default:
                status = false;
                break;
        }
        mLoggerInstance.info(PhoneServiceLogIds.PS_SYS_SRV_GET_SYSTEM_STATUS, status);
        TraceLog.exitLog();
        return  status;
    }

    /**
     * @brief Listener for system settings state change
     */
    public void setListener(ISystemSettingsServiceNotifications systemSettingsServiceNotifications) {
        TraceLog.entryLog();
        this.mSystemSettingsServiceNotifications = systemSettingsServiceNotifications;
        TraceLog.exitLog();
    }

}