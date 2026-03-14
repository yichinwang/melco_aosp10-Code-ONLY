/**
 * @file        AppRestoreManager.java
 *              Class used to handle restore service callback.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath C G
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
    private final LogUtility mLogUtility;
    /**
     * Service connection object used to handle service connection.
     */
    private final ServiceConnection mRestoreConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.log(Log.INFO, TAG, "AppRestoreManager#onServiceDisconnected() service = [" + service + "]");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_RESTORE_MGR_SERVICE_CONNECTED);
            mRestoreStatus = IRestoreStatus.Stub.asInterface(service);
            registerRestoreCallback();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.INFO, TAG, "AppRestoreManager#onServiceDisconnected() name = [" + name + "]");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_RESTORE_MGR_SERVICE_DISCONNECTED);
            unRegisterRestoreCallback();
            mRestoreStatus = null;
        }
    };

    /**
     * @brief Constructor for AppRestoreManager.
     */
    private AppRestoreManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to init alexa app restore events.
     * @param context : context object.
     * @param restoreCallback : callback.
     */
    public void init(Context context, IRestoreCallback restoreCallback) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_RESTORE_MGR_INIT);
        if (mRestoreStatus == null) {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AppRestoreManager init IRestoreCallback null");
            mRestoreStatusListener = new RestoreStatusListener(restoreCallback);
            bindAppManagerService(context);
        } else {
            registerRestoreCallback();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the singleton instance of {@link AppRestoreManager}
     * @return single ton instance of {@link AppRestoreManager}
     */
    public static synchronized AppRestoreManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new AppRestoreManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief method used to un-register {@link com.fca.uconnectservice.IRestoreStatusCallback}
     */
    public void unRegisterRestoreCallback() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_RESTORE_MGR_UN_REG_CALLBACK);
        if (mRestoreStatus != null && mRestoreStatusListener != null) {
            try {
                mRestoreStatus.unregisterCallback(mRestoreStatusListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException", e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind the app manager service.
     * @param context : context.
     */
    private void bindAppManagerService(Context context) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_RESTORE_MGR_BIND_APP_MANAGER_SERVICE);
        Intent intent = new Intent(Constants.RESTORE_APP_MANAGER_ACTION);
        intent.setComponent(new ComponentName(Constants.RESTORE_APP_MANAGER_PACKAGE,
                Constants.RESTORE_APP_MANAGER_CLASS_NAME));
        try {
            context.bindService(intent, mRestoreConnection, 0);
        } catch (SecurityException e) {
            TraceLog.exceptionLog("SecurityException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to register {@link com.fca.uconnectservice.IRestoreStatusCallback}
     */
    private void registerRestoreCallback() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_RESTORE_MGR_REG_CALLBACK);
        if (mRestoreStatus != null && mRestoreStatusListener != null) {
            try {
                mRestoreStatus.registerCallback(mRestoreStatusListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AppRestoreManager mRestoreStatus null");
        }
        TraceLog.exitLog();
    }

    /**
     * Callback for application restore complete event.
     */
    public interface IRestoreCallback {
        /**
         * @brief Method used to handle restore complete status.
         * @param status : restore complete status.
         */
        void onAppManagerRestoreComplete(boolean status);
    }
}