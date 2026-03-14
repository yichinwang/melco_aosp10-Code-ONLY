/**
 * @file       IpcInterfaceManager.java
 * @brief      IpcInterfaceManager This class creates a connection with IpcManager service
 *             class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shanooj
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ipc;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.IPC_INTERFACE_MGR_MIPCSRVCALLBACK_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_IPC_INTERFACE_MANAGER_LISTENER_IS_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_IPC_SET_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_IPC_SET_STAUS_KIND;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief IpcInterfaceManager class creates a connection with IpcManager service class.
 */
public class IpcInterfaceManager implements ServiceConnection {

    /**
     * Instance variable for IpcInterfaceManager.
     */
    private static IpcInterfaceManager sInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIpcServiceCallback = null;

    /**
     * Member variable to store instance of IIpcInterfaceManagerListener.
     */
    private ArrayList<IIpcInterfaceManagerListener> mIpcInterfaceManagerListeners = new ArrayList<>();

    /**
     * Member variable to hold the instance on IipcMangerServiceListener.
     */
    private IipcMangerServiceListener.Stub mIpcMangerServiceListener = new
            IipcMangerServiceListener.Stub() {

        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            /**
             * @brief Interface to notify data.
             * @param kind : Kind Constant
             * @param value : Telematic data.
             */
            for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                if (listener != null) {
                    listener.notifyData(kind, value);
                    } else {
                    TraceLog.log(Log.INFO, NormalRvcAppServiceConstants.TAG, "IIpcInterfaceManagerListener is null ");
                    mLogUtility.info(NORMAL_RVC_SRV_IPC_INTERFACE_MANAGER_LISTENER_IS_NULL);
                }
            }
        }

        /**
         * @brief Interface to notify data.
         * @param telematicSettingRequest : Telematic data
         */
        @Override
        public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) throws RemoteException {
            int requestType = telematicSettingRequest.getRequestType();
            byte[] value = telematicSettingRequest.getTelematicData();
            for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                if (listener != null) {
                    listener.notifyData(requestType, value);
                } else {
                    TraceLog.log(Log.INFO, NormalRvcAppServiceConstants.TAG, "IIpcInterfaceManagerListener is null ");
                    mLogUtility.info(NORMAL_RVC_SRV_IPC_INTERFACE_MANAGER_LISTENER_IS_NULL);
                }
            }
        }

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : Telematic data.
         * @param requestResult : Request result.
         */
        @Override
        public void notifyStatusWithRequestRes(int kind, int value, int requestResult) throws RemoteException {
            for (IIpcInterfaceManagerListener listener : mIpcInterfaceManagerListeners) {
                if (listener != null) {
                    listener.notifyData(kind, value, requestResult);
                } else {
                    TraceLog.log(Log.INFO, NormalRvcAppServiceConstants.TAG, "IIpcInterfaceManagerListener is null ");
                    mLogUtility.info(NORMAL_RVC_SRV_IPC_INTERFACE_MANAGER_LISTENER_IS_NULL);
                }
            }
        }
    };

    /**
     * @brief IpcInterfaceManager default constructor
     */
    public IpcInterfaceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of IpcInterfaceManager.
     * @return Instance of IpcInterfaceManager.
     */
    public static IpcInterfaceManager getInstance() {
        entryLog();
        if (sInstance == null) {
            sInstance = new IpcInterfaceManager();
        }
        exitLog();
        return sInstance;
    }

    /**
     * @brief Method to add notify listener
     * @param listener : IVsmFormatter object
     */
    public void subscribeIpcListener(IIpcInterfaceManagerListener listener) {
        TraceLog.entryLog();
        mIpcInterfaceManagerListeners.add(listener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Bind with Ipc Service through intent.
     * @param context : Context.
     */
    public void bindIpcManagerService(Context context) {
        entryLog();
        if (mIpcServiceCallback == null) {
            Intent ipcServiceIntent = new Intent();
            ipcServiceIntent.setClassName(IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                    IpcManagerConstants.ServiceInfo.CLASS_NAME);
            if (context.bindService(ipcServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                log(Log.INFO, NormalRvcAppServiceConstants.TAG, "Ipc Service binding successful");
                mLogUtility.info(NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_IPC_MGR_BIND_SUCCESS);
            } else {
                log(Log.INFO, NormalRvcAppServiceConstants.TAG, "Ipc Service binding failed");
                mLogUtility.info(NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_IPC_MGR_BIND_FAIL);
            }
        }
        exitLog();
    }

    /**
     * @brief Method to set setting property.
     * @param kind : Setting Id.
     * @param propertyValue : Setting value.
     */
    public void setStatus(int kind, int propertyValue) {
        entryLog();
        TraceLog.log(Log.INFO, NormalRvcAppServiceConstants.TAG, "setStatus to IPC:kind: " + kind);
        TraceLog.log(Log.INFO, NormalRvcAppServiceConstants.TAG, "setStatus to IPC:value: " + propertyValue);
        mLogUtility.info(NORMAL_RVC_SRV_IPC_SET_STAUS_KIND, kind);
        mLogUtility.info(NORMAL_RVC_SRV_IPC_SET_STATUS, propertyValue);
        try {
            if (mIpcServiceCallback != null) {
                mIpcServiceCallback.setStatus(kind, propertyValue);
            } else {
                mLogUtility.info(IPC_INTERFACE_MGR_MIPCSRVCALLBACK_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setStatus() Service interface not found", e);
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION);
        }
        exitLog();
    }

    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        entryLog();
        if (service != null) {
            Iipcmanagerserviceinterface mIpcService = Iipcmanagerserviceinterface.Stub.asInterface(service);
            try {
                mIpcServiceCallback = mIpcService.getBinderForTelematicRequest();
                if (mIpcServiceCallback != null) {
                    mIpcServiceCallback.subscribe(mIpcMangerServiceListener);
                } else {
                    mLogUtility.info(IPC_INTERFACE_MGR_MIPCSRVCALLBACK_NULL);
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Service interface not found", remoteException);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION);
            }
        }
        exitLog();
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        entryLog();
        try {
            if (mIpcServiceCallback != null) {
                mIpcServiceCallback.unsubscribe(mIpcMangerServiceListener);
            } else {
                mLogUtility.info(IPC_INTERFACE_MGR_MIPCSRVCALLBACK_NULL);
            }
            mIpcServiceCallback = null;
        } catch (RemoteException e) {
            TraceLog.exceptionLog("onServiceDisconnected() Service interface not found", e);
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION);
        }
        exitLog();
    }

}
