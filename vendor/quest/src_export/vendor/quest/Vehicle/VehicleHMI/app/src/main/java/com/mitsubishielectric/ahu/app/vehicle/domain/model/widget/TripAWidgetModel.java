/**
 * @file        TripAWidgetModel.java
 * @brief       TripAWidgetModel class provides interface to connect with Trip service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripAWidgetPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripAWidgetPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief TripAWidgetModel class provides data to TripAWidgetFragment.
 */
public class TripAWidgetModel implements ITripAWidgetModel, ITripWidgetModelNotify {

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
     * Instance of TripAWidgetPresenter
     */
    private ITripAWidgetPresenter mTripAWidgetPresenter = null;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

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

    /**
     * @brief Load tab on success of connection
     * @param isConnected : boolean type
     */
    @Override
    public void onTripServiceConnectedStatus(boolean isConnected) {
        TraceLog.entryLog();
        if (isConnected && mContext != null) {
            mTripAWidgetPresenter.addTrip();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_WIDGET_SERVICE_CONNECTION_FAILED);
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
        if (isConnected) {
            mTripServiceInterfaceManager.bindService(mContext);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_WIDGET_SERVICE_CONNECTION_FAILED);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add TripAWidgetPresenter
     * @param tripAWidgetPresenter : Reference of TripAWidgetPresenter.
     */
    @Override
    public void addTripAWidgetPresenter(TripAWidgetPresenter tripAWidgetPresenter) {
        TraceLog.entryLog();
        mTripAWidgetPresenter = tripAWidgetPresenter;
        TraceLog.exitLog();
    }
}
