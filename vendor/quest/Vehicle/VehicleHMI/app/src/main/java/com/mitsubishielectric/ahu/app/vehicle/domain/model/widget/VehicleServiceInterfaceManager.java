/**
 * @file        VehicleServiceInterfaceManager.java
 * @brief       VehicleServiceInterfaceManager class provides interface to connect with Vehicle
 *              service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief VehicleServiceInterfaceManager class provides interface to connect with Vehicle service.
 */
public class VehicleServiceInterfaceManager implements ServiceConnection {

    /**
     * Instance variable for VehicleServiceInterfaceManager.
     */
    private static VehicleServiceInterfaceManager sInstance = new VehicleServiceInterfaceManager();

    /**
     * Instance of ITripWidgetModelNotify.
     */
    private ArrayList<ITripWidgetModelNotify> mTripWidgetModelList = new ArrayList<>();

    /**
     * Member variable to hold the status of service connection
     */
    private boolean mServiceConnectionStatus = false;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Default Constructor
     */
    private VehicleServiceInterfaceManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief To get the Instance of TripServiceInterfaceManager
     * @return Instance of VehicleServiceInterfaceManager
     */
    public static VehicleServiceInterfaceManager getInstance() {
        return sInstance;
    }

    /**
     * @brief Method to get notify about trip status
     * @param tripModelNotify instance of ITripDetailModelNotify
     */
    public void addModelNotifier(ITripWidgetModelNotify tripModelNotify) {
        TraceLog.entryLog();
        mTripWidgetModelList.add(tripModelNotify);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove  notify about trip status from list
     * @param tripModelNotify instance of ITripDetailModelNotify
     */
    public void removeModelNotifier(ITripWidgetModelNotify tripModelNotify) {
        TraceLog.entryLog();
        mTripWidgetModelList.remove(tripModelNotify);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service is connected.
     * @param componentName    : Component name.
     * @param iBinder : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        TraceLog.entryLog();
        mServiceConnectionStatus = true;
        if (mTripWidgetModelList.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < mTripWidgetModelList.size(); i++) {
                mTripWidgetModelList.get(i).onVehicleServiceConnectedStatus(true);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONNECTED_TRIP_WIDGET_MODEL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invokes when service is disconnected.
     * @param componentName : Component Name.
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        TraceLog.entryLog();
        mServiceConnectionStatus = false;
        if (mTripWidgetModelList.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < mTripWidgetModelList.size(); i++) {
                mTripWidgetModelList.get(i).onVehicleServiceConnectedStatus(true);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_DISCONNECTED_TRIP_WIDGET_MODEL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Bind with vehicle service through intent.
     * @param context : Reference to given context.
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            if (mServiceConnectionStatus == false) {
                Intent tripServiceIntent = new Intent();
                tripServiceIntent.setClassName(TripServiceInterfaceConstants.VEHICLE_SERVICE_PACKAGE_NAME,
                        TripServiceInterfaceConstants.VEHICLE_SERVICE_PACKAGE_NAME
                                + TripServiceInterfaceConstants.VEHICLE_SERVICE_CLASS_NAME);
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_PACKAGE,
                        TripServiceInterfaceConstants.VEHICLE_SERVICE_PACKAGE_NAME
                                + TripServiceInterfaceConstants.VEHICLE_SERVICE_CLASS_NAME);
                tripServiceIntent.putExtra(VehicleHmiConstants.BINDER_TYPE,
                        VehicleHmiConstants.DEFAULT_INT_VALUE);
                if (context.bindService(tripServiceIntent, this, Context
                        .BIND_AUTO_CREATE)) {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_SUCCESS);
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_VEHICLE_SRV_BIND_FAILED,
                            "Service binding failed");
                }
            } else {
                for (int i = VehicleHmiConstants.DEFAULT_INT_VALUE; i < mTripWidgetModelList.size(); i++) {
                    mTripWidgetModelList.get(i).onVehicleServiceConnectedStatus(true);
                }
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_WIDGET_VSM_BIND_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }
}
