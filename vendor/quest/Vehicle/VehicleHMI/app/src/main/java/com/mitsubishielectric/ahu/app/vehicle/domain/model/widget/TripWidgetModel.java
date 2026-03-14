/**
 * @file        TripWidgetModel.java
 * @brief       TripWidgetModel class provides interface to connect with Trip service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Chinchu
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripWidgetPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripWidgetPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief TripWidgetModel class provides data to TripWidgetFragment.
 */
public class TripWidgetModel implements ITripWidgetModel, ITripWidgetModelNotify {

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
     * Instance of TripWidgetPresenter
     */
    private ITripWidgetPresenter mTripWidgetPresenter = null;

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
        mVehicleServiceInterfaceManager.addModelNotifier(this);
        mTripServiceInterfaceManager.addModelNotifier(this);
        mVehicleServiceInterfaceManager.bindService(context);
        mContext = context;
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
            mTripWidgetPresenter.addTrip();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_SRV_BINDING_FAILED);
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Service connection failed");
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
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VEHICLE_SERVICE_CONNECTED_BINDING_FAILED);

            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Service connection failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add TripWidgetPresenter
     * @param tripWidgetPresenter : Reference of TripWidgetPresenter.
     */
    @Override
    public void addTripWidgetPresenter(TripWidgetPresenter tripWidgetPresenter) {
        TraceLog.entryLog();
        mTripWidgetPresenter = tripWidgetPresenter;
        TraceLog.exitLog();
    }
}
