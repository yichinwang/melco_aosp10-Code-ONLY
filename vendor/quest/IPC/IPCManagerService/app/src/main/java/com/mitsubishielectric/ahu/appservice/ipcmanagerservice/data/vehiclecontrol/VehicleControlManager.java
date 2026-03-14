/**
 * @file VehicleControlManager.java
 * @brief VehicleControlManager This class creates a connection with vehicle control service class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.vehiclecontrol;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceInterface;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;


/**
 * @brief VehicleControlManager class creates a connection with vehicle control service class.
 */
public class VehicleControlManager implements ServiceConnection {


    /**
     * Instance variable for VehicleControlManager.
     */
    private static VehicleControlManager sInstance = new VehicleControlManager();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of IVehicleControlsServiceInterface.
     */
    private IVehicleControlsServiceInterface mIVehicleControlsServiceInterface = null;


    /**
     * @brief Constructor of VehicleControlManager class.
     */
    private VehicleControlManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the Instance of VehicleControlManager.
     * @return Instance of VehicleControlManager.
     */
    public static VehicleControlManager getInstance() {
        return sInstance;
    }


    /**
     * Method to Bind with vehicle service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        mContext = context;
        if (mIVehicleControlsServiceInterface == null) {
            Intent vehicleServiceIntent = new Intent();
            vehicleServiceIntent.setClassName(VehicleControlServiceInterfaceConstants.CONTROLS_SERVICE_PACKAGE_NAME,
                    VehicleControlServiceInterfaceConstants.CONTROLS_SERVICE_PACKAGE_NAME
                            + VehicleControlServiceInterfaceConstants.CONTROLS_SERVICE_CLASS_NAME);

            mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_VEHICLE_CONTROL_PACKAGE_NAME,
                    VehicleControlServiceInterfaceConstants.CONTROLS_SERVICE_PACKAGE_NAME
                            + VehicleControlServiceInterfaceConstants.CONTROLS_SERVICE_CLASS_NAME);

            vehicleServiceIntent.putExtra(IpcServiceManagerConstants.BINDER_TYPE,
                    IpcServiceManagerConstants.DEFAULT_INT_VALUE);
            if (context.bindService(vehicleServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_VEHICLE_CONTROL_SERVICE_BIND_SUCCESS);
            } else {
                mLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_VEHICLE_CONTROL_SERVICE_BIND_FAILED);
            }
        } else {
            mLoggerInstance.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                    "bindService mIVehicleControlsServiceInterface is null");
        }

    }

    /**
     * @brief This method provides value for EC Mirror status.
     * @return int : Value for Mirror status.
     */
    public int getEcMirrorStatus() {
        int value = VehicleControlServiceInterfaceConstants.INVALID_VALUE;
        try {
            if (mIVehicleControlsServiceInterface != null) {
                value = mIVehicleControlsServiceInterface.getEcMirrorStatus();

            } else {
                mLoggerInstance.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                        "bindService mIVehicleControlsServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
        }
        return value;
    }


    /**
     * @brief Method invokes when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mIVehicleControlsServiceInterface = IVehicleControlsServiceInterface.Stub.asInterface(service);
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mIVehicleControlsServiceInterface = null;
        if (mContext != null) {
            bindService(mContext);
        }
    }

    /**
     * @brief To get vehicle Feature Values.
     * @return byte array values.
     */
    public byte[] getVehicleFeatureValues(int kind) {
        byte[] data = null;
        try {
            if (mIVehicleControlsServiceInterface != null) {
                data = mIVehicleControlsServiceInterface.getStatusInByteArray(kind);
            } else {
                mLoggerInstance.debug(IpcServiceManagerConstants.NULL_INTERFACE,
                        "bindService mIVehicleControlsServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);

        }
        return data;
    }
}
