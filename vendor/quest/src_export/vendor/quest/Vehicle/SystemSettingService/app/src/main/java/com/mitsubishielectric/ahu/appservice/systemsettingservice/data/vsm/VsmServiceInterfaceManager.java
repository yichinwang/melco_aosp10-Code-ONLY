/**
 * @file VsmServiceInterfaceManager.java
 * @brief VsmServiceInterfaceManager This class creates a connection with vehicle service
 * class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.vsm;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.HashMap;

/**
 * @brief VsmServiceInterfaceManager class creates a connection with vehicle service class.
 */
public final class VsmServiceInterfaceManager extends IVsmServiceListener.Stub implements
        ServiceConnection {

    /**
     * Instance variable for VsmServiceInterfaceManager.
     */
    private static VsmServiceInterfaceManager sInstance = new VsmServiceInterfaceManager();

    /**
     * Instance of IVehicleServiceInterface.
     */
    private IVsmServiceInterface mVsmServiceInterface = null;
    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Hashmap to set the value when interface is null
     */
    private HashMap<Integer, Integer> mProprtyValue;

    /**
     * Instance of SystemSettingManager.
     */
    private SystemSettingManager mSystemSettingManager;

    /**
     * instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * @brief Constructor of VsmServiceInterfaceManager class.
     */
    private VsmServiceInterfaceManager() {
        TraceLog.entryLog();
        mProprtyValue = new HashMap<>();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @return Instance of VsmServiceInterfaceManager.
     * @brief To get the Instance of VsmServiceInterfaceManager.
     */
    public static VsmServiceInterfaceManager getInstance() {
        return sInstance;
    }


    /**
     * Method to Bind with vehicle service through intent.
     *
     * @param context : Context type.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        mContext = context;

        if (mVsmServiceInterface == null) {

            Intent vehicleServiceIntent = new Intent();
            vehicleServiceIntent.setClassName(VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME,
                    VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME
                            + VsmServiceInterfaceConstants.VSM_SERVICE_CLASS_NAME);
            log("class name", VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME
                    + VsmServiceInterfaceConstants.VSM_SERVICE_CLASS_NAME);
            vehicleServiceIntent.putExtra(SystemSettingServiceConstant.BINDER_TYPE,
                    SystemSettingServiceConstant.DEFAULT_BUNDLE_INT_VALUE);
            if (context.bindService(vehicleServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                log(Log.INFO, SystemSettingServiceConstant.TAG, "VSMbindService Service binding successful");
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_BINDING_SUCCESSFUL);
            } else {
                log(Log.INFO, SystemSettingServiceConstant.TAG, "Service binding failed");
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_BINDING_FAILED);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @param propertyName  : int - setting id.
     * @param propertyValue : int - setting value.
     * @brief Method to set the setting list.
     */
    public void setStatus(int propertyName, int propertyValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "VSMInfmanger_propertyName:" + propertyName + "propertyValue:" + propertyValue);
        if (mVsmServiceInterface != null) {
            try {
                Log.d("SSS_VSMinterface", "setstatus_Proprtyname" + propertyName + "val" + propertyValue);
                mVsmServiceInterface.setStatus(propertyName, propertyValue);
            } catch (RemoteException e) {
                mLoggerInstance.warn(SystemSettingServiceLogId.SET_STATUS_REMOTE_EXCEPTION, e.toString());
                e.printStackTrace();
            } catch (NullPointerException ex) {
                mLoggerInstance.warn(SystemSettingServiceLogId.SET_STATUS_REMOTE_EXCEPTION, ex.toString());
            }
        } else {
            mSystemSettingManager = SystemSettingManager.getInstance();
            if (mSystemSettingManager != null) {
                mSystemSettingManager.bindService();
            }
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "VSM binder is null");
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_VSM_BINDER_NULL);
            mProprtyValue.put(propertyName, propertyValue);
        }

        TraceLog.exitLog();
    }

    /**
     * @param propertyName : int - setting id.
     * @return value corresponding to requested property..
     * @brief Method to set the setting list.
     */
    public int getStatus(int propertyName) {
        int propertyValue = SystemSettingServiceConstant.DEFAULT_BUNDLE_INT_VALUE;
        if (mVsmServiceInterface != null) {
            try {
                propertyValue = mVsmServiceInterface.getStatus(propertyName);
            } catch (RemoteException e) {
                mLoggerInstance.warn(SystemSettingServiceLogId.GET_STATUS_REMOTE_EXCEPTION, e.toString());
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_VSM_BINDER_NULL_GETSTATUS);
        }
        return propertyValue;
    }

    /**
     * @param name    : Component name.
     * @param service : Service object.
     * @brief Method invokes when service is connected.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        mVsmServiceInterface = IVsmServiceInterface.Stub.asInterface(service);
        try {
            mVsmServiceInterface.subscribe(this);
            Log.d("onServiceConnected", "VSM Service connected ");
            onCallPendingStatus();


        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_INTERFACE_NOT_FOUND, remoteException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes for items pending when service is connected
     */
    public void onCallPendingStatus() {
        if (mUtil.isPNetArchitecture()) {
            try {
                int defaultLanguage = mProprtyValue.get(VsmServiceInterfaceConstants.Kind.LANGUAGE);
                setStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE, defaultLanguage);
            } catch (NullPointerException e) {
                TraceLog.log("Service interface not found", e.getMessage());
            }
        } else {
            TraceLog.log("Not isPNetArchitecture ", "onCallPendingStatus");

        }
    }


    /**
     * @param name : Component Name.
     * @brief Method invokes when service is disconnected.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        mVsmServiceInterface = null;
        if (mContext != null) {
            bindService(mContext);
        }
        TraceLog.exitLog();
    }

    /**
     * @param propertyName  : int Name of Property
     * @param propertyValue : int value of Property
     * @throws RemoteException : Remote Connection exception
     * @brief To get notification of Setting property changes
     */
    @Override
    public void notifyStatus(int propertyName, int propertyValue)
            throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "VSMinterfaceNotifyStatus-" + propertyName + "value" + propertyValue);
        mSystemSettingManager = SystemSettingManager.getInstance();
        if (mSystemSettingManager.isTelematicKind(propertyName)) {
            if (propertyName == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24) {
                if (propertyValue == CpuComServiceConstants.HourMode.HOUR_12) {
                    propertyValue = VsmServiceConstants.HourModeId.HOUR_12;
                } else if (propertyValue == CpuComServiceConstants.HourMode.HOUR_24) {
                    propertyValue = VsmServiceConstants.HourModeId.HOUR_24;
                } else {
                    log(Log.INFO, SystemSettingServiceConstant.TAG, "vsmServiceInterfaceManager "
                            + "notifyStatus Telematic kind timeformat 12 24 not handled "
                            + propertyName + propertyValue);
                }
            } else {
                log(Log.INFO, SystemSettingServiceConstant.TAG, "vsmServiceInterfaceManager "
                        + "notifyStatus Telematic kind not handled" + propertyName + propertyValue);
            }

            if (propertyName != VsmServiceInterfaceConstants.Kind.LANGUAGE
                    && propertyName != VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE
                    && propertyName != VsmServiceInterfaceConstants.Kind.GEOLOCATION
                    && propertyName != VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE
                    && propertyName != VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE
                    && propertyName != VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND) {
                mSystemSettingManager.notifyStatus(propertyName, propertyValue);
            }
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY
                || propertyName == VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID
                || propertyName == VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES
                || propertyName == VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES
                || propertyName == VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES
                || propertyName == VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE
                || propertyName == VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE
                || propertyName == VsmServiceInterfaceConstants.Kind.SVC_DELAY
                || propertyName == VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES
                || propertyName == VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "VsmCamera: " + propertyName + " Value: " + propertyValue);
            if (propertyName == VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID) {
                propertyName = VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES;
            } else if (propertyName == VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY) {
                propertyName = VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY;
            } else {
                log(Log.INFO, SystemSettingServiceConstant.TAG, "vsmServiceInterfaceManager "
                        + "notifyStatus not Telematic kind not handled" + propertyName + propertyValue);
            }
            mSystemSettingManager.notifyStatus(propertyName, propertyValue);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION) {
            mSystemSettingManager.getPropertyValueMap().put(propertyName, propertyValue);
            mSystemSettingManager.notifyStatus(propertyName, propertyValue);
            mSystemSettingManager.notifyStatus(VsmServiceInterfaceConstants.Kind
                    .PHONE_POP_UPS_DISPLAY_IN_CLUSTER, propertyValue);
        } else if (propertyName == VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION) {
            mSystemSettingManager.getPropertyValueMap().put(propertyName, propertyValue);
            mSystemSettingManager.notifyStatus(propertyName, propertyValue);
            mSystemSettingManager.notifyStatus(VsmServiceInterfaceConstants.Kind
                    .DISPLAY_NAV_TURN_BY_TURN, propertyValue);
        } else {
            log(Log.INFO, SystemSettingServiceConstant.TAG, "vsmServiceInterfaceManager "
                    + "notifyStatus not handled" + propertyName + propertyValue);
        }
        TraceLog.exitLog();
    }

}


