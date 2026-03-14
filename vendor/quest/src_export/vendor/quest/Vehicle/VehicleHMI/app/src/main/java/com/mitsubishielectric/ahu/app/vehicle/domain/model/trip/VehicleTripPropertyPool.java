/**
 * @file       VehicleTripPropertyPool.java
 * @brief      VehicleTripPropertyPool class keep all the vehicle properties and broadcast the
 *             changes to all observer classes
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TripId;

import java.util.ArrayList;

/**
 * @brief VehicleTripPropertyPool class keep all the vehicle properties and broadcast the changes
 *        to all observer classes
 */
public class VehicleTripPropertyPool {

    /**
     * Instance of VehicleTripPropertyPool Class.
     */
    private static VehicleTripPropertyPool sInstance;

    /**
     * Instance of TripView VehicleTripProperty.
     */
    private VehicleTripProperty mTripView;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Trip ID VehicleTripProperty.
     */
    private VehicleTripProperty mTripId;

    /**
     * Instance of VehicleTripProperty holding the changed Trip Id property.
     */
    private VehicleTripProperty mChangedTripId;

    /**
     * Instance to hold the trip detail list
     */
    private ArrayList<TripItem> mTripDetailList;

    /**
     * Vehicle property denoting ExternalInputKey.
     */
    private VehicleTripProperty mExternalInputKey;

    /**
     * Vehicle property denoting ExternalInputKey.
     */
    private VehicleTripProperty mScreenSize;


    /**
     * @brief Constructor of VehicleTripPropertyPool
     */
    private VehicleTripPropertyPool() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mTripView = new VehicleTripProperty(VehicleHmiConstants.TripPropertyId.VEHICLE_TRIP_VIEW);
        mTripId = new VehicleTripProperty(VehicleHmiConstants.TripPropertyId.VEHICLE_TRIP_ID);
        mChangedTripId = new VehicleTripProperty(VehicleHmiConstants.TripPropertyId
                .VEHICLE_CHANGED_TRIP_ID);
        mExternalInputKey = new VehicleTripProperty(VehicleHmiConstants.SettingsPropertyId
                .EXTERNAL_INPUT_KEY);
        mScreenSize = new VehicleTripProperty(VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

        mTripView.setData(VehicleHmiConstants.TripViewId.TRIP_LIST_VIEW);
        mTripId.setData(TripId.CURRENT_TRIP_ID);
        mChangedTripId.setData(TripId.CURRENT_TRIP_ID);

        mTripDetailList = new ArrayList<>();
        exitLog();
    }

    /**
     * @brief Method to get instance of VehicleTripPropertyPool Class.
     * @return VehicleTripPropertyPool : Instance of VehicleTripPropertyPool.
     */
    public static VehicleTripPropertyPool getInstance() {
        entryLog();
        VehicleTripPropertyPool localInstance = sInstance;
        if (localInstance == null) {
            synchronized (VehicleTripPropertyPool.class) {
                localInstance = sInstance;
                if (localInstance == null) {
                    sInstance = localInstance = new VehicleTripPropertyPool();
                }
            }
        }
        exitLog();
        return localInstance;
    }

    /**
     * @brief Method to get the vehicle observable property object.
     * @param propertyType : vehicle property type.
     * @return VehicleTripProperty object.
     */
    public VehicleTripProperty getObservable(int propertyType) {
        return getVehicleProperty(propertyType);
    }

    /**
     * @brief Method will be accessed by getObservable() methods.
     * @param propertyType : vehicle property type.
     * @return VehicleTripProperty object.
     */
    private VehicleTripProperty getVehicleProperty(int propertyType) {
        entryLog();
        VehicleTripProperty property = null;
        switch (propertyType) {

            case VehicleHmiConstants.TripPropertyId.VEHICLE_TRIP_VIEW:
                property = mTripView;
                break;

            case VehicleHmiConstants.TripPropertyId.VEHICLE_TRIP_ID:
                property = mTripId;
                break;

            case VehicleHmiConstants.TripPropertyId.VEHICLE_CHANGED_TRIP_ID:
                property = mChangedTripId;
                break;
            case VehicleHmiConstants.TripPropertyId.EXTERNAL_INPUT_KEY:
                property = mExternalInputKey;
                break;

            case VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE:
                property = mScreenSize;
                break;

            default:
                mLoggerInstance.warn(VehicleHmiLogId
                        .VEHICLE_HMI_INVALID_OBSERVER_PROPERTY_TYPE, propertyType);
                break;
        }
        exitLog();
        return property;
    }

    /**
     * @brief   Method to get trip detail list.
     * @return  ArrayList - TripItem : Trip detail list.
     */
    public ArrayList<TripItem> getTripDetailList() {
        mLoggerInstance.info(VehicleHmiLogId
                .VEHICLE_HMI_GETTRIPDETAILLIST_RETURNING_TRIP_DETAIL_LIST);
        ArrayList<TripItem> tripDetailList = mTripDetailList;
        return tripDetailList;
    }

    /**
     * @brief   Method to set trip detail list.
     * @param tripDetailList : Trip detail list.
     */
    public void setTripDetailList(ArrayList<TripItem> tripDetailList) {
        entryLog();
        mTripDetailList = (ArrayList<TripItem>) tripDetailList.clone();
        exitLog();
    }


    /**
     * @brief Method to set trip detail list.
     * @param kind : Kind constant.
     * @param value : Kind value.
     */
    public void setTripDetailList(int kind, String value) {
        entryLog();

        for (int i = 0; i < mTripDetailList.size(); i++) {
            if (mTripDetailList.get(i).getTripDetailId() == kind) {
                TripItem tripIem = mTripDetailList.get(i);
                tripIem.setPropertyValue(value);
                mTripDetailList.set(i, tripIem);
            }
        }

        exitLog();
    }

    /**
     * @brief Method to set the unit in trip detail list
     * @param kind : Kind constant.
     * @param value : Kind value.
     */
    public void setTripDetailUnit(int kind, String value) {
        entryLog();
        for (int i = 0; i < mTripDetailList.size(); i++) {
            if (kind == getUnitKind(mTripDetailList.get(i).getTripDetailId())) {
                TripItem tripIem = mTripDetailList.get(i);
                tripIem.setPropertyUnitId(Integer.parseInt(value));
                mTripDetailList.set(i, tripIem);
            }
        }
        exitLog();
    }

    /**
     * @brief This method returns the unit id for the appropriate trip detail Id.
     * @param tripDetailId : Trip Detail Id.
     * @return int : Unit kind id.
     */
    private int getUnitKind(int tripDetailId) {
        entryLog();
        int unitKindId = VehicleHmiConstants.INVALID_INT_VALUE;
        if (tripDetailId == TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE
                || tripDetailId == TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE
                || tripDetailId == TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B
                || tripDetailId == TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE
                || tripDetailId == TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE) {
            unitKindId = TripServiceInterfaceConstants.Kind.FUEL_CONSUMPTION_UNIT;
        } else if (tripDetailId == TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE
                || tripDetailId == TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE
                || tripDetailId == TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE
                || tripDetailId == TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_A_B
                || tripDetailId == TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE
                || tripDetailId == TripServiceInterfaceConstants.Kind.TOTAL_DISTANCE_FUEL) {
            unitKindId = TripServiceInterfaceConstants.Kind.DISTANCE_UNIT;
        } else if (tripDetailId == TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE
                || tripDetailId == TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE) {
            unitKindId = TripServiceInterfaceConstants.Kind.SPEED_UNIT;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getUnitKind: Unknown Trip Detail id");
        }
        exitLog();
        return unitKindId;
    }
}