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

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.IVehicleTirePressurePresetModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleTirePressurePresetsModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.ITirePressurePresetsView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.List;

public class VehicleTirePressurePresetsPresenter implements IVehicleTirePressurePresetsPresenter,
        IVehicleTirePressurePresetModelNotify {

    /**
     * Instance of ITirePressureFillAlertView interface.
     */
    private ITirePressurePresetsView mTirePressurePresetsView;

    /**
     * Instance of VehicleTirePressureAlertModel interface.
     */
    private VehicleTirePressurePresetsModel mVehicleTirePressurePresetsModel;

    /**
     * Instance of Util class
     */
    private Util mUtil = new Util();

    /**
     * @param tirePressurePresetsView instance of ITirePressurePresetsView
     * @brief Constructor method
     */
    public VehicleTirePressurePresetsPresenter(ITirePressurePresetsView tirePressurePresetsView) {
        TraceLog.entryLog();
        mTirePressurePresetsView = tirePressurePresetsView;
        mVehicleTirePressurePresetsModel = new VehicleTirePressurePresetsModel();
        addPresetsPresenter();
        TraceLog.exitLog();
    }
    /**
     * @brief Method to add presets.
     */

    private void addPresetsPresenter() {
        mVehicleTirePressurePresetsModel.addPresetsPresenter(this, this);
    }

    /**
     * @brief Method to load front/rear axle pressures.
     */
    @Override
    public void loadTirePressurePresetList() {
        mVehicleTirePressurePresetsModel.loadTirePressureValues();
        List<PlacardTirePressure> placardTirePressures = mVehicleTirePressurePresetsModel.getSavedPlacardTirePressure();
        if (placardTirePressures == null || placardTirePressures.isEmpty()
                || mVehicleTirePressurePresetsModel.isPresetListEmpty()) {
            mTirePressurePresetsView.loadEmptyPresetsView();
        } else {
            mTirePressurePresetsView.showPresetsView();
            PlacardTirePressure presetPressure = placardTirePressures.get(VsmServiceInterfaceConstants
                    .PresetIndex.PRESET_1);
            int tirePressureUnit = mVehicleTirePressurePresetsModel.getCurrentTirePressureUnit();
            TraceLog.log(Log.INFO, "TirePressurePresetPresenter:", "Tire Pressure Unit: " + tirePressureUnit);
            if (presetPressure.getFrontAxle() != VsmServiceInterfaceConstants.INVALID_VALUE
                    || presetPressure.getRearAxle() != VsmServiceInterfaceConstants.INVALID_VALUE) {
                mTirePressurePresetsView.updatePresetPressures(VsmServiceInterfaceConstants.PresetIndex
                                .PRESET_1, mVehicleTirePressurePresetsModel
                                .convertTirePressurePsiToUnit(presetPressure.getFrontAxle(), tirePressureUnit),
                        mVehicleTirePressurePresetsModel.convertTirePressurePsiToUnit(presetPressure.getRearAxle(),
                                tirePressureUnit));
            } else {
                mTirePressurePresetsView.loadEmptyPresetItemView(VsmServiceInterfaceConstants.PresetIndex
                        .PRESET_1);
            }

            PlacardTirePressure presetPressure2 = placardTirePressures.get(VsmServiceInterfaceConstants
                    .PresetIndex.PRESET_2);
            if (placardTirePressures.size() == VehicleHmiConstants.MAX_PRESET_COUNT
                    && (presetPressure2.getFrontAxle() != VsmServiceInterfaceConstants.INVALID_VALUE
                    || presetPressure2.getRearAxle() != VsmServiceInterfaceConstants.INVALID_VALUE)) {
                mTirePressurePresetsView.updatePresetPressures(VsmServiceInterfaceConstants.PresetIndex
                                .PRESET_2, mVehicleTirePressurePresetsModel
                                .convertTirePressurePsiToUnit(presetPressure2.getFrontAxle(), tirePressureUnit),
                        mVehicleTirePressurePresetsModel.convertTirePressurePsiToUnit(presetPressure2.getRearAxle(),
                                tirePressureUnit));
            } else {
                mTirePressurePresetsView.loadEmptyPresetItemView(VsmServiceInterfaceConstants.PresetIndex
                        .PRESET_2);
            }
        }
    }

    /**
     * @brief Method to load rear tire image.
     */
    @Override
    public void loadRearTireImage() {
        TraceLog.entryLog();
        mVehicleTirePressurePresetsModel.loadRearTireImage();
        int drwStatus = mVehicleTirePressurePresetsModel.getDrwStatus();
        mTirePressurePresetsView.updateDualRearWheelStatus(drwStatus);
        TraceLog.exitLog();
    }

    /**
     * @param presetPressure Tire Pressure value
     * @return Converted tire pressure values
     * @brief Method to convert PlacardTirePressure with converted pressure values
     */
    private int getConvertedPressureInUnits(int presetPressure) {

        int tirePressureUnit = mVehicleTirePressurePresetsModel.getCurrentTirePressureUnit();
        float pressureVal = mUtil.getConvertedTirePressure(presetPressure, tirePressureUnit);
        return (int) (Math.round(pressureVal));
    }

    /**
     * @brief Method to register observers.
     */
    @Override
    public void startObserver() {
        mVehicleTirePressurePresetsModel.startObserving();
    }

    /**
     * @brief Method to unregister observers.
     */
    @Override
    public void stopObserver() {
        mVehicleTirePressurePresetsModel.stopObserving();
    }


    /**
     * @param presetIndex Preset mIndex
     * @brief Method to be invoked on apply button click.
     */
    @Override
    public void onApplySelected(int presetIndex) {
        mVehicleTirePressurePresetsModel.applyTirePressureValues(presetIndex);
    }

    /**
     * @param presetIndex Preset mIndex
     * @brief Method to be invoked on delete button click.
     */
    @Override
    public void onDeleteSelected(int presetIndex) {
        mVehicleTirePressurePresetsModel.deleteTirePressureValues(presetIndex);
    }


    @Override
    public void updateDeletedPresetView(int index) {
        if (mVehicleTirePressurePresetsModel.isPresetListItemEmpty(index)) {
            mTirePressurePresetsView.loadEmptyPresetsView();
        } else {
            mTirePressurePresetsView.loadEmptyPresetItemView(index);
        }
    }

    /**
     * @param tirePressureUnit current unit of tire pressure
     * @brief Method to reload tire Pressure values on Units change
     */
    @Override
    public void updateValuesWithUnit(int tirePressureUnit) {
        loadTirePressurePresetList();
    }

    /**
     * @param dualRearWheelStatus DualRearWheel status
     * @brief Method to update Vehicle graphic according to DualRearWheel status.
     */
    @Override
    public void updateDualRearWheelStatus(int dualRearWheelStatus) {
        mTirePressurePresetsView.updateDualRearWheelStatus(dualRearWheelStatus);
    }

    /**
     * @brief Method to handle back button.
     */
    @Override
    public void onBackKeyPress() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "BackKey ", "VehicleTirePressurePresetsPresenter onBackKeyPress");
        if (mTirePressurePresetsView != null) {
            mTirePressurePresetsView.onBackKeyPress();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onBackKeyPress null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param externalInputKeyValue : reference to ExternalInputKeyValue.
     * @brief Method to notify External Input Key pressed.
     */
    @Override
    public void onExternalInputKeyObserved(int externalInputKeyValue) {
        TraceLog.entryLog();
    }

    /**
     * @brief Method to update the other screen support.
     */
    @Override
    public boolean isWlScreen() {
        int screenId = mVehicleTirePressurePresetsModel.getScreenSize();
        boolean isWl;
        isWl = screenId == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR;
        return isWl;
    }

    /**
     * @param context : Reference to the Context.
     * @brief Method to unbind the Service
     */
    @Override
    public void unBindService(Context context) {
        if (mVehicleTirePressurePresetsModel != null) {
            mVehicleTirePressurePresetsModel.unBindService(context);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mVehicleTirePressurePresetsModel null");
        }
    }

    /**
     * @brief : This method is used to notify the dd change.
     */
    @Override
    public void updateDdChangeForStfa() {
        TraceLog.entryLog();
        if (null != mTirePressurePresetsView) {
            mTirePressurePresetsView.updateDdChangeForStfa();
        } else {
            TraceLog.log(Log.INFO,
                    "VehicleTirePressurePresetsPresenter:", "mTirePressurePresetsView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is for close dd popup.
     */
    @Override
    public void closeDdPopupForStfa() {
        if (null != mTirePressurePresetsView) {
            mTirePressurePresetsView.actionOnDdPopupclose();
        }
    }

    /**
     * @brief : This method is used to show dd popup for STFA.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    @Override
    public void showDdPopupForStfa(int kind, int value) {
        if (null != mVehicleTirePressurePresetsModel) {
            mVehicleTirePressurePresetsModel.showDdPopupForStfa(kind, value);
        }
    }

    /**
     * @brief : This method is used to close dd popup.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    @Override
    public void dismissDdPopupForStfa(int kind, int value) {
        if (null != mVehicleTirePressurePresetsModel) {
            mVehicleTirePressurePresetsModel.dismissDdPopupForStfa(kind, value);
        }
    }

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    @Override
    public int getStatus(int propertyId) {
        TraceLog.entryLog();
        int value = mVehicleTirePressurePresetsModel.getStatus(propertyId);
        TraceLog.exitLog();
        return value;
    }
}
