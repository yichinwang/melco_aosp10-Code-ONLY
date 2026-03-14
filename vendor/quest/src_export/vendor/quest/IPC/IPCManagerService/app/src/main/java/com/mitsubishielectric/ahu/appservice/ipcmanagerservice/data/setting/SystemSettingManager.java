/**
 * @file      SystemSettingManager.java
 * @brief     SystemSettingManager class collect the
 *            and manage update phone PhoneRepetition proxy value.
 * @see       BrowsingInfoReqDataManager;
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.setting;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestQueueManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicInfoMessage;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

/**
 * @brief Class to manage the phone repetition
 *        proxy value for Phone browsing message check.
 */
public class SystemSettingManager implements ServiceConnection {

    /**
     * Member variable for keeping the instance of SystemSettingManager
     */
    private static SystemSettingManager sSystemSettings;

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of mAudioState initialization.
     */
    private boolean mPhoneRepetition;

    /**
     * Instance of mNavState initialization.
     */
    private boolean mNavRepetition;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private ISystemSettingServiceInterface mSystemSettingServiceInterface;

    /**
     * Variable to store object of System setting listener.
     */
    private ISystemSettingServiceListener mSystemSettingServiceListener
            = new ISystemSettingServiceListener.Stub() {
                @Override
                public void notifyStatus(int kind, int value) throws RemoteException {

                    mLogUtility.debug(IpcServiceManagerConstants.IPC_SYSTEM_SETTING_ACK,
                            "Phone Repetition Data from Setting service : " + kind
                                    + " : Value " + value);
                    if (kind == SysInterfaceConstant.Kind.DISPLAY_PHONE_REPETITION) {
                        verifyStatus(value);
                    } else if (kind == SysInterfaceConstant.Kind.DISPLAY_NAV_TURN_BY_TURN) {
                        verifyNavigationStatus(value);
                    } else {
                        TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                                "Data from Setting service : " + kind + " : " + value);
                    }
                }
            };

    /**
     * @brief Default constructor
     */
    private SystemSettingManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static SystemSettingManager getInstance() {
        synchronized (SystemSettingManager.class) {
            if (sSystemSettings == null) {
                sSystemSettings = new SystemSettingManager();
            }
        }
        return sSystemSettings;
    }

    /**
     * Method to Bind with System Settings service through intent.
     * @param context : Context type.
     */
    public void bindSystemSettingsService(Context context) {
        entryLog();
        mContext = context;
        if (context != null && mSystemSettingServiceInterface == null) {

            Intent systemSettingsServiceIntent = new Intent();
            systemSettingsServiceIntent.setClassName(
                    SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME,
                    SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                            + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);

            systemSettingsServiceIntent.putExtra(
                    IpcServiceManagerConstants.IPC_SERVICE_MANAGER_BINDER_TYPE,
                    IpcServiceManagerConstants.DEFAULT_BUNDLE_INT_VALUE);

            if (context.bindService(systemSettingsServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.debug(IpcServiceManagerConstants.IPC_SYSTEM_SETTING_BINDING_SUCCESS,
                        "Service binding successful");
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.IPC_SYSTEM_SETTING_BINDING_FAILED,
                        "Service binding failed");
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                    "binding mSystemSettingServiceInterface/context is null");
        }
        exitLog();
    }


    /**
     * @brief Method to set System Setting binder to MediaAudioManager.
     * @param mSystemSettingManager SystemSettingManager mode binder.
     */
    private void setSystemSettingManagerBinder(IBinder mSystemSettingManager) {
        mSystemSettingServiceInterface =
                ISystemSettingServiceInterface.Stub.asInterface(mSystemSettingManager);
        subscribingPhoneRepetitionListener();
        subscribingNavRepetitionListener();
        /*
         * Getting current phone repetition status.
         */
        getPhoneStatus();

        /*
         * Getting current Navigation repetition status.
         */
        getNavigationStatus();
    }

    /**
     * @brief Subscribing the System setting listener.
     */
    private void subscribingPhoneRepetitionListener() {

        if (mSystemSettingServiceInterface != null) {
            try {
                mSystemSettingServiceInterface.subscribeSystemSettingsListener(SysInterfaceConstant
                        .Kind.DISPLAY_PHONE_REPETITION, mSystemSettingServiceListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Exception on System setting Subscription in PhoneRep Listener", e);
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_SYSTEM_SETTING_SUBSCRIPTION_FAILED,
                    "System setting Subscription failed in PhoneRep Listener");
        }
    }

    /**
     * @breif Method to get the phone repetition status.
     */
    private void getPhoneStatus() {
        try {
            if (mSystemSettingServiceInterface != null) {
                int status = mSystemSettingServiceInterface.getStatus(SysInterfaceConstant
                        .Kind.DISPLAY_PHONE_REPETITION);
                verifyStatus(status);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                        "getPhoneStatus mSystemSettingServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Exception on System setting get Phone status", e);
        }
    }

    /**
     * @brief Method to verify the phone repetition status.
     * @param status Phone repetition status
     */
    private void verifyStatus(int status) {
        if (status == 1) {
            mPhoneRepetition = true;
        } else {
            if (mPhoneRepetition) {
                addClearCommand();
            }
            mPhoneRepetition = false;
        }

    }

    /**
     * @brief Subscribing the System setting listener.
     */
    private void subscribingNavRepetitionListener() {

        if (mSystemSettingServiceInterface != null) {
            try {
                mSystemSettingServiceInterface.subscribeSystemSettingsListener(SysInterfaceConstant
                        .Kind.DISPLAY_NAV_TURN_BY_TURN, mSystemSettingServiceListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Exception on System setting Subscription in NavRep Listener", e);
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_SYSTEM_SETTING_SUBSCRIPTION_FAILED,
                    "System setting Subscription failed in NavRep Listener");
        }
    }

    /**
     * @breif Method to get the Navigation repetition status.
     */
    private void getNavigationStatus() {
        try {
            if (mSystemSettingServiceInterface != null) {
                int status = mSystemSettingServiceInterface.getStatus(SysInterfaceConstant
                        .Kind.DISPLAY_NAV_TURN_BY_TURN);
                verifyNavigationStatus(status);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                        "getNavigationStatus mSystemSettingServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Exception on System setting get Navigation status", e);
        }
    }

    /**
     * @brief Method to verify the phone Navigation status.
     * @param status Navigation repetition status
     */
    private void verifyNavigationStatus(int status) {
        if (status == 1) {
            mNavRepetition = true;
        } else {
            mNavRepetition = false;
        }

    }

    /**
     * @brief Method to add clear command when PhoneRepetition PROXI
     *        transition frm ON to OFF status.
     */
    private void addClearCommand() {
        entryLog();
        if (Util.getInstance().isVehicleToro() || Util.getInstance().isVehicleStrada()
                || Util.getInstance().isVehicleRenegade() || Util.getInstance().isVehicleToroMca()
                || Util.getInstance().isVehicle363() || Util.getInstance().isVehicle376()) {

            mLogUtility.debug(IpcServiceManagerConstants.IPC_PHONE_REP_CLEAR_CMD_ADDED_IN_QUEUE,
                    "PhoneRepetition status" + mPhoneRepetition);
            TelematicInfoMessage mTelematicInfoMessage = new TelematicInfoMessage(IpcManagerConstants
                    .PhoneInfoCode.CLEAR_PHONE, null, null, null);
            mTelematicInfoMessage.setRequestType(IpcServiceManagerConstants
                    .MessageDataType.TELEMATIC_PHONE);
            RequestQueueManager.getInstance().enqueueRequest(mTelematicInfoMessage);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.IPC_PHONE_REP_CLEAR_CMD_INVALID_VEHICLE_MODEL,
                    "Vehicle Model : " + Util.getInstance().getVehicleModelName());
        }
        exitLog();
    }

    /**
     * @brief Method to get the PhoneRepetition status.
     * @return PhoneRepetition status.
     */
    public boolean getPhoneRepetitionStatus() {
        return mPhoneRepetition;
    }

    /**
     * @brief Method to get the NavRepetition status.
     * @return NavRepetition status.
     */
    public boolean getNavRepetitionStatus() {
        return mNavRepetition;
    }

    /**
     * @brief UnSubscribing the System setting listener.
     */
    private void unsubscribeSystemSetting() {
        if (mSystemSettingServiceInterface != null) {
            try {
                mSystemSettingServiceInterface.unsubscribeSystemSettingsListener(SysInterfaceConstant
                        .Kind.DISPLAY_PHONE_REPETITION, mSystemSettingServiceListener);
                mSystemSettingServiceInterface.unsubscribeSystemSettingsListener(SysInterfaceConstant
                        .Kind.DISPLAY_NAV_TURN_BY_TURN, mSystemSettingServiceListener);
                mSystemSettingServiceInterface = null;
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Exception on System setting UnSubscription", e);
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.NULL_INTERFACE, "mSystemSettingServiceInterface is null");
            TraceLog.log(Log.INFO, IpcServiceManagerConstants.TAG,
                    "System setting UnSubscription failed.");
        }
    }


    /**
     * @brief Method to set the setting list.
     * @param propertyName : int - setting id.
     * @return value corresponding to requested property..
     */
    public int getStatus(int propertyName) {
        int propertyValue = IpcServiceManagerConstants.DEFAULT_INT_VALUE;
        try {
            if (mSystemSettingServiceInterface != null) {
                propertyValue = mSystemSettingServiceInterface.getStatus(propertyName);
                mLogUtility.debug(IpcServiceManagerConstants.IPC_MANAGER_SYSTEM_SETTING_SERVICE_GET_VALUES,
                        new Integer[]{propertyName, propertyValue});
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.NULL_INTERFACE, "mSystemSettingServiceInterface is null");

            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
            mLogUtility.warn(IpcServiceManagerConstants.IPC_MANAGER_SYSTEM_SETTING_SERVICE_GET_VALUE_ERROR,
                    e.getMessage());

        }
        return propertyValue;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        setSystemSettingManagerBinder(service);
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        unsubscribeSystemSetting();
        if (mContext != null) {
            bindSystemSettingsService(mContext);
        }
    }

    /**
     * @return byte array values.
     * @brief To get System Settings Feature Values.
     */
    public byte[] getSystemSettingsFeatureValues(int kind) {
        byte[] data = null;
        try {
            if (mSystemSettingServiceInterface != null) {
                data = mSystemSettingServiceInterface.getStatusInByteArray(kind);
                mLogUtility.debug(IpcServiceManagerConstants.IPC_MANAGER_SYSTEM_SETTINGS_SERVICE_GET_VALUES_BYTE_ARRAY,
                        Arrays.toString(data));
            } else {
                mLogUtility.warn(IpcServiceManagerConstants
                                .IPC_MANAGER_SYSTEM_SETTINGS_SERVICE_GET_BYTE_ARRAY_VALUE_ERROR,
                        "System setting service binding failed.");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getStatusInByteArray() exception occured", e);
            mLogUtility.warn(IpcServiceManagerConstants.IPC_MANAGER_SYSTEM_SETTINGS_SERVICE_GET_BYTE_ARRAY_VALUE_ERROR,
                    e.getMessage());

        }
        return data;
    }
}
