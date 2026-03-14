/**
 * @file VehicleControlsPresenter.java
 * @brief VehicleControlsPresenter class act as a interface between
 * Vehicle controls view and model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.camera;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.IVehicleControlsModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.IVehicleControlsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.VehicleCameraFragment;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.camera.IVehicleCameraView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;

public class VehicleCameraPresenter implements IVehicleControlsPresenter, IVehicleControlsModelNotify {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleControlsView interface.
     */
    private IVehicleCameraView mVehicleCameraView;

    /**
     * Instance of VehicleControlsModel.
     */
    private VehicleControlsModel mVehicleControlsListModel;

    /**
     * Instance of SettingsShortcutClickListener for settings shortcut handling
     */
    private VehicleCameraFragment.SettingsShortcutClickListener mSettingsShortcutClickListener;

    /**
     * Array of Control list items.
     */
    private ArrayList<ControlListItem> mCameraListItems = new ArrayList<>();

    /**
     * @brief Constructor method
     * @param vehicleCameraView instance of VehicleControlsView
     */
    public VehicleCameraPresenter(IVehicleCameraView vehicleCameraView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mVehicleCameraView = vehicleCameraView;
        mVehicleControlsListModel = new VehicleControlsModel();
        addControlsPresenter();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add tire controls.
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
     * @brief Method to load camera settings list.
     * @param settingsId : settingsId.
     */
    @Override
    public void loadCameraSettingsListItem(int settingsId) {
        TraceLog.entryLog();
        mCameraListItems = mVehicleControlsListModel.getCameraControlList(settingsId);
        if (null != mVehicleCameraView) {
            if (settingsId == VsmServiceInterfaceConstants.Kind.CAMERA_MAIN_LIST) {
                mVehicleCameraView.loadCameraSettingsView(mCameraListItems);
            } else {
                mVehicleCameraView.updateCameraList(mCameraListItems, settingsId);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to update camera item after working condition
     * @param settingsId : settingsId
     */
    public void updateChangedListAfterWorkingConditionChange(int settingsId) {
        if (isUiUpdateRequired(mVehicleControlsListModel.getCameraControlList(settingsId))) {
            if (null != mVehicleCameraView) {
                if (settingsId == VsmServiceInterfaceConstants.Kind.CAMERA_MAIN_LIST) {
                    mVehicleCameraView.loadCameraSettingsView(mCameraListItems);
                } else {
                    mVehicleCameraView.updateCameraList(mCameraListItems, settingsId);
                }
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, "Opt", "no Ui update");
        }
    }

    /**
     * brief:-Method to check update is required or not
     * @param tmpCameraItems : tmpCameraItems
     * @return boolean
     */
    private boolean isUiUpdateRequired(ArrayList<ControlListItem> tmpCameraItems) {
        boolean isUiUpdateRequired = false;
        if (null != tmpCameraItems && null != mCameraListItems) {
            if (tmpCameraItems.size() == mCameraListItems.size()) {
                for (ControlListItem temp : tmpCameraItems) {
                    boolean found = false;
                    for (ControlListItem item : mCameraListItems) {

                        if (item != null && temp != null) {
                            if (temp.getControlId() == item.getControlId()) {
                                found = true;
                                if ((temp.isEnabled() != item.isEnabled())
                                        || (!temp.isEnabled() && (temp.getRejectionStatus()
                                        != item.getRejectionStatus()))) {
                                    isUiUpdateRequired = true;
                                    mCameraListItems = tmpCameraItems;
                                }
                            }
                            if (!found) {
                                isUiUpdateRequired = true;
                                mCameraListItems = tmpCameraItems;
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "temp and item are null");
                        }
                    }
                }
            } else {
                mCameraListItems = tmpCameraItems;
                isUiUpdateRequired = true;
            }
        }
        return isUiUpdateRequired;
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
        if (VsmServiceInterfaceManager.getInstance().getCameraTabAvailabilityStatus()
                && mVehicleCameraView != null) {
            mVehicleCameraView.updateCameraMainList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get control list items.
     */
    @Override
    public ArrayList<ControlListItem> getControlList() {
        ArrayList<ControlListItem> controlList = new ArrayList<>();
        if (mVehicleControlsListModel.getCameraItemsList() != null) {
            controlList = mVehicleControlsListModel.getCameraItemsList();
        }
        return controlList;
    }

    /**
     * @brief Method to update Controls list.
     * @param controlId id of control item to be updated
     */
    @Override
    public void updateControlsList(int controlId) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROLS_ITEM_CHANGE_ID, controlId);
        mVehicleCameraView.updateChangedCameraItem(null);
        TraceLog.exitLog();
    }

    @Override
    public void onExternalInputKeyObserved(int notifyValue) {

    }

    /**
     * @brief Method to stop initializing Controls functionality.
     * @param context : instance of Context.
     */
    public void stopControlsService(Context context) {
        mVehicleControlsListModel.stopControlsService(context);
    }

    /**
     * @brief Method to fetch updated control item from list of controls options
     * @param controlId Id of control to be updated
     * @return instance of ControlListItem
     */
    private ControlListItem getChangedItem(int controlId) {
        ControlListItem item = null;
        if (mCameraListItems != null) {
            for (int i = 0; i < mCameraListItems.size(); i++) {
                if (mCameraListItems.get(i).getControlId() == controlId) {
                    item = mCameraListItems.get(i);
                    break;
                }
            }
        }
        return item;
    }

    /**
     * @brief Method to load control list items.
     *
     */
    @Override
    public void loadControlsItemList() {
        TraceLog.entryLog();
        /*if (mCameraListItems != null && mCameraListItems.size() == 0) {
            mCameraListItems = mVehicleControlsListModel.getCameraItemsList();
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Vehicle Control list items size "
                    + mCameraListItems.size());
        }
        mVehicleCameraView.updateCameraList(mCameraListItems);*/

        TraceLog.exitLog();
    }

    /**
     * @brief Method to show Scroll button.
     * @param itemCount List item count
     */
    @Override
    public void showScrollButton(int itemCount) {
        boolean isVisible = itemCount > VehicleHmiConstants.CAMERA_VERTICAL_SPAN;
        TraceLog.log("count of cameraitems " + itemCount + " visible status " + isVisible);
        mVehicleCameraView.showScrollButtonView(isVisible);
    }

    @Override
    public boolean isControlsListEmpty() {
        return mVehicleCameraView.isCameraListEmpty();
    }

    /**
     * @brief Method to check any control working condition changed.
     */
    @Override
    public boolean isControlsWorkingConditonChanged() {
        boolean returnValue = false;
        ControlListItem item = null;
        if (mCameraListItems != null) {
            for (int index = 0; index < mCameraListItems.size(); index++) {
                if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_SURROUND_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_AUX_CAMERA_1_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_AUX_CAMERA_2_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CARGO_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                }  else if (mCameraListItems.get(index).getControlId()
                        == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA) {
                    int camstatus = mVehicleControlsListModel.getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION);
                    returnValue = isCameraAvailable(camstatus, index);
                    if (returnValue == VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE) {
                        break;
                    }

                } else {
                    TraceLog.log(Log.INFO, "isControlsWorkingConditonChanged called", "camera kind"
                            + mCameraListItems.get(index).getControlId());
                    break;
                }
            }
        }
        return returnValue;
    }

    /**
     * @brief Method to check camera available or not.
     * @param camstatus : working condition status.
     * @param index : position.
     * @return returnValue :camera status
     */
    private boolean isCameraAvailable(int camstatus, int index) {
        boolean returnValue = false;
        boolean value = (camstatus == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
        if (value != mCameraListItems.get(index).isEnabled()) {
            mCameraListItems.clear();
            returnValue = true;
        } else {
            TraceLog.log(Log.INFO, "isCameraAvailable called", "Camera not available");
        }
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
        if (controlItem.getType() == VehicleHmiConstants.ControlsOptionType.TYPE_SHORTCUT) {
            onCameraViewSelectedForShortcut(controlItem);
        } else if (controlItem.getType() == VehicleHmiConstants.ControlsOptionType.TYPE_BUTTON) {
            onCameraViewChanged(controlItem);
        } else {
            TraceLog.log("Invalid control option type " + controlItem.getType());
        }
    }

    /**
     * @brief Method for updating camera favorite status changed.
     * @param controlId : controlId.
     * @param favoriteStatus : favoriteStatus.
     */
    @Override
    public void onCameraFavoriteStatusChanged(int controlId, boolean favoriteStatus) {
        if (mVehicleControlsListModel != null) {
            mVehicleControlsListModel.setCameraFavoriteStatusChanged(controlId, favoriteStatus);
        } else {
            TraceLog.log("mVehicleControlsListModel is null ");
        }
    }

    /**
     * @brief Method for updating control option status value.
     * @param controlListItem : boolean status of selection.
     */

    private void onCameraViewChanged(ControlListItem controlListItem) {
        TraceLog.entryLog();
        TraceLog.log("onCameraViewChanged " + controlListItem.getStatus());
        TraceLog.exitLog();
    }

    /**
     * @brief Control option shortcut view is clicked
     * @param controlItem : clicked list item
     */
    private void onCameraViewSelectedForShortcut(ControlListItem controlItem) {
        TraceLog.log(Log.INFO, "onCameraViewSelectedForShortcut clciked", "STATUS" + controlItem);
        switch (controlItem.getControlId()) {
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadRearViewCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadSurroundViewCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadFwdFacingCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadAuxCameraOne();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadAuxCameraTwo();
                }
                break;

            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    TraceLog.log(Log.INFO, "Left mirror view enabled", "loadLeftMirrorView()");
                    mVehicleCameraView.loadLeftMirrorView();
                } else {
                    TraceLog.log(Log.WARN, "Left mirror view disabled", "loadLeftMirrorView() not called");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    TraceLog.log(Log.INFO, "Right mirror view enabled", "loadLeftMirrorView()");
                    mVehicleCameraView.loadRightMirrorView();
                } else {
                    TraceLog.log(Log.WARN, "Right mirror view disabled", "loadLeftMirrorView() not called");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadTrgCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadCargoCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.load360SurroundCamera();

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
                    mVehicleCameraView.load360SurroundCamera();

                } else {
                    TraceLog.log(Log.INFO, "Trailer 360 surround view camera", "Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.load360SurroundFrontCamera();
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
                    mVehicleCameraView.load360SurroundFrontCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                    .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                    == VehicleHmiConstants.DEFAULT_INT_VALUE)
                    && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)) {
                    mVehicleControlsListModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                        .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);

                } else {
                    TraceLog.log(Log.INFO, "Trailer 360 surround view camera front view",
                        "Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.load360SurroundRearCamera();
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
                    mVehicleCameraView.load360SurroundRearCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                    .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                    == VehicleHmiConstants.DEFAULT_INT_VALUE)
                    && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)) {
                    mVehicleControlsListModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                        .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);
                } else {
                    TraceLog.log(Log.INFO, "Trailer 360 surround view camera rear view", "Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.load360SurroundLeftCamera();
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
                    mVehicleCameraView.load360SurroundLeftCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                    .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                    == VehicleHmiConstants.DEFAULT_INT_VALUE)
                    && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)) {
                    mVehicleControlsListModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                        .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);

                } else {
                    TraceLog.log(Log.INFO, "Trailer 360 surround view camera left view", "Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.load360SurroundRightCamera();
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
                    mVehicleCameraView.load360SurroundRightCamera();
                } else if ((SystemSettingsInterfaceManager.getInstance()
                    .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                    == VehicleHmiConstants.DEFAULT_INT_VALUE)
                    && (controlItem.getStatus() == VehicleHmiConstants.ControlStatus.DISABLED)) {
                    mVehicleControlsListModel.setTrailerNotConnectedPopup(VsmServiceInterfaceConstants
                        .Kind.TRAILER_NOT_CONNECTED_POPUP, 0);

                } else {
                    TraceLog.log(Log.INFO, "Trailer 360 surround view camera right view", "Invalid status");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadTopPlusFrontCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadTopPlusRearCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadFrontCrossPathCamera();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                if (controlItem.getStatus() != VehicleHmiConstants.ControlStatus.DISABLED) {
                    mVehicleCameraView.loadRearCrossPathCamera();
                }
                break;
            default:
                TraceLog.log("Invalid item selection " + controlItem.getControlId());
        }
    }

    /**
     * @brief Method to add click Settings shortcut option click listener
     * @param settingsShortcutClickListener : Instance of SettingsShortcutClickListener
     */
    public void setSettingsShortcutClickListener(
            VehicleCameraFragment.SettingsShortcutClickListener settingsShortcutClickListener) {
        this.mSettingsShortcutClickListener = settingsShortcutClickListener;
    }
}
