/**
 * @file        ShortcutProvider.java
 * @brief       This class is used to create android shortcut implementations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.shortcut;

import static androidx.constraintlayout.widget.Constraints.TAG;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_FALSE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.EXTRA_EDIT_MODE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.EXTRA_EXTERNAL_UPDATE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.EXTRA_SHORTCUT_IS_UPDATED;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.EXTRA_WIDGET_SIZE;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * @brief   Implementation for ShortcutProvider class.
 *          Used to manage custom shortcuts created by Media.
 */
public class MediaShortcutProvider extends AppWidgetProvider {

    /**
     * Variable to keep the instance of media shortcut provider.
     */
    private static final MediaShortcutProvider INSTANCE = new MediaShortcutProvider();

    /**
     * Variable to store the log utility instance.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of MediaShortcutProvider.
     */
    public MediaShortcutProvider() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Function to notify the widget added and update notification.
     * @param context : context.
     * @param appWidgetManager : widget manager.
     * @param appWidgetIds : widget ids.
     */
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        super.onUpdate(context, appWidgetManager, appWidgetIds);
        TraceLog.entryLog();
        if (appWidgetManager != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_IMPL_UPDATE_SHORTCUT_EVENT,
                    Arrays.toString(appWidgetIds));
            for (int appWidgetId : appWidgetIds) {
                boolean isDataCorrupted = appWidgetManager.getAppWidgetInfo(appWidgetId) == null;
                mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_IMPL_UPDATE_SHORTCUT_EVENT,
                        "isDataCorrupted:" + isDataCorrupted + " shortcutId:" + appWidgetIds);
                if (isDataCorrupted) {
                    MediaLiveModelImpl.getInstance().onDelete(String.valueOf(appWidgetId));
                    continue;
                }
                int sourceType = getSourceType(appWidgetManager, appWidgetId);
                TraceLog.log(TAG, "sourceType :"  + sourceType);
                if (sourceType != Constants.SourceType.NONE) {
                    String shortcutId = String.valueOf(appWidgetId);
                    boolean needRecovery = getRecoveryModeStatus(appWidgetManager, appWidgetId);
                    String widgetSize = getWidgetSize(context, appWidgetId);
                    MediaLiveModelImpl.getInstance()
                            .onUpdateShortcut(shortcutId, sourceType, needRecovery, widgetSize);
                } else {
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_IMPL_UPDATE_SHORTCUT_INVALID_SOURCE,
                            "MediaShortcutProvider: onUpdate bundle" + appWidgetId);
                    showLoadingShortcut(context, appWidgetId);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaShortcutProvider: onUpdate appWidgetManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform edit mode shortcut updates.
     * @param context : context.
     * @param appWidgetManager : appwidget manager.
     * @param appWidgetId : appwidgetId.
     * @param newOptions : bundle options.
     */
    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager,
                                          int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        TraceLog.entryLog();
        Bundle bundle = appWidgetManager.getAppWidgetOptions(appWidgetId);
        boolean isExternalUpdate = CONST_FALSE;
        String widgetSize = null;
        if (bundle != null) {
            isExternalUpdate = bundle.getBoolean(EXTRA_EXTERNAL_UPDATE);
            widgetSize = bundle.getString(EXTRA_WIDGET_SIZE);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "onAppWidgetOptionsChanged bundle");
        }
        boolean needRecovery = getRecoveryModeStatus(appWidgetManager, appWidgetId);
        TraceLog.log(Log.INFO, TAG, "onAppWidgetOptionsChanged: needRecovery: " + needRecovery);
        mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_IMPL_WIDGET_OPTIONS_CHANGED, "appWidgetId"
                + appWidgetId + "isExternalUpdate" + isExternalUpdate + "needRecovery" + needRecovery);
        mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_APP_WIDGET_OPTIONS_CHANGED_SIZE, widgetSize);
        if (isExternalUpdate || needRecovery) {
            int sourceType = getSourceType(appWidgetManager, appWidgetId);
            if (sourceType != Constants.SourceType.NONE) {
                String shortcutId = String.valueOf(appWidgetId);
                MediaLiveModelImpl.getInstance()
                        .onUpdateShortcut(shortcutId, sourceType, needRecovery, widgetSize);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify delete shortcut widget notification.
     * @param context : context.
     * @param appWidgetIds : widget ids.
     */
    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        super.onDeleted(context, appWidgetIds);
        TraceLog.entryLog();
        mLogUtility.warn(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_IMPL_DELETE_SHORTCUT_EVENT,
                Arrays.toString(appWidgetIds));
        for (int appWidgetId : appWidgetIds) {
            String shortcutId = String.valueOf(appWidgetId);
            MediaLiveModelImpl.getInstance().onDelete(shortcutId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get static instance of widget.
     * @return MediaShortcutProvider: static instance.
     */
    public static MediaShortcutProvider getInstance() {
        return INSTANCE;
    }

    /**
     * @brief Method to update shortcut information.
     * @param context : context.
     * @param shortcutDataList : List of shortcut ids.
     * @return List : new shortcut list
     */
    public List<ShortcutData> isDataCorrupted(Context context, List<ShortcutData> shortcutDataList) {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        List<ShortcutData> tempList = new ArrayList<>();
        for (ShortcutData shortcutData : shortcutDataList) {
            int shortcutId = Integer.parseInt(shortcutData.getShortcutId());
            boolean isDataCorrupted = appWidgetManager.getAppWidgetInfo(shortcutId) == null;
            mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_IMPL_DATA_CORR,
                    "isDataCorrupted:" + isDataCorrupted + " shortcutId:" + shortcutId);
            if (isDataCorrupted) {
                MediaLiveModelImpl.getInstance().onDelete(shortcutData.getShortcutId());
                tempList.add(shortcutData);
            }
        }
        if (tempList.size() != MediaConstants.CONST_ZERO && shortcutDataList != null) {
            shortcutDataList.removeAll(tempList);
            mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_IMPL_DATA_CORR,
                    "shortcutDataList: " + shortcutDataList.size());
        }
        return shortcutDataList;
    }

    /**
     * @brief Method to update shortcut information.
     * @param context : context.
     * @param shortcutId : shortcut id.
     * @param title : shortcut title.
     * @param icon : shortcut icon.
     * @param shortcutType : shortcut type.
     * @param isEcallState : boolean to indicate ecall state started.
     */
    public void updateShortcut(Context context, int shortcutId,
                               String title, Icon icon, int shortcutType, boolean isEcallState) {
        TraceLog.entryLog();
        String widgetSize = getWidgetSize(context, shortcutId);
        updateShortcut(context, shortcutId,
                title, icon, shortcutType, MediaConstants.CONST_TRUE, isEcallState, widgetSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update shortcut information.
     * @param context : context.
     * @param shortcutId : shortcut id.
     * @param title : shortcut title.
     * @param icon : shortcut icon.
     * @param shortcutType : shortcut type.
     * @param status : shortcut enabled or not.
     * @param isDisabled : true:text is disabled.
     */
    public void updateShortcut(Context context, int shortcutId, String title, Icon icon,
                               int shortcutType, boolean status, boolean isDisabled, String widgetSize) {
        TraceLog.entryLog();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        if (appWidgetManager != null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "updateShortcut isEnabled : "
                    + status + " isDisabled : " + isDisabled + " widgetSize: " + widgetSize);
            boolean isInEditMode = isInEditMode(shortcutId, appWidgetManager);
            Bundle bundle = new Bundle();
            bundle.putString(MediaConstants.SHORTCUT_TYPE, String.valueOf(shortcutType));
            bundle.putBoolean(EXTRA_EXTERNAL_UPDATE, false);
            bundle.putBoolean(EXTRA_SHORTCUT_IS_UPDATED, MediaConstants.CONST_TRUE);
            bundle.putBoolean(MediaConstants.EXTRA_SHORTCUT_RECOVERY_MODE, false);
            bundle.putBoolean(EXTRA_EDIT_MODE, isInEditMode);
            bundle.putString(EXTRA_WIDGET_SIZE, widgetSize);
            mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_UPDATE_SHORTCUT_WIDGET_SIZE, widgetSize);
            int shortcutLayoutId;
            if (MediaUtils.isTenPointOneL(context) && widgetSize != null
                    && widgetSize.equals(MediaConstants.WIDGET_SIZE_H50_W50)) {
                shortcutLayoutId = R.layout.shortcut_25_layout;
            } else {
                shortcutLayoutId = R.layout.shortcut_layout;
            }
            int shortcutEditLayoutId = R.layout.shortcut_layout_edit;
            // It is the responsibility of the configuration activity to update the app widget
            int shortcutLayout = isInEditMode ? shortcutEditLayoutId : shortcutLayoutId;
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), shortcutLayout);
            remoteViews.setImageViewIcon(R.id.image_view_shortcut_icon, icon);
            remoteViews.setTextViewText(R.id.text_view_shortcut_name, title);
            boolean toneStatus = true;
            if (isDisabled) {
                int disabledTextColor = MediaUtils.getColorResource(context,
                        hmi.common.resources.R.color.color_widget_grp_bt_1_disabled_fg_text_color_1);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_SHORTCUT_TEXT_COLOR,
                        "color" + disabledTextColor);
                remoteViews.setTextColor(R.id.text_view_shortcut_name, disabledTextColor);
                toneStatus = false;
            } else {
                int sourceTextColor;
                if (status) {
                    sourceTextColor =  MediaUtils.getColorResource(context,
                            hmi.common.resources.R.color.color_widget_grp_bt_1_fg_text_color_1);
                } else {
                    sourceTextColor = MediaUtils.getColorResource(context,
                            hmi.common.resources.R.color.color_widget_grp_bt_1_disabled_fg_text_color_1);
                    toneStatus = false;
                }
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MAIN_SHORTCUT_TEXT_COLOR,
                        "color" + sourceTextColor);
                remoteViews.setTextColor(R.id.text_view_shortcut_name, sourceTextColor);
            }
            // setup click pending intent
            PendingIntent pendingIntent = getPendingIntent(context, shortcutId, shortcutType, toneStatus);
            if (pendingIntent != null) {
                remoteViews.setOnClickPendingIntent(R.id.relative_layout_shortcut_container, pendingIntent);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaShortcutProvider pendingIntent is null");
            }
            mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_IMPL_UPDATE_SHORTCUT,
                    "shortcutType:" + shortcutType + " isEditMode:" + isInEditMode
                            + " status: " + status + " remoteView:" + remoteViews);
            appWidgetManager.updateAppWidgetOptions(shortcutId, bundle);
            appWidgetManager.updateAppWidget(shortcutId, remoteViews);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaShortcutProvider updateShortcut appWidgetManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add click listener for parent view.
     * @param context : context.
     * @param shortcutId : shortcut Id.
     * @param shortcutType : shortcut type.
     * @return Pending intent object.
     */
    @Nullable
    private PendingIntent getPendingIntent(Context context, int shortcutId,
                                  int shortcutType, boolean status) {
        TraceLog.entryLog();
        PendingIntent pendingIntent = null;
        Intent implicitIntent = new Intent();
        implicitIntent.setAction(Constants.SHORTCUT_SWITCH_SOURCE_ACTION);
        implicitIntent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        Bundle bundle = new Bundle();
        bundle.putString(MediaConstants.SHORTCUT_TYPE, String.valueOf(shortcutType));
        bundle.putBoolean(MediaConstants.SHORTCUT_STATUS, status);
        implicitIntent.putExtras(bundle);
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                MediaConstants.CONST_ZERO);
        if (resolveInfoList == null || resolveInfoList.size() != 1) {
            TraceLog.log(Log.INFO, TAG, "No Receivers found");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                implicitIntent = new Intent(implicitIntent);
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                implicitIntent.setComponent(componentName);
                pendingIntent = PendingIntent.getBroadcast(context, shortcutId,
                        implicitIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            }
        }
        TraceLog.exitLog();
        return pendingIntent;
    }

    /**
     * @brief Method to get shortcut type from widget.
     * @param appWidgetManager : appWidgetManager.
     * @param appWidgetId : widget id.
     * @return SourceType.
     */
    private int getSourceType(AppWidgetManager appWidgetManager, int appWidgetId) {
        TraceLog.entryLog();
        int shortcutType = Constants.SourceType.NONE;
        if (appWidgetManager != null) {
            Bundle bundle = appWidgetManager.getAppWidgetOptions(appWidgetId);
            if (bundle != null && bundle.containsKey(MediaConstants.SHORTCUT_TYPE)) {
                String source = bundle.getString(MediaConstants.SHORTCUT_TYPE);
                if (!TextUtils.isEmpty(source) && TextUtils.isDigitsOnly(source)) {
                    shortcutType = Integer.parseInt(source);
                }
            }
        }
        TraceLog.exitLog();
        return shortcutType;
    }

    /**
     * @brief Method to check if edit mode is enabled.
     * @param shortcutId : shortcut id.
     * @param appWidgetManager : widget manager.
     * @return true edit mode.
     */
    public boolean isInEditMode(int shortcutId, AppWidgetManager appWidgetManager) {
        TraceLog.entryLog();
        Bundle bundle = appWidgetManager.getAppWidgetOptions(shortcutId);
        boolean isEditMode = false;
        if (bundle != null) {
            isEditMode = bundle.getBoolean(EXTRA_EDIT_MODE);
        }
        TraceLog.log(TAG, "isInEditMode: " + isEditMode);
        TraceLog.exitLog();
        return isEditMode;
    }

    /**
     * @brief Method to fetch widget size from AppWidgetManager.
     * @param context : context.
     * @param shortcutId : shortcut id.
     * @return String : widgetSize.
     */
    public String getWidgetSize(Context context, int shortcutId) {
        TraceLog.entryLog();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        Bundle bundle = appWidgetManager.getAppWidgetOptions(shortcutId);
        String widgetSize = null;
        if (bundle != null) {
            widgetSize = bundle.getString(EXTRA_WIDGET_SIZE);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "onAppWidgetOptionsChanged bundle");
        }
        TraceLog.log(Log.INFO, TAG, "shortcut provider getWidgetSize: " + widgetSize);
        mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_GET_WIDGET_SIZE, widgetSize);
        TraceLog.exitLog();
        return widgetSize;
    }

    /**
     * @brief Method to show loading shortcut layout.
     * @param context : context
     * @param appWidgetId : shortcut id.
     */
    private void showLoadingShortcut(Context context, int appWidgetId) {
        TraceLog.entryLog();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        if (appWidgetManager != null) {
            Bundle bundle = new Bundle();
            boolean isInEditMode = isInEditMode(appWidgetId, appWidgetManager);
            String widgetSize = getWidgetSize(context, appWidgetId);
            bundle.putBoolean(EXTRA_EXTERNAL_UPDATE, false);
            bundle.putBoolean(EXTRA_EDIT_MODE, isInEditMode);
            bundle.putString(EXTRA_WIDGET_SIZE, widgetSize);
            bundle.putBoolean(EXTRA_SHORTCUT_IS_UPDATED, MediaConstants.CONST_TRUE);
            bundle.putBoolean(MediaConstants.EXTRA_SHORTCUT_RECOVERY_MODE, false);
            // It is the responsibility of the configuration activity to update the app widget
            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.shortcut_loading_layout);
            appWidgetManager.updateAppWidgetOptions(appWidgetId, bundle);
            appWidgetManager.updateAppWidget(appWidgetId, remoteViews);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaShortcutProvider showLoadingShortcut appWidgetManager");
        }
        TraceLog.exitLog();
    }

    /**
     * Function to get shortcut recovery status
     * @param appWidgetManager : instance of appWidgetManager
     * @param appWidgetId :  id of appwidget
     * @return boolean : status of recovery mode
     */
    private boolean getRecoveryModeStatus(AppWidgetManager appWidgetManager, int appWidgetId) {
        TraceLog.entryLog();
        Bundle bundle = null;
        boolean isNeedToRecover = false;
        if (appWidgetManager != null) {
            bundle = appWidgetManager.getAppWidgetOptions(appWidgetId);
            if (bundle != null) {
                isNeedToRecover = bundle.getBoolean(MediaConstants.EXTRA_SHORTCUT_RECOVERY_MODE);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaShortcutProvider appWidgetManager bundle is null");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaShortcutProvider getRecoveryModeStatus appWidgetManager is null");
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_SHORTCUT_PROVIDER_GET_RECOV_MOD_STS, isNeedToRecover);
        TraceLog.log(Log.INFO, TAG, "getRecoveryModeStatus: needRecovery :" + isNeedToRecover);
        TraceLog.exitLog();
        return isNeedToRecover;
    }
}