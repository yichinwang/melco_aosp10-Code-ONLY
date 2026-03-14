/**
 * @file VehicleTirePressurePresetsModel.java
 * @brief VehicleTirePressurePresetsModel This class provides data to TirePressurePresetsFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.DEFAULT_INT_VALUE;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.INVALID_INT_VALUE;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.MAX_PRESET_COUNT;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.PresetIndex.PRESET_1;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.PresetIndex.PRESET_2;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehicleControlsPropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleControlsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.IVehicleTirePressurePresetsPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleTirePressurePresetsModel class provides data to TirePressurePresetsFragment
 */
public class VehicleTirePressurePresetsModel implements IVehicleTirePressurePresetsModel,
        IVehicleControlsPropertyObserver {

    /**
     * Instance of IUtil class.
     */
    private static Util sUtil = new Util();

    /**
     * Instance of VehicleControlsInterfaceManager
     */
    private static VehicleControlsInterfaceManager sVehicleControlsInterfaceManager;

    /**
     * Instance of VehicleControlsPropertyPool.
     */
    private final VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * Instance of VehicleControlsProperty denoting Controls View.
     */
    private VehicleControlsProperty mControlsView;

    /**
     * Instance of VehicleControlsProperty for front Axle Tire Pressure.
     */
    private VehicleControlsProperty mFrontAxleTirePressurePreset1;

    /**
     * Instance of VehicleControlsProperty for rear axle Tire Pressure.
     */
    private VehicleControlsProperty mRearAxleTirePressurePreset1;

    /**
     * Instance of VehicleControlsProperty for front Axle Tire Pressure.
     */
    private VehicleControlsProperty mFrontAxleTirePressurePreset2;

    /**
     * Instance of VehicleControlsProperty for rear axle Tire Pressure.
     */
    private VehicleControlsProperty mRearAxleTirePressurePreset2;

    /**
     * Instance of VehicleControlsProperty for unit of Tire Pressure.
     */
    private VehicleControlsProperty mUnitsPressure;

    /**
     * Instance of VehicleControlsProperty denoting Changed Controls ID.
     */
    private VehicleControlsProperty mChangedControlsId;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleTirePressureModelHandler
     */
    private VehicleTirePressureModelHandler mHandler;

    /**
     * Variable to store saved tire pressure values
     */
    private List<PlacardTirePressure> mSavedPlacardTirePressures = new ArrayList<>();

    /**
     * Instance of PlacardTirePressure to store selected tire pressure values
     */
    private PlacardTirePressure mSelectedPlacardTirePressure = null;

    /**
     * Variable to store current selected mIndex
     */
    private int mSelectedIndex = INVALID_INT_VALUE;

    /**
     * Variable to store current Rear axle pressure value
     */
    private int mRearAxlePressureValue = DEFAULT_INT_VALUE;

    /**
     * Variable to store current Front axle pressure value
     */
    private int mFrontAxlePressureValue = DEFAULT_INT_VALUE;

    /**
     * Variable to hold tire pressure unit
     */
    private int mTirePressureUnit = DEFAULT_INT_VALUE;

    /**
     * Variable to store current Front axle pressure value
     */
    private int mDualRearWheelStatus;

    /**
     * @brief Default constructor
     */
    public VehicleTirePressurePresetsModel() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        sVehicleControlsInterfaceManager =
                VehicleControlsInterfaceManager.getInstance();
        mVehicleControlsPropertyPool = VehicleControlsPropertyPool.getInstance();
        if (mVehicleControlsPropertyPool != null) {
            mFrontAxleTirePressurePreset1 = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1);
            mRearAxleTirePressurePreset1 = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1);
            mFrontAxleTirePressurePreset2 = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2);
            mRearAxleTirePressurePreset2 = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2);
            mUnitsPressure = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
            mControlsView = mVehicleControlsPropertyPool.getObservable(VehicleHmiConstants
                    .SettingsPropertyId.EXTERNAL_INPUT_KEY);
            mChangedControlsId = mVehicleControlsPropertyPool.getObservable(VehicleHmiConstants
                    .VEHICLE_CHANGED_CONTROLS_ID);
        }
        initList();

    }

    private void initList() {
        mSavedPlacardTirePressures.clear();
        mSavedPlacardTirePressures.add(new PlacardTirePressure(VsmServiceInterfaceConstants.INVALID_VALUE,
                VsmServiceInterfaceConstants.INVALID_VALUE));
        mSavedPlacardTirePressures.add(new PlacardTirePressure(VsmServiceInterfaceConstants.INVALID_VALUE,
                VsmServiceInterfaceConstants.INVALID_VALUE));

    }

    /**
     * @param presenterListener        : Instance of IVehicleControlsModelNotify.
     * @param presetsPressurePresenter : Instance of ITirePressurePresetsView.
     * @brief Method to add the instance of IVehicleControlsPresenter.
     */
    public void addPresetsPresenter(IVehicleTirePressurePresetModelNotify presenterListener,
                                    IVehicleTirePressurePresetsPresenter presetsPressurePresenter) {
        mHandler = new VehicleTirePressureModelHandler(presenterListener);
    }


    /**
     * @brief Method to register observer
     */
    public void startObserving() {
        mFrontAxleTirePressurePreset1.registerObserver(this);
        mRearAxleTirePressurePreset1.registerObserver(this);
        mFrontAxleTirePressurePreset2.registerObserver(this);
        mRearAxleTirePressurePreset2.registerObserver(this);
        mUnitsPressure.registerObserver(this);
        mControlsView.registerObserver(this);
        mChangedControlsId.registerObserver(this);
    }

    /**
     * @brief Method to stop observer
     */
    public void stopObserving() {
        mFrontAxleTirePressurePreset1.unRegisterObserver(this);
        mRearAxleTirePressurePreset1.unRegisterObserver(this);
        mFrontAxleTirePressurePreset2.unRegisterObserver(this);
        mRearAxleTirePressurePreset2.unRegisterObserver(this);
        mUnitsPressure.unRegisterObserver(this);
        mControlsView.unRegisterObserver(this);
        mChangedControlsId.unRegisterObserver(this);
    }

    /**
     * @return placardTirePressure : front and rear placard Tire pressure values
     * @brief Method to get Placard Tire Pressure
     */
    @Override
    public List<PlacardTirePressure> getSavedPlacardTirePressure() {
        return sVehicleControlsInterfaceManager.getSavedPlacardTirePressureList();
    }

    /**
     * @param presetIndex preset mIndex
     * @brief Method to set Tire Pressure values of both front and rear axle
     */
    @Override
    public void applyTirePressureValues(int presetIndex) {
        PlacardTirePressure placardTirePressure;
        TraceLog.log(Log.INFO, "VehicleTirePressurePresetModel: ",
                "applyTirePressureValues() :: presetIndex:" + presetIndex);
        if (presetIndex == PRESET_1) {
            placardTirePressure = mSavedPlacardTirePressures.get(PRESET_1);
            sVehicleControlsInterfaceManager.setTirePressureValue(new TirePressureValue(
                    placardTirePressure.getFrontAxle(), placardTirePressure.getRearAxle()), false);
        } else if (presetIndex == PRESET_2) {
            placardTirePressure = mSavedPlacardTirePressures.get(PRESET_2);
            sVehicleControlsInterfaceManager.setTirePressureValue(new TirePressureValue(
                    placardTirePressure.getFrontAxle(), placardTirePressure.getRearAxle()), false);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "applyTirePressureValues: Unknown Preset Index");
        }
    }

    /**
     * @param presetIndex preset mIndex
     * @brief Method to set Tire Pressure values of both front and rear axle
     */
    @Override
    public void deleteTirePressureValues(int presetIndex) {
        sVehicleControlsInterfaceManager.deleteTirePressureValue(presetIndex);
    }

    @Override
    public void updateTirePressureValues() {
        mSavedPlacardTirePressures = sVehicleControlsInterfaceManager.getSavedPlacardTirePressureList();
    }

    /**
     * @brief Interface to update Dual Rear Wheel Status.
     */
    @Override
    public void updateDualRearWheelStatus() {
        entryLog();
        int dualRearWheelStatus = sVehicleControlsInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.PROXI_DUAL_REAR_WHEEL);
        if (dualRearWheelStatus != VsmServiceInterfaceConstants.INVALID_VALUE) {
            notifyControlsPropertyChange(VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL,
                    dualRearWheelStatus);
            mDualRearWheelStatus = dualRearWheelStatus;
        }
        exitLog();
    }

    /**
     * @brief Interface to load both tire pressure value ranges.
     */
    @Override
    public void loadTirePressureValues() {
        updateTirePressureValues();
        if (mRearAxlePressureValue != DEFAULT_INT_VALUE
                && mSavedPlacardTirePressures != null && !mSavedPlacardTirePressures.isEmpty()) {
            mSelectedIndex = 0;
            if (mSavedPlacardTirePressures.get(mSelectedIndex) != null
                    && mSavedPlacardTirePressures.get(mSelectedIndex).getFrontAxle()
                    == VsmServiceInterfaceConstants.INVALID_VALUE
                    && mSavedPlacardTirePressures.get(mSelectedIndex).getRearAxle()
                    == VsmServiceInterfaceConstants.INVALID_VALUE) {
                mSelectedIndex = 1;
            }
            mSelectedPlacardTirePressure = mSavedPlacardTirePressures.get(mSelectedIndex);

            mFrontAxlePressureValue = mSelectedPlacardTirePressure.getFrontAxle();
            mRearAxlePressureValue = mSelectedPlacardTirePressure.getRearAxle();
        }
    }

    /**
     * @brief Interface to load rear tire image.
     */
    @Override
    public void loadRearTireImage() {
        entryLog();
        updateDualRearWheelStatus();
        exitLog();
    }

    /**
     * @return Current DRW Status
     * @brief Interface to get drw status.
     */
    @Override
    public int getDrwStatus() {
        return mDualRearWheelStatus;
    }

    /**
     * @return Current pressure value
     * @brief Interface to get current front axle Pressure value.
     */
    @Override
    public int getFrontAxlePressureValue() {
        return mFrontAxlePressureValue;
    }

    /**
     * @return Current pressure value
     * @brief Interface to get current front axle Pressure value.
     */
    @Override
    public int getRearAxlePressureValue() {
        return mRearAxlePressureValue;
    }

    /**
     * @return Current pressure value
     * @brief Interface to decrement front axle Pressure value.
     */
    @Override
    public float getFrontAxlePressureValueInUnit() {
        if (VsmServiceInterfaceManager.getInstance() != null) {
            mTirePressureUnit = sVehicleControlsInterfaceManager.getStatus(VsmServiceInterfaceConstants
                    .Kind.UNITS_PRESSURE);
        }
        return sUtil.getConvertedTirePressure(mFrontAxlePressureValue, mTirePressureUnit);
    }

    /**
     * @return Current pressure value
     * @brief Interface to decrement front axle Pressure value.
     */
    @Override
    public int getRearAxlePressureValueInUnit() {
        return getRearAxlePressureValue();
    }

    /**
     * @param presetIndex Index of currently selected Preset
     * @return Current pressure value
     * @brief Method to update selected preset
     */
    @Override
    public PlacardTirePressure updateSelectedPreset(int presetIndex) {
        mSelectedIndex = presetIndex;
        mSelectedPlacardTirePressure = mSavedPlacardTirePressures.get(presetIndex);
        mFrontAxlePressureValue = mSelectedPlacardTirePressure.getFrontAxle();
        mRearAxlePressureValue = mSelectedPlacardTirePressure.getRearAxle();
        return mSelectedPlacardTirePressure;
    }

    /**
     * @param propertyType : tire pressure property type
     * @param data         : tire pressure property value
     * @brief Method to notify change in Placard Tire Pressure
     */
    @Override
    public void notifyControlsPropertyChange(int propertyType, int data) {
        entryLog();
        updatePressureList(propertyType, data);
        TraceLog.log(" NotifyPropertyType " + propertyType + " NotifyValue " + data);
        Bundle bundle = new Bundle();
        bundle.putInt("NotifyPropertyType", propertyType);
        bundle.putInt("NotifyValue", data);
        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_HANDLER_NULL_VALUE);
        }

        TraceLog.exitLog();
    }

    @Override
    public boolean isPresetListItemEmpty(int index) {
        boolean isEmpty = false;
        if (mSavedPlacardTirePressures.size() >= MAX_PRESET_COUNT) {
            if (index == PRESET_1) {
                isEmpty =
                        mSavedPlacardTirePressures.get(PRESET_2)
                                == null || (mSavedPlacardTirePressures.get(PRESET_2).getFrontAxle()
                                == VsmServiceInterfaceConstants.INVALID_VALUE
                                && mSavedPlacardTirePressures.get(PRESET_2).getRearAxle()
                                == VsmServiceInterfaceConstants.INVALID_VALUE);
            } else if (index == PRESET_2) {
                isEmpty =
                        mSavedPlacardTirePressures.get(PRESET_1)
                                == null || (mSavedPlacardTirePressures.get(PRESET_1).getFrontAxle()
                                == VsmServiceInterfaceConstants.INVALID_VALUE

                                && mSavedPlacardTirePressures.get(PRESET_1).getRearAxle()
                                == VsmServiceInterfaceConstants.INVALID_VALUE);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "UisPresetListItemEmpty: Unknown Preset Index");
            }
        }
        return isEmpty;
    }

    /**
     * @param type  : tire pressure property type
     * @param value : tire pressure property value
     * @brief Method to notify change in Placard Tire Pressure
     */
    private void updatePressureList(int type, int value) {

        if (type == VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE) {
            mFrontAxlePressureValue = value;
        } else if (type == VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE) {
            mRearAxlePressureValue = value;
        } else if (type == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1) {
            if (mSavedPlacardTirePressures != null && mSavedPlacardTirePressures.get(PRESET_1) != null) {
                mSavedPlacardTirePressures.get(PRESET_1).setFrontAxle(value);
                if (value == VsmServiceInterfaceConstants.INVALID_VALUE) {
                    mSavedPlacardTirePressures.get(PRESET_1).setRearAxle(value);
                }
            }
        } else if (type == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1) {
            if (mSavedPlacardTirePressures != null && mSavedPlacardTirePressures.get(PRESET_1) != null) {
                mSavedPlacardTirePressures.get(PRESET_1).setRearAxle(value);
                if (value == VsmServiceInterfaceConstants.INVALID_VALUE) {
                    mSavedPlacardTirePressures.get(PRESET_1).setFrontAxle(value);
                }
            }
        } else if (type == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2) {
            if (mSavedPlacardTirePressures != null && mSavedPlacardTirePressures.get(PRESET_2) != null) {
                mSavedPlacardTirePressures.get(PRESET_2).setFrontAxle(value);
                if (value == VsmServiceInterfaceConstants.INVALID_VALUE) {
                    mSavedPlacardTirePressures.get(PRESET_2).setRearAxle(value);
                }
            }
        } else if (type == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2) {
            if (mSavedPlacardTirePressures != null && mSavedPlacardTirePressures.get(PRESET_2) != null) {
                mSavedPlacardTirePressures.get(PRESET_2).setRearAxle(value);
                if (value == VsmServiceInterfaceConstants.INVALID_VALUE) {
                    mSavedPlacardTirePressures.get(PRESET_2).setRearAxle(value);
                }
            }
        } else if (type == VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL) {
            if (value == VsmServiceInterfaceConstants.INVALID_VALUE) {
                mDualRearWheelStatus = value;
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "updatePressureList: Unknown Property Type");
        }
    }

    /**
     * @brief Method to check for empty preset lists
     */
    public boolean isPresetListEmpty() {

        boolean isEmpty = true;
        if (mSavedPlacardTirePressures.size() >= MAX_PRESET_COUNT) {
            for (PlacardTirePressure placardTirePressure : mSavedPlacardTirePressures) {
                if (placardTirePressure != null && (placardTirePressure.getFrontAxle()
                        != VsmServiceInterfaceConstants.INVALID_VALUE && placardTirePressure.getRearAxle()
                        != VsmServiceInterfaceConstants.INVALID_VALUE)) {
                    isEmpty = false;
                    break;
                }
            }
        }
        return isEmpty;

    }

    /**
     * @param pressure     pressure value.
     * @param pressureUnit pressure value.
     * @return : converted tire pressure value.
     * @brief Method to convert Tire Pressure from PSI to current unit.
     */
    public String convertTirePressurePsiToUnit(int pressure, int pressureUnit) {
        return sUtil.getPsiConvertedPressure(pressure, pressureUnit);
    }

    /**
     * @return Scree n size.
     * @breif Method to  get the screen size.
     */
    @Override
    public int getScreenSize() {
        return VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
    }

    @Override
    public int getCurrentTirePressureUnit() {
        return sVehicleControlsInterfaceManager.getStatus(
                VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
    }

    /**
     * @brief : This method is used to show dd popup
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    @Override
    public void showDdPopupForStfa(int kind, int value) {
        if (null != sVehicleControlsInterfaceManager) {
            sVehicleControlsInterfaceManager.setStatus(kind, value);
        }
    }

    /**
     * @brief : This method is used to close dd popup
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    @Override
    public void dismissDdPopupForStfa(int kind, int value) {
        if (null != sVehicleControlsInterfaceManager) {
            sVehicleControlsInterfaceManager.setStatus(kind, value);
        }
    }

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    @Override
    public int getStatus(int propertyId) {
        entryLog();
        int value = sVehicleControlsInterfaceManager.getStatus(propertyId);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @param context : instance of Context
     * @brief Method to request unbinding vehicle controls service
     */
    public void unBindService(Context context) {
        if (sVehicleControlsInterfaceManager != null) {
            sVehicleControlsInterfaceManager.unbindService(context);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "unBindService  null");
        }
    }

    /**
     * @brief This Class provides implementation details of VehicleTirePressureModelHandler class.
     */
    private static class VehicleTirePressureModelHandler extends Handler {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * Weak reference object
         */
        private WeakReference<IVehicleTirePressurePresetModelNotify> mPresenterInstance;

        /**
         * @param presenter : Object of IVehicleTirePressurePresetModelNotify interface
         * @brief Parameterized constructor for VehicleTirePressureModelHandler.
         */
        public VehicleTirePressureModelHandler(IVehicleTirePressurePresetModelNotify presenter) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            mPresenterInstance = new WeakReference<>(presenter);
        }

        /**
         * @param msg : Message from handler
         * @brief Message handler method
         */
        @Override
        public void handleMessage(Message msg) {
            entryLog();
            Bundle bundle = msg.getData();
            int propertyType = bundle.getInt("NotifyPropertyType");
            int propertyValue = bundle.getInt("NotifyValue");
            IVehicleTirePressurePresetModelNotify presenterInstance = mPresenterInstance.get();
            if (presenterInstance != null) {
                TraceLog.log("values propertyType " + propertyType + " propertyValue " + propertyValue);
                if ((propertyType == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1
                        || propertyType == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1)
                        && propertyValue == VsmServiceInterfaceConstants.INVALID_VALUE) {
                    presenterInstance.updateDeletedPresetView(PRESET_1);
                } else if ((propertyType == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2
                        || propertyType == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2)
                        && propertyValue == VsmServiceInterfaceConstants.INVALID_VALUE) {
                    presenterInstance.updateDeletedPresetView(PRESET_2);
                } else if (propertyType == VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE) {
                    presenterInstance.updateValuesWithUnit(propertyValue);
                } else if (propertyValue == VehicleHmiConstants.BACK_KEY_PRESS) {
                    presenterInstance.onBackKeyPress();
                } else if (propertyValue == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CONFIRM) {
                    if (propertyType == 1) {
                        presenterInstance.updateDdChangeForStfa();
                    } else {
                        presenterInstance.closeDdPopupForStfa();
                    }
                } else if (propertyValue == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT) {
                    presenterInstance.closeDdPopupForStfa();
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_HANDLE_PROPERTY_ID_NOT_MATCH);
                }
            }
            TraceLog.exitLog();
        }
    }
}
