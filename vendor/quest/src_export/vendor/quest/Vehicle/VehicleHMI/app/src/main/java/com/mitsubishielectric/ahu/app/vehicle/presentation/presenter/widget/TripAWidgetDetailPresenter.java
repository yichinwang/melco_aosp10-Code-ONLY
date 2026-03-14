/**
 * @file      TripAWidgetDetailPresenter.java
 * @brief     TripAWidgetDetailPresenter class act as a interface between TripAWidgetDetailFragment
 *            and TripAWidgetDetailsModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripAWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripAWidgetDetail;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief TripAWidgetDetailPresenter interface between TripAWidgetDetailFragment TripAWidgetDetailsModel.
 */

public class TripAWidgetDetailPresenter implements ITripAWidgetDetailPresenter, ITripWidgetPresenterNotify {

    /**
     * Instance of ITripAWidgetDetail interface.
     */
    private ITripAWidgetDetail mTripAWidgetView;

    /**
     * Instance of TripAWidgetDetailsModel class.
     */
    private TripAWidgetDetailsModel mTripAWidgetModel;

    /**
     * @brief Constructor of TripAWidgetDetailPresenter
     * @param tripAWidgetView : Instance of ITripAWidgetView.
     */
    public TripAWidgetDetailPresenter(ITripAWidgetDetail tripAWidgetView) {
        entryLog();
        mTripAWidgetView = tripAWidgetView;
        mTripAWidgetModel = new TripAWidgetDetailsModel(this);
        setListener();
        exitLog();
    }

    /**
     * @brief Method to set Listeners.
     */
    private void setListener() {
        entryLog();
        mTripAWidgetModel.addTripAWidgetPresenter(this);
        mTripAWidgetModel.addPresenterListener(this);
        exitLog();
    }

    /**
     * @brief Load the  parameter values to view
     */
    @Override
    public void loadTripDetails(Context context) {
        entryLog();

        mTripAWidgetModel.setContext(context);
        mTripAWidgetView.showWidgetView();
        mTripAWidgetView.updateAverageConsumption(mTripAWidgetModel.getAvgConsumption()
                + VehicleHmiConstants.BLANK_STRING_VALUE + mTripAWidgetModel.getUnitName(
                TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT));
        mTripAWidgetView.updateAverageSpeed(mTripAWidgetModel.getAvgSpeed()
                + VehicleHmiConstants.BLANK_STRING_VALUE + mTripAWidgetModel.getUnitName(
                TripServiceInterfaceConstants.Kind.SPEED_UNIT));
        mTripAWidgetView.updateTravelTime(mTripAWidgetModel.getTravelTime());
        mTripAWidgetView.updateDistance(mTripAWidgetModel.getAvgDistance()
                + VehicleHmiConstants.BLANK_STRING_VALUE + mTripAWidgetModel.getUnitName(
                TripServiceInterfaceConstants.Kind.DISTANCE_UNIT));
        mTripAWidgetView.updateResetButtonVisibility(checkTripStatus());
        exitLog();
    }

    /**
     * @brief Rest the current active Trip
     */
    @Override
    public void resetTrip() {
        entryLog();
        mTripAWidgetModel.resetTrip();
        exitLog();
    }

    /**
     * @brief Update the current trip average fuel consumption
     * @param value : average consumption value
     */
    @Override
    public void onAverageFuelConsumptionChange(String value) {
        entryLog();
        mTripAWidgetView
                .updateAverageConsumption(mTripAWidgetModel.getAvgConsumption()
                        + VehicleHmiConstants.BLANK_STRING_VALUE + mTripAWidgetModel
                        .getUnitName(TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT));
        mTripAWidgetView.updateResetButtonVisibility(checkTripStatus());
        exitLog();
    }

    /**
     * @brief Update the current trip average speed
     * @param value : average speed value
     */
    @Override
    public void onAverageSpeedChange(String value) {
        entryLog();
        mTripAWidgetView.updateAverageSpeed(mTripAWidgetModel.getAvgSpeed()
                + VehicleHmiConstants.BLANK_STRING_VALUE + mTripAWidgetModel.getUnitName(
                TripServiceInterfaceConstants.Kind.SPEED_UNIT));
        mTripAWidgetView.updateResetButtonVisibility(checkTripStatus());
        exitLog();
    }

    /**
     * @brief Update the current trip travel time
     * @param value : travel time value
     */
    @Override
    public void onAverageTimeTravelChange(String value) {
        entryLog();
        mTripAWidgetView.updateTravelTime(mTripAWidgetModel.getTravelTime());
        mTripAWidgetView.updateResetButtonVisibility(checkTripStatus());
        exitLog();
    }

    /**
     * @brief Update the current trip distance time
     * @param value : travel distance value
     */

    @Override
    public void onAverageDistanceChange(String value) {
        entryLog();
        mTripAWidgetView.updateDistance((mTripAWidgetModel.getAvgDistance())
                + VehicleHmiConstants.BLANK_STRING_VALUE + mTripAWidgetModel.getUnitName(
                TripServiceInterfaceConstants.Kind.DISTANCE_UNIT));
        mTripAWidgetView.updateResetButtonVisibility(checkTripStatus());
        exitLog();

    }

    /**
     * @brief Check  the parameters values are  coming after resetting
     * @return boolean : refer the reset state for parameters
     */
    @Override
    public boolean checkTripStatus() {
        entryLog();
        boolean resetStatus = false;
        List<String> tripADetailList = new ArrayList<>();
        tripADetailList.add(mTripAWidgetModel.getAvgConsumption());
        tripADetailList.add(mTripAWidgetModel.getAvgSpeed());
        tripADetailList.add(mTripAWidgetModel.getTravelTime());
        tripADetailList.add(mTripAWidgetModel.getAvgDistance());

        for (String tripDetail : tripADetailList) {
            if (!(tripDetail.equals(VehicleHmiConstants
                    .PROPERTY_RESET_VALUE) || tripDetail.equals(
                    VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE)
                    || tripDetail.equals(VehicleHmiConstants.TRAVEL_TIME_RESET_2_VALUE)
                    || tripDetail.equals(VehicleHmiConstants.TRAVEL_TIME_RESET_5_VALUE)
                    || tripDetail.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_EMPTY_VALUE)
                    || tripDetail.equals(VehicleHmiConstants.DASH))) {
                resetStatus = true;
            }
        }

        exitLog();
        return resetStatus;
    }

    /**
     * @brief Removes the Trip Service Listener.
     */
    @Override
    public void removeTripListener() {
        entryLog();
        mTripAWidgetModel.removeTripListener();
        exitLog();
    }
}
