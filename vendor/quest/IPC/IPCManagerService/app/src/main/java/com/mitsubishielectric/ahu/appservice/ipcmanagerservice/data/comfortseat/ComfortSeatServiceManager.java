/**
 * @file        ComfortSeatServiceManager.java
 * @brief       ComfortSeatServiceManager This class creates a connection with Comfort Seat service class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.comfortseat;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief ComfortSeatServiceManager class creates a connection with Comfort Seat service class.
 */
public class ComfortSeatServiceManager implements ServiceConnection {


    /**
     * Instance variable for ComfortSeatServiceManager.
     */
    private static ComfortSeatServiceManager sInstance = new ComfortSeatServiceManager();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of IComfortSeatServiceInterface.
     */
    private IComfortSeatServiceInterface mComfortSeatServiceInterface = null;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * @brief Constructor of VehicleControlManager class.
     */
    private ComfortSeatServiceManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the Instance of VsmServiceManager.
     * @return Instance of VsmServiceManager.
     */
    public static ComfortSeatServiceManager getInstance() {
        return sInstance;
    }


    /**
     * @brief Method to Bind with vehicle service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {

        mContext = context;
        if (mComfortSeatServiceInterface == null) {
            Intent vehicleServiceIntent = new Intent();
            vehicleServiceIntent.setClassName(ComfortSeatInterfaceConstants.COMFORT_SEAT_PACKAGE_NAME,
                    ComfortSeatInterfaceConstants.COMFORT_SEAT_PACKAGE_NAME
                            + ComfortSeatInterfaceConstants.COMFORT_SEAT_CLASS_NAME);

            mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_COMFORT_SET_SERVICE_PACKAGE_NAME,
                    ComfortSeatInterfaceConstants.COMFORT_SEAT_PACKAGE_NAME
                            + ComfortSeatInterfaceConstants.COMFORT_SEAT_PACKAGE_NAME);

            vehicleServiceIntent.putExtra(IpcServiceManagerConstants.BINDER_TYPE,
                    IpcServiceManagerConstants.DEFAULT_INT_VALUE);
            if (context.bindService(vehicleServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.info(IpcServiceManagerConstants.IPC_MANAGER_COMFORT_SET_SERVICE_BIND_SUCCESS);
            } else {
                mLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_COMFORT_SET_SERVICE_BIND_FAILED);
            }
        }

    }

    /**
     * @brief To get Comfort Seat Feature Values.
     * @return byte array values.
     */
    public  int[] getComfortSeatFeatureValues() {
        int [] data = null;
        try {
            data = mComfortSeatServiceInterface.getComfortSeatFeatureValues();
            mLoggerInstance.debug(IpcServiceManagerConstants.IPC_MANAGER_COMFORT_SET_SERVICE_GET_VALUES,
                    new Integer[]{data[IpcManagerConstants.ComfortSeatFeatureValues.FLHSTLM],
                            data[IpcManagerConstants.ComfortSeatFeatureValues.FLVSTLM],
                            data[IpcManagerConstants.ComfortSeatFeatureValues.FRHSTLM],
                            data[IpcManagerConstants.ComfortSeatFeatureValues.FRVSTLM],
                            data[IpcManagerConstants.ComfortSeatFeatureValues.HSWTLM]});
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getComfortSeatFeatureValues() exception occured", e);
            mLoggerInstance.warn(IpcServiceManagerConstants.IPC_MANAGER_COMFORT_SET_SERVICE_GET_VALUE_ERROR,
                    e.getMessage());

        }
        return  data;
    }



    /**
     * @brief Method invokes when service is connected.
     * @param name    : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mComfortSeatServiceInterface = IComfortSeatServiceInterface.Stub.asInterface(service);
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param name : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mComfortSeatServiceInterface = null;
        if (mContext != null) {
            bindService(mContext);
        }
    }
}