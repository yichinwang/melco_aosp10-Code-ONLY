/**
 * @file        NormalRvcVehicleControlManager.java
 * @brief       This class interacts with vehicle control service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Revathy.
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.vehiclecontrol;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraIcon.VEHICLE_CONTROLS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_VEHICLE_CAM_FAVORITE_KIND;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_VEHICLE_CAM_FAVORITE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_VEHICLE_CAM_ICON_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_CONNECT_TO_VEHICLE_CONTROL_BINDING_SUCCESS;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceInterface;

/**
 * @brief This class interacts with vehicle control service.
 */

public class NormalRvcVehicleControlManager {

    /**
     * String to denote binder type.
     */
    private static final String BINDER_TYPE = "binderType";
    /**
     * Int value to store default value.
     */
    private static final int DEFAULT_INT_VALUE = 0;
    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility;
    /**
     * Instance of IVehicleControlsServiceInterface.
     */
    private IVehicleControlsServiceInterface mControlsServiceInterface = null;
    /**
     * Member variable to store {@link NormalRvcAppServiceManager} object.
     */
    private final NormalRvcAppServiceManager mNormalRvcAppServiceManager
            = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
    /**
     * Boolean value to check service connected or not.
     */
    private boolean mIsServiceConnected;
    /**
     *  Member variable to store ServiceConnection object
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief Method invokes when service is connected.
         * @param name : Component name.
         * @param service : Service object.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mControlsServiceInterface = IVehicleControlsServiceInterface.Stub.asInterface(service);
            mLogUtility.info(NORMAL_RVC_CONNECT_TO_VEHICLE_CONTROL_BINDING_SUCCESS);
            mNormalRvcAppServiceManager.setCameraIcon(VEHICLE_CONTROLS);
            TraceLog.log(Log.INFO, TAG, "Connected to vehicleControlManager" + mControlsServiceInterface);
            TraceLog.exitLog();
        }

        /**
         * @brief Method invokes when service is disconnected.
         * @param name : Component Name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mControlsServiceInterface = null;
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Class initialisation logic will be handled here.
     * @param context application context
     */
    public void init(Context context) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        bindVehicleControlService(context);
    }

    /**
     * Method to Bind with vehicle control service through intent.
     * @param context : Context type.
     */
    public void bindVehicleControlService(Context context) {
        TraceLog.entryLog();
        if (mControlsServiceInterface == null) {
            Intent controlsServiceIntent = new Intent();
            controlsServiceIntent.setClassName("com.mitsubishielectric.ahu.appservice.vehicleservice",
                    "com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlService");
            controlsServiceIntent.putExtra(BINDER_TYPE, DEFAULT_INT_VALUE);
            if (context.bindService(controlsServiceIntent, mServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                TraceLog.log(Log.INFO, TAG, "Controls Service Binding Successful");
            }
        }
        mIsServiceConnected = true;
        TraceLog.exitLog();
    }

    /**
     * Method to unbind with vehicle service.
     * @param context : Context type.
     */
    public void unbindService(Context context) {
        if (mIsServiceConnected && mControlsServiceInterface != null) {
            context.unbindService(mServiceConnection);
            mControlsServiceInterface = null;
            mIsServiceConnected = false;
        }
    }

    /**
     * @brief Method to set vehicle camera icon status
     * @param  kind :  Camera kind
     * @param  value : Availability status of camera feature
     */
    public void setVehicleCameraIconStatus(int kind, int value) {
        TraceLog.entryLog();
        try {
            if (mControlsServiceInterface != null) {
                mControlsServiceInterface.setCameraStatus(kind, value);
                TraceLog.log(Log.INFO, TAG, "setVehicleCameraIconStatus value:" + value);
                TraceLog.log(Log.INFO, TAG, "setVehicleCameraIconStatus kind:" + kind);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_VEHICLE_CAM_ICON_STATUS, value);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setVehicleCameraIconStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get vehicle camera favorite status
     * @param  kind :  Camera kind
     * @return boolean : Favorite status of the given camera
     */
    public boolean getVehicleCameraFavoriteStatus(int kind) {
        TraceLog.entryLog();
        boolean favoriteStatus = false;
        try {
            if (mControlsServiceInterface != null) {
                favoriteStatus = mControlsServiceInterface.getVehicleCameraFavoriteStatus(kind);
                TraceLog.log(Log.INFO, TAG, "getVehicleCameraFavoriteStatus kind:" + kind
                        + "status" + favoriteStatus);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_VEHICLE_CAM_FAVORITE_KIND, kind);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_VEHICLE_CAM_FAVORITE_STATUS, favoriteStatus);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getVehicleCameraFavoriteStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
        return favoriteStatus;
    }
}