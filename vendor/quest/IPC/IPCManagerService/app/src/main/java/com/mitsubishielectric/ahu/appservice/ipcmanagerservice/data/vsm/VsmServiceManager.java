/**
 * @file VsmServiceManager.java
 * @brief VsmServiceManager This class creates a connection with vehicle service class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.vsm;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceInterface;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief VsmServiceInterfaceManager class creates a connection with vehicle service class.
 */
public class VsmServiceManager implements ServiceConnection {


    /**
     * Instance variable for VsmServiceManager.
     */
    private static VsmServiceManager sInstance = new VsmServiceManager();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of IVehicleServiceInterface.
     */
    private IVsmServiceInterface mVsmServiceInterface = null;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * @brief Constructor of VsmServiceManager class.
     */
    private VsmServiceManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the Instance of VsmServiceManager.
     * @return Instance of VsmServiceManager.
     */
    public static VsmServiceManager getInstance() {
        return sInstance;
    }


    /**
     * Method to Bind with vehicle service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {

        mContext = context;
        if (mVsmServiceInterface == null) {
            Intent vehicleServiceIntent = new Intent();
            vehicleServiceIntent.setClassName(VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME,
                    VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME
                            + VsmServiceInterfaceConstants.VSM_SERVICE_CLASS_NAME);

            mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_VSM_PACKAGE_NAME,
                    VsmServiceInterfaceConstants.VSM_SERVICE_PACKAGE_NAME
                            + VsmServiceInterfaceConstants.VSM_SERVICE_CLASS_NAME);

            vehicleServiceIntent.putExtra(IpcServiceManagerConstants.BINDER_TYPE,
                    IpcServiceManagerConstants.DEFAULT_INT_VALUE);
            if (context.bindService(vehicleServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_VSM_SERVICE_BIND_SUCCESS);
            } else {
                mLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_VSM_SERVICE_BIND_FAILED);
            }
        } else {
            mLoggerInstance.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                    "Bind service mVsmServiceInterface is null");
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
            if (mVsmServiceInterface != null) {
                propertyValue = mVsmServiceInterface.getStatus(propertyName);
                mLoggerInstance.debug(IpcServiceManagerConstants.IPC_MANAGER_VEHICLE_SERVICE_GET_VALUES,
                        new Integer[]{propertyName, propertyValue});
            } else {
                mLoggerInstance.debug(IpcServiceManagerConstants.NULL_INTERFACE, "mVsmServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
        }
        return propertyValue;
    }


    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mVsmServiceInterface = IVsmServiceInterface.Stub.asInterface(service);
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mVsmServiceInterface = null;
        if (mContext != null) {
            bindService(mContext);
        }
    }




}
