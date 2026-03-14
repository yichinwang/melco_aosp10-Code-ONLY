/**
 * @file VehicleTirePressureAlertModel.java
 * @brief VehicleTirePressureAlertModel This class provides data to TirePressureMonitorFragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.DEFAULT_INT_VALUE;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.FIRST_INDEX;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.MAX_PRESET_COUNT;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.STFA_FLOAT_FACTOR;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.STFA_TIRE_PRESSURE_INCREMENT;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.VEHICLE_TIRE_PLACARD_PRESSURE_MIN;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.ZERO_INDEX;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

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
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.IVehicleTirePressureAlertPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleTirePressureAlertModel class provides data to TirePressureMonitorFragment
 */
public class VehicleTirePressureAlertModel implements IVehicleTirePressureModel, IVehicleControlsPropertyObserver {

    /**
     * Instance of IUtil class.
     */
    private static Util sUtil = new Util();

    /**
     * Instance of VehicleControlsInterfaceManager
     */
    private VehicleControlsInterfaceManager mVehicleControlsInterfaceManager
            = VehicleControlsInterfaceManager.getInstance();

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
    private VehicleControlsProperty mFrontAxleTirePressure;

    /**
     * Instance of VehicleControlsProperty for rear axle Tire Pressure.
     */
    private VehicleControlsProperty mRearAxleTirePressure;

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
     * Instance of VehicleControlsProperty for Unit of Tire Pressure.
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
     * Instance of VehicleTirePressureAlertModelHandler
     */
    private VehicleTirePressureAlertModelHandler mHandler;

    /**
     * Variable to store current Rear axle pressure value
     */
    private PlacardTirePressure mPlacardTirePressure;

    /**
     * Variable to store saved tire pressure values
     */
    private List<PlacardTirePressure> mSavedPlacardTirePressures = new ArrayList<>();

    /**
     * Variable to store current Rear axle pressure value
     */
    private int mRearAxlePressureValue = DEFAULT_INT_VALUE;

    /**
     * Variable to store current Front axle pressure value
     */
    private int mFrontAxlePressureValue = DEFAULT_INT_VALUE;

    /**
     * Variable to store minimum Rear axle pressure value
     */
    private int mRearAxlePressureMaxValue = DEFAULT_INT_VALUE;

    /**
     * Variable to store minimum Front axle pressure value
     */
    private int mFrontAxlePressureMaxValue = DEFAULT_INT_VALUE;

    /**
     * Variable to store Dual Rear Wheel Status
     */
    private int mDualRearWheelStatus;

    /**
     * Instance of VehicleTirePressureAlertPresenter.
     */
    private IVehicleTirePressureAlertPresenter mVehicleTirePressureAlertPresenter;

    /**
     * Variable to store current Front axle pressure double value
     */
    private double mFrontAxlePressureDouble = VehicleHmiConstants.DEFAULT_PSI_VALUE_STFA;
    /**
     * Variable to store current Rear axle pressure double value
     */
    private double mRearAxlePressureDouble = VehicleHmiConstants.DEFAULT_PSI_VALUE_STFA;

    /**
     * Variable to store pressure unit.
     */
    private int mPressureUnit = DEFAULT_INT_VALUE;

    /**
     * Variable to store FrontAxlePlus Visibility.
     */
    private boolean mFrontAxlePlusVisibility = true;

    /**
     * Variable to store RearAxlePlus Visibility.
     */
    private boolean mRearAxlePlusVisibility = true;

    /**
     * Variable to store FrontAxleMinus Visibility.
     */
    private boolean mFrontAxleMinusVisibility = true;

    /**
     * Variable to store RearAxleMinus Visibility.
     */
    private boolean mRearAxleMinusVisibility = true;


    /**
     * @brief Default constructor
     */
    public VehicleTirePressureAlertModel() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleControlsPropertyPool = VehicleControlsPropertyPool.getInstance();
        addTirePressureAlertModelNotifyListener();
        if (mVehicleControlsPropertyPool != null) {
            mFrontAxleTirePressure = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE);
            mRearAxleTirePressure = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE);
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

    }

    /**
     * @brief Method to notify Listener.
     */

    private void addTirePressureAlertModelNotifyListener() {
        mVehicleControlsInterfaceManager.addTirePressureAlertModelNotifyListener(this);
    }

    /**
     * @param context : Context type
     * @brief Request to bind to the vehicle service
     */

    @Override
    public void initializeService(Context context) {
        if (mVehicleControlsInterfaceManager != null) {
            mVehicleControlsInterfaceManager.bindService(context, VehicleHmiConstants.ControlBindMode.STFA);
        }
    }


    /**
     * @param presenterListener        : Instance of IVehicleTirePressureAlertModelNotify.
     * @param presetsPressurePresenter : Instance of ITirePressurePresetsView.
     * @brief Method to add the instance of IVehicleControlsPresenter.
     */
    public void addTireAlertPresenter(IVehicleTirePressureAlertModelNotify presenterListener,
                                      IVehicleTirePressureAlertPresenter presetsPressurePresenter) {
        mVehicleTirePressureAlertPresenter = presetsPressurePresenter;
        mHandler = new VehicleTirePressureAlertModelHandler(presenterListener);
    }


    /**
     * @brief Method to register observer
     */
    public void startObserving() {
        mFrontAxleTirePressure.registerObserver(this);
        mRearAxleTirePressure.registerObserver(this);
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
        mFrontAxleTirePressure.unRegisterObserver(this);
        mRearAxleTirePressure.unRegisterObserver(this);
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
        return mVehicleControlsInterfaceManager.getSavedPlacardTirePressureList();
    }

    /**
     * @brief Method to set Tire Pressure values of both front and rear axle
     */
    @Override
    public boolean setTirePressureValues() {
        boolean maxReached = false;
        if (isPresetsMaxReached(mSavedPlacardTirePressures)) {
            maxReached = true;
            TraceLog.log(Log.INFO, "VehicleTirePressureAlertModel: ", "setTirePressureValues() maxreached...");
        } else {
            int pressureUnit = mVehicleControlsInterfaceManager.getStatus(
                    VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
            mVehicleControlsInterfaceManager.setTirePressureValue(new TirePressureValue(
                    getPressureInKpa(mFrontAxlePressureDouble, pressureUnit),
                    getPressureInKpa(mRearAxlePressureDouble, pressureUnit)), true);
        }
        return maxReached;
    }

    /**
     * @param savedPlacardTirePressures list of saved presets
     * @return boolean whether max presets reached
     * @brief Method to check whether
     */
    private boolean isPresetsMaxReached(List<PlacardTirePressure> savedPlacardTirePressures) {
        boolean maxReached = false;

        if (savedPlacardTirePressures != null && !savedPlacardTirePressures.isEmpty()) {
            if (savedPlacardTirePressures.size() < MAX_PRESET_COUNT) {
                maxReached = false;
            } else {
                maxReached = (savedPlacardTirePressures.get(ZERO_INDEX) != null
                        && (savedPlacardTirePressures.get(ZERO_INDEX).getFrontAxle() != VsmServiceInterfaceConstants
                        .INVALID_VALUE
                        || savedPlacardTirePressures.get(ZERO_INDEX).getRearAxle() != VsmServiceInterfaceConstants
                        .INVALID_VALUE))
                        && (savedPlacardTirePressures.get(FIRST_INDEX) != null
                        && (savedPlacardTirePressures.get(FIRST_INDEX).getFrontAxle() != VsmServiceInterfaceConstants
                        .INVALID_VALUE
                        || savedPlacardTirePressures.get(FIRST_INDEX).getRearAxle() != VsmServiceInterfaceConstants
                        .INVALID_VALUE));
            }

        }
        return maxReached;
    }

    @Override
    public void updateTirePressureValues() {
        mSavedPlacardTirePressures = mVehicleControlsInterfaceManager.getSavedPlacardTirePressureList();
        mPlacardTirePressure = mVehicleControlsInterfaceManager.getPlacardTirePressure();
        if (mPlacardTirePressure != null) {
            mFrontAxlePressureMaxValue = mPlacardTirePressure.getFrontAxle();
            mRearAxlePressureMaxValue = mPlacardTirePressure.getRearAxle();
            TraceLog.log(Log.INFO, "VehicleTirePressureAlertModel:",
                    "Front axle maximun value: " + mFrontAxlePressureMaxValue);
            notifyControlsPropertyChange(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE,
                    mFrontAxlePressureMaxValue);
            notifyControlsPropertyChange(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE,
                    mRearAxlePressureMaxValue);
        }
    }

    /**
     * @brief Interface to load both rear tire image.
     */
    @Override
    public void updateTirePressureImage() {
        TraceLog.entryLog();
        int dualRearWheelStatus = mVehicleControlsInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.PROXI_DUAL_REAR_WHEEL);
        if (dualRearWheelStatus != VsmServiceInterfaceConstants.INVALID_VALUE) {
            notifyControlsPropertyChange(VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL,
                    dualRearWheelStatus);
            mDualRearWheelStatus = dualRearWheelStatus;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to load both tire pressure value ranges.
     */
    @Override
    public void loadTirePressureValues() {
        updateTirePressureValues();
        if (getPlacardTirePressure() != null) {
            mRearAxlePressureValue = getPlacardTirePressure().getRearAxle();
            mFrontAxlePressureValue = getPlacardTirePressure().getFrontAxle();
        } else {
            mRearAxlePressureValue = getRearAxlePressureValue();
            mFrontAxlePressureValue = getFrontAxlePressureValue();
        }
        TraceLog.log(Log.INFO, "VehicleTirePressureAlertModel:", "Front axle value: " + mFrontAxlePressureValue);
    }

    /**
     * @brief Interface to load rear tire image.
     */
    @Override
    public void loadRearTireImageForWl() {
        entryLog();
        updateTirePressureImage();
        exitLog();
    }

    /**
     * @brief Method to be invoked when Vsm Service is connected.
     */
    @Override
    public void onControlServiceConnected() {
        TraceLog.entryLog();
        if (null != mVehicleTirePressureAlertPresenter) {
            mVehicleTirePressureAlertPresenter.onControlServiceConnected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to increment rear axle Pressure value.
     */
    @Override
    public String incrementRearPressure() {
        TraceLog.entryLog();
        mPlacardTirePressure = mVehicleControlsInterfaceManager.getPlacardTirePressure();
        if (mPlacardTirePressure != null) {
            float maxRearPressure = getPressureValueInUnit(mPlacardTirePressure.getRearAxle());
            float incrementValue = mPressureUnit == sUtil.getBarConstant()
                    ? STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR : STFA_TIRE_PRESSURE_INCREMENT;
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "STFA Rear Increment JJJ mRearAxlePressureFloat : "
                    + mRearAxlePressureDouble + " mPressureUnit : "
                    + mPressureUnit + " maxRearPressure : " + maxRearPressure);
            mRearAxleMinusVisibility = true;
            if (Math.round((mRearAxlePressureDouble + incrementValue) * STFA_FLOAT_FACTOR) / STFA_FLOAT_FACTOR
                    < maxRearPressure) {
                mRearAxlePressureDouble = mRearAxlePressureDouble + incrementValue;
            } else {
                mRearAxlePlusVisibility = false;
                mRearAxlePressureDouble = maxRearPressure;
            }
        }
        TraceLog.exitLog();
        return getUnitConvertedPressure(mRearAxlePressureDouble);
    }

    /**
     * @brief Interface to decrement rear axle Pressure value.
     */
    @Override
    public String decrementRearPressure() {
        TraceLog.entryLog();
        float minRearPressure = sUtil.convertTirePressurePsiToUnit(VEHICLE_TIRE_PLACARD_PRESSURE_MIN, mPressureUnit);
        float decrementValue = mPressureUnit == sUtil.getBarConstant()
                ? STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR : STFA_TIRE_PRESSURE_INCREMENT;
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "STFA Rear Decrement JJJ mRearAxlePressureFloat : "
                + mRearAxlePressureDouble + " mPressureUnit : "
                + mPressureUnit + " minRearPressure : " + minRearPressure);
        mRearAxlePlusVisibility = true;
        if (Math.round((mRearAxlePressureDouble - decrementValue) * STFA_FLOAT_FACTOR) / STFA_FLOAT_FACTOR
                > minRearPressure) {
            mRearAxlePressureDouble = mRearAxlePressureDouble - decrementValue;
        } else {
            mRearAxleMinusVisibility = false;
            mRearAxlePressureDouble = minRearPressure;
        }
        TraceLog.exitLog();
        return getUnitConvertedPressure(mRearAxlePressureDouble);
    }

    /**
     * @brief Interface to increment front axle Pressure value.
     */
    @Override
    public String incrementFrontPressure() {
        TraceLog.entryLog();
        mPlacardTirePressure = mVehicleControlsInterfaceManager.getPlacardTirePressure();
        if (mPlacardTirePressure != null) {
            float maxRearPressure = getPressureValueInUnit(mPlacardTirePressure.getFrontAxle());
            float incrementValue = mPressureUnit == sUtil.getBarConstant()
                    ? STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR : STFA_TIRE_PRESSURE_INCREMENT;
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "STFA Front Increment JJJ mFrontAxlePressureFloat : "
                    + mFrontAxlePressureDouble + " mPressureUnit : "
                    + mPressureUnit + " maxRearPressure : " + maxRearPressure);
            mFrontAxleMinusVisibility = true;
            if (Math.round((mFrontAxlePressureDouble + incrementValue) * STFA_FLOAT_FACTOR) / STFA_FLOAT_FACTOR
                    < maxRearPressure) {
                mFrontAxlePressureDouble = mFrontAxlePressureDouble + incrementValue;
            } else {
                mFrontAxlePlusVisibility = false;
                mFrontAxlePressureDouble = maxRearPressure;
            }
        }
        TraceLog.exitLog();
        return getUnitConvertedPressure(mFrontAxlePressureDouble);
    }

    /**
     * @brief Interface to decrement front axle Pressure value.
     */
    @Override
    public String decrementFrontPressure() {
        TraceLog.entryLog();
        float minRearPressure = sUtil.convertTirePressurePsiToUnit(VEHICLE_TIRE_PLACARD_PRESSURE_MIN, mPressureUnit);
        float decrementValue = mPressureUnit == sUtil.getBarConstant()
                ? STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR : STFA_TIRE_PRESSURE_INCREMENT;
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "STFA Decrement JJJ mFrontAxlePressureFloat : "
                + mFrontAxlePressureDouble + " mPressureUnit : "
                + mPressureUnit + " minRearPressure : " + minRearPressure);
        mFrontAxlePlusVisibility = true;
        if (Math.round((mFrontAxlePressureDouble - decrementValue) * STFA_FLOAT_FACTOR) / STFA_FLOAT_FACTOR
                > minRearPressure) {
            mFrontAxlePressureDouble = mFrontAxlePressureDouble - decrementValue;
        } else {
            mFrontAxleMinusVisibility = false;
            mFrontAxlePressureDouble = minRearPressure;
        }
        TraceLog.exitLog();
        return getUnitConvertedPressure(mFrontAxlePressureDouble);
    }

    /**
     * @brief Interface to get current front axle Pressure value.
     * @return Current pressure value
     */
    @Override
    public int getFrontAxlePressureValue() {
        mFrontAxlePressureValue = mVehicleControlsInterfaceManager.getStatus(
                VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE);
        return mFrontAxlePressureValue;
    }

    /**
     * @brief Interface to get current front axle Pressure value.
     * @return Current pressure value
     */
    @Override
    public int getRearAxlePressureValue() {
        mRearAxlePressureValue = mVehicleControlsInterfaceManager.getStatus(
                VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE);
        return mRearAxlePressureValue;
    }

    /**
     * @return Current pressure value
     * @brief Interface to decrement front axle Pressure value.
     */
    @Override
    public String getFrontAxlePressureValueInUnit() {
        float pressureValue = sUtil.getConvertedTirePressure(mFrontAxlePressureValue,
                mVehicleControlsInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
        mFrontAxlePressureDouble = (float) (Math.round(pressureValue * 10.0) / 10.0);
        return getUnitConvertedPressure(mFrontAxlePressureDouble);
    }

    /**
     * @brief Interface to get drw status.
     * @return Current DRW Status
     */
    @Override
    public int getDrwStatus() {
        return mDualRearWheelStatus;
    }

    /**
     * @return Current pressure value
     * @brief Interface to decrement front axle Pressure value.
     */
    @Override
    public String getRearAxlePressureValueInUnit() {
        float pressureValue = sUtil.getConvertedTirePressure(mRearAxlePressureValue,
                mVehicleControlsInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
        mRearAxlePressureDouble = (float) (Math.round(pressureValue * 10.0) / 10.0);
        return getUnitConvertedPressure(mRearAxlePressureDouble);

    }

    /**
     * @brief Interface to decrement front axle Pressure value.
     * @param pressure pressure value
     * @return converted pressure value
     */
    public float getPressureValueInUnit(int pressure) {
        float pressureValue = sUtil.getConvertedTirePressure(pressure,
                mVehicleControlsInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
        return (float) (Math.round(pressureValue * 10.0) / 10.0);
    }

    /**
     * @brief Interface to get axle Pressure value in unit.
     * @param pressure pressure value
     * @param pressureUnit pressure value
     * @return converted pressure value
     */
    public float getPressureValueInUnit(int pressure, int pressureUnit) {
        float pressureValue = sUtil.getConvertedTirePressure(pressure, pressureUnit);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getPressureValueInUnit pressureValue : "
            + pressureValue + " pressure : " + pressure + " pressureUnit : " + pressureUnit);
        return (float) (Math.round(pressureValue * 10.0) / 10.0);
    }

    /**
     * @return Current pressure value
     * @brief Interface to get Placard Tire Pressure
     */
    @Override
    public PlacardTirePressure getPlacardTirePressure() {
        return mPlacardTirePressure;
    }

    /**
     * @breif Method to  get the screen size.
     * @return Scree n size.
     */
    @Override
    public int getScreenSize() {
        return VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
    }

    /**
     * @brief : This method is used to show dd popup
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    @Override
    public void showDdPopupForStfa(int kind, int value) {
        if (null != mVehicleControlsInterfaceManager) {
            mVehicleControlsInterfaceManager.setStatus(kind, value);
        }
    }

    /**
     * @brief : This method is used to close dd popup
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    @Override
    public void dismissDdPopupForStfa(int kind, int value) {
        if (null != mVehicleControlsInterfaceManager) {
            mVehicleControlsInterfaceManager.setStatus(kind, value);
        }
    }

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    @Override
    public int getStatus(int propertyId) {
        entryLog();
        int value = mVehicleControlsInterfaceManager.getStatus(propertyId);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method to notify change in Placard Tire Pressure
     * @param  propertyType : tire pressure property type
     * @param  data : tire pressure property value
     */
    @Override
    public void notifyControlsPropertyChange(int propertyType, int data) {
        entryLog();
        updatePropertyValues(propertyType, data);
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

    /**
     * @brief Method to notify change in Placard Tire Pressure
     * @param  propertyType : tire pressure property type
     * @param  propertyValue : tire pressure property value
     */
    private void updatePropertyValues(int propertyType, int propertyValue) {
        switch (propertyType) {
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE:
                mFrontAxlePressureValue = propertyValue;
                float frontPressureValue = sUtil.getConvertedTirePressure(mFrontAxlePressureValue,
                        mVehicleControlsInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
                mFrontAxlePressureDouble = (float) (Math.round(frontPressureValue * 10.0) / 10.0);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE:
                mRearAxlePressureValue = propertyValue;
                float rearPressureValue = sUtil.getConvertedTirePressure(mRearAxlePressureValue,
                        mVehicleControlsInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
                mRearAxlePressureDouble = (float) (Math.round(rearPressureValue * 10.0) / 10.0);
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1:
                if (mSavedPlacardTirePressures != null && mSavedPlacardTirePressures.get(0) != null) {
                    mSavedPlacardTirePressures.get(0).setFrontAxle(propertyValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1:
                if (mSavedPlacardTirePressures != null && mSavedPlacardTirePressures.get(0) != null) {
                    mSavedPlacardTirePressures.get(0).setRearAxle(propertyValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2:
                if (mSavedPlacardTirePressures != null && mSavedPlacardTirePressures.get(1) != null) {
                    mSavedPlacardTirePressures.get(1).setFrontAxle(propertyValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2:
                if (mSavedPlacardTirePressures != null && mSavedPlacardTirePressures.get(1) != null) {
                    mSavedPlacardTirePressures.get(1).setRearAxle(propertyValue);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL:
                mDualRearWheelStatus = propertyValue;
                break;
            default:
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_HANDLE_PROPERTY_ID_NOT_MATCH);
        }
    }

    /**
     * @brief Method to request unbinding vehicle controls service
     * @param context : instance of Context
     */
    public void unBindService(Context context) {
        if (mVehicleControlsInterfaceManager != null) {
            mVehicleControlsInterfaceManager.unbindService(context);
        }
    }

    /**
     * @brief Method to set mPlacardTirePressure and mPressureUnit
     */
    public void setPlacardTirePressure() {
        TraceLog.entryLog();
        mPlacardTirePressure = mVehicleControlsInterfaceManager.getPlacardTirePressure();
        mPressureUnit = mVehicleControlsInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_PLACARD_TIRE_PRESSURE_UNIT, mPressureUnit);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set mPressureUnit.
     * @param pressureUnit : instance of pressure unit.
     */
    public void setPressureUnit(int pressureUnit) {
        TraceLog.entryLog();
        mPressureUnit = pressureUnit;
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to auto increment rear axle Pressure value.
     */
    public String autoIncrementRearPressure() {
        TraceLog.entryLog();
        if (mPlacardTirePressure != null) {
            float maxRearPressure = getPressureValueInUnit(mPlacardTirePressure.getRearAxle());
            float incrementValue = mPressureUnit == sUtil.getBarConstant()
                    ? STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR : STFA_TIRE_PRESSURE_INCREMENT;
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "STFA Increment JJJ mRearAxlePressureFloat : "
                    + mRearAxlePressureDouble + " mPressureUnit : "
                    + mPressureUnit + " maxRearPressure : " + maxRearPressure);
            mRearAxleMinusVisibility = true;
            if (Math.round((mRearAxlePressureDouble + incrementValue) * STFA_FLOAT_FACTOR) / STFA_FLOAT_FACTOR
                    < maxRearPressure) {
                mRearAxlePressureDouble = mRearAxlePressureDouble + incrementValue;
            } else {
                mRearAxlePlusVisibility = false;
                mRearAxlePressureDouble = maxRearPressure;
            }
        }
        TraceLog.exitLog();
        return getUnitConvertedPressure(mRearAxlePressureDouble);
    }

    /**
     * @brief Interface to auto decrement rear axle Pressure value.
     */
    public String autoDecrementRearPressure() {
        TraceLog.entryLog();
        float minRearPressure = sUtil.convertTirePressurePsiToUnit(VEHICLE_TIRE_PLACARD_PRESSURE_MIN, mPressureUnit);
        float decrementValue = mPressureUnit == sUtil.getBarConstant()
                ? STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR : STFA_TIRE_PRESSURE_INCREMENT;
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "STFA Decrement JJJ mRearAxlePressureFloat : "
                + mRearAxlePressureDouble + " mPressureUnit : "
                + mPressureUnit + " minRearPressure : " + minRearPressure);
        mRearAxlePlusVisibility = true;
        if (Math.round((mRearAxlePressureDouble - decrementValue) * STFA_FLOAT_FACTOR) / STFA_FLOAT_FACTOR
                > minRearPressure) {
            mRearAxlePressureDouble = mRearAxlePressureDouble - decrementValue;
        } else {
            mRearAxleMinusVisibility = false;
            mRearAxlePressureDouble = minRearPressure;
        }
        TraceLog.exitLog();
        return getUnitConvertedPressure(mRearAxlePressureDouble);
    }

    /**
     * @brief Interface to auto increment front axle Pressure value.
     */
    public String autoIncrementFrontPressure() {
        TraceLog.entryLog();
        if (mPlacardTirePressure != null) {
            float maxRearPressure = getPressureValueInUnit(mPlacardTirePressure.getFrontAxle());
            float incrementValue = mPressureUnit == sUtil.getBarConstant()
                    ? STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR : STFA_TIRE_PRESSURE_INCREMENT;
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "STFA Increment JJJ mFrontAxlePressureFloat : "
                    + mFrontAxlePressureDouble + " mPressureUnit : "
                    + mPressureUnit + " maxRearPressure : " + maxRearPressure);
            mFrontAxleMinusVisibility = true;
            if (Math.round((mFrontAxlePressureDouble + incrementValue) * STFA_FLOAT_FACTOR) / STFA_FLOAT_FACTOR
                    < maxRearPressure) {
                mFrontAxlePressureDouble = mFrontAxlePressureDouble + incrementValue;
            } else {
                mFrontAxlePlusVisibility = false;
                mFrontAxlePressureDouble = maxRearPressure;
            }
        }
        TraceLog.exitLog();
        return getUnitConvertedPressure(mFrontAxlePressureDouble);
    }

    /**
     * @brief Interface to auto decrement front axle Pressure value.
     */
    public String autoDecrementFrontPressure() {
        TraceLog.entryLog();
        float minRearPressure = sUtil.convertTirePressurePsiToUnit(VEHICLE_TIRE_PLACARD_PRESSURE_MIN, mPressureUnit);
        float decrementValue = mPressureUnit == sUtil.getBarConstant()
                ? STFA_TIRE_PRESSURE_INCREMENT_FOR_BAR : STFA_TIRE_PRESSURE_INCREMENT;
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "STFA Decrement JJJ mFrontAxlePressureFloat : "
                + mFrontAxlePressureDouble + " mPressureUnit : "
                + mPressureUnit + " minRearPressure : " + minRearPressure);
        mFrontAxlePlusVisibility = true;
        if (Math.round((mFrontAxlePressureDouble - decrementValue) * STFA_FLOAT_FACTOR) / STFA_FLOAT_FACTOR
                > minRearPressure) {
            mFrontAxlePressureDouble = mFrontAxlePressureDouble - decrementValue;
        } else {
            mFrontAxleMinusVisibility = false;
            mFrontAxlePressureDouble = minRearPressure;
        }
        TraceLog.exitLog();
        return getUnitConvertedPressure(mFrontAxlePressureDouble);
    }

    /**
     * @brief Interface to get bar float / kpA & psi digit pressure.
     */
    public String getUnitConvertedPressure(double pressure) {

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " getUnitConvertedPressure pressure: "
                + pressure);
        return sUtil.getUnitConvertedPressure(pressure, mPressureUnit);
    }

    /**
     * @brief Interface to get axle Pressure value in psi unit.
     * @param pressure pressure value
     * @param pressureUnit pressure value
     * @return converted pressure value to kPA
     */
    public int getPressureInKpa(double pressure, int pressureUnit) {
        double pressureValue = sUtil.getPressureInKpa(pressure, pressureUnit);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getPressureInPsi pressureValue : "
                + pressureValue + " pressure : " + pressure + " pressureUnit : " + pressureUnit);
        if (pressureValue >= VehicleHmiConstants.MAX_KPA_VALUE) {
            pressureValue = VehicleHmiConstants.MAX_KPA_VALUE;
        }
        return (int) (Math.round(pressureValue));
    }

    /**
     * @brief Interface to get FrontAxlePlusVisibility.
     * @return mFrontAxlePlusVisibility instance
     */
    public boolean getFrontAxlePlusVisibility() {
        return mFrontAxlePlusVisibility;
    }

    /**
     * @brief Interface to get RearAxlePlusVisibility.
     * @return mRearAxlePlusVisibility instance
     */
    public boolean getRearAxlePlusVisibility() {
        return mRearAxlePlusVisibility;
    }

    /**
     * @brief Interface to get FrontAxleMinusVisibility.
     * @return mFrontAxleMinusVisibility instance
     */
    public boolean getFrontAxleMinusVisibility() {
        return mFrontAxleMinusVisibility;
    }

    /**
     * @brief Interface to get mRearAxleMinusVisibility.
     * @return mRearAxleMinusVisibility instance
     */
    public boolean getRearAxleMinusVisibility() {
        return mRearAxleMinusVisibility;
    }

    /**
     * @brief Interface to set front axle Pressure float value.
     * @param pressure float pressure value
     */
    public void setFrontAxlePressureFloat(float pressure) {
        mFrontAxlePressureDouble = pressure;
    }

    /**
     * @brief Interface to set rear axle Pressure float value.
     * @param pressure float pressure value
     */
    public void setRearAxlePressureFloat(float pressure) {
        mRearAxlePressureDouble = pressure;
    }

    /**
     * @brief Method to set button visibility after resetting V-CPU values WL.
     */
    public void setButtonVisibility() {
        mFrontAxlePlusVisibility = true;
        mRearAxlePlusVisibility = true;
        mFrontAxleMinusVisibility = true;
        mRearAxleMinusVisibility = true;
    }

    /**
     * @brief This Class provides implementation details of VehicleTirePressureAlertModelHandler class.
     */
    private static class VehicleTirePressureAlertModelHandler extends Handler {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * Weak reference object
         */
        private WeakReference<IVehicleTirePressureAlertModelNotify> mPresenterInstance;

        /**
         * @param presenter : Object of IVehicleControlsModelNotify interface
         * @brief Parameterized constructor for VehicleTirePressureAlertModelHandler.
         */
        public VehicleTirePressureAlertModelHandler(IVehicleTirePressureAlertModelNotify presenter) {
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
            IVehicleTirePressureAlertModelNotify presenterInstance = mPresenterInstance.get();
            TraceLog.log(Log.INFO, "VehicleTirePressureAlertModel:",
                    "values propertyType " + propertyType + " propertyValue " + propertyValue);
            if (presenterInstance != null) {
                if (propertyType == VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE) {
                    presenterInstance.updateFrontTirePressureValues(propertyValue);
                } else if (propertyType == VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE) {
                    presenterInstance.updateRearTirePressureValues(propertyValue);
                } else if (propertyType == VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE) {
                    presenterInstance.updateValuesWithUnit(propertyValue);
                } else if (propertyType == VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL) {
                    presenterInstance.updateDualRearWheelStatus(propertyValue);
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
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL_OBJECT,
                        "presenterInstance is null");
            }
            TraceLog.exitLog();
        }
    }
}

