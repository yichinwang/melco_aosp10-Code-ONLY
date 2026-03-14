/**
 * @file VehicleControlsPresenter.java
 * @brief VehicleControlsPresenter class act as a interface between
 * Vehicle controls view and model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.IVehicleControlsModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.IVehicleControlsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.VehicleControlsFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.ITirePressureFillAlertWlView;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;

public class VehicleControlsPresenter implements IVehicleControlsPresenter, IVehicleControlsModelNotify {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleControlsView interface.
     */
    private IVehicleControlsView mVehicleControlsView;

    /**
     * Instance of VehicleControlsModel.
     */
    private VehicleControlsModel mVehicleControlsListModel;

    /**
     * Instance of SettingsShortcutClickListener for settings shortcut handling
     */
    private VehicleControlsFragment.SettingsShortcutClickListener mSettingsShortcutClickListener;

    /**
     * Instance of VehicleSettingsDetailModel class.
     */
    private VehicleControlsModel mVehicleControlsModel;

    /**
     * Instance of ITirePressureFillAlertWlView interface.
     */
    private ITirePressureFillAlertWlView mTirePressureFillAlertWlView;

    /**
     * Array of Control list items.
     */
    private ArrayList<ControlListItem> mControlsListItems = new ArrayList<>();

    /**
     * @param vehicleControlsView instance of VehicleControlsView
     * @brief Constructor method
     */
    public VehicleControlsPresenter(IVehicleControlsView vehicleControlsView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mVehicleControlsView = vehicleControlsView;
        mVehicleControlsListModel = new VehicleControlsModel();
        addControlsPresenter();
        TraceLog.exitLog();
    }
    /**
     * @brief Method to add the instance of IVehicleControlsPresenter.
     */

    private void addControlsPresenter() {
        mVehicleControlsListModel.addControlsPresenter(this, this);
    }

    /**
     * @brief Interface for initializing Settings functionality.
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mVehicleControlsListModel.initializeControl(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for initializing Settings functionality.
     */
    @Override
    public void deInitialize(Context context) {
        TraceLog.entryLog();
        mVehicleControlsListModel.deInitializeControl(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to notify presenter the Vsm Service is Connected.
     */
    @Override
    public void onControlServiceConnected() {
        TraceLog.entryLog();
        if (VsmServiceInterfaceManager.getInstance().getControlTabAvailabilityStatus()) {
            loadControlsItemList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get control list items.
     */
    @Override
    public ArrayList<ControlListItem> getControlList() {
        ArrayList<ControlListItem> controlList = new ArrayList<>();
        if (mVehicleControlsListModel.getControlItemsList() != null) {
            controlList = mVehicleControlsListModel.getControlItemsList();
        }
        return controlList;
    }

    /**
     * @param controlId id of control item to be updated
     * @brief Method to update Controls list.
     */
    @Override
    public void updateControlsList(int controlId) {
        TraceLog.entryLog();
        if (controlId != VsmServiceInterfaceConstants.Kind.CAMERA_TAB_PRESENCE_CAMERA_WORKING_CONDITION_CHANGE) {
            mControlsListItems = mVehicleControlsListModel.getControlItemsList();
            ControlListItem item = getChangedItem(controlId);
            if (item != null) {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID, item.getControlId());
                if (mVehicleControlsView != null) {
                    mVehicleControlsView.updateChangedControlsItem(item);
                } else {
                    TraceLog.log("updateControlsList", "item is null");
                }

            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_NULL);
            }
        } else {
            TraceLog.log("updateControlsList", "Kind is CAMERA_TAB_PRESENCE_CAMERA_WORKING_CONDITION_CHANGE");
        }
        TraceLog.exitLog();
    }

    /**
     * @param context : instance of Context.
     * @brief Method to stop initializing Controls functionality.
     */
    public void stopControlsService(Context context) {
        mVehicleControlsListModel.stopControlsService(context);
    }

    /**
     * @param controlId Id of control to be updated
     * @return instance of ControlListItem
     * @brief Method to fetch updated control item from list of controls options
     */
    private ControlListItem getChangedItem(int controlId) {
        ControlListItem item = null;
        if (mControlsListItems != null) {
            for (int i = 0; i < mControlsListItems.size(); i++) {
                if (mControlsListItems.get(i).getControlId() == controlId) {
                    item = mControlsListItems.get(i);
                    break;
                }
            }
        }
        return item;
    }

    /**
     * brief:-Method to check whether item is trailer related or not
     *
     * @param kind : kind
     * @return boolean
     */
    public boolean isTrailerCameraSettings(int kind) {
        boolean trailerValue;
        if ((kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA)
                || (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW)
                || (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW)
                || (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW)
                || (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW)) {
            trailerValue = true;
        } else {
            trailerValue = false;
        }
        return trailerValue;
    }

    /**
     * brief:-Method to check whether item is trailer related or not
     *
     * @return boolean
     */
    public boolean validateConnection() {
        boolean trailerStatus;
        if ((SystemSettingsInterfaceManager.getInstance() != null) && SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            trailerStatus = true;
        } else {
            trailerStatus = false;
        }
        return trailerStatus;
    }

    /**
     * @brief Method to load control list items.
     */
    @Override
    public void loadControlsItemList() {
        TraceLog.entryLog();
        if (VsmServiceInterfaceManager.getInstance().getControlTabAvailabilityStatus()
                && null != mVehicleControlsView) {
            mControlsListItems = mVehicleControlsListModel.getControlItemsList();
            if (null != mControlsListItems && !mControlsListItems.isEmpty()) {
                mVehicleControlsView.dismissProgressBar();
                mVehicleControlsView.updateControlsList(mControlsListItems);
            } else {
                mVehicleControlsView.tryToReloadControlList();
            }
        } else {
            if (null != mVehicleControlsView) {
                mVehicleControlsView.tryToReloadControlList();
            }
            TraceLog.log(Log.WARN, "Vehicle control presenter", "loadControlsItemList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @param itemCount List item count
     * @brief Method to show Scroll button.
     */
    @Override
    public void showScrollButton(int itemCount) {
        boolean isVisible = itemCount > VehicleHmiConstants.CONTROL_VERTICAL_SPAN;
        TraceLog.log("showScrollButton", "count of controlitems " + itemCount + " visible status " + isVisible);
        mVehicleControlsView.showScrollButtonView(isVisible);
    }

    @Override
    public boolean isControlsListEmpty() {
        return mVehicleControlsView.isControlListEmpty();
    }

    /**
     * @brief Method to check any control working condition changed.
     */
    @Override
    public boolean isControlsWorkingConditonChanged() {
        boolean returnValue = false;
        ControlListItem item = null;
        if (mControlsListItems != null) {
            for (int i = 0; i < mControlsListItems.size(); i++) {
                if (mControlsListItems.get(i).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA) {
                    int status = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION);
                    boolean value = (status == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                    if (value != mControlsListItems.get(i).isEnabled()) {
                        mControlsListItems.clear();
                        returnValue = true;
                        break;
                    }
                } else if (mControlsListItems.get(i).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA) {
                    int status = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_SURROUND_CAMERA_WORKING_CONDITION);
                    boolean value = (status == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                    if (value != mControlsListItems.get(i).isEnabled()) {
                        mControlsListItems.clear();
                        returnValue = true;
                        break;
                    }
                } else if (mControlsListItems.get(i).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA) {
                    int status = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CARGO_CAMERA_WORKING_CONDITION);
                    boolean value = (status == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                    if (value != mControlsListItems.get(i).isEnabled()) {
                        mControlsListItems.clear();
                        returnValue = true;
                        break;
                    }
                } else if (mControlsListItems.get(i).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA) {
                    int status = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_FWD_FACING_CAMERA);

                    boolean value = (status == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                    if (value != mControlsListItems.get(i).isEnabled()) {
                        mControlsListItems.clear();
                        returnValue = true;
                        break;
                    }
                } else if (mControlsListItems.get(i).getControlId()
                        == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {
                    int status = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .EC_MIRROR_STATUS);
                    if (status != mControlsListItems.get(i).getCurrentValue()) {
                        mControlsListItems.clear();
                        returnValue = true;
                        break;
                    }
                } else if (mControlsListItems.get(i).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP) {
                    mControlsListItems.clear();
                    returnValue = true;
                    break;
                } else if (mControlsListItems.get(i).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE) {
                    int status = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_BED_LOWERING_MODE);
                    if (status != mControlsListItems.get(i).getCurrentValue()) {
                        mControlsListItems.clear();
                        returnValue = true;
                        break;
                    }
                } else if (mControlsListItems.get(i).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
                    int status = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION);
                    boolean value = (status == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                    if (value != mControlsListItems.get(i).isEnabled()) {
                        mControlsListItems.clear();
                        returnValue = true;
                        break;
                    }
                } else {
                    TraceLog.log("Invalid control list item " + mControlsListItems.get(i).getControlId());
                }
            }
        }
        TraceLog.log(Log.INFO, "VehicleControlsPressenter",
                "returnValue " + returnValue);
        return returnValue;
    }


    /**
     * @brief Method to register observers.
     */
    @Override
    public void startObserver() {
        mVehicleControlsListModel.startObserving();
    }

    /**
     * @brief Method to unregister observers.
     */
    @Override
    public void stopObserver() {
        mVehicleControlsListModel.stopObserving();
    }

    @Override
    public void onControlViewSelected(ControlListItem controlItem) {
        TraceLog.log("Invalid control option type " + controlItem.getType());
        if (controlItem.getType() == VehicleHmiConstants.ControlsOptionType.TYPE_SHORTCUT) {
            onControlViewSelectedForShortcut(controlItem);
        } else if (controlItem.getType() == VehicleHmiConstants.ControlsOptionType.TYPE_BUTTON) {
            onControlViewChanged(controlItem);
        } else {
            TraceLog.log("Invalid control option type " + controlItem.getType());
        }
    }

    @Override
    public void onCameraFavoriteStatusChanged(int controlId, boolean favoriteStatus) {

    }

    /**
     * @param controlListItem : boolean status of selection.
     * @brief Method for updating control option status value.
     */
    private void onControlViewChanged(ControlListItem controlListItem) {
        TraceLog.entryLog();
        if (controlListItem.getControlId() == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {

            if (controlListItem.isEnabled()) {
                int status = mVehicleControlsListModel
                        .getStatus(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE
                        ? VehicleHmiConstants.DEFAULT_INT_VALUE_ONE :
                        VehicleHmiConstants.DEFAULT_INT_VALUE;
                mVehicleControlsListModel.setControlsListItem(controlListItem.getControlId(), status);
            }

        } else if (controlListItem.getControlId()
                == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
            int status = VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            mVehicleControlsListModel.setControlsListItem(controlListItem.getControlId(), status);
        } else if (controlListItem.getControlId()
                == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE) {
            int status = mVehicleControlsListModel
                    .getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE)
                    == VehicleHmiConstants.DEFAULT_INT_VALUE
                    ? VehicleHmiConstants.DEFAULT_INT_VALUE_ONE :
                    VehicleHmiConstants.DEFAULT_INT_VALUE;
            mVehicleControlsListModel.setControlsListItem(controlListItem.getControlId(), status);
        } else if (controlListItem.getControlId()
                == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "else if VEHICLE_CONTROLS_POWER_SIDE_STEP");
            int status = mVehicleControlsListModel
                    .getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
            if (status != VehicleHmiConstants.DEFAULT_INT_VALUE) {
                status = VehicleHmiConstants.DEFAULT_INT_VALUE;
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "Controls item Status : " + status);
            mVehicleControlsListModel.setControlsListItem(controlListItem.getControlId(), status);
        } else {
            TraceLog.log("Invalid control option type " + controlListItem.getControlId());
        }
        TraceLog.exitLog();
    }

    /**
     * @param controlListItem : boolean status of selection.
     * @brief Method for updating control option status value.
     */
    public void onControlViewChanged(ControlListItem controlListItem, boolean status) {
        TraceLog.entryLog();
        if (controlListItem.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP) {
            int settingValue;
            if (status) {
                int currentStatus = mVehicleControlsListModel
                        .getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
                if (currentStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                        || currentStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                    settingValue = VehicleHmiConstants.PowerSideStep.DEPLOY;
                } else {
                    settingValue = VehicleHmiConstants.PowerSideStep.RETRACT;
                }
            } else {
                settingValue = VehicleHmiConstants.PowerSideStep.NOT_PRESSED;
            }
            mVehicleControlsListModel.setControlsListItem(controlListItem.getControlId(), settingValue);
        }
        TraceLog.exitLog();
    }

    /**
     * @param controlItem : clicked list item
     * @brief Control option shortcut view is clicked
     */
    private void onControlViewSelectedForShortcut(ControlListItem controlItem) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " onControlViewSelectedForShortcut Control Id = "
                + controlItem.getControlId() + " Status = " + controlItem.getStatus());
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_VIEW_SHORTCUT, controlItem.getControlId());
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_VIEW_SHORTCUT, controlItem.getStatus());
        switch (controlItem.getControlId()) {
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SETTINGS:
                mSettingsShortcutClickListener.onSettingsClicked();
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED
                        && getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    mVehicleControlsView.loadRearViewCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                mVehicleControlsView.switchScreenOff();
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT:
                mVehicleControlsView.loadTirePressureMonitorAlert();
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadSurroundViewCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadFwdFacingCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED
                        && getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_AUX_CAMERA_1_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    mVehicleControlsView.loadAuxCameraOne();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED
                        && getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_AUX_CAMERA_2_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    mVehicleControlsView.loadAuxCameraTwo();
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadLeftMirrorView();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadRightMirrorView();
                }
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadTrgCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadCargoCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.load360SurroundCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)) {
                    mVehicleControlsListModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                            .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                        && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)
                        && (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (VehicleControlsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {

                    mVehicleControlsView.load360SurroundCamera();

                } else {
                    Log.d("Controlshortcut",
                          "Trailer 360 surround view camera Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.load360SurroundFrontCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                        && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)
                        && (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                    mVehicleControlsView.load360SurroundFrontCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)) {
                    mVehicleControlsListModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                            .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);

                } else {
                    Log.d("controlshortcut",
                          "Trailer 360 surround view camera front view Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.load360SurroundRearCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                        && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)
                        && (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                    mVehicleControlsView.load360SurroundRearCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)) {
                    mVehicleControlsListModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                            .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);
                } else {
                    Log.d("contrilshortcut",
                            "Trailer 360 surround view camera rear view Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.load360SurroundLeftCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                        && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)
                        && (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                    mVehicleControlsView.load360SurroundLeftCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)) {
                    mVehicleControlsListModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                            .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);

                } else {
                    TraceLog.log(Log.WARN, "Trailer 360 surround view camera left view", "Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.load360SurroundRightCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                        && (controlItem.getStatus()
                        == VehicleHmiConstants.ControlStatus.DISABLED)
                        && (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                    mVehicleControlsView.load360SurroundRightCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE)
                        && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)) {
                    mVehicleControlsListModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                            .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);

                } else {
                    TraceLog.log(Log.WARN, "Trailer 360 surround view camera right view", "Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadTopPlusFrontCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadTopPlusRearCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadFrontCrossPathCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleControlsView.loadRearCrossPathCamera();
                }
                break;
            default:
                TraceLog.log("Invalid item selection " + controlItem.getControlId());
        }
        TraceLog.exitLog();
    }

    /**
     * @param settingsShortcutClickListener : Instance of SettingsShortcutClickListener
     * @brief Method to add click Settings shortcut option click listener
     */
    public void setSettingsShortcutClickListener(
            VehicleControlsFragment.SettingsShortcutClickListener settingsShortcutClickListener) {
        this.mSettingsShortcutClickListener = settingsShortcutClickListener;
    }

    /**
     * @param propertyId : Control option id.
     * @brief Method to get status of kind
     */
    public int getStatus(int propertyId) {
        entryLog();
        int value = mVehicleControlsListModel.getStatus(propertyId);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @param externalInputKeyValue : reference to ExternalInputKeyValue.
     * @brief Method to notify External Input Key pressed.
     */
    @Override
    public void onExternalInputKeyObserved(int externalInputKeyValue) {
        TraceLog.entryLog();
        Log.d("BACK KEY", "on externl" + externalInputKeyValue);
        if (mVehicleControlsModel != null) {
            int activeView = mVehicleControlsModel.getActiveViewId();
            Log.d("BACK KEY", "activeView" + activeView);

            if (activeView == VehicleHmiConstants.SettingsViewId.TIRE_PRESSURE_FILL_ALERT) {
                if (mTirePressureFillAlertWlView != null) {
                    Log.d("BACK KEY AUD", "audio view is null" + externalInputKeyValue);
                    if (externalInputKeyValue == VehicleHmiConstants.BACK_KEY_PRESS) {
                        Log.d("BACK KEY AUD", "val" + externalInputKeyValue);
                        mTirePressureFillAlertWlView.onBackKeyPress();
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mTirePressureFillAlertWlView is null");
                }
            }
        }
        TraceLog.exitLog();
    }
}
