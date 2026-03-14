/**
 * @file VehicleControlServiceManager.java
 * @brief VehicleControlServiceManager class provides all functionality related to VehicleControlService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice;

import static android.content.Context.MODE_PRIVATE;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.ACK_TIMEOUT_CAMERA_WORKING_CONDITION;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;
import static com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants.CAMERA_LAUNCH_MODE;
import static com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME;
import static com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants.REAR_VIEW_CAMERA_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.PresetIndex.PRESET_1;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.PresetIndex.PRESET_2;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.controlinterfacehandler.ControlNotificationManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlsValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.TirePressureValue;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlOption;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlShortcutOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief VehicleControlServiceManager class provides all functionality related to VehicleControlService.
 */
public class VehicleControlServiceManager implements IVehicleControlsServiceManager,
    IVehicleControlsDataChangeNotify {

    /**
     * Constant for Message value
     */
    private static final String VALUE = "value";

    /**
     * Constant for Message Handler is null
     */
    private static final String HANDLER_NULL = "Handler is null";

    /**
     * Constant for Message status
     */
    private static final String STATUS = "status";

    /**
     * Instance of VehicleControlServiceManager
     */
    private static VehicleControlServiceManager sVehicleControlServiceManager;

    /**
     * sLockObj is an instance of Object.
     */
    private static Object sLockObj = new Object();

    private static int sShortcutWidgetId = VehicleServiceConstants.INITIAL_VALUE;

    /**
     * mCallbacks is an instance of RemoteCallbackList
     */
    private final RemoteCallbackList<IVehicleControlsServiceListener> mCallbacks =
        new RemoteCallbackList<>();

    /**
     * mPropertyCallBackHashMap is an instance of RemoteCallbackList
     */
    private final HashMap<Integer, RemoteCallbackList> mPropertyCallBackHashMap = new HashMap<Integer,
        RemoteCallbackList>();

    /**
     * List to hold available control shortcuts
     */
    private ArrayList<VehicleControlShortcutOption> mControlShortcutList = new ArrayList<>();

    /**
     * Instance of ControlsNotificationHandler.
     */
    private ControlsNotificationHandler mHandler
        = new ControlsNotificationHandler();

    /**
     * Member variable to hold the instance of VehicleControlsFormatter.
     */
    private VehicleControlsFormatter mVehicleControlsFormatter;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    private Context mContext;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value of Hvac Features.
     */
    private ConcurrentHashMap<Integer, Integer> mControlFunctionValueMap = VehicleControlsValue.getInstance()
        .getControlValue();

    private CameraWorkingConditionTimer mCameraWorkingConditionTimer
        = new CameraWorkingConditionTimer(ACK_TIMEOUT_CAMERA_WORKING_CONDITION);


    /**
     * Default constructor
     */
    private VehicleControlServiceManager() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mVehicleControlsFormatter = new VehicleControlsFormatter();
        subscribeControlsDataChangeListener();
        exitLog();
    }

    /**
     * @brief subscribe Controls Data Change Listner
     */
    private void subscribeControlsDataChangeListener() {
        mVehicleControlsFormatter.subscribeControlsDataChangeListener(this);
    }

    /**
     * @return instance of VehicleControlServiceManager
     * @brief Get instance of VehicleControlServiceManager
     */
    public static VehicleControlServiceManager getInstance() {
        TraceLog.entryLog();
        if (sVehicleControlServiceManager == null) {
            synchronized (VehicleControlServiceManager.class) {
                sVehicleControlServiceManager = new VehicleControlServiceManager();
            }
        }
        TraceLog.exitLog();
        return sVehicleControlServiceManager;
    }

    /**
     * Member variable to hold the instance of Timer used to notify Tire Fill assist value
     */
    public class CameraWorkingConditionTimer extends Timer {
        Message mMessage;

        public CameraWorkingConditionTimer(long timeOut) {
            super(timeOut);
        }

        public void setMessageData(Message message) {
            this.mMessage = message;
        }

        @Override
        public void onTimerStart() {
            entryLog();
            TraceLog.log(Log.INFO, "Camera Working condition", "mCameraWorkingConditionTimer started ");
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            TraceLog.log(Log.INFO, "Camera Working condition", "mCameraWorkingConditionTimer stopped ");
            if (mHandler != null) {
                mHandler.setCallbackListener(mCallbacks);
                mHandler.sendMessage(mMessage);
            } else {
                log(Log.INFO, VehicleControlServiceConstants.TAG, HANDLER_NULL);
            }
            stop();
            exitLog();
        }
    }

    /**
     * @param context : Context
     * @brief Method to set application context.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        if (context != null) {
            mContext = context;
            mVehicleControlsFormatter.setContext(context);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, "Context is null");
        }
        exitLog();
    }

    /**
     * @param controlsServiceListener : Instance of IVehicleControlsServiceListener.
     * @brief This method subscribes the listener of IVehicleControlsServiceListener.
     */
    @Override
    public void subscribe(IVehicleControlsServiceListener controlsServiceListener) {
        entryLog();
        if (controlsServiceListener != null) {
            mCallbacks.register(controlsServiceListener);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, "Invalid controlsServiceListener");
        }
        exitLog();
    }

    /**
     * @param controlsServiceListener : Instance of IVehicleControlsServiceListener.
     * @brief This method subscribes the listener of IVehicleControlsServiceListener.
     */
    @Override
    public void unsubscribe(IVehicleControlsServiceListener controlsServiceListener) {
        entryLog();
        if (controlsServiceListener != null) {
            mCallbacks.unregister(controlsServiceListener);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, "Invalid controlsServiceListener");
        }
        exitLog();
    }

    /**
     * @param propertyKind           : Instance of propertyKind.
     * @param controlServiceListener : Instance of IVehicleControlsServiceListener.
     * @brief Method subscribes the listener of IVehicleControlsServiceListener.
     */
    public void subscribeControlServiceListener(int propertyKind,
                                                IVehicleControlsServiceListener controlServiceListener) {
        entryLog();
        if (propertyKind > VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE) {
            int hashMapKey = propertyKind;
            if (mPropertyCallBackHashMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mPropertyCallBackHashMap.get(hashMapKey);
                remoteCallbackList.register(controlServiceListener);
                mPropertyCallBackHashMap.put(hashMapKey, remoteCallbackList);
            } else {
                RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = new
                    RemoteCallbackList<IVehicleControlsServiceListener>();
                remoteCallbackList.register(controlServiceListener);
                mPropertyCallBackHashMap.put(hashMapKey, remoteCallbackList);
            }

        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, "Invalid feature id");
        }
        exitLog();
    }

    /**
     * @param propertyKind            : Instance of propertyKind.
     * @param controlsServiceListener : Instance of IVehicleControlsServiceListener.
     * @brief Method unsubscribes the listener of IVehicleControlsServiceListener.
     */
    public void unsubscribeControlServiceListener(int propertyKind,
                                                  IVehicleControlsServiceListener controlsServiceListener) {
        entryLog();
        if (propertyKind > VehicleControlServiceInterfaceConstants.DEFAULT_SETTING_VALUE) {

            int hashMapKey = propertyKind;

            if (mPropertyCallBackHashMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mPropertyCallBackHashMap.get(hashMapKey);
                remoteCallbackList.unregister(controlsServiceListener);

                int listenerNumber;
                synchronized (sLockObj) {
                    listenerNumber = remoteCallbackList.beginBroadcast();
                    remoteCallbackList.finishBroadcast();
                }

                if (listenerNumber != 0) {
                    mPropertyCallBackHashMap.put(hashMapKey, remoteCallbackList);
                } else {
                    mPropertyCallBackHashMap.remove(hashMapKey);
                }

            } else {
                log(Log.INFO, VehicleControlServiceConstants.TAG, "Value not Found in HashMap");
            }
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, "Invalid feature id");
        }
        exitLog();
    }

    /**
     * @return float : Value for Mirror status.
     * @brief This method provides value for EC Mirror status.
     */
    @Override
    public int getEcMirrorStatus() {
        int value = VehicleControlServiceInterfaceConstants.INVALID_VALUE;
        entryLog();
        if (mControlFunctionValueMap.containsKey(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS)) {
            value = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "EC Mirror status not found in map");
        }
        exitLog();
        return value;
    }

    /**
     * @param status           : Value for EC Mirror status
     * @param isCalledFromApps : Variable to denote the request is from VehicleHMI or Apps
     * @brief This interface provides sets the value for EC Mirror status.
     */
    @Override
    public void setEcMirrorStatus(int status, boolean isCalledFromApps) {
        entryLog();
        mVehicleControlsFormatter.setEcMirrorStatus(status);

        if (isCalledFromApps) {
            notifyEcMirrorStatus(status);
        }

        exitLog();
    }

    /**
     * @return float : Value of Bed Lowering Mode status.
     * @brief This method provides value of Bed Lowering Mode status.
     */
    @Override
    public int getBedLoweringModeStatus() {
        int value = VehicleControlServiceInterfaceConstants.INVALID_VALUE;
        entryLog();
        if (mControlFunctionValueMap.containsKey(
            VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE)) {
            value = mControlFunctionValueMap.get(
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "Bed Lowering Mode status not found in map" + value);
        }
        exitLog();
        return value;
    }

    /**
     * @param status : Value for Bed Lowering Mode status
     * @brief This interface sets the value for Bed Lowering Mode status.
     */
    @Override
    public void setBedLoweringModeStatus(int status) {
        entryLog();
        notifyBedLoweringModeStatus(status);
        mVehicleControlsFormatter.setBedLoweringModeStatus(status);
        exitLog();
    }

    /**
     * @param status : Value for Power Side Step status
     * @brief This interface sets the value for Power Side Step status.
     */
    @Override
    public void setPowerSideStepStatus(int status) {
        entryLog();
        mVehicleControlsFormatter.setPowerSideStepStatus(status, false);
        exitLog();
    }

    /**
     * @param status : Value for Power Side Step status
     * @brief This interface sets the value for Third row headrest status.
     */
    @Override
    public void setThirdRowHeadRestStatus(int status) {
        TraceLog.log("setThirdRowHeadRestStatus " + status);
        if (mUtil.isPNetArchitecture()) {
            mVehicleControlsFormatter.setThirdRowHeadRestStatus(status, false);
        } else {
            mVehicleControlsFormatter.setThirdRowHeadRestStatus(status);
        }
        exitLog();
    }

    /**
     * @param controlId : controlId
     * @param favStatus : favStatus
     * @brief This interface sets camera favorite status.
     */
    @Override
    public void setCameraFavoriteStatus(int controlId, boolean favStatus) {
        TraceLog.log("controlId " + controlId);
        TraceLog.log("favStatus " + favStatus);
        mVehicleControlsFormatter.setCameraFavoriteStatus(controlId, favStatus);
        exitLog();
    }

    /**
     * @return status : Value for Mirror status working condition.
     * @brief This interface provides working condition value for EC Mirror status.
     */
    @Override
    public boolean getEcMirrorWorkingCondition() {
        entryLog();
        exitLog();
        return true;
    }

    /**
     * @param values   : Front & Rear axle values.
     * @param saveToDb : saveToDb
     * @brief This interface is to set front & rear axle pressure values.
     */
    @Override
    public void setTirePressureValue(TirePressureValue values, boolean saveToDb) {
        entryLog();
        int index = mVehicleControlsFormatter.setTirePressureValue(values, saveToDb);
        PlacardTirePressure placardTirePressure = new PlacardTirePressure(
            values.getFrontAxle(), values.getRearAxle());
        notifyPlacardTirePressure(index, placardTirePressure);
        exitLog();
    }

    /**
     * @brief Method to check shortcut is saved for current profile.
     * @param controlId : Control Id of item
     */
    @Override
    public boolean isShortcutSavedForCurrentProfile(int controlId) {
        entryLog();
        exitLog();
        return mVehicleControlsFormatter.isShortcutSavedForCurrentProfile(controlId);
    }

    /**
     * @param controlId : control Id of item.
     * @param widgetId  : widgetId of shortCut
     * @brief This interface is to set controlId and widgetId values.
     */
    @Override
    public void saveShortCut(int controlId, int widgetId) {
        entryLog();
        mControlFunctionValueMap.put(controlId, widgetId);
        mVehicleControlsFormatter.saveShortCut(controlId, widgetId);
        updateWidgetId(controlId, widgetId);
        exitLog();
    }

    /**
     * @param controlId : control Id of shortCut
     * @param widgetId  : widgetId of shortCut
     * @brief This method is to update the shortcut list with widget Id.
     */
    private void updateWidgetId(int controlId, int widgetId) {
        if (mControlShortcutList != null && !mControlShortcutList.isEmpty()) {
            for (int i = 0; i < mControlShortcutList.size(); i++) {
                VehicleControlShortcutOption option = mControlShortcutList.get(i);
                if (option != null && option.getControlId() == controlId) {
                    mControlShortcutList.get(i).setWidgetId(widgetId);
                }
            }
        }
    }

    /**
     * @param widgetIdList : widgetId of shortCut
     * @brief This interface is to delete the shortcut.
     */
    @Override
    public void deleteShortCut(int[] widgetIdList) {
        entryLog();

        if (mControlShortcutList == null || mControlShortcutList.isEmpty()) {
            getShortcutControlFunctions();
        }
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "ControlShortcutList size"
            + mControlShortcutList.size());

        for (VehicleControlShortcutOption shortcutOption : mControlShortcutList) {
            for (int widgetId : widgetIdList) {
                if (shortcutOption != null && shortcutOption.getWidgetId() == widgetId) {
                    mVehicleControlsFormatter.deleteShortCut(shortcutOption.getControlId());
                    shortcutOption.setWidgetId(VehicleControlServiceInterfaceConstants.INVALID_VALUE);
                }
            }
        }
        exitLog();
    }

    /**
     * @param widgetIdList : array of widgetId of shortCut
     * @brief This interface used to update the shortcutlist.
     */
    @Override
    public void updateShortcuts(int[] widgetIdList) {

        if (mContext != null) {
            if (mControlShortcutList == null || mControlShortcutList.isEmpty()) {
                getShortcutControlFunctions();
            }

            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "updateShortcuts " + widgetIdList.length);
            Intent intent = new Intent(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
            intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_UPDATE_ACTION,
                VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_LIST);
            intent.putParcelableArrayListExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_LIST, mControlShortcutList);
            intent.putExtra(VsmServiceInterfaceConstants.KEY_WIDGET_IDS, widgetIdList);
            mContext.sendBroadcast(intent);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "Context is null in updateShortcut Controls list ");
        }

        exitLog();

    }


    /**
     * @param index : index of Preset.
     * @brief This interface provides front & rear axle pressure values.
     */
    @Override
    public void deleteTirePressureValue(int index) {
        entryLog();
        PlacardTirePressure placardTirePressure = mVehicleControlsFormatter.deleteTirePressureValue(index);
        notifyPlacardTirePressure(index, placardTirePressure);
        if (index == PRESET_1) {
            mControlFunctionValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1,
                VsmServiceInterfaceConstants.INVALID_VALUE);
            mControlFunctionValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1,
                VsmServiceInterfaceConstants.INVALID_VALUE);
        } else if (index == PRESET_2) {
            mControlFunctionValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2,
                VsmServiceInterfaceConstants.INVALID_VALUE);
            mControlFunctionValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2,
                VsmServiceInterfaceConstants.INVALID_VALUE);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "TIRE PRESSURE, VALUE :" + index);
        }
        exitLog();
    }

    /**
     * @return PlacardTirePressure : front/rear axle values.
     * @brief This interface to get front & rear axle tire pressure value.
     */
    @Override
    public List<PlacardTirePressure> getUserPlacardTirePressure() {
        entryLog();
        List<PlacardTirePressure> placardTirePressures = initialPressureList();
        if (mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1)
            != VsmServiceInterfaceConstants.INVALID_VALUE
            || mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1)
            != VsmServiceInterfaceConstants.INVALID_VALUE) {
            placardTirePressures.get(PRESET_1).setFrontAxle(mControlFunctionValueMap.get(VsmServiceInterfaceConstants
                .Kind.TIRE_PRESSURE_FRONT_AXLE_1));
            placardTirePressures.get(PRESET_1).setRearAxle(mControlFunctionValueMap.get(VsmServiceInterfaceConstants
                .Kind.TIRE_PRESSURE_REAR_AXLE_1));
        }
        if (mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2)
            != VsmServiceInterfaceConstants.INVALID_VALUE
            || mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2)
            != VsmServiceInterfaceConstants.INVALID_VALUE) {
            placardTirePressures.get(PRESET_2).setFrontAxle(mControlFunctionValueMap.get(VsmServiceInterfaceConstants
                .Kind.TIRE_PRESSURE_FRONT_AXLE_2));
            placardTirePressures.get(PRESET_2).setRearAxle(mControlFunctionValueMap.get(VsmServiceInterfaceConstants
                .Kind.TIRE_PRESSURE_REAR_AXLE_2));
        }
        exitLog();
        return placardTirePressures;
    }

    /**
     * @return PlacardTirePressure : front/rear axle values.
     * @brief This interface to get front & rear axle tire pressure value.
     */
    private List<PlacardTirePressure> initialPressureList() {
        List<PlacardTirePressure> placardTirePressures = new ArrayList<>();
        placardTirePressures.add(new PlacardTirePressure(VsmServiceInterfaceConstants.INVALID_VALUE,
            VsmServiceInterfaceConstants.INVALID_VALUE));
        placardTirePressures.add(new PlacardTirePressure(VsmServiceInterfaceConstants.INVALID_VALUE,
            VsmServiceInterfaceConstants.INVALID_VALUE));
        return placardTirePressures;
    }

    /**
     * @return PlacardTirePressure : front/rear axle values.
     * @brief This interface to get front & rear axle tire pressure value.
     */
    @Override
    public PlacardTirePressure getPlacardTirePressure() {
        entryLog();
        PlacardTirePressure placardTirePressure = null;
        if (mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE)
            != VsmServiceInterfaceConstants.INVALID_VALUE
            || mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE)
            != VsmServiceInterfaceConstants.INVALID_VALUE) {
            placardTirePressure = new PlacardTirePressure(
                mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_FRONT_AXLE),
                mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_REAR_AXLE));
        }

        exitLog();
        return placardTirePressure;
    }

    /**
     * @return boolean : tire pressure working condition.
     * @brief This interface to get Tire pressure working condition value.
     */
    @Override
    public int getTirePressureWorkingCondition() {
        entryLog();
        exitLog();
        return mVehicleControlsFormatter.getTirePressureWorkingCondition();
    }

    /**
     * @return boolean : tire pressure working condition.
     * @brief This interface to get Tire pressure working condition value.
     */
    @Override
    public boolean getTirePressureAvailabilityStatus() {
        entryLog();
        exitLog();
        return mVehicleControlsFormatter.getTirePressureAvailability();
    }

    /**
     * @return status : Availability status of control tab.
     * @brief This interface provides availability of control tab for the vehicle model.
     */
    @Override
    public boolean getControlsTabAvailability() {
        entryLog();
        exitLog();
        return mVehicleControlsFormatter.getControlsTabAvailability();
    }

    /**
     * @param kind : Feature kind id
     * @return int : Value for Kind status.
     * @brief This interface provides status value for the id passed.
     */
    @Override
    public int getStatus(int kind) {
        int value = VehicleControlServiceInterfaceConstants.INVALID_VALUE;
        entryLog();
        if (mControlFunctionValueMap.containsKey(kind)) {
            value = mControlFunctionValueMap.get(kind);
        } else {
            log(Log.INFO, HvacServiceConstants.TAG, "Kind id not found in map");
        }
        exitLog();
        return value;
    }

    /**
     * @param kind : setting type
     * @return int : setting value
     * @brief Get setting status
     */
    @Override
    public byte[] getStatusInByteArray(int kind) {
        entryLog();
        byte[] value = null;
        if (mUtil.isWL23() || mUtil.isDT25()) {
            if (kind == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_ALERT_PRESS_WL23) {
                if (mControlFunctionValueMap.containsKey(VsmServiceInterfaceConstants.Kind
                        .SAVED_TIRE_PRESSURE_FRONT_AXLE) && mControlFunctionValueMap
                        .containsKey(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_REAR_AXLE)
                        && mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                        .SAVED_TIRE_PRESSURE_FRONT_AXLE) != VehicleControlServiceInterfaceConstants.INVALID_VALUE
                        && mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_REAR_AXLE)
                        != VehicleControlServiceInterfaceConstants.INVALID_VALUE) {
                    int stfaFtAlertPsi = mControlFunctionValueMap.get(
                            VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_FRONT_AXLE);
                    int stfaRrAlertPsi = mControlFunctionValueMap.get(
                            VsmServiceInterfaceConstants.Kind.SAVED_TIRE_PRESSURE_REAR_AXLE);
                    TelematicFd1Request telematicFd1Request = new TelematicFd1Request();
                    telematicFd1Request.setStfaFtAlertPress((byte) stfaFtAlertPsi);
                    telematicFd1Request.setStfaRrAlertPress((byte) stfaRrAlertPsi);
                    value = new byte[]{telematicFd1Request.getStfaFtAlertPress(),
                            telematicFd1Request.getStfaRrAlertPress()};
                } else {
                    value = new byte[]{VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF,
                        VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF};
                }
            }
        }
        TraceLog.log(Log.INFO, "getStatusInByteArray : ",
                "kind : " + kind + " value :: " + Arrays.toString(value));
        exitLog();
        return value;
    }

    /**
     * @param status : EC Mirror status.
     * @brief This interface notifies the change in Ec Mirror status.
     */
    @Override
    public void notifyEcMirrorStatus(int status) {
        entryLog();
        log(Log.INFO, VehicleControlServiceConstants.TAG, "notify EC Mirror status : " + status);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_EC_MIRROR_STATUS,
            status);
        TraceLog.log(Log.INFO, "VehicleControlServiceManager:", "notifyEcMirrorStatus()");
        updateShortcutItemStatus(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS);
        bundle.putInt(VALUE, status);

        /*
         * Notifier the Ec Mirror status*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier().notifyEcMirrorStatus(status);
        } else {
            TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "ControlNotificationManager is null");
        }

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, HANDLER_NULL);
        }

        RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = mPropertyCallBackHashMap
            .get(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = VehicleControlServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyEcMirrorStatus(status);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                VehicleControlServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @param status : Bed Lowering Mode status.
     * @brief This interface notifies the change in Bed Lowering Mode status.
     */
    @Override
    public void notifyBedLoweringModeStatus(int status) {
        entryLog();
        TraceLog.log(Log.INFO, "VContrlSrvc", "notifyBedLoweringModeStatus:" + status);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_EC_MIRROR_STATUS,
            status);
        /*
         * Notifies Bed Lowering Mode status*/
        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier().notifyBedLoweringModeStatus(status);
        } else {
            TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "ControlNotificationManager is null");
        }
    }

    /**
     * @param status : EC Mirror working condition.
     * @brief This method notifies the change in Ec Mirror working condition.
     */
    @Override
    public void notifyEcMirrorWorkingCondition(boolean status) {
        entryLog();
        log(Log.INFO, VehicleControlServiceConstants.TAG, "notify EC Mirror working condition"
            + " notifyEcMirrorWorkingCondition status : " + status);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_EC_MIRR_WORK_COND,
            status);
        Bundle bundle = new Bundle();
        bundle.putInt("kind",
            VsmServiceInterfaceConstants.Kind.VEHICLE_EC_MIRROR_WORKING_CONDITION);
        bundle.putBoolean(VALUE, status);

        /*
         * Notifier the Ec Mirror working status status*/

        if (ControlNotificationManager.getNotifier() != null) {
            ControlNotificationManager.getNotifier().notifyEcMirrorWorkingStatus(status);
        } else {
            TraceLog.log(ComfortSeatServiceConstants.COMFORT_SEAT_TAG, "ControlNotificationManager is null");
        }

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, HANDLER_NULL);
        }

        RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = mPropertyCallBackHashMap
            .get(VsmServiceInterfaceConstants.Kind.VEHICLE_EC_MIRROR_WORKING_CONDITION);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = VehicleControlServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyEcMirrorWorkingCondition(status);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG,
                VehicleControlServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief : This method is used to trigger the dd popup.
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    public void setDdPopupStatus(int kind, int value) {
        if (kind == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT) {
            if (null != mVehicleControlsFormatter) {
                mUtil.setmShortcutDdPopup(true);
                mVehicleControlsFormatter.showDdPopupInShortcut();
            }
        }
    }

    /**
     * @brief : This method is used to close the dd popup.
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    public void dismissDdPopupInShortcut(int kind, int value) {
        if (kind == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CLOSE) {
            if (null != mVehicleControlsFormatter) {
                mVehicleControlsFormatter.dismissDdPopupInShortcut();
            }
        }
    }

    /**
     * @param kind   : Camera working condition kind value.
     * @param status : Camera working condition.
     * @brief This method notifies the change in Camera working working condition.
     */
    public void notifyCameraWorkingCondition(int kind, int status) {
        entryLog();
        TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                "notifyCameraWorkingCondition  kind "
                        + kind + " status " + status);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_CAMERA_WORK_COND,
                status);
        TraceLog.log(Log.INFO, "vehiclecontrolservice manager: 745", "STATUS" + STATUS + "status" + status);

        int workingConditionKind = convertKindToWorkingConditionKind(kind);
        int previousWorkingCondition = mControlFunctionValueMap
                .get(workingConditionKind);
        if (previousWorkingCondition != status) {
            if (kind == VsmServiceInterfaceConstants.Kind.NOTIFY_IGN_ALL_CAMERA) {
                kind = workingConditionKind;
                setCameraWorkingConditionForAllCameraItem(status);
            } else {
                mControlFunctionValueMap.put(workingConditionKind, status);
            }

            Bundle bundle = new Bundle();
            bundle.putInt("kind", kind);
            bundle.putInt(STATUS, status);

            Message msg = new Message();
            msg.setData(bundle);

            if (mHandler != null) {
                mHandler.setCallbackListener(mCallbacks);
                mHandler.sendMessage(msg);
            } else {
                log(Log.INFO, VehicleControlServiceConstants.TAG, HANDLER_NULL);
            }


            RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = mPropertyCallBackHashMap
                    .get(kind);
            if (remoteCallbackList != null) {
                synchronized (sLockObj) {
                    int callbackNum = remoteCallbackList.beginBroadcast();
                    for (int iCount = VehicleControlServiceInterfaceConstants.INDEX_ZERO;
                         iCount < callbackNum; iCount++) {
                        try {
                            if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_WORKING_CONDITION) {
                                remoteCallbackList.getBroadcastItem(iCount).notifyCameraWorkingCondition(status);
                            } else {
                                remoteCallbackList.getBroadcastItem(iCount).notifyWorkingCondition(kind, status);
                            }
                        } catch (RemoteException remoteException) {
                            TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, remoteException);
                        }
                    }
                    remoteCallbackList.finishBroadcast();
                }
            } else {
                log(Log.INFO, VehicleControlServiceConstants.TAG,
                        VehicleControlServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
            }
            updateShortcutWorkingConditonStatus(status);
            exitLog();
        }
    }

    /**
     * @param kind : Control option kind.
     * @brief Method to get the working condition kind.
     */
    private int convertKindToWorkingConditionKind(int kind) {
        int workingCondition = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
        TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG, "getWorkingCondition " + kind);
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.VEHICLE_SURROUND_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.VEHICLE_AUX_CAMERA_1_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.VEHICLE_AUX_CAMERA_2_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.VEHICLE_CARGO_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                workingCondition = VsmServiceInterfaceConstants
                    .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.NOTIFY_IGN_ALL_CAMERA:
                workingCondition = VsmServiceInterfaceConstants
                        .Kind.VEHICLE_CAMERA_WORKING_CONDITION;
                break;

            //CACSS11006
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                workingCondition = VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                workingCondition = VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                workingCondition = VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION;
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                workingCondition = VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION;
                break;

            default:
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                    "Working condition : invalid kind " + kind);
                break;
        }
        return workingCondition;
    }

    /**
     * @param status :status
     * @brief Method for putting value for working condition
     */
    private void setCameraWorkingConditionForAllCameraItem(int status) {
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_SURROUND_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_AUX_CAMERA_1_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_AUX_CAMERA_2_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_CARGO_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION, status);
        mControlFunctionValueMap.put(VsmServiceInterfaceConstants
            .Kind.VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION, status);

    }

    /**
     * @param index Preset index
     * @param value : PlacardTirePressure value.
     * @brief This interface notifies the change in PlacardTirePressure values.
     */
    @Override
    public void notifyPlacardTirePressure(int index, PlacardTirePressure value) {
        entryLog();
        log(Log.INFO, VehicleControlServiceConstants.TAG, "notify placard tire pressure"
            + " front : " + value.getFrontAxle() + ", rear : " + value.getRearAxle());
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_FRONT_PLACARD_PRESSURE,
            value.getFrontAxle());
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_REAR_PLACARD_PRESSURE,
            value.getRearAxle());
        Bundle bundle = new Bundle();
        bundle.putInt("kind", VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT);
        bundle.putInt("index", index);
        bundle.putParcelable("placard_data", value);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, HANDLER_NULL);
        }

        RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = mPropertyCallBackHashMap
            .get(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = VehicleControlServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyPlacardTirePressure(index, value);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_TIRE_PRESS_CLBCK_EMPTY);
            log(Log.INFO, VehicleControlServiceConstants.TAG,
                VehicleControlServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @brief : This method is used for send notification to close dd popup.
     * @param  kind : Kind value.
     * @param  value : Setting value.
     */
    @Override
    public void closeDdPopup(int kind, int value) {
        entryLog();
        log(Log.INFO, VehicleControlServiceConstants.TAG, "closeDdPopup :Kind"
                + kind + "status : " + value);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", kind);
        bundle.putInt(STATUS, value);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.WARN, VehicleControlServiceConstants.TAG, HANDLER_NULL);
        }

        RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = mPropertyCallBackHashMap
                .get(kind);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = VehicleControlServiceInterfaceConstants
                        .INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyWorkingCondition(kind, value);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.WARN, VehicleControlServiceConstants.TAG,
                    VehicleControlServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @param status : Tire Pressure working condition.
     * @brief This interface notifies the change in tire pressure working condition.
     */
    @Override
    public void notifyWorkingCondition(int kind, int status) {
        entryLog();
        log(Log.INFO, VehicleControlServiceConstants.TAG, "notify working condition  kind "
            + kind + " notifyWorkingCondition status : " + status);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", kind);
        bundle.putInt(STATUS, status);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, HANDLER_NULL);
        }

        RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = mPropertyCallBackHashMap
            .get(kind);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = VehicleControlServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyWorkingCondition(kind, status);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG,
                VehicleControlServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @param status : STFA working condition.
     * @brief This interface notifies the change in tire pressure working condition.
     */
    @Override
    public void notifyTirePressureWorkingCondition(int status) {
        entryLog();
        log(Log.INFO, VehicleControlServiceConstants.TAG, "notify STFA working condition status : "
            + status);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_WORKING_CONDITION);
        bundle.putInt(STATUS, status);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, HANDLER_NULL);
        }

        RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = mPropertyCallBackHashMap
            .get(VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_PRESSURE_WORKING_CONDITION);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = VehicleControlServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyTirePressureWorkingCondition(status);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG,
                VehicleControlServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
        }
        exitLog();
    }

    /**
     * @param kind   : Kind value.
     * @param status : Setting status.
     * @brief This interface notifies the change in feature status.
     */
    @Override
    public void notifyStatus(int kind, int status) {
        entryLog();
        log(Log.INFO, VehicleControlServiceConstants.TAG, "notify status : " + kind + " "
            + status);

        if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST
            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP
            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE) {
            int changedKind = getActualShortCutKind(kind);
            updateShortcutItemStatus(changedKind);
        }

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_STATUS_KIND,
            kind);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_STATUS_VALUE,
            status);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", kind);
        bundle.putInt(VALUE, status);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, HANDLER_NULL);
        }

        RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = mPropertyCallBackHashMap
            .get(kind);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = VehicleControlServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyStatus(kind, status);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG,
                VehicleControlServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
        }
        exitLog();

    }

    private int getActualShortCutKind(int kind) {
        int changedKind;
        if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST
                || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION) {
            changedKind = VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT;
        } else if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP) {
            changedKind = VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT;
        } else {
            changedKind = VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT;
        }
        return changedKind;
    }

    @Override
    public void notifyThirdrowHeadRestStatus(int kind, int status) {
        entryLog();
        log(Log.INFO, VehicleControlServiceConstants.TAG,
            "notify ThirdrowHeadrest status : " + kind + " " + status);

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_THIRD_ROW_HEADREST_STATUS_KIND,
            kind);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_NOTIFY_THIRD_ROW_HEADRES_STATUS_VALUE,
            status);

        int changedKind = getActualShortCutKind(kind);
        updateShortcutItemStatus(changedKind);

        Bundle bundle = new Bundle();
        bundle.putInt("kind",
            VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION);
        bundle.putInt(STATUS, status);

        mControlFunctionValueMap.put(kind, status);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG, HANDLER_NULL);
        }

        RemoteCallbackList<IVehicleControlsServiceListener> remoteCallbackList = mPropertyCallBackHashMap
            .get(kind);
        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                for (int iCount = VehicleControlServiceInterfaceConstants.INDEX_ZERO; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyThirdrowHeadRestStatus(status);
                    } catch (RemoteException remoteException) {
                        TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            log(Log.INFO, VehicleControlServiceConstants.TAG,
                VehicleControlServiceConstants.REMOTE_CALL_BACK_LIST_EMPTY);
        }
        exitLog();

    }

    /**
     * @brief Method to launch Rear View Camera
     */
    public void loadRearViewCamera() {
        TraceLog.entryLog();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(REAR_VIEW_CAMERA_PACKAGE_NAME,
            REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        sendIntent.putExtra(CAMERA_LAUNCH_MODE,
            VehicleControlServiceInterfaceConstants.CameraType.REAR_VIEW_CAMERA_DIGITAL);
        mContext.startActivity(sendIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class for HVAC Notification
     */
    public static class ControlsNotificationHandler extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<RemoteCallbackList<IVehicleControlsServiceListener>> mCallback;

        /**
         * @param callback : IVehicleControlsServiceListener callback list.
         * @brief Method to set callback reference of list of IVehicleControlsServiceListener.
         */
        public void setCallbackListener(RemoteCallbackList<IVehicleControlsServiceListener> callback) {
            mCallback = new WeakReference<>(callback);
        }

        /**
         * @param msg : Instance of message bundle.
         * @breif This method executes handler specified task
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            int kind = bundle.getInt("kind");
            int status = bundle.getInt(VALUE);
            int workingStatus = bundle.getInt(STATUS);

            log(Log.INFO, VehicleControlServiceConstants.TAG,
                "notification handler, handle message key : " + kind + ",status : "
                    + status);
            RemoteCallbackList<IVehicleControlsServiceListener> callback = mCallback.get();

            if (callback != null) {
                int broadcastCount = callback.beginBroadcast();
                for (int index = 0; index < broadcastCount; index++) {
                    try {
                        if (kind == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {
                            callback.getBroadcastItem(index).notifyEcMirrorStatus(status);
                        } else if (kind == VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE
                            || kind == VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_POWER_SIDE_STEP
                            || kind == VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION
                            || kind == VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_ACC_DELAY
                            || kind == VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION
                            || kind == VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_BED_LOWERING_MODE
                                || kind == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CONFIRM
                                || kind == VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT) {
                            callback.getBroadcastItem(index).notifyStatus(kind, status);
                        } else if (kind == VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION) {
                            TraceLog.log(VehicleControlServiceConstants.TAG,
                                "VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION: "
                                    + workingStatus + " Kind " + kind);
                            callback.getBroadcastItem(index).notifyThirdrowHeadRestStatus(workingStatus);
                        } else if (kind == VsmServiceInterfaceConstants.Kind
                                .VEHICLE_TIRE_PRESSURE_WORKING_CONDITION) {
                            if (callback.getBroadcastItem(index) != null) {
                                callback.getBroadcastItem(index).notifyTirePressureWorkingCondition(workingStatus);
                            } else {
                                TraceLog.log(VehicleControlServiceConstants.TAG,
                                    "workingStatus:" + workingStatus);
                            }
                        } else if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT) {
                            PlacardTirePressure placardTirePressure = bundle.getParcelable("placard_data");
                            int presetIndex = bundle.getInt("index");
                            if (callback.getRegisteredCallbackCount() > 0
                                    && callback.getBroadcastItem(index) != null) {
                                callback.getBroadcastItem(index).notifyPlacardTirePressure(presetIndex,
                                        placardTirePressure);
                            } else {
                                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                                        "PlacardTirePressure " + placardTirePressure
                                            + "index:" + index);
                            }

                        } else if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_WORKING_CONDITION) {
                            callback.getBroadcastItem(index).notifyCameraWorkingCondition(workingStatus);
                        } else if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA
                            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA) {
                            callback.getBroadcastItem(index).notifyWorkingCondition(kind, workingStatus);
                        } else {
                            log("Control option id " + kind + " not handled ");
                        }
                    } catch (RemoteException | NullPointerException exception) {
                        TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, exception);
                    }
                }
                callback.finishBroadcast();
            } else {
                log(Log.INFO, VehicleControlServiceConstants.TAG, "Handle message Call back is null");
            }
        }
    }

    /**
     * @param status : Control shortcut status
     * @brief This interface used to update the shortcut status value.
     */
    public void updateShortcutWorkingConditonStatus(int status) {
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "updateControlShortcutStatus ");
        getShortcutControlFunctions();
        if (mControlShortcutList != null && !mControlShortcutList.isEmpty() && mContext != null) {
            for (VehicleControlShortcutOption shortcutOption : mControlShortcutList) {
                if (shortcutOption != null) {
                    shortcutOption.setWorkingConditionStatus(status);
                }
            }

            Intent intent = new Intent(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
            intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_UPDATE_ACTION,
                VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_STATUS);
            intent.putParcelableArrayListExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_LIST,
                mControlShortcutList);
            mContext.sendBroadcast(intent);
        } else if (mContext == null) {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "Context is null in Controls ShortcutWorkingConditonStatus update List");
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "mControlShortcutList null ");
        }
        exitLog();
    }


    /**
     * @param widgetId  : Control shortcut widget Id
     * @param controlId : Control feature Id
     * @brief This interface used to update the shortcut item from new widgetId.
     */
    public void updateControlWidgetId(int widgetId, int controlId) {
        sShortcutWidgetId = widgetId;
        saveShortCut(controlId, widgetId);
        getShortcutControlFunctions();
        if (mControlShortcutList != null && !mControlShortcutList.isEmpty() && mContext != null) {
            try {
                Intent intent = new Intent(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
                intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_UPDATE_ACTION,
                    VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_STATUS);
                intent.putParcelableArrayListExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_LIST,
                    mControlShortcutList);
                mContext.sendBroadcast(intent);
            } catch (IndexOutOfBoundsException ex) {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "IndexOutOfBoundsException widget Id "
                        + ex);
            }

        } else if (mContext == null) {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "Context is null in updateControlwidgetId widget Id "
                    + widgetId + " controlId " + controlId);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "mControlShortcutList null");
        }
        exitLog();
    }

    /**
     * @param controlId :control id
     * @brief : This method is used to update shortcut item.
     */
    public void updateShortcutItemStatus(int controlId) {
        TraceLog.log(Log.INFO, "VehicleControlServiceManager:",
            "updateShortcutItemStatus() invoked");
        VehicleControlShortcutOption vehicleControlShortcutOption = null;
        if (mControlShortcutList == null || mControlShortcutList.isEmpty()) {
            getShortcutControlFunctions();
        }

        if (!mControlShortcutList.isEmpty()) {
            vehicleControlShortcutOption = getUpdatedShortcutListItem(controlId);

        } else {
            TraceLog.log(Log.INFO, "VehicleControlServiceManager:", "mControlShortcutList is empty");
            vehicleControlShortcutOption = null;
        }

        if (mContext != null) {
            Intent intent = new Intent(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
            intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_UPDATE_ACTION,
                    VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_ITEM);
            intent.putExtra(VsmServiceInterfaceConstants.ACTION_CONTROL_SHORTCUT_LIST_ITEM,
                    vehicleControlShortcutOption);
            mContext.sendBroadcast(intent);
        }
    }

    /**
     * @brief : This method is used to update shortcut item.
     */
    public void updateShortcutItemStatus() {
        if (mContext != null) {
            Intent intent = new Intent(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
            intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
            intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_UPDATE_ACTION,
                    VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_ITEM_DISABLE);
            sendExplicitBroadcast(intent);
        } else {
            TraceLog.log(Log.INFO, "VehicleControlServiceManager:",
                    "else in updateShortcutItemStatus()");
        }
    }

    /**
     * @brief : This method is used to update shortcut item.
     */

    public void updateShortcutItemEnableStatus() {
        TraceLog.log(Log.INFO, "VehicleControlServiceManager:",
                "updateShortcutItemEnableStatus() invoked");
        if (mContext != null) {
            Intent intent = new Intent(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
            intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
            intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_UPDATE_ACTION,
                    VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_ITEM_ENABLE);
            sendExplicitBroadcast(intent);
        } else {
            TraceLog.log(Log.INFO, "VehicleControlServiceManager:",
                        "else in updateShortcutItemStatus()");
        }
    }

    /**
     * @param intent :intent
     * @brief : This method is used to send Implicit Broadcast.
     */
    private void sendExplicitBroadcast(Intent intent) {
        Intent explicitIntent;
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent, 0);
        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                    "No Receivers found");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent(intent);
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                        " package name :" + resolveInfo.activityInfo.applicationInfo.packageName
                                + " activity info name " + resolveInfo.activityInfo.name);
                mContext.sendBroadcast(explicitIntent, VsmServiceInterfaceConstants.BROADCAST_PERMISSION_VEHICLE);
            }
        }
    }


    /**
     * @param controlId :control id
     */
    private VehicleControlShortcutOption getUpdatedShortcutListItem(int controlId) {
        entryLog();
        VehicleControlShortcutOption controlShortcutOption = null;
        ArrayList<VehicleControlShortcutOption> shortcutList;
        shortcutList = mControlShortcutList;
        if (shortcutList != null && !shortcutList.isEmpty()) {
            for (int i = 0; i < shortcutList.size(); i++) {
                VehicleControlShortcutOption option = shortcutList.get(i);
                if (option != null && option.getControlId() == controlId
                    && option.getWidgetId() != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                    controlShortcutOption = shortcutList.get(i);
                }
            }
        }
        exitLog();
        return controlShortcutOption;
    }


    /**
     * This method is used to get the camera tab availability status.
     *
     * @return boolean : rturn true if camera tab is present.
     */
    @Override
    public boolean getCameraTabAvailabilityStatus() {
        return mVehicleControlsFormatter.getCameraTabFuncAvailability();
    }


    /**
     * @return List : list with all hvac functions availability status.
     * @brief Method to get the hvac sub features available or not and prepare as enum and send.
     */
    public List<VehicleControlOption> getControlFunctions() {
        entryLog();
        List<VehicleControlOption> availableFunctions = new ArrayList<>();
        FeatureSetServiceManager.getInstance().requestControlFunctionAvailability();
        HashMap<Integer, Boolean> controlOptionsMap
            = FeatureSetServiceManager.getInstance().getControlOptionMap();
        for (Map.Entry<Integer, Boolean> entry : controlOptionsMap.entrySet()) {
            if (entry.getValue()) {
                availableFunctions.add(new VehicleControlOption(entry.getKey(), entry.getValue(),
                    getWorkingCondition(entry.getKey()), false));
            }
        }

        exitLog();
        return availableFunctions;
    }

    /**
     * @return List : list with all hvac functions availability status.
     * @brief Method to get camera list.
     */
    public List<VehicleControlOption> getCameraList(int settingsId) {
        entryLog();
        List<VehicleControlOption> availableFunctions = new ArrayList<>();
        FeatureSetServiceManager.getInstance().requestCameraListFunctionAvailability();
        LinkedHashMap<Integer, Boolean> controlOptionsMap
            = FeatureSetServiceManager.getInstance().getControlOptionMap();
        Set<Integer> favoriteSet = new HashSet<>();
        if (mContext != null) {
            SharedPreferences pref = mContext.getSharedPreferences(
                    VehicleControlServiceConstants.VEHICLE_FAVORITE_PREFS_FILE, MODE_PRIVATE);
            Set<String> stringFavoriteSet = null;
            String accountId = String.valueOf(PersonalAccountSettingsManager.getInstance().getAccountId());
            Map<String, ?> stringFavoriteMap = pref.getAll();
            if (null != stringFavoriteMap && stringFavoriteMap.containsKey(accountId)) {
                TraceLog.log(Log.INFO, "VehicleControlServiceManager:", "Profile exist");
                stringFavoriteSet = pref.getStringSet(accountId, new HashSet<String>());
            } else {
                stringFavoriteSet = new HashSet<>();
            }

            //Convert it back
            for (Map.Entry<Integer, Boolean> entry : controlOptionsMap.entrySet()) {
                if (entry.getValue()) {
                    if (entry.getKey()
                            == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW
                            || entry.getKey()
                            == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW
                            || entry.getKey()
                            == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW
                            || entry.getKey()
                            == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA) {
                        for (String fav : stringFavoriteSet) {
                            int cameraId = Integer.parseInt(fav);
                            if (cameraId == entry.getKey()) {
                                favoriteSet.add(Integer.parseInt(fav));
                            }
                        }
                    } else if (entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind
                        .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2) {
                        TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG, "getCameraList() cameraId : "
                                + entry.getKey());
                        boolean favStatus = mVehicleControlsFormatter.getCameraFavoriteStatus(entry.getKey());
                        if (favStatus) {
                            favoriteSet.add(entry.getKey());
                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG, "Invalid cameraId : "
                            + entry.getKey());
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, "VehicleControlServiceManager:", "mContext is Null");
        }

        switch (settingsId) {
            case VsmServiceInterfaceConstants.Kind.CAMERA_MAIN_LIST:
                if (controlOptionsMap.containsKey(VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE)) {
                    if (controlOptionsMap.get(VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE)) {
                        availableFunctions.add(new VehicleControlOption(VsmServiceInterfaceConstants
                            .Kind.CAMERA_FAVORITE, true,
                            getWorkingCondition(VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE), false));
                    } else {
                        TraceLog.log(Log.INFO, "CAMERA", "CAMERA_FAVORITE  availability false");
                    }
                } else {
                    TraceLog.log(Log.INFO, "CAMERA", "CAMERA_FAVORITE  not available");
                }
                if (controlOptionsMap.containsKey(VsmServiceInterfaceConstants.Kind.CAMERA_VEHICLE)) {
                    if (controlOptionsMap.get(VsmServiceInterfaceConstants.Kind.CAMERA_VEHICLE)) {
                        availableFunctions.add(new VehicleControlOption(
                            VsmServiceInterfaceConstants.Kind.CAMERA_VEHICLE, true,
                            getWorkingCondition(VsmServiceInterfaceConstants.Kind.CAMERA_VEHICLE), false));
                    } else {
                        TraceLog.log(Log.INFO, "CAMERA", "CAMERA_Vehicle  availability false");
                    }
                } else {
                    TraceLog.log(Log.INFO, "CAMERA", "CAMERA_Vehicle  not available");
                }

                if (controlOptionsMap.containsKey(VsmServiceInterfaceConstants.Kind.CAMERA_TRAILER)) {
                    if (controlOptionsMap.get(VsmServiceInterfaceConstants.Kind.CAMERA_TRAILER)) {
                        availableFunctions.add(new VehicleControlOption(VsmServiceInterfaceConstants
                            .Kind.CAMERA_TRAILER, true,
                            getWorkingCondition(VsmServiceInterfaceConstants.Kind.CAMERA_TRAILER), false));
                    } else {
                        TraceLog.log(Log.INFO, "CAMERA", "CAMERA_Trailer  availability false");
                    }
                } else {

                    TraceLog.log(Log.INFO, "CAMERA", "CAMERA_Trailer  not available");
                }

                if (controlOptionsMap.containsKey(VsmServiceInterfaceConstants.Kind.CAMERA_AUX)) {
                    if (controlOptionsMap.get(VsmServiceInterfaceConstants.Kind.CAMERA_AUX)) {
                        availableFunctions.add(new VehicleControlOption(VsmServiceInterfaceConstants
                            .Kind.CAMERA_AUX,
                            true,
                            getWorkingCondition(VsmServiceInterfaceConstants.Kind.CAMERA_AUX), false));
                    } else {
                        TraceLog.log(Log.INFO, "CAMERA", "CAMERA_AUX  availability false");
                    }
                } else {
                    TraceLog.log(Log.INFO, "CAMERA", "CAMERA_AUX  not available");
                }
                break;
            case VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE:
                for (Map.Entry<Integer, Boolean> entry : controlOptionsMap.entrySet()) {
                    if (entry.getValue()) {
                        if (favoriteSet.contains(entry.getKey())) {
                            availableFunctions.add(new VehicleControlOption(entry.getKey(), entry.getValue(),
                                getWorkingCondition(entry.getKey()), favoriteSet.contains(entry.getKey())));
                        }
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.CAMERA_VEHICLE:
                for (Map.Entry<Integer, Boolean> entry : controlOptionsMap.entrySet()) {
                    if (entry.getValue()) {
                        if (entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA) {
                            availableFunctions.add(new VehicleControlOption(entry.getKey(), entry.getValue(),
                                getWorkingCondition(entry.getKey()), favoriteSet.contains(entry.getKey())));
                        }
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.CAMERA_TRAILER:
                for (Map.Entry<Integer, Boolean> entry : controlOptionsMap.entrySet()) {
                    if (entry.getValue()) {
                        if (entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_REVERSE_CAMERA
                            || entry.getKey() == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW
                            || entry.getKey() == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW
                            || entry.getKey() == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW
                            || entry.getKey() == VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW) {
                            availableFunctions.add(new VehicleControlOption(entry.getKey(), entry.getValue(),
                                getWorkingCondition(entry.getKey()), favoriteSet.contains(entry.getKey())));
                        }
                    }
                }
                break;
            case VsmServiceInterfaceConstants.Kind.CAMERA_AUX:
                for (Map.Entry<Integer, Boolean> entry : controlOptionsMap.entrySet()) {
                    if (entry.getValue()) {
                        if (entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1
                            || entry.getKey() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2) {
                            availableFunctions.add(new VehicleControlOption(entry.getKey(), entry.getValue(),
                                getWorkingCondition(entry.getKey()), favoriteSet.contains(entry.getKey())));
                        }
                    }
                }
                break;
            default:
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                    "Default");
                break;
        }
        exitLog();
        return availableFunctions;
    }

    /**
     * @return List : list of all control options available in shortcut.
     * @brief Method to get the control options available in shortcut.
     */
    public List<VehicleControlShortcutOption> getShortcutControlFunctions() {
        entryLog();
        LinkedHashMap<Integer, Boolean> controlOptionsMap =
                FeatureSetServiceManager.getInstance().requestShortcutControlFunctionAvailability();
        TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                "VehicleControlService  ShortcutControlFunctions size before filter "
                        + controlOptionsMap.size());
        if (mControlShortcutList != null
                && mControlShortcutList.size() > VehicleServiceConstants.INITIAL_VALUE) {
            mControlShortcutList.clear();
        }

        if (mControlShortcutList == null) {
            mControlShortcutList = new ArrayList<>();
        }
        for (Map.Entry<Integer, Boolean> entry : controlOptionsMap.entrySet()) {
            if (entry.getValue()) {
                mControlShortcutList.add(new VehicleControlShortcutOption(entry.getKey(),
                        entry.getValue(), getControlShortcutId(entry.getKey()), getWorkingCondition(entry.getKey())));
            } else {
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                        "VehicleControlService  ShortcutControlFunctions size after filter "
                                + mControlShortcutList.size());

            }
        }

        exitLog();
        List<VehicleControlShortcutOption> controlShortcutOptions = mControlShortcutList;
        return controlShortcutOptions;
    }

    /**
     * @param kind : Control option kind.
     * @brief Method to get the Shortcut Id.
     */
    private int getControlShortcutId(int kind) {
        int shortcutId = VsmServiceInterfaceConstants.INVALID_VALUE;
        if (mControlFunctionValueMap.containsKey(kind)) {
            shortcutId = mControlFunctionValueMap.get(kind);
        } else {
            TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                "Working condition : invalid kind " + kind);
        }
        TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG, "getControlShortcutId "
            + shortcutId);
        return shortcutId;
    }

    /**
     * @param kind : Control option kind.
     * @brief Method to get the working condition.
     */
    private int getWorkingCondition(int kind) {
        int workingCondition = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
        TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG, "getWorkingCondition " + kind);
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TIRE_FILL_ALERT:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TIRE_PRESSURE_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_EC_MIRROR_WORKING_CONDITION);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_THIRD_ROW_HEAD_REST_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_SURROUND_CAMERA_WORKING_CONDITION);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_AUX_CAMERA_1_WORKING_CONDITION);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_AUX_CAMERA_2_WORKING_CONDITION);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_CARGO_CAMERA_WORKING_CONDITION);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION);
                TraceLog.log(Log.INFO,
                    "vehiclecontrolservice manager: 1398", "working condition-left mirror"
                        + workingCondition);
                break;

            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION);
                TraceLog.log(Log.INFO,
                    "vehiclecontrolservice manager: 1404", "working condition-right mirror"
                        + workingCondition);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION);
                break;

            //CACSS11006
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION);
                break;

            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                workingCondition = mControlFunctionValueMap.get(VsmServiceInterfaceConstants.Kind
                    .VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION);
                break;

            default:
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                    "Working condition : invalid kind " + kind);
                break;
        }
        TraceLog.log(Log.INFO, "getWorkingCondition", "Working condition "
            + workingCondition);

        Log.d("VF", "WORKING CONDITION :       " + workingCondition);
        return workingCondition;
    }

    /**
     * @param kind : Camera kind.
     * @return boolean : camera favorite status
     * @brief Method to get the the favorite status of Vehicle specific cameras.
     */
    public boolean getVehicleCameraFavoriteStatus(int kind) {
        entryLog();
        boolean favoriteSetStatus = false;
        if (mContext != null) {
            SharedPreferences pref = mContext.getSharedPreferences(
                    VehicleControlServiceConstants.VEHICLE_FAVORITE_PREFS_FILE, MODE_PRIVATE);

            Set<String> stringFavoriteSet = null;
            String accountId = String.valueOf(PersonalAccountSettingsManager.getInstance().getAccountId());
            Map<String, ?> stringFavoriteMap = pref.getAll();
            if (null != stringFavoriteMap && stringFavoriteMap.containsKey(accountId)) {
                stringFavoriteSet = pref.getStringSet(accountId, new HashSet<String>());
            } else {
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                        "Account id not present");
            }
            if (stringFavoriteSet != null) {
                favoriteSetStatus = stringFavoriteSet.contains(String.valueOf(kind));
                TraceLog.log(Log.WARN, VehicleControlServiceConstants.TAG,
                        "getVehicleCameraFavoriteStatus kind : " + kind + ", favStatus : "
                                + favoriteSetStatus);
            } else {
                TraceLog.log(Log.INFO, VehicleControlServiceConstants.TAG,
                        "Favorite status null");
            }
        } else {
            TraceLog.log(Log.INFO, "VehicleControlServiceManager:", "mContext is Null");
        }
        exitLog();
        return favoriteSetStatus;
    }
}