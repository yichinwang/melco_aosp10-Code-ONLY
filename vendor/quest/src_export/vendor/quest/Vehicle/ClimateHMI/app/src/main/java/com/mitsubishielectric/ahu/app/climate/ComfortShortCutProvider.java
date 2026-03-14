package com.mitsubishielectric.ahu.app.climate;

import static com.mitsubishielectric.ahu.app.climate.common.components.Util.getColorResource;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants.KEY_DELETE_SHORTCUT;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortShortcutOption;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ComfortShortCutProvider extends AppWidgetProvider {

    /**
     * Constant for  Shortcut list delay
     */
    private static final int LIST_DELAY = 3 * 100;

    /**
     * Constant for seat shortcut status
     */
    private static final boolean SEAT_DISABLE_STATUS = false;

    /**
     * Variable to keep the instance of control shortcut provider.
     */
    private static final ComfortShortCutProvider INSTANCE = new ComfortShortCutProvider();

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of ControlShortCutUpdateViewReceiver
     */
    private ComfortShortCutUpdateViewReceiver mShortCutUpdateReceiver = null;

    /**
     * Instance of Handler
     */
    private Runnable mUpdateViewRunnable;
    /**
     * Boolean for tracking the list from service to show shortcut.
     * If list received from service this will be true. otherwise list is not valid
     * and waiting to get broadcast from service with list inside intent.
     */
    private boolean mIsWaitingForList;

    /**
     * Instance of distraction status
     */
    private boolean mIsDriverDistractionStatus;

    /**
     * @brief Constructor of ControlShortCutProvider.
     */
    public ComfortShortCutProvider() {
        mLoggerInstance  = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @brief Method to get static instance of ControlShortCutProvider.
     * @return ControlShortCutProvider: static instance.
     */
    public static ComfortShortCutProvider getInstance() {
        return INSTANCE;
    }

    /**
     * @brief Callback on delete triggered
     * @param context : Current context
     * @param appWidgetIds : deleted Widget Ids
     */
    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        TraceLog.entryLog();
        super.onDeleted(context, appWidgetIds);
        TraceLog.log(Constants.TAG, "deleted widget Id" + Arrays.toString(appWidgetIds));
        Util.getInstance().initScreenResolution(context);
        registerComfortShortcutReceiver(context);
        mLoggerInstance.info(Constants.CLIMATE_HMI_COMFORT_SHORTCUT_DELETE,
                "deleted widget Id" + Arrays.toString(appWidgetIds));
        if (appWidgetIds.length > 0) {
            boolean isDataCorrupted = false;
            deleteShortcuts(context, appWidgetIds, isDataCorrupted);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Callback on Update triggered
     * @param context : Current context
     * @param appWidgetManager : Instance of AppWidgetManager
     * @param appWidgetIds : Widget Ids
     */
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        TraceLog.entryLog();
        super.onUpdate(context, appWidgetManager, appWidgetIds);
        TraceLog.log(Log.INFO, Constants.TAG, "Updated widget Id" + Arrays.toString(appWidgetIds));
        Util.getInstance().initScreenResolution(context);
        registerComfortShortcutReceiver(context);
        mLoggerInstance.info(Constants.CLIMATE_HMI_COMFORT_SHORTCUT_UPDATE, "Updated widget Id"
                + Arrays.toString(appWidgetIds));
        updateShortcutsWithDelay(context, appWidgetIds, appWidgetManager);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback on AppWidgetOptionsChanged triggered
     * @param context : Current context
     * @param appWidgetManager : Instance of AppWidgetManager
     * @param appWidgetId : Widget Ids
     * @param newOptions : Instance of Bundle
     */
    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager,
                                          int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        registerComfortShortcutReceiver(context);
        Bundle bundle = appWidgetManager.getAppWidgetOptions(appWidgetId);
        boolean isExternalUpdate = bundle.getBoolean(Constants.EXTRA_SHORTCUT_EXTERNAL_UPDATE);
        mLoggerInstance.info(Constants.CLIMATE_HMI_COMFORT_SHORTCUT_WIDGET_CHANGED, "isExternalUpdate:"
                + isExternalUpdate + ",appWidgetId:" + appWidgetId);
        if (isExternalUpdate) {
            int[] appwidgetIdArr = new int[]{appWidgetId};
            updateShortcutsWithDelay(context, appwidgetIdArr, appWidgetManager);
        }
    }

    /**
     * @brief Method to update Shortcut remote views after initialisation
     * @param context : Current context
     * @param appWidgetManager : Instance of AppWidgetManager
     * @param appWidgetIds : Widget Ids
     */
    private void updateShortcutsWithDelay(Context context, int[] appWidgetIds, AppWidgetManager appWidgetManager) {
        ArrayList<ComfortShortcutListItem> comfortShortcutList = ShortcutCacheManager.getInstance()
                .getComfortShortcutList();
        if (comfortShortcutList != null && comfortShortcutList.size() == 5) {
            updateShortcuts(context, appWidgetIds, appWidgetManager);
        } else {
            showLoadingShortcut(context, appWidgetIds);
            sendRequestListBroadcast(context, appWidgetIds);
            mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_UPDATE_CALLBACK, " Shortcut update task scheduled ");
            mUpdateViewRunnable = () -> updateShortcuts(context, appWidgetIds, appWidgetManager);
        }
    }

    /**
     * @brief Callback on Receive triggered
     * @param context : Current context
     * @param intent : Instance of intent
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        TraceLog.entryLog();
        super.onReceive(context, intent);
        Util.getInstance().initScreenResolution(context);
        registerComfortShortcutReceiver(context);
        String action = intent.getAction();
        TraceLog.log(Log.INFO, Constants.TAG, "onReceive action " + action);
        if (action != null && action.equals(Constants.ACTION_WIDGET_CLICKED)) {

            String shortcutName = intent.getStringExtra(Constants.COMFORT_SHORTCUT_NAME_KEY);
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_COMFORT_SHORTCUT_NAME, shortcutName);
            TraceLog.log(Log.INFO, Constants.TAG, "Name of shortCut clicked : " + shortcutName);

            int comfortId = intent.getIntExtra(Constants.COMFORT_ITEM_ID, Constants.COMFORT_ID);
            int comfortShortcutId = intent.getIntExtra(Constants.COMFORT_SHORTCUT_ID,
                    ComfortSeatInterfaceConstants.INVALID_VALUE);
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_COMFORT_SHORTCUT_NAME, shortcutName);
            mLoggerInstance.info(Constants.CLIMATE_HMI_COMFORT_SHORTCUT_CLICK);
            handleComfortShortCutClick(context, comfortId, comfortShortcutId);
        }
        TraceLog.exitLog();
    }



    /**
     * @param intent :intent
     * @brief : This method is used to send Implicit Broadcast.
     */
    private void sendExplicitBroadcast(Intent intent, Context context) {
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(intent, 0);
        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_UPDATE_CALLBACK, "No Receivers found");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent(intent);
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_UPDATE_CALLBACK,
                        " package name :" + resolveInfo.activityInfo.applicationInfo.packageName
                                + " activity info name " + resolveInfo.activityInfo.name);
                context.sendBroadcast(explicitIntent, ComfortSeatInterfaceConstants.BROADCAST_PERMISSION_CLIMATE_HMI);
            }
        }
    }

    /**
     * @brief Method to update shortcut information.
     * @param context : context.
     * @param shortcutId : shortcut id.
     * @param title : title.
     * @param seatIcon : icon.
     * @param indicatorIcon : icon.
     */
    public void updateShortcut(Context context, int shortcutId, int status,
                               String title, Bitmap seatIcon, Bitmap indicatorIcon, int controlId,
                               String shortcutWidgetSize) {
        Util.getInstance().initScreenResolution(context);
        registerComfortShortcutReceiver(context);
        updateShortcut(context, controlId, shortcutId,
                title, seatIcon, indicatorIcon,
                status != ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS, shortcutWidgetSize);
    }

    /**
     * @brief Method to update shortcut information.
     * @param context : context.
     * @param shortcutId : shortcut id.
     * @param shortcutName : shortcut name.
     * @param seatBitmap : icon.
     * @param indicatorBitmap : icon.
     */
    public void updateShortcut(Context context, int comfortId, int shortcutId,
                               String shortcutName, Bitmap seatBitmap, Bitmap indicatorBitmap, boolean enabled,
                               String shortcutWidgetSize) {
        TraceLog.entryLog();
        boolean isInEditMode;
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        mLoggerInstance.info(Constants.CLIMATE_HMI_COMFORT_SHORTCUT_UPDATE_SHORTCUT_ENTRY, "name:"
                + shortcutName + "shortcutId: " + shortcutId + "comfortId: " + comfortId);
        if (appWidgetManager != null) {
            isInEditMode = isInEditMode(shortcutId, appWidgetManager);
            Bundle bundle = new Bundle();
            bundle.putString(Constants.COMFORT_SHORTCUT_NAME_KEY, shortcutName);
            bundle.putInt(Constants.COMFORT_ITEM_ID, comfortId);
            bundle.putInt(Constants.COMFORT_SHORTCUT_ID, shortcutId);
            bundle.putBoolean(Constants.EXTRA_SHORTCUT_EXTERNAL_UPDATE, false);
            bundle.putBoolean(Constants.EXTRA_SHORTCUT_IS_UPDATED, true);
            bundle.putBoolean(Constants.EXTRA_SHORTCUT_RECOVERY_MODE, false);
            bundle.putString(Constants.EXTRA_WIDGET_SIZE, shortcutWidgetSize);

            TraceLog.log(Log.INFO, Constants.TAG, " Comfort shortcut Name of view created" + shortcutName
                    + " ID of shortcut " + comfortId + "ShortcutWidgetSize" + shortcutWidgetSize);
            RemoteViews view = getRemoteView(context, comfortId, isInEditMode, shortcutWidgetSize);
            if (seatBitmap != null) {
                view.setImageViewBitmap(R.id.image_view_shortcut_icon, seatBitmap);
            }
            if (indicatorBitmap != null) {
                view.setImageViewBitmap(R.id.image_view_indicator, indicatorBitmap);
            }

            int disabledTextColor = getColorResource(context, ResourceConstants.COLOR_WIDGET_TEXT_DISABLED);
            int enabledTextColor = getColorResource(context, ResourceConstants.COLOR_WIDGET_TEXT_DEFAULT);
            view.setTextViewText(R.id.text_view_shortcut_name, shortcutName);
            view.setTextColor(R.id.text_view_shortcut_name, enabled ? enabledTextColor : disabledTextColor);

            Intent intent = new Intent(context, ComfortShortCutProvider.class);
            intent.setAction(Constants.ACTION_WIDGET_CLICKED);
            intent.putExtras(bundle);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, comfortId, intent, 0);
            view.setOnClickPendingIntent(R.id.relative_layout_shortcut_container, pendingIntent);
            appWidgetManager.updateAppWidgetOptions(shortcutId, bundle);
            appWidgetManager.updateAppWidget(shortcutId, view);

            TraceLog.log(Log.INFO, TAG, " Comfort Shortcut updated AppWidget shortcutId : "
                    + shortcutId);
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_CS_APPWIDGET_SHORTCUT_ID, shortcutId);
        } else {
            mLoggerInstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ControlShortCutProvider updateShortcut appWidgetManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create RemoteViews based on Driver side
     * @param context : Current context
     * @param comfortId : Comfort Id
     * @param isInEditMode : variable to hold the value of edit mode
     */
    private RemoteViews getRemoteView(Context context, int comfortId, boolean isInEditMode,
                                      String shortcutWidgetSize) {
        RemoteViews view;
        if (isInEditMode) {
            if (ScreenConfig.getInstance().getDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                if (comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT
                        || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT
                        || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL) {
                    view = new RemoteViews(context.getPackageName(), R.layout.shortcut_layout_editmode);
                } else {
                    view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seat_left_editmode_layout);
                }
            } else {
                if (comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT
                        || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT
                        || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL) {
                    view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seat_left_editmode_layout);
                } else {
                    view = new RemoteViews(context.getPackageName(), R.layout.shortcut_layout_editmode);
                }
            }
        } else {
            if (ScreenConfig.getInstance().getDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                if (comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT
                        || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT
                        || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL) {
                    if (isTenPointOneLSmallWidget(shortcutWidgetSize)) {
                        view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seats_25_layout);
                    } else {
                        view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seats_layout);
                    }
                } else {
                    if (isTenPointOneLSmallWidget(shortcutWidgetSize)) {
                        view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seats_left_25_layout);
                    } else {
                        view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seats_left_layout);
                    }
                }
            } else {
                if (comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT
                        || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT
                        || comfortId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL) {
                    if (isTenPointOneLSmallWidget(shortcutWidgetSize)) {
                        view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seats_left_25_layout);
                    } else {
                        view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seats_left_layout);
                    }
                } else {
                    if (isTenPointOneLSmallWidget(shortcutWidgetSize)) {
                        view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seats_25_layout);
                    } else {
                        view = new RemoteViews(context.getPackageName(), R.layout.shortcut_seats_layout);
                    }
                }
            }
        }
        return view;
    }

    /**
     * @brief Method to check screensize is 10.1L - 25x25 widget
     * @param shortcutWidgetSize : Shortcut widget size.
     */
    private boolean isTenPointOneLSmallWidget(String shortcutWidgetSize) {
        boolean isTenPointOneL = false;
        if (ScreenConfig.getInstance().getCurrentScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                && shortcutWidgetSize != null && shortcutWidgetSize.equals(Constants.WIDGET_SIZE_H50_W50)) {
            isTenPointOneL = true;
        }
        return isTenPointOneL;
    }

    /**
     * @brief Method to trigger broadcast to Service
     * @param context : Current context
     * @param appWidgetIds : array of updated widget Ids
     * @param isDataCorrupted : data corrupted status
     */
    private void deleteShortcuts(Context context, int[] appWidgetIds, boolean isDataCorrupted) {
        /* Update shortcut view on deleting individual view */
        TraceLog.entryLog();

        for (int appWidgetId : appWidgetIds) {
            ShortcutCacheManager.getInstance().deleteSavedShortcut(appWidgetId);
            TraceLog.log(Log.INFO, TAG, "ComfortShortcutProvider deleteShortcuts appWidgetId "
                    + appWidgetId + " isDataCorrupted " + isDataCorrupted);
            mLoggerInstance.info(Constants.CLIMATE_HMI_COMFORT_SHORTCUT_DELETE,
                    "ComfortShortcutProvider deleteShortcuts appWidgetId "
                            + appWidgetId + " isDataCorrupted " + isDataCorrupted);
            if (!isDataCorrupted) {
                AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
                Bundle bundle = new Bundle();
                bundle.putBoolean(KEY_DELETE_SHORTCUT, true);
                appWidgetManager.updateAppWidgetOptions(appWidgetId, bundle);
                appWidgetManager.updateAppWidget(appWidgetId, null);
            } else {
                TraceLog.log(Log.INFO, TAG, "deleteShortcuts Data is Corrupted");
                mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_DELETE_SHORTCUT_CORRUPTED);
            }
        }

        //Broadcast to delete shortcut reference from PA DB
        Intent intent = new Intent(ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE);
        intent.putExtra(ComfortSeatInterfaceConstants.KEY_SHORTCUT_ACTION,
                ComfortSeatInterfaceConstants.ShortcutAction.DELETE);
        intent.putExtra(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS, appWidgetIds);
        context.sendBroadcast(intent);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to trigger broadcast to Service
     * @param context : Current context
     * @param appWidgetIds : array of updated widget Ids
     * @param appWidgetManager : Instance of AppWidgetManager
     */
    private void updateShortcuts(Context context, int[] appWidgetIds, AppWidgetManager appWidgetManager) {

        for (int appWidgetId : appWidgetIds) {
            // CACDF-95212 - removing corrupted shortcut
            boolean isDataCorrupted = appWidgetManager.getAppWidgetInfo(appWidgetId) == null;
            TraceLog.log(Log.INFO, TAG, " updateShortcuts isDataCorrupted:" + isDataCorrupted
                    + " appWidgetIds:" + Arrays.toString(appWidgetIds));
            mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_UPDATE,
                    "ComfortShortCutProvider updateShortcut isDataCorrupted:"
                            + isDataCorrupted + " appWidgetIds:" + Arrays.toString(appWidgetIds));
            if (isDataCorrupted) {
                mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_UPDATE,
                        " Shortcut item UpdateShortcut Data Corrupted");
                deleteShortcuts(context, appWidgetIds, isDataCorrupted);
                continue;
            }
            List<ComfortShortcutListItem> shortcuts = getComfortShortcutItems(context);
            ComfortShortcutListItem shortcutControlListItem = null;
            if (!shortcuts.isEmpty()) {
                shortcutControlListItem = shortcuts.stream().filter(item ->
                        item.getComfortShortcutId() == appWidgetId)
                        .findFirst()
                        .orElse(null);
                if (shortcutControlListItem != null) {
                    TraceLog.log(Log.INFO, TAG, "updateShortcuts listitem: "
                            + shortcutControlListItem.toString());
                }
            }
            if (shortcutControlListItem != null
                    && shortcutControlListItem.getComfortShortcutId() == appWidgetId) {
                mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_UPDATE_FROM_CACHE,  " Shortcut item : "
                        + shortcutControlListItem.toString());
                TraceLog.log(Log.INFO, TAG, "updateShortcuts if called");
                boolean isEditmode = isInEditMode(appWidgetId, appWidgetManager);
                updateShortcutView(context, shortcutControlListItem, isEditmode);
            } else {
                int[] appwidgetIdArr = new int[]{appWidgetId};
                Bundle bundle = appWidgetManager.getAppWidgetOptions(appWidgetId);
                boolean isRecoveryMode = bundle.getBoolean(Constants.EXTRA_SHORTCUT_RECOVERY_MODE, false);
                String strRecoveryMode = " ComfortShortCutProvider appWidgetId "
                        + appWidgetId + " isRecoveryMode " + isRecoveryMode;
                TraceLog.log(Log.INFO, Constants.TAG, strRecoveryMode);
                mLoggerInstance.info(Constants.CLIMATE_HMI_COMFORT_SHORTCUT_RECOVERY_MODE, strRecoveryMode);
                if (isRecoveryMode) {
                    int comfortId = bundle.getInt(Constants.COMFORT_ITEM_ID, Constants.COMFORT_ID);
                    Intent intent = new Intent(ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE);
                    intent.putExtra(ComfortSeatInterfaceConstants.KEY_SHORTCUT_ACTION,
                            ComfortSeatInterfaceConstants.ShortcutAction.UPDATE);
                    intent.putExtra(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS, appwidgetIdArr);
                    intent.putExtra(ComfortSeatInterfaceConstants.KEY_COMFORT_ID, comfortId);
                    context.sendBroadcast(intent);
                }
            }
        }
    }

    /**
     * @param context      : context
     * @param appWidgetIds : shortcut id.
     * @brief Method to show loading shortcut layout.
     */
    private void showLoadingShortcut(Context context, int[] appWidgetIds) {
        entryLog();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        if (appWidgetManager != null && appWidgetIds.length > 0) {
            for (int appWidgetId : appWidgetIds) {
                Bundle getbundle = appWidgetManager.getAppWidgetOptions(appWidgetId);
                boolean isRecoveryMode = getbundle.getBoolean(Constants.EXTRA_SHORTCUT_RECOVERY_MODE);
                boolean isInEditMode = isInEditMode(appWidgetId, appWidgetManager);
                Bundle bundle = new Bundle();
                bundle.putInt(Constants.COMFORT_SHORTCUT_ID, appWidgetId);
                bundle.putBoolean(Constants.EXTRA_SHORTCUT_EXTERNAL_UPDATE, false);
                bundle.putBoolean(Constants.EXTRA_EDIT_MODE, isInEditMode);
                bundle.putBoolean(Constants.EXTRA_SHORTCUT_RECOVERY_MODE, isRecoveryMode);
                bundle.putBoolean(Constants.EXTRA_SHORTCUT_IS_UPDATED, true);
                RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.shortcut_loading_layout);
                appWidgetManager.updateAppWidgetOptions(appWidgetId, bundle);
                appWidgetManager.updateAppWidget(appWidgetId, remoteViews);
                mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_UPDATE_CALLBACK,
                        "CSP show Loading Shortcut appWidgetManager appWidgetId " + appWidgetId);
                TraceLog.log(Log.WARN, Constants.TAG, "CSP showLoadingShortcut appWidgetId  " + appWidgetId);
            }
        } else {
            mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_UPDATE_CALLBACK,
                    "CSP show Loading Shortcut appWidgetManager is null");
            TraceLog.log(Log.INFO, Constants.TAG, "CSP showLoadingShortcut appWidgetManager is null");
        }
        exitLog();
    }


    /**
     * @brief Method to describe the onclick of shortcuts.
     * @param comfortId current view
     * @param comfortShortcutId Comfort shortcut Id
     */
    public void handleComfortShortCutClick(Context context, int comfortId, int comfortShortcutId) {
        TraceLog.entryLog();
        Intent intent = new Intent(ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE);
        intent.putExtra(ComfortSeatInterfaceConstants.KEY_SHORTCUT_ACTION, ComfortSeatInterfaceConstants
                .ShortcutAction.CLICK);
        intent.putExtra(ComfortSeatInterfaceConstants.SHORTCUT_FEATURE_ID, comfortId);
        intent.putExtra(ComfortSeatInterfaceConstants.SHORTCUT_WIDGET_ID, comfortShortcutId);
        context.sendBroadcast(intent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register the Shortcut update handling receiver
     */
    private void registerComfortShortcutReceiver(Context context) {
        if (mShortCutUpdateReceiver == null) {
            TraceLog.log(Log.INFO, Constants.TAG,
                    "mShortCutUpdateReceiver is null");
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_COMFORT_SHORTCUT_RECEIVER,
                    "mShortCutUpdateReceiver is null");
            mShortCutUpdateReceiver = ComfortShortCutUpdateViewReceiver.getInstance();
            IntentFilter intentFilter = new IntentFilter(ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW);
            mShortCutUpdateReceiver.register(context.getApplicationContext(), intentFilter);
        } else {
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_COMFORT_SHORTCUT_RECEIVER,
                    "mShortCutUpdateReceiver is not null");
            TraceLog.log(Log.INFO, Constants.TAG,
                    " mShortCutUpdateReceiver not null");
        }
    }

    /**
     * @brief Method to update the Shortcut views
     */
    public void updateShortcutViews(Context context, int[] appWidgetIds,
                                    ArrayList<ComfortShortcutOption> comfortShortcutOptions) {
        mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_UPDATE,
                "ComfortShortCutProvider updateShortcutViews isDataCorrupted: "
                        + Arrays.toString(appWidgetIds) + "distraction"
                + mIsDriverDistractionStatus);
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        int comfortSeatStatus;
        boolean enabledStatus;
        for (ComfortShortcutOption shortcutOption : comfortShortcutOptions) {
            for (int widgetId : appWidgetIds) {
                if (shortcutOption.getWidgetId() == widgetId) {

                    ComfortShortcutListItem comfortShortcutListItem = Util.getInstance()
                            .getComfortShortcutItem(context, shortcutOption);
                    int maxLevel = shortcutOption.getMaxLevel();
                    boolean editMode = isInEditMode(widgetId, appWidgetManager);
                    if (editMode && mIsDriverDistractionStatus) {
                        comfortSeatStatus = ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS;
                        enabledStatus = SEAT_DISABLE_STATUS;
                    } else {
                        comfortSeatStatus = comfortShortcutListItem.getStatus();
                        enabledStatus = comfortSeatStatus
                                != ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS;
                    }

                    comfortShortcutListItem.setMaxLevel(maxLevel);
                    Drawable drawable = Util.getInstance().getShortcutItemDrawable(context,
                            comfortShortcutListItem.getComfortId(), comfortSeatStatus,
                            comfortShortcutListItem.getMaxLevel());
                    Drawable indicatorDrawable = Util.getInstance().getShortcutIndicatorDrawable(context,
                            comfortShortcutListItem.getComfortId(), comfortSeatStatus,
                            comfortShortcutListItem.getMaxLevel());
                    comfortShortcutListItem.setDrawable(drawable);
                    comfortShortcutListItem.setIndicatorDrawable(indicatorDrawable);
                    comfortShortcutListItem.setStatus(comfortShortcutListItem.getStatus());
                    TraceLog.log(Log.INFO, TAG, "updateShortcutViews lists: " + comfortShortcutListItem.toString());
                    String shortcutName = Util.getStringResource(context,
                            comfortShortcutListItem.getTitleKey());
                    Bitmap icon = Util.getBitmapFromVectorDrawable(comfortShortcutListItem.getDrawable());
                    Bitmap indicatorIcon = Util.getBitmapFromVectorDrawable(comfortShortcutListItem
                            .getIndicatorDrawable());
                    mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_EVENT,
                            " Shortcut update remoteview shortcutId "
                            + comfortShortcutListItem.getComfortId() + " title "
                                    + shortcutName + " enabledStatus " + enabledStatus
                            + " status " + comfortShortcutListItem.getStatus()
                                    + "edit" + editMode
                            + "comfortSeatStatus" + comfortSeatStatus);
                    String shortcutWidgetSize = getShortcutWidgetSize(context,
                            comfortShortcutListItem.getComfortShortcutId());
                    updateShortcut(context, comfortShortcutListItem.getComfortId(), widgetId,
                            shortcutName, icon, indicatorIcon, enabledStatus, shortcutWidgetSize);
                    ShortcutCacheManager.getInstance().saveShortcutItem(comfortShortcutListItem);
                }
            }
        }
    }

    /**
     * @brief Method to update the Shortcut views on status change
     * @param context Current Context
     * @param comfortShortcutOption Comfort shortcut item
     * @param maxLevel Max level
     * @param isDriverDistractionStatus Driver distraction status
     */
    public void updateShortcutViewStatus(Context context,
                                         ComfortShortcutOption comfortShortcutOption,
                                         int maxLevel, boolean isDriverDistractionStatus) {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_UPDATE,
                "ComfortShortCutProvider updateShortcutViewStatus isDriverDistractionStatus: "
                        + isDriverDistractionStatus);
        //Update shortcut view if valid widget Id is present also update the Comfort item status in prefs
        if (comfortShortcutOption.getWidgetId() != INVALID_VALUE) {
            boolean isInEditMode = isInEditMode(comfortShortcutOption.getWidgetId(), appWidgetManager);
            mIsDriverDistractionStatus = isDriverDistractionStatus;
            int comfortSeatStatus;
            if ((mIsDriverDistractionStatus && !isInEditMode)) {
                /* Disabling logic not needed in Home page for DD status */
                return;
            } else {
                boolean enabledStatus;
                if (mIsDriverDistractionStatus) {
                    comfortSeatStatus = ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS;
                    enabledStatus = SEAT_DISABLE_STATUS;
                } else {
                    comfortSeatStatus = comfortShortcutOption.getComfortStatus();
                    enabledStatus = comfortSeatStatus != ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS;
                }
                Drawable drawable = Util.getInstance().getShortcutItemDrawable(context,
                        comfortShortcutOption.getComfortId(), comfortSeatStatus, maxLevel);
                Drawable indicatorDrawable = Util.getInstance().getShortcutIndicatorDrawable(context,
                        comfortShortcutOption.getComfortId(), comfortSeatStatus, maxLevel);
                ComfortShortcutListItem comfortShortcutListItem = Util.getInstance()
                        .getComfortShortcutItem(context, comfortShortcutOption);
                comfortShortcutListItem.setDrawable(drawable);
                comfortShortcutListItem.setIndicatorDrawable(indicatorDrawable);
                comfortShortcutListItem.setMaxLevel(maxLevel);
                comfortShortcutListItem.setStatus(comfortShortcutOption.getComfortStatus());
                ShortcutCacheManager.getInstance().saveShortcutItem(comfortShortcutListItem);
                String shortcutWidgetSize = getShortcutWidgetSize(context, comfortShortcutOption.getWidgetId());
                TraceLog.log(Log.INFO, TAG, "updateShortcutViewStatus lists: " + comfortShortcutListItem.toString());
                String shortcutName = Util.getStringResource(context,
                        comfortShortcutListItem.getTitleKey());
                Bitmap icon = Util.getBitmapFromVectorDrawable(drawable);
                Bitmap indicatorIcon = Util.getBitmapFromVectorDrawable(indicatorDrawable);
                mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_EVENT,
                        " Shortcut update item remoteview shortcutId "
                                + comfortShortcutListItem.getComfortId() + " title "
                                + shortcutName + " enabledStatus " + enabledStatus
                                + " status " + comfortShortcutListItem.getStatus()
                                + " --notified status " + comfortSeatStatus);
                updateShortcut(context, comfortShortcutListItem.getComfortId(), comfortShortcutOption.getWidgetId(),
                        shortcutName, icon, indicatorIcon, enabledStatus, shortcutWidgetSize);
            }
        }
    }


    /**
     * @brief Method to update the Shortcut views
     * @param context Current Context
     * @param comfortShortcutListItem List of Comfort shortcuts
     */
    public void updateShortcutView(Context context, ComfortShortcutListItem comfortShortcutListItem,
                                   boolean isEditmode) {
        if (comfortShortcutListItem != null) {
            mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_UPDATE,
                    "ComfortShortCutProvider updateShortcutView comfortShortcutListItem.getStatus: "
                            + comfortShortcutListItem.getStatus() + "edimode" + isEditmode
                            + "distractionstatus" + mIsDriverDistractionStatus);
            int comfortId = comfortShortcutListItem.getComfortId();
            int comfortSeatStatus;
            if (isEditmode && mIsDriverDistractionStatus) {
                comfortSeatStatus = ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS;
            } else {
                comfortSeatStatus = comfortShortcutListItem.getStatus();
            }
            Drawable drawable = Util.getInstance().getShortcutItemDrawable(context,
                    comfortId, comfortSeatStatus, comfortShortcutListItem.getMaxLevel());
            Drawable indicatorDrawable = Util.getInstance().getShortcutIndicatorDrawable(context,
                    comfortId, comfortSeatStatus, comfortShortcutListItem.getMaxLevel());
            Bitmap bitmap = null;
            if (drawable != null) {
                bitmap = Util.getBitmapFromVectorDrawable(drawable);
            }
            Bitmap indicatorBitmap = null;
            if (indicatorDrawable != null) {
                indicatorBitmap = Util.getBitmapFromVectorDrawable(indicatorDrawable);
            }
            String shortcutWidgetSize = getShortcutWidgetSize(context, comfortShortcutListItem.getComfortShortcutId());
            if (shortcutWidgetSize != null) {
                comfortShortcutListItem.setShortcutWidgetSize(shortcutWidgetSize);
            }
            shortcutWidgetSize = comfortShortcutListItem.getShortcutWidgetSize();
            String shortcutName = Util.getStringResource(context, comfortShortcutListItem.getTitleKey());
            mLoggerInstance.warn(Constants.LOG_SHORTCUT_COMFORT_UPDATE, "comfortSeatStatus" + comfortSeatStatus);
            updateShortcut(context, comfortShortcutListItem.getComfortId(),
                    comfortShortcutListItem.getComfortShortcutId(), shortcutName, bitmap, indicatorBitmap,
                    comfortSeatStatus != ComfortSeatInterfaceConstants.COMFORT_SHORTCUT_FAIL_STATUS,
                    shortcutWidgetSize);
        }
    }

    /**
     * @brief Method to check current is edit mode
     * @param shortcutId : shortcut Id
     * @param appWidgetManager : Instance of AppWidgetManager
     */
    public boolean isInEditMode(int shortcutId, AppWidgetManager appWidgetManager) {

        TraceLog.entryLog();
        Bundle bundle = appWidgetManager.getAppWidgetOptions(shortcutId);
        boolean isEditMode = false;
        if (bundle != null) {
            isEditMode = bundle.getBoolean(Constants.EXTRA_EDIT_MODE);
        }
        TraceLog.log(Log.INFO, Constants.TAG, "isInEditMode:" + isEditMode + "isEditMode-shortcutId"
                + shortcutId);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_IS_IN_EDIT_MODE,
                "isInEditMode:" + isEditMode + "isEditMode-shortcutId" + shortcutId);

        TraceLog.exitLog();
        return isEditMode;
    }

    /**
     * @brief Method to filter out invalid Widget Id from list
     * @param context : shortcut Id
     * @param comfortShortcutListItems : Instance of AppWidgetManager
     */
    public ArrayList<ComfortShortcutListItem> filterValidShortcuts(
            Context context, ArrayList<ComfortShortcutListItem> comfortShortcutListItems) {
        ArrayList<ComfortShortcutListItem> filteredShortcutList = new ArrayList<>();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        for (ComfortShortcutListItem shortcutListItem : comfortShortcutListItems) {
            int widgetId = shortcutListItem.getComfortShortcutId();
            TraceLog.log(Log.INFO, TAG, " Comfort Shortcut filtervalidshortcuts widgetId : "
                    + widgetId + " widgetInfo :" + appWidgetManager.getAppWidgetInfo(widgetId));
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_FILTER_VALID_SHORTCUTS,
                    "Comfort Shortcut filtervalidshortcuts widgetId : "
                    + widgetId + " widgetInfo :" + appWidgetManager.getAppWidgetInfo(widgetId));
            if (widgetId != INVALID_VALUE
                    && appWidgetManager.getAppWidgetInfo(widgetId) == null) {
                deleteShortcuts(context, new int[]{widgetId}, true);
                shortcutListItem.setComfortShortcutId(INVALID_VALUE);
            }
            filteredShortcutList.add(shortcutListItem);
        }
        return filteredShortcutList;
    }

    /**
     * @brief Method to get widget size from the  AppWidgetManager.
     * @param context : Current Context.
     * @param shortcutId : shortcut id.
     * @return shortcutWidgetSize : Shortcut widgetSize.
     */
    public String getShortcutWidgetSize(Context context, int shortcutId) {
        TraceLog.entryLog();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        Bundle bundle = appWidgetManager.getAppWidgetOptions(shortcutId);
        String shortcutWidgetSize = null;
        if (bundle != null) {
            shortcutWidgetSize = bundle.getString(Constants.EXTRA_WIDGET_SIZE);
        }
        TraceLog.log(Log.INFO, TAG, "WidgetManager widgetSize:" + shortcutWidgetSize);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_CS_SHORTCUT_WIDGET_SIZE, shortcutWidgetSize);
        TraceLog.exitLog();
        return shortcutWidgetSize;
    }

    /**
     * @brief Method to get comfort shortcut items.
     * @param context : CLass context.
     * @return List of ControlListItem objects.
     */
    public ArrayList<ComfortShortcutListItem> getComfortShortcutItems(Context context) {
        ArrayList<ComfortShortcutListItem> comfortShortcutListItems
                = (ArrayList<ComfortShortcutListItem>) ShortcutCacheManager.getInstance()
                .getComfortShortcutList().clone();
        if (!comfortShortcutListItems.isEmpty()) {
            comfortShortcutListItems = filterValidShortcuts(context, comfortShortcutListItems);
        }
        TraceLog.log(Log.INFO, TAG, "Comfort ShortCut List item size "
                + comfortShortcutListItems.size());
        return comfortShortcutListItems;
    }

    /**
     * * @brief Method to get comfort shortcut items.
     *
     * @param context : CLass context.
     */
    public void saveComfortShortcutList(Context context, List<ComfortShortcutOption> comfortShortcutOptionList) {
        ArrayList<ComfortShortcutListItem> comfortShortcutListItems = new ArrayList<>();
        if (comfortShortcutOptionList != null && !comfortShortcutOptionList.isEmpty()) {
            comfortShortcutListItems = getShortcutComfortItems(context, comfortShortcutOptionList);
            if (!comfortShortcutListItems.isEmpty()) {
                comfortShortcutListItems = filterValidShortcuts(context, comfortShortcutListItems);
            }
            ShortcutCacheManager.getInstance().saveShortcutList(comfortShortcutListItems);
        }
        TraceLog.log(Log.INFO, TAG, "Comfort ShortCut List item size "
                + comfortShortcutListItems.size());
    }

    /**
     * @brief Method to build a list of options from available Comfort option ids.
     * @param availableComfortList : Available comfort shortcut ids.
     * @return List of ControlListItem objects.
     */
    private ArrayList<ComfortShortcutListItem> getShortcutComfortItems(Context context,
                                                                       List<ComfortShortcutOption>
                                                                               availableComfortList) {
        entryLog();
        ArrayList<ComfortShortcutListItem> shortcutComfortListItems = new ArrayList<>();
        String shortcutWidgetSize = null;
        if (availableComfortList != null) {
            for (ComfortShortcutOption comfortShortcutOption : availableComfortList) {
                if (comfortShortcutOption != null) {
                    ComfortShortcutListItem item = null;
                    String shortcutTitle = null;
                    shortcutWidgetSize = Constants.WIDGET_SIZE_H100_W50;
                    if (comfortShortcutOption.getWidgetId() != ComfortSeatInterfaceConstants.INVALID_VALUE) {
                        shortcutWidgetSize = getShortcutWidgetSize(context, comfortShortcutOption.getWidgetId());
                    }
                    mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_UPDATE,
                            "getShortcutComfortItems : WidgetId : "
                                    + comfortShortcutOption.getWidgetId() + " Comfort status :"
                                    + comfortShortcutOption.getComfortStatus() + " Working condition "
                                    + comfortShortcutOption.getWorkingConditionStatus());
                    switch (comfortShortcutOption.getComfortId()) {
                        case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                            if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                                shortcutTitle = ResourceConstants.SHORTCUT_DRIVER_HEATED_SEAT;
                            } else {
                                shortcutTitle = ResourceConstants.SHORTCUT_PASSENGER_HEATED_SEAT;
                            }
                            item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                    shortcutTitle, comfortShortcutOption.getComfortStatus(),
                                    comfortShortcutOption.getWorkingConditionStatus()
                                            == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                    comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                    shortcutWidgetSize);
                            shortcutComfortListItems.add(item);
                            break;
                        case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                            if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                                shortcutTitle = ResourceConstants.SHORTCUT_DRIVER_VENTED_SEAT;
                            } else {
                                shortcutTitle = ResourceConstants.SHORTCUT_PASSENGER_VENTED_SEAT;
                            }
                            item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                    shortcutTitle, comfortShortcutOption.getComfortStatus(),
                                    comfortShortcutOption.getWorkingConditionStatus()
                                            == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                    comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                    shortcutWidgetSize);
                            shortcutComfortListItems.add(item);
                            break;
                        case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                            if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                                shortcutTitle = ResourceConstants.SHORTCUT_PASSENGER_HEATED_SEAT;
                            } else {
                                shortcutTitle = ResourceConstants.SHORTCUT_DRIVER_HEATED_SEAT;
                            }
                            item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                    shortcutTitle, comfortShortcutOption.getComfortStatus(),
                                    comfortShortcutOption.getWorkingConditionStatus()
                                            == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                    comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                    shortcutWidgetSize);
                            shortcutComfortListItems.add(item);
                            break;
                        case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                            if (Util.getInstance().getTempDriverSide() == ComfortSeatInterfaceConstants.SeatZone.LEFT) {
                                shortcutTitle = ResourceConstants.SHORTCUT_PASSENGER_VENTED_SEAT;
                            } else {
                                shortcutTitle = ResourceConstants.SHORTCUT_DRIVER_VENTED_SEAT;
                            }
                            item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                    shortcutTitle, comfortShortcutOption.getComfortStatus(),
                                    comfortShortcutOption.getWorkingConditionStatus()
                                            == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                    comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                    shortcutWidgetSize);
                            shortcutComfortListItems.add(item);
                            break;
                        case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                            item = new ComfortShortcutListItem(comfortShortcutOption.getComfortId(),
                                    ResourceConstants.SHORTCUT_HEATED_STEERING_WHEEL,
                                    comfortShortcutOption.getComfortStatus(),
                                    comfortShortcutOption.getWorkingConditionStatus()
                                            == ComfortSeatInterfaceConstants.WorkingConditionStatus.VALID,
                                    comfortShortcutOption.getWidgetId(), comfortShortcutOption.getMaxLevel(),
                                    shortcutWidgetSize);
                            shortcutComfortListItems.add(item);
                            break;
                        default:
                            TraceLog.log(" Invalid Controls option");
                            break;
                    }
                }
            }
        }
        exitLog();
        return shortcutComfortListItems;
    }

    /**
     * @brief Method to update shortcut views after initialisation complete.
     */
    public void executeShortcutUpdateViews(Context context, int[] appWidgetIds) {
        if (mUpdateViewRunnable != null) {
            mUpdateViewRunnable.run();
        } else {
            mLoggerInstance.info(Constants.LOG_SHORTCUT_COMFORT_NOTIFY_TASK_NULL);
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            if (appWidgetIds != null && appWidgetIds.length > 0) {
                updateShortcuts(context, appWidgetIds, appWidgetManager);
            }

        }
    }

    /**
     * @param context : context object.
     * @brief To send broadcast to get the shortcut list.
     */
    private void sendRequestListBroadcast(Context context, int[] appWidgetIds) {
        if (!mIsWaitingForList) {
            new Handler().postDelayed(() -> {
                startWaitingForList();
                Intent intent = new Intent(ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE);
                intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
                intent.putExtra(ComfortSeatInterfaceConstants.KEY_SHORTCUT_ACTION,
                        ComfortSeatInterfaceConstants.ShortcutAction.LIST_REQUEST);
                intent.putExtra(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS, appWidgetIds);
                sendExplicitBroadcast(intent, context);
            }, LIST_DELAY);
        }
    }

    /**
     * @brief Called when the list is invalid.
     */
    private void startWaitingForList() {
        mIsWaitingForList = true;
    }

    /**
     * @brief Called when hmi get a valid list.
     */
    public void cancelWaitingForList() {
        mIsWaitingForList = false;
    }
}
