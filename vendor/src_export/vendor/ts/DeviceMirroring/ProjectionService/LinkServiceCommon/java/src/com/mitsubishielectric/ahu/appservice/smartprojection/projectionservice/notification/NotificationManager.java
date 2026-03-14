/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    NotificationManager.java
/// @brief    Notification manager.
/// @details  Notification manager. Used to show and hide notification.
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
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.widget.RemoteViews;
import android.graphics.drawable.Icon;
import android.annotation.NonNull;
import android.annotation.Nullable;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;

public class NotificationManager {

    public static final String TAG = "NotificationManager";
    public static final String PACKAGE_ANDROID_AUTO = ApplicationSupport.PACKAGE_ANDROID_AUTO;

    private Map<String, Integer> mTypeLayoutMap = new HashMap<String, Integer>();

    private Map<String, List<Integer>> mTypeSourceParametersMap
            = new HashMap<String, List<Integer>>();

    private List<AbsNotificationController> mNotificationControllerList
            = new ArrayList<AbsNotificationController>();

    /**
     * Context object.
     */
    private Context mContext;

    /**
     * NotificationManager singleton object.
     */
    private static NotificationManager sInstance;

    /**
     * StatusBarSupport object.
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * ApplicationSupport object.
     */
    private ApplicationSupport mApplicationSupport;

    private HandlerThread mHandlerThread;

    /**
     * MenuBarSupport object.
     */
    private MenuBarSupport mMenuBarSupport;

    private Handler mHandler;

    // Highlight appdrawer package name for carlife.
    private static final String HIGHLIGHT_APPDRAWER_NAME = "com.mea.meaa.appdrawer";

    /**
     * The type of remoteView on StatusBar.
     */
    public enum NotificationType {
        /**
         * The statusbar type.
         */
        NOTIFICATION_TYPE_STATUS_BAR,
        /**
         * The music type.
         */
        NOTIFICATION_TYPE_MEDIA,
        /**
         * The aa type.
         */
        NOTIFICATION_TYPE_AA,
        /**
         * The cp type.
         */
        NOTIFICATION_TYPE_CP,
        /**
         * The projection type.
         */
        NOTIFICATION_TYPE_PROJECTION,
        /**
         * The incall type.
         */
        NOTIFICATION_TYPE_PHONE;
    }

    /**
     * Get the method of the singleton object. For thread safety, so it needs to be synchronized.
     *
     * @param context context
     *
     * @return NotificationManager
     */
    public static synchronized NotificationManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new NotificationManager(context);
        }
        LogUtil.info(TAG,"NotificationManager getInstance");
        return sInstance;
    }

    MenuBarSupport.OnInitializedListener mMenuBarSupportListener =
            new MenuBarSupport.OnInitializedListener() {
        @Override
        public void onReady(MenuBarSupport menuBarSupport) {
            LogUtil.info(TAG, "MenuBarSupport is onReady");
            mMenuBarSupport = menuBarSupport;
            new Thread() {
                public void run() {
                    updateItemIcon(null, null, null);
                }
            }.start();
        }
    };

    ApplicationSupport.OnInitializedListener mApplicationSupportListener =
            new ApplicationSupport.OnInitializedListener() {
        @Override
        public void onReady(ApplicationSupport applicationSupport) {
            LogUtil.info(TAG, "ApplicationSupport is onReady");
            mApplicationSupport = applicationSupport;
        }
    };

    StatusBarSupport.OnInitializedListener mStatusBarSupportListener =
            new StatusBarSupport.OnInitializedListener() {
        @Override
        public void onReady(StatusBarSupport statusBarSupport) {
            LogUtil.info(TAG, "StatusBarSupport is onReady");
            mStatusBarSupport = statusBarSupport;
        }
    };

    /**
     * Check the application support is ready.
     * @return boolean isReady.
     */
    public boolean isApplicationSupportReady() {
        boolean isReady = false;
        isReady = (mApplicationSupport == null) ? false : true;
        LogUtil.info(TAG, "isApplicationSupportReady isReady:" + isReady);
        return isReady;
    }

    private NotificationManager(Context context) {
        mContext = context;
        LogUtil.info(TAG, "NotificationManager start");
        MenuBarSupport.init(context);
        MenuBarSupport.getInstance(mMenuBarSupportListener);
        ApplicationSupport.init(context);
        ApplicationSupport.getInstance(mApplicationSupportListener);
        StatusBarSupport.init(context);
        StatusBarSupport.getInstance(mStatusBarSupportListener);
    }

    /**
     * The method used to init Layout and Parameters.
     */
    public void initLayoutAndParameters(NotificationType notificationType,
            int layout, List parameters) {
        LogUtil.info(TAG,"init Layout and Parameters by Type: " + notificationType.name());
        mTypeLayoutMap.put(notificationType.name(), layout);
        mTypeSourceParametersMap.put(notificationType.name(), parameters);
    }

    /**
     * The method used to init Controllers.
     */
    public void initControllers() {
        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();
        mHandler = new NotificationHandler(mHandlerThread.getLooper());
        MediaNotificationController.getInstance().init(mContext, mHandler, this);
        PhoneNotificationController.getInstance().init(mContext, mHandler, this);
        StatusBarNotificationController.getInstance().init(mContext, this);
        mNotificationControllerList.add(MediaNotificationController.getInstance());
        mNotificationControllerList.add(PhoneNotificationController.getInstance());
        mNotificationControllerList.add(StatusBarNotificationController.getInstance());
    }

    /**
     * Get the Parameters by Type.
     *
     * @param notificationType notificationType
     *
     * @return List parameters
     */
    public List<Integer> getParametersByType(NotificationType notificationType) {
        LogUtil.info(TAG,"Get Parameters by Type: " + notificationType.name());
        if (mTypeSourceParametersMap.containsKey(notificationType.name())) {
            return mTypeSourceParametersMap.get(notificationType.name());
        }
        return null;
    }

    /**
     * Get the Layout by Type.
     *
     * @param notificationType notificationType
     *
     * @return layout
     */
    public int getLayoutByType(NotificationType notificationType) {
        LogUtil.info(TAG,"Get layout by Type: " + notificationType.name());
        if (mTypeLayoutMap.containsKey(notificationType.name())) {
            return mTypeLayoutMap.get(notificationType.name());
        }
        return -1;
    }

    /**
     * The method used to add Device on StatusBar.
     *
     * @param notification RemoteViews.
     */
    public void addDeviceInfoView(@NonNull RemoteViews notification) {
        LogUtil.info(TAG,"Add Device View on StatusBar, RemoteViews: "
                +  notification.hashCode());
        try {
            mStatusBarSupport.useCustomStatusBarTimeView(notification);
        } catch (Exception ex) {
            LogUtil.error(TAG,"Add Device View on StatusBar Failed" + ex.getLocalizedMessage());
        }
    }

    /**
     * The method used to remove Device on StatusBar.
     *
     * @param notification RemoteViews.
     */
    public void removeDeviceInfoView(@NonNull RemoteViews notification) {
        LogUtil.info(TAG,"Remove Device View on StatusBar, RemoteViews: "
                +  notification.hashCode());
        try {
            mStatusBarSupport.useCustomStatusBarTimeView(null);
        } catch (Exception ex) {
            LogUtil.error(TAG,"Remove Device View on StatusBar Failed" + ex.getLocalizedMessage());
        }
    }

    /**
     * Update an item by custom {@link android.graphics.drawable.Icon}
     *
     * @param icon {@link android.graphics.drawable.Icon}
     * @param label label of item in menubar
     * @param pkgName pkgName
     */
    public void updateItemIcon(@Nullable Icon icon,
                @Nullable String label, @Nullable String pkgName) {
        if (mMenuBarSupport == null) {
            LogUtil.info(TAG,"updateItemIcon, can not get menubar instance return ");
            return;
        }
        LogUtil.info(TAG,"updateItemIcon, icon: " +  icon);
        LogUtil.info(TAG,"updateItemIcon, label: " + label);
        try {
            mMenuBarSupport.updateItemIcon(MenuBarSupport.ITEM_PHONE, icon, label, pkgName);
        } catch (Exception ex) {
            LogUtil.error(TAG,"updateItemIcon Failed");
        }
    }

    /**
     * Update an item by name of resource.
     *
     * @param resName name of resource.
     * @param packageName name of the package for the resource where it is located.
     * @param packageNameToLaunch custom name of the package to launch item.
     * @param label custom label of the item.
     */
    public void updateItemIcon(@Nullable String resName,
            @NonNull String packageName, @Nullable String packageNameToLaunch,
            @Nullable String label) {
        if (mMenuBarSupport == null) {
            LogUtil.info(TAG,"updateItemIcon, can not get menubar instance return ");
            return;
        }
        LogUtil.info(TAG,"updateItemIcon, name: " +  resName);
        LogUtil.info(TAG,"updateItemIcon, packageName: " + packageName);
        LogUtil.info(TAG,"updateItemIcon, label: " + label);
        try {
            mMenuBarSupport.updateItemIcon(MenuBarSupport.ITEM_PHONE, resName, packageName,
                packageNameToLaunch, label);
        } catch (Exception ex) {
            LogUtil.error(TAG,"updateItemIcon Failed");
        }
    }

    /**
     * The method used to add notificationView on StatusBar.
     *
     * @param notification RemoteViews.
     */
    public void addStatusBarInfoView(@NonNull RemoteViews notification) {
        LogUtil.info(TAG,"Add View on StatusBar, RemoteViews: " +  notification.hashCode());
        try {
            mStatusBarSupport.addStatusBarInfoView(notification);
        } catch (Exception ex) {
            LogUtil.error(TAG,"Add View on StatusBar Failed");
        }
    }

    /**
     * The method used to add notificationView on StatusBar.
     *
     * @param notification RemoteViews.
     */
    public void addStatusBarInfoView(@NonNull RemoteViews notification, int priority) {
        LogUtil.info(TAG,"Add View on StatusBar, RemoteViews: " +  notification.hashCode()
            + " priority:" + priority);
        try {
            mStatusBarSupport.addStatusBarInfoView(notification, priority);
        } catch (Exception ex) {
            LogUtil.error(TAG,"Add View on StatusBar Failed");
        }
    }

    /**
     * The method used to remove notification on StatusBar.
     *
     * @param notification RemoteViews.
     */
    public void removeStatusBarInfoView(@NonNull RemoteViews notification) {
        LogUtil.info(TAG,"Remove View on StatusBar, RemoteViews: " +  notification.hashCode());
        try {
            mStatusBarSupport.removeStatusBarInfoView(notification);
        } catch (Exception ex) {
            LogUtil.error(TAG,"Remove View on StatusBar Failed" + ex.getLocalizedMessage());
        }

    }

    /**
     * The method used to update ScreenFocus State.
     *
     * @param hasFocus hasFocus.
     */
    public void updateScreenFocusState(boolean hasFocus, boolean isDisconnect) {
        for (AbsNotificationController controller : mNotificationControllerList) {
            controller.updateScreenFocusState(hasFocus, isDisconnect);
        }
    }

    /**
     * The method of update LinkStatus.
     *
     * @param isDisconnect isDisconnect
     *
     */
    public void updateDeviceLinkStatus(boolean isDisconnect) {
        for (AbsNotificationController controller : mNotificationControllerList) {
            controller.updateDeviceLinkStatus(isDisconnect);
        }
    }

    /**
     * The method used to update Manufacturer Info.
     *
     * @param state connection State.
     */
    public void updateManufacturerInfo(int state) {
        for (AbsNotificationController controller : mNotificationControllerList) {
            controller.updateManufacturerInfo(state);
        }
    }

    /**
     * The method used to setApplication enable.
     *
     * @param name app name.
     * @param isEnable true enable, false disable.
     */
    public void setApplicationEnabled(String name, boolean isEnable) {
        LogUtil.info(TAG,"setApplicationEnabled, name: " + name + " isEnable:" + isEnable);
        if (mApplicationSupport != null) {
            try {
                boolean result = mApplicationSupport.setApplicationEnabled(name, isEnable);
                LogUtil.info(TAG,"setApplicationEnabled, result: " + result);
            } catch (Exception ex) {
                LogUtil.error(TAG,"setApplicationEnabled Failed" + ex.getLocalizedMessage());
            }
        } else {
            LogUtil.info(TAG,"setApplicationEnabled, mApplicationSupport == null");
        }
    }

    /**
     * The method used to add icon on AppDrawer.
     *
     */
    public void addApplication(String name) {
        LogUtil.info(TAG,"addApplication, name: " + name);
        if (mApplicationSupport != null) {
            try {
                int numberOfAppsAffected = mApplicationSupport.setApplicationAvailable(name, true) ? 1 : 0;
                LogUtil.info(TAG,"addApplication, numberOfAppsAffected: " + numberOfAppsAffected);
            } catch (Exception ex) {
                LogUtil.error(TAG,"addApplication Failed" + ex.getLocalizedMessage());
            }
        } else {
            LogUtil.info(TAG,"addApplication, mApplicationSupport == null");
        }
    }

    /**
     * The method used to remove notification on StatusBar.
     *
     */
    public void removeApplication(String name) {
        LogUtil.info(TAG,"removeApplication, name: " +  name);
        if (mApplicationSupport != null) {
            try {
                int numberOfAppsAffected = mApplicationSupport.setApplicationAvailable(name, false)  ? 1 : 0;
                LogUtil.info(TAG,"removeApplication, numberOfAppsAffected: " + numberOfAppsAffected);
            } catch (Exception ex) {
                LogUtil.error(TAG,"removeApplication Failed" + ex.getLocalizedMessage());
            }
        } else {
            LogUtil.info(TAG,"removeApplication, mApplicationSupport == null");
        }
    }

    /**
     * The method used to highlight AppDrawer in menuBar.
     *
     */
    public void highlightClMenuBar() {
        LogUtil.info(TAG,"highlightClMenuBar");
        if (mMenuBarSupport == null) {
            LogUtil.info(TAG,"highlightClMenuBar, can not get menubar instance return ");
            return;
        }
        try {
            mMenuBarSupport.highlightMenuBarItem(HIGHLIGHT_APPDRAWER_NAME);
        } catch (Exception ex) {
            LogUtil.error(TAG,"highlightClMenuBar Failed");
        }
    }

    /**
     * The method used to remove highlight AppDrawer in menuBar.
     *
     */
    public void removeClMenuBarHighlighting() {
        LogUtil.info(TAG,"removeClMenuBarHighlighting");
        if (mMenuBarSupport == null) {
            LogUtil.info(TAG,"removeClMenuBarHighlighting, can not get menubar instance return ");
            return;
        }
        try {
            mMenuBarSupport.removeMenuBarItemHighlighting(HIGHLIGHT_APPDRAWER_NAME);
        } catch (Exception ex) {
            LogUtil.error(TAG,"removeMenuBarItemHighlighting Failed");
        }
    }

    /**
     * The method used to set caret state.
     *
     * @param caretState caret State.
     */
    public void setCpAaCaretState(int caretState) {
        LogUtil.info(TAG,"setCpAaCaretState careState:" + caretState);
        if (mMenuBarSupport == null) {
            LogUtil.info(TAG,"setCpAaCaretState, can not get menubar instance return ");
            return;
        }
        try {
            mMenuBarSupport.setCaretState(MenuBarSupport.ITEM_PHONE, caretState);
        } catch (Exception ex) {
            LogUtil.error(TAG,"setCpAaCaretState Failed");
        }
    }
}
