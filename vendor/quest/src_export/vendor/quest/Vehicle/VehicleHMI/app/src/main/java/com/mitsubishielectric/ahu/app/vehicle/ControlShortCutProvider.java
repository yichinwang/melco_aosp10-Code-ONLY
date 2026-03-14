package com.mitsubishielectric.ahu.app.vehicle;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.SCREEN_OFF_ACTION_NAME;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.VEHICLE_360CAMERAS_EXTRA;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.VEHICLE_CAMERAS_EXTRA;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.KEY_DELETE_SHORTCUT;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut.SharedPreferenceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlShortcutOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;


/**
 * @brief This is the AppWidgetProvider class for Control shortcuts.
 */
public class ControlShortCutProvider extends AppWidgetProvider {

    /**
     * Variable to keep the instance of control shortcut provider.
     */
    private static final ControlShortCutProvider INSTANCE = new ControlShortCutProvider();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable for IActivityManager object.
     */
    private IActivityManager mIActivityManager;

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of VehicleServiceInterfaceManager
     */
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager
            = VsmServiceInterfaceManager.getInstance();

    /**
     * Instance of ControlShortcutUpdateViewReceiver
     */
    private ControlShortcutUpdateViewReceiver mShortCutUpdateReceiver = null;

    /**
     * @brief Constructor of ControlShortCutProvider.
     */
    public ControlShortCutProvider() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
    }

    /**
     * @return ControlShortCutProvider: static instance.
     * @brief Method to get static instance of ControlShortCutProvider.
     */
    public static ControlShortCutProvider getInstance() {
        return INSTANCE;
    }


    /**
     * @param context      : Current context
     * @param appWidgetIds : deleted Widget Ids
     * @brief Callback on delete triggered
     */
    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        super.onDeleted(context, appWidgetIds);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "deleted Id" + Arrays.toString(appWidgetIds));
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_DELETE);
        if (appWidgetIds.length > 0) {
            deleteShortcuts(context, appWidgetIds, false);
        }
    }

    /**
     * @param context          : Current context
     * @param appWidgetManager : Instance of AppWidgetManager
     * @param appWidgetIds     : deleted Widget Ids
     * @brief Callback on Update triggered
     */
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        super.onUpdate(context, appWidgetManager, appWidgetIds);
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_ONUPDATE,
            "updated Ids" + Arrays.toString(appWidgetIds));
        Log.d("CONTROLSHORTCUT", "updated Id" + Arrays.toString(appWidgetIds));
        registerControlShortcutReceiver(context);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_UPDATE);
        updateShortcuts(context, appWidgetIds, appWidgetManager);
    }

    /**
     * @param context          : Current context
     * @param appWidgetManager : Instance of AppWidgetManager
     * @param appWidgetId      : appWidgetId
     * @param newOptions       : Instance of Bundle
     * @brief Callback on AppWidgetOptionsChanged triggered
     */
    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager,
                                          int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        Bundle bundle = appWidgetManager.getAppWidgetOptions(appWidgetId);
        if (Data.getInstance().getIsThemeModeChanged()) {
            Data.getInstance().setIsThemeModeChanged(false);
            bundle.putBoolean(VehicleHmiConstants.EXTRA_EXTERNAL_UPDATE, true);
        }
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_ONAPPWIDGETOPTIONSCHANGED,
            "updated Id" + appWidgetId);
        boolean isExternalUpdate = bundle.getBoolean(VehicleHmiConstants.EXTRA_EXTERNAL_UPDATE);
        Log.d("CONTROLSHORTCUT", "onAppWidgetOptionsChanged():"
                + "Widget Id: " + appWidgetId + "isExternalUpdate" + isExternalUpdate);
        if (isExternalUpdate) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_EXTERNAL_UPDATE);
            int[] appwidgetIdArr = new int[]{appWidgetId};
            updateShortcuts(context, appwidgetIdArr, appWidgetManager);
        }
    }

    /**
     * @param context : Current context
     * @param intent  : Instance of Intent
     * @brief Callback on Receive triggered
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Onreceive Entry");
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        registerControlShortcutReceiver(context);
        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                String action = intent.getAction();
                if (action != null && action.equals(VsmServiceInterfaceConstants.ACTION_WIDGET_CLICKED)) {
                    String shortcutName = intent.getStringExtra(VsmServiceInterfaceConstants.SHORTCUT_NAME_KEY);
                    int controlId = intent.getIntExtra(VehicleHmiConstants.CONTROL_ITEM_ID,
                            VehicleHmiConstants.INVALID_CONTROL_ID);
                    int widgetId = intent.getIntExtra(VehicleHmiConstants.CONTROL_SHORTCUT_ID,
                            VehicleHmiConstants.INVALID_INT_VALUE);
                    boolean status = intent.getBooleanExtra(VehicleHmiConstants.WIDGET_SHORTCUT_STATUS,
                            false);
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Name of shortcut clicked : "
                            + shortcutName + "Control Id:" + controlId + "WidgetId:" + widgetId
                            + ",Status:" + status);
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_CLICK);
                    if (status) {
                        audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                    } else {
                        audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                    }
                    new Handler(Looper.getMainLooper()).post(() -> {
                        handleShortCutClick(context, controlId, widgetId, status);
                    });
                }
            }
        });
        t1.start();
    }

    /**
     * @brief Method to handle click of each shortcut
     * @param context   Context : Current context
     * @param controlId : ControlId of control item
     * @param status    : Flag to check item enable/disable
     */
    public void handleShortCutClick(Context context, int controlId, int shortcutId, boolean status) {
        if (status) {
            if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2
                    || controlId == VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW
                    || controlId == VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW
                    || controlId == VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA) {
                loadCamera(context, controlId);
            } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF) {
                Intent sendIntent = new Intent(SCREEN_OFF_ACTION_NAME);
                context.sendBroadcast(sendIntent);
            } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB) {
                launchCameraApp(context);
            } else {
                Thread bindServiceThread = new Thread() {
                    @Override
                    public void run() {
                        super.run();
                        if (VehicleControlsInterfaceManager.getInstance().isControlServiceInterfaceNull()) {
                            VehicleControlsInterfaceManager.getInstance().bindService(context.getApplicationContext(),
                                    VehicleHmiConstants.ControlBindMode.CONTROL_SHORTCUT);
                        } else {
                            TraceLog.log(Log.INFO, "CONTROLSHORTCUT",
                                    "ControlServiceInterface is not null handleShortCutClick");
                        }
                    }
                };
                bindServiceThread.start();

                showUserActionOnRemoteUi(context, controlId, shortcutId);
                updateControlView(controlId, shortcutId, context);
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "else of handleshortcut click triggered");
            }
        } else {
            if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA
                    || controlId == VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW
                    || controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW
                    || controlId == VsmServiceInterfaceConstants.Kind
                    .VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW) {
                TraceLog.log(Log.INFO, "ContrlshortcutProvider",
                        "shown greyedout popup");
                if (VehicleControlsInterfaceManager.getInstance().isControlServiceInterfaceNull()) {
                    if (SystemSettingsInterfaceManager.getInstance().isSystemSettingServiceInterfaceNull()) {
                        SystemSettingsInterfaceManager.getInstance()
                                .bindSystemSettingsService(context.getApplicationContext());
                    }
                    Handler bindHandler = new Handler();
                    bindHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            VehicleControlsInterfaceManager.getInstance().bindService(context.getApplicationContext(),
                                    VehicleHmiConstants.ControlBindMode.CONTROL_SHORTCUT);
                            loadTrailer360Camera(context);
                        }
                    }, 200);

                } else if (SystemSettingsInterfaceManager.getInstance().isSystemSettingServiceInterfaceNull()) {
                    SystemSettingsInterfaceManager.getInstance()
                            .bindSystemSettingsService(context.getApplicationContext());
                    Handler bindHandler = new Handler();
                    bindHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            loadTrailer360Camera(context);
                        }
                    }, 200);
                } else {
                    loadTrailer360Camera(context);
                }
                TraceLog.log(Log.INFO, "ContrlshortcutProvider",
                        "else of status in handleshortcut");
            }
        }
    }

    /**
     * @param controlId : controlId
     * @brief : This method is used to update user actions on HMI.
     update the UI and if notification is not updated value then UI state change to old one.
     */
    private void showUserActionOnRemoteUi(Context context, int controlId, int shortcutId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "ContrlshortcutProvider:", "showUserActionOnRemoteUI()"
                + getControlShortcutStatus(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS));
        SharedPreferenceManager preferenceManager = new SharedPreferenceManager(context);
        Drawable drawable = null;
        String title = "";
        if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT) {
            drawable = Util.getImageFromResourceManager(context,
                    new Util().getPowerSideStepResourcesForTempDisplay()[VehicleHmiConstants.DEFAULT_INT_VALUE]);
            title = Util.getStringResource(context,
                    new Util().getPowerSideStepResourcesForTempDisplay()[VehicleHmiConstants.FIRST_INDEX]);
        } else if (controlId == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT) {
            drawable = new Util().getTempControlDrawableForEcMirror(context, controlId);
            title = new Util().getShortcutName(context, controlId);
        } else {
            drawable = new Util().getControlDrawable(context, controlId, getControlShortcutStatus(
                    new Util().getActualControlId(controlId)) == 1 ? true : false);
            title = new Util().getShortcutName(context, controlId);
        }
        if (shortcutId == VehicleHmiConstants.INVALID_INT_VALUE) {
            ShortcutControlListItem listItem = preferenceManager.getSavedShortcutItemList(controlId);
            if (listItem != null) {
                shortcutId = listItem.getControlShortcutId();
            }
        }
        TraceLog.log(Log.INFO, "ContrlshortcutProvider:",
                "showUserActionOnRemoteUI() : Corrected shortcut Id"
                + shortcutId);
        updateShortcut(context, controlId, shortcutId, title,
                new Util().getIconFromDrawable(drawable), true);
        TraceLog.exitLog();
    }

    /**
     * @param context : context
     * @param controlShortcutOption : controlShortcutOption
     * @brief : This method is used to update the shortcut status
     */
    public void updateShortcutViewStatus(Context context, VehicleControlShortcutOption controlShortcutOption) {
        TraceLog.log(Log.INFO, "ControlShortcutProvider:", "updateShortcutViewStatus()" + " Widget Id:"
                + controlShortcutOption.getWidgetId());
        Util util = new Util();
        SharedPreferenceManager preferenceManager = new SharedPreferenceManager(context);
        Map<String, ShortcutControlListItem> shortcutControlMap = preferenceManager.getSavedMap();

        if (controlShortcutOption.getWidgetId() != INVALID_VALUE) {
            Drawable drawable;
            shortcutControlMap.put(String.valueOf(controlShortcutOption.getWidgetId()),
                    util.getShortcutControlItem(controlShortcutOption));
            int controlId = controlShortcutOption.getControlId();
            String shortcutName = util.getShortcutName(context, controlId);

            boolean enabledStatus = new Util().getControlAvailability(controlId,
                    (getActualControlShortcutStatus(new Util().getActualControlId(controlId)) == 1 ? true : false));

            if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT) {
                drawable = util.getControlDrawable(context, controlId,
                        (getActualControlShortcutStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION) == 1 ? true : false));
            } else {
                drawable = util.getControlDrawable(context, controlId,
                        (getActualControlShortcutStatus(new Util().getActualControlId(controlId)) == 1 ? true : false));
            }
            Icon icon = util.getIconFromDrawable(drawable);
            TraceLog.log(Log.WARN, "ControlShortcutProvider",
                "updateShortcutViewStatus:: " + shortcutName
                    +  "Control Id:" + controlId + "enabled:" + enabledStatus);
            updateShortcut(context, controlShortcutOption.getWidgetId(), shortcutName, icon, controlId, enabledStatus);
            preferenceManager.saveMap(shortcutControlMap);
        } else {
            TraceLog.log(Log.INFO, "ControlShortcutProvider:", "else invoked in updateShortcutViewStatus() :: "
                    + util.getShortcutName(context, controlShortcutOption.getControlId())
                    + "Widget ID is :" + controlShortcutOption.getWidgetId());
        }

    }

    /**
     * @brief : This method is used to update the shortcut status
     * @param context : Context
     * @param shortcutControlMap : map
     */
    public void updateShortcutViewStatus(Context context, Map<String, ShortcutControlListItem> shortcutControlMap) {
        TraceLog.entryLog();
        if (VehicleControlsInterfaceManager.getInstance().isControlServiceInterfaceNull()) {
            TraceLog.log(Log.INFO, "ControlShortcutProvider:", "isControlServiceInterfaceNull is null");
            VehicleControlsInterfaceManager.getInstance().bindService(context.getApplicationContext(),
                    VehicleHmiConstants.ControlBindMode.CONTROL_SHORTCUT);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    updateShortcutWithSharedPreferenceData(context, shortcutControlMap);
                }
            }, 800);
        } else {
            TraceLog.log(Log.INFO, "ControlShortcutProvider:",
                    "updateShortcutViewStatus(): ControlServiceInterface is not null");
            updateShortcutWithSharedPreferenceData(context, shortcutControlMap);
        }
        TraceLog.exitLog();

    }

    /**
     * @param context : context
     * @param shortcutControlMap : control shortcut map
     * @brief : This method is used to update the shortcut status
     */
    public void updateShortcutWithSharedPreferenceData(Context context,
                                                       Map<String, ShortcutControlListItem> shortcutControlMap) {
        TraceLog.entryLog();
        Drawable drawable = null;
        Icon icon = null;
        boolean enabledStatus = false;
        if (shortcutControlMap != null && !shortcutControlMap.isEmpty()) {
            TraceLog.log(Log.WARN, "ControlShortcutProvider",
                "updateShortcutWithSharedPreferenceData:: " + shortcutControlMap.size());
            for (Map.Entry<String, ShortcutControlListItem> item: shortcutControlMap.entrySet()) {
                if (null != item.getValue()) {
                    ShortcutControlListItem shortcutControlListItem = item.getValue();
                    if (shortcutControlListItem.getControlShortcutId()
                            != VehicleHmiConstants.INVALID_INT_VALUE
                            && shortcutControlListItem.getControlId()
                            != VehicleHmiConstants.INVALID_INT_VALUE) {
                        int controlId =  shortcutControlListItem.getControlId();
                        if (controlId == VsmServiceInterfaceConstants
                                .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT) {
                            drawable = new Util().getControlDrawable(context, controlId,
                                    (getActualControlShortcutStatus(
                                            VsmServiceInterfaceConstants.Kind
                                                    .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION)
                                            == 1 ? true : false));
                        } else {
                            drawable = new Util().getControlDrawable(context, controlId,
                                    (getActualControlShortcutStatus(
                                            new Util().getActualControlId(controlId)) == 1 ? true : false));
                        }
                        icon = new Util().getIconFromDrawable(drawable);
                        enabledStatus = new Util().getControlAvailability(controlId,
                                (getActualControlShortcutStatus(
                                        new Util().getActualControlId(controlId)) == 1 ? true : false));
                        String shortcutName = new Util().getShortcutName(context, controlId);
                        updateShortcut(context, shortcutControlListItem.getControlShortcutId(),
                                shortcutName, icon, controlId, enabledStatus);
                    }
                }
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @param context : context
     * @param shortcutControlMap : control shortcut map
     * @brief : This method is used to update the dd shortcut status
     */
    public void updateShortcutOnDriverDistraction(Context context,
                                                  Map<String, ShortcutControlListItem> shortcutControlMap) {
        TraceLog.entryLog();
        Util util = new Util();
        Drawable drawable = null;
        Icon icon = null;
        boolean enabledStatus;
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context.getApplicationContext());
        if (null != shortcutControlMap && !shortcutControlMap.isEmpty()
                && null != appWidgetManager) {
            TraceLog.log(Log.WARN, "ControlShortcutProvider",
                "updateShortcutOnDriverDistraction:: " + shortcutControlMap.size());
            for (Map.Entry<String, ShortcutControlListItem> item: shortcutControlMap.entrySet()) {
                if (null != item.getValue()) {
                    ShortcutControlListItem shortcutControlListItem = item.getValue();
                    if (shortcutControlListItem.getControlShortcutId() != VehicleHmiConstants.INVALID_INT_VALUE
                            && shortcutControlListItem.getControlId() != VehicleHmiConstants.INVALID_INT_VALUE) {
                        mData.setDriverDistractionStatus(true);
                        if (isInEditMode(shortcutControlListItem.getControlShortcutId(),
                                appWidgetManager)) {
                            Log.d("CONTROLSHORTCUT", "updateShortcutOnDriverDistraction setDD TRUE");
                            int controlId =  shortcutControlListItem.getControlId();
                            drawable = util.getDisabledControlDrawable(context, controlId);
                            String shortcutName = util.getShortcutName(context, controlId);
                            icon = util.getIconFromDrawable(drawable);
                            enabledStatus = false;
                            updateShortcut(context, shortcutControlListItem.getControlShortcutId(),
                                    shortcutName, icon, controlId, enabledStatus);
                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param context : context
     * @param shortcutControlMap : shortcutControlMap
     * @brief : This method is used to update the shortcut status when dd changes
     */
    public void updateShortcutOnDdChanges(Context context,
                                          Map<String, ShortcutControlListItem> shortcutControlMap) {
        TraceLog.entryLog();
        Log.d("CONTROLSHORTCUT", "updateShortcutOnDdChanges setDriverDistraction FALSE");
        mData.setDriverDistractionStatus(false);
        Util util = new Util();
        Drawable drawable = null;
        Icon icon = null;
        boolean enabledStatus = false;
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context.getApplicationContext());
        if (null != shortcutControlMap && !shortcutControlMap.isEmpty()
                && null != appWidgetManager) {
            TraceLog.log(Log.WARN, "ControlShortcutProvider",
                "updateShortcutOnDdChanges:: " + shortcutControlMap.size());
            for (Map.Entry<String, ShortcutControlListItem> item: shortcutControlMap.entrySet()) {
                if (null != item.getValue()) {
                    ShortcutControlListItem shortcutControlListItem = item.getValue();
                    if (shortcutControlListItem.getControlShortcutId() != VehicleHmiConstants.INVALID_INT_VALUE
                            && shortcutControlListItem.getControlId() != VehicleHmiConstants.INVALID_INT_VALUE) {
                        if (isInEditMode(shortcutControlListItem.getControlShortcutId(),
                                appWidgetManager)) {
                            int controlId =  shortcutControlListItem.getControlId();
                            if (controlId
                                    == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT) {
                                drawable = new Util().getControlDrawable(context, controlId,
                                        (getActualControlShortcutStatus(
                                                VsmServiceInterfaceConstants.Kind
                                                        .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION)
                                                == 1 ? true : false));
                            } else {
                                drawable = new Util().getControlDrawable(context, controlId,
                                        (getActualControlShortcutStatus(
                                                new Util().getActualControlId(controlId)) == 1 ? true : false));
                            }

                            icon = util.getIconFromDrawable(drawable);
                            String shortcutName = util.getShortcutName(context, controlId);
                            enabledStatus = new Util().getControlAvailability(controlId,
                                    (getActualControlShortcutStatus(new Util()
                                            .getActualControlId(controlId)) == 1 ? true : false));
                            updateShortcut(context, shortcutControlListItem.getControlShortcutId(),
                                    shortcutName, icon, controlId, enabledStatus);
                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param context    : context.
     * @param controlId  : Control id.
     * @param shortcutId : shortcut id.
     * @param title      : title.
     * @param icon       : icon.
     * @param isEnabled  :  working condition status
     * @brief Method to update shortcut information.
     */
    public void updateShortcut(Context context, int controlId, int shortcutId,
                               String title, Icon icon, boolean isEnabled) {
        registerControlShortcutReceiver(context);
        Log.d("CONTROLSHORTCUT", "updateShortcut()::" + title
            + " Shortcut Id: " + shortcutId + "Control Id:" + controlId + "enabled:" + isEnabled);
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT,
                "updateShortcut():: " + title + " Shortcut Id: " + shortcutId
                        + "Control Id:" + controlId + "Enabled: " + isEnabled);
        updateShortcut(context, shortcutId,
                title, icon, controlId, isEnabled);
    }

    /**
     * @param context    : context.
     * @param shortcutId : shortcut id.
     * @param title      : title.
     * @param icon       : icon.
     * @brief Method to update shortcut information.
     */
    public void updateShortcut(Context context, int shortcutId,
                               String title, Icon icon, int controlId, boolean enabled) {
        TraceLog.entryLog();
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT2,
            "updateShortcut():: " + title
                + " Shortcut Id: " + shortcutId + "Control Id:" + controlId + "enabled:" + enabled);
        Log.d("CONTROLSHORTCUT", "updateShortcut()::"
                + title + " enabled: " + enabled + " Shortcut Id: " + shortcutId + " controlId " + controlId);

        TraceLog.log(Log.INFO, "ControlShortcutProvider:", "updateShortcut():: "
            + title + " enabled: " + enabled + " Shortcut Id: " + shortcutId);
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context.getApplicationContext());
        if (appWidgetManager != null) {
            Bundle bundle = new Bundle();
            bundle.putString(VsmServiceInterfaceConstants.SHORTCUT_NAME_KEY, title);
            bundle.putInt(VehicleHmiConstants.CONTROL_ITEM_ID, controlId);
            bundle.putInt(VehicleHmiConstants.CONTROL_SHORTCUT_ID, shortcutId);
            bundle.putBoolean(VehicleHmiConstants.EXTRA_EXTERNAL_UPDATE, false);
            bundle.putBoolean(VehicleHmiConstants.EXTRA_SHORTCUT_IS_UPDATED, true);
            bundle.putBoolean(VehicleHmiConstants.EXTRA_SHORTCUT_RECOVERY_MODE, false);
            bundle.putBoolean(VehicleHmiConstants.WIDGET_SHORTCUT_STATUS, enabled);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "updateShortcut shortcutId " + shortcutId);
            int layoutId;

            boolean isInEditMode = isInEditMode(shortcutId, appWidgetManager);
            if (isInEditMode) {
                layoutId = R.layout.shortcut_layout_editmode;
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT2_EDIT_MODE,
                    "title" + title);
            } else {
                layoutId = R.layout.shortcut_layout;
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_NON_EDIT_MODE,
                    "title" + title);
            }

            int disabledTextColor = Util.getColorFromResourceManager(context,
                    UiResourceConstant.COLOR_WIDGET_TEXT_DISABLED);
            int enabledTextColor = Util.getColorFromResourceManager(context,
                    UiResourceConstant.COLOR_WIDGET_TEXT_DEFAULT);
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), layoutId);
            if (null != icon) {
                remoteViews.setImageViewIcon(R.id.image_view_shortcut_icon, icon);
            }
            remoteViews.setTextViewText(R.id.text_view_shortcut_name, title);
            remoteViews.setTextColor(R.id.text_view_shortcut_name, enabled ? enabledTextColor : disabledTextColor);

            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "ShortCut name is  : " + title
                    + " controlId : " + controlId);

            Intent intent = new Intent(context, ControlShortCutProvider.class);
            intent.setAction(VsmServiceInterfaceConstants.ACTION_WIDGET_CLICKED);
            intent.putExtras(bundle);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, controlId, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT);
            remoteViews.setOnClickPendingIntent(R.id.relative_layout_shortcut_container, pendingIntent);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "updateShortcut enabled " + enabled);

            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT2,
                "updateShortcut():: " + title
                    + " Shortcut Id: " + shortcutId + "Control Id:" + controlId + "enabled:" + enabled);
            appWidgetManager.updateAppWidgetOptions(shortcutId, bundle);
            try {
                appWidgetManager.updateAppWidget(shortcutId, remoteViews);
            } catch (Resources.NotFoundException ex) {
                TraceLog.exceptionLog("VehicleSettingsContainerFragment NotFoundException ", ex);
            }
        } else {
            mLoggerInstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ControlShortCutProvider updateShortcut appWidgetManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @param context          : Current context
     * @param appWidgetIds     : array of updated widget Ids
     * @param appWidgetManager : Instance of AppwidgetManager
     * @brief Method to trigger broadcast to Service
     */
    private void updateShortcuts(Context context, int[] appWidgetIds, AppWidgetManager appWidgetManager) {

        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT3,
            "updateShortcut():: appWidgetIds" + Arrays.toString(appWidgetIds));
        SharedPreferenceManager preferenceManager = new SharedPreferenceManager(context);
        Map<String, ShortcutControlListItem> listItemMap = preferenceManager.getSavedMap();
        if (SystemSettingsInterfaceManager.getInstance().isSystemSettingServiceInterfaceNull()) {
            SystemSettingsInterfaceManager.getInstance().bindSystemSettingsService(context.getApplicationContext());
        }
        if (VehicleControlsInterfaceManager.getInstance().isControlServiceInterfaceNull()) {
            VehicleControlsInterfaceManager.getInstance().bindService(context.getApplicationContext(),
                    VehicleHmiConstants.ControlBindMode.CONTROL_SHORTCUT);
            Handler bindHandler = new Handler();
            bindHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    update(context, appWidgetIds, appWidgetManager, preferenceManager, listItemMap);
                }
            }, 350);

        } else {
            update(context, appWidgetIds, appWidgetManager, preferenceManager, listItemMap);
        }
    }

    /**
     * @param context           : Current context.
     * @param appWidgetIds      : array of updated widget Ids.
     * @param appWidgetManager  : Instance of AppwidgetManager.
     * @param preferenceManager : Instance of sharedPreference.
     * @param listItemMap       : Map from Preference.
     * @brief Method to trigger broadcast to Service
     */
    private void update(Context context, int[] appWidgetIds, AppWidgetManager appWidgetManager,
                        SharedPreferenceManager preferenceManager, Map<String, ShortcutControlListItem> listItemMap) {
        for (int appWidgetId : appWidgetIds) {
            boolean isDataCorrupted = appWidgetManager.getAppWidgetInfo(appWidgetId) == null;
            if (isDataCorrupted) {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_DATA_CORRUPTED,
                        "appWidgetId:" + appWidgetId);
                deleteShortcuts(context, appWidgetIds, isDataCorrupted);
                continue;
            }
            if (preferenceManager.containsWidgetId(String.valueOf(appWidgetId)) && !listItemMap.isEmpty()) {
                ShortcutControlListItem shortcutControlListItem = listItemMap.get(String.valueOf(appWidgetId));
                if (shortcutControlListItem.getControlShortcutId() == VehicleHmiConstants.VALUE_INVALID) {
                    shortcutControlListItem.setControlShortcutId(appWidgetId);
                }
                if (VehicleControlsInterfaceManager
                        .getInstance().isShortcutSavedForCurrentProfile(shortcutControlListItem.getControlId())) {
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT3,
                            +shortcutControlListItem.getControlShortcutId()
                                    + " registered for current profile");
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "updateShortcuts()  shortcutcontrolId"
                                    + shortcutControlListItem.getControlShortcutId()
                                    + " registered for current profile");
                    updateShortcutView(context, shortcutControlListItem);
                } else {
                    recoveryMode(context, appWidgetIds, appWidgetManager, appWidgetId);
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT3,
                            +shortcutControlListItem.getControlId() + " not registered for current profile");
                    Log.d("CONTROLSHORTCUT",
                            "updateShortcuts() :ControlsShortcutId Id "
                                    + shortcutControlListItem.getControlId() + " not registered for current profile");
                }
            } else {
                recoveryMode(context, appWidgetIds, appWidgetManager, appWidgetId);
            }
        }
    }

    /**
     * @param context          : Current context.
     * @param appWidgetIds     : array of updated widget Ids.
     * @param appWidgetManager : Instance of AppwidgetManager.
     * @param appWidgetId      : appWidget id.
     * @brief Method to trigger recoveryMode
     */
    private void recoveryMode(Context context, int[] appWidgetIds, AppWidgetManager appWidgetManager, int appWidgetId) {
        Bundle bundle = appWidgetManager.getAppWidgetOptions(appWidgetId);
        int controlId = bundle.getInt(VehicleHmiConstants.CONTROL_ITEM_ID,
                VehicleHmiConstants.INVALID_CONTROL_ID);
        boolean isRecoveryMode = bundle.getBoolean(VehicleHmiConstants.EXTRA_SHORTCUT_RECOVERY_MODE, false);
        updateShortcut(context, appWidgetId, Util.getStringResource(context,
                UiResourceConstant.SHORTCUT_LOADING), null,
                controlId, true);
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUTS_ELSE,
                "appWidgetId:" + appWidgetId);
        Log.d("CONTROLSHORTCUT",
                "updateShortcuts() :Control Id " + controlId + " isRecoveryMode " + isRecoveryMode);
        if (controlId != VehicleControlServiceInterfaceConstants.INVALID_VALUE) {
            if (isRecoveryMode) {
                mLoggerInstance.warn(
                        VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUTS_ELSE,
                        "Shortcut recovered id:" + Arrays.toString(appWidgetIds));
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "Shortcut recovered id = "
                        + Arrays.toString(appWidgetIds));
                int[] appwidgetIdArr = new int[]{appWidgetId};
                Intent intent = new Intent(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE);
                intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_ACTION,
                        VsmServiceInterfaceConstants.ShortcutAction.UPDATE);
                intent.putExtra(VsmServiceInterfaceConstants.KEY_WIDGET_IDS, appwidgetIdArr);
                intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_CONTROL_ID, controlId);
                context.sendBroadcast(intent);
            }
        }
    }

    /**
     * @param context      : Current context
     * @param appWidgetIds : array of updated widget Ids
     * @brief Method to trigger broadcast to Service
     */
    private void deleteShortcuts(Context context, int[] appWidgetIds, boolean isCorruptedData) {
        /* Update shortcut view on deleting individual view */
        SharedPreferenceManager preferenceManager = new SharedPreferenceManager(context.getApplicationContext());
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        for (int appWidgetId : appWidgetIds) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " delete appWidgetId " + appWidgetId);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_DELETE_SHORTCUT,
                    "Delete Shortcut " + appWidgetId + " IsCorrupted: " + isCorruptedData);
            preferenceManager.deleteSavedShortcut(appWidgetId);
            if (!isCorruptedData) {
                Bundle bundle = new Bundle();
                bundle.putBoolean(KEY_DELETE_SHORTCUT, true);
                if (appWidgetManager != null) {
                    appWidgetManager.updateAppWidgetOptions(appWidgetId, bundle);
                    appWidgetManager.updateAppWidget(appWidgetId, null);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "appWidgetManager is null ");
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " Corrupted Data inside deleteShortcuts()");
            }

        }
        Util.saveEcMirrorWidgetId(context, VehicleHmiConstants.PREFS_KEY_EC_MIRROR,
                VehicleHmiConstants.INVALID_INT_VALUE);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " deleteShortcuts ");
        Intent intent = new Intent(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE);
        intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_ACTION,
                VsmServiceInterfaceConstants.ShortcutAction.DELETE);
        intent.putExtra(VsmServiceInterfaceConstants.KEY_WIDGET_IDS, appWidgetIds);
        context.sendBroadcast(intent);

    }

    /**
     * @brief : This method is used to update the view status
     */
    private void updateControlView(int controlId, int shortcutId, Context context) {
        TraceLog.entryLog();
        switch (controlId) {
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                VehicleControlsInterfaceManager
                        .getInstance().setStatus(new Util().getActualControlId(controlId), getControlShortcutStatus(
                        VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS));
                sendBroadCastData(context, controlId, shortcutId);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                VehicleControlsInterfaceManager
                        .getInstance().setStatus(new Util().getActualControlId(controlId), getControlShortcutStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST));
                sendBroadCastData(context, controlId, shortcutId);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                VehicleControlsInterfaceManager
                        .getInstance().setStatus(new Util().getActualControlId(controlId), getControlShortcutStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP));
                sendBroadCastData(context, controlId, shortcutId);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                VehicleControlsInterfaceManager
                        .getInstance().setStatus(new Util().getActualControlId(controlId), getControlShortcutStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE));
                sendBroadCastData(context, controlId, shortcutId);
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @param context : context
     * @param controlId : controlId
     * @param shortcutId : shortcutId
     * @brief : this method is used to send broadcast data.
     */
    private void sendBroadCastData(Context context, int controlId, int shortcutId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "ControlShortcutProvider:", "sendBroadCastData()");
        Intent intent = new Intent(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE);
        intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_ACTION,
                VsmServiceInterfaceConstants.ShortcutAction.CLICK_ON_UPDATE);
        intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_CONTROL_ID, controlId);
        intent.putExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_WIDGET_ID, shortcutId);
        context.sendBroadcast(intent);
        TraceLog.exitLog();
    }

    /**
     * @param controlId : control id
     * @return int
     * @brief : This method is used to get the updated status of corresponding control id
     */
    public int getControlShortcutStatus(int controlId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        int statusValue = VehicleHmiConstants.INVALID_INT_VALUE;
        if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP) {
            statusValue = VehicleControlsInterfaceManager.getInstance().getStatus(controlId);
            if (statusValue == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                    || statusValue == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                statusValue = VehicleHmiConstants.PowerSideStep.DEPLOY;
            } else {
                statusValue = VehicleHmiConstants.PowerSideStep.RETRACT;
            }
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE) {
            statusValue = VehicleControlsInterfaceManager.getInstance()
                    .getStatus(controlId)
                    == VehicleHmiConstants.DEFAULT_INT_VALUE
                    ? VehicleHmiConstants.DEFAULT_INT_VALUE_ONE :
                    VehicleHmiConstants.DEFAULT_INT_VALUE;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST) {
            /* statusValue = VehicleControlsInterfaceManager.getInstance()
                    .getStatus(controlId); ///if user clicked ion case 0 stored in
                    property value map in vehicle service*/
            statusValue = VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {
            if (VehicleControlsInterfaceManager.getInstance()
                    .getStatus(controlId)
                    == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                statusValue = VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;
            } else if (VehicleControlsInterfaceManager.getInstance()
                    .getStatus(controlId)
                    == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                statusValue = VehicleHmiConstants.DEFAULT_INT_VALUE;
            } else {
                statusValue = VehicleHmiConstants.DEFAULT_INT_VALUE_TWO;
            }
        } else {
            TraceLog.log(Log.INFO, "ControlShortCutProvider:", "else in getControlShortcutStatus()");
        }
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_GET_CONTROL_SHORTCUT_STATUS,
                "controlId: " + controlId + "status: " + statusValue);
        return statusValue;
    }


    /**
     * @param controlId : controlId
     * @return : value
     * @brief : This method is used to get the updated status of corresponding control id
     */
    public int getActualControlShortcutStatus(int controlId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return VehicleControlsInterfaceManager.getInstance()
                .getStatus(controlId);
    }


    /**
     * @return getThirdRowHeadRestWorkingCondition
     * @brief : This method is used to get the working condition of Third row Head Rest.
     */
    public int getThirdRowHeadRestWorkingCondition() {
        return VehicleControlsInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION);
    }

    /**
     * @param context   : Current Context
     * @param controlId : ControlId of control item
     * @brief Method to launch cameras
     */
    public void loadCamera(Context context, int controlId) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_LOAD_CONTROLS);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "Control Id of camera launched on shortcut click" + controlId);
        mIActivityManager = ActivityManager.getService();
        Intent sendIntent = new Intent();
        sendIntent.setClassName(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME,
                VehicleHmiConstants.REAR_VIEW_CAMERA_ACTIVITY_NAME);
        sendIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int cameraLaunchMode = VehicleHmiConstants.INVALID_INT_VALUE;
        if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.REAR_VIEW_CAMERA_ANALOG;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.SURROUND_VIEW_CAMERA;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.FORWARD_FACING_CAMERA;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.CARGO_CAMERA;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.TRG;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.AUX_CAMERA_1;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.AUX_CAMERA_2;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.LEFT_MIRROR_VIEW;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.RIGHT_MIRROR_VIEW;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.TRAILER_SURROUND_CAM;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.TRAILER_SURROUND_FRONT_VIEW;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.TRAILER_SURROUND_REAR_VIEW;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.TRAILER_SURROUND_LEFT_VIEW;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.TRAILER_SURROUND_RIGHT_VIEW;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.TOP_PLUS_FRONT_CAMERA;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.TOP_PLUS_REAR_CAMERA;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.FRONT_CROSS_PATH_CAMERA;
        } else if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA) {
            cameraLaunchMode = VehicleHmiConstants.CameraType.REAR_CROSS_PATH_CAMERA;
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "Control Id of camera launched on shortcut click" + controlId);
        }

        String topActivity = getTopActivityName();
        if (cameraLaunchMode != VehicleHmiConstants.INVALID_INT_VALUE
                && topActivity != null && !topActivity.equals(VehicleHmiConstants.REAR_VIEW_CAMERA_PACKAGE_NAME)) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_LOAD_CAMERA, cameraLaunchMode);
            sendIntent.putExtra(VehicleHmiConstants.CAMERA_LAUNCH_MODE, cameraLaunchMode);
            sendIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(sendIntent);
        }
    }

    /**
     * @brief Method to register the Shortcut update handling receiver
     */
    private void registerControlShortcutReceiver(Context context) {
        if (mShortCutUpdateReceiver == null) {
            Log.d("CONTROLSHORTCUT",
                    " mShortCutUpdateReceiver is null ");
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_REGISTER_CONTROL_SHORTCUT,
                    "mShortCutUpdateReceiver is null ");
            mShortCutUpdateReceiver = ControlShortcutUpdateViewReceiver.getInstance();
            IntentFilter intentFilter = new IntentFilter(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
            mShortCutUpdateReceiver.register(context.getApplicationContext(), intentFilter);

        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    " mShortCutUpdateReceiver not null");
        }
    }

    /**
     * @brief Method to update the Shortcut views with list
     */
    public void updateShortcutViews(Context context, int[] appWidgetIds,
                                    ArrayList<VehicleControlShortcutOption> shortcutControlListItems) {
        Log.d("CONTROLSHORTCUT", "updateShortcutViews()...");
        Util util = new Util();
        for (VehicleControlShortcutOption shortcutOption : shortcutControlListItems) {
            for (int widgetId : appWidgetIds) {
                if (shortcutOption.getControlId() == widgetId) {
                    Drawable drawable = null;
                    int controlId = shortcutOption.getControlId();
                    String shortcutName = util.getShortcutName(context, controlId);
                    drawable = util.getControlDrawable(context, controlId,
                            (getActualControlShortcutStatus(new Util().getActualControlId(controlId))
                                    == 1 ? true : false));
                    Icon icon = util.getIconFromDrawable(drawable);
                    /*boolean enabledStatus = shortcutOption.getWorkingConditionStatus()
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE;*/
                    boolean enabledStatus = new Util().getControlAvailability(controlId,
                            (getActualControlShortcutStatus(new Util().getActualControlId(controlId))
                                    == 1 ? true : false));
                    updateShortcut(context, widgetId, shortcutName, icon, controlId, enabledStatus);
                }
            }
        }
    }

    /**
     * @brief Method to update the Shortcut views
     */
    public void updateShortcutEnableStatus(Context context,
                                           ArrayList<VehicleControlShortcutOption> controlShortcutOptions) {

        if (VehicleControlsInterfaceManager.getInstance().isControlServiceInterfaceNull()) {
            VehicleControlsInterfaceManager.getInstance().bindService(context.getApplicationContext(),
                    VehicleHmiConstants.ControlBindMode.CONTROL_SHORTCUT);
        } else {
            Log.d("CONTROLSHORTCUT", "ControlServiceInterface is not null");
        }
        Log.d("CONTROLSHORTCUT", "updateShortcutEnableStatus()");
        Util util = new Util();
        SharedPreferenceManager preferenceManager = new SharedPreferenceManager(context);
        Map<String, ShortcutControlListItem> shortcutControlMap = preferenceManager.getSavedMap();
        if (shortcutControlMap != null) {
            TraceLog.log(Log.WARN, "ControlShortcutProvider",
                    "updateShortcutEnableStatus:: shortcutControlMap" + shortcutControlMap.size());
        }
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                for (VehicleControlShortcutOption shortcutOption : controlShortcutOptions) {
                    if (shortcutOption.getWidgetId() != INVALID_VALUE) {
                        Drawable drawable = null;
                        shortcutControlMap.put(String.valueOf(shortcutOption.getWidgetId()),
                                util.getShortcutControlItem(shortcutOption));
                        int controlId = shortcutOption.getControlId();
                        String shortcutName = util.getShortcutName(context, controlId);
                        boolean distractionStatus = mData.getDriverDistractionStatus();
                        boolean enabledStatus;
                        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
                        if (distractionStatus && isInEditMode(shortcutOption.getWidgetId(), appWidgetManager)) {
                            enabledStatus = false;
                        } else {
                            enabledStatus = new Util().getControlAvailability(controlId,
                                    (getActualControlShortcutStatus(new Util().getActualControlId(controlId))
                                            == 1 ? true : false));
                        }
                        if (enabledStatus) {
                            if (controlId == VsmServiceInterfaceConstants
                                    .Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT) {
                                drawable = new Util().getControlDrawable(context, controlId,
                                        (getActualControlShortcutStatus(
                                                VsmServiceInterfaceConstants.Kind
                                                        .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION)
                                                == 1 ? true : false));

                            } else {
                                drawable = util.getControlDrawable(context, controlId,
                                        (getActualControlShortcutStatus(new Util().getActualControlId(controlId))
                                                == 1 ? true : false));
                            }
                        } else {
                            drawable = util.getDisabledControlDrawable(context, controlId);
                        }
                        Icon icon = util.getIconFromDrawable(drawable);
                        updateShortcut(context, shortcutOption.getWidgetId(), shortcutName, icon, controlId,
                                enabledStatus);
                        int vehicleSpeed = mVsmServiceInterfaceManager
                                .getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO);
                        Log.d("CONTROLSHORTCUT",
                                "updateShortcutEnableStatus() shortcutName "
                                        + shortcutName + " controlId " + controlId
                                        + " shortcutName "
                                        + util.getShortcutName(context, shortcutOption.getControlId())
                                        + "Widget ID is :" + shortcutOption.getWidgetId() + "enable status"
                                        + enabledStatus + "distraction status" + distractionStatus
                                        + "vehicle speed" + vehicleSpeed);
                    } else {
                        TraceLog.log(Log.WARN, "ControlShortcutProvider:",
                                "else invoked in updateShortcutEnableStatus() :: "
                                        + util.getShortcutName(context, shortcutOption.getControlId())
                                        + "Widget ID is :" + shortcutOption.getWidgetId());
                    }
                }

                preferenceManager.saveMap(shortcutControlMap);
            }
        }, 600);
    }

    /**
     * @brief Method to update the single Shortcut view
     */
    public void updateShortcutView(Context context, ShortcutControlListItem controlListItem) {
        TraceLog.entryLog();
        if (null != controlListItem) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT_VIEW,
                "shortcutControlListItem:" + controlListItem.toString());
            TraceLog.log(Log.WARN, "ControlShortcutProvider:",
                "updateShortcutView : ShortcutControlListItem:"
                    + controlListItem.toString());
        }
        if (VehicleControlsInterfaceManager.getInstance().isControlServiceInterfaceNull()) {
            Log.d("CONTROLSHORTCUT",
                    "updateShortcutView : ControlServiceInterface is NULL bindService ongoing...");
            VehicleControlsInterfaceManager.getInstance().bindService(context.getApplicationContext(),
                    VehicleHmiConstants.ControlBindMode.CONTROL_SHORTCUT);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    updateShortcutView(context, controlListItem, true);
                }
            }, 800);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT_VIEW,
                "ControlServiceInterface is not null");
            Log.d("CONTROLSHORTCUT",
                    "updateShortcutView : ControlServiceInterface is not null");
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    updateShortcutView(context, controlListItem, false);
                }
            }, 15);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the single Shortcut view
     */
    public void updateShortcutView(Context context, ShortcutControlListItem controlListItem,
                                   boolean controlInterfaceStatus) {
        TraceLog.entryLog();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context.getApplicationContext());
        if (null != controlListItem) {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_PROVIDER_UPDATE_SHORTCUT_VIEW2,
                "with ControlServiceInterface :: "
                    + controlInterfaceStatus
                    + "shortcutControlListItem:"
                    + controlListItem.toString());
        }
        Log.d("CONTROLSHORTCUT",
                "updateShortcutView : with ControlServiceInterface :: "
                        + controlInterfaceStatus);
        Util util = new Util();
        boolean driverDistractionStatus1 = mData.getDriverDistraction();
        int vehicleSpeedStatus = mVsmServiceInterfaceManager
                .getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO);
        Log.d("CONTROLSHORTCUT", "ControlShortcutProvider:"
                + "getDriverDistraction= " + driverDistractionStatus1
                + "vehicleSpeedStatus= " + vehicleSpeedStatus);
        mData.setmDriverDistractionStatus(mVsmServiceInterfaceManager
                .getStatus(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3));
        boolean enabledStatus;
        if (controlListItem != null) {
            Drawable drawable = null;
            int controlId = controlListItem.getControlId();

            Log.d("CONTROLSHORTCUT", "VHMI CSP updateShortcutView isInEditMode : "
                    + isInEditMode(controlListItem.getControlShortcutId(), appWidgetManager)
                    + " DriverDistraction : " + mData.getDriverDistractionStatus()
                    + " vehicleSpeedStatus : " + vehicleSpeedStatus);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SHORTCUT_VIEW, "isInEditMode : "
                    + isInEditMode(controlListItem.getControlShortcutId(), appWidgetManager)
                    + " DriverDistraction : " + mData.getDriverDistractionStatus()
                    + " vehicleSpeedStatus : " + vehicleSpeedStatus);

            if (mData.getDriverDistractionStatus()
                    && isInEditMode(controlListItem.getControlShortcutId(), appWidgetManager)) {
                enabledStatus = false;
            } else {
                enabledStatus = new Util().getControlAvailability(controlId,
                        (getActualControlShortcutStatus(new Util().getActualControlId(controlId)) == 1 ? true : false));
            }
            if (enabledStatus) {
                Log.d("CONTROLSHORTCUT", "VHMI updateShortcutView enableStatus : " + enabledStatus);
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SHORTCUT_VIEW_ENABLE_STATUS,
                        enabledStatus);
                if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT) {
                    drawable = new Util().getControlDrawable(context, controlId,
                            (getActualControlShortcutStatus(
                                    VsmServiceInterfaceConstants.Kind
                                            .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION)
                                    == 1 ? true : false));
                } else {
                    drawable = new Util().getControlDrawable(context, controlId, (getActualControlShortcutStatus(
                                    new Util().getActualControlId(controlId)) == 1 ? true : false));
                }

            } else {
                drawable = new Util().getDisabledControlDrawable(context, controlId);
            }
            Icon icon = util.getIconFromDrawable(drawable);

            String shortcutName = util.getShortcutName(context, controlId);
            VehicleControlsInterfaceManager interfaceManager = VehicleControlsInterfaceManager.getInstance();
            int previousShortcutId = interfaceManager.getStatus(controlListItem.getControlId());
            Log.d("CONTROLSHORTCUT", "updateShortcutView: previousShortcutId "
                + previousShortcutId + " updatedShortcutId" + controlListItem.getControlShortcutId()
                + " enable status: " + enabledStatus + ",name:" + shortcutName);
            updateShortcut(context, controlListItem.getControlShortcutId(), shortcutName, icon,
                    controlId, enabledStatus);
            if (previousShortcutId == INVALID_VALUE || previousShortcutId != controlListItem.getControlShortcutId()) {
                interfaceManager.saveShortCut(controlListItem.getControlId(),
                        controlListItem.getControlShortcutId());
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to launch camera app in vehicle settings
     */
    private void launchCameraApp(Context context) {
        if (context != null) {
            Intent intent = context.getPackageManager()
                    .getLaunchIntentForPackage(VehicleHmiConstants.PACKAGE_VEHICLE_HMI);
            if (intent != null) {
                intent.putExtra(VEHICLE_CAMERAS_EXTRA, true);
            }
            context.startActivity(intent);
        }
    }

    /**
     * @brief : This method is used to launch camera app in vehicle settings
     * @param context : Context
     */
    private void launchTrailerCamSettings(Context context) {
        if (context != null) {
            Intent intent = context.getPackageManager()
                    .getLaunchIntentForPackage(VehicleHmiConstants.PACKAGE_VEHICLE_HMI);
            if (intent != null) {
                intent.putExtra(VEHICLE_360CAMERAS_EXTRA, true);
            }
            context.startActivity(intent);
        }
    }

    /**
     * @param shortcutId       : Current shortcutId
     * @param appWidgetManager : deleted Widget Ids
     * @brief Method check whether the user is in edit mode or not
     */
    public boolean isInEditMode(int shortcutId, AppWidgetManager appWidgetManager) {
        TraceLog.entryLog();
        Bundle bundle = appWidgetManager.getAppWidgetOptions(shortcutId);
        boolean isEditMode = false;
        if (bundle != null) {
            isEditMode = bundle.getBoolean(VehicleHmiConstants.EXTRA_EDIT_MODE);
        }

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "isInEditMode: " + isEditMode);
        TraceLog.exitLog();
        return isEditMode;
    }

    /**
     * @param context                  : shortcut Id
     * @param controlShortcutListItems : Instance of shortcutList
     * @brief Method to filter out invalid Widget Id from list
     */
    public ArrayList<ShortcutControlListItem> filterValidShortcuts(Context context,
                                                                   ArrayList<ShortcutControlListItem>
                                                                           controlShortcutListItems) {
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_SHORTCUT_VIEW,
                "filterValidShortcuts");
        ArrayList<ShortcutControlListItem> filteredShortcutList = new ArrayList<>();
        if (context != null) {
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context.getApplicationContext());
            for (ShortcutControlListItem shortcutListItem : controlShortcutListItems) {
                if (shortcutListItem != null) {
                    int widgetId = shortcutListItem.getControlShortcutId();
                    if (widgetId != INVALID_VALUE
                            && appWidgetManager.getAppWidgetInfo(widgetId) == null) {
                        deleteShortcuts(context, new int[]{widgetId}, VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                        shortcutListItem.setControlShortcutId(INVALID_VALUE);
                    }
                    filteredShortcutList.add(shortcutListItem);
                }
            }
        } else {
            TraceLog.log(Log.INFO, "ControlShortCutProvider: filteredShortcutList", "Context null " + context);
        }
        return filteredShortcutList;
    }

    /**
     * @brief Method to reset Custom shortcuts on clear personal data.
     * @param context : Instance of Context
     */
    public void resetCustomShortcuts(Context context) {
        if (context != null) {
            SharedPreferenceManager preferenceManager = new SharedPreferenceManager(context);
            preferenceManager.resetAllShortcuts();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "resetCustomShortcuts context null");
        }
    }

    /**
     * @brief Method to get the top activityName.
     */
    public String getTopActivityName() {
        TraceLog.entryLog();
        String activityName = "";
        if (mIActivityManager != null) {
            try {
                List<ActivityManager.StackInfo> allStackInfo = mIActivityManager.getAllStackInfos();
                if (allStackInfo != null && allStackInfo.size() > 0 && allStackInfo.get(0).topActivity != null) {
                    activityName = allStackInfo.get(0).topActivity.getPackageName();
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "getTopActivityName topActivityName = " + activityName);
                }
            } catch (RemoteException ex) {
                TraceLog.exceptionLog("getTopActivityName RemoteException", ex);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "IActivityManager instance is null!");
        }
        TraceLog.exitLog();
        return activityName;
    }

    /**
     * @brief This Method is used to launch Trailer Surround Camera
     * @param context : Context
     */
    private void loadTrailer360Camera(Context context) {
        if (SystemSettingsInterfaceManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            if (SystemSettingsInterfaceManager.getInstance()
                    .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                    == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                launchTrailerCamSettings(context);
            }
        } else {
            SystemSettingsInterfaceManager.getInstance()
                    .setStatus(VsmServiceInterfaceConstants.Kind.TRAILER_NOT_CONNECTED_POPUP, 0);
        }
    }
}
