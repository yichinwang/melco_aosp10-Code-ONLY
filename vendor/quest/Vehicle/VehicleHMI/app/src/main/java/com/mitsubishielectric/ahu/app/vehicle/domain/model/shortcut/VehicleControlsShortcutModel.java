/**
 * @file VehicleControlsShortcutModel.java
 * @brief This file provides data to VehicleControlsShortcutFragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.vehicle.ControlShortCutProvider;
import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehicleControlsPropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleControlsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.shortcut.IVehicleControlsShortcutPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.IVehicleControlsShortcutView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlShortcutOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;

public class VehicleControlsShortcutModel implements IVehicleControlsShortcutModel, IVehicleControlsPropertyObserver {

    /**
     * Variable to store Aux1 availability
     */
    public static boolean sAuxAvailable = false;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleControlsPropertyPool.
     */
    private final VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * Instance to store the context.
     */
    private Context mContext;

    /**
     * Instance of VehicleControlsProperty.
     */
    private VehicleControlsProperty mExternalInputKey;

    /**
     * Instance of VehicleControlsProperty denoting Changed Controls ID.
     */
    private VehicleControlsProperty mChangedControlsId;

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
     * Instance of VehicleControlsShortcutPresenter.
     */
    private IVehicleControlsShortcutPresenter mVehicleControlsShortcutPresenter;

    /**
     * Instance of VehicleControlsShortcutView interface.
     */
    private IVehicleControlsShortcutView mVehicleControlsShortcutView;

    /**
     * Instance of VehicleControlsShorcutModelHandler.
     */
    private VehicleControlsShorcutModelHandler mVehicleControlsShorcutModelHandler;


    /**
     * @brief Constructor class.
     */
    public VehicleControlsShortcutModel() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleControlsPropertyPool = VehicleControlsPropertyPool.getInstance();
        mUtil = new Util();
        ExternalInputKeyServiceInterfaceManager.getInstance().addMainModelNotifyListener(this);
        mVehicleControlsInterfaceManager.addShortcutControlsModelNotifyListener(this);
        if (mVehicleControlsPropertyPool != null) {
            mExternalInputKey = mVehicleControlsPropertyPool.getObservable(
                    VehicleHmiConstants
                            .SettingsPropertyId.EXTERNAL_INPUT_KEY);
            mChangedControlsId = mVehicleControlsPropertyPool.getObservable(VehicleHmiConstants
                    .VEHICLE_CHANGED_CONTROLS_ID);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "mVehicleControlPropertyPool Null");
        }
    }

    /**
     * @param vehicleControlsPresenter : Instance of IVehicleControlsShortcutPresenter.
     * @brief Method to add the instance of IVehicleControlsShortcutPresenter.
     */
    public void addControlsShortcutPresenter(IVehicleControlsShortcutPresenter vehicleControlsPresenter,
                                             IVehicleShortcutControlsModelNotify iVehicleShortcutControlsModelNotify) {
        mVehicleControlsShortcutPresenter = vehicleControlsPresenter;
        mVehicleControlsShorcutModelHandler
                = new VehicleControlsShorcutModelHandler(iVehicleShortcutControlsModelNotify);
    }

    /**
     * @param availableControls array of control option ids
     * @return array of ControlListItem objects
     * @brief Method to build a list of options from available controls option ids
     */
    private ArrayList<ShortcutControlListItem> getShortcutControlItems(List<VehicleControlShortcutOption>
                                                                               availableControls) {
        entryLog();
        ArrayList<ShortcutControlListItem> shortcutControlListItems = new ArrayList<>();
        int typeShortcut = VehicleHmiConstants.ControlsOptionType.TYPE_SHORTCUT;
        if (shortcutControlListItems != null
                && shortcutControlListItems.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            shortcutControlListItems.clear();
        }
        if (availableControls != null) {
            for (VehicleControlShortcutOption controlOption : availableControls) {
                if (controlOption.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1) {
                    sAuxAvailable = true;
                    break;
                }
            }
        }

        if (availableControls != null) {
            if (!mVehicleControlsInterfaceManager.getCameraTabAvailabilityStatus()) {
                for (VehicleControlShortcutOption controlOption : availableControls) {
                    ShortcutControlListItem item = null;
                    switch (controlOption.getControlId()) {
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        mUtil.getRearViewCamerIcons(true),
                                        UiResourceConstant.CONTROL_REAR_VIEW_CAMERA,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        mUtil.getRearViewCamerIcons(false),
                                        UiResourceConstant.CONTROL_REAR_VIEW_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_SURROUND_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA,
                                        UiResourceConstant.CONTROL_SURROUND_VIEW_CAMERA,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_SURROUND_VIEW_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        mUtil.getForwardFacingViewCamerIcons(true),
                                        UiResourceConstant.CONTROL_FWD_FACING_CAMERA,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        mUtil.getForwardFacingViewCamerIcons(false),
                                        UiResourceConstant.CONTROL_FWD_FACING_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                            if (getVehiclemodel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DT) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DT,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DT,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            } else if (getVehiclemodel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DS) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DS,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DS,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            } else if (getVehiclemodel()
                                    == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_HDCC,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_HDCC,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            } else {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_HDCC,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_HDCC,
                                            UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                            false,
                                            controlOption.getWidgetId());
                                }
                                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "else in Trailer Reverse Guidance");
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                            if (SystemSettingsInterfaceManager.getInstance()
                                    .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                                    && getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                if (SystemSettingsInterfaceManager.getInstance()
                                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                            false,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                            true,
                                            controlOption.getWidgetId());
                                }
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                            if (SystemSettingsInterfaceManager.getInstance()
                                    .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                                    && getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                if (SystemSettingsInterfaceManager.getInstance()
                                    .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                            false,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                            true,
                                            controlOption.getWidgetId());
                                }
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                            if (SystemSettingsInterfaceManager.getInstance()
                                    .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                                    && getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                if (SystemSettingsInterfaceManager.getInstance()
                                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                            false,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                            true,
                                            controlOption.getWidgetId());
                                }
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                            if (SystemSettingsInterfaceManager.getInstance()
                                    .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                                    && getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                if (SystemSettingsInterfaceManager.getInstance()
                                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                            false,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                            true,
                                            controlOption.getWidgetId());
                                }
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                            if (SystemSettingsInterfaceManager.getInstance()
                                    .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                                    && getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                if (SystemSettingsInterfaceManager.getInstance()
                                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                            false,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                            UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                            true,
                                            controlOption.getWidgetId());
                                }
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED,
                                        UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_AUX_CAMERA_1_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX1_CAMERA,
                                        UiResourceConstant.CONTROL_AUX1_CAMERA,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_AUX1_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_AUX_CAMERA_2_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                if (sAuxAvailable) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_AUX2_CAMERA,
                                            UiResourceConstant.CONTROL_AUX2_CAMERA,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_AUX1_CAMERA,
                                            UiResourceConstant.CONTROL_AUX1_CAMERA,
                                            true,
                                            controlOption.getWidgetId());
                                }
                            } else {
                                if (sAuxAvailable) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_AUX2_CAMERA_DISABLED,
                                            UiResourceConstant.CONTROL_AUX2_CAMERA,
                                            false,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED,
                                            UiResourceConstant.CONTROL_AUX1_CAMERA,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                            if (getVehiclemodel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DT) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DT,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DT,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            } else if (getVehiclemodel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DS) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DS,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DS,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            } else if (getVehiclemodel()
                                    == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_HDCC,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_HDCC,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            } else {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_HDCC,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_HDCC,
                                            UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                            false,
                                            controlOption.getWidgetId());
                                }
                                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                        "Vehicle control Model +Carmodel not DS,DT,HDCC");
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                            if (getVehiclemodel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DT) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DT,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DT,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            } else if (getVehiclemodel()
                                    == VsmServiceInterfaceConstants.VehicleModel.DS) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DS,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DS,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            } else if (getVehiclemodel()
                                    == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_HDCC,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_HDCC,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            false,
                                            controlOption.getWidgetId());
                                }
                            } else {
                                if (getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_HDCC,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            true,
                                            controlOption.getWidgetId());
                                } else {
                                    item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                            UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_HDCC,
                                            UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                            false,
                                            controlOption.getWidgetId());
                                }
                                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                        "Vehicle control Model +Carmodel not DS,DT,HDCC");
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_CARGO_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_CARGO_CAMERA,
                                        UiResourceConstant.CONTROL_CARGO_CAMERA,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_CARGO_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_CARGO_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                            if (getStatus(new Util().getActualControlId(controlOption.getControlId()))
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_ON,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        true,
                                        controlOption.getWidgetId());
                            } else if (getStatus(new Util().getActualControlId(controlOption.getControlId()))
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_OFF,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                            item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SCREEN_OFF,
                                    UiResourceConstant.CONTROL_SCREEN_OFF,
                                    true,
                                    controlOption.getWidgetId());
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                            int headRestStatus = getStatus(
                                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST);
                            boolean workingCondition = (getStatus(
                                    VsmServiceInterfaceConstants
                                            .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION)
                                    == 0 ? false : true);
                            String iconThirdHeadRest;
                            String titleNameThirdHeadRest = UiResourceConstant.CONTROL_HEADREST_THIRD;
                            if (workingCondition) {
                                iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT;
                            } else {
                                iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT_DISABLED;
                            }
                            if (headRestStatus == VsmServiceInterfaceConstants.FIRST_INDEX) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        iconThirdHeadRest, titleNameThirdHeadRest,
                                        workingCondition,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        iconThirdHeadRest, titleNameThirdHeadRest,
                                        workingCondition,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                            int powerSideStepStatus = getStatus(
                                    VsmServiceInterfaceConstants
                                            .Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
                            int powerSideStepWorkingCondition = getStatus(
                                    VsmServiceInterfaceConstants
                                            .Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);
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
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        icon, titleName, true,
                                        controlOption.getWidgetId());
                            } else {
                                if (powerSideStepStatus
                                        == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                                        || powerSideStepStatus
                                        == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                                    icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED;
                                    titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
                                } else {
                                    icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED;
                                    titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
                                }
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        icon, titleName, false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                            if (getStatus(new Util().getActualControlId(controlOption.getControlId()))
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX1_CAMERA,
                                        UiResourceConstant.CONTROL_BED_LOWERING,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_BED_LOWERING,
                                        true,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;


                        //CACSS11006

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA,
                                        UiResourceConstant.CONTROL_TOP_PLUS_FRONT_CAMERA,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_TOP_PLUS_FRONT_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA,
                                        UiResourceConstant.CONTROL_TOP_PLUS_REAR_CAMERA,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_TOP_PLUS_REAR_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA,
                                        UiResourceConstant.CONTROL_FRONT_CROSS_PATH_CAMERA,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_FRONT_CROSS_PATH_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;

                        case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                            if (getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION)
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA,
                                        UiResourceConstant.CONTROL_REAR_CROSS_PATH_CAMERA,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA_DISABLED,
                                        UiResourceConstant.CONTROL_REAR_CROSS_PATH_CAMERA,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        default:
                            TraceLog.log(" Invalid Controls option");
                            break;
                    }
                }
            } else {
                for (VehicleControlShortcutOption controlOption : availableControls) {
                    ShortcutControlListItem item = null;
                    switch (controlOption.getControlId()) {
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB:
                            if (mVehicleControlsInterfaceManager.getCameraTabAvailabilityStatus()) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_SHORTCUT_CAMERA,
                                        UiResourceConstant.CONTROL_SHORTCUT_VEHICLE_CAMERAS,
                                        controlOption.isAvailable(),
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                            if (getStatus(new Util().getActualControlId(controlOption.getControlId()))
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_ON,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        true,
                                        controlOption.getWidgetId());
                            } else if (getStatus(new Util().getActualControlId(controlOption.getControlId()))
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_OFF,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED,
                                        UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                        false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                            item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_SCREEN_OFF,
                                    UiResourceConstant.CONTROL_SCREEN_OFF,
                                    true,
                                    controlOption.getWidgetId());
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                            int headRestStatus = getStatus(
                                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST);
                            boolean workingCondition = (getStatus(
                                    VsmServiceInterfaceConstants
                                            .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION)
                                    == 0 ? false : true);
                            String iconThirdHeadRest;
                            String titleNameThirdHeadRest = UiResourceConstant.CONTROL_HEADREST_THIRD;
                            if (workingCondition) {
                                iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT;
                            } else {
                                iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT_DISABLED;
                            }
                            if (headRestStatus == VsmServiceInterfaceConstants.FIRST_INDEX) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        iconThirdHeadRest, titleNameThirdHeadRest,
                                        workingCondition,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        iconThirdHeadRest, titleNameThirdHeadRest,
                                        workingCondition,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                            int powerSideStepStatus = getStatus(
                                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
                            int powerSideStepWorkingCondition = getStatus(VsmServiceInterfaceConstants
                                            .Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);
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
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        icon, titleName, true,
                                        controlOption.getWidgetId());
                            } else {
                                if (powerSideStepStatus
                                        == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                                        || powerSideStepStatus
                                        == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                                    icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED;
                                    titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
                                } else {
                                    icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED;
                                    titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
                                }
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        icon, titleName, false,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                            if (getStatus(new Util().getActualControlId(controlOption.getControlId()))
                                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_BED_LOWERING_ENABLED,
                                        UiResourceConstant.CONTROL_BED_LOWERING,
                                        true,
                                        controlOption.getWidgetId());
                            } else {
                                item = new ShortcutControlListItem(controlOption.getControlId(), typeShortcut,
                                        UiResourceConstant.IC_CONTROL_BED_LOWERING_DISABLED,
                                        UiResourceConstant.CONTROL_BED_LOWERING,
                                        true,
                                        controlOption.getWidgetId());
                            }
                            shortcutControlListItems.add(item);
                            break;
                        default:
                            TraceLog.log(" Invalid Controls option");
                            break;
                    }
                }
            }
        }
        exitLog();
        return shortcutControlListItems;
    }

    /**
     * @return shortcutControlsList : List of Shortcut Controls item.
     * @brief Method to get the ShortcutControls list.
     */
    @Override
    public ArrayList<ShortcutControlListItem> getShortcutControlItemsList(Context context) {
        ArrayList<ShortcutControlListItem> shortcutControlsList = null;
        if (mVehicleControlsInterfaceManager != null) {
            shortcutControlsList = getShortcutControlItems(mVehicleControlsInterfaceManager
                    .getAvailableShortcutControls());
            if (shortcutControlsList != null && !shortcutControlsList.isEmpty()) {
                TraceLog.log(Log.INFO, "VehicleControlShortcutModel:", "before filter :: "
                        + "shortcut list size:" + shortcutControlsList.size());
                shortcutControlsList = ControlShortCutProvider.getInstance().filterValidShortcuts(context,
                        shortcutControlsList);
                TraceLog.log(Log.INFO, "VehicleControlShortcutModel:", "after filter :: "
                        + "shortcut list size:" + shortcutControlsList.size());
            }
            mVehicleControlsPropertyPool.setVehicleShortcutControlsList(shortcutControlsList);
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VehicleControlsInterfaceManager is null ");
        }
        return shortcutControlsList;
    }


    /**
     * @return : integer value
     * @brief : this method is used to get vehicle model
     */
    private int getVehiclemodel() {
        return SystemSettingsInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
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
     * @param controlId controlId of controlItem
     * @param widgetId  widgetId of added shortCut
     * @brief Method to set controlId and widgetId of shortCuts
     */
    @Override
    public void saveShortCuts(int controlId, int widgetId) {
        mVehicleControlsInterfaceManager.saveShortCut(controlId, widgetId);
    }

    @Override
    public void deleteShortCuts(int controlId, int widgetId) {
        mVehicleControlsInterfaceManager.deleteShortCut(controlId, widgetId);
    }

    /**
     * @brief : This method is used to show dd popup
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    @Override
    public void showDdPopupInshortcut(int kind, int value) {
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
    public void dismissDdPopupInShortcut(int kind, int value) {
        if (null != mVehicleControlsInterfaceManager) {
            mVehicleControlsInterfaceManager.setStatus(kind, value);
        }
    }

    @Override
    public void initializeService(Context context) {
        mContext = context.getApplicationContext();
        mVehicleControlsInterfaceManager.bindService(mContext, VehicleHmiConstants.ControlBindMode.CONTROL_SHORTCUT);
        ExternalInputKeyServiceInterfaceManager.getInstance().addMainModelNotifyListener(this);
    }

    /**
     * @brief Method to unbind the Vehicle service
     */
    @Override
    public void unbindService() {
        TraceLog.entryLog();
        if (mContext != null) {
            mVehicleControlsInterfaceManager.unbindService(mContext);
            mContext = null;
        }
        TraceLog.exitLog();
    }

    @Override
    public void onControlServiceConnected() {
        TraceLog.entryLog();
        if (mVehicleControlsShortcutPresenter != null) {
            mVehicleControlsShortcutPresenter.loadShortcutControlsItemList(mContext);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onControlServiceConnected(Context context) {
        TraceLog.entryLog();
        if (mContext == null) {
            mContext = context;
        }
        if (mVehicleControlsShortcutPresenter != null) {
            mVehicleControlsShortcutPresenter.loadShortcutControlsItemList(mContext);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke when External Key Service Connected
     */
    public void onExternalKeyServiceConnected() {
        TraceLog.entryLog();
        ExternalInputKeyServiceInterfaceManager.getInstance().subscribeBackKeyPress();
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.VEHICLE_CONTROL_SHORTCUT_VIEW);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe back key press
     */
    public void subscribeBackKeyPress() {
        TraceLog.entryLog();
        ExternalInputKeyServiceInterfaceManager.getInstance().subscribeBackKeyPress();
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.VEHICLE_CONTROL_SHORTCUT_VIEW);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe back key press
     */
    public void unSubscribeBackKeyPress() {
        TraceLog.entryLog();
        ExternalInputKeyServiceInterfaceManager.getInstance().unSubScribeBackPress();
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(
                VehicleHmiConstants.SettingsViewId.VEHICLE_CONTROL_SHORTCUT_VIEW);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to startobserver
     */
    public void startObserver() {
        TraceLog.entryLog();
        mExternalInputKey.registerObserver(this);
        mChangedControlsId.registerObserver(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stopobserver
     */
    public void stopObserver() {
        TraceLog.entryLog();
        mExternalInputKey.unRegisterObserver(this);
        mChangedControlsId.unRegisterObserver(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to back button press
     */
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        mVehicleControlsShortcutPresenter.onBackButtonPressed();
        TraceLog.exitLog();
    }


    @Override
    public void notifyControlsPropertyChange(int propertyType, int data) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, "backKey", "propertyType " + propertyType
                + " data " + data);
        if (data == VehicleHmiConstants.BACK_KEY_PRESS) {
            onBackButtonPressed();
        } else if (data == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CONFIRM) {
            if (propertyType == 1) {
                mVehicleControlsShortcutPresenter.updateDdChangeInShortcut();
            } else {
                mVehicleControlsShortcutPresenter.closeDdPopupInShortcut();
            }
        } else if (data == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT) {
            mVehicleControlsShortcutPresenter.closeDdPopupInShortcut();
        } else if (data == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA
                || data == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW
                || data == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW
                || data == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW
                || data == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW) {
            //To dynamically update the Trailer Shortcuts in Select A Control screen
            //mVehicleControlsShortcutPresenter.loadShortcutControlsItemList(mContext);
            List<VehicleControlShortcutOption> availableControls
                    = VehicleControlsInterfaceManager.getInstance().getAvailableShortcutControls();

            if (availableControls != null) {
                for (VehicleControlShortcutOption controlOption : availableControls) {
                    Drawable drawable = null;
                    boolean controlStatus = propertyType == 1;
                    int controlId = controlOption.getControlId();
                    if (controlId == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW
                            || controlId == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA
                            || controlId == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW
                            || controlId == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW
                            || controlId == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW) {
                        String shortcutName = new Util().getShortcutName(mContext, controlId);
                        drawable = new Util().getControlDrawableShortcut(mContext, controlId, controlStatus);
                        Icon shortcutIcon = new Util().getIconFromDrawable(drawable);

                        Log.d("notifyControlsPropertyChange", "notifyControlsPropertyChange called controlStatus : "
                                + controlStatus + " controlId :" + controlId + " WidgetId :"
                                + controlOption.getWidgetId() + "shortcutName : " + shortcutName);
                        ControlShortCutProvider.getInstance().updateShortcut(mContext, controlOption.getWidgetId(),
                                shortcutName, shortcutIcon, controlId, controlStatus);
                    }
                }
            } else {

                Log.d("notifyControlsPropertyChange", "notifyControlsPropertyChange called availableControls null ");
            }

        } else if (data == VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER
                || data == VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION
                || data == VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION) {
            Bundle bundle = new Bundle();
            bundle.putInt("externalInputKeyValue", data);
            Message msg = new Message();
            msg.setData(bundle);
            if (mVehicleControlsShorcutModelHandler != null) {
                mVehicleControlsShorcutModelHandler.sendMessage(msg);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleControlsShortcut handler is null");
            }
        } else {
            TraceLog.log(Log.INFO, "backKey", "propertyType is not expected one ");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This Class provides implementation details of VehicleControlsShorcutModelHandler class.
     */
    private static class VehicleControlsShorcutModelHandler extends Handler {

        /**
         * Instance of IVehicleShortcutControlsModelNotify.
         */
        private IVehicleShortcutControlsModelNotify mIVehicleShortcutControlsModelNotify;

        /**
         * @brief Parameterized constructor for VehicleControlsShorcutModelHandler.
         * @param iVehicleShortcutControlsModelNotify : Object of IVehicleShortcutControlsModelNotify interface
         */
        public VehicleControlsShorcutModelHandler(IVehicleShortcutControlsModelNotify
                                                          iVehicleShortcutControlsModelNotify) {
            mIVehicleShortcutControlsModelNotify = iVehicleShortcutControlsModelNotify;
        }

        /**
         * @brief Message handler method
         * @param msg : Message from handler
         */
        @Override
        public void handleMessage(@NonNull Message msg) {
            Bundle bundle = msg.getData();
            final int externalInputKeyValue = bundle.getInt("externalInputKeyValue");
            mIVehicleShortcutControlsModelNotify.onExternalInputKeyObserved(externalInputKeyValue);
        }
    }
}
