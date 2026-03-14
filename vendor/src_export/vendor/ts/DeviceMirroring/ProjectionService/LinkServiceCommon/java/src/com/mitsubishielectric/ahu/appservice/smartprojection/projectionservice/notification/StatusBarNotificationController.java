/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    StatusBarNotificationController.java
/// @brief    StatusBar Notification Controller.
/// @details  StatusBar Notification Controller. Used to show and hide notification on statusBar.
/// @version 1.0
/// @author  xufusheng
/// @date    2018-11-12
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-11-12            xufusheng         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;
import java.text.SimpleDateFormat;
import android.os.SystemClock;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.Looper;
import android.os.Bundle;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.ComponentName;
import android.widget.RemoteViews;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Icon;
import android.content.Intent;
import android.app.PendingIntent;

import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.ProjectionProperties;

/**
 * The controller of Media Notification for Android Auto or CarPlay.
 */
public class StatusBarNotificationController extends AbsNotificationController {

    private static final String TAG = "StatusBarNotificationController";

    private static final String SHOWPROJECTION_PKG_NAME = "com.mitsubishielectric.ahu.appservice.showprojection";

    private static final String SMARTPROJECTION_PKG_NAME = "com.mitsubishielectric.ahu.appservice.smartprojection";

    private static final String PACKAGE_ANDROID_AUTO = ApplicationSupport.PACKAGE_ANDROID_AUTO;

    private static final String PACKAGE_APPLE_CARPLAY = ApplicationSupport.PACKAGE_APPLE_CARPLAY;

    private static final String ICON_NAME_AA = "ic_android_auto";

    private static final String ICON_NAME_CP = "ic_apple_carplay";

    private static final String COMMON_RESOURCE_PKG_NAME = "hmi.common.resources";

    private static final String ICON_COMMON_NAME_AA = "ic_android_auto_menubar_icon_selector";

    private static final String ICON_COMMON_NAME_CP = "ic_carplay_icon_menubar_icon_selector";

    private static final String PHONE_ITEM = "com.mitsubishielectric.ahu.app.phone";

    private static final String BUNDLE_TAB_POSITION = "BUNDLE_TAB_POSITION";

    private static final String EXTRA_MEDIA = "EXTRA_MEDIA";

    private static final int PHONE_ITEM_POSITION = 3;

    private static final int APPDRAWER_POSITION = 4;

    public static final String ACTION_NOTICATION_ONCLICK_DEVICE
        = "com.mitsubishielectric.ahu.appservice.smartprojection.INTENT_NOTICATION_ONCLICK_DEVICE";

    /**
     * User touch device list icon, need notify to cp to do special process.
     */
    private static final String TOUCH_DEVICE_LIST_ACTION
        = "com.mitsubishielectric.ahu.appservice.smartprojection.cp.carplaymanager.RECEIVER_TOUCH_DEVICE_LIST_ACTION";

    public static final Intent INTENT_NOTICATION_ONCLICK_DEVICE
            = new Intent(ACTION_NOTICATION_ONCLICK_DEVICE);

    private static final String DEVICE_ID = "smartprojection_button_text_devices";

    public static final String DEBUG_HU_CONFIGURATION = "debug.hu.configurarion";

    private String mManufacturerName = "";

    /**
     * boolean init Failed.
     */
    private boolean initFailed;

    /**
     * Index of aap ImageView Resource in Parameters.
     */
    public static final int AAP_INDEX_IMAGEVIEW_RES = 0;

    /**
     * Index of cp ImageView Resource in Parameters.
     */
    public static final int CP_INDEX_IMAGEVIEW_RES = 1;

    /**
     * Index of Layout Id in Parameters.
     */
    public static final int INDEX_LAYOUT_ID = 2;

    /**
     * Index of Android Auto.
     */
    public static final int INDEX_AAP_MANUFACTURER_NAME = 3;

    /**
     * Index of CarPlay.
     */
    public static final int INDEX_CP_MANUFACTURER_NAME = 4;

    /**
     * Index of device layout in Parameters.
     */
    public static final int INDEX_DEVICE_LAYOUT_ID = 5;

    /**
     * Index of CarPlay on Menubar.
     */
    public static final int INDEX_CP_MENUBAR_NAME = 6;

    /**
     * Index of CarLife ImageView Resource in Parameters.
     */
    public static final int CL_INDEX_IMAGEVIEW_RES = 7;

    /**
     * Index of CarLife.
     */
    public static final int INDEX_CL_MANUFACTURER_NAME = 8;

    /**
     * Index of TextView Id in Parameters.
     */
    public static final int INDEX_TEXTVIEW_ID = 9;

    /**
     * Index length.
     */
    public static final int INDEX_LENGTH = 10;

    /**
     * Context object.
     */
    private Context mContext;

    /**
     * RemoteViews RemoteViews.
     */
    private RemoteViews mRemoteViews;

    /**
     * Text View Resource ID.
     */
    private int mTextViewResId;

    /**
     * NotificationManager object.
     */
    private NotificationManager mNotificationManager;

    /**
     * The construct method.
     */
    private StatusBarNotificationController() {
    }

    /**
     * Image View Resource.
     */
    private int mImageViewRes;

    /**
     * int connection state.
     */
    private int mConnectionState;

    /**
     * RemoteViews mDeviceViews.
     */
    private RemoteViews mDeviceViews;

    /**
     * boolean Device Notification Showing.
     */
    private boolean mDeviceNotificationShowing;

    /**
     * RemoteViews mDeviceRemoteViews.
     */
    private RemoteViews mDeviceRemoteViews;

    /**
     * int mDeviceLayoutId.
     */
    private int mDeviceLayoutId;

    /**
     * int mDeviceLayoutIdOnclick.
     */
    private int mDeviceLayoutIdOnclick;

    /**
     * boolean Media Focused.
     */
    PendingIntent mPhoneDeviceIntent;

    /**
     * The method of return StatusBarNotificationController object.
     *
     * @return The StatusBarNotificationController object.
     */
    public static StatusBarNotificationController getInstance() {
        return StatusBarNotificationControllerInner.sStatusBarNotificationController;
    }

    /**
     * The static class .
     */
    private static class StatusBarNotificationControllerInner {
        public static StatusBarNotificationController sStatusBarNotificationController
                = new StatusBarNotificationController();
    }

    /**
     * The method of init.
     */
    public void init(Context context, NotificationManager notificationManager) {
        LogUtil.info(TAG, "StatusBarNotificationController init");
        mContext = context;
        mNotificationManager = notificationManager;
        // mNotificationManager.updateItemIcon(null, null, null);
        // mNotificationManager.removeApplication(PACKAGE_ANDROID_AUTO);
        mNotificationManager.removeApplication(PACKAGE_APPLE_CARPLAY);
        mDeviceLayoutId = mNotificationManager.getLayoutByType(NotificationManager
                .NotificationType.NOTIFICATION_TYPE_STATUS_BAR);
        List<Integer> parameters = mNotificationManager.getParametersByType(NotificationManager
                .NotificationType.NOTIFICATION_TYPE_STATUS_BAR);
        if (null == parameters || -1 == mDeviceLayoutId
                || parameters.size() != INDEX_LENGTH) {
            LogUtil.info(TAG, "StatusBarNotificationController init failed");
            initFailed = true;
            return;
        }
        mTextViewResId = parameters.get(INDEX_TEXTVIEW_ID);
        mDeviceLayoutIdOnclick = parameters.get(INDEX_DEVICE_LAYOUT_ID);
        INTENT_NOTICATION_ONCLICK_DEVICE.addFlags(Intent.FLAG_RECEIVER_INCLUDE_BACKGROUND);
        mPhoneDeviceIntent = PendingIntent.getBroadcast(context, 0,
                INTENT_NOTICATION_ONCLICK_DEVICE, PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /**
     * The method of update Manufacturer Info.
     */
    @Override
    protected void updateManufacturerInfo(int state) {
        List<Integer> parameters = mNotificationManager.getParametersByType(NotificationManager
            .NotificationType.NOTIFICATION_TYPE_STATUS_BAR);
        if (null == parameters || -1 == mDeviceLayoutId
                || parameters.size() != INDEX_LENGTH) {
            LogUtil.info(TAG, "StatusBarNotificationController init failed");
            initFailed = true;
            return;
        }
        synchronized (mLock) {

            if (STATUS_CONNECTION_AAP == state) {
                mManufacturerName = mContext.getResources().getString(
                        parameters.get(INDEX_AAP_MANUFACTURER_NAME));
                mImageViewRes = parameters.get(AAP_INDEX_IMAGEVIEW_RES);
                mNotificationManager.updateItemIcon(
                        ICON_COMMON_NAME_AA,
                        COMMON_RESOURCE_PKG_NAME, SHOWPROJECTION_PKG_NAME,
                        "Android");
                // mNotificationManager.addApplication(PACKAGE_ANDROID_AUTO);
            } else if (STATUS_CONNECTION_CP == state) {
                mManufacturerName = mContext.getResources().getString(
                        parameters.get(INDEX_CP_MENUBAR_NAME));
                mImageViewRes = parameters.get(CP_INDEX_IMAGEVIEW_RES);
                mNotificationManager.updateItemIcon(
                        ICON_COMMON_NAME_CP,
                        COMMON_RESOURCE_PKG_NAME, SHOWPROJECTION_PKG_NAME,
                        "CarPlay");
                mNotificationManager.addApplication(PACKAGE_APPLE_CARPLAY);
            }  else if (STATUS_CONNECTION_CARLIFE == state) {
                LogUtil.info(TAG, "updateManufacturerInfo skip carlife updateItemIcon and addApplication");
                mManufacturerName = mContext.getResources().getString(
                        parameters.get(INDEX_CL_MANUFACTURER_NAME));
                mImageViewRes = parameters.get(CL_INDEX_IMAGEVIEW_RES);
                /* mNotificationManager.updateItemIcon(
                        Icon.createWithResource(mContext, mImageViewRes),
                        mManufacturerName, SHOWPROJECTION_PKG_NAME); */
                // mNotificationManager.addApplication(StringConst.APP_DRAWER_CONTENT_CAR_LIFE_NAME);
            }  else {
                if (STATUS_CONNECTION_AAP == mConnectionState) {
                    // mNotificationManager.removeApplication(PACKAGE_ANDROID_AUTO);
                } else if (STATUS_CONNECTION_CP == mConnectionState) {
                    mNotificationManager.removeApplication(PACKAGE_APPLE_CARPLAY);
                } else if (STATUS_CONNECTION_CARLIFE == mConnectionState) {
                    LogUtil.info(TAG, "updateManufacturerInfo skip carlife removeApplication");
                    // mNotificationManager.removeApplication(StringConst.APP_DRAWER_CONTENT_CAR_LIFE_NAME);
                }

                mManufacturerName = null;
                mImageViewRes = 0;
                mScreenFocused = false;
                mNotificationManager.updateItemIcon(null, null, null);
            }
            mConnectionState = state;
            LogUtil.info(TAG, "updateManufacturerInfo Manufacturer Name:" + mManufacturerName);
            updateNotificationLocked();
            LogUtil.info(TAG,"updateManufacturerInfo end");
        }
    }

    /**
     * The method of update Notification.
     */
    @Override
    protected void updateNotificationLocked() {
        if (initFailed) {
            LogUtil.info(TAG, "Can not update device Notification due to init failed");
            return;
        }
        if (checkIsNeedCallCaret()) {
            // Add for CACAQ-13032 Not to show the "Devices" button on Status Bar.
            LogUtil.info(TAG, "Do not show Devices because caret");
            return;
        }
        if (mScreenFocused && (STATUS_CONNECTION_CP == mConnectionState)) {
            if (null != mDeviceRemoteViews) {
                mNotificationManager.removeDeviceInfoView(mDeviceRemoteViews);
            }
            String text = "";
            if (mContext != null) {
                mDeviceRemoteViews = new RemoteViews(mContext.getPackageName(), mDeviceLayoutId);
                text = mContext.getString(hmi.common.resources.R.string.smartprojection_button_text_devices);
            }
            if (null != mDeviceRemoteViews) {
                mDeviceRemoteViews.setTextViewText(mTextViewResId, text);
                mDeviceRemoteViews.setOnClickPendingIntent(mDeviceLayoutIdOnclick, mPhoneDeviceIntent);
                mDeviceNotificationShowing = true;
                mNotificationManager.addDeviceInfoView(mDeviceRemoteViews);
            }
        } else if (mDeviceNotificationShowing) {
            if (null != mDeviceRemoteViews) {
                mNotificationManager.removeDeviceInfoView(mDeviceRemoteViews);
            }
            mDeviceNotificationShowing = false;
            mDeviceRemoteViews = null;
        }
    }

    /**
     * Check need call caret or not.
     * @return Need call caret or not.
     */
    public boolean checkIsNeedCallCaret() {
        String huConfiguration = ProjectionProperties.getInstance()
                .get(DEBUG_HU_CONFIGURATION, "MP_1024");
        LogUtil.info(TAG, "checkIsNeedCallCaret huConfiguration:" + huConfiguration);
        if (huConfiguration.equals("MP_1024") || huConfiguration.equals("MP_1920")) {
            return true;
        }
        return false;
    }

    /**
     * The method of handle DeviceButton Press.
     */
    public void handleDeviceButtonPress() {
        Bundle bundle = new Bundle();
        bundle.putInt(BUNDLE_TAB_POSITION, PHONE_ITEM_POSITION);
        Intent phoneIntent = new Intent(PHONE_ITEM);
        phoneIntent.putExtra(EXTRA_MEDIA, bundle);
        sendBroadcastIntent(phoneIntent, bundle);
        Intent activityIntent = mContext.getPackageManager().getLaunchIntentForPackage(PHONE_ITEM);
        try {
            mContext.startActivity(activityIntent);
        } catch (ActivityNotFoundException exception) {
            LogUtil.warning(TAG, "handleDeviceButtonPress ActivityNotFound");
        }

        Intent touchDeviceListIntent = new Intent();
        touchDeviceListIntent.setAction(TOUCH_DEVICE_LIST_ACTION);
        mContext.sendBroadcast(touchDeviceListIntent);
    }

    private void sendBroadcastIntent(Intent implicitIntent, Bundle bundle) {
        // Retrieve all Receivers that can match the given intent
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent, 0);
        if (resolveInfoList == null || resolveInfoList.size() == 0) {
            LogUtil.info(TAG, "sendBroadcastIntent failed");
        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                Intent explicitIntent = new Intent();
                ComponentName componentName = new
                       ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                       resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                mContext.sendBroadcast(explicitIntent);
            }
        }
    }

}
