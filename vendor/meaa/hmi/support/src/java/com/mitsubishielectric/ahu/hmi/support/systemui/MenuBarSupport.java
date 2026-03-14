/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui;

import android.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringDef;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.UserHandle;
import android.text.TextUtils;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.hmi.common.utils.RemoteViewsOverflowChecker;
import com.mitsubishielectric.ahu.hmi.support.common.OnCallFailureListener;
import com.mitsubishielectric.ahu.hmi.support.common.SLog;
import com.mitsubishielectric.ahu.hmi.support.common.SupportMethod;
import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.Constants.InternalItem;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.AUTHORITY;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.REMOTE_VIEW_MAX_SIZE_BYTES;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.SECONDARY_USER_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.SYSTEM_BARS_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.hmi.support.systemui.Constants.SYSTEM_UI_PACKAGE_NAME;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 *
 * Provides the API to update an icon for item in menu bar.
 */
public final class MenuBarSupport {

    private static final String TAG = MenuBarSupport.class.getSimpleName();

    private static final String ANTI_THEFT_STATUS_ENABLED_PATH = "anti_theft_status_enabled";
    private static final String ANTI_THEFT_STATUS_DISABLED_PATH = "anti_theft_status_disabled";

    @Retention(RetentionPolicy.SOURCE)
    @StringDef({ITEM_HOME, ITEM_COMFORT, ITEM_PHONE, ITEM_VEHICLE, ITEM_MEDIA, ITEM_APPS, ITEM_NAVI})
    public @interface Item {
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({CARET_NONE, CARET_UP, CARET_DOWN})
    public @interface Caret {
    }

    /**
     * Key for extra is used for retrieving information about clicked item in MenuBar.
     * The information has following format: position/count.
     * Note:
     * A position count starts from (1) instead of (0)
     */
    public static final String EXTRA_MENU_BAR_ITEM_POSITION = Constants.EXTRA_ITEM_POSITION;

    /**
     * The action name is used to notify about top task changes
     */
    public static final String TOP_TASK_CHANGED_ACTION = "_top_task_changed_action_";

    /**
     * The extra name is used to get top task name
     */
    public static final String EXTRA_TOP_TASK_PACKAGE = "_top_task_package_name_";

    /**
     * The action name is used to notify about chosen by user application in menubar
     */
    public static final String MENU_BAR_APPLICATION_CHANGED_BY_USER_ACTION = "_menu_bar_application_changed_by_user_action_";

    /**
     * The extra name is used to get package name of active application in menubar
     */
    public static final String EXTRA_ACTIVE_MENU_BAR_APPLICATION_PACKAGE = "_active_menu_bar_application_package_name_";

    /**
     * The action name is used to notify about HMI visibility changes
     */
    public static final String ACTION_HMI_VISIBLE = Constants.ACTION_HMI_VISIBLE;

    /**
     * The extra name is used to get visibility of HMI
     */
    public static final String EXTRA_HMI_VISIBLE = Constants.EXTRA_HMI_VISIBLE;

    /**
     * The URI used to notify AntiTheft activation
     */
    public static final Uri ANTI_THEFT_STATUS_ENABLED_URI = Uri.parse("content://" + AUTHORITY + "/" + ANTI_THEFT_STATUS_ENABLED_PATH);

    /**
     * The URI used to notify AntiTheft deactivation
     */
    public static final Uri ANTI_THEFT_STATUS_DISABLED_URI = Uri.parse("content://" + AUTHORITY + "/" + ANTI_THEFT_STATUS_DISABLED_PATH);

    public static final String ITEM_HOME = InternalItem.HOME;
    public static final String ITEM_COMFORT = InternalItem.COMFORT;
    public static final String ITEM_VEHICLE = InternalItem.VEHICLE;
    public static final String ITEM_PHONE = InternalItem.PHONE;
    public static final String ITEM_MEDIA = InternalItem.MEDIA;
    public static final String ITEM_APPS = InternalItem.APPS;
    public static final String ITEM_NAVI = InternalItem.NAVI;

    public static final int CARET_NONE = 0;
    public static final int CARET_UP = 201;
    public static final int CARET_DOWN = 202;

    private Context mContext;
    private String mCallingAppName;
    private final Set<OnInitializedListener> mOnInitializedListeners =
            Collections.synchronizedSet(new HashSet<>());
    private final Set<OnCallFailureListener> mOnCallFailureListeners =
            Collections.synchronizedSet(new HashSet<>());

    private ISystemBarsController mService;
    private ISecondaryUserServiceProvider mSecondaryUserServiceProvider;
    private ServiceConnection mConnection;
    private Handler mHandler;
    private boolean mIsServiceReady;

    private static class InstanceHolder {
        static final MenuBarSupport sInstance = new MenuBarSupport();
    }

    private MenuBarSupport() {

    }

    /**
     * Is used to get instance of MenuBarSupport
     *
     * @param context {@link android.content.Context}
     *
     * @return singleton instance of MenuBarSupport
     */
    @Deprecated
    public static MenuBarSupport getInstance(Context context) {
        if (context == null) {
            return null;
        }
        init(context);
        return InstanceHolder.sInstance;
    }

    public static void init(Context context) {
        String logString = String.format(Locale.US, "MenuBarSupport(%s)",
                context);
        SLog.d(TAG, logString);
        InstanceHolder.sInstance.mContext = context;
        InstanceHolder.sInstance.init();
        String packageName = context.getApplicationInfo().packageName;
        int lastSegmentIndexStart = packageName.lastIndexOf(".") + 1;
        InstanceHolder.sInstance.mCallingAppName = packageName.substring(lastSegmentIndexStart);
    }

    public static void init(Context context, OnCallFailureListener onCallFailureListener) {
        init(context);
        InstanceHolder.sInstance.addOnCallFailureListener(onCallFailureListener);
    }

    public static void getInstance(OnInitializedListener onReady) {
        String logString = String.format(Locale.US, "getInstance(%s)",
                onReady);
        SLog.d(TAG, logString);
        InstanceHolder.sInstance.mHandler.post(() -> {
            InstanceHolder.sInstance.mOnInitializedListeners.add(onReady);
            if (InstanceHolder.sInstance.isSupportReady()) {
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
        String logString = String.format(Locale.US, "unregisterOnInitializedListener(%s); this = %s",
                onInitializedListener, this);
        SLog.d(TAG, logString);

        mOnInitializedListeners.remove(onInitializedListener);
    }

    private boolean isSupportReady() {
        boolean result = mService != null && mIsServiceReady;

        String logString = String.format(Locale.US, "mService = %s; isSupportReady() => %b; this = %s",
                 mService, mIsServiceReady, this);
        SLog.d(TAG, logString);

        return result;
    }

    private void init() {
        SLog.initLogdog(Logger.MEAA_APP_HMI_FUNCTION_ID);
        String logString = String.format(Locale.US, "init(); this = %s",
                this);
        SLog.d(TAG, logString);
        mHandler = new Handler(Looper.getMainLooper());

        if (mConnection == null) {
            mConnection = new ServiceConnection() {
                public void onServiceConnected(ComponentName className,
                                               IBinder service) {
                    SLog.i(TAG, "onServiceConnected: " + className);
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
                    SLog.i(TAG, "onServiceDisconnected: " + className);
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
            SLog.d(TAG, "Already bind to service, connection=" + mConnection);
        }
    }

    public void addOnCallFailureListener(OnCallFailureListener onCallFailureListener) {
        mOnCallFailureListeners.add(onCallFailureListener);
    }

    public void removeOnCallFailureListener(OnCallFailureListener onCallFailureListener) {
        mOnCallFailureListeners.remove(onCallFailureListener);
    }

    private void onServiceRetrieved(IBinder service) {
        String logString = String.format(Locale.US, "onServiceRetrieved(%s); this = %s",
                service, this);
        SLog.d(TAG, logString);

        final ISystemBarsReadyListener l = new ISystemBarsReadyListener.Stub() {
            @Override
            public void onNavBarReady() {
                SLog.d(TAG, "onNavBarReady()");
                try {
                    mService.unsubscribeSystemBarsReadyListener(this);
                } catch (RemoteException e) {
                    SLog.d(TAG, "unsubscribeSystemBarsReadyListener() failed");
                }
                mHandler.post(() -> {
                    mIsServiceReady = true;
                    notifyIsInitialized(InstanceHolder.sInstance);
                });
            }
            @Override
            public void onStatusBarReady() {/*NOOP*/}
        };
        mService = ISystemBarsController.Stub.asInterface(service);
        try {
            mService.subscribeSystemBarsReadyListener(l);
        } catch (RemoteException e) {
            SLog.d(TAG, "subscribeSystemBarsReadyListener() failed");
        }
    }

    private void bind(Context context, ComponentName componentName, int flags) {
        String logString = String.format(Locale.US, "bind(%s, %s, %d); this = %s",
                context, componentName, flags, this);
        SLog.d(TAG, logString);

        Intent intent = new Intent();
        intent.setComponent(componentName);
        context.bindService(intent, mConnection, flags);
    }

    private static boolean isSystemUser() {
        boolean result = UserHandle.myUserId() == UserHandle.SYSTEM.getIdentifier();

        String logString = String.format(Locale.US, "isSystemUser() => %b",
                result);
        SLog.d(TAG, logString);

        return result;
    }

    private void retrieveSystemUserBarsService() {
        String logString = String.format(Locale.US, "retrieveSystemUserBarsService(); this = %s",
                this);
        SLog.d(TAG, logString);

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

    private void notifyIsInitialized(final MenuBarSupport menuBarSupport) {
        String logString = String.format(Locale.US, "notifyIsInitialized(); this = %s",
                this);
        SLog.d(TAG, logString);

        synchronized (mOnInitializedListeners) {
            for (OnInitializedListener w : mOnInitializedListeners) {
                w.onReady(menuBarSupport);
            }
        }
    }

    /**
     * Update an item by name of resource
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_UPDATE_ITEM_ICON}
     *
     * @param item {@link Item}
     * @param resName name of resource
     * @param packageName name of the package for the resource where it is located
     */
    public void updateItemIcon(@Item String item, @Nullable String resName, @NonNull String packageName) {
        String logString = String.format(Locale.US, "updateItemIcon(%s, %s, %s); this = %s",
                item, resName, packageName, this);
        SLog.d(TAG, logString);

        boolean isSuccessful = updateItemIconInternal(item, resName, packageName,
                null, null, null);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.MENU_BAR_UPDATE_ITEM_ICON);
        }
    }

    /**
     * Update an item by name of resource
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_UPDATE_ITEM_ICON2}
     *
     * @param item {@link Item}
     * @param resName name of resource
     * @param packageName name of the package for the resource where it is located
     * @param packageNameToLaunch custom name of the package to launch {@link Item}
     */
    public void updateItemIcon(@Item String item, @Nullable String resName, @NonNull String packageName, @Nullable String packageNameToLaunch) {
        String logString = String.format(Locale.US, "updateItemIcon(%s, %s, %s, %s); this = %s",
                item, resName, packageName, packageNameToLaunch, this);
        SLog.d(TAG, logString);

        boolean isSuccessful = updateItemIconInternal(item, resName, packageName,
                packageNameToLaunch, null, null);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.MENU_BAR_UPDATE_ITEM_ICON2);
        }
    }

    /**
     * Update an item by name of resource
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_UPDATE_ITEM_ICON3}
     *
     * @param item {@link Item}
     * @param resName name of resource
     * @param packageName name of the package for the resource where it is located
     * @param packageNameToLaunch custom name of the package to launch {@link Item}
     * @param label custom label of the {@link Item}
     */
    public void updateItemIcon(@Item String item, @Nullable String resName, @NonNull String packageName,
                               @Nullable String packageNameToLaunch, @Nullable String label) {
        String logString = String.format(Locale.US, "updateItemIcon(%s, %s, %s, %s, %s); this = %s",
                item, resName, packageName, packageNameToLaunch, label, this);
        SLog.d(TAG, logString);

        boolean isSuccessful = updateItemIconInternal(item, resName, packageName,
                packageNameToLaunch, label, null);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.MENU_BAR_UPDATE_ITEM_ICON3);
        }
    }

    /**
     * Updates a MenuBar item in accordance with the information passed as params
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_UPDATE_ITEM_ICON4}
     *
     * @param item an {@link Item} to be updated
     * @param resName the name of resource which represents item's icon
     * @param packageName name of the package for the resource where it is located
     * @param packageNameToLaunch custom name of the package to launch {@link Item}
     * @param label custom label of the {@link Item}
     * @param labelColorResName the name of color resource
     */
    public void updateItemIcon(@Item String item, @Nullable String resName,
            @NonNull String packageName, @Nullable String packageNameToLaunch,
            @Nullable String label, @Nullable String labelColorResName) {
        String logString = String.format(Locale.US, "updateItemIcon(%s, %s, %s, %s, %s, %s); this = %s",
                item, resName, packageName, packageNameToLaunch, label, labelColorResName, this);
        SLog.d(TAG, logString);
        boolean isSuccessful = updateItemIconInternal(item, resName, packageName,
                packageNameToLaunch, label, labelColorResName);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.MENU_BAR_UPDATE_ITEM_ICON4);
        }
    }

    /**
     * Updates a MenuBar item in accordance with the information passed as params
     *
     * @param item an {@link Item} to be updated
     * @param resName the name of resource which represents item's icon
     * @param packageName name of the package for the resource where it is located
     * @param packageNameToLaunch custom name of the package to launch {@link Item}
     * @param label custom label of the {@link Item}
     * @param labelColorResName the name of color resource
     *
     * @return true if method was called successfully
     */
    private boolean updateItemIconInternal(@Item String item, @Nullable String resName,
            @NonNull String packageName, @Nullable String packageNameToLaunch,
            @Nullable String label, @Nullable String labelColorResName) {
        SLog.d(TAG, "updateItemIconByRes: " + mService);
        try {
            if (mService != null) {
                mService.updateItemIconByRes(item, resName, packageName, packageNameToLaunch,
                        label, labelColorResName, mCallingAppName);
                return true;
            }
        } catch (RemoteException e) {
            SLog.w(TAG, "updateItemIcon:");
        }
        return false;
    }

    /**
     * Update an item by custom {@link android.graphics.drawable.Icon}
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_UPDATE_ITEM_ICON5}
     *
     * @param item {@link Item}
     * @param icon {@link android.graphics.drawable.Icon}
     */
    public void updateItemIcon(@Item String item, @Nullable Icon icon) {
        String logString = String.format(Locale.US, "updateItemIcon(%s, %s); this = %s",
                item, icon, this);
        SLog.d(TAG, logString);

        boolean isSuccessful = updateItemIconInternal(item, icon, null, null);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.MENU_BAR_UPDATE_ITEM_ICON5);
        }
    }


    /**
     * Update an item by custom {@link  android.widget.RemoteViews}
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_UPDATE_ITEM_VIEW}
     *
     * @param item {@link Item}
     * @param remoteViews {@link android.widget.RemoteViews}
     *
     * @throws IllegalArgumentException if the size of the RemoteViews is exceeded the limit,
     * currently 100kb
     */
    public void updateItemView(@Item String item, @Nullable RemoteViews remoteViews)
            throws IllegalArgumentException {
        String logString = String.format(Locale.US, "updateItemView(%s, %s); mService = %s; this = %s",
                item, remoteViews, mService, this);
        SLog.d(TAG, logString);

        boolean isSuccessful = false;

        try {
            if (mService != null) {
                RemoteViewsOverflowChecker.checkOverflow(remoteViews, REMOTE_VIEW_MAX_SIZE_BYTES,
                        "updateItemView");
                mService.updateItemView(item, remoteViews, mCallingAppName);
                isSuccessful = true;
            }
        } catch (RemoteException e) {
            SLog.w(TAG, "updateItemView: ");
        }

        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.MENU_BAR_UPDATE_ITEM_VIEW);
        }
    }

    /**
     * Update an item by custom {@link android.graphics.drawable.Icon}
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_UPDATE_ITEM_ICON6}
     *
     * @param item {@link Item}
     * @param icon {@link android.graphics.drawable.Icon}
     * @param packageNameToLaunch custom name of the package to launch {@link Item}
     */
    public void updateItemIcon(@Item String item, @Nullable Icon icon, @Nullable String packageNameToLaunch) {
        String logString = String.format(Locale.US, "updateItemIcon(%s, %s, %s); this = %s",
                item, icon, packageNameToLaunch, this);
        SLog.d(TAG, logString);

        boolean isSuccessful = updateItemIconInternal(item, icon, null, packageNameToLaunch);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.MENU_BAR_UPDATE_ITEM_ICON6);
        }
    }

    /**
     * Update an item by custom {@link android.graphics.drawable.Icon}
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_UPDATE_ITEM_ICON7}
     *
     * @param item {@link Item}
     * @param icon {@link android.graphics.drawable.Icon}
     * @param label custom label of the {@link Item}
     * @param packageNameToLaunch custom name of the package to launch {@link Item}
     */
    public void updateItemIcon(@Item String item, @Nullable Icon icon,
            @Nullable String label, @Nullable String packageNameToLaunch) {
        String logString = String.format(Locale.US, "updateItemIcon(%s, %s, %s, %s); mService = %s; this = %s",
                item, icon, label, packageNameToLaunch, mService, this);
        SLog.d(TAG, logString);

        boolean isSuccessful = updateItemIconInternal(item, icon, label, packageNameToLaunch);
        if (!isSuccessful) {
            notifyOnCallFailureListeners(SupportMethod.MENU_BAR_UPDATE_ITEM_ICON7);
        }
    }

    /**
     * Update an item by custom {@link android.graphics.drawable.Icon}
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_UPDATE_ITEM_ICON7}
     *
     * @param item {@link Item}
     * @param icon {@link android.graphics.drawable.Icon}
     * @param label custom label of the {@link Item}
     * @param packageNameToLaunch custom name of the package to launch {@link Item}
     *
     * @return true if method was called successfully
     */
    private boolean updateItemIconInternal(@Item String item, @Nullable Icon icon,
            @Nullable String label, @Nullable String packageNameToLaunch) {
        boolean isSuccessful = false;
        try {
            if (mService != null) {
                mService.updateItemIcon(item, icon, label, packageNameToLaunch, mCallingAppName);
                isSuccessful = true;
            }
        } catch (RemoteException e) {
            SLog.w(TAG, "updateItemIcon: ");
        }
//        updateShortcut(icon != null, label);

        return isSuccessful;
    }


    /**
     * Provides information with item position in menu bar.
     * Format  position/count.
     * A position count starts from (1) instead of (0)
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_GET_ITEM_POSITION}
     *
     * @param item {@link Item}
     *
     * @return string value with position/count(may be null).
     */
    public final @Nullable String getItemPosition(@Item String item) {
        String result = null;
        SLog.i(TAG, "getItemPosition: " + item + ", service=" + mService);
        try {
            if (mService != null) {
                result = mService.getItemPosition(item);
            }
        } catch (RemoteException e) {
            SLog.w(TAG, "getItemPosition RemoteException = " + e);
        }
        if (result == null) {
            notifyOnCallFailureListeners(SupportMethod.MENU_BAR_GET_ITEM_POSITION);
        }
        SLog.i(TAG, "getItemPosition:result=" + result);
        return result;
    }

    /**
     * Sets caret state for item in menu bar.
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_SET_CARET_STATE}
     *
     * @param item {@link Item}
     * @param state {@link Caret}
     */
    public final void setCaretState(@Item String item, @Caret int state) {
        String logString = String.format(Locale.US, "setCaretState(%s, %d); mService = %s; this = %s",
                item, state, mService, this);
        SLog.d(TAG, logString);

        try {
            if (mService != null) {
                mService.setCaretState(item, state);
                return;
            }
        } catch (RemoteException e) {
            SLog.w(TAG, "setCaretState RemoteException = " + e);
        }

        notifyOnCallFailureListeners(SupportMethod.MENU_BAR_SET_CARET_STATE);
    }


    private void updateShortcut(boolean enable, String label) {
        String logString = String.format(Locale.US, "updateShortcut(%b, %s); mService = %s; this = %s",
                enable, label, mService, this);
        SLog.d(TAG, logString);

        Intent intent = new Intent(HomeSupport.INTENT_ACTION_TOGGLE_SHORTCUT_AVAILABILITY);
        intent.putExtra(HomeSupport.INTENT_EXTRA_SHORTCUT_TYPE_PROJECTION, true);
        intent.putExtra(HomeSupport.INTENT_EXTRA_SHORTCUT_ENABLED, enable);
        if (!TextUtils.isEmpty(label) && enable) {
            //Required to perform launcher shortcuts matching by a shortcut name
            if ("CarPlay".equals(label)) {
                label = "Apple CarPlay";
            }
            intent.putExtra(HomeSupport.INTENT_EXTRA_SHORTCUT_NAME, label);
        }
        mContext.sendBroadcast(intent);
    }

    /**
     * Disables menu bar items
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_DISABLE_MENU_BAR_ITEMS}
     */
    public void disableMenuBarItems() {
        String logString = String.format(Locale.US, "disableMenuBarItems(); mService = %s; this = %s",
                mService, this);
        SLog.d(TAG, logString);

        mContext.getContentResolver().update(ANTI_THEFT_STATUS_DISABLED_URI, new ContentValues(), null, null);
    }

    /**
     * Disables menu bar items, except items listed in the exclusion
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_DISABLE_MENU_BAR_ITEMS_WITH_EXCEPTION_OF}
     *
     * @param itemsToBeExcluded list of {@link Item}s which should not be disabled
     * @deprecated use {@link #disableMenuBarItems()} instead.
     * Settings and Comfort items will be excluded by default
     */
    @Deprecated
    public void disableMenuBarItemsWithExceptionOf(@Item String ... itemsToBeExcluded) {//NOSONAR
        disableMenuBarItems();
    }

    /**
     * Enables menu bar items
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_ENABLE_MENU_BAR_ITEMS}
     */
    public void enableMenuBarItems() {
        String logString = String.format(Locale.US, "enableMenuBarItems(); mService = %s; this = %s",
                mService, this);
        SLog.d(TAG, logString);

        mContext.getContentResolver().update(ANTI_THEFT_STATUS_ENABLED_URI, new ContentValues(), null, null);
    }

    /**
     * Disable menu bar item's titles
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_DISABLE_MENU_BAR_ITEMS_TITLES}
     */
    public void disableMenuBarItemsTitles() {
        String logString = String.format(Locale.US, "disableMenuBarItemsTitles(); mService = %s; this = %s",
                mService, this);
        SLog.d(TAG, logString);

        Intent i = new Intent();
        i.setAction(Constants.ACTION_DISABLE_MENU_BAR_ITEM_TITLE);
        mContext.sendBroadcast(i);
    }

    /**
     * Enables menu bar item's titles
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_ENABLE_MENU_BAR_ITEMS_TITLES}
     */
    public void enableMenuBarItemsTitles() {
        String logString = String.format(Locale.US, "enableMenuBarItemsTitles(); mService = %s; this = %s",
                mService, this);
        SLog.d(TAG, logString);

        Intent i = new Intent();
        i.setAction(Constants.ACTION_ENABLE_MENU_BAR_ITEM_TITLE);
        mContext.sendBroadcast(i);
    }

    /**
     * Set navigation bar item highlighting by package name.
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_HIGHLIGHT_MENU_BAR_ITEM}
     *
     * @param itemPackageName - package name
     * @return true - if the item ith package name are present in the navigation bar otherwise false
     */
    public boolean highlightMenuBarItem(String itemPackageName) {
        String logString = String.format(Locale.US, "highlightMenuBarItem(%s); mService = %s; this = %s",
                itemPackageName, mService, this);
        SLog.d(TAG, logString);

        try {
            if (mService != null) {
                boolean result = mService.highlightMenuBarItem(itemPackageName);
                SLog.i(TAG, "highlightMenuBarItem: " + itemPackageName + " result: " + result);
                return result;
            }
        } catch (RemoteException e) {
            SLog.d(TAG, "highlightMenuBarItem RemoteException: " + e.getMessage());
        }

        notifyOnCallFailureListeners(SupportMethod.MENU_BAR_HIGHLIGHT_MENU_BAR_ITEM);
        return false;
    }

    /**
     * Remove navigation bar item highlighting by package name.
     * {@link SupportMethod} id = {@link SupportMethod#MENU_BAR_REMOVE_MENU_BAR_ITEM_HIGHLIGHTING}
     *
     * @param itemPackageName - package name
     * @return true - if the item with package name was highlighted otherwise false
     */
    public boolean removeMenuBarItemHighlighting(String itemPackageName) {
        String logString = String.format(Locale.US, "removeMenuBarItemHighlighting(%s); mService = %s; this = %s",
                itemPackageName, mService, this);
        SLog.d(TAG, logString);

        try {
            if (mService != null) {
                boolean result = mService.removeMenuBarItemHighlighting(itemPackageName);
                SLog.i(TAG, "removeMenuBarItemHighlighting: " + itemPackageName + " result: " + result);
                return result;
            }
        } catch (RemoteException e) {
            SLog.d(TAG, "removeMenuBarItemHighlighting RemoteException: " + e.getMessage());
        }

        notifyOnCallFailureListeners(SupportMethod.MENU_BAR_REMOVE_MENU_BAR_ITEM_HIGHLIGHTING);
        return false;
    }

    private void notifyOnCallFailureListeners(SupportMethod method) {
        synchronized (mOnCallFailureListeners) {
            mOnCallFailureListeners.forEach(
                    onCallFailureListener -> onCallFailureListener.onCallFailure(method));
        }
    }

    public interface OnInitializedListener {
        void onReady(MenuBarSupport support);
    }
}
