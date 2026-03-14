/**
 * @file       VehicleTripContainerPresenter.java
 * @brief      VehicleTripContainerPresenter class act as a interface between
 *             VehicleTripContainerFragment and VehicleTripContainerModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.TripViewId;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.IVehicleTripContainerModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripContainerModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip.IVehicleTripContainerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief VehicleTripContainerPresenter class act as a interface between
 *        VehicleTripContainerFragment and VehicleTripContainerModel.
 */
public class VehicleTripContainerPresenter implements IVehicleTripContainerPresenter,
        IVehicleTripContainerModelNotify {

    /**
     * Instance of VehicleTripContainerView interface.
     */
    private IVehicleTripContainerView mVehicleTripContainerView;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleTripContainerModel class.
     */
    private VehicleTripContainerModel mVehicleTripContainerModel;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize;

    private Data mData = Data.getInstance();

    /**
     * Constructor of VehicleTripContainerPresenter
     * @param vehicleTripContainerView : Instance of IVehicleTripContainerView.
     */
    public VehicleTripContainerPresenter(IVehicleTripContainerView vehicleTripContainerView) {
        entryLog();
        mData.setmIsDatilViewId(false);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);
        mVehicleTripContainerView = vehicleTripContainerView;
        mVehicleTripContainerModel = new VehicleTripContainerModel();
        addPresenterListener();

        exitLog();
    }

    /**
     * @brief Method to add presenter listener.
     */
    private void addPresenterListener() {
        entryLog();
        mVehicleTripContainerModel.addPresenterListener(this);
        exitLog();
    }
    /**
     * Method to load trip view
     */

    @Override
    public void loadTripView() {
        entryLog();
        TraceLog.log("VTCP:ScreenSize : " + mScreenSize.getData());
        if (mData.getmLoadTripSettingExtraValu() > VehicleHmiConstants
                .CONSTANT_EXTRA_TRIP_SETTING_DEFAULT) {

            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mData.setmLastUpdatedtabABoolean(mData.getmLoadTripSettingExtraValu());
            } else {
                mData.setmIsDatilViewId(true);
            }

            if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants.ShortcutPageId
                    .TRIP_A_DETAIL_PAGE) {
                updateTripShortcutDetails(VehicleHmiConstants.ShortcutPageId.TRIP_A_DETAIL_PAGE);
                mData.setmLoadTripSettingExtraValu(VehicleHmiConstants
                        .CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
            } else if (mData.getmLoadTripSettingExtraValu() == VehicleHmiConstants.ShortcutPageId
                    .TRIP_B_DETAIL_PAGE) {
                updateTripShortcutDetails(VehicleHmiConstants.ShortcutPageId.TRIP_B_DETAIL_PAGE);
                mData.setmLoadTripSettingExtraValu(VehicleHmiConstants
                        .CONSTANT_EXTRA_TRIP_SETTING_DEFAULT);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "loadTripView: Unknown PageId");
            }
        } else {
            mData.setmIsDatilViewId(false);
        }

        switch (mScreenSize.getData()) {

            case CommonControlConstants.ScreenSize.SEVEN_INCH:

                int activeView = mVehicleTripContainerModel.getActiveTripView();

                if (activeView == TripViewId.TRIP_LIST_VIEW) {
                    mVehicleTripContainerView.updateTripListView();
                } else if (activeView == TripViewId.TRIP_DETAIL_VIEW) {
                    mVehicleTripContainerView.updateTripDetailsView();
                }  else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VIEW_MISMATCH);
                }

                break;
            case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:
                if (!mData.ismIsDatilViewId()) {
                    mVehicleTripContainerView.updateTripListView();
                    mVehicleTripContainerView.updateTripDetailsView();
                } else {
                    mVehicleTripContainerView.updateTripDetailsView();
                }

                break;
            default:
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_MODEL_NOT_FOUND);
                break;
        }

        exitLog();
    }

    /**
     * Method to call when trip view is changed
     * @param id : View ID.
     */
    @Override
    public void onViewChanged(int id) {
        entryLog();

        if (id == TripViewId.TRIP_LIST_VIEW) {
            mVehicleTripContainerView.updateTripListView();
        } else if (id == TripViewId.TRIP_DETAIL_VIEW) {
            mVehicleTripContainerView.updateTripDetailsView();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VIEW_MISMATCH_ON_CHENGED);
        }

        exitLog();
    }

    /**
     * @brief Interface to update view when id is changed'
     * @param id : View ID.
     */
    @Override
    public void updateView(int id) {
        entryLog();
        mVehicleTripContainerView.updateTripDetailsView();
        exitLog();
    }

    /**
     * Method to call to startObserver observing the property change.
     */
    @Override
    public void startObserver() {
        entryLog();

        mVehicleTripContainerModel.startObserving();

        exitLog();
    }

    /**
     * Method to call to stopObserver observing the property change.
     */
    @Override
    public void stopObserver() {
        entryLog();

        mVehicleTripContainerModel.stopObserving();

        exitLog();
    }

    /**
     * Method to reset to main list in property.
     */
    @Override
    public void resetToMain() {
        mVehicleTripContainerModel.resetToMain();
    }

    /**
     * @brief Method to update trip details.
     * @param tripId : Trip item id.
     */
    @Override
    public void updateTripShortcutDetails(int tripId) {
        mVehicleTripContainerModel.updateTripShortcutDetails(tripId);
    }

    /**
     * @brief Method to get active trip screen.
     */
    @Override
    public int getActiveScreen() {
        entryLog();
        int activeScreen = mVehicleTripContainerModel.getActiveTripView();
        exitLog();
        return activeScreen;
    }
}
