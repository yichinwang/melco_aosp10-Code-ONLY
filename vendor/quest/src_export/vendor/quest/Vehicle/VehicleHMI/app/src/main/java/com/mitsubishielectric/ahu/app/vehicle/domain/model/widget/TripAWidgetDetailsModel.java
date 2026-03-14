/**
 * @file      TripAWidgetDetailsModel.java
 * @brief     TripAWidgetDetailsModel class provides data to TripAWidgetDetailFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripAWidgetDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripWidgetPresenterNotify;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief TripAWidgetDetailsModel class provides data to TripAWidgetDetailFragment.
 */
public class TripAWidgetDetailsModel implements ITripAWidgetDetailsModel, ITripDetailModelNotify {

    /**
     * Variable to hold the instance of Util class.
     */
    private Util mUtil;

    /**
     * Instance of the context of application
     */
    private Context mContext;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance for TripServiceInterfaceManager.
     */
    private TripServiceInterfaceManager mTripServiceInterfaceManager
            = TripServiceInterfaceManager.getInstance();

    /**
     * Handler instance for climate front model.
     */
    private VehicleTripAWidgetModelHandler mHandler;

    /**
     * @brief Constructor of TripAWidgetDetailsModel
     * @param tripAWidgetPresenter : Instance of ITripAWidgetDetailPresenter.
     */
    public TripAWidgetDetailsModel(ITripAWidgetDetailPresenter tripAWidgetPresenter) {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        addDetailsModelNotifier();
        mUtil = new Util();
        exitLog();
    }

    /**
     * @brief Method to add details model modifier
     */
    private void addDetailsModelNotifier() {
        entryLog();
        mTripServiceInterfaceManager.addDetailsModelNotifier(this);
        exitLog();
    }

    @Override
    public void addPresenterListener(ITripWidgetPresenterNotify tripWidgetPresenterNotify) {
        entryLog();
        mHandler = new VehicleTripAWidgetModelHandler(tripWidgetPresenterNotify, mLoggerInstance);
        exitLog();
    }

    /**
     * @brief  Method to set context.
     * @param  context :  Context of application.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        mContext = context;
        exitLog();
    }

    /**
     * @brief  Method to assign value for Average Consumption depending on active trip with its unit
     * @return  String : average consumption value with its unit
     */
    @Override
    public String getAvgConsumption() {
        entryLog();
        exitLog();
        return mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE);
    }

    /**
     * @brief  Method to assign value for Average speed depending on active trip with default unit
     * @return String : average speed with its default unit
     */
    @Override
    public String getAvgSpeed() {
        entryLog();
        exitLog();
        return mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE);
    }

    /**
     * @brief  Method to assign value for Travel time depending on active trip  specified format .
     * @return String : Travel time value of active trip
     */
    @Override
    public String getTravelTime() {
        entryLog();
        String travelTime = "";
        final String travelTimeHourValueA = mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_A_HOUR_VALUE);
        final String travelTimeMinuteValueA = mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_A_MINUTE_VALUE);
        final String vechicleLineConfiguration = mTripServiceInterfaceManager
                .getStatus(TripServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);

        String travelTimeValueA = TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE;

        if (vechicleLineConfiguration.equals(String.valueOf(TripServiceInterfaceConstants
                .VehicleLineConfiguration.STRADA))) {
            if (travelTimeHourValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueA = travelTimeHourValueA + ":" + travelTimeMinuteValueA;
            }
        } else {
            final String travelTimeSecondValueA = mTripServiceInterfaceManager
                    .getStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE);
            if (travelTimeHourValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueA = travelTimeHourValueA + ":" + travelTimeMinuteValueA + ":"
                        + travelTimeSecondValueA;
            }
        }

        if (travelTimeValueA.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueA = VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE;
        } else if (travelTimeValueA.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_EMPTY_VALUE)) {
            travelTimeValueA = VehicleHmiConstants.DASH + VehicleHmiConstants.BLANK_STRING_VALUE;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getTravelTime: Unknown Travel Time Value");
        }
        travelTime = travelTimeValueA;

        exitLog();
        return travelTime;
    }

    /**
     * @brief  Method to assign value for Distance depending on active trip and fetch its unit.
     * @return String : Distance value with unit
     */
    @Override
    public String getAvgDistance() {
        entryLog();
        int distanceValue;
        distanceValue = TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE;
        exitLog();
        return mTripServiceInterfaceManager.getStatus(distanceValue);
    }

    /**
     * @brief Method to get current consumption.
     * @return String : Current consumption value.
     */
    @Override
    public String getCurrentConsumption() {
        entryLog();
        exitLog();
        return mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.INST_FUEL_CONSUMPTION_A_B);
    }

    /**
     * @brief Method to get range value.
     * @return String : Range value.
     */
    @Override
    public String getRange() {
        entryLog();
        exitLog();
        return mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.RANGE_A_B_VALUE);
    }

    /**
     * @brief Method to to get distance unit
     * @param unitKindId : unit Id.
     */
    public String getUnitName(int unitKindId) {
        entryLog();
        String unitName = VehicleHmiConstants.BLANK_STRING_VALUE;
        if (mContext != null && mUtil != null && mTripServiceInterfaceManager != null) {
            unitName = mUtil.getTripUnitName(mContext,
                    (int) Float.parseFloat(mTripServiceInterfaceManager.getStatus(unitKindId)));
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL, "getUnitName: null");
        }
        exitLog();
        return unitName;
    }

    /**
     * @brief Method to reset the currently active trip.
     */
    @Override
    public void resetTrip() {
        entryLog();
        mTripServiceInterfaceManager.resetTripA();
        exitLog();
    }

    /**
     * @brief Method to check Trip should have base display.
     * @return boolean : Status of base display.
     */
    @Override
    public boolean isBaseDisplay() {
        entryLog();
        boolean status = false;
        String clusterDisplayType = mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.PROXI_CLUSTER_DISPLAY_TYPE);
        String fuelType = mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants.Kind
                .PROXI_FUEL_TYPE);
        if (clusterDisplayType.equals(TripServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY)
                && !(fuelType.equals(TripServiceInterfaceConstants.FuelType.CNG)
                || fuelType.equals(TripServiceInterfaceConstants.FuelType.GPL))) {
            status = true;
        }
        exitLog();
        return status;
    }


    /**
     * @breif  Method to check whether all values are coming or not
     * @return boolean : Status  of reset button whether it is present or not
     */
    @Override
    public boolean checkResetValue() {
        entryLog();
        boolean statusResetButton;
        if (getAvgConsumption()
                .equals(VehicleHmiConstants.EMPTY_CHARACTER) && (getAvgSpeed()
                .equals(VehicleHmiConstants.EMPTY_CHARACTER) && (getTravelTime()
                .equals(VehicleHmiConstants.EMPTY_CHARACTER) && (getAvgConsumption()
                .equals(VehicleHmiConstants.EMPTY_CHARACTER))))) {
            statusResetButton = true;
        } else {
            statusResetButton = false;
        }
        exitLog();
        return statusResetButton;
    }

    /**
     * @brief Method to add Vehicle main presenter
     * @param tripAWidgetPresenter : Reference of TripAWidgetDetailPresenter.
     */
    @Override
    public void addTripAWidgetPresenter(ITripAWidgetDetailPresenter tripAWidgetPresenter) {
        entryLog();
        exitLog();
    }

    /**
     * @brief To notify the changes in the parameter depending on the trip
     * @param kind int :  Kind constant of trip which is to be reset.
     * @param value int : Reset constant.
     */
    @Override
    public void notifyStatus(int kind, String value) {
        entryLog();

        Bundle bundle = new Bundle();
        bundle.putInt("NotifyPropertyType", kind);
        bundle.putString("NotifyValue", value);
        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, VehicleHmiConstants.TAG, "> notifyPropertyChange: Handler NULL");

            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERT_CHANGE_NULL_HANDLER);
        }
        exitLog();
    }


    /**
     * @brief This Class provides implementation details of VehicleTripDetailsModelHandler class.
     */
    private static class VehicleTripAWidgetModelHandler extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<ITripWidgetPresenterNotify> mPresenterInstance;

        /**
         * Weak reference object for LogUtility
         */
        private WeakReference<LogUtility> mLogUtility;

        /**
         * @param presenter : Object of IVehicleTripDetailModelNotify interface
         * @brief Parameterized constructor for Trip Details Model handler
         */
        public VehicleTripAWidgetModelHandler(ITripWidgetPresenterNotify presenter, LogUtility logUtility) {
            entryLog();
            mPresenterInstance = new WeakReference<ITripWidgetPresenterNotify>(presenter);
            mLogUtility = new WeakReference<LogUtility>(logUtility);
            exitLog();
        }

        /**
         * @param msg : Message from handler
         * @brief Message handler method
         */
        @Override
        public void handleMessage(Message msg) {
            entryLog();

            Bundle bundle = msg.getData();
            int kind = bundle.getInt("NotifyPropertyType");
            String value = bundle.getString("NotifyValue");
            ITripWidgetPresenterNotify presenterInstance = mPresenterInstance.get();

            if (mLogUtility != null) {
                mLogUtility.get().warn(VehicleHmiLogId
                        .VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_KIND, kind);
                mLogUtility.get().warn(VehicleHmiLogId
                        .VEHICLE_HMI_TRIPA_WIDGET_HANDLER_NOTIFY_VALUE, value);
            }

            if (presenterInstance != null) {
                if (kind == TripServiceInterfaceConstants.Kind.DISTANCE_UNIT) {
                    presenterInstance.onAverageDistanceChange(value);
                } else if (kind == TripServiceInterfaceConstants.Kind.SPEED_UNIT) {
                    presenterInstance.onAverageSpeedChange(value);
                } else if (kind == TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT) {
                    presenterInstance.onAverageFuelConsumptionChange(value);
                } else {
                    if (kind == TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE) {
                        presenterInstance.onAverageFuelConsumptionChange(value);
                    }
                    if (kind == TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE) {
                        presenterInstance.onAverageSpeedChange(value);
                    }
                    if (kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_VALUE) {
                        presenterInstance.onAverageTimeTravelChange(value);
                    }
                    if (kind == TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE) {
                        presenterInstance.onAverageDistanceChange(value);
                    }
                }
            } else {
                if (mLogUtility != null) {
                    mLogUtility.get().warn(VehicleHmiLogId
                            .VEHICLE_HMI_TRIPA_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE);
                }
            }
            exitLog();
        }
    }

    /**
     * @brief Removes the Trip Service Listener.
     */
    @Override
    public void removeTripListener() {
        entryLog();
        mTripServiceInterfaceManager.removeDetailsModelNotifier(this);
        exitLog();
    }
}
