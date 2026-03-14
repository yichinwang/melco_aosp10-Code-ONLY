/**
 * @file VehicleControlsPropertyPool.java
 * @brief VehicleControlsPropertyPool class keep all the vehicle Controls properties and
 * broadcast the changes to all observer classes
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleControlsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleControlsPropertyPool class keep all the vehicle Controls properties and
   broadcast the changes to all observer classes.
 */
public class VehicleControlsPropertyPool {

    /**
     * Instance of VehiclePropertyPool Class.
     */
    private static VehicleControlsPropertyPool sInstance;

    /**
     * Instance of Controls ID VehicleProperty.
     */
    private VehicleControlsProperty mChangedControlsId;

    /**
     * Instance of EC Mirror VehicleProperty.
     */
    private VehicleControlsProperty mEcMirrorProperty;

    /**
     * Instance of Power Side Step VehicleProperty.
     */
    private VehicleControlsProperty mPowerSideStepProperty;

    /**
     * Instance of Power Side Step Working Condition VehicleProperty.
     */
    private VehicleControlsProperty mPowerSideStepEnableProperty;


    /**
     * Instance of Power Side Step Working Condition VehicleProperty.
     */
    private VehicleControlsProperty mThirdRowHeadRestEnableProperty;
    private VehicleControlsProperty mThirdRowHeadRestProperty;


    /**
     * Instance of Front Axle Tire Pressure VehicleProperty.
     */
    private VehicleControlsProperty mFrontAxlePressureProperty;

    /**
     * Instance of Rear Axle Tire Pressure VehicleProperty.
     */
    private VehicleControlsProperty mRearAxlePressureProperty;

    /**
     * Instance of Front Axle Tire Pressure VehicleProperty.
     */
    private VehicleControlsProperty mPreset1FrontAxlePressureProperty;

    /**
     * Instance of Rear Axle Tire Pressure VehicleProperty.
     */
    private VehicleControlsProperty mPreset1RearAxlePressureProperty;

    /**
     * Instance of Front Axle Tire Pressure VehicleProperty.
     */
    private VehicleControlsProperty mPreset2FrontAxlePressureProperty;

    /**
     * Instance of Rear Axle Tire Pressure VehicleProperty.
     */
    private VehicleControlsProperty mPreset2RearAxlePressureProperty;

    /**
     * Instance of Tire Pressure unit VehicleProperty.
     */
    private VehicleControlsProperty mUnitTirePressure;

    /**
     * Instance of RVC VehicleProperty.
     */
    private VehicleControlsProperty mRvcProperty;

    /**
     * Instance of SVC VehicleProperty.
     */
    private VehicleControlsProperty mSvcProperty;

    /**
     * Instance of FFC VehicleProperty.
     */
    private VehicleControlsProperty mFfcProperty;

    /**
     * Instance of AUX1 VehicleProperty.
     */
    private VehicleControlsProperty mAux1Property;

    /**
     * Instance of AUX2 VehicleProperty.
     */
    private VehicleControlsProperty mAux2Property;

    /**
     * Instance of Cargo camera VehicleProperty.
     */
    private VehicleControlsProperty mVccProperty;

    /**
     * Instance of Trailer camera VehicleProperty.
     */
    private VehicleControlsProperty mTrcProperty;

    /**
     * Instance of Trailer camera VehicleProperty.
     */
    private VehicleControlsProperty mTrlrReverse360;

    /**
     * Instance of Trailer camera VehicleProperty.
     */
    private VehicleControlsProperty mTrlrReverse360Front;

    /**
     * Instance of Trailer camera VehicleProperty.
     */
    private VehicleControlsProperty mTrlrReverse360Rear;

    /**
     * Instance of Trailer camera VehicleProperty.
     */
    private VehicleControlsProperty mTrlrReverse360Left;

    /**
     * Instance of Trailer camera VehicleProperty.
     */
    private VehicleControlsProperty mTrlrReverse360Right;

    /**
     * Instance of Trailer camera VehicleProperty.
     */
    private VehicleControlsProperty mCameraWorkingCondition;

    /**
     * Instance of Dual Rear Wheel Status.
     */
    private VehicleControlsProperty mDrwStatus;

    /**
     * Instance of Bed Lowering VehicleProperty.
     */
    private VehicleControlsProperty mBedLowering;
    /**
     * Vehicle property denoting ExternalInputKey.
     */
    private VehicleControlsProperty mExternalInputKey;

    /**
     * Instance of Top Plus Front VehicleProperty.
     */
    private VehicleControlsProperty mTfcProperty;

    /**
     * Instance of Top Plus Rear VehicleProperty.
     */
    private VehicleControlsProperty mTprcProperty;

    /**
     * Instance of Front Cross Path VehicleProperty.
     */
    private VehicleControlsProperty mFcpcProperty;

    /**
     * Instance of Rear Cross Path VehicleProperty.
     */
    private VehicleControlsProperty mRcpcProperty;

    /**
     * Instance of Left Mirror View VehicleProperty.
     */
    private VehicleControlsProperty mLmvProperty;

    /**
     * Instance of Right Mirror View VehicleProperty.
     */
    private VehicleControlsProperty mRmvProperty;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Controls list.
     */
    private ArrayList<ControlListItem> mControlListItems = new ArrayList<>();

    /**
     * Instance of Shortcut Controls list.
     */
    private ArrayList<ShortcutControlListItem> mShortcutControlListItems = new ArrayList<>();

    /**
     * @brief Constructor of VehiclePropertyPool.
     */
    private VehicleControlsPropertyPool() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

        mChangedControlsId = new VehicleControlsProperty(VehicleHmiConstants.VEHICLE_CHANGED_CONTROLS_ID);
        mEcMirrorProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.EC_MIRROR_STATUS);
        mThirdRowHeadRestProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST);
        mThirdRowHeadRestEnableProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION);
        mPowerSideStepProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
        mBedLowering = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE);
        mPowerSideStepEnableProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);
        mFrontAxlePressureProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE);
        mRearAxlePressureProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE);
        mPreset1FrontAxlePressureProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.TIRE_PRESSURE_FRONT_AXLE_1);
        mPreset1RearAxlePressureProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.TIRE_PRESSURE_REAR_AXLE_1);
        mPreset2FrontAxlePressureProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.TIRE_PRESSURE_FRONT_AXLE_2);
        mPreset2RearAxlePressureProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.TIRE_PRESSURE_REAR_AXLE_2);
        mUnitTirePressure = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.UNITS_PRESSURE);

        mRvcProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_REAR_VIEW_CAMERA);
        mSvcProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_SURROUND_CAMERA);
        mFfcProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_FWD_FACING_CAMERA);
        mDrwStatus = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.PROXI_DUAL_REAR_WHEEL);
        mAux1Property = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_AUX_CAMERA_1);
        mAux2Property = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_AUX_CAMERA_2);
        mVccProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_CARGO_CAMERA);
        mTrcProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_REVERSE_CAMERA);
        mTrlrReverse360 = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA);
        mTrlrReverse360Front = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW);
        mTrlrReverse360Rear = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW);
        mTrlrReverse360Left = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW);
        mTrlrReverse360Right = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW);
        mCameraWorkingCondition = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.CAMERA_TAB_PRESENCE_CAMERA_WORKING_CONDITION_CHANGE);
        mExternalInputKey = new VehicleControlsProperty(VehicleHmiConstants
            .SettingsPropertyId.EXTERNAL_INPUT_KEY);

        mTfcProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA);
        mTprcProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TOP_PLUS_REAR_CAMERA);
        mFcpcProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA);
        mRcpcProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
            .Kind.VEHICLE_REAR_CROSS_PATH_CAMERA);

        mLmvProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
                .Kind.LEFT_MIRROR_VIEW);
        mRmvProperty = new VehicleControlsProperty(VsmServiceInterfaceConstants
                .Kind.RIGHT_MIRROR_VIEW);

        mChangedControlsId.setData(VehicleHmiConstants.VEHICLE_CHANGED_CONTROLS_ID);
        mEcMirrorProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mPowerSideStepProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mBedLowering.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mPowerSideStepEnableProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mThirdRowHeadRestEnableProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mThirdRowHeadRestProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mFrontAxlePressureProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mRearAxlePressureProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mPreset1FrontAxlePressureProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mPreset1RearAxlePressureProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mPreset2FrontAxlePressureProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mPreset2RearAxlePressureProperty.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mUnitTirePressure.setData(VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
        mRvcProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mSvcProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mFfcProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mDrwStatus.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mAux1Property.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mAux2Property.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mVccProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mTrcProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mTrlrReverse360.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mTrlrReverse360Right.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mTrlrReverse360Rear.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mTrlrReverse360Left.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mTrlrReverse360Front.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mCameraWorkingCondition.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mTfcProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mTprcProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mFcpcProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mRcpcProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);

        mLmvProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);
        mRmvProperty.setData(VehicleHmiConstants.DEFAULT_SETTING_VALUE);

        TraceLog.exitLog();
    }

    /**
     * @return VehiclePropertyPool.
     * @brief Method to get instance of VehiclePropertyPool Class.
     */
    public static VehicleControlsPropertyPool getInstance() {
        TraceLog.entryLog();
        VehicleControlsPropertyPool localInstance = sInstance;
        if (localInstance == null) {
            synchronized (VehicleControlsPropertyPool.class) {
                localInstance = sInstance;
                if (localInstance == null) {
                    sInstance = localInstance = new VehicleControlsPropertyPool();
                }
            }
        }
        TraceLog.exitLog();
        return localInstance;
    }

    /**
     * @param propertyType : vehicle property type.
     * @return VehicleProperty object.
     * @brief Method to get the vehicle observable property object.
     */
    public VehicleControlsProperty getObservable(int propertyType) {
        return getVehicleProperty(propertyType);
    }

    /**
     * @param propertyType : vehicle property type.
     * @return VehicleProperty object.
     * @brief Method will be accessed by getObservable() methods.
     */
    private VehicleControlsProperty getVehicleProperty(int propertyType) {
        TraceLog.entryLog();
        VehicleControlsProperty property = null;
        switch (propertyType) {
            case VehicleHmiConstants.VEHICLE_CHANGED_CONTROLS_ID:
                property = mChangedControlsId;
                break;
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:
                property = mEcMirrorProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP:
                property = mPowerSideStepProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE:
                property = mBedLowering;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION:
                property = mPowerSideStepEnableProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST:
                property = mThirdRowHeadRestProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION:
                property = mThirdRowHeadRestEnableProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE:
                property = mFrontAxlePressureProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE:
                property = mRearAxlePressureProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1:
                property = mPreset1FrontAxlePressureProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1:
                property = mPreset1RearAxlePressureProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2:
                property = mPreset2FrontAxlePressureProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2:
                property = mPreset2RearAxlePressureProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
                property = mUnitTirePressure;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                property = mRvcProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                property = mSvcProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                property = mFfcProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST:
                property = mThirdRowHeadRestEnableProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                property = mAux1Property;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                property = mAux2Property;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                property = mVccProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                property = mTrcProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.PROXI_DUAL_REAR_WHEEL:
                property = mDrwStatus;
                break;
            case VehicleHmiConstants
                .SettingsPropertyId.EXTERNAL_INPUT_KEY:
                property = mExternalInputKey;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                property = mTrlrReverse360;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                property = mTrlrReverse360Left;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                property = mTrlrReverse360Rear;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                property = mTrlrReverse360Right;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                property = mTrlrReverse360Front;
                break;

            case VsmServiceInterfaceConstants.Kind.CAMERA_TAB_PRESENCE_CAMERA_WORKING_CONDITION_CHANGE:
                property = mCameraWorkingCondition;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                property = mTfcProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                property = mTprcProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                property = mFcpcProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                property = mRcpcProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                property = mLmvProperty;
                break;
            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                property = mRmvProperty;
                break;

            default:
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_OBSERVER_NOT_SUPPORTED_PROPERTY_TYPE, propertyType);

                break;
        }
        TraceLog.exitLog();
        return property;
    }

    /**
     * @param controlsList : Array list of ControlListItem
     * @brief To set the vehicle controls list.
     */
    public void setVehicleControlsList(List<ControlListItem> controlsList) {
        if (controlsList == null) {
            TraceLog.log("ControlListItems is null");
        } else if (controlsList.isEmpty()) {
            TraceLog.log("ControlListItems is empty");
        } else {
            mControlListItems.clear();
            mControlListItems.addAll(controlsList);
        }
    }

    /**
     * @brief Method to get control list from property pool
     * @return Returns Control list
     */
    public List<ControlListItem> getVehicleControlList() {
        return mControlListItems;
    }

    /**
     * @param shortcutControlsList : Array list of ShortcutControlListItem
     * @brief To set the vehicle shortcut controls list.
     */
    public void setVehicleShortcutControlsList(List<ShortcutControlListItem> shortcutControlsList) {
        if (shortcutControlsList == null) {
            TraceLog.log("ShortcutControlListItems is null");
        } else {
            mShortcutControlListItems.clear();
            mShortcutControlListItems.addAll(shortcutControlsList);
        }
    }

    /**
     * @param propertyType : Property type
     * @param status       : property status
     * @brief Method to update the vehicle controls list.
     */
    public void updatePropertyList(int propertyType, int status) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_PROPERTY_TYPE_STATUS, new Integer[]{propertyType, status});
        for (int i = VehicleControlServiceInterfaceConstants.INITIAL_VALUE;
             i < mControlListItems.size(); i++) {

            if (null != mControlListItems.get(i) && mControlListItems.get(i).getControlId() == propertyType) {
                if (propertyType == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP) {
                    if (status == VsmServiceInterfaceConstants.PowerSideStepStatus.RESERVED_ZERO
                        || status == VsmServiceInterfaceConstants.PowerSideStepStatus.RESERVED_SIX
                        || status == VsmServiceInterfaceConstants.PowerSideStepStatus.SNA) {
                        updatePowerSideStepEnableStatus(i, status);
                    } else {
                        updatePowerSideStepItem(i, status);
                    }
                } else if (propertyType == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
                    updateThirdRowHeadRestEnableStatus(i, status);
                } else {
                    mControlListItems.get(i).setStatus(status);
                }
            }
        }
    }

    /**
     * @param propertyType : Property type
     * @param status       : property status
     * @brief Method to update the vehicle controls list.
     */
    public void updateThirdRowHeadRestSelectionState(int propertyType, int status) {
        TraceLog.log("updateThirdRowHeadRestSelectionState " + propertyType);
        for (int i = VehicleControlServiceInterfaceConstants.INITIAL_VALUE;
             i < mControlListItems.size(); i++) {
            if (mControlListItems.get(i).getControlId() == propertyType) {
                if (propertyType == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
                    updateThirdRowHeadSelectionStatus(i, status);
                } else {
                    mControlListItems.get(i).setStatus(status);
                }
            }
        }
    }

    /**
     * @param position : item position
     * @param status   : property status
     * @brief Method to update the vehicle controls list.
     */
    public void updatePowerSideStepItem(int position, int status) {
        TraceLog.entryLog();

        if (null != mControlListItems.get(position)) {
            if (status != mControlListItems.get(position).getCurrentValue()) {
                if (status == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                    || status == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                    mControlListItems.get(position).setDrawableId(UiResourceConstant.IC_CONTROL_DEPLOY_STEP);
                    mControlListItems.get(position).setTitleKey(UiResourceConstant.CONTROL_DEPLOY_STEP);
                } else {
                    mControlListItems.get(position).setDrawableId(UiResourceConstant.IC_CONTROL_RETRACT_STEP);
                    mControlListItems.get(position).setTitleKey(UiResourceConstant.CONTROL_RETRACT_STEP);
                }
                mControlListItems.get(position).setStatus(VehicleHmiConstants.ControlStatus.NOT_SELECTED);
                mControlListItems.get(position).setCurrentValue(status);
            }
            if (status == VehicleHmiConstants.EIGHT_INDEX) {
                mControlListItems.get(position).setStatus(VehicleHmiConstants.ControlStatus.DISABLED);
                String currentTitle = mControlListItems.get(position).getTitleKey();
                if (currentTitle.equals(UiResourceConstant.CONTROL_DEPLOY_STEP)) {
                    mControlListItems.get(position).setDrawableId(UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED);
                } else {
                    mControlListItems.get(position).setDrawableId(UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED);
                }
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @param position : item position
     * @param status   : property status
     * @brief Method to update the vehicle controls list.
     */
    public void updatePowerSideStepEnableStatus(int position, int status) {
        TraceLog.entryLog();

        if (null != mControlListItems.get(position)) {
            String currentTitle = mControlListItems.get(position).getTitleKey();
            int currentState = mControlListItems.get(position).getStatus();
            if (currentState == VehicleHmiConstants.ControlStatus.NOT_SELECTED
                || currentState == VehicleHmiConstants.ControlStatus.SELECTED) {
                if (currentTitle.equals(UiResourceConstant.CONTROL_DEPLOY_STEP)) {
                    mControlListItems.get(position).setDrawableId(UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED);
                    mControlListItems.get(position).setTitleKey(UiResourceConstant.CONTROL_DEPLOY_STEP);
                } else {
                    mControlListItems.get(position).setDrawableId(UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED);
                    mControlListItems.get(position).setTitleKey(UiResourceConstant.CONTROL_RETRACT_STEP);
                }
                mControlListItems.get(position).setStatus(VehicleHmiConstants.ControlStatus.DISABLED);
                mControlListItems.get(position).setCurrentValue(VehicleHmiConstants.ZERO_VALUE);
            }
        }

        TraceLog.exitLog();
    }


    /**
     * @param position : item position
     * @param status   : property status
     * @brief Method to update the vehicle controls list.
     */
    public void updateThirdRowHeadRestEnableStatus(int position, int status) {
        TraceLog.log("updateThirdRowHeadRestEnableStatus " + status + " Position " + position);
        boolean workingCondition = false;

        if (null != mControlListItems.get(position)) {
            mControlListItems.get(position).setTitleKey(UiResourceConstant.CONTROL_HEADREST_THIRD);
            if (status == VsmServiceInterfaceConstants.FIRST_INDEX) {
                workingCondition = true;
                mControlListItems.get(position).setDrawableId(UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD);
            } else {
                workingCondition = false;
                mControlListItems.get(position).setDrawableId(UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_DISABLED);
            }
            mControlListItems.get(position).setEnabled(workingCondition);
            mControlListItems.get(position).setStatus(mControlListItems.get(position).getStatus());
            mControlListItems.get(position).setCurrentValue(mControlListItems.get(position).getCurrentValue());
        }

    }

    /**
     * @param position : item position
     * @param status   : property status
     * @brief Method to update the vehicle controls list.
     */
    public void updateThirdRowHeadSelectionStatus(int position, int status) {
        TraceLog.log("updateThirdRowHeadSelectionStatus " + status + " Position " + position);
        mControlListItems.get(position).setStatus(status);
        mControlListItems.get(position).setCurrentValue(status);

    }
}