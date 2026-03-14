/**
 * @file        NormalRvcServiceInterface.java
 * @brief       Rvc service interface class, which provide interfaces for communicating with
 *              CameraRvcAppService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants
        .NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SERVICE_INTERFACE_ON_SERVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SERVICE_INTERFACE_UNBIND_RVC_APP_SERVICE;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import androidx.annotation.Nullable;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Rvc service interface class, which provide interfaces for communicating with
 * CameraRvcAppService.
 */
public class NormalRvcServiceInterface {

    /**
     * Member variable to hold rvc app service package name
     */
    public static final String TAG_RVC_APP_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.normalrvcappservice";
    /**
     * Member variable to hold rvc app service class name
     */
    public static final String TAG_RVC_APP_SERVICE_CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppService";
    /**
     * Member variable to hold application context
     */
    private Context mContext;
    /**
     * Member variable to hold intent data
     */
    private final Intent mIntent;
    /**
     * Member variable to hold rvc app service connection callback Aidl object
     */
    @Nullable
    private IServiceConnectionCallback mServiceConnectionCallback;
    /**
     * Member variable to hold rvc app service sync connection object
     */
    @Nullable
    private IRvcAppServiceCameraInterface mSyncConnection;
    /**
     * Member variable to hold base aidl object
     */
    @Nullable
    private IRvcAppServiceBaseAidl mRvcAppServiceBaseAidl;
    /**
     * Logger instance for logging logdog
     */
    private LogUtility mLogUtility;
    /**
     * Member variable to hold rvc app service connection callback
     */
    private final ServiceConnection mRvcAppServiceConnection = new ServiceConnection() {

        /**
         * @brief Call back method onServiceConnected, for bind service call
         * @param name : component name
         * @param service : service
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mRvcAppServiceBaseAidl = IRvcAppServiceBaseAidl.Stub.asInterface(service);
            try {
                if (mRvcAppServiceBaseAidl != null) {
                    mSyncConnection = mRvcAppServiceBaseAidl.getSyncConnection();
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceConnected", e);
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_INTERFACE_REMOTE_EXCEPTION, e.toString());
            }
            mServiceConnectionCallback.onServiceConnected(name, service);
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method onServiceDisconnected
         * @param name : component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mLogUtility.info(NORMAL_RVC_SERVICE_INTERFACE_ON_SERVICE_DISCONNECTED);
            TraceLog.log(Log.INFO, TAG, "onServiceDisconnected");
            mServiceConnectionCallback.onServiceDisconnected(name);
            mContext = null;
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor for this class
     * @param context: Application context needs to set
     */
    public NormalRvcServiceInterface(Context context) {
        mContext = context;
        mIntent = new Intent(TAG_RVC_APP_SERVICE_PACKAGE_NAME);
        mIntent.setClassName(TAG_RVC_APP_SERVICE_PACKAGE_NAME, TAG_RVC_APP_SERVICE_CLASS_NAME);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to start service
     */
    public void startService() {
        if (mContext != null) {
            mContext.startService(mIntent);
        }
    }

    /**
     * @brief Method for binding to Rvc app service
     */
    public void bindRvcAppService() {
        if (mContext != null) {
            mContext.bindService(mIntent, mRvcAppServiceConnection, Context.BIND_AUTO_CREATE);
        }
    }

    /**
     * @brief Method for unbinding Rvc app service
     */
    public void unbindRvcAppService() {
        mLogUtility.info(NORMAL_RVC_SERVICE_INTERFACE_UNBIND_RVC_APP_SERVICE);
        TraceLog.log(Log.INFO, TAG, "unbindRvcAppService");
        if (mContext != null) {
            mContext.unbindService(mRvcAppServiceConnection);
        }
        mContext = null;
    }

    /**
     * @brief Method to set service connection callback
     * @param serviceConnectionCallback: callback object to register
     */
    public void setServiceConnectionCallback(
            IServiceConnectionCallback serviceConnectionCallback) {
        mServiceConnectionCallback = serviceConnectionCallback;
    }

    /**
     * @brief Method to get camera interfaces
     * @return IRvcAppServiceCameraInterface: object with camera interfaces
     */
    @Nullable
    public IRvcAppServiceCameraInterface getCameraInterface() {
        return mSyncConnection;
    }

    /**
     * @brief Method to subscribe Async notification
     * @param rvcAppServiceListener: rvc app service listener object
     */
    public void registerAsyncConnection(IRvcAppServiceListener rvcAppServiceListener) {
        TraceLog.entryLog();
        try {
            if (mRvcAppServiceBaseAidl != null) {
                mRvcAppServiceBaseAidl.registerAsyncConnection(rvcAppServiceListener);
            } else {
                printAidlNullLog();
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_INTERFACE_MRVCAPPSERVICEBASEAIDL_NULL);
            }
        } catch (RemoteException e) {
            asynkExceptionLog(e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_INTERFACE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe Async notification
     * @param rvcAppServiceListener: rvc app service listener object
     */
    public void unregisterAsyncConnection(IRvcAppServiceListener rvcAppServiceListener) {
        TraceLog.entryLog();
        try {
            if (mRvcAppServiceBaseAidl != null) {
                mRvcAppServiceBaseAidl.unregisterAsyncConnection(rvcAppServiceListener);
            } else {
                printAidlNullLog();
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_INTERFACE_MRVCAPPSERVICEBASEAIDL_NULL);
            }
        } catch (RemoteException e) {
            asynkExceptionLog(e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_INTERFACE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get camera settings interfaces
     * @return ICameraSettingsAidl: object with camera interfaces
     */
    @Nullable
    public ICameraSettingsAidl getSettingsInterface() {
        ICameraSettingsAidl settingsSyncConnection = null;
        try {
            if (mRvcAppServiceBaseAidl != null) {
                settingsSyncConnection = mRvcAppServiceBaseAidl.getSettingsSyncConnection();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCameraInterface", e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_INTERFACE_REMOTE_EXCEPTION, e.toString());
        }
        return settingsSyncConnection;
    }

    /**
     * @brief Method to subscribe settings Async notification
     * @param cameraSettingsNotificationAidl: rvc app service settings listener object
     */
    public void registerSettingsAsyncConnection(ICameraSettingsNotificationAidl
            cameraSettingsNotificationAidl) {
        TraceLog.entryLog();
        try {
            if (mRvcAppServiceBaseAidl != null && cameraSettingsNotificationAidl != null) {
                TraceLog.log(Log.INFO, TAG, "cameraSettingsNotificationAidl"
                        + cameraSettingsNotificationAidl);
                TraceLog.log(Log.INFO, TAG, "mRvcAppServiceBaseAidl"
                        + mRvcAppServiceBaseAidl);
                mRvcAppServiceBaseAidl.registerSettingsAsyncConnection
                        (cameraSettingsNotificationAidl);
            } else {
                printAidlNullLog();
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_INTERFACE_MRVCAPPSERVICEBASEAIDL_NULL);
            }
        } catch (RemoteException e) {
            asynkExceptionLog(e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_INTERFACE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe settings Async notification
     * @param cameraSvcSettingsNotificationAidl: rvc app service settings listener object
     */
    public void registerSvcSettingsAsyncConnection(ICameraSvcSettingsNotificationAidl
                                                        cameraSvcSettingsNotificationAidl) {
        TraceLog.entryLog();
        try {
            if (mRvcAppServiceBaseAidl != null && cameraSvcSettingsNotificationAidl != null) {
                TraceLog.log(Log.INFO, TAG, "cameraSvcSettingsNotificationAidl"
                        + cameraSvcSettingsNotificationAidl);
                TraceLog.log(Log.INFO, TAG, "mRvcAppServiceBaseAidl"
                        + mRvcAppServiceBaseAidl);
                mRvcAppServiceBaseAidl.registerSvcSettingsAsyncConnection
                        (cameraSvcSettingsNotificationAidl);
            } else {
                printAidlNullLog();
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_INTERFACE_MRVCAPPSERVICEBASEAIDL_NULL);
            }
        } catch (RemoteException e) {
            asynkExceptionLog(e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_INTERFACE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe settings Async notification
     * @param cameraSettingsNotificationAidl: rvc app service settings listener object
     */
    public void unregisterSettingsAsyncConnection(ICameraSettingsNotificationAidl
            cameraSettingsNotificationAidl) {
        TraceLog.entryLog();
        try {
            if (mRvcAppServiceBaseAidl != null && cameraSettingsNotificationAidl != null) {
                mRvcAppServiceBaseAidl.unregisterSettingsAsyncConnection
                        (cameraSettingsNotificationAidl);
            } else {
                printAidlNullLog();
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_INTERFACE_MRVCAPPSERVICEBASEAIDL_NULL);
            }
        } catch (RemoteException e) {
            asynkExceptionLog(e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_INTERFACE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe settings Async notification
     * @param cameraSvcSettingsNotificationAidl: rvc app service settings listener object
     */
    public void unregisterSvcSettingsAsyncConnection(ICameraSvcSettingsNotificationAidl
                                                          cameraSvcSettingsNotificationAidl) {
        TraceLog.entryLog();
        try {
            if (mRvcAppServiceBaseAidl != null && cameraSvcSettingsNotificationAidl != null) {
                mRvcAppServiceBaseAidl.unregisterSvcSettingsAsyncConnection
                        (cameraSvcSettingsNotificationAidl);
            } else {
                printAidlNullLog();
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_INTERFACE_MRVCAPPSERVICEBASEAIDL_NULL);
            }
        } catch (RemoteException e) {
            asynkExceptionLog(e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_INTERFACE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for passing notification to subscribers.
     */
    public interface IServiceConnectionCallback {

        /**
         * @brief Call back method onServiceConnected, for bind service call
         * @param name: component name
         * @param service: service
         */
        void onServiceConnected(ComponentName name, IBinder service);

        /**
         * @brief Call back method onServiceDisconnected
         * @param name: component name
         */
        void onServiceDisconnected(ComponentName name);
    }

    /**
     * @brief Method to print log
     */
    private void printAidlNullLog() {
        TraceLog.log(Log.WARN, TAG, "mRvcAppServiceBaseAidl is Null ");
    }

    /**
     * @brief Method to print log
     */
    private void asynkExceptionLog(RemoteException e) {
        TraceLog.exceptionLog("registerAsyncConnection", e);
    }
}
