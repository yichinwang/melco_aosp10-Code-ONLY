/**
 * @file VehicleControlsModel.java
 * @brief VehicleControlsModel to add space between grid items.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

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
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.IVehicleControlsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlOption;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief VehicleControlsModel class provides data to VehicleControlsFragment.
 */
public class VehicleControlsModel implements IVehicleControlsModel,
        IVehicleControlsPropertyObserver {

    /**
     * Instance of VehicleControlsPropertyPool.
     */
    private final VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * Instance of VehicleControlsPresenter.
     */
    private IVehicleControlsPresenter mVehicleControlsPresenter;

    /**
     * Instance of VehicleControlsProperty denoting Changed Controls ID.
     */
    private VehicleControlsProperty mChangedControlsId;

    /**
     * Instance of VehicleControlsProperty denoting Power Side Step.
     */
    private VehicleControlsProperty mPowerSideStep;

    /**
     * Instance of VehicleControlsProperty denoting Bed Lowering.
     */
    private VehicleControlsProperty mBedLowering;

    /**
     * Instance of VehicleControlsProperty denoting ThirdHeadRow.
     */
    private VehicleControlsProperty mThirdHeadRow;
    /**
     * Instance of VehicleSettingsProperty denoting ExternalInputKey.
     */
    private VehicleControlsProperty mExternalInputKey;

    /**
     * Instance of VehicleControlsProperty denoting ThirdHeadRow
     */
    private VehicleControlsProperty mThirdHeadRowEnable;

    /**
     * Instance of VehicleControlsProperty denoting Power Side Step.
     */
    private VehicleControlsProperty mPowerSideStepEnable;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to hold the instance of Util class
     */
    private Util mUtil;

    /**
     * Instance of VehicleControlsInterfaceManager
     */
    private VehicleControlsInterfaceManager mVehicleControlsInterfaceManager =
            VehicleControlsInterfaceManager.getInstance();

    /**
     * Instance of VehicleControlsModelHandler
     */
    private VehicleControlsModelHandler mHandler;

    /**
     * Instance of VehicleSettingdetailModel
     */
    private VehicleSettingsDetailModel mVehicleModel = new VehicleSettingsDetailModel();


    /**
     * Instance of VehicleSettingsProperty denoting Settings View.
     */
    private VehicleControlsProperty mControlsView;

    /**
     * Variable to store Aux1 availability
     */
    private boolean mAuxAvailable = false;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

    /**
     * Member variable to hold the instance of VsmServiceInterfaceManager.
     */
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager
            = VsmServiceInterfaceManager.getInstance();

    /**
     * Member variable to hold the instance of SystemSettingManager.
     */
    private SystemSettingsInterfaceManager mSystemSettingInterfaceManager
            = SystemSettingsInterfaceManager.getInstance();

    /**
     * Member variable to hold List of VehicleControlOptions.
     */
    private List<VehicleControlOption> mAvailableControls = null;

    /**
     * @brief Constructor class.
     */
    public VehicleControlsModel() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleControlsPropertyPool = VehicleControlsPropertyPool.getInstance();
        addMainModelNotifyListener();
        mUtil = new Util();

        //Get all observable properties for Vehicle front
        if (mVehicleControlsPropertyPool != null) {
            mChangedControlsId = mVehicleControlsPropertyPool.getObservable(VehicleHmiConstants
                    .VEHICLE_CHANGED_CONTROLS_ID);
            mPowerSideStep = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
            mPowerSideStepEnable = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);

            mThirdHeadRow = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST);
            mThirdHeadRowEnable = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION);

            mBedLowering = mVehicleControlsPropertyPool.getObservable(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE);
            mExternalInputKey = mVehicleControlsPropertyPool.getObservable(
                    VehicleHmiConstants
                            .SettingsPropertyId.EXTERNAL_INPUT_KEY);
        }

    }

    /**
     * @brief Method to notify Listener.
     */
    private void addMainModelNotifyListener() {
        mVehicleControlsInterfaceManager.addMainModelNotifyListener(this);
    }

    /**
     * @brief Initialize control
     * @param context - Context
     */
    @Override
    public void initializeControl(Context context) {
        TraceLog.entryLog();
        mVehicleControlsInterfaceManager.bindService(context, VehicleHmiConstants.ControlBindMode.CONTROL);
        TraceLog.exitLog();
    }

    @Override
    public void onExternalInputKeyObserved(int externalInputKeyValue) {

    }


    /**
     * @brief Deinitialize control
     * @param context - Context
     */
    @Override
    public void deInitializeControl(Context context) {
        TraceLog.entryLog();
        mVehicleControlsInterfaceManager.unbindService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the data for setting view
     * @return int : setting view
     */
    public int getActiveViewId() {
        return mControlsView.getData();
    }

    /**
     * @brief Method to fetch the list of Camera main items list from property pool
     * @return Array of ControlListItem objects
     */
    @Override
    public ArrayList<ControlListItem> getCameraControlList(int settingsId) {
        ArrayList<ControlListItem> controlsList = null;
        if (mVehicleControlsInterfaceManager != null) {
            if (settingsId == VsmServiceInterfaceConstants.Kind.CAMERA_MAIN_LIST) {
                controlsList = getCameraMainItems(mVehicleControlsInterfaceManager
                        .getCameraAvailableControls(settingsId));
            } else {
                controlsList = getCameraItems(mVehicleControlsInterfaceManager
                        .getCameraAvailableControls(settingsId));
            }
        }
        return controlsList;
    }

    /**
     * @brief Method to be invoked when Vsm Service is connected.
     */
    @Override
    public void onControlServiceConnected() {
        TraceLog.entryLog();
        mVehicleControlsPresenter.onControlServiceConnected();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch the list of Control items list from property pool
     * @return Array of ControlListItem objects
     */
    @Override
    public ArrayList<ControlListItem> getControlItemsList() {
        ArrayList<ControlListItem> controlsList = null;
        if (mVehicleControlsInterfaceManager != null) {
            if (mAvailableControls == null || mAvailableControls.isEmpty()) {
                mAvailableControls
                        = mVehicleControlsInterfaceManager.getAvailableControls();
            }
            controlsList = getControlItems(mAvailableControls);
            mVehicleControlsPropertyPool.setVehicleControlsList(controlsList);
        } else {
            TraceLog.log(Log.INFO, "Vehicle control model", "getControlItemsList is null:");
        }
        return controlsList;
    }

    /**
     * @brief Method to fetch the list of Control items list from property pool
     * @return Array of ControlListItem objects
     */
    @Override
    public ArrayList<ControlListItem> getCameraItemsList() {
        ArrayList<ControlListItem> cameraControlsList = null;
        if (mVehicleControlsInterfaceManager != null) {
            cameraControlsList = getCameraItems(mVehicleControlsInterfaceManager
                    .getAvailableControls());
            mVehicleControlsPropertyPool.setVehicleControlsList(cameraControlsList);
        }
        return cameraControlsList;
    }

    /**
     * @brief Method to stop initializing Control service
     * @param context : instance of Context
     */
    public void stopControlsService(Context context) {
        mVehicleControlsInterfaceManager.unbindService(context);
    }

    /**
     * @brief Method to build a list of options from available controls option ids
     * @param availableControls array of control option ids
     * @return array of ControlListItem objects.
     */
    private ArrayList<ControlListItem> getCameraItems(List<VehicleControlOption> availableControls) {
        entryLog();
        TraceLog.log(Log.WARN, "Camera", "getCameraItems called:");
        ArrayList<ControlListItem> cameraControlListItems = new ArrayList<>();
        int typeShortcut = VehicleHmiConstants.ControlsOptionType.TYPE_SHORTCUT;
        // Get trailer connection status
        int trailerConnectionStatus = SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS);
        // Get trailer program status
        int trailerProgramStatus = SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS);

        if (availableControls != null) {
            for (VehicleControlOption controlOption : availableControls) {
                if (controlOption.getOptionType() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1) {
                    mAuxAvailable = true;
                    break;
                }
            }
        }
        if (availableControls != null) {
            for (VehicleControlOption controlOption : availableControls) {
                ControlListItem item = null;
                switch (controlOption.getOptionType()) {
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    mUtil.getRearViewCamerIcons(true),
                                    UiResourceConstant.CONTROL_REAR_VIEW_CAMERA, true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    mUtil.getRearViewCamerIcons(false),
                                    UiResourceConstant.CONTROL_REAR_VIEW_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED, controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_SURROUND_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA,
                                    UiResourceConstant.CONTROL_SURROUND_VIEW_CAMERA,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED, controlOption.getFavoriteStatus());
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_SURROUND_VIEW_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED, controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    mUtil.getForwardFacingViewCamerIcons(true),
                                    UiResourceConstant.CONTROL_FWD_FACING_CAMERA,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    mUtil.getForwardFacingViewCamerIcons(false),
                                    UiResourceConstant.CONTROL_FWD_FACING_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                        if (mVehicleModel.getVehicleModel()
                                == VsmServiceInterfaceConstants.VehicleModel.DT) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DT,
                                        UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DT,
                                        UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }
                        } else if (mVehicleModel.getVehicleModel()
                                == VsmServiceInterfaceConstants.VehicleModel.DS) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DS,
                                        UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DS,
                                        UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED, controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }
                        } else if (mVehicleModel.getVehicleModel()
                                == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_HDCC,
                                        UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_HDCC,
                                        UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }

                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Trailer Reverse Guidance");
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_CARGO_CAMERA_WORKING_CONDITION) == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_CARGO_CAMERA,
                                    UiResourceConstant.CONTROL_CARGO_CAMERA,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_CARGO_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_CARGO_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                        if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {

                            if ((trailerProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED, controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE);
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                            }

                        } else if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);

                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                        if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                            if ((trailerProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE);
                            } else {

                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                            }

                        } else if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);

                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                        if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {

                            if ((trailerProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED, controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE);
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                            }


                        } else if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);

                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                        if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {

                            if ((trailerProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE);
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                            }

                        } else if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                        if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {

                            if ((trailerProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED, controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE);
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                            }
                        } else if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                && (getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE)) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED,
                                    UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_AUX_CAMERA_1_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_AUX1_CAMERA,
                                    UiResourceConstant.CONTROL_AUX1_CAMERA,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());

                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_AUX1_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        }
                        cameraControlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_AUX_CAMERA_2_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            if (mAuxAvailable) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX2_CAMERA,
                                        UiResourceConstant.CONTROL_AUX2_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX1_CAMERA,
                                        UiResourceConstant.CONTROL_AUX1_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus()
                                );
                            }
                        } else {
                            if (mAuxAvailable) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX2_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_AUX2_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_AUX1_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }
                        }
                        cameraControlListItems.add(item);
                        break;

                    case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                        if (mVehicleModel.getVehicleModel()
                                == VsmServiceInterfaceConstants.VehicleModel.DS) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DS,
                                        UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DS,
                                        UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }
                        } else if (mVehicleModel.getVehicleModel()
                                == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_HDCC,
                                        UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_HDCC,
                                        UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }
                        } else if (mVehicleModel.getVehicleModel()
                                == VsmServiceInterfaceConstants.VehicleModel.DT) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DT,
                                        UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DT,
                                        UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }
                        } else {
                            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                    "Vehicle control Model +Carmodel not DS,DT,HDCC");
                        }
                        cameraControlListItems.add(item);
                        break;

                    case VsmServiceInterfaceConstants.Kind
                            .RIGHT_MIRROR_VIEW:
                        if (mVehicleModel.getVehicleModel()
                                == VsmServiceInterfaceConstants.VehicleModel.DS) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DS,
                                        UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DS,
                                        UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                    controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }
                        } else if (mVehicleModel.getVehicleModel()
                                == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_HDCC,
                                        UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_HDCC,
                                        UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }
                        } else if (mVehicleModel.getVehicleModel()
                            == VsmServiceInterfaceConstants.VehicleModel.DT) {
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DT,
                                        UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DT,
                                        UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus(),
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            }
                        } else {
                            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                    "Vehicle control Model + Carmodel not DS,DT,HDCC");
                        }
                        cameraControlListItems.add(item);
                        break;

                    //CACSS11006

                    case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA,
                                    UiResourceConstant.CONTROL_TOP_PLUS_FRONT_CAMERA,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_TOP_PLUS_FRONT_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        }
                        cameraControlListItems.add(item);
                        break;

                    case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA,
                                    UiResourceConstant.CONTROL_TOP_PLUS_REAR_CAMERA,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_TOP_PLUS_REAR_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);

                        }
                        cameraControlListItems.add(item);
                        break;

                    case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA,
                                    UiResourceConstant.CONTROL_FRONT_CROSS_PATH_CAMERA,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_FRONT_CROSS_PATH_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);

                        }
                        cameraControlListItems.add(item);
                        break;

                    case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                        if (getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA,
                                    UiResourceConstant.CONTROL_REAR_CROSS_PATH_CAMERA,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                controlOption.getFavoriteStatus());
                        } else {
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_REAR_CROSS_PATH_CAMERA,
                                    false,
                                    VehicleHmiConstants.ControlStatus.DISABLED,
                                controlOption.getFavoriteStatus(),
                                    VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                        }
                        cameraControlListItems.add(item);
                        break;

                    default:
                        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                            "Invalid Controls option");
                        break;
                }
            }
        }
        exitLog();
        return cameraControlListItems;
    }

    /**
     * @brief Method to build a list of options from available controls option ids
     * @param availableControls array of control option ids
     * @return array of ControlListItem objects
     */
    private ArrayList<ControlListItem> getCameraMainItems(List<VehicleControlOption> availableControls) {
        entryLog();
        ArrayList<ControlListItem> controlListItems = new ArrayList<>();
        if (availableControls != null) {
            int typeShortcut = VehicleHmiConstants.ControlsOptionType.TYPE_SHORTCUT;
            for (VehicleControlOption controlOption : availableControls) {
                ControlListItem item = null;
                switch (controlOption.getOptionType()) {
                    case VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE:
                        item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                null,
                                UiResourceConstant.CAMERA_FAVORITE,
                                true,
                                VehicleHmiConstants.ControlStatus.NOT_SELECTED, false);
                        controlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.CAMERA_VEHICLE:
                        item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                null,
                                UiResourceConstant.CAMERA_VEHICLE,
                                true,
                                VehicleHmiConstants.ControlStatus.NOT_SELECTED, false);
                        controlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.CAMERA_TRAILER:
                        item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                null,
                                UiResourceConstant.CAMERA_TRAILER,
                                true,
                                VehicleHmiConstants.ControlStatus.NOT_SELECTED, false);
                        controlListItems.add(item);
                        break;
                    case VsmServiceInterfaceConstants.Kind.CAMERA_AUX:
                        item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                null,
                                UiResourceConstant.CAMERA_AUX,
                                true,
                                VehicleHmiConstants.ControlStatus.NOT_SELECTED, false);
                        controlListItems.add(item);
                        break;
                    default:
                        TraceLog.log(Log.INFO, "CAMERA",
                                "Reached default case : ");
                        break;
                }
            }
        }
        exitLog();
        return controlListItems;
    }

    /**
     * @brief Method to build a list of options from available controls option ids
     * @param availableControls array of control option ids
     * @return array of ControlListItem objects
     */
    private ArrayList<ControlListItem> getControlItems(List<VehicleControlOption> availableControls) {
        entryLog();

        ArrayList<ControlListItem> controlListItems = new ArrayList<>();
        int typeButton = VehicleHmiConstants.ControlsOptionType.TYPE_BUTTON;
        int typeShortcut = VehicleHmiConstants.ControlsOptionType.TYPE_SHORTCUT;
        // Get trailer connection status common
        int trailerConnectionStatus = SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS);
        int trailerProgramStatus = SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS);

        TraceLog.log(Log.INFO, "VehiclecontrolsModel",
                "getControlItems() invoked");
        if (availableControls != null) {
            for (VehicleControlOption controlOption : availableControls) {
                if (controlOption.getOptionType() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1) {
                    mAuxAvailable = true;
                    break;
                }
            }
        }
        if (availableControls != null) {
            if (!mVehicleControlsInterfaceManager.getCameraTabAvailabilityStatus()) {
                for (VehicleControlOption controlOption : availableControls) {
                    ControlListItem item = null;
                    switch (controlOption.getOptionType()) {
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SCREEN_OFF,
                                    UiResourceConstant.CONTROL_SCREEN_OFF,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED, controlOption.getFavoriteStatus());
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                            TraceLog.log(Log.INFO, "VehiclecontrolsModel",
                                    "RVC Status:" + getStatus(VsmServiceInterfaceConstants.Kind
                                            .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION));
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        mUtil.getRearViewCamerIcons(true),
                                        UiResourceConstant.CONTROL_REAR_VIEW_CAMERA, true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        mUtil.getRearViewCamerIcons(false),
                                        UiResourceConstant.CONTROL_REAR_VIEW_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED, controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:
                            if (getStatus(controlOption.getOptionType()) == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_ON,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        controlOption.isAvailable(),
                                        VehicleHmiConstants.ControlStatus.SELECTED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE,
                                        controlOption.getFavoriteStatus());
                            } else if (getStatus(controlOption.getOptionType())
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_OFF,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        controlOption.isAvailable(),
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        false,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_TWO, false);
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST:
                            int headRestStatus = getStatus(
                                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST);
                            boolean workingCondition = (getStatus(
                                    VsmServiceInterfaceConstants
                                            .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION)
                                    == 0 ? false : true);
                            String iconThirdHeadRest;
                            String titleNameThirdHeadRest;
                            if (workingCondition) {
                                iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD;
                            } else {
                                iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_DISABLED;
                            }
                            if (headRestStatus == VsmServiceInterfaceConstants.FIRST_INDEX) {
                                titleNameThirdHeadRest = UiResourceConstant.CONTROL_HEADREST_THIRD;
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        iconThirdHeadRest, titleNameThirdHeadRest, workingCondition,
                                        VehicleHmiConstants.ControlStatus.SELECTED,
                                        headRestStatus, controlOption.getFavoriteStatus());
                            } else if (headRestStatus == VsmServiceInterfaceConstants.ZERO_INDEX) {
                                titleNameThirdHeadRest = UiResourceConstant.CONTROL_HEADREST_THIRD;
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        iconThirdHeadRest, titleNameThirdHeadRest, workingCondition,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        headRestStatus, controlOption.getFavoriteStatus());
                            } else {
                                TraceLog.log("headrest_current_value : " + headRestStatus);
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP:
                            int powerSideStepStatus = getStatus(
                                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
                            int powerSideStepWorkingCondition = getStatus(
                                    VsmServiceInterfaceConstants
                                            .Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);
                            String icon;
                            String titleName;
                            if (powerSideStepWorkingCondition == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                if (powerSideStepStatus == VsmServiceInterfaceConstants
                                        .PowerSideStepStatus.L_SS_RETRACTING
                                        || powerSideStepStatus == VsmServiceInterfaceConstants
                                        .PowerSideStepStatus.L_SS_RETRACTED) {
                                    icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP;
                                    titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
                                } else {
                                    icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP;
                                    titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
                                }
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        icon, titleName, true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        powerSideStepStatus, controlOption.getFavoriteStatus());
                            } else {
                                if (powerSideStepStatus == VsmServiceInterfaceConstants
                                        .PowerSideStepStatus.L_SS_RETRACTING
                                        || powerSideStepStatus == VsmServiceInterfaceConstants
                                        .PowerSideStepStatus.L_SS_RETRACTED) {
                                    icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED;
                                    titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
                                } else {
                                    icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED;
                                    titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
                                }
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        icon, titleName, false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        powerSideStepStatus, controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_CONTROLS_BED_LOWERING_MODE)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_BED_LOWERING_ENABLED,
                                        UiResourceConstant.CONTROL_BED_LOWERING,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE, controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_BED_LOWERING_DISABLED,
                                        UiResourceConstant.CONTROL_BED_LOWERING,
                                        true,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE, controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_SETTINGS:
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SETTINGS,
                                    UiResourceConstant.CONTROL_SETTINGS,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED, controlOption.getFavoriteStatus());
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT:
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SETTINGS,
                                    UiResourceConstant.CONTROL_TIRE_PRESSURE_ALERT,
                                    isEnabled(controlOption.getWorkingConditionStatus()),
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED, controlOption.getFavoriteStatus());
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_SURROUND_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA,
                                        UiResourceConstant.CONTROL_SURROUND_VIEW_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_SURROUND_VIEW_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        mUtil.getForwardFacingViewCamerIcons(true),
                                        UiResourceConstant.CONTROL_FWD_FACING_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        mUtil.getForwardFacingViewCamerIcons(false),
                                        UiResourceConstant.CONTROL_FWD_FACING_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                            if (mVehicleModel.getVehicleModel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DT) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DT,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DT,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else if (mVehicleModel.getVehicleModel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DS) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DS,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DS,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else if (mVehicleModel.getVehicleModel()
                                    == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_HDCC,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_HDCC,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }

                            } else {
                                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Trailer Reverse Guidance");
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_CARGO_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_CARGO_CAMERA,
                                        UiResourceConstant.CONTROL_CARGO_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_CARGO_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_CARGO_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                            if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                    && (getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                                TraceLog.log(Log.INFO, "VehiclecontrolsModel:",
                                        "SVC 360 enabled");
                                TraceLog.log(Log.INFO, "VehiclecontrolsModel:",
                                        "Connection status true and SVC 360 disabled");
                                if (trailerProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus(),
                                            VehicleHmiConstants.DEFAULT_INT_VALUE);
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                }

                            } else {
                                TraceLog.log(Log.WARN, "VehiclecontrolsModel:",
                                        "SVC 360 disabled");
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                            if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                    && (getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                                TraceLog.log(Log.INFO, "VehiclecontrolsModel:",
                                        "SVC 360 front view enabled");
                                if (trailerProgramStatus ==  VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus(),
                                            VehicleHmiConstants.DEFAULT_INT_VALUE);
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else {
                                TraceLog.log(Log.INFO, "VehiclecontrolsModel:",
                                        "SVC 360 front view disabled");
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                            if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                    && (getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                                TraceLog.log(Log.INFO, "VehiclecontrolsModel:",
                                        "SVC 360 rear view enabled");
                                if (trailerProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus(),
                                            VehicleHmiConstants.DEFAULT_INT_VALUE);
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                }

                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                            if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                    && (getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {

                                if (trailerProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus(), VehicleHmiConstants.DEFAULT_INT_VALUE);
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                            if ((trailerConnectionStatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                                    && (getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                                if (trailerProgramStatus == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus(), VehicleHmiConstants.DEFAULT_INT_VALUE);
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_AUX_CAMERA_1_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX1_CAMERA,
                                        UiResourceConstant.CONTROL_AUX1_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_AUX1_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_AUX_CAMERA_2_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                if (mAuxAvailable) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_AUX2_CAMERA,
                                            UiResourceConstant.CONTROL_AUX2_CAMERA,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_AUX1_CAMERA,
                                            UiResourceConstant.CONTROL_AUX1_CAMERA,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else {
                                if (mAuxAvailable) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_AUX2_CAMERA_DISABLED,
                                            UiResourceConstant.CONTROL_AUX2_CAMERA,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED,
                                            UiResourceConstant.CONTROL_AUX1_CAMERA,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                            if (mVehicleModel.getVehicleModel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DS) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DS,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DS,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else if (mVehicleModel.getVehicleModel()
                                    == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_HDCC,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_HDCC,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else if (mVehicleModel.getVehicleModel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DT) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DT,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DT,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else {
                                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                        "Vehicle control Model + Carmodel not DS,DT,HDCC");
                            }
                            controlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                            if (mVehicleModel.getVehicleModel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DS) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DS,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DS,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else if (mVehicleModel.getVehicleModel()
                                    == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_HDCC,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_HDCC,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else if (mVehicleModel.getVehicleModel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DT) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DT,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            true,
                                            VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                            controlOption.getFavoriteStatus());
                                } else {
                                    item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DT,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            false,
                                            VehicleHmiConstants.ControlStatus.DISABLED,
                                            controlOption.getFavoriteStatus());
                                }
                            } else {
                                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                        "Vehicle control Model +Carmodel not DS,DT,HDCC");
                            }
                            controlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA,
                                        UiResourceConstant.CONTROL_TOP_PLUS_FRONT_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_TOP_PLUS_FRONT_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA,
                                        UiResourceConstant.CONTROL_TOP_PLUS_REAR_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_TOP_PLUS_REAR_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA,
                                        UiResourceConstant.CONTROL_FRONT_CROSS_PATH_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_FRONT_CROSS_PATH_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA,
                                        UiResourceConstant.CONTROL_REAR_CROSS_PATH_CAMERA,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_REAR_CROSS_PATH_CAMERA,
                                        false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;
                        default:
                            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                                    "Invalid Controls option ");
                            break;
                    }
                }
            } else {
                for (VehicleControlOption controlOption : availableControls) {
                    ControlListItem item = null;
                    TraceLog.log(Log.INFO, "VehiclecontrolsModel",
                            "Camera Tab is available:");
                    switch (controlOption.getOptionType()) {
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SCREEN_OFF,
                                    UiResourceConstant.CONTROL_SCREEN_OFF,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:
                            if (getStatus(controlOption.getOptionType())
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_ON,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        controlOption.isAvailable(),
                                        VehicleHmiConstants.ControlStatus.SELECTED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE,
                                        controlOption.getFavoriteStatus());
                            } else if (getStatus(controlOption.getOptionType())
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_OFF,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        controlOption.isAvailable(),
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        false,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_TWO,
                                        controlOption.getFavoriteStatus());
                            }

                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST:
                            int headRestStatus = getStatus(
                                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST);
                            boolean workingCondition = (getStatus(
                                    VsmServiceInterfaceConstants.Kind
                                            .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION)
                                    == 0 ? false : true);
                            String iconThirdHeadRest;
                            String titleNameThirdHeadRest;
                            if (workingCondition) {
                                iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD;
                            } else {
                                iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_DISABLED;
                            }
                            if (headRestStatus == VsmServiceInterfaceConstants.FIRST_INDEX) {
                                titleNameThirdHeadRest = UiResourceConstant.CONTROL_HEADREST_THIRD;
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        iconThirdHeadRest, titleNameThirdHeadRest, workingCondition,
                                        VehicleHmiConstants.ControlStatus.SELECTED,
                                        headRestStatus, controlOption.getFavoriteStatus());
                            } else if (headRestStatus == VsmServiceInterfaceConstants.ZERO_INDEX) {
                                titleNameThirdHeadRest = UiResourceConstant.CONTROL_HEADREST_THIRD;
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        iconThirdHeadRest, titleNameThirdHeadRest, workingCondition,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        headRestStatus, controlOption.getFavoriteStatus());
                            } else {
                                TraceLog.log("headRestStatus: " + headRestStatus);
                            }
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP:
                            int powerSideStepStatus = getStatus(
                                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
                            int powerSideStepWorkingCondition = getStatus(
                                    VsmServiceInterfaceConstants.Kind
                                            .VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);
                            String icon;
                            String titleName;
                            if (powerSideStepWorkingCondition
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                if (powerSideStepStatus
                                        == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                                        || powerSideStepStatus
                                        == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                                    icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP;
                                    titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
                                } else {
                                    icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP;
                                    titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
                                }
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        icon, titleName, true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        powerSideStepStatus, controlOption.getFavoriteStatus());
                            } else {
                                if (powerSideStepStatus
                                        == VsmServiceInterfaceConstants
                                        .PowerSideStepStatus.L_SS_RETRACTING
                                        || powerSideStepStatus == VsmServiceInterfaceConstants
                                        .PowerSideStepStatus.L_SS_RETRACTED) {
                                    icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED;
                                    titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
                                } else {
                                    icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED;
                                    titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
                                }
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        icon, titleName, false,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        powerSideStepStatus, controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_CONTROLS_BED_LOWERING_MODE)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_BED_LOWERING_ENABLED,
                                        UiResourceConstant.CONTROL_BED_LOWERING,
                                        true,
                                        VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE,
                                        controlOption.getFavoriteStatus());
                            } else {
                                item = new ControlListItem(controlOption.getOptionType(), typeButton,
                                        UiResourceConstant.IC_CONTROL_BED_LOWERING_DISABLED,
                                        UiResourceConstant.CONTROL_BED_LOWERING,
                                        true,
                                        VehicleHmiConstants.ControlStatus.DISABLED,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE,
                                        controlOption.getFavoriteStatus());
                            }
                            controlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_SETTINGS:
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SETTINGS,
                                    UiResourceConstant.CONTROL_SETTINGS,
                                    true,
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                            controlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT:
                            item = new ControlListItem(controlOption.getOptionType(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SETTINGS,
                                    UiResourceConstant.CONTROL_TIRE_PRESSURE_ALERT,
                                    isEnabled(controlOption.getWorkingConditionStatus()),
                                    VehicleHmiConstants.ControlStatus.NOT_SELECTED,
                                    controlOption.getFavoriteStatus());
                            controlListItems.add(item);
                            break;
                        default:
                            TraceLog.log(" Invalid Controls option");
                            break;
                    }
                }
            }
        }
        exitLog();
        return controlListItems;
    }

    /**
     * Method to set control list item
     * @param workingConditionStatus Working condition status
     * @return Working condition status
     */
    private boolean isEnabled(int workingConditionStatus) {
        return workingConditionStatus != VehicleControlServiceInterfaceConstants.WorkingConditionStatus.INVALID;
    }

    /**
     * Method to set control list item
     * @param controlId control option Id
     * @param controlValue control option status
     */
    @Override
    public void setControlsListItem(int controlId, int controlValue) {
        entryLog();
        TraceLog.log(VehicleHmiConstants.TAG, "controlId: " + controlId + " controlValue "
                + controlValue);
        setStatus(controlId, controlValue);
        TraceLog.exitLog();
    }

    /**
     * Method to set Trailer Not Connected Popup
     * @param cameraId camera option Id
     * @param cameraValue camera option status
     */
    public void setTrailerNotConnectedPopup(int cameraId, int cameraValue) {
        entryLog();
        TraceLog.log(VehicleHmiConstants.TAG, "controlId: " + cameraId + " controlValue "
                + cameraValue);
        showTrailerNotConnectedPopup(cameraId, cameraValue);
        TraceLog.exitLog();
    }

    /**
     * Method to set camera favorite status changed
     * @param controlId control option Id
     * @param favoriteStatus favoriteStatus
     */
    @Override
    public void setCameraFavoriteStatusChanged(int controlId, boolean favoriteStatus) {
        entryLog();
        mVehicleControlsInterfaceManager.setCameraFavoriteStatus(controlId, favoriteStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add the instance of IVehicleControlsPresenter.
     * @param presenterListener : Instance of IVehicleControlsModelNotify.
     * @param vehicleControlsPresenter : Instance of IVehicleControlsPresenter.
     */
    public void addControlsPresenter(IVehicleControlsModelNotify presenterListener,
                                     IVehicleControlsPresenter vehicleControlsPresenter) {
        mVehicleControlsPresenter = vehicleControlsPresenter;
        mHandler = new VehicleControlsModelHandler(presenterListener);
    }

    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mChangedControlsId.registerObserver(this);
        mPowerSideStep.registerObserver(this);
        mPowerSideStepEnable.registerObserver(this);
        mThirdHeadRow.registerObserver(this);
        mThirdHeadRowEnable.registerObserver(this);
        mBedLowering.registerObserver(this);
        mExternalInputKey.registerObserver(this);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "unregisterObserver");
        mChangedControlsId.unRegisterObserver(this);
        mPowerSideStep.unRegisterObserver(this);
        mPowerSideStepEnable.unRegisterObserver(this);
        mThirdHeadRow.unRegisterObserver(this);
        mThirdHeadRowEnable.unRegisterObserver(this);
        mBedLowering.unRegisterObserver(this);
        mExternalInputKey.unRegisterObserver(this);
    }

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    public int getStatus(int propertyId) {
        entryLog();
        int value = mVehicleControlsInterfaceManager.getStatus(propertyId);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method to set status of kind
     * @param kind : Kind constant type.
     * @param value : Kind value
     */
    private int setStatus(int kind, int value) {
        entryLog();
        mVehicleControlsInterfaceManager.setStatus(kind, value);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method to set status of kind
     * @param kind : Kind constant type.
     * @param value : Kind value
     */
    private int showTrailerNotConnectedPopup(int kind, int value) {
        entryLog();
        mSystemSettingInterfaceManager.setStatus(kind, value);
        TraceLog.log(VehicleHmiConstants.TAG, "Kind: " + kind + "Value: "
                + value);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method to get availibility status of kind
     * @param propertyId : Control option id.
     */
    public int getAvailabilityStatus(int propertyId) {
        entryLog();
        int value = mVehicleControlsInterfaceManager.getAvailabilityStatus(propertyId);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method to notify Control option property change.
     * @param propertyType : Control property type.
     * @param data : Control property value.
     */
    @Override
    public void notifyControlsPropertyChange(int propertyType, int data) {
        entryLog();
        TraceLog.log(" NotifyPropertyType " + propertyType + " NotifyValue " + data
                + " ChangedControlsID " + mChangedControlsId.getPropertyType()
                + " ChangedControlValue " + mChangedControlsId.getData());
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE, propertyType);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_PROPERTY_CHANGE_DATA, data);
        Bundle bundle = new Bundle();
        bundle.putInt("NotifyPropertyType", propertyType);
        bundle.putInt("NotifyValue", data);
        bundle.putInt("ChangedControlsID", mChangedControlsId.getPropertyType());
        bundle.putInt("externalInputKeyValue", mExternalInputKey.getPropertyType());
        Message msg = new Message();
        msg.setData(bundle);

        TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "key--"
                + mExternalInputKey.getPropertyType() + " propertyType--" + propertyType);

        if (mHandler != null) {
            mHandler.sendMessage(msg);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_HANDLER_NULL_VALUE);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This Class provides implementation details of VehicleControlsModelHandler class.
     */
    private static class VehicleControlsModelHandler extends Handler {

        /**
         * Instance of LogDog
         */
        private LogUtility mLoggerInstance;

        /**
         * Weak reference object
         */
        private WeakReference<IVehicleControlsModelNotify> mPresenterInstance;

        /**
         * @brief Parameterized constructor for VehicleControlsModelHandler.
         * @param presenter : Object of IVehicleControlsModelNotify interface
         */
        public VehicleControlsModelHandler(IVehicleControlsModelNotify presenter) {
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
            int controlItemId = bundle.getInt("NotifyValue");

            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_HANDLER_PROPERTY, propertyType);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_HANDLER_CONTROL_ITEM, controlItemId);

            final int changedControlsId = bundle.getInt("ChangedControlsID");
            final int externalInputKeyId = bundle.getInt("externalInputKeyValue");
            final int notifyValue = bundle.getInt("NotifyValue");
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "key--handlemsg"
                    + externalInputKeyId + " propertyType--" + propertyType);
            IVehicleControlsModelNotify presenterInstance = mPresenterInstance.get();

            if (null != presenterInstance) {
                if (propertyType == changedControlsId) {
                    presenterInstance.updateControlsList(controlItemId);

                } else if (propertyType == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
                    presenterInstance.updateControlsList(propertyType);
                } else if (propertyType == externalInputKeyId) {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "key--back" + externalInputKeyId);
                    TraceLog.log(Log.INFO, "BackKey ", "VfControlModel externalInputKeyId " + externalInputKeyId);
                    presenterInstance.onExternalInputKeyObserved(notifyValue);
                } else {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_HANDLE_PROPERTY_ID_NOT_MATCH);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "presenterInstance is null");
            }
            TraceLog.exitLog();
        }
    }
}
