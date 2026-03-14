/**
 * @file       VehicleTripListModel.java
 * @brief      VehicleTripListModel class provides data to VehicleTripListFragment.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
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
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.TripId;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * @brief VehicleTripListModel class provides data to VehicleTripListFragment.
 */
public class VehicleTripListModel  implements IVehicleTripListModel, IVehiclePropertyObserver {

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripPropertyPool mVehicleTripPropertyPool;

    /**
     * Instance of VehicleTripProperty denoting Trip View.
     */
    private VehicleTripProperty mTripView;

    /**
     * Instance of VehicleTripServiceInterfaceManager.
     */
    private VehicleTripServiceInterfaceManager mTripServiceInterfaceManager =
        VehicleTripServiceInterfaceManager.getInstance();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    private VehicleTripProperty mTripId;

    /**
     * Instance of VehicleSettingsProperty
     */
    private VehicleTripProperty mExternalInputKey;

    /**
     * Handler instance for climate front model.
     */
    private VehicleTripListModelHandler mHandler;

    /**
     * @brief Constructor of VehicleTripListModel class.
     */
    public  VehicleTripListModel() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleTripPropertyPool = VehicleTripPropertyPool.getInstance();
        //Get all observable properties for Vehicle front
        if (mVehicleTripPropertyPool != null) {
            mTripView = mVehicleTripPropertyPool.getObservable(TripPropertyId.VEHICLE_TRIP_VIEW);
            mTripId = mVehicleTripPropertyPool.getObservable(TripPropertyId.VEHICLE_TRIP_ID);

            mExternalInputKey = mVehicleTripPropertyPool.getObservable(
                    TripPropertyId.EXTERNAL_INPUT_KEY);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_LIST_PROPERTY_NOT_INITIALIZED);
        }
        exitLog();
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mExternalInputKey.registerObserver(this);
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : object of IVehicleTripContainerModelNotify.
     */
    public void addPresenterListener(IVehicleTripListModelNotify presenterListener) {
        entryLog();
        mHandler = new VehicleTripListModel.VehicleTripListModelHandler(presenterListener);
        exitLog();
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        mExternalInputKey.unRegisterObserver(this);
    }


    /**
     * @brief Method to update trip details.
     * @param index : Trip item mIndex.
     */
    @Override
    public void updateTripDetails(int index) {
        entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "INDEX " + index);

        int tripAvailability = mTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                .Kind.TRIP_AVAILABILITY);

        TraceLog.log(Log.WARN, "[Trip] VehicleTripListModel updateTripDetails",
                "tripAvailability: " + tripAvailability);

        if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST1) {
            mTripId.setData(TripId.TRIP_A_ID);
            mTripView.setData(TripViewId.TRIP_DETAIL_VIEW);

        } else if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST2) {
            mTripId.setData(TripId.TRIP_A_ID);
            mTripView.setData(TripViewId.TRIP_DETAIL_VIEW);

        } else if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST3) {
            mTripId.setData(index);
            mTripView.setData(TripViewId.TRIP_DETAIL_VIEW);

        } else if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST4) {
            mTripId.setData(TripId.TRIP_A_ID);
            mTripView.setData(TripViewId.TRIP_DETAIL_VIEW);

        }  else if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST5) {
            mTripId.setData(index);
            mTripView.setData(TripViewId.TRIP_DETAIL_VIEW);

        } else if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST6) {
            if (index == 0) {
                mTripId.setData(TripId.FUEL_ID);
            } else {
                mTripId.setData(index);
            }

            mTripView.setData(TripViewId.TRIP_DETAIL_VIEW);

        } else {
            TraceLog.log(Log.WARN, "[Trip] VehicleTripListModel updateTripDetails",
                    "Not a valid trip list");
        }
        exitLog();
    }

    /**
     * @brief Method to get trip item list.
     * @return ArrayList - Integer : Trip Id list.
     */
    @Override
    public ArrayList<Integer> getTripList() {

        ArrayList<Integer> tripList = new ArrayList<>();

        int tripAvailability = mTripServiceInterfaceManager.getIntStatus(TripServiceInterfaceConstants
                .Kind.TRIP_AVAILABILITY);

        TraceLog.log(Log.INFO, "[Trip] VehicleTripListModel getTripDetails",
                "tripAvailability: " + tripAvailability);

        if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST1
                || tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST2
                || tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST4
                || tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST6) {
            tripList.add(TripId.TRIP_A_ID);

        } else if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST3
                || tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST5
                || tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST7) {
            tripList.add(TripId.CURRENT_TRIP_ID);
            tripList.add(TripId.TRIP_A_ID);
            tripList.add(TripId.TRIP_B_ID);
        } else if (tripAvailability == TripServiceInterfaceConstants.TripAvailability.VALUE_LIST6) {
            tripList.add(TripId.FUEL_ID);
            tripList.add(TripId.TRIP_A_ID);
            tripList.add(TripId.TRIP_B_ID);
        } else {
            TraceLog.log(Log.WARN, "[Trip] VehicleTripListModel getTripDetails",
                    "Not a valid trip list");
        }

        return tripList;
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
        bundle.putInt("externalInputKeyValue", mExternalInputKey.getPropertyType());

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
     * @brief This Class provides implementation details of VehicleTripDetailsModelHandler class.
     */
    private static class VehicleTripListModelHandler extends Handler {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * Weak reference object
         */
        private WeakReference<IVehicleTripListModelNotify> mPresenterInstance;

        /**
         * @param presenter : Object of IVehicleTripDetailModelNotify interface
         * @brief Parameterized constructor for Trip Details Model handler
         */
        public VehicleTripListModelHandler(IVehicleTripListModelNotify presenter) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            mPresenterInstance = new WeakReference<IVehicleTripListModelNotify>(presenter);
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
            int externalInputKeyId = bundle.getInt("externalInputKeyValue");

            IVehicleTripListModelNotify presenterInstance = mPresenterInstance.get();
            if (presenterInstance != null) {
                if (propertyType == externalInputKeyId) {
                    presenterInstance.onExternalInputKeyObserved(data);
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_INVALID_PROPERTY_TYPE);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL_OBJECT,
                        "presenterInstance is null");
            }
        }
    }
}