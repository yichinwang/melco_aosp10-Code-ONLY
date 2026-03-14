/**
 * @file        VehicleFuncServiceManager.java
 * @brief       This class handle the communication with vehicle function service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction;

import static com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager.getMediaSettingsManager;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class is responsible for communication with vehicle function service.
 */
public class VehicleFuncServiceManager {

    /**
     * Member variable for keeping the instance of VehicleFuncServiceManager
     */
    private static VehicleFuncServiceManager sInstance;

    /**
     * Instance of ISystemSettingServiceInterface
     */
    private ISystemSettingServiceInterface mSystemSettingServiceInterface = null;

    /**
     * Member variable for storing IVehicleFuncListener object.
     */
    private IVehicleFuncListener mVehicleFuncListener;

    /**
     * Member variable for keeping the context
     */
    private Context mContext;

    /**
     * Member variable for RadioOffWithDoor
     */
    private int mRadioOffWithDoor;

    /**
     * Member variable for AutoOnRadio
     */
    private int mAutoOnRadio;

    /**
     * Member variable for siriusxmstatus.
     */
    private int mSiriusxmStatus = -1;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store object of SystemSettingsServiceListener
     */
    private SystemSettingsServiceListener mSystemSettingServiceListener;

    /**
     * Member variable to store object of ISystemSettingServiceListener
     */
    private SystemSettingsServiceListener.ISystemSettingServiceListener mISystemSettingServiceListener
            = (kind, value) -> {
                TraceLog.entryLog();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_NFY_STS,
                    "kind:  " + kind + ", value : " + value);
                TraceLog.log(Log.INFO, TAG, "kind:  " + kind + ", value : " + value);
                switch (kind) {
                    case SysInterfaceConstant.Kind.RADIO_OFF_WITH_DOOR:
                        notifyRadioOffWithDoorSettings(value);
                        break;
                    case SysInterfaceConstant.Kind.AUTO_ON_RADIO:
                        notifyAutoRadioOnSettings(value);
                        break;
                    case SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS:
                        Bundle bundle = new Bundle();
                        bundle.putInt(Constants.BUNDLE_TAB_STRING, Constants
                                .SIRIUSXM_SETTINGS_TAB_POSITION);
                        Intent activityIntent = mContext.getPackageManager()
                                .getLaunchIntentForPackage(Constants.MEDIA_PACKAGE_NAME);
                        if (activityIntent != null) {
                            activityIntent.putExtra(Constants.VEHICLE_EXTRA, bundle);
                            mContext.startActivity(activityIntent);
                        }
                        break;
                    default:
                        mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_PROJ_INVALID);
                        break;
                }
                TraceLog.exitLog();
            };

    /**
     * Service connected callback
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {
        /**
         * @brief Method used for service connection
         * @param name : component name.
         * @param service : IBinder  Service instance.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "VF service connected");
            mLogUtility.debug(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_SRV_CONNECTED);
            mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(service);
            TraceLog.log(Log.INFO, TAG, "mSiriusxmStatus:  " + mSiriusxmStatus);
            if (mSiriusxmStatus != -1) {
                setSiriusxmSettings(mSiriusxmStatus);
            }
            TraceLog.log(Log.INFO, TAG, "mSiriusxmStatus:  " + mSiriusxmStatus);
            mLogUtility.debug(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_CONNECTED_SIRI_SXM_STATUS, mSiriusxmStatus);
            if (mVehicleFuncListener != null) {
                mVehicleFuncListener.notifyServiceConnected();
            }
            TraceLog.exitLog();
        }

        /**
         * Method used for service disconnection
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            try {
                if (mSystemSettingServiceInterface != null) {
                    mSystemSettingServiceInterface.unsubscribeSystemSettingsListener(
                            SysInterfaceConstant.Kind.RADIO_OFF_WITH_DOOR, mSystemSettingServiceListener);
                    mSystemSettingServiceInterface.unsubscribeSystemSettingsListener(
                            SysInterfaceConstant.Kind.AUTO_ON_RADIO, mSystemSettingServiceListener);
                    mSystemSettingServiceInterface.unsubscribeSystemSettingsListener(
                            SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS, mSystemSettingServiceListener);
                    mSystemSettingServiceInterface = null;
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("onServiceDisconnected Service interface not found", remoteException);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_ON_SRV_DISCONNECTD_RMTE_EXCEPTN,
                        remoteException.getMessage());
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief private constructor for initialization.
     */
    private VehicleFuncServiceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static synchronized VehicleFuncServiceManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new VehicleFuncServiceManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Initialize the class during start up
     * @param context : Application context
     */
    public void init(Context context, IVehicleFuncListener vfListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, Constants.TAG, "VF service init ");
        mLogUtility.debug(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_INIT);
        mContext = context;
        mVehicleFuncListener = vfListener;
        if (mSystemSettingServiceListener == null) {
            mSystemSettingServiceListener = new SystemSettingsServiceListener();
            mSystemSettingServiceListener.registerListener(mISystemSettingServiceListener);
        }
        if (mSystemSettingServiceInterface == null) {
            bindService();
        } else {
            if (mVehicleFuncListener != null) {
                mVehicleFuncListener.notifyServiceConnected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize Vehicle function related settings
     */
    public void initVfSettings() {
        TraceLog.entryLog();
        mRadioOffWithDoor = getRadioOffWithDoorSettings();
        getMediaSettingsManager().getMediaSettingsValues().setRadioOffWithDoor(mRadioOffWithDoor);
        mAutoOnRadio = getAutoOnRadioSettings();
        getMediaSettingsManager().getMediaSettingsValues().setAutoOnRadio(mAutoOnRadio);
        try {
            mSystemSettingServiceInterface.subscribeSystemSettingsListener(
                    SysInterfaceConstant.Kind.RADIO_OFF_WITH_DOOR, mSystemSettingServiceListener);
            mSystemSettingServiceInterface.subscribeSystemSettingsListener(
                    SysInterfaceConstant.Kind.AUTO_ON_RADIO, mSystemSettingServiceListener);
            mSystemSettingServiceInterface.subscribeSystemSettingsListener(
                    SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS, mSystemSettingServiceListener);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("initVfSettings Service interface not found", remoteException);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_ON_SRV_CONNECTD_RMTE_EXCEPTN,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Off With Door Status to Vf service
     * @param radioOffWithDoorSettings : Radio off status
     */
    public void setRadioOffWithDoorSettings(int radioOffWithDoorSettings) {
        TraceLog.log(Log.INFO, TAG, "setRadioOffWithDoorSettings to VF: " + radioOffWithDoorSettings);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_RAD_OFF_WITH_VALUE_TO_VF,
                radioOffWithDoorSettings);
        try {
            mSystemSettingServiceInterface.setStatus(
                SysInterfaceConstant.Kind.RADIO_OFF_WITH_DOOR, radioOffWithDoorSettings);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioOffWithDoorSettings VsmServiceInterface RemoteException", remoteException);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_RAD_OFF_WITH_VALUE_TO_VF_RMTE_EXCEPTN,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Radio Off With Door settings from Vf service
     * @return int : Radio Off With Door status
     */
    public int getRadioOffWithDoorSettings() {
        TraceLog.entryLog();
        try {
            mRadioOffWithDoor = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.RADIO_OFF_WITH_DOOR);
            TraceLog.log(Log.INFO, TAG, "RadioOffWithDoor from VF: " + mRadioOffWithDoor);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_RAD_OFF_WITH_VALUE_FROM_VF,
                    mRadioOffWithDoor);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("getRadioOffWithDoorSettings VsmServiceInterface RemoteException", remoteException);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_RAD_OFF_WITH_VALUE_FROM_VF_RMTE_EXCEPTN,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
        return mRadioOffWithDoor;
    }

    /**
     * @brief Method to save Radio Off With Door Status from Vf service
     * @param radioOffWithDoorSettings : Radio off status
     */
    public void notifyRadioOffWithDoorSettings(int radioOffWithDoorSettings) {
        TraceLog.entryLog();
        mRadioOffWithDoor = radioOffWithDoorSettings;
        getMediaSettingsManager().getMediaSettingsValues().setRadioOffWithDoor(mRadioOffWithDoor);
        getMediaSettingsManager().notifyRadioOffWithDoorSettings(radioOffWithDoorSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set auto radio settings to Vf service
     * @param autoOnRadioSettings : Auto on Radio status
     */
    public void setAutoOnRadioSettings(int autoOnRadioSettings) {
        TraceLog.log(Log.INFO, TAG, "setAutoOnRadioSettings to VF: " + autoOnRadioSettings);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_TO_VF,
                autoOnRadioSettings);
        try {
            mSystemSettingServiceInterface.setStatus(
                    SysInterfaceConstant.Kind.AUTO_ON_RADIO, autoOnRadioSettings);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setAutoOnRadioSettings VsmServiceInterface RemoteException", remoteException);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_TO_VF_RMTE_EXCEPTN,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get auto radio settings from Vf service
     * @return int : Auto on Radio status
     */
    public int getAutoOnRadioSettings() {
        TraceLog.entryLog();
        try {
            mAutoOnRadio = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.AUTO_ON_RADIO);
            TraceLog.log(Log.INFO, TAG, "AutoOnRadio from VF: " + mAutoOnRadio);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_FROM_VF,
                    mAutoOnRadio);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("getAutoOnRadioSettings VsmServiceInterface RemoteException", remoteException);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_FROM_VF_RMTE_EXCEPTN,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
        return mAutoOnRadio;
    }

    /**
     * @brief Method to save auto radio settings from Vf service
     * @param autoOnRadioSettings : Auto on Radio status
     */
    public void notifyAutoRadioOnSettings(int autoOnRadioSettings) {
        TraceLog.entryLog();
        mAutoOnRadio = autoOnRadioSettings;
        getMediaSettingsManager().getMediaSettingsValues().setAutoOnRadio(mAutoOnRadio);
        getMediaSettingsManager().notifyAutoRadioOnSettings(autoOnRadioSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Siriusxm settings availability.
     * @param value : Siriusxm settings available status.
     */
    public void setSiriusxmSettings(int value) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "value:  " + value);
        try {
            if (mSystemSettingServiceInterface != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_FROM_VF_SET_SXM_SETTINGS, value);
                mSystemSettingServiceInterface.setStatus(
                        SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS_AVAILABILITY, value);
                mSiriusxmStatus = -1;
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_AUTO_ON_RADIO_FROM_VF_SET_SXM_SETTINGS_NULL,
                        value);
                mSiriusxmStatus = value;
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for binding Vehicle Function service.
     */
    private void bindService() {
        TraceLog.entryLog();
        if (mContext != null) {
            Intent vehicleServiceIntent = new Intent();
            vehicleServiceIntent.setClassName(SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME,
                    SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                            + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
            if (mContext.bindService(vehicleServiceIntent, mServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                TraceLog.log(Log.DEBUG, Constants.TAG, "VF service binding success");
                mLogUtility.debug(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_BIND_SUCCESS);
            } else {
                TraceLog.log(Log.DEBUG, Constants.TAG, "VF service binding failed");
                mLogUtility.debug(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_BIND_FAIL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Method to unsubscribe system Settings Listeners.
     */
    public void unSubscribeSettingsListeners() {
        TraceLog.entryLog();

        if (mSystemSettingServiceInterface != null) {
            try {
                TraceLog.log(Log.INFO, Constants.TAG, "Unsubscribing System settings Listeners...");
                mSystemSettingServiceInterface.unsubscribeSystemSettingsListener(
                        SysInterfaceConstant.Kind.RADIO_OFF_WITH_DOOR, mSystemSettingServiceListener);
                mSystemSettingServiceInterface.unsubscribeSystemSettingsListener(
                        SysInterfaceConstant.Kind.AUTO_ON_RADIO, mSystemSettingServiceListener);

            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("unSubscribeSettingsListeners Service interface not found", remoteException);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_VF_SRV_MGR_ON_SRV_CONNECTD_RMTE_EXCEPTN,
                        remoteException.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "mSystemSettingServiceInterface null!");
        }
        TraceLog.exitLog();
    }

    /**
     * Listener interface to be implemented for onState change notifications
     */
    public interface IVehicleFuncListener {
        /**
         * @brief Function which will be invoked when service is connected
         */
        void notifyServiceConnected();
    }
}
