/**
 * @file       VehicleTripDetailContainerPresenter.java
 * @brief      VehicleTripDetailContainerPresenter class act as a interface between VehicleTripDetailContainerFragment
 *             and VehicleTripDetailContainerModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Susmita Nayak
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.TripViewId;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.IVehicleTripDetailContainerModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.TripItem;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripDetailContainerModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip.IVehicleTripDetailContainerView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TripId;

import java.util.ArrayList;

/**
 * @brief VehicleTripDetailContainerPresenter class act as a interface between VehicleTripDetailContainerFragment
 *        and VehicleTripDetailContainerModel..
 */
public class VehicleTripDetailContainerPresenter implements IVehicleTripDetailContainerPresenter,
        IVehicleTripDetailContainerModelNotify {

    /**
     * Instance of VehicleTripListView interface.
     */
    private IVehicleTripDetailContainerView mVehicleTripDetailListView;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleTripListModel class.
     */
    private VehicleTripDetailContainerModel mVehicleTripDetailsModel;

    /**
     * Constructor of VehicleTripContainerPresenter
     * @param vehicleTripDetailsView : Instance of IVehicleTripListView.
     */
    public VehicleTripDetailContainerPresenter(IVehicleTripDetailContainerView vehicleTripDetailsView) {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleTripDetailListView = vehicleTripDetailsView;
        mVehicleTripDetailsModel = new VehicleTripDetailContainerModel();
        addPresenterListener();
        exitLog();
    }

    /**
     * @brief Method to add Presenter Listener.
     */
    private void addPresenterListener() {
        entryLog();
        mVehicleTripDetailsModel.addPresenterListener(this);
        exitLog();
    }

    /**
     * @brief Function to call when view is changed.
     */
    @Override

    public void loadTripListView() {
        entryLog();
        mVehicleTripDetailsModel.updateTripView(TripViewId.TRIP_LIST_VIEW);
        exitLog();
    }

    /**
     * @brief Function to load trip details.
     */
    @Override
    public void loadTripDetails() {
        entryLog();
        int tripId = mVehicleTripDetailsModel.getActiveTripId();
        log(Log.INFO, "TripId VehicleTripDetailContainerPresenter", "TripId: " + tripId);

        if (tripId == TripId.CURRENT_TRIP_ID || tripId == TripId.TRIP_A_ID
                || tripId == TripId.TRIP_B_ID || tripId == TripId.FUEL_ID) {
            mVehicleTripDetailListView.updateTripDetailsHeader(tripId);
            ArrayList<TripItem> tripDetails =  mVehicleTripDetailsModel.getTripDetails();
            mVehicleTripDetailListView.updateTripDetails(tripDetails);
            mVehicleTripDetailListView.showResetButton(mVehicleTripDetailsModel.getActiveTripId());
            mVehicleTripDetailListView.enableResetButton(checkPropertyValue(tripDetails));
            mVehicleTripDetailListView.updateResetButtonText(mVehicleTripDetailsModel
                    .getActiveTripId());
            showScrollButton(tripDetails);
        } else {
            log(Log.INFO, VehicleHmiConstants.TAG,
                    "Model has returned invalid trip id.");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_ID_FROM_MODEL);

        }
        exitLog();
    }

    /**
     * Method to reset trip short click.
     */
    @Override
    public void resetTripShortClick() {
        entryLog();
        TraceLog.log(Log.INFO, "TripId",
                "VehicleTripDetailContainerPresenter onShortClick : " + "resetTripShortClick");
        mVehicleTripDetailsModel.resetTripShortClick();
        exitLog();
    }

    /**
     * Method to reset trip short click.
     */
    @Override
    public void resetTrip() {
        entryLog();
        mVehicleTripDetailsModel.resetTripDetails();
        exitLog();
    }

    /**
     * @brief Method to start observer to listen for trip property change.
     */
    @Override
    public void startObserver() {
        entryLog();
        mVehicleTripDetailsModel.startObserving();
        exitLog();
    }

    /**
     * @brief Method to stop observer to listen for trip property change.
     */
    @Override
    public void stopObserver() {
        entryLog();
        mVehicleTripDetailsModel.stopObserving();
        exitLog();
    }

    /**
     * Method to invoke when property is changed.
     * @param tripDetails : Array List.
     */
    @Override
    public void onTripPropertyChanged(ArrayList<TripItem> tripDetails) {
        entryLog();
        if (tripDetails != null) {
            mVehicleTripDetailListView.updateChangedTripDetails(tripDetails);
            mVehicleTripDetailListView.enableResetButton(checkPropertyValue(tripDetails));
            showScrollButton(tripDetails);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_DETAILS_NULL, " Trip details list value is null.");
        }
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
            mVehicleTripDetailListView.onTuneKnobEnterPressed();
        } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION) {
            mVehicleTripDetailListView.onTuneKnobRightScroll();
        } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION) {
            mVehicleTripDetailListView.onTuneKnobLeftScroll();
        } else {
            mLoggerInstance.debug(VehicleHmiLogId.VEHICLE_HMI_EXT_INPUT_KEY_INVALID,
                    "External input key is invalid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check that the trip detail list have 0 property value.
     * @param tripDetails : Array List.
     * @return boolean.
     */
    public boolean checkPropertyValue(ArrayList<TripItem> tripDetails) {
        entryLog();
        boolean resetStatus = false;
        if (tripDetails != null) {
            //Checking that the tripDetails contains any value other than zero
            for (int i = 0; i < tripDetails.size(); i++) {
                if (!(tripDetails.get(i).getPropertyValue().equals(VehicleHmiConstants.PROPERTY_RESET_VALUE)
                        || tripDetails.get(i).getPropertyValue().equals(
                        VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE)
                        || tripDetails.get(i).getPropertyValue().equals(
                        VehicleHmiConstants.TRAVEL_TIME_RESET_2_VALUE)
                        || tripDetails.get(i).getPropertyValue().equals(
                        VehicleHmiConstants.TRAVEL_TIME_RESET_3_VALUE)
                        || tripDetails.get(i).getPropertyValue().equals(
                        VehicleHmiConstants.TRAVEL_TIME_RESET_4_VALUE)
                        || tripDetails.get(i)
                        .getPropertyValue().equals(VehicleHmiConstants.DASH))) {
                    resetStatus = true;
                }
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_LIST_NULL,
                    " Trip details list value is null.");
        }
        exitLog();
        return resetStatus;
    }

    /**
     * @brief Method to show scroll button.
     * @param tripDetails : Array List of Trip Details.
     */
    public void showScrollButton(ArrayList<TripItem> tripDetails) {
        entryLog();
        int activeTripId = mVehicleTripDetailsModel.getActiveTripId();

        if ((activeTripId == TripId.CURRENT_TRIP_ID || activeTripId == TripId.TRIP_A_ID
                || activeTripId == TripId.TRIP_B_ID || activeTripId == TripId.FUEL_ID)
                    && tripDetails != null) {
            boolean visibility = true;
            if (mVehicleTripDetailsModel.getActiveTripId() == TripId.CURRENT_TRIP_ID) {
                if (tripDetails.size() <= VehicleHmiConstants.CURRENT_TRIP_DETAIL_VERTICAL_SPAN) {
                    visibility = false;
                }
            } else if (mVehicleTripDetailsModel.getActiveTripId() == TripId.FUEL_ID) {
                if (tripDetails.size() <= VehicleHmiConstants.FUEL_VERTICAL_SPAN) {
                    visibility = false;
                }
            } else {
                if (tripDetails.size() <= VehicleHmiConstants.TRIP_A_DETAIL_VERTICAL_SPAN) {
                    visibility = false;
                }
            }
            mVehicleTripDetailListView.showScrollButton(visibility);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SCROLL_INVALID_TRIP_ID,
                    "Model has returned invalid trip id.");
        }
        exitLog();
    }
}