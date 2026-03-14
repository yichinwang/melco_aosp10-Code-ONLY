/**
 * @file VehicleControlsInterfaceManager.java
 * @brief VehicleControlsInterfaceManager class binds with Control Service and interacts with its interfaces.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleControlsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut.VehicleControlsShortcutModel;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceInterface;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlOption;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlShortcutOption;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public class VehicleControlsInterfaceManager extends IVehicleControlsServiceListener.Stub
        implements ServiceConnection {
    /**
     * Instance variable for VehicleControlsInterfaceManager.
     */
    private static VehicleControlsInterfaceManager sInstance = new
            VehicleControlsInterfaceManager();

    /**
     * Instance of VehicleControlsProperty.
     */
    private VehicleControlsProperty mChangedControlsId;

    /**
     * Instance of VehicleControlsPropertyPool.
     */
    private VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * Instance of VehicleControlModel
     */
    private WeakReference<VehicleControlsModel> mVehicleControlsModelRef = null;


    private boolean mIsServiceConnected = false;

    /**
     * Instance of VehicleControlModel
     */
    private VehicleControlsShortcutModel mVehicleControlsShortcutModel;

    /**
     * Instance of VehicleTirePressureAlertModel.
     */
    private VehicleTirePressureAlertModel mVehicleTirePressureAlertModel;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of IVehicleControlsServiceInterface.
     */
    private IVehicleControlsServiceInterface mControlsServiceInterface = null;

    /**
     * @brief Constructor method
     */
    public VehicleControlsInterfaceManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mVehicleControlsPropertyPool = VehicleControlsPropertyPool.getInstance();
        if (mVehicleControlsPropertyPool != null) {
            mChangedControlsId = mVehicleControlsPropertyPool.getObservable(
                    VehicleHmiConstants.VEHICLE_CHANGED_CONTROLS_ID);
        }
    }

    /**
     * @brief To get the Instance of VehicleControlsInterfaceManager.
     * @return Instance of VehicleControlsInterfaceManager.
     */
    public static VehicleControlsInterfaceManager getInstance() {
        return sInstance;
    }

    /**
     * @brief Get Instance of VehicleControlsModel
     * @param vehicleControlsModel : Instance of VehicleControlsModel.
     */
    public void addMainModelNotifyListener(VehicleControlsModel vehicleControlsModel) {
        TraceLog.entryLog();
        mVehicleControlsModelRef = new WeakReference<>(vehicleControlsModel);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VCIM - initialized mVehicleControlsModelRef");
        TraceLog.exitLog();
    }

    /**
     * @brief Get Instance of VehicleControlsShortcutModel
     * @param vehicleControlsShortcutModel : Instance of VehicleControlsModel.
     */
    public void addShortcutControlsModelNotifyListener(VehicleControlsShortcutModel vehicleControlsShortcutModel) {
        TraceLog.entryLog();
        mVehicleControlsShortcutModel = vehicleControlsShortcutModel;
        TraceLog.exitLog();
    }

    /**
     * @brief Get Instance of VehicleTirePressureAlertModel.
     * @param tirePressureAlertModel : Instance of VehicleTirePressureAlertModel.
     */
    public void addTirePressureAlertModelNotifyListener(VehicleTirePressureAlertModel tirePressureAlertModel) {
        TraceLog.entryLog();
        mVehicleTirePressureAlertModel = tirePressureAlertModel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the controls option list.
     * @param propertyName : int - control id.
     * @param propertyValue : int - control option value.
     */
    public void setStatus(int propertyName, int propertyValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "setStatus controlId and controlValue is "
                        + String.valueOf(propertyName)
                        + "   " + String.valueOf(propertyValue));
        if (mControlsServiceInterface != null) {
            try {
                switch (propertyName) {
                    case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:
                        TraceLog.log("EC_MIRROR_STATUS:value " + propertyValue);
                        mControlsServiceInterface.setEcMirrorStatus(propertyValue);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP:
                        mControlsServiceInterface.setPowerSideStepStatus(propertyValue);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST:
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "VEHICLE_CONTROLS_THIRD_ROW_HEADREST:value " + propertyValue);
                        mControlsServiceInterface.setThirdRowHeadRestStatus(propertyValue);
                        break;
                    case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE:
                        mControlsServiceInterface.setBedLoweringModeStatus(propertyValue);
                        break;
                    case VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT:
                        mControlsServiceInterface.setStatus(propertyName, propertyValue);
                        break;
                    case VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CLOSE:
                        mControlsServiceInterface.setStatus(propertyName, propertyValue);
                        break;
                    default:
                        log(" Property Name not valid");
                        break;
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setStatus", e);
            }
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "VCIM setStatus mControlsServiceInterface is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set camera favorite status.
     * @param propertyName : int - control id.
     * @param favoriteStatus : boolean - favoriteStatus.
     */
    public void setCameraFavoriteStatus(int propertyName, boolean favoriteStatus) {
        TraceLog.entryLog();
        if (mControlsServiceInterface != null) {
            try {
                mControlsServiceInterface.setCameraFavoriteStatus(propertyName, favoriteStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setStatus", e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the control option availability status.
     * @param propertyName : int - control id.
     * @return availability status value corresponding to requested property.
     */
    public int getAvailabilityStatus(int propertyName) {
        return VehicleHmiConstants.ControlAvailablityStatus.ON;
    }

    /**
     * This method is for to get the camera status
     * @return boolean value regarding camera availability
     */
    public boolean getCameraAvailabilityStatus() {
        int propertyValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,  " propertyValue : " + propertyValue);
        return false;
    }

    /**
     * @brief Method to set the tire pressure value.
     * @param tirePressureValue : front and rear axle tire pressure values
     */
    public void setTirePressureValue(TirePressureValue tirePressureValue, boolean saveToDb) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "setTirePressureValue is  front : " + tirePressureValue.getFrontAxle()
                        + " rear : " + tirePressureValue.getRearAxle());
        if (mControlsServiceInterface != null) {
            try {
                mControlsServiceInterface.setTirePressureValue(tirePressureValue, saveToDb);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(" Exception in setting Tire Pressure values", exception);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to save the short cut data.
     * @param controlId : Control Id item
     * @param widgetId : Widget Id of Added shortCut
     */
    public void saveShortCut(int controlId, int widgetId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Control Id is  : " + controlId
                + " widget Id : " + widgetId);
        if (mControlsServiceInterface != null) {
            try {
                mControlsServiceInterface.saveShortCut(controlId, widgetId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(" Exception in saving short cut data", exception);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to delete a shortcut.
     * @param controlId : Control Id item
     * @param widgetId : Widget Id of Added shortCut
     */
    public void deleteShortCut(int controlId, int widgetId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "Control Id is  : " + controlId
                        + " widget Id : " + widgetId);
        if (mControlsServiceInterface != null) {
            try {
                mControlsServiceInterface.deleteShortCut(controlId, widgetId);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(" Exception in saving short cut data", exception);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to check shortcut is saved for current profile.
     * @param controlId : Control Id of item
     */
    public boolean isShortcutSavedForCurrentProfile(int controlId) {
        entryLog();
        boolean isAvailable = false;
        if (mControlsServiceInterface != null) {
            try {
                isAvailable = mControlsServiceInterface.isShortcutSavedForCurrentProfile(controlId);
                TraceLog.log(Log.INFO, "VCIM", "controlid " + controlId + " available "
                    + isAvailable);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(" Exception in checking short cut data", exception);
            }
        } else {
            TraceLog.log(Log.INFO, "VehicleControlsInterfaceManager",
                "mControlsServiceInterface is null");
        }
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_IS_SHORTCUT_SAVED_FOR_CURRENT_PROFILE,
                "controlid  : " + controlId + " available : " + isAvailable);
        exitLog();
        return isAvailable;
    }

    /**
     * @brief Method to set the tire pressure value.
     * @param index : Preset mIndex
     */
    public void deleteTirePressureValue(int index) {
        TraceLog.entryLog();
        if (mControlsServiceInterface != null) {
            try {
                mControlsServiceInterface.deleteTirePressureValue(index);
            } catch (RemoteException exception) {
                TraceLog.exceptionLog(" Exception in deleting Tire Pressure values", exception);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the control option status.
     * @param propertyName : int - control id.
     * @return value corresponding to requested property.
     */
    public int getStatus(int propertyName) {
        int status = VehicleHmiConstants.ControlsTabStatus.AVAILABLE;
        if (mControlsServiceInterface != null) {
            try {
                status = mControlsServiceInterface.getStatus(propertyName);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getStatus", e);
            }
        }

        TraceLog.log(Log.INFO, "VehicleControlsInterfaceManager",
                "propertyName " + propertyName + "status " + status);
        return status;
    }

    /**
     * @brief Method to get the camera available controls list.
     * @return list of available control options.
     */
    public List<VehicleControlOption> getCameraAvailableControls(int settingsId) {
        entryLog();
        List<VehicleControlOption> vehicleControlOptions = null;
        if (mControlsServiceInterface != null) {
            try {
                vehicleControlOptions = mControlsServiceInterface.getAvailableCameraListOptions(settingsId);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getAvailableControls", e);
            }
            exitLog();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "mControlsServiceInterface is NULL ");
        }
        return vehicleControlOptions;
    }

    /**
     * @brief Method to get the available controls list.
     * @return list of available control options.
     */
    public List<VehicleControlOption> getAvailableControls() {
        entryLog();
        List<VehicleControlOption> vehicleControlOptions = new ArrayList<>();
        if (mControlsServiceInterface != null) {
            try {
                vehicleControlOptions = mControlsServiceInterface.getAvailableControlOptions();
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Vehicle Control list from service "
                        + vehicleControlOptions.size());
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getAvailableControls", e);
            }
            exitLog();
        }
        return vehicleControlOptions;
    }

    /**
     * @brief Method to get the available controls list.
     * @return list of available control options.
     */
    public List<VehicleControlOption> getAvailableCameras() {
        entryLog();
        List<VehicleControlOption> vehicleCameraOptions = null;
        if (mControlsServiceInterface != null) {
            /* try {
                vehicleCameraOptions = mControlsServiceInterface.getAvailableCameraOptions();
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Vehicle Control list from service "
                        + vehicleCameraOptions.size());
             } catch (RemoteException e) {
                TraceLog.log(" Exception in getting Available Controls");
                TraceLog.exceptionLog("getAvailableControls", e);
                }*/
            exitLog();
        }
        return vehicleCameraOptions;
    }

    /**
     * This method is used to get camera tab availability status.
     * @return boolean: Return camera tab availability status.
     */
    public boolean getCameraTabAvailabilityStatus() {
        boolean cameraAvialabilityStatus = true;
        try {
            if (mControlsServiceInterface != null) {
                cameraAvialabilityStatus = mControlsServiceInterface.getCameraTabAvailability();
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
        }
        return cameraAvialabilityStatus;
    }

    /**
     * @brief Method to get the available shortcut controls list.
     * @return list of available shortcut control options.
     */
    public List<VehicleControlShortcutOption> getAvailableShortcutControls() {
        entryLog();
        List<VehicleControlShortcutOption> vehicleShortcutControlOptions = null;
        if (mControlsServiceInterface != null) {
            try {
                vehicleShortcutControlOptions = mControlsServiceInterface.getAvailableShortcutControlOptions();
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Vehicle Shortcut Control list from service "
                        + vehicleShortcutControlOptions.size());
            } catch (RemoteException e) {
                TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
            }
            exitLog();
        }
        return vehicleShortcutControlOptions;
    }

    /**
     * @brief Method to get the List of Placard Tire Pressure values.
     * @return list of tire pressure values.
     */
    public List<PlacardTirePressure> getSavedPlacardTirePressureList() {

        List<PlacardTirePressure> placardTirePressures = null;
        if (mControlsServiceInterface != null) {
            try {
                placardTirePressures = mControlsServiceInterface.getUserPlacardTirePressure();
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Error in get Saved Placad Tire", remoteException);
            }
        }
        return placardTirePressures;
    }

    /**
     * @brief Method to get the value of Placard Tire Pressure value.
     * @return tire pressure values.
     */
    public PlacardTirePressure getPlacardTirePressure() {

        PlacardTirePressure placardTirePressure = null;
        if (mControlsServiceInterface != null) {
            try {
                placardTirePressure = mControlsServiceInterface.getPlacardTirePressure();
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Error in get Saved Placad Tire Pressure", remoteException);
            }
        }
        return placardTirePressure;
    }

    /**
     * Method to Bind with vehicle service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context, int mode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mControlsServiceInterface bindService"
                + mControlsServiceInterface);
        if (mControlsServiceInterface == null) {
            Intent controlsServiceIntent = new Intent();
            controlsServiceIntent.setClassName(VehicleControlServiceInterfaceConstants.CONTROLS_SERVICE_PACKAGE_NAME,
                    VehicleControlServiceInterfaceConstants.CONTROLS_SERVICE_PACKAGE_NAME
                            + VehicleControlServiceInterfaceConstants.CONTROLS_SERVICE_CLASS_NAME);
            controlsServiceIntent.putExtra(VehicleHmiConstants.BINDER_TYPE,
                    VehicleHmiConstants.DEFAULT_INT_VALUE);

            if (context.getApplicationContext().bindService(controlsServiceIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Controls Service Binding Successful");
            }
        } else {
            if (mVehicleControlsModelRef != null && mVehicleControlsModelRef.get() != null
                    && mode == VehicleHmiConstants.ControlBindMode.CONTROL) {
                mVehicleControlsModelRef.get().onControlServiceConnected();
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "mVehicleControlsModel is  NULL");

            }
            if (mVehicleControlsShortcutModel != null && mode == VehicleHmiConstants.ControlBindMode.CONTROL_SHORTCUT) {
                mVehicleControlsShortcutModel.onControlServiceConnected(context);
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "mVehicleControlsModel is  null");
            }

            if (mVehicleTirePressureAlertModel != null && mode == VehicleHmiConstants.ControlBindMode.STFA) {
                mVehicleTirePressureAlertModel.onControlServiceConnected();
            }
        }
        mIsServiceConnected = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when service is connected.
     * @param name : Component name.
     * @param service : Service object.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        entryLog();
        mControlsServiceInterface = IVehicleControlsServiceInterface.Stub.asInterface(service);
        TraceLog.log(Log.INFO, "VehicleControlImnterfaceManager",  "onServiceConnected()");
        if (mVehicleControlsModelRef != null && mVehicleControlsModelRef.get() != null) {
            mVehicleControlsModelRef.get().onControlServiceConnected();
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, " mVehicleControlsModel not connected ");

        }
        if (mVehicleControlsShortcutModel != null) {
            mVehicleControlsShortcutModel.onControlServiceConnected();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " mVehicleControlsShortcutModel not connected ");

        }

        if (mVehicleTirePressureAlertModel != null) {
            mVehicleTirePressureAlertModel.onControlServiceConnected();
        }

        try {
            if (mControlsServiceInterface != null) {
                mControlsServiceInterface.subscribe(this);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("onServiceConnected", remoteException);
        }
        exitLog();
    }

    /**
     * @brief Method invoked when service is disconnected.
     * @param name : Component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        entryLog();

        if (mControlsServiceInterface != null) {
            try {
                mControlsServiceInterface.unsubscribe(this);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("onServiceDisconnected", remoteException);
            }
        }
        mControlsServiceInterface = null;
        mVehicleControlsShortcutModel = null;
        exitLog();
    }

    /**
     * Method to unbind with vehicle service.
     * @param context : Context type.
     */
    public void unbindService(Context context) {
        if (mIsServiceConnected && mControlsServiceInterface != null) {
            try {
                context.unbindService(this);
                mControlsServiceInterface = null;
                mIsServiceConnected = false;
                mVehicleControlsShortcutModel = null;
            } catch (IllegalArgumentException e) {
                TraceLog.log("unbindService Service IllegalArgumentException" + e);
            } catch (RuntimeException e) {
                TraceLog.log(" unbindService Service RuntimeException" + e);
            }

        }
    }

    /**
     * @brief : This method is used to get controlservice interface status
     * @return boolean: Returns mControlsServiceInterface is null or not.
     */
    public boolean isControlServiceInterfaceNull() {
        return (null == mControlsServiceInterface) ? true : false;
    }

    /**
     * @param value : EC Mirror status.
     * @brief This interface notifies the change in Ec Mirror status.
     */
    @Override
    public void notifyEcMirrorStatus(int value) throws RemoteException {
        notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS, value);
    }

    /**
     * @param status : headrest 3rd row status.
     * @brief This interface notifies the change in headrest 3rd row status.
     */
    @Override
    public void notifyThirdrowHeadRestStatus(int status) throws RemoteException {
        notifyPropertyStatus(VsmServiceInterfaceConstants.Kind
                .VEHICLE_CONTROLS_THIRD_ROW_HEADREST, status);
    }

    /**
     * @brief This interface notifies the change in EC Mirror working condition.
     * @param value : Value for Ec Mirror working condition status.
     */
    @Override
    public void notifyEcMirrorWorkingCondition(boolean value) throws RemoteException {

    }

    /**
     * @brief This interface notifies the change in all camera  working condition.
     * @param value : Value for Ec Mirror working condition status.
     */
    @Override
    public void notifyCameraWorkingCondition(int value) throws RemoteException {
        if (VsmServiceInterfaceManager.getInstance().getCameraTabAvailabilityStatus()) {
            TraceLog.log(Log.WARN, "Camera", "Notify camera working condition status:" + value);
            notifyPropertyStatus(VsmServiceInterfaceConstants
                    .Kind.CAMERA_TAB_PRESENCE_CAMERA_WORKING_CONDITION_CHANGE, value);
        } else {
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind
                .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind
                .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind
                .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind
                .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind
                .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW, value);
            notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_BACKUP_CAMERA, value);

        }
    }

    /**
     * @brief Notify Trailer connection status
     * @param value : Value for Connection status.
     */
    public void notifyTrailerWorkingCondition(int propertyName, int value, Context context) throws RemoteException {
        int status = VehicleHmiConstants.DEFAULT_INT_VALUE;
        int workingCondition = getStatus(VsmServiceInterfaceConstants.Kind
                .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION);
        if (propertyName == SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS
                && value == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            int programStatus = SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS);
            if (programStatus == value && workingCondition == value) {
                status = VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            }

        } else if (propertyName == SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS
                && value == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            int connectionStatus = SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS);
            if (connectionStatus == value && workingCondition == value) {
                status = VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            }
        } else {
            TraceLog.log(Log.WARN, "Trailer_360", "Trailer Status is default int value:" + value);
        }
        if (mVehicleControlsShortcutModel == null) {
            mVehicleControlsShortcutModel = new VehicleControlsShortcutModel();
            mVehicleControlsShortcutModel.initializeService(context);
        }
        notifyPropertyStatus(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA, status);
        notifyPropertyStatus(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW, status);
        notifyPropertyStatus(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW, status);
        notifyPropertyStatus(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW, status);
        notifyPropertyStatus(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW, status);

        if (mVehicleControlsShortcutModel != null) {
            mVehicleControlsShortcutModel.notifyControlsPropertyChange(status, VsmServiceInterfaceConstants
                    .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA);
            mVehicleControlsShortcutModel.notifyControlsPropertyChange(status, VsmServiceInterfaceConstants
                    .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW);
            mVehicleControlsShortcutModel.notifyControlsPropertyChange(status, VsmServiceInterfaceConstants
                    .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW);
            mVehicleControlsShortcutModel.notifyControlsPropertyChange(status, VsmServiceInterfaceConstants
                    .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW);
            mVehicleControlsShortcutModel.notifyControlsPropertyChange(status, VsmServiceInterfaceConstants
                    .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW);
        } else {
            Log.d("notifyTrailerWorkingCondition ", "mVehicleControlsShortcutModel is null");
        }

    }


    /**
     * @brief This interface notifies the placard tire pressure changes.
     * @param index : mIndex value.
     * @param pressure : PlacardTirePressure.
     */
    @Override
    public void notifyPlacardTirePressure(int index, PlacardTirePressure pressure) throws RemoteException {
        if (null != pressure) {
            switch (index) {
                case VsmServiceInterfaceConstants.INVALID_VALUE:
                    notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE,
                            pressure.getFrontAxle());
                    notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE,
                            pressure.getRearAxle());
                    break;
                case VsmServiceInterfaceConstants.PresetIndex.PRESET_1:
                    notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1,
                            pressure.getFrontAxle());
                    notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1,
                            pressure.getRearAxle());
                    break;
                case VsmServiceInterfaceConstants.PresetIndex.PRESET_2:
                    notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2,
                            pressure.getFrontAxle());
                    notifyPropertyStatus(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2,
                            pressure.getRearAxle());
                    break;
                default:
                    TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Invalid mIndex");
                    break;
            }
        }
    }

    /**
     * @brief This interface notifies the tire pressure working condition.
     * @param value : working condition.
     */
    @Override
    public void notifyWorkingCondition(int kind, int value) throws RemoteException {
        notifyPropertyStatus(kind, value);
    }

    /**
     * @param value : Value for working condition status.
     * @brief This interface notifies the change in working condition of STFA.
     */
    @Override
    public void notifyTirePressureWorkingCondition(int value) throws RemoteException {
        //Logic handled in App drawer implementation
    }

    /**
     * @param kind  : Feature kind to be notified
     * @param value : Status value
     * @brief This interface notifies the change in status.
     */
    @Override
    public void notifyStatus(int kind, int value) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Status notifying for "
                + kind + "For the status : " + value);
        if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION) {
            kind = VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST;
            VehicleControlsProperty controlsProperty = VehicleControlsPropertyPool.getInstance()
                    .getObservable(kind);
            if (controlsProperty != null) {
                VehicleControlsPropertyPool.getInstance().updatePropertyList(kind, value);
                controlsProperty.setData(value);
                mChangedControlsId.setData(kind);
            }
        } else if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
            VehicleControlsProperty controlsProperty = VehicleControlsPropertyPool.getInstance()
                    .getObservable(kind);
            if (controlsProperty != null) {
                VehicleControlsPropertyPool.getInstance().updateThirdRowHeadRestSelectionState(kind, value);
                controlsProperty.setData(value);
                mChangedControlsId.setData(kind);
            }
        } else if (kind == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CONFIRM) {
            if (null != mChangedControlsId) {
                mChangedControlsId.setPropertyType(value);
                mChangedControlsId.setData(kind);
            }
        } else if (kind == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT) {
            if (null != mChangedControlsId) {
                mChangedControlsId.setData(kind);
            }
        } else {
            TraceLog.log(VehicleHmiConstants.TAG, "Status notifying for "
                    + kind + "notifyStatus " + value);
            VehicleControlsProperty controlsProperty = VehicleControlsPropertyPool.getInstance()
                    .getObservable(kind);
            if (controlsProperty != null) {
                controlsProperty.setData(value);
                VehicleControlsPropertyPool.getInstance().updatePropertyList(kind, value);
                mChangedControlsId.setData(kind);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Vehicle Controls Property Not Found");
            }
        }
    }


    /**
     * @brief Method to update Property pool according to the given propertyType with
     *        corresponding value.
     * @param propertyType Type of Climate property
     * @param status Status of the property
     */
    private void notifyPropertyStatus(int propertyType, int status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Status notifying for "
                + propertyType + "For the status : " + status);
        if (propertyType == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION) {
            propertyType = VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST;
            VehicleControlsProperty controlsProperty = VehicleControlsPropertyPool.getInstance()
                    .getObservable(propertyType);
            if (controlsProperty != null) {
                VehicleControlsPropertyPool.getInstance().updatePropertyList(propertyType, status);
                controlsProperty.setData(status);
                mChangedControlsId.setData(propertyType);
            }
        } else {
            VehicleControlsProperty controlsProperty = VehicleControlsPropertyPool.getInstance()
                    .getObservable(propertyType);
            if (controlsProperty != null) {
                VehicleControlsPropertyPool.getInstance().updatePropertyList(propertyType, status);
                controlsProperty.setData(status);
                mChangedControlsId.setData(propertyType);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Vehicle Controls Property Not Found");
            }
        }
    }

    /**
     * @brief Method to remove shortcuts.
     * @param shortcutId : id of shortcut
     */
    public void removeShortcut(String shortcutId) {
        TraceLog.entryLog();
        if (mControlsServiceInterface != null) {
            try {
                mControlsServiceInterface.removeShortcut(shortcutId);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
            }
        } else {
            TraceLog.log(" Control service interface is null ");
        }
    }



}
