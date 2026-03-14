/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AppRestoreManager.java
/// @brief    AppRestore  manager.
/// @details  used to handle restore service callback.
/// @version 1.0
/// @author  qiang.guo
/// @date    2022-05-19
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2022-05-19             qiang.guo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.alexa;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import androidx.annotation.Nullable;
import com.fca.uconnectservice.IRestoreStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * Class used to handle app restore events.
 */
public class AppRestoreManager {
    /**
     * TAG.
     */
    private static final String TAG = "AppRestoreManager";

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
     * Service connection object used to handle service connection.
     */
    private final ServiceConnection mRestoreConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            LogUtil.info(TAG,  "AppRestoreManager#onServiceConnected() service = [" + service + "]");
            mRestoreStatus = IRestoreStatus.Stub.asInterface(service);
            registerRestoreCallback();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtil.info(TAG, "AppRestoreManager#onServiceDisconnected() name = [" + name + "]");
            unRegisterRestoreCallback();
            mRestoreStatus = null;
        }
    };

    /**
     * @brief Constructor for AppRestoreManager.
     */
    private AppRestoreManager() {

    }

    /**
     * @brief Method used to init alexa app restore events.
     * @param context : context object.
     * @param restoreCallback : callback.
     */
    public void init(Context context, IRestoreCallback restoreCallback) {
        LogUtil.info(TAG,  "AppRestoreManager init");
        if (mRestoreStatus == null) {
            LogUtil.info(TAG, "AppRestoreManager init IRestoreCallback null");
            mRestoreStatusListener = new RestoreStatusListener(restoreCallback);
            bindAppManagerService(context);
        } else {
            registerRestoreCallback();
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
     * @brief method used to un-register {@link com.fca.uconnectservice.IRestoreStatusCallback}
     */
    public void unRegisterRestoreCallback() {
        LogUtil.info(TAG,  "AppRestoreManager unRegisterRestoreCallback");
        if (mRestoreStatus != null && mRestoreStatusListener != null) {
            try {
                mRestoreStatus.unregisterCallback(mRestoreStatusListener);
            } catch (RemoteException exception) {
                LogUtil.error(TAG,"AppRestoreManager unRegisterRestoreCallback RemoteException");
            }
        }
    }

    /**
     * @brief Method used to bind the app manager service.
     * @param context : context.
     */
    private void bindAppManagerService(Context context) {
        LogUtil.info(TAG,  "AppRestoreManager bindAppManagerService");
        Intent intent = new Intent(Constants.RESTORE_APP_MANAGER_ACTION);
        intent.setComponent(new ComponentName(Constants.RESTORE_APP_MANAGER_PACKAGE,
                Constants.RESTORE_APP_MANAGER_CLASS_NAME));
        try {
            context.bindService(intent, mRestoreConnection, 0);
        } catch (SecurityException e) {
            LogUtil.error(TAG,"AppRestoreManager SecurityException");
        }
    }

    /**
     * @brief method used to register {@link com.fca.uconnectservice.IRestoreStatusCallback}
     */
    private void registerRestoreCallback() {
        LogUtil.info(TAG,"AppRestoreManager registerRestoreCallback");
        if (mRestoreStatus != null && mRestoreStatusListener != null) {
            try {
                mRestoreStatus.registerCallback(mRestoreStatusListener);
            } catch (RemoteException e) {
                LogUtil.error(TAG,"AppRestoreManager registerRestoreCallback RemoteException");
            }
        } else {
            LogUtil.info(TAG, "AppRestoreManager mRestoreStatus null");
        }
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