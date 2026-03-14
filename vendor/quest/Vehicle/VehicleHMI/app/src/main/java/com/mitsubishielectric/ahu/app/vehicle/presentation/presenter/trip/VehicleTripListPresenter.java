
/**
 * @file       VehicleTripListPresenter.java
 * @brief      VehicleTripListPresenter class act as a interface between VehicleTripListFragment and
 *             VehicleTripListModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.IVehicleTripListModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripListModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip.IVehicleTripListView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TripId;

import java.util.ArrayList;

/**
 * @brief VehicleTripListPresenter class act as a interface between VehicleTripListFragment and
 *        VehicleTripListModel.
 */
public class VehicleTripListPresenter implements IVehicleTripListPresenter, IVehicleTripListModelNotify {

    /**
     * Instance of VehicleTripListView interface.
     */
    private IVehicleTripListView mVehicleTripListView;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleTripListModel class.
     */
    private VehicleTripListModel mVehicleTripListModel;

    /**
     * Constructor of VehicleTripContainerPresenter
     * @param vehicleTripListView : Instance of IVehicleTripListView.
     */
    public VehicleTripListPresenter(IVehicleTripListView vehicleTripListView) {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleTripListView = vehicleTripListView;
        mVehicleTripListModel = new VehicleTripListModel();
        addPresenterListener();
        exitLog();
    }

    /**
     * @brief Method to add Presenter Listener.
     */
    private void addPresenterListener() {
        entryLog();
        mVehicleTripListModel.addPresenterListener(this);
        exitLog();
    }

    /**
     * @brief Function to load trip list.
     */
    @Override
    public void loadTripList() {
        entryLog();
        ArrayList<Integer> tripList = mVehicleTripListModel.getTripList();
        if (tripList != null) {
            mVehicleTripListView.updateTripList(tripList);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_NULL);
        }
        exitLog();
    }

    /**
     * @brief Function to call when trip is selected.
     * @param index : mIndex of trip list.
     */
    @Override
    public void loadTripSelected(int index) {
        entryLog();
        TraceLog.log(Log.INFO, " [Trip] index VehicleTripListPresenter", "index: " + index);
        if (index == TripId.CURRENT_TRIP_ID || index == TripId.TRIP_A_ID
                || index == TripId.TRIP_B_ID || index == TripId.FUEL_ID) {
            mVehicleTripListModel.updateTripDetails(index);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_INDEX_LIST_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to start observer to listen for trip property change.
     */
    @Override
    public void startObserver() {
        entryLog();
        mVehicleTripListModel.startObserving();
        exitLog();
    }

    /**
     * @brief Method to stop observer to listen for trip property change.
     */
    @Override
    public void stopObserver() {
        entryLog();
        mVehicleTripListModel.stopObserving();
        exitLog();
    }

    /**
     * @brief Interface to notify ExternalInputKey event to presenter.
     * @param externalInputKeyValue : external Input Key Value
     */
    @Override
    public void onExternalInputKeyObserved(int externalInputKeyValue) {
        TraceLog.entryLog();
        if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER) {
            mVehicleTripListView.onTuneKnobEnterPressed();
        } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION) {
            mVehicleTripListView.onTuneKnobRightScroll();
        } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION) {
            mVehicleTripListView.onTuneKnobLeftScroll();
        } else {
            mLoggerInstance.debug(VehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_INVALID,
                    "External input key is invalid");
        }
        TraceLog.exitLog();
    }
}