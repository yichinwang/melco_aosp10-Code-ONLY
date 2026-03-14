/**
 * @file        AlexaAppRestoreManager.java.java
 * Class used to handle restore service callback.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import androidx.annotation.Nullable;

import com.fca.uconnectservice.IRestoreStatus;

/**
 * Class used to handle app restore events.
 */
public class AppRestoreManager {

    /**
     * Variable to store the single ton object of app manager.
     */
    private static AppRestoreManager sInstance;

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
     * Variable to store the instance of log writer.
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Service connection object used to handle service connection.
     */
    private final ServiceConnection mRestoreConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_RESTORE_MGR_SERVICE_CONNECTED);
            mRestoreStatus = IRestoreStatus.Stub.asInterface(service);
            registerRestoreCallback();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_RESTORE_MGR_SERVICE_DISCONNECTED);
            unRegisterRestoreCallback();
            mRestoreStatus = null;
        }
    };

    /**
     * Constructor for AppRestoreManager.
     */
    private AppRestoreManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method used to init alexa app restore events.
     * @param context : context object.
     * @param restoreCallback : callback.
     */
    public void init(Context context, IRestoreCallback restoreCallback) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_RESTORE_MGR_INIT);
        if (mRestoreStatus == null) {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AppRestoreManager init IRestoreCallback null");
            mRestoreStatusListener = new RestoreStatusListener(restoreCallback);
            bindAppManagerService(context);
        } else {
            registerRestoreCallback();
        }
    }

    /**
     * Method used to get the singleton instance of {@link AppRestoreManager}
     * @return single ton instance of {@link AppRestoreManager}
     */
    public static synchronized AppRestoreManager getInstance() {
        if (sInstance == null) {
            sInstance = new AppRestoreManager();
        }
        return sInstance;
    }

    /**
     * method used to un-register {@link com.fca.uconnectservice.IRestoreStatusCallback}
     */
    public void unRegisterRestoreCallback() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_RESTORE_MGR_UN_REG_CALLBACK);
        if (mRestoreStatus != null && mRestoreStatusListener != null) {
            try {
                mRestoreStatus.unregisterCallback(mRestoreStatusListener);
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_APP_RESTORE_MGR_UN_REG_CALLBACK_EXCEPTION,
                        "AppRestoreManager unRegisterRestoreCallback", e);
            }
        }
    }

    /**
     * Method used to bind the app manager service.
     * @param context : context.
     */
    private void bindAppManagerService(Context context) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_RESTORE_MGR_BIND_APP_MANAGER_SERVICE);
        Intent intent = new Intent(Constants.RESTORE_APP_MANAGER_ACTION);
        intent.setComponent(new ComponentName(Constants.RESTORE_APP_MANAGER_PACKAGE,
                Constants.RESTORE_APP_MANAGER_CLASS_NAME));
        try {
            context.bindService(intent, mRestoreConnection, 0);
        } catch (SecurityException e) {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_APP_RESTORE_MGR_BIND_APP_MANAGER_SERVICE_EXCEPTION,
                    "AppRestoreManager bindAppManagerService", e);
        }
    }

    /**
     * method used to register {@link com.fca.uconnectservice.IRestoreStatusCallback}
     */
    private void registerRestoreCallback() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_APP_RESTORE_MGR_REG_CALLBACK);
        if (mRestoreStatus != null && mRestoreStatusListener != null) {
            try {
                mRestoreStatus.registerCallback(mRestoreStatusListener);
            } catch (RemoteException e) {
                mLogUtility.warn(AlexaAdapterServiceLogId.AAS_APP_RESTORE_MGR_REG_CALLBACK_EXCEPTION,
                        "AppRestoreManager registerRestoreCallback", e);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AppRestoreManager mRestoreStatus null");
        }
    }

    /**
     * Callback for application restore complete event.
     */
    public interface IRestoreCallback {

        /**
         * Method used to handle restore complete status.
         * @param status : restore complete status.
         */
        void onAppManagerRestoreComplete(boolean status);
    }
}
