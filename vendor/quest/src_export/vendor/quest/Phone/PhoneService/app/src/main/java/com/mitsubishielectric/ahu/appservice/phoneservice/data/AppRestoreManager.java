/**
 * @file       AppRestoreManager.java
 * @brief      This file handles all contacts and call related functionality.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Anandhu Nair
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.fca.uconnectservice.IRestoreStatus;

/**
 * Class used to handle app restore events.
 */
public class AppRestoreManager {
    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLoggerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Variable to store the single ton object of app manager.
     */
    private static AppRestoreManager sInstance;

    /**
     * Saves the Context.
     */
    private Context mContext = null;

    /**
     * Object used to register {@link IRestoreStatus}.
     */
    @Nullable
    private IRestoreStatus mRestoreStatus;

    /**
     * Variable to store the object of {@link RestoreStatusListener}
     */
    @Nullable
    private RestoreStatusListener mRestoreStatusListener;

    /**
     * @brief Method used for service connection and disconnection
     */
    private final ServiceConnection mRestoreConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onServiceConnected");
            if (service != null) {
                mRestoreStatus = IRestoreStatus.Stub.asInterface(service);
                registerRestoreCallback();
                sLoggerInstance.info(PhoneServiceLogIds.ASM_SERVICE_CONNECTED);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onServiceDisconnected");
            unRegisterRestoreCallback();
            mRestoreStatus = null;
            sLoggerInstance.info(PhoneServiceLogIds.ASM_SERVICE_DISCONNECTED);
            }
        };

    /**
     * @brief Method used to register {@link com.fca.uconnectservice.IRestoreStatusCallback}
     */
    public void registerRestoreCallback() {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "registerRestoreCallback");
        if (mRestoreStatus != null) {
            try {
                mRestoreStatus.registerCallback(mRestoreStatusListener);
                sLoggerInstance.info(PhoneServiceLogIds.ASM_REGISTER_CALLBACK);
            } catch (RemoteException e) {
                sLoggerInstance.warn(PhoneServiceLogIds
                        .ASM_REGISTER_CALLBACK_REMOTE_EXCEPTION, e.getMessage());
            }
        }
    }

    /**
     * @brief Method used to un-register {@link com.fca.uconnectservice.IRestoreStatusCallback}
     */
    public void unRegisterRestoreCallback() {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "unRegisterRestoreCallback");
        if (mRestoreStatus != null) {
            try {
                mRestoreStatus.unregisterCallback(mRestoreStatusListener);
                sLoggerInstance.info(PhoneServiceLogIds.ASM_UNREGISTER_CALLBACK);
            } catch (RemoteException e) {
                sLoggerInstance.warn(PhoneServiceLogIds
                        .ASM_UNREGISTER_CALLBACK_REMOTE_EXCEPTION, e.getMessage());
            }
        }
    }

    /**
     * @brief Method to init app context.
     * @param context : context.
     */
    public void initAppContext(Context context) {
        mContext = context;
    }

    /**
     * @brief Method used to init alexa app restore events.
     * @param context : context object.
     * @param restoreCallback : callback.
     */
    public void init(Context context, IRestoreCallback restoreCallback) {
        mContext = context;
        if (mRestoreStatus == null) {
            bindAppManagerService(context);
            mRestoreStatusListener = new RestoreStatusListener(restoreCallback);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "bind app manager service");
            sLoggerInstance.info(PhoneServiceLogIds.ASM_INIT_BIND_APP_MANAGER_SERVICE);
        } else {
            registerRestoreCallback();
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Init_Register RestoreCallBack");
        }
    }

    /**
     * @brief Method used to get the singleton instance of {@link AppRestoreManager}
     * @return single ton instance of {@link AppRestoreManager}
     */
    public static synchronized AppRestoreManager getInstance() {
        if (sInstance == null) {
            sInstance = new AppRestoreManager();
        }
        return sInstance;
    }

    /**
     * @brief Method used to bind the app manager service.
     * @param context : context.
     */
    private void bindAppManagerService(Context context) {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "bindAppManagerService Intent");
        Intent it = new Intent(PhoneServiceConstants.ACTION_APPMANAGER_RESTORE_STATUS);
        it.setComponent(new ComponentName(PhoneServiceConstants.UCONNECT_PACKAGE_NAME,
                PhoneServiceConstants.APP_MANAGER_CLASS_NAME));
        try {
            context.bindService(it, mRestoreConnection, 0);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "bindAppManagerService");
            sLoggerInstance.info(PhoneServiceLogIds.ASM_BIND_APP_MANAGER);
        } catch (SecurityException e) {
            sLoggerInstance.error(PhoneServiceLogIds
                    .ASM_BIND_APP_MANAGER_SECURITY_EXCEPTION, e.getMessage());
        }
    }

    /**
     * @brief Callback for application restore complete event.
     */
    public interface IRestoreCallback {
        /**
         * @brief Method used to handle restore complete status.
         * @param status : restore complete status.
         */
        void onAppManagerRestoreComplete(boolean status);
    }
}
