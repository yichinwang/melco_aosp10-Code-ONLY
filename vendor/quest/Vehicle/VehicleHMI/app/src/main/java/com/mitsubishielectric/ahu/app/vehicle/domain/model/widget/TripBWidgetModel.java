/**
 * @file        TripBWidgetModel.java
 * @brief       TripBWidgetModel class provides interface to connect with Trip service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripBWidgetPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripBWidgetPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief TripBWidgetModel class provides data to TripBWidgetFragment.
 */
public class TripBWidgetModel implements ITripBWidgetModel, ITripWidgetModelNotify {

    /**
     * Instance of TripServiceInterfaceManager
     */
    private TripServiceInterfaceManager mTripServiceInterfaceManager
            = TripServiceInterfaceManager.getInstance();

    /**
     * Instance of VehicleServiceInterfaceManager
     */
    private VehicleServiceInterfaceManager mVehicleServiceInterfaceManager
            = VehicleServiceInterfaceManager.getInstance();
    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Instance of TripBWidgetPresenter
     */
    private ITripBWidgetPresenter mTripBWidgetPresenter = null;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * @brief Request to bind to the trip service
     * @param context : Context type
     */
    @Override
    public void initializeService(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mVehicleServiceInterfaceManager.addModelNotifier(this);
        mTripServiceInterfaceManager.addModelNotifier(this);
        mVehicleServiceInterfaceManager.bindService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Load tab on success of connection
     * @param isConnected : boolean type
     */
    @Override
    public void onTripServiceConnectedStatus(boolean isConnected) {
        TraceLog.entryLog();
        if (isConnected) {
            mTripBWidgetPresenter.addTrip();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_B_WIDGET_SERVICE_CONNECTION_FAILED);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check status of service connected
     * @param isConnected : boolean which refer the vehicle service connected or not
     */
    @Override
    public void onVehicleServiceConnectedStatus(boolean isConnected) {
        TraceLog.entryLog();
        if (isConnected && mContext != null) {
            mTripServiceInterfaceManager.bindService(mContext);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_WIDGET_SERVICE_CONNECTION_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add TripBWidgetPresenter
     * @param tripBWidgetPresenter : Reference of TripBWidgetPresenter.
     */
    @Override
    public void addTripBWidgetPresenter(TripBWidgetPresenter tripBWidgetPresenter) {
        TraceLog.entryLog();
        mTripBWidgetPresenter = tripBWidgetPresenter;
        TraceLog.exitLog();
    }


    /**
     * @brief Method to un-initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    @Override
    public void unInitializeService(Context context) {
        TraceLog.entryLog();
        mVehicleServiceInterfaceManager.removeModelNotifier(this);
        mTripServiceInterfaceManager.removeModelNotifier(this);
        TraceLog.exitLog();
    }
}
