/**
 * @brief VehicleTirePressureFillAlertPresenter class act as a interface between
 * Vehicle controls view and model.
 * @file VehicleTirePressureFillAlertPresenter.java
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.IVehicleTirePressureAlertModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleTirePressureAlertModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.ITirePressureFillAlertView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.ITirePressureFillAlertWlView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class VehicleTirePressureFillAlertPresenter implements IVehicleTirePressureAlertPresenter,
        IVehicleTirePressureAlertModelNotify {

    /**
     * Instance of ITirePressureFillAlertView interface.
     */
    private ITirePressureFillAlertView mTirePressureMonitorView;

    /**
     * Instance of ITirePressureFillAlertWlView interface.
     */
    private ITirePressureFillAlertWlView mTirePressureMonitorWlView;

    /**
     * Instance of VehicleTirePressureAlertModel interface.
     */
    private VehicleTirePressureAlertModel mVehicleTirePressureAlertModel;

    /**
     * @param tirePressureMonitorView instance of ITirePressureFillAlertView
     * @brief Constructor method
     */
    public VehicleTirePressureFillAlertPresenter(ITirePressureFillAlertView tirePressureMonitorView) {
        TraceLog.entryLog();
        mTirePressureMonitorView = tirePressureMonitorView;
        mVehicleTirePressureAlertModel = new VehicleTirePressureAlertModel();
        addTireAlertPresenter();
        TraceLog.exitLog();
    }

    /**
     * @param tirePressureMonitorView instance of ITirePressureFillAlertWlView
     * @brief Constructor method
     */
    public VehicleTirePressureFillAlertPresenter(ITirePressureFillAlertWlView tirePressureMonitorView) {
        TraceLog.entryLog();
        mTirePressureMonitorWlView = tirePressureMonitorView;
        mVehicleTirePressureAlertModel = new VehicleTirePressureAlertModel();
        addTireAlertPresenter();
        TraceLog.exitLog();
    }
    /**
     * @brief Method to add tire alert.
     */

    private void addTireAlertPresenter() {
        mVehicleTirePressureAlertModel.addTireAlertPresenter(this, this);
    }

    /**
     * @param context : Reference to the Context.
     * @brief Method to initialize the Presenter
     */
    @Override
    public void initialize(Context context) {
        mVehicleTirePressureAlertModel.initializeService(context);
    }

    /**
     * @brief Method to load front/rear axle pressures.
     */
    @Override
    public void loadTirePressureValues() {
        mVehicleTirePressureAlertModel.loadTirePressureValues();
        String frontAxlePressure = mVehicleTirePressureAlertModel.getFrontAxlePressureValueInUnit();
        TraceLog.log(Log.INFO, "VehicleTirePressureFillAlertPresenter: ",
                "Front axile pressure: " + frontAxlePressure);
        mTirePressureMonitorView.updateFrontAxlePressure(frontAxlePressure);

        String rearAxlePressure = mVehicleTirePressureAlertModel.getRearAxlePressureValueInUnit();
        mTirePressureMonitorView.updateRearAxlePressure(rearAxlePressure);
    }

    /**
     * @brief Method to load front/rear axle pressures for Wl.
     */
    @Override
    public void loadTirePressureValuesForWl() {
        mVehicleTirePressureAlertModel.loadTirePressureValues();
        setPlacardTirePressure();
        mTirePressureMonitorWlView.initAxleButtons();
    }

    /**
     * @brief Method to load rear tire image for Wl.
     */
    @Override
    public void loadRearTireImageForWl() {
        TraceLog.entryLog();
        if (null != mVehicleTirePressureAlertModel) {
            mVehicleTirePressureAlertModel.loadRearTireImageForWl();
            int drwStatus = mVehicleTirePressureAlertModel.getDrwStatus();
            if (null != mTirePressureMonitorWlView) {
                mTirePressureMonitorWlView.updateDualRearWheelStatus(drwStatus);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mTirePressureMonitorWlView is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register observers.
     */
    @Override
    public void startObserver() {
        mVehicleTirePressureAlertModel.startObserving();
    }

    /**
     * @brief Method to unregister observers.
     */
    @Override
    public void stopObserver() {
        mVehicleTirePressureAlertModel.stopObserving();
    }


    @Override
    public void onApplyAndSaveSelected() {
        boolean maxReached = mVehicleTirePressureAlertModel.setTirePressureValues();
        if (maxReached) {
            if (mTirePressureMonitorWlView != null) {
                mTirePressureMonitorWlView.loadMaximumPresetsReachedView();
            } else if (mTirePressureMonitorView != null) {
                mTirePressureMonitorView.loadMaximumPresetsReachedView();
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "onApplyAndSaveSelected: Unknown Monitor Variant");
            }
        }
    }

    /**
     * @brief Interface to increment rear axle Pressure value.
     */
    @Override
    public void onRearPressureIncremented() {
        String pressureValue = mVehicleTirePressureAlertModel.incrementRearPressure();
        mTirePressureMonitorView.updateRearAxlePressure(pressureValue);
    }

    /**
     * @brief Interface to decrement rear axle Pressure value.
     */
    @Override
    public void onRearPressureDecremented() {
        String pressureValue = mVehicleTirePressureAlertModel.decrementRearPressure();
        mTirePressureMonitorView.updateRearAxlePressure(pressureValue);
    }

    /**
     * @brief Interface to increment front axle Pressure value.
     */
    @Override
    public void onFrontPressureIncremented() {
        String pressureValue = mVehicleTirePressureAlertModel.incrementFrontPressure();
        mTirePressureMonitorView.updateFrontAxlePressure(pressureValue);
    }

    /**
     * @brief Interface to decrement front axle Pressure value.
     */
    @Override
    public void onFrontPressureDecremented() {
        String pressureValue = mVehicleTirePressureAlertModel.decrementFrontPressure();
        mTirePressureMonitorView.updateFrontAxlePressure(pressureValue);
    }

    /**
     * @param frontAxlePress front axle tire pressure
     * @brief Method to update front axle Tire Pressures.
     */
    @Override
    public void updateFrontTirePressureValues(int frontAxlePress) {

        float frontAxlePressureFloat = mVehicleTirePressureAlertModel
                .getPressureValueInUnit(frontAxlePress);
        mVehicleTirePressureAlertModel.setFrontAxlePressureFloat(frontAxlePressureFloat);
        String frontAxlePressure = mVehicleTirePressureAlertModel.getUnitConvertedPressure(frontAxlePressureFloat);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                " frontAxlePress : " + frontAxlePress + " frontAxlePressureFloat : "
                        + frontAxlePressureFloat + " frontAxlePressure : " + frontAxlePressure);
        if (mTirePressureMonitorWlView != null) {
            mTirePressureMonitorWlView.updateFrontPressureViewForWl(frontAxlePressure);
            mTirePressureMonitorWlView.initAxleButtons();
        } else if (mTirePressureMonitorView != null) {
            mTirePressureMonitorView.updateFrontAxlePressure(frontAxlePressure);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "updateFrontTirePressureValues: Unknown Monitor Variant");
        }
    }

    /**
     * @param rearAxlePress front axle tire pressure
     * @brief Method to update rear axle Tire Pressures.
     */
    @Override
    public void updateRearTirePressureValues(int rearAxlePress) {
        float rearAxlePressureFloat = mVehicleTirePressureAlertModel
                .getPressureValueInUnit(rearAxlePress);
        mVehicleTirePressureAlertModel.setRearAxlePressureFloat(rearAxlePressureFloat);
        String rearAxlePressure = mVehicleTirePressureAlertModel.getUnitConvertedPressure(rearAxlePressureFloat);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                " rearAxlePress : " + rearAxlePress + " rearAxlePressureFloat : "
                        + rearAxlePressureFloat + " rearAxlePressure : " + rearAxlePressure);
        if (mTirePressureMonitorWlView != null) {
            mTirePressureMonitorWlView.updateRearPressureViewForWl(rearAxlePressure);
            mTirePressureMonitorWlView.initAxleButtons();
        } else if (mTirePressureMonitorView != null) {
            mTirePressureMonitorView.updateRearAxlePressure(rearAxlePressure);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "updateRearTirePressureValues: Unknown Monitor Variant");
        }
    }

    /**
     * @param tirePressureUnit current tire pressure unit
     * @brief Method to update Tire Pressure values with respect to unit.
     */
    @Override
    public void updateValuesWithUnit(int tirePressureUnit) {
        if (mTirePressureMonitorWlView != null) {
            mVehicleTirePressureAlertModel.setPressureUnit(tirePressureUnit);
            loadTirePressureValuesForWl();
        } else if (mTirePressureMonitorView != null) {
            loadTirePressureValues();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "updateValuesWithUnit: Unknown Monitor Variant");
        }
    }

    /**
     * @param dualRearWheelStatus DualRearWheel status
     * @brief Method to update Vehicle graphic according to DualRearWheel status.
     */
    @Override
    public void updateDualRearWheelStatus(int dualRearWheelStatus) {
        TraceLog.log(Log.INFO, "Inside updateDualRearWheelStatus", "before updateDualRearWheelStatus");
        mTirePressureMonitorWlView.updateDualRearWheelStatus(dualRearWheelStatus);
    }

    @Override
    public void onBackKeyPress() {
        TraceLog.log(Log.INFO, "BackKey ", "VehicleTirePressureFillAlertPresenter onBackKeyPress");
        mTirePressureMonitorWlView.onBackKeyPress();
    }

    /**
     * @brief Method to increment rear axle Pressure value for WL.
     */
    @Override
    public void onRearPressureIncrementedForWl() {
        TraceLog.entryLog();
        String pressureValue = mVehicleTirePressureAlertModel.incrementRearPressure();
        mTirePressureMonitorWlView.updateRearAxleVisibility(mVehicleTirePressureAlertModel
                .getRearAxlePlusVisibility(), mVehicleTirePressureAlertModel.getRearAxleMinusVisibility());
        mTirePressureMonitorWlView.updateRearPressureViewForWl(pressureValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to decrement rear axle Pressure value for WL.
     */
    @Override
    public void onRearPressureDecrementedForWl() {
        TraceLog.entryLog();
        String pressureValue = mVehicleTirePressureAlertModel.decrementRearPressure();
        mTirePressureMonitorWlView.updateRearAxleVisibility(mVehicleTirePressureAlertModel
                .getRearAxlePlusVisibility(), mVehicleTirePressureAlertModel.getRearAxleMinusVisibility());
        mTirePressureMonitorWlView.updateRearPressureViewForWl(pressureValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to increment front axle Pressure value for WL.
     */
    @Override
    public void onFrontPressureIncrementedForWl() {
        TraceLog.entryLog();
        String pressureValue = mVehicleTirePressureAlertModel.incrementFrontPressure();
        mTirePressureMonitorWlView.updateFrontAxleVisibility(mVehicleTirePressureAlertModel
                .getFrontAxlePlusVisibility(), mVehicleTirePressureAlertModel.getFrontAxleMinusVisibility());
        mTirePressureMonitorWlView.updateFrontPressureViewForWl(pressureValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to decrement front axle Pressure value for WL.
     */
    @Override
    public void onFrontPressureDecrementedForWl() {
        TraceLog.entryLog();
        String pressureValue = mVehicleTirePressureAlertModel.decrementFrontPressure();
        mTirePressureMonitorWlView.updateFrontAxleVisibility(mVehicleTirePressureAlertModel
                .getFrontAxlePlusVisibility(), mVehicleTirePressureAlertModel.getFrontAxleMinusVisibility());
        mTirePressureMonitorWlView.updateFrontPressureViewForWl(pressureValue);
        TraceLog.exitLog();
    }

    /**
     * @param context : Reference to the Context.
     * @brief Method to unbind the Service
     */
    @Override
    public void unBindService(Context context) {
        mVehicleTirePressureAlertModel.unBindService(context);
    }

    /**
     * @brief Interface to notify presenter the Vsm Service is Connected.
     */
    @Override
    public void onControlServiceConnected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "VehicleTirePressureFillAlertPresenter:",
                "onControlServiceConnected() invoked");
        loadRearTireImageForWl();
        if (mTirePressureMonitorWlView != null) {
            mTirePressureMonitorWlView.onServiceConnected();
        } else {
            TraceLog.log(Log.INFO, "VehicleTirePressureFillAlertPresenter:",
                    "else :: mTirePressureMonitorWlView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to notify the dd change.
     */
    @Override
    public void updateDdChangeForStfa() {
        TraceLog.entryLog();
        if (null != mTirePressureMonitorWlView) {
            mTirePressureMonitorWlView.updateDdChangeForStfa();
        } else {
            TraceLog.log(Log.INFO,
                    "VehicleTirePressureFillAlertPresenter:", "mTirePressureMonitorWlView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is for close dd popup.
     */
    @Override
    public void closeDdPopupForStfa() {
        if (null != mTirePressureMonitorWlView) {
            mTirePressureMonitorWlView.actionOnDdPopupclose();
        }
    }

    /**
     * @brief : This method is used to show dd popup for STFA.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    @Override
    public void showDdPopupForStfa(int kind, int value) {
        if (null != mVehicleTirePressureAlertModel) {
            mVehicleTirePressureAlertModel.showDdPopupForStfa(kind, value);
        }
    }

    /**
     * @brief : This method is used to close dd popup.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    @Override
    public void dismissDdPopupForStfa(int kind, int value) {
        if (null != mVehicleTirePressureAlertModel) {
            mVehicleTirePressureAlertModel.dismissDdPopupForStfa(kind, value);
        }
    }

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    @Override
    public int getStatus(int propertyId) {
        TraceLog.entryLog();
        int value = mVehicleTirePressureAlertModel.getStatus(propertyId);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method to set placard Tire pressure
     */
    public void setPlacardTirePressure() {
        TraceLog.entryLog();
        mVehicleTirePressureAlertModel.setPlacardTirePressure();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to auto increment rear axle Pressure value for WL.
     */
    public void onRearPressureAutoIncrementedForWl() {
        TraceLog.entryLog();
        String pressureValue = mVehicleTirePressureAlertModel.autoIncrementRearPressure();
        mTirePressureMonitorWlView.updateRearAxleVisibility(mVehicleTirePressureAlertModel
                .getRearAxlePlusVisibility(), mVehicleTirePressureAlertModel.getRearAxleMinusVisibility());
        mTirePressureMonitorWlView.updateRearPressureViewForWl(pressureValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to auto decrement rear axle Pressure value for WL.
     */
    public void onRearPressureAutoDecrementedForWl() {
        TraceLog.entryLog();
        String pressureValue = mVehicleTirePressureAlertModel.autoDecrementRearPressure();
        mTirePressureMonitorWlView.updateRearAxleVisibility(mVehicleTirePressureAlertModel
                .getRearAxlePlusVisibility(), mVehicleTirePressureAlertModel.getRearAxleMinusVisibility());
        mTirePressureMonitorWlView.updateRearPressureViewForWl(pressureValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to auto increment front axle Pressure value for WL.
     */
    public void onFrontPressureAutoIncrementedForWl() {
        TraceLog.entryLog();
        String pressureValue = mVehicleTirePressureAlertModel.autoIncrementFrontPressure();
        mTirePressureMonitorWlView.updateFrontAxleVisibility(mVehicleTirePressureAlertModel
                .getFrontAxlePlusVisibility(), mVehicleTirePressureAlertModel.getFrontAxleMinusVisibility());
        mTirePressureMonitorWlView.updateFrontPressureViewForWl(pressureValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to auto decrement front axle Pressure value for WL.
     */
    public void onFrontPressureAutoDecrementedForWl() {
        TraceLog.entryLog();
        String pressureValue = mVehicleTirePressureAlertModel.autoDecrementFrontPressure();
        mTirePressureMonitorWlView.updateFrontAxleVisibility(mVehicleTirePressureAlertModel
                .getFrontAxlePlusVisibility(), mVehicleTirePressureAlertModel.getFrontAxleMinusVisibility());
        mTirePressureMonitorWlView.updateFrontPressureViewForWl(pressureValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set button visibility after resetting VCPU values WL.
     */
    public void setButtonVisibility() {
        mVehicleTirePressureAlertModel.setButtonVisibility();
    }
}
