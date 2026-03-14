/**
 * @file       PersonalAccountIpcManager.java
 * @brief      This class creates a connection with IpcManager service class.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Amal Ramesan
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ipcmanager;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Arrays;

/**
 * @brief PersonalAccountIpcManager class creates a connection with IpcManager service class.
 */
public class PersonalAccountIpcManager implements ServiceConnection {

    /**
     * Instance variable for PersonalAccountIpcManager.
     */
    private static PersonalAccountIpcManager sInstance;

    /**
     * Instance variable for Context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIpcServiceCallback = null;

    /**
     * Member variable to hold the instance on IipcMangerServiceListener.
     */
    private IipcMangerServiceListener.Stub mIpcMangerServiceListener =
            new IipcMangerServiceListener.Stub() {


        @Override
        public void notifyStatus(int i, int i1) throws RemoteException {

        }

        @Override
        public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest)
                throws RemoteException {

        }

        @Override
        public void notifyStatusWithRequestRes(int i, int i1, int i2) throws RemoteException {

        }
    };

    /**
     * @brief PersonalAccountIpcManager default constructor
     */
    private PersonalAccountIpcManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of PersonalAccountIpcManager.
     * @return Instance of PersonalAccountIpcManager.
     */
    public static PersonalAccountIpcManager getInstance() {
        if (sInstance == null) {
            sInstance = new PersonalAccountIpcManager();
        } else {
            log(Log.INFO, TAG, "sInstance is not null");
        }
        return sInstance;
    }

    /**
     * @brief Method to Bind with Ipc Service through intent.
     * @param context : Context.
     */
    public void bindIpcManagerService(Context context) {
        this.mContext = context;
        if (mIpcServiceCallback == null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_IPC_MANAGER_SERVICE_BINDING_IPC_SERVICE_CALLBACK_NULL);
            Intent ipcServiceIntent = new Intent();
            ipcServiceIntent.setClassName(
                    PersonalAccountServiceConstants.IPC_MANAGER_SERVICE_PACKAGE_NAME,
                    PersonalAccountServiceConstants.IPC_MANAGER_SERVICE_CLASS_NAME);
            if (mContext.bindService(ipcServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_IPC_MANAGER_BINDING_IPC_SRV_SUCCESS,
                        "IpcManager Service binding successful");
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_IPC_MANAGER_BINDING_IPC_SRV_FAILED,
                        "IpcManager Service binding failed");
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_IPC_MANAGER_SERVICE_BINDING_IPC_SERVICE_CALLBACK_NOT_NULL);
        }
    }

    /**
     * @brief Method is called when the the IpcManager service is connected.
     * @param name    : Component Name.
     * @param service : binder service.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        if (service != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_IPC_MANAGER_ON_SERVICE_CONNECT_SERVICE_NOT_NULL);
            Iipcmanagerserviceinterface mIpcService =
                    Iipcmanagerserviceinterface.Stub.asInterface(service);

            try {
                mIpcServiceCallback = mIpcService.getBinderForTelematicRequest();
                mIpcServiceCallback.subscribe(mIpcMangerServiceListener);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_IPC_MANAGER_ON_SERVICE_CONNECT_SUBSCRIBE);

            } catch (RemoteException remoteException) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_IPC_MANAGER_SERVICE_CONNECTED_EXCEPTION,
                        remoteException.getMessage());
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_IPC_MANAGER_ON_SERVICE_CONNECT_SERVICE_NULL);
        }
    }

    /**
     * @brief Method is called when the IpcManager service is disconnected.
     * @param name : component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        try {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_IPC_MANAGER_ON_SERVICE_DISCONNECT_UNSUBSCRIBE);
            mIpcServiceCallback.unsubscribe(mIpcMangerServiceListener);
            mIpcServiceCallback = null;
            if (mContext != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_IPC_MANAGER_ON_SERVICE_DISCONNECT_CONTEXT_NOT_NULL);
                bindIpcManagerService(mContext);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                            .PA_IPC_MANAGER_SERVICE_DISCONNECTED_EXCEPTION,
                    remoteException.getMessage());
        }
    }

    /**
     * @brief Method to set setting property.
     * @param kind : Setting Id.
     * @param propertyValue : Setting value.
     */
    public void setStatus(int kind, int propertyValue) {
        try {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_IPC_MANAGER_IPC_SET_STATUS_PROPERTY_VALUE, propertyValue);
            Integer[] kindValue = new Integer[]{kind, propertyValue};
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PA_IPC_MANAGER_IPC_SET_STATUS, Arrays.toString(kindValue));
            if (mIpcServiceCallback != null) {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_IPC_MANAGER_SET_STATUS_IPC_SERVICE_CALLBACK_NOT_NULL);
                mIpcServiceCallback.setStatus(kind, propertyValue);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_IPC_MANAGER_IPC_CALLBACK_NULL,
                        "setStatus() null listener");
            }
        } catch (RemoteException e) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_IPC_MANAGER_SET_STATUS_EXCEPTION,
                    e.getMessage());
        }
    }

}
