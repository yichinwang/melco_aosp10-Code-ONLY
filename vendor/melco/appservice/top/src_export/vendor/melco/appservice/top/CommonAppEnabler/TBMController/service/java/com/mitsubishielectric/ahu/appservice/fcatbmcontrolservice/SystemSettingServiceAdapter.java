/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice;

import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;

import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IPrivacyModeChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IResetCallBack;

import com.fca.uconnect.managers.ITBMController;

public final class SystemSettingServiceAdapter {
    private ISystemSettingServiceInterface mService;

    private final RemoteCallbackList<IPrivacyModeChangeCallback> mPrivacyModeChangeCallbackList =
            new RemoteCallbackList<>();
    private final RemoteCallbackList<IResetCallBack> mResetCallBackList = new RemoteCallbackList<>();

    /**
     * Establishes connection to System Setting Service
     *
     * @param context context needed to bind
     */
    public void ConnectToSystemSettingService(Context context) {
        ComponentName componentName =
            new ComponentName(SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME,
                SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME +
                SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
        Intent intent = new Intent();
        intent.setComponent(componentName);

        if(!context.bindService(intent, mSystemSettingServiceConnection, context.BIND_AUTO_CREATE)) {
            MLog.e(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_SSS_BIND_FAILED);
        }
    }

    private ISystemSettingServiceListener mPrivacyModeCallbacklistener = new ISystemSettingServiceListener.Stub() {

        /**
         * @brief  This interface notifies the change in kind value.
         * @param  kind : Kind constant .
         * @param  value : Change kind value.
         */
        public void notifyStatus(int kind, int value) {
            synchronized(SystemSettingServiceAdapter.class) {
                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_SSS_NOTIFY_PRIVACY, kind, value);

                int i = mPrivacyModeChangeCallbackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                        mPrivacyModeChangeCallbackList.getBroadcastItem(i).onPrivacyModeChanged(value == 1);
                    } catch (RemoteException e) {
                    }
                }
                mPrivacyModeChangeCallbackList.finishBroadcast();
            }
        }
    };

    private ISystemSettingServiceListener mResetCallbacklistener = new ISystemSettingServiceListener.Stub() {

        /**
         * @brief  This interface notifies the change in kind value.
         * @param  kind : Kind constant .
         * @param  value : Change kind value.
         */
        public void notifyStatus(int kind, int value) {
            synchronized(SystemSettingServiceAdapter.class) {
                int resetType;
                boolean isAck = true;

                MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                      FcaTbmControlServiceLog.LOG_ID_SSS_NOTIFY_RESET, kind, value);

                switch(kind) {
                    case SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ACK:
                        resetType = ITBMController.TYPE_RESET_RESTORE_APP;
                        break;
                    case SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ACK:
                        resetType = ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA;
                        break;
                    case SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ACK:
                        resetType = ITBMController.TYPE_RESET_RESTORE_DEFAULT_SETTING;
                        break;
                    case SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ERR:
                        isAck = false;
                        resetType = ITBMController.TYPE_RESET_RESTORE_APP;
                        break;
                    case SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ERR:
                        isAck = false;
                        resetType = ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA;
                        break;
                    case SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ERR:
                        isAck = false;
                        resetType = ITBMController.TYPE_RESET_RESTORE_DEFAULT_SETTING;
                        break;
                    default:
                        return;
                }

                int i = mResetCallBackList.beginBroadcast();
                while (i > 0) {
                    i--;
                    try {
                          if(isAck) {
                              mResetCallBackList.getBroadcastItem(i).onResetAckReceived(resetType);
                          } else {
                              mResetCallBackList.getBroadcastItem(i).onResetFail(resetType);
                          }
                    } catch (RemoteException e) {
                    }
                }
                mResetCallBackList.finishBroadcast();
            }
        }

    };

    private final ServiceConnection mSystemSettingServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            if (iBinder == null) {
                MLog.e(FcaTbmControlServiceLog.FUNC_ID,
                       FcaTbmControlServiceLog.LOG_ID_SSS_CONNECTED_NULL);
                return;
            }

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_SSS_CONNECTED);

            mService = ISystemSettingServiceInterface.Stub.asInterface(iBinder);

            try {
                mService.subscribeSystemSettingsListener(
                        SysInterfaceConstant.Kind.GEOLOCATION, mPrivacyModeCallbacklistener);

                mService.subscribeSystemSettingsListener(
                        SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ACK, mResetCallbacklistener);
                mService.subscribeSystemSettingsListener(
                        SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ACK, mResetCallbacklistener);
                mService.subscribeSystemSettingsListener(
                        SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ACK, mResetCallbacklistener);

                mService.subscribeSystemSettingsListener(
                        SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ERR, mResetCallbacklistener);
                mService.subscribeSystemSettingsListener(
                        SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ERR, mResetCallbacklistener);
                mService.subscribeSystemSettingsListener(
                        SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ERR, mResetCallbacklistener);
            } catch (RemoteException e) {
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_SSS_DISCONNECTED);

            mService = null;
        }
    };

    public SystemSettingServiceAdapter() {
        mService = null;
    }

    /**
     * Terminates connection to System Setting Service
     *
     */
    public void DisconnectFromSystemSettingService() {
        //For further usage
    }

    /**
     * Ask the System Setting Service to perform a reset.
     *
     * @param Reset_Type
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean Reset(int Reset_Type) {
        int resetType;

        if (mService == null) return false;

        switch(Reset_Type) {
          case ITBMController.TYPE_RESET_RESTORE_APP:
            resetType = SysInterfaceConstant.Kind.RESET_RESTORE_APPS;
            break;
          case ITBMController.TYPE_RESET_CLEAR_PERSONAL_DATA:
            resetType = SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA;
            break;
          case ITBMController.TYPE_RESET_RESTORE_DEFAULT_SETTING:
            resetType = SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT;
            break;
          default:
            return false;
        }

        try {
            mService.setStatus(resetType, 0);
            return mService.getStatus(resetType) == 0;
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the privacy mode on/off state.
     *
     * @return true for privacy mode on and false for privacy mode off.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean getPrivacyMode() {
        if (mService == null) {
            return false;
        }

        try {
            return mService.getStatus(SysInterfaceConstant.Kind.GEOLOCATION) == 1;
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Set privacy mode on or off.
     *
     * @param privacyMode to turn privacy mode on (true) or off (false).
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean setPrivacyMode(boolean privacyMode) {
        if (mService == null) {
            return false;
        }
        int setVal = privacyMode ? 1 : 0;

        try {
            mService.setStatus(SysInterfaceConstant.Kind.GEOLOCATION, setVal);
            return mService.getStatus(SysInterfaceConstant.Kind.GEOLOCATION) == setVal;
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers a call back for privacy mode Changes.
     *
     * @param fcaPrivacyModeChange is a privacy mode call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean registerPrivacyModeChange(IPrivacyModeChangeCallback fcaPrivacyModeChange) {
        if (mService == null) {
            return false;
        }

        return mPrivacyModeChangeCallbackList.register(fcaPrivacyModeChange);
    }

    /**
     * Unregisters a call back for privacy mode Changes.
     *
     * @param fcaPrivacyModeChange is a privacy mode call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public synchronized boolean unregisterPrivacyModeChange(IPrivacyModeChangeCallback fcaPrivacyModeChange) {
        if (mService == null) {
            return false;
        }

        return mPrivacyModeChangeCallbackList.unregister(fcaPrivacyModeChange);
    }

    /**
     * Registers a call back for an app reset or clear personal data.
     *
     * @param callBack for TBM ack or failure.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean registerResetCallback(IResetCallBack resetCallBack) {
        if (mService == null) {
            return false;
        }

        return mResetCallBackList.register(resetCallBack);
    }

    /**
     * Unregisters a call back for an app reset or clear personal data.
     *
     * @param callBack for TBM ack or failure.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean unregisterResetCallback(IResetCallBack resetCallBack) {
        if (mService == null) {
            return false;
        }

        return mResetCallBackList.unregister(resetCallBack);
    }
}
