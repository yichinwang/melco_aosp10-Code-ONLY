/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui;

import android.annotation.DrawableRes;
import android.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringDef;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.UserHandle;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.hmi.common.utils.RemoteViewsOverflowChecker;
import com.mitsubishielectric.ahu.hmi.common.utils.CommonUtils;
import com.mitsubishielectric.ahu.hmi.support.common.SLog;
import com.mitsubishielectric.ahu.hmi.support.common.SupportMethod;
import com.mitsubishielectric.ahu.hmi.support.common.OnCallFailureListener;
import com.mitsubishielectric.ahu.hmi.support.systemui.Constants.InternalCategory;
import com.mitsubishielectric.ahu.hmi.support.systemui.Constants.InternalSlot;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;


import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.AUTHORITY;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.BITMAP_MAX_SIZE_BYTES;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.PROJECTION_STATUS_PATH;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.REMOTE_VIEW_MAX_SIZE_BYTES;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.SECONDARY_USER_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.SYSTEM_BARS_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.SYSTEM_UI_PACKAGE_NAME;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 * <p>
 * Provides the API to add/remove/update an icon/text info in status bar.
 */
@SuppressWarnings("WeakerAccess")
public final class StatusBarSupport {

    private static final String TAG = StatusBarSupport.class.getSimpleName();

    public static final String CATEGORY_DRIVER = InternalCategory.DRIVER;
    public static final String CATEGORY_PASSENGER = InternalCategory.PASSENGER;

    public static final String SLOT_TEMPERATURE = InternalSlot.TEMPERATURE;
    public static final String SLOT_SEAT = InternalSlot.SEAT;
    public static final String SLOT_WHEEL = InternalSlot.WHEEL;

    public static final int THEME_DEFAULT = 100;
    public static final int THEME_OPAQUE = 101;
    public static final int THEME_TRANSPARENT = 102;

    public static final int STATUS_BAR_SHORTCUT_PROFILE = 1 << 0;
    public static final int STATUS_BAR_SHORTCUT_COMPASS = 1 << 1;
    public static final int STATUS_BAR_SHORTCUT_CAMERAS = 1 << 2;
    public static final int STATUS_BAR_SHORTCUT_NOTIFICATION = 1 << 3;
    public static final int STATUS_BAR_SHORTCUT_WIFI = 1 << 4;
    public static final int STATUS_BAR_SHORTCUT_TEMP = 1 << 5;
    public static final int STATUS_BAR_SHORTCUT_DEVICE_MANAGER = 1 << 6;
    public static final int STATUS_BAR_SHORTCUT_VEHICLE_CAMERAS = 1 << 7;

    public static final int RES_ID_NO_ICON_CHANGE = 0;

    private static final int DEFAULT_INFO_AREA_NOTIFICATION_ID = 1890234789;


    /**
     * The supported types for shortcuts within StatusBar
     */
    public enum StatusBarShortcuts {
        SHORTCUT_PROFILE,
        SHORTCUT_COMPASS,
        SHORTCUT_CAMERAS,
        SHORTCUT_NOTIFICATION,
        SHORTCUT_WIFI,
        SHORTCUT_TEMP,
        SHORTCUT_DEVICE_MANAGER,
        SHORTCUT_VEHICLE_CAMERAS
    }

    /**
     * The system notification channel
     */
    public static final String SYSTEM_BARS_NOTITICATION_CHANNEL_ID = "_meaa_notification_ch_01_";

    /**
     * The extras
     */
    public static final String EXTRA_SELECT_CLOCK_SETTINGS_TAB = "_extra_select_clock_settings_tab_";
    public static final String EXTRA_CATEGORY_NAME = "category_name";
    public static final String EXTRA_SLOT_NAME = "slot_name";
    public static final String EXTRA_REMOTE_VIEW = "remote_view";
    public static final String EXTRA_REMOTE_VIEW_PRIORITY = "remote_view_priority";
    public static final String EXTRA_VISIBILITY_TIME = "_extra_visibility_time_";

    /**
     * Notification constants. Used as extra in Bundle while building the notification over
     * notification builder. e.g.
     *
     * bundle.putInt(StatusBarSupport.EXTRA_NOTIFICATION_DURATION_IN_SECONDS, durationSeconds);
     * NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
     * .addExtras(bundle)
     *
     * Used to set displaying time for notification.
     */
    public static final String EXTRA_NOTIFICATION_DURATION_IN_SECONDS = "_extra_notification_duration_";
    /**
     * Marks the notification not to be shown in the notification centre.
     */
    public static final String EXTRA_NOTIFICATION_NO_HISTORY = "_extra_notification_android_no_history_";

    /**
     * Key for set that the notification popup show with small icon or not if large icon is absent.
     */
    public static final String EXTRA_NOTIFICATION_SHOW_SMALL_ICON = "_extra_notification_show_small_icon_";
    /**
     * Refers to vehicle settings features, which are used in notification filtering.
     */
    public static final String EXTRA_NOTIFICATION_KIND = "_extra_notification_android_kind_";
    /**
     * Marks the notification to be canceled by touch outside popup area.
     */
    public static final String EXTRA_NOTIFICATION_CANCELED_BY_TOUCH_OUTSIDE = "_extra_notification_canceled_by_touch_outside_";

    public static final int PROJECTION_OFF = 0;
    public static final int PROJECTION_ANDROID_AUTO = 1;
    public static final int PROJECTION_CAR_PLAY = 2;
    /**
     * The URI used to notify about Projectionchanges
     */
    public static final Uri PROJECTION_STATUS_URI = Uri.parse("content://" + AUTHORITY + "/" + PROJECTION_STATUS_PATH);

    /**
     * Enum indicating status bar style
     * <p>
     * THEME_DEFAULT - style defined in the theme by default
     * THEME_OPAQUE - theme dependent opaque style
     * THEME_TRANSPARENT - theme dependent transparent style
     **/
    public enum StatusBarStyleEnum {
        THEME_DEFAULT,
        THEME_OPAQUE,
        THEME_TRANSPARENT;

        public static StatusBarStyleEnum getStatusBarStyle(int style) {
            switch (style) {
                case StatusBarSupport.THEME_DEFAULT:
                    return THEME_DEFAULT;
                case StatusBarSupport.THEME_OPAQUE:
                    return THEME_OPAQUE;
                case StatusBarSupport.THEME_TRANSPARENT:
                    return THEME_TRANSPARENT;
                default:
                    return null;
            }
        }
    }

    /**
     * The extra indicates whether the application launched from Quick setting in StatusBar.
     */
    public static final String EXTRA_LAUNCHED_FROM_QS_PANEL = Constants.EXTRA_LAUNCHED_FROM_QS_PANEL;

    /**
     * Intent action to listen for app package that comes foreground
     */
    public static final String TOP_TASK_CHANGED_ACTION = Constants.TOP_TASK_CHANGED_ACTION;
    /**
     * Key for top task package in extras
     */
    public static final String EXTRA_TOP_TASK_PACKAGE = Constants.EXTRA_TOP_TASK_PACKAGE;


    @Retention(RetentionPolicy.SOURCE)
    @StringDef({SLOT_TEMPERATURE, SLOT_SEAT, SLOT_WHEEL})
    public @interface Slot {
    }

    @Retention(RetentionPolicy.SOURCE)
    @StringDef({CATEGORY_DRIVER, CATEGORY_PASSENGER})
    public @interface Category {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({THEME_DEFAULT, THEME_OPAQUE, THEME_TRANSPARENT})
    public @interface StatusBarStyle {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({STATUS_BAR_SHORTCUT_PROFILE, STATUS_BAR_SHORTCUT_COMPASS, STATUS_BAR_SHORTCUT_CAMERAS,
            STATUS_BAR_SHORTCUT_NOTIFICATION, STATUS_BAR_SHORTCUT_WIFI, STATUS_BAR_SHORTCUT_TEMP,
            STATUS_BAR_SHORTCUT_DEVICE_MANAGER, STATUS_BAR_SHORTCUT_VEHICLE_CAMERAS})
    public @interface StatusBarShortcut {
    }

    private static String sCallingAppName;

    private Context mContext;
    private final Set<WeakReference<OnInitializedListener>> mOnInitializedListeners =
            Collections.synchronizedSet(new HashSet<>());
    private Boolean mHMIVisible;
    private final Set<OnHMIVisibilityChangedListener> mOnHMIVisibilityChangedListeners =
            Collections.synchronizedSet(new HashSet<>());
    private final Set<OnCallFailureListener> mOnCallFailureListeners =
            Collections.synchronizedSet(new HashSet<>());

    private ISystemBarsController mService;
    private ISecondaryUserServiceProvider mSecondaryUserServiceProvider;
    private BroadcastReceiver mBroadcastReceiver;
    private ServiceConnection mConnection;
    private Handler mHandler;
    private boolean mIsServiceReady;

    private StatusBarSupport() {
    }

    private static class InstanceHolder {
        static final StatusBarSupport sInstance = new StatusBarSupport();
    }

    /**
     * Is used to get instance of StatusBarSupport
     *
     * @param context {@link Context}
     * @return singleton instance of StatusBarSupport
     */
    @Deprecated
    public static StatusBarSupport getInstance(@NonNull Context context) {
        init(context);
        String packageName = InstanceHolder.sInstance.mContext.getApplicationInfo().packageName;
        int lastSegmentIndexStart = packageName.lastIndexOf(".") + 1;
        sCallingAppName = packageName.substring(lastSegmentIndexStart);
        return InstanceHolder.sInstance;
    }

    public static void init(Context context) {
        InstanceHolder.sInstance.mContext = context;
        String packageName = context.getApplicationInfo().packageName;
        int lastSegmentIndexStart = packageName.lastIndexOf(".") + 1;
        sCallingAppName = packageName.substring(lastSegmentIndexStart);

        SLog.initLogdog(Logger.MEAA_APP_HMI_FUNCTION_ID);
        SLog.d(TAG, sCallingAppName + " init");
        InstanceHolder.sInstance.init();
        InstanceHolder.sInstance.registerOnHMIVisible();
    }

    public static void init(Context context, OnCallFailureListener onCallFailureListener) {
        init(context);
        InstanceHolder.sInstance.addOnCallFailureListener(onCallFailureListener);
    }

    public static void getInstance(OnInitializedListener onReady) {
        StatusBarSupport statusBarSupport = StatusBarSupport.InstanceHolder.sInstance;
        if (statusBarSupport.mContext == null) {
            throw new IllegalStateException("init() must be called first!");
        }
        statusBarSupport.mHandler.post(() -> {
            statusBarSupport.mOnInitializedListeners.add(new WeakReference<>(onReady));
            if (statusBarSupport.isSupportReady()) {
                onReady.onReady(InstanceHolder.sInstance);
            }
        });
    }

    /**
     * Removes OnInitializedListener from the Set of listeners
     *
     * @param onInitializedListener
     */
    public void unregisterOnInitializedListener(OnInitializedListener onInitializedListener){
        CommonUtils.removeFromWeakReferenceCollection(
                mOnInitializedListeners, onInitializedListener);
    }

    private boolean isSupportReady() {
        String logString = String.format(Locale.US, "mService = %s; isSupportReady() => %b; this = %s",
                mService, mIsServiceReady, this);
        SLog.d(TAG, logString);

        return mService != null && mIsServiceReady;
    }

    private synchronized void init() {
        SLog.d(TAG, sCallingAppName + " init");
        mHandler = new Handler(Looper.getMainLooper());

        //Multiple init call may cause memory leak since unbind is not handled in support class.
        //So bind to service required only once.
        if (mConnection == null) {
            mConnection = new ServiceConnection() {
                public void onServiceConnected(ComponentName className,
                                               IBinder service) {
                    SLog.i(TAG, sCallingAppName + " onServiceConnected: " + className);
                    if (className.getClassName().equals(SYSTEM_BARS_SERVICE_CLASS_NAME)) {
                        onServiceRetrieved(service);
                    } else if (className.getClassName().equals(SECONDARY_USER_SERVICE_CLASS_NAME)) {
                        mSecondaryUserServiceProvider = ISecondaryUserServiceProvider.Stub.asInterface(service);
                        retrieveSystemUserBarsService();
                    } else {
                        //no-op, required by SonarCuber
                    }
                }

                public void onServiceDisconnected(ComponentName className) {
                    SLog.i(TAG, sCallingAppName + " onServiceDisconnected: " + className);
                    mService = null;
                    notifyIsInitialized(null);
                }
            };

            final String serviceName;
            final int flags;
            if (isSystemUser()) {
                serviceName = SYSTEM_BARS_SERVICE_CLASS_NAME;
                flags = 0;
            } else {
                serviceName = SECONDARY_USER_SERVICE_CLASS_NAME;
                flags = Context.BIND_AUTO_CREATE;
            }
            bind(mContext, new ComponentName(SYSTEM_UI_PACKAGE_NAME, serviceName), flags);
        } else {
            SLog.d(TAG, "Already bind to service");
        }
    }


    public void addOnCallFailureListener(OnCallFailureListener onCallFailureListener) {
        mOnCallFailureListeners.add(onCallFailureListener);
    }

    public void removeOnCallFailureListener(OnCallFailureListener onCallFailureListener) {
        mOnCallFailureListeners.remove(onCallFailureListener);
    }

    private void onServiceRetrieved(IBinder service) {
        final ISystemBarsReadyListener l = new ISystemBarsReadyListener.Stub() {
            @Override
            public void onStatusBarReady() {
                SLog.d(TAG, "onStatusBarReady()");
                try {
                    mService.unsubscribeSystemBarsReadyListener(this);
                } catch (RemoteException e) {
                    SLog.e(TAG, "unsubscribeSystemBarsReadyListener() failed");
                }
                mHandler.post(() -> {
                    mIsServiceReady = true;
                    notifyIsInitialized(InstanceHolder.sInstance);
                });
            }
            @Override
            public void onNavBarReady() {/*NOOP*/}
        };
        mService = ISystemBarsController.Stub.asInterface(service);
        try {
            mService.subscribeSystemBarsReadyListener(l);
        } catch (RemoteException e) {
            SLog.e(TAG, "subscribeSystemBarsReadyListener() failed");
        }
    }

    private void retrieveSystemUserBarsService() {
        final ISystemUserServiceCallback serviceCallBack = new ISystemUserServiceCallback.Stub() {
            @Override
            public void onServiceUp(IBinder service, ComponentName serviceName) {
                SLog.d(TAG, "Get Service " + serviceName + " for user " + UserHandle.myUserId());
                onServiceRetrieved(service);
            }
            @Override
            public void onServiceDown(ComponentName serviceName) {
                mConnection.onServiceDisconnected(serviceName);
            }
        };

        try {
            mSecondaryUserServiceProvider.bindSystemUserService(serviceCallBack,
                    new ComponentName(SYSTEM_UI_PACKAGE_NAME, SYSTEM_BARS_SERVICE_CLASS_NAME));
        } catch (RemoteException e) {
            SLog.w(TAG, "Can't get service:");
        }
    }

    private void bind(Context context, ComponentName componentName, int flags) {
        Intent intent = new Intent();
        intent.setComponent(componentName);
        context.bindService(intent, mConnection, flags);
    }

    private static boolean isSystemUser() {
        return UserHandle.myUserId() == UserHandle.SYSTEM.getIdentifier();
    }

    private void notifyIsInitialized(final StatusBarSupport statusBarSupport) {
        synchronized (mOnInitializedListeners) {
            List<WeakReference<OnInitializedListener>> expiredListeners =
                    new ArrayList<>();
            for (WeakReference<OnInitializedListener> w :
                    mOnInitializedListeners) {
                if (w != null) {
                    OnInitializedListener l = w.get();
                    if (l != null) {
                        l.onReady(statusBarSupport);
                    } else {
                        expiredListeners.add(w);
                    }
                }
            }
            //clear expired references
            for (WeakReference<OnInitializedListener> expiredRef :
                    expiredListeners) {
                mOnInitializedListeners.remove(expiredRef);
            }
        }
    }


    /**
     * Changes status bar style according to current defined theme in the system.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_SET_STATUS_BAR_STYLE}
     *
     * @param style {@link StatusBarStyle} of status bar which is theme dependent.
     *              THEME_DEFAULT - style defined in the theme by default
     *              THEME_OPAQUE - theme dependent opaque style
     *              THEME_TRANSPARENT - theme dependent transparent style
     */
    public void setStatusBarStyle(@StatusBarStyle int style) {
        StatusBarStyleEnum styleEnum = StatusBarStyleEnum.getStatusBarStyle(style);

        if (styleEnum != null) {
            SLog.d(TAG, String.format(Locale.US,
                    "app=%s; setStatusBarStyle(style=%s)",
                    sCallingAppName, styleEnum.name()));
            if (mService != null) {
                try {
                    mService.setStatusBarStyle(style, sCallingAppName);
                    return;
                } catch (RemoteException e) {
                    SLog.w(TAG, "setStatusBarStyle failed");
                }
            } else {
                SLog.w(TAG, "setStatusBarStyle mService=null");
            }
        } else {
            SLog.w(TAG, String.format(Locale.US, "app=%s; setStatusBarStyle(style=null)",
                    sCallingAppName));
        }
        notifyOnCallFailureListeners(SupportMethod.STATUS_BAR_SET_STATUS_BAR_STYLE);
    }

    /**
     * Changes statusbar's shortcut icon for current profile if such shortcut exists.
     * Icon is changed only for expanded statusbar (statusbar drawer).
     * If default icon for statusbar is not set and it wasn't set remotely,
     * current icon is used for both statusbar and for expanded statusbar (statusbar drawer).
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_SET_SHORTCUT_ICON}
     *
     * @param shortcut     {@link StatusBarShortcut} which icon we want to change.
     * @param resPackage   Name of the package containing the resource.
     * @param resId        ID of the drawable resource.
     * @param isPersistent indicates whether an icon should be used for
     *                     the current shortcut as persistent i.e. used after device reboot for corespondent profile
     *                     or after profile switching.
     *                     <p>
     *                     If icon is not persistent it will be used over current device session
     *                     and after next device reboot or profile switching previously persistent icon for current shortcut will be used.
     *                     True if it should be treated as persistent, false otherwise.
     */
    public void setShortcutIcon(@StatusBarShortcut int shortcut, String resPackage,
                                @DrawableRes int resId, boolean isPersistent) {
        SLog.d(TAG, "setShortcutIcon shortcut=" + shortcut +
                ",resPackage=" + resPackage + ",resId=" + resId + ",isPersistent=" + isPersistent);
        final Icon icon = Icon.createWithResource(resPackage, resId);
        boolean isSuccessful = setShortcutIcon(shortcut, icon, null, isPersistent);//NOSONAR
        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.STATUS_BAR_SET_SHORTCUT_ICON);
        }
    }

    /**
     * Changes statusbar's favorites shortcut icon for current profile if such shortcut exists.
     * Icon is changed only for statusbar itself (statusbar favorites).
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_SET_SHORTCUT_FAVORITES_ICON}
     *
     * @param shortcut     {@link StatusBarShortcut} which icon we want to change.
     * @param resPackage   Name of the package containing the resource.
     * @param resId        ID of the drawable resource.
     * @param isPersistent indicates whether an icon should be used for
     *                     the current shortcut as persistent i.e. used after device reboot for corespondent profile
     *                     or after profile switching.
     *                     <p>
     *                     If icon is not persistent it will be used over current device session
     *                     and after next device reboot or profile switching previously persistent icon for current shortcut will be used.
     *                     True if it should be treated as persistent, false otherwise.
     */
    public void setShortcutFavoritesIcon(@StatusBarShortcut int shortcut, String resPackage,
            @DrawableRes int resId, boolean isPersistent) {
        SLog.d(TAG, "setShortcutFavoritesIcon shortcut=" + shortcut +
                ",resPackage=" + resPackage + ",resId=" + resId + ",isPersistent=" + isPersistent);
        final Icon icon = Icon.createWithResource(resPackage, resId);
        boolean isSuccessful = setShortcutIcon(shortcut, null, icon, isPersistent);//NOSONAR
        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_SET_SHORTCUT_FAVORITES_ICON);
        }
    }

    /**
     * Changes statusbar's shortcut icon for current profile if such shortcut exists.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_SET_SHORTCUT_ICON_BOTH_ICONS}
     *
     * @param shortcut       {@link StatusBarShortcut} which icon we want to change.
     * @param resPackage     Name of the package containing the resources.
     * @param expandedResId  ID of the drawable resource for expanded statusbar (statusbar drawer)
     * @param favoritesResId ID of the drawable resource for statusbar itself (statusbar favorites)
     * @param isPersistent   indicates whether an icon should be used for
     *                       the current shortcut as persistent i.e. used after device reboot for corespondent profile
     *                       or after profile switching.
     *                       <p>
     *                       If icon is not persistent it will be used over current device session
     *                       and after next device reboot or profile switching previously persistent icon for current shortcut will be used.
     *                       True if it should be treated as persistent, false otherwise.
     */
    public void setShortcutIcon(@StatusBarShortcut int shortcut, String resPackage,
            @DrawableRes int expandedResId, @DrawableRes int favoritesResId, boolean isPersistent) {
        SLog.d(TAG, "setShortcutIcon shortcut=" + shortcut +
                ", resPackage=" + resPackage + ", expandedResId=" + expandedResId + 
                ", favoritesResId=" + favoritesResId + ", isPersistent=" + isPersistent);
        final Icon expandedIcon = expandedResId == RES_ID_NO_ICON_CHANGE ?
                null : Icon.createWithResource(resPackage, expandedResId);
        final Icon favoritesIcon = favoritesResId == RES_ID_NO_ICON_CHANGE ?
                null : Icon.createWithResource(resPackage, favoritesResId);
        boolean isSuccessful = setShortcutIcon(shortcut, expandedIcon, favoritesIcon, isPersistent);//NOSONAR
        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_SET_SHORTCUT_ICON_BOTH_ICONS);
        }
    }

    /**
     * Changes statusbar's shortcut icon for current profile if such shortcut exists.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_SET_SHORTCUT_ICON_BITMAP}
     *
     * @param shortcut     {@link StatusBarShortcut} which icon we want to change.
     * @param bitmap       to set. Bitmap's size must be no more than one megabyte.
     * @param isPersistent indicates whether an icon should be used for
     *                     the current shortcut as persistent i.e. used after device reboot for corespondent profile
     *                     or after profile switching.
     *                     <p>
     *                     If icon is not persistent it will be used over current device session
     *                     and after next device reboot or profile switching previously persistent icon for current shortcut will be used.
     *                     True if it should be treated as persistent, false otherwise.
     */
    @Deprecated
    public void setShortcutIcon(@StatusBarShortcut int shortcut, @NonNull Bitmap bitmap, boolean isPersistent) {
        final int sizeInBytes = bitmap.getAllocationByteCount();
        if (sizeInBytes > BITMAP_MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("Bitmap is too large. " +
                    "Bitmap's size must be no more than one megabyte!");
        }
        SLog.d(TAG, "setShortcutIcon shortcut=" + shortcut + ",bitmap=" + bitmap + ",isPersistent=" + isPersistent);
        final Icon icon = Icon.createWithBitmap(bitmap);
        boolean isSuccessful = setShortcutIcon(shortcut, icon, null, isPersistent);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.STATUS_BAR_SET_SHORTCUT_ICON_BITMAP);
        }
    }

    /**
     * Changes statusbar's shortcut icon for current profile if such shortcut exists.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_SET_SHORTCUT_ICON_BOTH_ICONS_BITMAP}
     *
     * @param shortcut            {@link StatusBarShortcut} which icon we want to change.
     * @param expandedIconBitmap  bitmap to set for expanded statusbar (statusbar drawer). Bitmap's size must be no more than one megabyte.
     * @param favoritesIconBitmap bitmap to set for statusbar itself (statusbar favorites). Bitmap's size must be no more than one megabyte.
     * @param isPersistent        indicates whether an icon should be used for
     *                            the current shortcut as persistent i.e. used after device reboot for corespondent profile
     *                            or after profile switching.
     *                            <p>
     *                            If icon is not persistent it will be used over current device session
     *                            and after next device reboot or profile switching previously persistent icon for current shortcut will be used.
     *                            True if it should be treated as persistent, false otherwise.
     *
     * @deprecated Use {@link #setShortcutIcon(int, String, int, int, boolean)} instead
     */
    @Deprecated
    public void setShortcutIcon(@StatusBarShortcut int shortcut, Bitmap expandedIconBitmap,
            Bitmap favoritesIconBitmap, boolean isPersistent) {
        final int sizeInBytesExpanded = expandedIconBitmap == null ?
                0 : expandedIconBitmap.getAllocationByteCount();
        final int sizeInBytesFavorites = favoritesIconBitmap == null ?
                0 : favoritesIconBitmap.getAllocationByteCount();
        if (sizeInBytesExpanded > BITMAP_MAX_SIZE_BYTES || sizeInBytesFavorites > BITMAP_MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("Bitmap is too large. " +
                    "Bitmap's size must be no more than one megabyte!");
        }
        SLog.d(TAG, "setShortcutIcon shortcut=" + shortcut + ",expandedIconBitmap=" +
                expandedIconBitmap + ",favoritesIconBitmap=" +
                favoritesIconBitmap + ",isPersistent=" + isPersistent);
        final Icon expandedIcon = expandedIconBitmap == null ?
                null : Icon.createWithBitmap(expandedIconBitmap);
        final Icon favoritesIcon = favoritesIconBitmap == null ?
                null : Icon.createWithBitmap(favoritesIconBitmap);
        boolean isSuccessful = setShortcutIcon(shortcut, expandedIcon, favoritesIcon, isPersistent);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_SET_SHORTCUT_ICON_BOTH_ICONS_BITMAP);
        }
    }

    /**
     * Changes statusbar's shortcut favorites icon for current profile if such shortcut exists.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_SET_SHORTCUT_FAVORITES_ICON_BITMAP}
     *
     * @param shortcut     {@link StatusBarShortcut} which icon we want to change.
     * @param bitmap       to set. Bitmap's size must be no more than one megabyte.
     * @param isPersistent indicates whether an icon should be used for
     *                     the current shortcut as persistent i.e. used after device reboot for corespondent profile
     *                     or after profile switching.
     *                     <p>
     *                     If icon is not persistent it will be used over current device session
     *                     and after next device reboot or profile switching previously persistent icon for current shortcut will be used.
     *                     True if it should be treated as persistent, false otherwise.
     *
     * @deprecated Use {@link #setShortcutFavoritesIcon(int, String, int, boolean)} instead
     */
    @Deprecated
    public void setShortcutFavoritesIcon(@StatusBarShortcut int shortcut, @NonNull Bitmap bitmap, boolean isPersistent) {
        final int sizeInBytes = bitmap.getAllocationByteCount();
        if (sizeInBytes > BITMAP_MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("Bitmap is too large. " +
                    "Bitmap's size must be no more than one megabyte!");
        }
        SLog.d(TAG, "setShortcutFavoritesIcon shortcut=" + shortcut +
                ",bitmap=" + bitmap + ",isPersistent=" + isPersistent);
        final Icon icon = Icon.createWithBitmap(bitmap);
        boolean isSuccessful = setShortcutIcon(shortcut, null, icon, isPersistent);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_SET_SHORTCUT_FAVORITES_ICON_BITMAP);
        }
    }

    /**
     * Changes status bar shortcut's item status.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_SET_SHORTCUT_ICON_AVAILABILITY}
     *
     * @param shortcut  shortcut {@link StatusBarShortcut} which icon we want to change.
     * @param isEnabled indicates whether the shortcut should be enabled (true) or not (false)
     */
    public final void setShortcutIconAvailability(@StatusBarShortcut int shortcut, boolean isEnabled) {
        StatusBarShortcuts statusBarShortcut = getStatusBarShortcutsById(shortcut);
        if (statusBarShortcut != null) {
            String logString = String.format(Locale.US,
                    "app=%s; setShortcutIconAvailability(shortcut=%s, isEnabled=%b)",
                    sCallingAppName, statusBarShortcut.name(), isEnabled);
            SLog.d(TAG, logString);
            if (mService != null) {
                try {
                    mService.setShortcutIconAvailability(shortcut, isEnabled);
                    return;
                } catch (RemoteException e) {
                    SLog.w(TAG, "setShortcutIconAvailability failed");
                }
            } else {
                SLog.w(TAG, "setShortcutIconAvailability mService=null");
            }
        } else {
            String logString = String.format(Locale.US,
                    "app=%s; setShortcutIconAvailability(shortcut=%s, isEnabled=%b)",
                    sCallingAppName, "null", isEnabled);
            SLog.w(TAG, logString);
        }
        notifyOnCallFailureListeners(
                SupportMethod.STATUS_BAR_SET_SHORTCUT_ICON_AVAILABILITY);
    }


    private boolean setShortcutIcon(@StatusBarShortcut int shortcut, Icon expandedIcon,
            Icon favoritesIcon, boolean isPersistent) {
        StatusBarShortcuts statusBarShortcut = getStatusBarShortcutsById(shortcut);

        if (statusBarShortcut != null) {
            String logString = String.format(Locale.US,
                    "app=%s; setShortcutIcon(shortcut=%s, isPersistent=%b)",
                    sCallingAppName, statusBarShortcut.name(), isPersistent);
            SLog.d(TAG, logString);

            if (mService != null) {
                try {
                    mService.setShortcutIcon(shortcut, expandedIcon, favoritesIcon, isPersistent);
                    return true;
                } catch (RemoteException e) {
                    SLog.w(TAG, "setShortcutIcon failed");
                }
            } else {
                SLog.w(TAG, "setShortcutIcon mService=null");
            }
        } else {
            String logString = String.format(Locale.US,
                    "app=%s; setShortcutIcon(shortcut=%s, isPersistent=%b)",
                    sCallingAppName, "null", isPersistent);
            SLog.w(TAG, logString);
        }
        return false;
    }

    private StatusBarShortcuts getStatusBarShortcutsById(@StatusBarShortcut int shortcut) {
       StatusBarShortcuts statusBarShortcut = null;
        switch (shortcut) {
            case STATUS_BAR_SHORTCUT_PROFILE:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_PROFILE;
                break;
            case STATUS_BAR_SHORTCUT_COMPASS:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_COMPASS;
                break;
            case STATUS_BAR_SHORTCUT_CAMERAS:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_CAMERAS;
                break;
            case STATUS_BAR_SHORTCUT_NOTIFICATION:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_NOTIFICATION;
                break;
            case STATUS_BAR_SHORTCUT_WIFI:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_WIFI;
                break;
            case STATUS_BAR_SHORTCUT_TEMP:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_TEMP;
                break;
            case STATUS_BAR_SHORTCUT_DEVICE_MANAGER:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_DEVICE_MANAGER;
                break;
            case STATUS_BAR_SHORTCUT_VEHICLE_CAMERAS:
                statusBarShortcut = StatusBarShortcuts.SHORTCUT_VEHICLE_CAMERAS;
                break;
            default:
        }
        if (statusBarShortcut == null || Log.isLoggable(TAG, Log.DEBUG)) {
            SLog.d(TAG, "getStatusBarShortcutsById shortcut=" + shortcut + ",statusBarShortcut=" + statusBarShortcut);
        }
        return statusBarShortcut;
    }

    /**
     * Adds view to the status bar. The place where the view is added depends on {@link Category}
     * and {@link Slot}.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_ADD_STATUS_BAR_VIEW}
     *
     * @param category    {@link Category} of this view. Determines whether the view belongs to
     *                    the passenger or the driver.
     * @param slot        {@link Slot} determines type of information that view describes, namely
     *                    temperature, seat, wheel. The view will be inserted in corresponded predefined slot position.
     * @param remoteViews view to add.
     *
     * @throws IllegalArgumentException if the size of the RemoteViews exceeds the limit,
     * currently 100kb
     */
    public void addStatusBarView(@Category String category, @Slot String slot,
                                 @NonNull RemoteViews remoteViews) throws IllegalArgumentException {
        String logString = String.format(Locale.US,
                "app=%s; addStatusBarView(category=%s, slot=%s, remoteViews.hashCode()=%d)",
                sCallingAppName, category, slot, remoteViews.hashCode());
        SLog.d(TAG, logString);

        if (mService != null) {
            RemoteViewsOverflowChecker.checkOverflow(remoteViews, REMOTE_VIEW_MAX_SIZE_BYTES,
                    "addStatusBarView");
            final Bundle viewData = prepareViewData(remoteViews);
            try {
                mService.addStatusBarView(category, slot, viewData);
                return;
            } catch (RemoteException e) {
                SLog.w(TAG, "addStatusBarView failed");
            }
        } else {
            SLog.w(TAG, "addStatusBarView mService=null");
        }
        notifyOnCallFailureListeners(SupportMethod.STATUS_BAR_ADD_STATUS_BAR_VIEW);
    }

    /**
     * Removes view which was added to the status bar.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_REMOVE_STATUS_BAR_VIEW}
     *
     * @param category category {@link Category} of view.
     * @param slot     {@link Slot} in which was added view.
     */
    public void removeStatusBarView(@Category String category, @Slot String slot) {
        String logString = String.format(Locale.US,
                "app=%s; removeStatusBarView(category=%s, slot=%s)",
                sCallingAppName, category, slot);
        SLog.d(TAG, logString);
        if (mService != null) {
            try {
                mService.removeStatusBarView(category, slot);
                return;
            } catch (RemoteException e) {
                SLog.w(TAG, "removeStatusBarView failed");
            }
        } else {
            SLog.w(TAG, "removeStatusBarView mService=null");
        }
        notifyOnCallFailureListeners(SupportMethod.STATUS_BAR_REMOVE_STATUS_BAR_VIEW);
    }

    /**
     * Adds a view to the status bar which describes some information. It could be playing radio station,
     * general information etc.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_ADD_STATUS_BAR_INFO_VIEW}
     *
     * @param remoteViews {@link RemoteViews} view to add.
     * @param priority priority for showing this view.
     * @param id unique id to manipulate this notification.
     *
     * @throws IllegalArgumentException if the size of the RemoteViews exceeds the limit,
     * currently 100kb.
     */
    public void addStatusBarInfoView(@NonNull RemoteViews remoteViews, int priority, int id)
            throws IllegalArgumentException {
        boolean isSuccessful = false;

        if (remoteViews != null) {
            String logString = String.format(Locale.US,
                    "app=%s; addStatusBarInfoView(priority=%d, remoteViews.hashCode()=%d), id=%d",
                    sCallingAppName, priority, remoteViews.hashCode(), id);
            SLog.d(TAG, logString);
            isSuccessful = addStatusBarInfoViewInternal(remoteViews, priority, id);
        } else {
            String logString = String.format(Locale.US,
                    "app=%s; addStatusBarInfoView(priority=%d, remoteViews.hashCode()=null), id=%d",
                    sCallingAppName, priority, id);
            SLog.d(TAG, logString);
        }
        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_ADD_STATUS_BAR_INFO_VIEW);
        }
    }


    /**
     * Adds a view to the status bar which describes some information. It could be playing radio station,
     * general information etc.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_ADD_STATUS_BAR_INFO_VIEW2}
     *
     * @param remoteViews {@link RemoteViews} view to add.
     * @param priority priority for showing this view.
     *
     * @deprecated Use {@link #addStatusBarInfoView(RemoteViews, int, int)} instead
     *
     * @throws IllegalArgumentException if the size of the RemoteViews exceeds the limit,
     * currently 100kb
     */
    @Deprecated
    public void addStatusBarInfoView(@NonNull RemoteViews remoteViews, int priority)
            throws IllegalArgumentException {
        boolean isSuccessful = false;

        if (remoteViews != null) {
            String logString = String.format(Locale.US,
                    "app=%s; addStatusBarInfoView(priority=%d, remoteViews.hashCode()=%d)",
                    sCallingAppName, priority, remoteViews.hashCode());
            SLog.d(TAG, logString);
            isSuccessful = addStatusBarInfoViewInternal(
                    remoteViews, priority, DEFAULT_INFO_AREA_NOTIFICATION_ID);
        } else {
            String logString = String.format(Locale.US,
                    "app=%s; addStatusBarInfoView(priority=%d, remoteViews.hashCode()=null)",
                    sCallingAppName, priority);
            SLog.d(TAG, logString);
        }

        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_ADD_STATUS_BAR_INFO_VIEW2);
        }
    }

    /**
     * Adds some view to the status bar which describes some information. It could be playing radio station,
     * general information etc.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_ADD_STATUS_BAR_INFO_VIEW3}
     *
     * @param remoteViews {@link RemoteViews} view to add.
     *
     * @deprecated Use {@link #addStatusBarInfoView(RemoteViews, int, int)} instead
     *
     * @throws IllegalArgumentException if the size of the RemoteViews exceeds the limit,
     * currently 100kb
     */
    @Deprecated
    public void addStatusBarInfoView(@NonNull RemoteViews remoteViews)
            throws IllegalArgumentException {
        //if priority is not supplied, assuming its 1, see CACAQ-8747
        final int DEFAULT_PRIORITY = 1;
        boolean isSuccessful = false;

        if (remoteViews != null) {
            String logString = String.format(Locale.US,
                    "app=%s; addStatusBarInfoView(remoteViews.hashCode()=%d)",
                    sCallingAppName, remoteViews.hashCode());
            SLog.d(TAG, logString);
            isSuccessful = addStatusBarInfoViewInternal(
                    remoteViews, DEFAULT_PRIORITY, DEFAULT_INFO_AREA_NOTIFICATION_ID);
        } else {
            String logString = String.format(Locale.US,
                    "app=%s; addStatusBarInfoView(remoteViews.hashCode()=null)",
                    sCallingAppName);
            SLog.d(TAG, logString);
        }

        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_ADD_STATUS_BAR_INFO_VIEW3);
        }
    }

    private boolean addStatusBarInfoViewInternal(@NonNull RemoteViews remoteViews, int priority, int id) {
        if (mService != null) {
            RemoteViewsOverflowChecker.checkOverflow(remoteViews, REMOTE_VIEW_MAX_SIZE_BYTES,
                    "addStatusBarInfoView");
            final Bundle viewData = prepareViewData(remoteViews);
            try {
                mService.addInfoAreaView(viewData, priority, generateInfoViewKey(id));
                return true;
            } catch (RemoteException e) {
                SLog.w(TAG, "addStatusBarInfoView failed");
            }
        } else {
            SLog.w(TAG, "addStatusBarInfoView mService=null");
        }

        return false;
    }

    /**
     * Removes information view which was added before.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_REMOVE_STATUS_BAR_INFO_VIEW}
     *
     * @param id a unique identifier of this view
     */
    public void removeStatusBarInfoView(int id) {
        String logString = String.format(Locale.US,
                "app=%s; removeStatusBarInfoView(id=%d)",
                sCallingAppName, id);
        SLog.d(TAG, logString);

        boolean isSuccessful = removeStatusBarInfoViewInternal(id);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_REMOVE_STATUS_BAR_INFO_VIEW);
        }
    }

    /**
     * Removes information view which was added before.
     * @param remoteViews {@link RemoteViews} view to remove.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_REMOVE_STATUS_BAR_INFO_VIEW_BY_ID}
     *
     * @deprecated Use {@link #removeStatusBarInfoView(int)} instead
     */
    @Deprecated
    public void removeStatusBarInfoView(@NonNull RemoteViews remoteViews) {
        boolean isSuccessful = false;
        if (remoteViews != null) {
            String logString = String.format(Locale.US,
                    "app=%s; removeStatusBarInfoView(remoteViews.hashCode()=%d)",
                    sCallingAppName, remoteViews.hashCode());
            SLog.d(TAG, logString);
            isSuccessful = removeStatusBarInfoViewInternal(DEFAULT_INFO_AREA_NOTIFICATION_ID);
        } else {
            String logString = String.format(Locale.US,
                    "app=%s; removeStatusBarInfoView(remoteViews.hashCode()=null)",
                    sCallingAppName);
            SLog.d(TAG, logString);
        }

        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_REMOVE_STATUS_BAR_INFO_VIEW_BY_ID);
        }
    }

    private boolean removeStatusBarInfoViewInternal(int id) {
        if (mService != null) {
            try {
                mService.removeInfoAreaView(generateInfoViewKey(id));
                return true;
            } catch (RemoteException e) {
                SLog.w(TAG, "removeStatusBarInfoView failed");
            }
        } else {
            SLog.w(TAG, "removeStatusBarInfoView mService=null");
        }
        return false;
    }

    /**
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_ENABLE_PROJECTION_MODE}
     *
     * Deprecated
     */
    @Deprecated
    public void enableProjectionMode(boolean enabled) {
        String logString = String.format(Locale.US,
                "app=%s; enableProjectionMode(enabled=%b)",
                sCallingAppName, enabled);
        SLog.d(TAG, logString);
        enableAndroidAutoMode(enabled);
    }

    /**
     * Toggles system between Car Play mode and Normal mode.
     * When enabled, navigation bar remains hidden.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_ENABLE_CAR_PLAY_MODE}
     *
     * @param enabled indicates whether Car Play mode enabled or disabled.
     */
    public void enableCarPlayMode(boolean enabled) {
        String logString = String.format(Locale.US,
                "app=%s; enableCarPlayMode(enabled=%b)",
                sCallingAppName, enabled);
        SLog.d(TAG, logString);

        String lastPath = enabled
                ? String.valueOf(PROJECTION_CAR_PLAY)
                : String.valueOf(PROJECTION_OFF);
        Uri uri = PROJECTION_STATUS_URI.buildUpon().appendPath(lastPath).build();
        mContext.getContentResolver().update(uri, new ContentValues(), null, null);
    }

    /**
     * Toggles system between Android Auto mode and Normal mode.
     * When enabled, navigation bar remains hidden, status bar has alternative size
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_ENABLE_ANDROID_AUTO_MODE}
     *
     * @param enabled indicates whether Android Auto mode enabled or disabled.
     */
    public void enableAndroidAutoMode(boolean enabled) {
        String logString = String.format(Locale.US,
                "app=%s; enableAndroidAutoMode(enabled=%b)",
                sCallingAppName, enabled);
        SLog.d(TAG, logString);

        String lastPath = enabled
                ? String.valueOf(PROJECTION_ANDROID_AUTO)
                : String.valueOf(PROJECTION_OFF);
        Uri uri = PROJECTION_STATUS_URI.buildUpon().appendPath(lastPath).build();
        mContext.getContentResolver().update(uri, new ContentValues(), null, null);
    }

    /**
     * Toggles system between CarLife mode and Normal mode.
     * When enabled, the system clock is hidden
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_ENABLE_CAR_LIFE_MODE}
     *
     * @param enabled indicates whether CarLife mode enabled or disabled.
     */
    public void enableCarLifeMode(boolean enabled) {
        String logString = String.format(Locale.US, "app=%s; enableCarLifeMode(enabled=%b)",
                sCallingAppName, enabled);
        SLog.d(TAG, logString);

        if (enabled) {
            hideStatusBarTimeView();
        } else {
            showStatusBarTimeView();
        }
    }

    /**
     * Updates value of outside temperature in shortcut or in info area depending
     * on screen size.
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_UPDATE_OUTSIDE_TEMPERATURE}
     *
     * @param value temperature value
     */
    public void updateOutsideTemperature(String value) {
        String logString = String.format(Locale.US,
                "app=%s; updateOutsideTemperature(temperature=%s)", sCallingAppName, value);
        SLog.d(TAG, logString);
        if (mService != null) {
            try {
                mService.updateOutsideTemperature(value);
                return;
            } catch (RemoteException e) {
                SLog.w(TAG, "updateOutsideTemperature failed");
            }
        } else {
            SLog.w(TAG, "updateOutsideTemperature mService=null");
        }
        notifyOnCallFailureListeners(SupportMethod.STATUS_BAR_UPDATE_OUTSIDE_TEMPERATURE);
    }

    /**
     * Shows a view with the current time
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_SHOW_STATUS_BAR_TIME_VIEW}
     */
    public void showStatusBarTimeView() {
        String logString = String.format(Locale.US,
                "app=%s; showStatusBarTimeView()",
                sCallingAppName);
        SLog.d(TAG, logString);
        boolean isSuccessful = useCustomStatusBarTimeView(null, true);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_SHOW_STATUS_BAR_TIME_VIEW);
        }
    }

    /**
     * Hides a view with the current time
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_HIDE_STATUS_BAR_TIME_VIEW}
     */
    public void hideStatusBarTimeView() {
        String logString = String.format(Locale.US,
                "app=%s; hideStatusBarTimeView()",
                sCallingAppName);
        SLog.d(TAG, logString);
        boolean isSuccessful = useCustomStatusBarTimeView(null, false);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_HIDE_STATUS_BAR_TIME_VIEW);
        }
    }

    /**
     * Uses some view to the status bar instead of current view with time.
     * If pass null value than will be placed standard view with the current time
     * {@link SupportMethod} id = {@link SupportMethod#STATUS_BAR_USE_CUSTOM_STATUS_BAR_TIME_VIEW}
     *
     * @param remoteViews {@link RemoteViews} view to show.
     *
     * @throws IllegalArgumentException if the size of the RemoteViews exceeds the limit,
     * currently 100kb
     */
    public void useCustomStatusBarTimeView(@Nullable RemoteViews remoteViews)
            throws IllegalArgumentException {
        boolean isSuccessful = useCustomStatusBarTimeView(remoteViews, remoteViews == null);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(
                    SupportMethod.STATUS_BAR_USE_CUSTOM_STATUS_BAR_TIME_VIEW);
        }
    }

    private boolean useCustomStatusBarTimeView(@Nullable RemoteViews remoteViews, boolean showTimeView) {
        if (remoteViews != null) {
            String logString = String.format(Locale.US,
                    "app=%s; useCustomStatusBarTimeView(remoteViews.hashCode()=%d), visibility=%b",
                    sCallingAppName, remoteViews.hashCode(), showTimeView);
            SLog.d(TAG, logString);
        } else {
            String logString = String.format(Locale.US,
                    "app=%s; useCustomStatusBarTimeView(remoteViews=null), visibility=%b",
                    sCallingAppName, showTimeView);
            SLog.d(TAG, logString);
        }

        if (mService != null) {
            RemoteViewsOverflowChecker.checkOverflow(remoteViews, REMOTE_VIEW_MAX_SIZE_BYTES,
                    "useCustomStatusBarTimeView");
            final Bundle viewData = prepareViewData(remoteViews);
            try {
                mService.addStatusBarTimeView(viewData, showTimeView);
                return true;
            } catch (RemoteException e) {
                SLog.w(TAG, "useCustomStatusBarTimeView failed");
            }
        } else {
            SLog.w(TAG, "useCustomStatusBarTimeView mService=null");
        }

        return false;
    }

    private static Bundle prepareViewData(RemoteViews remoteViews) {
        final Bundle viewData = new Bundle();
        viewData.putParcelable(EXTRA_REMOTE_VIEW, remoteViews);
        return viewData;
    }

    private String generateInfoViewKey(int id) {
        final String packageName =  mContext.getPackageName();
        final StringBuilder sb = new StringBuilder();
        return sb.append("|").append(packageName)
                .append("|").append(id).append("|").toString();
    }

    public void subscribeHMIVisibilityChanges(OnHMIVisibilityChangedListener l) {
        String logString = String.format(Locale.US,
                "app=%s; subscribeHMIVisibilityChanges()",
                sCallingAppName);
        SLog.d(TAG, logString);

        mOnHMIVisibilityChangedListeners.add(l);
        if (mHMIVisible != null) {
            notifyOnHMIVisibleListeners(mHMIVisible);
        }
    }

    private void registerOnHMIVisible() {
        //Multiple init call may cause memory leak since unregister is not handled in support class.
        //So registerReceiver required only once.
        if (mBroadcastReceiver == null) {
            mBroadcastReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    //notify subscribers
                    boolean visible = intent.getBooleanExtra(Constants.EXTRA_HMI_VISIBLE, true);
                    mHMIVisible = visible;
                    notifyOnHMIVisibleListeners(visible);
                }
            };
            mContext.registerReceiver(mBroadcastReceiver, new IntentFilter(Constants.ACTION_HMI_VISIBLE));
        } else {
            SLog.d(TAG, "registerOnHMIVisible : Already registered ");
        }
    }

    private void notifyOnHMIVisibleListeners(boolean visible) {
        synchronized (mOnHMIVisibilityChangedListeners) {
            for (OnHMIVisibilityChangedListener w :
                    mOnHMIVisibilityChangedListeners) {
                    w.onChanged(visible);
                }
            }
    }

    private void notifyOnCallFailureListeners(SupportMethod method) {
        synchronized (mOnCallFailureListeners) {
            mOnCallFailureListeners.forEach(
                    onCallFailureListener -> onCallFailureListener.onCallFailure(method));
        }
    }

    /**
     * Listener used to notify subscriber when {@link StatusBarSupport} object is ready or not ready
     */
    public interface OnInitializedListener {
        /**
         * Callback method used to get StatusBarSupport when it is ready to be used;
         * Will be called each time the connection to the service is acquired / lost
         *
         * @param support {@link StatusBarSupport} object or null to be returned on
         *                support object ready / connection lost
         */
        void onReady(@Nullable StatusBarSupport support);
    }

    public interface OnHMIVisibilityChangedListener {
        void onChanged(boolean visible);
    }


}
