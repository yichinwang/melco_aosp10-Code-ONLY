/**
 * @file VehicleTripDetailContainerModel.java
 * @brief VehicleTripDetailContainerModel class provides data to VehicleTripDetailContainerFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Susmita Nayak
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehiclePropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.TripPropertyId;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.TripViewId;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TripId;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * @brief VehicleTripDetailContainerModel class provides data to VehicleTripDetailContainerFragment.
 */
public class VehicleTripDetailContainerModel implements IVehiclePropertyObserver, IVehicleTripDetailContainerModel {

    /**
     * Instance of TripItem Array List Items.
     */
    private static ArrayList<TripItem> sActiveTripList = new ArrayList<>();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Vehicle property pool.
     */
    private VehicleTripPropertyPool mVehicleTripPropertyPool;

    /**
     * Instance of VsmServiceInterfaceManager
     */
    private VehicleTripServiceInterfaceManager mVehicleTripServiceInterfaceManager =
            VehicleTripServiceInterfaceManager.getInstance();

    /**
     * Instance of VehicleTripServiceInterfaceManager
     */
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager
            = VsmServiceInterfaceManager.getInstance();

    /**
     * Instance of VehicleTripProperty denoting Trip View.
     */
    private VehicleTripProperty mTripView;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    private VehicleTripProperty mTripId;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    private VehicleTripProperty mChangedTripId;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    private ArrayList<TripItem> mTripDetailList = new ArrayList<>();

    /**
     * Handler instance for climate front model.
     */
    private VehicleTripDetailsModelHandler mHandler;

    /**
     * Instance of VehicleSettingsProperty
     */
    private VehicleTripProperty mExternalInputKey;

    /**
     * Screen size
     */
    private final VehicleTripProperty mScreenSize;

    /**
     * Screen size
     */
    private int mMarketArea;

    /**
     * @brief Constructor of VehicleTripDetailModel class.
     */
    public VehicleTripDetailContainerModel() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleTripPropertyPool = VehicleTripPropertyPool.getInstance();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        mMarketArea = mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);


        //Get all observable properties for Vehicle front
        if (mVehicleTripPropertyPool != null) {
            mTripView = mVehicleTripPropertyPool.getObservable(TripPropertyId.VEHICLE_TRIP_VIEW);
            mTripId = mVehicleTripPropertyPool.getObservable(TripPropertyId.VEHICLE_TRIP_ID);
            mChangedTripId = mVehicleTripPropertyPool.getObservable(TripPropertyId
                    .VEHICLE_CHANGED_TRIP_ID);
            mExternalInputKey = mVehicleTripPropertyPool.getObservable(VehicleHmiConstants
                    .TripPropertyId.EXTERNAL_INPUT_KEY);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERTYPOOL_NOT_INITIALIZED);
        }
        exitLog();
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : object of IVehicleTripContainerModelNotify.
     */
    public void addPresenterListener(IVehicleTripDetailContainerModelNotify presenterListener) {
        entryLog();
        mHandler = new VehicleTripDetailsModelHandler(presenterListener);
        exitLog();
    }

    /**
     * @brief Method to get trip detail list.
     * @return ArrayList - TripItem : List of trip details.
     */
    @Override
    public ArrayList<TripItem> getTripDetails() {
        entryLog();

        if (mTripId.getData() == TripId.CURRENT_TRIP_ID) {
            mTripDetailList = getCurrentTripDetails();
        } else if (mTripId.getData() == TripId.TRIP_A_ID) {
            mTripDetailList = getTripADetails();
        } else if (mTripId.getData() == TripId.TRIP_B_ID) {
            mTripDetailList = getTripBDetails();
        } else if (mTripId.getData() == TripId.FUEL_ID) {
            mTripDetailList = getFuelDetails();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_DETAIL);
        }

        mVehicleTripPropertyPool.setTripDetailList(mTripDetailList);
        exitLog();
        ArrayList<TripItem> tipDetailList = mTripDetailList;
        return tipDetailList;
    }

    /**
     * Method to change trip view.
     * @param tripView : View ID.
     */
    @Override
    public void updateTripView(int tripView) {
        entryLog();
        if (tripView == TripViewId.TRIP_LIST_VIEW) {
            mTripView.setData(tripView);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_VIEW);
        }
        exitLog();
    }

    /**
     * @brief Method to get active trip id.
     * @return int : trip id.
     */
    @Override
    public int getActiveTripId() {
        entryLog();
        exitLog();
        return mTripId.getData();
    }

    /**
     * @brief Method to get reset trip short click.
     */
    @Override
    public void resetTripShortClick() {
        entryLog();
        TraceLog.log(Log.WARN, "TripId",
                "VehicleTripDetailContainerModel onShortClick : " + "resetTripShortClick");
        mVehicleTripServiceInterfaceManager.resetTripShortClick();
        exitLog();
    }

    /**
     * @brief Method to get reset trip detail.
     */
    @Override
    public void resetTripDetails() {
        entryLog();

        if (mTripId.getData() == TripId.TRIP_A_ID) {
            mVehicleTripServiceInterfaceManager.resetTripA();
        } else if (mTripId.getData() == TripId.TRIP_B_ID) {
            mVehicleTripServiceInterfaceManager.resetTripB();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_TRIP_ID);
        }

        mChangedTripId.setData(mTripId.getData());
        exitLog();
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mChangedTripId.registerObserver(this);
        mExternalInputKey.registerObserver(this);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        mChangedTripId.unRegisterObserver(this);
        mExternalInputKey.unRegisterObserver(this);
    }

    /**
     * Method to notify property change.
     * @param propertyType : Vehicle property type.
     * @param data : Vehicle property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        entryLog();

        Bundle bundle = new Bundle();
        bundle.putInt("NotifyPropertyType", propertyType);
        bundle.putInt("NotifyValue", data);
        bundle.putInt("ChangedTripID", mChangedTripId.getPropertyType());
        bundle.putInt("externalInputKeyValue", mExternalInputKey.getPropertyType());
        bundle.putInt("activeTripID", getActiveTripId());

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_HANDLER_NULL);
        }
        exitLog();
    }

    /**
     * @brief Method to get Current Trip detail list.
     * @return ArrayList<TripDetailItem> : Current trip detail list </TripDetailItem>.
     */
    private ArrayList<TripItem> getCurrentTripDetails() {
        entryLog();
        ArrayList<TripItem> detailList = new ArrayList<>();
        TripItem tripDetailItem;

        String fuelConsumptionValue = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.INST_FUEL_CONSUMPTION_A_B);
        String fuelConsumptionUnit = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.FUEL_CONSUMPTION_UNIT);
        String distanceValue = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.RANGE_A_B_VALUE);
        String distanceUnit = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.DISTANCE_UNIT);

        int tripAvailability = mVehicleTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                .Kind.TRIP_AVAILABILITY);

        tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE,
                distanceValue, (int) Float.parseFloat(distanceUnit));
        detailList.add(tripDetailItem);

        if (tripAvailability != TripServiceInterfaceConstants.TripAvailability.VALUE_LIST7) {
            tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind
                    .INST_FUEL_CONSUMPTION_A_B, fuelConsumptionValue, (int) Float.parseFloat(fuelConsumptionUnit));
            detailList.add(tripDetailItem);
            TraceLog.log(Log.WARN, "[Trip]",
                    "VehicleTripDetailContainerModel getCurrenTrip ." + (getActiveTripId()));
        }

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "FuelConsumptionValue " + fuelConsumptionValue);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Range " + distanceValue);

        if (getActiveTripId() == TripId.CURRENT_TRIP_ID) {
            setActiveTripList(detailList);
        }
        exitLog();
        return detailList;
    }

    /**
     * @brief Method to get Trip A detail list
     * @return ArrayList<TripDetailItem> : Trip A detail list </TripDetailItem>.
     */
    private ArrayList<TripItem> getTripADetails() {
        entryLog();

        ArrayList<TripItem> detailList = new ArrayList<>();
        TripItem tripDetailItem;

        int tripAvailability = mVehicleTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                .Kind.TRIP_AVAILABILITY);

        final String clusterDisplayType = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.PROXI_CLUSTER_DISPLAY_TYPE);

        final String vechicleLineConfiguration = mVehicleTripServiceInterfaceManager
                .getStatus(TripServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);

        final String fuelConsumptionValue = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.INST_FUEL_CONSUMPTION_A_B);
        final String fuelConsumptionUnit = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.FUEL_CONSUMPTION_UNIT);

        final String distanceValue = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.RANGE_A_B_VALUE);
        final String distanceUnit = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.DISTANCE_UNIT);

        final String avgFuelConsumptionValueA = mVehicleTripServiceInterfaceManager.getStatus(
                TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE);
        final String avgAvgSpeedValueA = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.AVG_SPEED_A_VALUE);

        final String avgAvgSpeedUnitA = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.SPEED_UNIT);
        final String distanceCoveredValueA = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.DISTANCE_A_VALUE);

        final String travelTimeHourValueA = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_A_HOUR_VALUE);
        final String travelTimeMinuteValueA = mVehicleTripServiceInterfaceManager
                .getStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_MINUTE_VALUE);
        final String travelTimeSecondValueA = mVehicleTripServiceInterfaceManager
                .getStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_SECOND_VALUE);

        String travelTimeValueA = TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE;

        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (travelTimeHourValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueA = travelTimeHourValueA + "h" + travelTimeMinuteValueA
                        + "m" + travelTimeSecondValueA + "s";
            }
        } else {

            if (travelTimeHourValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueA != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueA = travelTimeHourValueA + ":" + travelTimeMinuteValueA + ":" + travelTimeSecondValueA;
            }
        }

        if (travelTimeValueA.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueA = VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE;
        } else if (travelTimeValueA.equals(VehicleHmiConstants.EXPECTED_STRADA_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueA = VehicleHmiConstants.TRAVEL_TIME_RESET_2_VALUE;
        } else if (travelTimeValueA.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_EMPTY_VALUE)) {
            travelTimeValueA = VehicleHmiConstants.DASH;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getTripADetails: Unknown Travel Time Value");
        }

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "InstFuelConsumptionValue " + fuelConsumptionValue);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Range " + distanceValue);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "AverageSpeed " + avgAvgSpeedValueA);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Distance " + distanceCoveredValueA);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "TimeHour " + travelTimeHourValueA);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "TravelTimeValueA " + travelTimeValueA);


        if (clusterDisplayType.equals(TripServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY)) {
            if ((mMarketArea == TripServiceInterfaceConstants.MarketAreaProxy.LATAM)) {
                if (tripAvailability != TripServiceInterfaceConstants.TripAvailability.VALUE_LIST3
                        && tripAvailability != TripServiceInterfaceConstants.TripAvailability.VALUE_LIST5) {
                    tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE,
                            distanceValue, (int) Float.parseFloat(distanceUnit));
                    detailList.add(tripDetailItem);
                }
            }
            if (tripAvailability != TripServiceInterfaceConstants.TripAvailability.VALUE_LIST6) {
                tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind
                        .INST_FUEL_CONSUMPTION_A_B, fuelConsumptionValue, (int) Float
                        .parseFloat(fuelConsumptionUnit));
                detailList.add(tripDetailItem);
            }
        }

        if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST4
                && tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST5) {
            tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind
                    .AVG_FUEL_CONSUMPTION_A_VALUE, avgFuelConsumptionValueA,
                    (int) Float.parseFloat(fuelConsumptionUnit));
            detailList.add(tripDetailItem);
        }

        if (!vechicleLineConfiguration.equals(String.valueOf(TripServiceInterfaceConstants
                .VehicleLineConfiguration.RENEGADE))
                && (tripAvailability != TripServiceInterfaceConstants.TripAvailability.VALUE_LIST4
                && tripAvailability != TripServiceInterfaceConstants.TripAvailability.VALUE_LIST5)) {
            tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE,
                    avgAvgSpeedValueA, (int) Float.parseFloat(avgAvgSpeedUnitA));
            detailList.add(tripDetailItem);
        }

        tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE,
                distanceCoveredValueA, (int) Float.parseFloat(distanceUnit));
        detailList.add(tripDetailItem);

        tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_VALUE,
                travelTimeValueA, TripServiceInterfaceConstants.Unit.INVALID);
        detailList.add(tripDetailItem);
        TraceLog.log(Log.WARN, "[Trip] VehicleTripDetailContainerModel getTripA",
                "TripId ." + (getActiveTripId()));
        if (getActiveTripId() == TripId.TRIP_A_ID) {
            setActiveTripList(detailList);
        }
        exitLog();
        return detailList;
    }

    /**
     * @brief Method to get Trip B detail list
     * @return ArrayList<TripDetailItem> : Trip B detail list </TripDetailItem>.
     */
    private ArrayList<TripItem> getTripBDetails() {
        entryLog();
        TripItem tripDetailItem;

        final String vechicleLineConfiguration = mVehicleTripServiceInterfaceManager
                .getStatus(TripServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);

        int tripAvailability = mVehicleTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                .Kind.TRIP_AVAILABILITY);

        final String distanceValueB = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.DISTANCE_B_VALUE);
        final String distanceUnitB = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.DISTANCE_UNIT);

        final String avgFuelConsumptionValueB = mVehicleTripServiceInterfaceManager.getStatus(
                TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE);
        final String fuelConsumptionUnit = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.FUEL_CONSUMPTION_UNIT);

        final String avgAvgSpeedValueB = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.AVG_SPEED_B_VALUE);
        final String avgAvgSpeedUnitB = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.SPEED_UNIT);

        final String travelTimeHourValueB = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.TRAVEL_TIME_B_HOUR_VALUE);
        final String travelTimeMinuteValueB = mVehicleTripServiceInterfaceManager
                .getStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_MINUTE_VALUE);
        final String travelTimeSecondValueB = mVehicleTripServiceInterfaceManager
                .getStatus(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_SECOND_VALUE);

        String travelTimeValueB = TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE;

        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (travelTimeHourValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueB = travelTimeHourValueB + "h" + travelTimeMinuteValueB
                        + "m" + travelTimeSecondValueB + "s";
            }
        } else {

            if (travelTimeHourValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeMinuteValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE
                    || travelTimeSecondValueB != TripServiceInterfaceConstants.NO_INFORMATION_AVAILABLE_VALUE) {
                travelTimeValueB = travelTimeHourValueB + ":" + travelTimeMinuteValueB + ":" + travelTimeSecondValueB;
            }
        }

        if (travelTimeValueB.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueB = VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE;
        } else if (travelTimeValueB.equals(VehicleHmiConstants.EXPECTED_STRADA_TRAVEL_TIME_RESET_VALUE)) {
            travelTimeValueB = VehicleHmiConstants.TRAVEL_TIME_RESET_2_VALUE;
        } else if (travelTimeValueB.equals(VehicleHmiConstants.EXPECTED_TRAVEL_TIME_EMPTY_VALUE)) {
            travelTimeValueB = VehicleHmiConstants.DASH;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getTripBDetails: Unknown Travel Time Value");
        }

        ArrayList<TripItem> detailList = new ArrayList<>();


        if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST4
                && tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST5) {
            tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind
                    .AVG_FUEL_CONSUMPTION_B_VALUE, avgFuelConsumptionValueB,
                    (int) Float.parseFloat(fuelConsumptionUnit));
            detailList.add(tripDetailItem);
        }


        if (!vechicleLineConfiguration.equals(String.valueOf(TripServiceInterfaceConstants
                .VehicleLineConfiguration.RENEGADE))
                && (tripAvailability != TripServiceInterfaceConstants.TripAvailability.VALUE_LIST4
                && tripAvailability != TripServiceInterfaceConstants.TripAvailability.VALUE_LIST5)) {
            tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE,
                    avgAvgSpeedValueB, (int) Float.parseFloat(avgAvgSpeedUnitB));
            detailList.add(tripDetailItem);
        }

        tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE,
                distanceValueB, (int) Float.parseFloat(distanceUnitB));
        detailList.add(tripDetailItem);

        tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_VALUE,
                travelTimeValueB, TripServiceInterfaceConstants.Unit.INVALID);
        detailList.add(tripDetailItem);
        TraceLog.log(Log.WARN, "[Trip] VehicleTripDetailContainerModel getTripB",
                "TripId ." + (getActiveTripId()));
        if (getActiveTripId() == TripId.TRIP_B_ID) {
            setActiveTripList(detailList);
        }
        exitLog();
        return detailList;
    }

    /**
     * @brief Method to get Fuel  detail list
     * @return ArrayList<TripDetailItem> : Fuel detail list </TripDetailItem>.
     */
    private ArrayList<TripItem> getFuelDetails() {
        entryLog();
        ArrayList<TripItem> detailList = new ArrayList<>();
        TripItem tripDetailItem;

        final String rangeValue = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.RANGE_FUEL_VALUE);
        final String rangeUnit = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.DISTANCE_UNIT);
        final String currentEconomyValue = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.CURRENT_ECONOMY_FUEL_VALUE);
        final String currentEconomyUnit = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.FUEL_CONSUMPTION_UNIT);
        final String averagetEconomyValue = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.AVERAGE_ECONOMY_FUEL_VALUE);
        final String averageEconomyUnit = mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.FUEL_CONSUMPTION_UNIT);

        tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind
                .RANGE_FUEL_VALUE, rangeValue, (int) Float.parseFloat(rangeUnit));
        detailList.add(tripDetailItem);

        tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE,
                currentEconomyValue, (int) Float.parseFloat(currentEconomyUnit));
        detailList.add(tripDetailItem);

        tripDetailItem = new TripItem(TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE,
                averagetEconomyValue, (int) Float.parseFloat(averageEconomyUnit));
        detailList.add(tripDetailItem);

        TraceLog.log(Log.WARN, "[Trip]VehicleTripDetailContainerModel getFuelTrip",
                "TripId ." + (getActiveTripId()));
        if (getActiveTripId() == TripId.FUEL_ID) {
            setActiveTripList(detailList);
        }
        exitLog();
        return detailList;
    }


    /**
     * @brief Method to set active trip details list.
     * @param detailList : Trip Detail List.
     */
    private void setActiveTripList(ArrayList<TripItem> detailList) {
        entryLog();
        sActiveTripList = (ArrayList<TripItem>) detailList.clone();
        exitLog();
    }

    /**
     * @brief This Class provides implementation details of VehicleTripDetailsModelHandler class.
     */
    private static class VehicleTripDetailsModelHandler extends Handler {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * Weak reference object
         */
        private WeakReference<IVehicleTripDetailContainerModelNotify> mPresenterInstance;

        /**
         * @param presenter : Object of IVehicleTripDetailContainerModelNotify interface
         * @brief Parameterized constructor for Trip Details Model handler
         */
        public VehicleTripDetailsModelHandler(IVehicleTripDetailContainerModelNotify presenter) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            mPresenterInstance = new WeakReference<IVehicleTripDetailContainerModelNotify>(presenter);
        }

        /**
         * @param msg : Message from handler
         * @brief Message handler method
         */
        @Override
        public void handleMessage(Message msg) {

            Bundle bundle = msg.getData();
            int propertyType = bundle.getInt("NotifyPropertyType");
            int data = bundle.getInt("NotifyValue");
            int activeTripId = bundle.getInt("activeTripID");
            int changedTripId = bundle.getInt("ChangedTripID");
            int externalInputKeyId = bundle.getInt("externalInputKeyValue");

            IVehicleTripDetailContainerModelNotify presenterInstance = mPresenterInstance.get();
            if (presenterInstance != null) {
                if (propertyType == externalInputKeyId) {
                    presenterInstance.onExternalInputKeyObserved(data);
                } else if (propertyType == changedTripId && activeTripId == data) {
                    presenterInstance.onTripPropertyChanged(sActiveTripList);
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_INVALID_PROPERTY_TYPE);
                }
                TraceLog.log("propertyType", String.valueOf(propertyType));
                TraceLog.log("changedTripId", String.valueOf(changedTripId));
                TraceLog.log("activeTripId", String.valueOf(activeTripId));
                TraceLog.log("data", String.valueOf(data));
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL_OBJECT,
                        "presenterInstance is null");
            }
        }
    }
}