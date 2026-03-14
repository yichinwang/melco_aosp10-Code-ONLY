/**
 * @file      TripBWidgetDetailModel.java
 * @brief     TripBWidgetDetailModel class provides data to TripBWidgetDetailFragment.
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
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripBWidgetDetailsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripBWidgetPresenterNotify;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief TripBWidgetDetailModel class provides data to TripBWidgetDetailFragment.
 */
public class TripBWidgetDetailModel implements ITripBWidgetDetailModel, ITripDetailModelNotify {

    /**
     * Variable to hold the instance of Util class.
     */
    private Util mUtil;

    /**
     * Instance of the context of application
     */
    private Context mContext;

    /**
     * Instance for TripServiceInterfaceManager.
     */
    private TripServiceInterfaceManager mTripServiceInterfaceManager
            = TripServiceInterfaceManager.getInstance();

    /**
     * Handler instance for climate front model.
     */
    private VehicleTripBWidgetModelHandler mHandler;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;


    /**
     * @brief Constructor of ITripBWidgetDetailsPresenter
     * @param tripBWidgetPresenter : Instance of ITripBWidgetDetailsPresenter.
     */
    public TripBWidgetDetailModel(ITripBWidgetDetailsPresenter tripBWidgetPresenter) {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        addDetailsModelNotifier();
        mUtil = new Util();
        exitLog();
    }

    /**
     * @brief Method to add details model notifier.
     */
    private void addDetailsModelNotifier() {
        entryLog();
        mTripServiceInterfaceManager.addDetailsModelNotifier(this);
        exitLog();
    }


    @Override
    public void addPresenterListener(ITripBWidgetPresenterNotify tripBWidgetPresenterNotify) {
        entryLog();
        mHandler = new VehicleTripBWidgetModelHandler(tripBWidgetPresenterNotify, mLoggerInstance);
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
        return mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE);
    }

    /**
     * @brief  Method to assign value for Average speed depending on active trip with default unit
     * @return String : average speed with its default unit
     */
    @Override
    public String getAvgSpeed() {
        entryLog();
        exitLog();
        return mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE);
    }

    /**
     * @brief  Method to assign value for Travel time depending on active trip  specified format .
     * @return String : Travel time value of active trip
     */
    @Override
    public String getTravelTime() {
        entryLog();
        String travelTime = "";
        final String travelTimeHourValueB = mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_B_HOUR_VALUE);
        final String travelTimeMinuteValueB = mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_B_MINUTE_VALUE);
        final String vechicleLineConfiguration = mTripServiceInterfaceManager
                .getStatus(TripServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);

        String travelTimeValueB = TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE;

        if (vechicleLineConfiguration.equals(String.valueOf(TripServiceInterfaceConstants
                .VehicleLineConfiguration.STRADA))) {
            if (travelTimeHourValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueB = travelTimeHourValueB + ":" + travelTimeMinuteValueB;
            }
        } else {
            final String travelTimeSecondValueB = mTripServiceInterfaceManager
                    .getStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE);
            if (travelTimeHourValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueB = travelTimeHourValueB + ":" + travelTimeMinuteValueB + ":"
                        + travelTimeSecondValueB;
            }
        }

        if (travelTimeValueB.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueB = VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE;
        } else if (travelTimeValueB.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_EMPTY_VALUE)) {
            travelTimeValueB = VehicleHmiConstants.DASH + VehicleHmiConstants.BLANK_STRING_VALUE;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getTravelTime: Unknown Travel Time Value");
        }
        travelTime = travelTimeValueB;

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
        distanceValue = TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE;
        exitLog();
        return mTripServiceInterfaceManager.getStatus(distanceValue);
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
        mTripServiceInterfaceManager.resetTripB();
        exitLog();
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
     * @param tripBWidgetPresenter : Reference of TripBWidgetDetailPresenter.
     */
    @Override
    public void addTripBWidgetPresenter(ITripBWidgetDetailsPresenter tripBWidgetPresenter) {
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
            log(Log.WARN, VehicleHmiConstants.TAG, ">>> notifyPropertyChange: Handler NULL");

            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIPB_WIDGET_SERVICE_CONNECTION_FAILED);
        }
        exitLog();
    }


    /**
     * @brief This Class provides implementation details of VehicleTripDetailsModelHandler class.
     */
    private static class VehicleTripBWidgetModelHandler extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<ITripBWidgetPresenterNotify> mPresenterInstance;

        /**
         * Weak reference object for LogUtility
         */
        private WeakReference<LogUtility> mLogUtility;

        /**
         * @param presenter : Object of IVehicleTripDetailModelNotify interface
         * @brief Parameterized constructor for Trip Details Model handler
         */
        public VehicleTripBWidgetModelHandler(ITripBWidgetPresenterNotify presenter, LogUtility logUtility) {
            entryLog();
            mPresenterInstance = new WeakReference<ITripBWidgetPresenterNotify>(presenter);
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
            ITripBWidgetPresenterNotify presenterInstance = mPresenterInstance.get();

            if (mLogUtility != null) {
                mLogUtility.get().warn(VehicleHmiLogId
                        .VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_KIND, kind);
                mLogUtility.get().warn(VehicleHmiLogId
                        .VEHICLE_HMI_TRIPB_WIDGET_HANDLER_NOTIFY_VALUE, value);
            }

            if (presenterInstance != null) {
                if (kind == TripServiceInterfaceConstants.Kind.DISTANCE_UNIT) {
                    presenterInstance.onAverageDistanceChange(value);
                } else if (kind == TripServiceInterfaceConstants.Kind.SPEED_UNIT) {
                    presenterInstance.onAverageSpeedChange(value);
                } else if (kind == TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT) {
                    presenterInstance.onAverageFuelConsumptionChange(value);
                } else {
                    if (kind == TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE) {
                        presenterInstance.onAverageFuelConsumptionChange(value);
                    }
                    if (kind == TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE) {
                        presenterInstance.onAverageSpeedChange(value);
                    }
                    if (kind == TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_VALUE) {
                        presenterInstance.onAverageTimeTravelChange(value);
                    }
                    if (kind == TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE) {
                        presenterInstance.onAverageDistanceChange(value);
                    }
                }
            } else {
                if (mLogUtility != null) {
                    mLogUtility.get().warn(VehicleHmiLogId
                            .VEHICLE_HMI_TRIPB_WIDGET_HANDLER_PRESENTER_NULL_INSTANCE);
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
