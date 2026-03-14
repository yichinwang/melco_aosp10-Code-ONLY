/**
 * @file       VehicleTripContainerModel.java
 * @brief      VehicleTripContainerModel class provides data to replace the view accordingly between
 *             VehicleTripListFragment and VehicleTripDetailFragment.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehiclePropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.TripPropertyId;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.TripViewId;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief VehicleTripContainerModel class provides data to replace the view accordingly between
 *        VehicleTripListFragment and VehicleTripDetailFragment.
 */
public class VehicleTripContainerModel implements IVehiclePropertyObserver,
    IVehicleTripContainerModel {

    /**
     * Instance of Vehicle Trip Container Model notify interface.
     */
    private IVehicleTripContainerModelNotify mVehicleTripContainerPresenter = null;

    /**
     * Instance of Vehicle property pool.
     */
    private VehicleTripPropertyPool mVehicleTripPropertyPool;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Vehicle property denoting Trip view.
     */
    private VehicleTripProperty mTripView;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    private VehicleTripProperty mTripId;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    /**
     * @brief Constructor of VehicleTripContainerModel class.
     */
    public  VehicleTripContainerModel() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleTripPropertyPool = VehicleTripPropertyPool.getInstance();

        //Get all observable properties for Vehicle Trip View
        if (mVehicleTripPropertyPool != null) {
            mScreenSize = mVehicleTripPropertyPool.getObservable(
                    VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
            mTripView = mVehicleTripPropertyPool.getObservable(TripPropertyId.VEHICLE_TRIP_VIEW);
            mTripId = mVehicleTripPropertyPool.getObservable(TripPropertyId.VEHICLE_TRIP_ID);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_NULL_PROPERTYPOOL);
        }

        exitLog();
    }

    /**
     * Method to notify property change.
     * @param propertyType : Vehicle property type.
     * @param data : Vehicle property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        entryLog();
        TraceLog.log("VTCM:ScreenSize : " + mScreenSize.getData());
        if (propertyType == mTripView.getPropertyType() && (data == TripViewId.TRIP_LIST_VIEW
                || data == TripViewId.TRIP_DETAIL_VIEW)) {
            switch (mScreenSize.getData()) {
                case CommonControlConstants.ScreenSize.SEVEN_INCH:
                    mVehicleTripContainerPresenter.onViewChanged(data);
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:
                    mVehicleTripContainerPresenter.updateView(data);
                    break;
                default:
                    break;
            }

        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_TRIP_INVALID_PROPERTY_DETAILS);
        }
        exitLog();
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : Object of IVehicleTripContainerModelNotify.
     */
    public void addPresenterListener(IVehicleTripContainerModelNotify presenterListener) {
        entryLog();

        mVehicleTripContainerPresenter = presenterListener;

        exitLog();
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mTripView.registerObserver(this);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        mTripView.unRegisterObserver(this);
    }

    /**
     * @brief Method to get active trip view id.
     * @return int : Trip ID.
     */
    @Override
    public int getActiveTripView() {
        entryLog();
        exitLog();
        return mTripView.getData();
    }

    /**
     * @brief Method to reset the property.
     */
    @Override
    public void resetToMain() {
        mTripView.setData(TripViewId.TRIP_LIST_VIEW);
    }

    /**
     * @brief Method to update trip details.
     * @param tripId : Trip item id.
     */
    @Override
    public void updateTripShortcutDetails(int tripId) {
        entryLog();
        if (tripId == VsmServiceInterfaceConstants.TripId.TRIP_A_ID
                || tripId == VsmServiceInterfaceConstants.TripId.TRIP_B_ID) {
            mTripView.setData(TripViewId.TRIP_DETAIL_VIEW);
            mTripId.setData(tripId);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_SHORTCUT_INVALID_TRIP_ID);
        }
        exitLog();
    }
}
