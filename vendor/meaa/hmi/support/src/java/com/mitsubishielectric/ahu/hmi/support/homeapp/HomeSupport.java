/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.homeapp;

import static com.mitsubishielectric.ahu.hmi.support.homeapp.Constants.LAUNCHER_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.hmi.support.homeapp.Constants.LAUNCHER_SERVICE_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.hmi.support.homeapp.Constants.SECONDARY_USER_SERVICE_CLASS_NAME;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.database.ContentObserver;
import android.database.Cursor;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.UserHandle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.hmi.support.common.OnCallFailureListener;
import com.mitsubishielectric.ahu.hmi.support.common.SLog;
import com.mitsubishielectric.ahu.hmi.support.common.SupportMethod;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISecondaryUserServiceProvider;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISystemUserServiceCallback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;


/**
 * Created by Artur Menchenko (artur.menchenko@globallogic.com)
 * <p>
 * Provides the API to register shortcut in HomeApp.
 */

public final class HomeSupport {
    private static final String TAG = HomeSupport.class.getSimpleName();

    public static final Uri URI_QUERY_VISIBLE_WIDGETS = Constants.URI_QUERY_VISIBLE_WIDGETS;
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public static final String INTENT_ACTION_TOGGLE_SHORTCUT_AVAILABILITY =
            "com.mitsubishielectric.ahu.hmi.INTENT_ACTION_TOGGLE_SHORTCUT_AVAILABILITY";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public static final String INTENT_ACTION_UPDATE_SHORTCUT =
            "com.mitsubishielectric.ahu.hmi.INTENT_ACTION_UPDATE_SHORTCUT";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public static final String INTENT_ACTION_REMOVE_SHORTCUT =
            "com.mitsubishielectric.ahu.hmi.INTENT_ACTION_REMOVE_SHORTCUT";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public static final String INTENT_ACTION_REMOVE_SHORTCUTS_BULK =
            "com.mitsubishielectric.ahu.hmi.INTENT_ACTION_REMOVE_SHORTCUTS_BULK";
    /**
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public static final String INTENT_ACTION_ON_REMOVED_SHORTCUT =
            "com.mitsubishielectric.ahu.hmi.INTENT_ACTION_ON_REMOVED_SHORTCUT";
    public static final String INTENT_EXTRA_SHORTCUT_TYPE_PROJECTION = Constants.INTENT_EXTRA_SHORTCUT_TYPE_PROJECTION;
    public static final String INTENT_EXTRA_SHORTCUT_ENABLED = Constants.INTENT_EXTRA_SHORTCUT_ENABLED;
    public static final String INTENT_EXTRA_SHORTCUT_NAME = Constants.INTENT_EXTRA_SHORTCUT_NAME;
    public static final String INTENT_EXTRA_SHORTCUT_ACTION = Constants.INTENT_EXTRA_SHORTCUT_ACTION;
    public static final String INTENT_EXTRA_SHORTCUT_ICON = Constants.INTENT_EXTRA_SHORTCUT_ICON;
    public static final String INTENT_EXTRA_SHORTCUT_STRING_ID = Constants.INTENT_EXTRA_SHORTCUT_STRING_ID;
    public static final String INTENT_EXTRA_SHORTCUT_STRING_IDS = Constants.INTENT_EXTRA_SHORTCUT_STRING_IDS;
    public static final String INTENT_EXTRA_SHORTCUT_DATA = Constants.INTENT_EXTRA_SHORTCUT_DATA;

    private String mCallingAppName;
    private ILauncherServiceSupportInterface mService;
    private ISecondaryUserServiceProvider mSecondaryUserServiceProvider;
    private ISystemUserServiceCallback mSystemUserServiceCallback;
    private ServiceConnection mConnection;
    private Handler mHandler;
    @Deprecated
    private final Set<OnShortcutRemovedListenter> mShortcutRemovedListeners =
            Collections.synchronizedSet(new HashSet<>());
    private final Set<OnVisibleWidgetsChangedListener> mOnVisibleWidgetsChangedListeners =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private final Set<OnInitializedListener> mOnInitializedListeners =
            Collections.synchronizedSet(new HashSet<>());
    private final Set<OnCallFailureListener> mOnCallFailureListeners =
            Collections.synchronizedSet(new HashSet<>());

    private Context mContext;
    private ContentObserver mOnVisibleWidgetsChangedContentObserver;

    private static class InstanceHolder {
        static final HomeSupport sInstance = new HomeSupport();
    }
    @Deprecated
    private boolean mIsOnShortcutRemovedListenerRegistered = false;
    @Deprecated
    private BroadcastReceiver mOnShortcutRemovedBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getExtras() != null) {
                String shortcutId = intent.getExtras()
                        .getString(INTENT_EXTRA_SHORTCUT_STRING_ID);

                synchronized (mShortcutRemovedListeners) {//NOSONAR
                    for (OnShortcutRemovedListenter reference :
                            mShortcutRemovedListeners) {//NOSONAR
                        reference.onRemoved(shortcutId);
                    }
                }
            }
        }
    };

    private HomeSupport() {

    }

    /**
     * Is used to get instance of HomeSupport
     *
     * @param context {@link android.content.Context}
     * @return singleton instance of HomeSupport
     */
    @Deprecated
    public static HomeSupport getInstance(@NonNull Context context) {
        init(context);
        return InstanceHolder.sInstance;
    }

    public static void init(Context context) {
        InstanceHolder.sInstance.mContext = context.getApplicationContext();
        InstanceHolder.sInstance.init();
        InstanceHolder.sInstance.registerOnVisibleWidgetsChanged();
        String packageName = context.getApplicationInfo().packageName;
        int lastSegmentIndexStart = packageName.lastIndexOf(".") + 1;
        InstanceHolder.sInstance.mCallingAppName = packageName.substring(lastSegmentIndexStart);
        SLog.initLogdog(Logger.MEAA_APP_HMI_FUNCTION_ID);
        SLog.d(TAG, InstanceHolder.sInstance.mCallingAppName + " init");
        SLog.d(TAG, "New instance created " + InstanceHolder.sInstance.mCallingAppName);
    }

    public static void init(Context context, OnCallFailureListener onCallFailureListener) {
        init(context);
        InstanceHolder.sInstance.addOnCallFailureListener(onCallFailureListener);
    }

    private void init() {
        mHandler = new Handler(Looper.getMainLooper());
        mConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName className, IBinder service) {
                SLog.i(TAG, "onServiceConnected: " + className);
                if (className.getClassName().equals(LAUNCHER_SERVICE_CLASS_NAME)) {
                    serviceReady(service);
                } else if (className.getClassName().equals(SECONDARY_USER_SERVICE_CLASS_NAME)) {
                    mSecondaryUserServiceProvider =
                            ISecondaryUserServiceProvider.Stub.asInterface(service);
                    retrieveSystemUserBarsService();
                } else {
                    //no-op, required by SonarCuber
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName className) {
                SLog.i(TAG, "onServiceDisconnected: " + className);
                mService = null;
                notifyInitializedListeners(null);
            }
        };
        final String serviceName;
        final int flags = Context.BIND_AUTO_CREATE;
        Intent intent = new Intent();
        if (UserHandle.myUserId() == UserHandle.SYSTEM.getIdentifier()) {
            serviceName = LAUNCHER_SERVICE_CLASS_NAME;
            intent.setClassName(LAUNCHER_SERVICE_PACKAGE_NAME, serviceName);
        } else {
            serviceName = SECONDARY_USER_SERVICE_CLASS_NAME;
            intent.setComponent(new ComponentName(LAUNCHER_SERVICE_PACKAGE_NAME, serviceName));
        }
        mContext.bindService(intent, mConnection, flags);
    }

    public void addOnCallFailureListener(OnCallFailureListener onCallFailureListener) {
        mOnCallFailureListeners.add(onCallFailureListener);
    }

    public void removeOnCallFailureListener(OnCallFailureListener onCallFailureListener) {
        mOnCallFailureListeners.remove(onCallFailureListener);
    }

    private void retrieveSystemUserBarsService() {
        mSystemUserServiceCallback = new ISystemUserServiceCallback.Stub() {
            @Override
            public void onServiceUp(IBinder service, ComponentName serviceName) {
                SLog.d(TAG, "Get Service " + serviceName + " for user " + UserHandle.myUserId());
                serviceReady(service);
            }

            @Override
            public void onServiceDown(ComponentName serviceName) {
                mConnection.onServiceDisconnected(serviceName);
            }
        };
        try {
            mSecondaryUserServiceProvider.bindSystemUserService(mSystemUserServiceCallback,
                    new ComponentName(LAUNCHER_SERVICE_PACKAGE_NAME, LAUNCHER_SERVICE_CLASS_NAME));
        } catch (RemoteException e) {
            SLog.w(TAG, "Can't get service:" + LAUNCHER_SERVICE_CLASS_NAME);
        }
    }

    /**
     * Call this when you need to destroy HomeSupport instance.
     * {@link #init(Context)} must be called to initialize a new instance.
     */
    public static void destroy() {
        SLog.d(TAG, "destroy() " + InstanceHolder.sInstance.mCallingAppName);
        InstanceHolder.sInstance.mHandler.post(() -> {
            InstanceHolder.sInstance.tearDownInternal();
            InstanceHolder.sInstance.notifyInitializedListeners(null);
            InstanceHolder.sInstance.mOnInitializedListeners.clear();
            if (InstanceHolder.sInstance.mConnection != null) {
                if (InstanceHolder.sInstance.mSecondaryUserServiceProvider != null) {
                    try {
                        InstanceHolder.sInstance.mSecondaryUserServiceProvider
                                .unbindSystemUserService(InstanceHolder.sInstance.mSystemUserServiceCallback);
                    } catch (RemoteException ignored) {
                    }
                }
                InstanceHolder.sInstance.mContext.unbindService(InstanceHolder.sInstance.mConnection);
                InstanceHolder.sInstance.mService = null;
                InstanceHolder.sInstance.mSecondaryUserServiceProvider = null;
            }
        });

    }

    private void serviceReady(IBinder service) {
        mService = ILauncherServiceSupportInterface.Stub.asInterface(service);
        InstanceHolder.sInstance.mHandler.post(() -> notifyInitializedListeners(InstanceHolder.sInstance));
    }

    private void notifyInitializedListeners(final HomeSupport homeSupport) {
        synchronized (mOnInitializedListeners) {
            InstanceHolder.sInstance.mOnInitializedListeners.forEach(
                    onInitializedListener -> onInitializedListener.onReady(homeSupport));
        }
    }

    private void tearDownInternal() {
        SLog.d(TAG, "tearDownInternal() " + mCallingAppName);
        unregisterOnVisibleWidgetsChanged();
    }

    public static void getInstance(OnInitializedListener onReady) {
        InstanceHolder.sInstance.mOnInitializedListeners.add(onReady);
        if (InstanceHolder.sInstance.mService != null) {
            InstanceHolder.sInstance.mHandler.post(() -> onReady.onReady(InstanceHolder.sInstance));
        }
    }

    /**
     * Removes OnInitializedListener from the Set of listeners
     *
     * @param onInitializedListener
     */
    public void unregisterOnInitializedListener(OnInitializedListener onInitializedListener) {
        mOnInitializedListeners.remove(onInitializedListener);
    }

    /**
     * Indicates whether application with matched package name
     * should be skipped by LastMode on next top package name change
     * {@link SupportMethod} id = {@link SupportMethod#HOME_SET_LAST_MODE_SKIPPED_PACKAGE}
     *
     * @param packageName - application package
     */
    public void setLastModeSkippedPackage(String packageName) {
        SLog.d(TAG, "setLastModeSkippedPackage: " + packageName);
        try {
            if (mService != null) {
                mService.setLastModeSkippedPackage(packageName);
                return;
            }
        } catch (Exception e) {
            SLog.d(TAG, e.getLocalizedMessage());
        }

        notifyOnCallFailureListeners(SupportMethod.HOME_SET_LAST_MODE_SKIPPED_PACKAGE);
    }

    /**
     * Create return intent for shortcut request invoked using startActivityForResult()
     *
     * @param shortcutName name of shortcut to be displayed
     * @param action       intent action which is fired upon shortcut onClick
     * @param icon         {@link android.graphics.drawable.Icon} shortcut image to be displayed
     * @param data         String which is provided with intent upon shortcut onClick
     * @return {@link android.content.Intent}
     * @deprecated due a new shortcut mechanism..
     */
    @Deprecated
    @NonNull
    public Intent buildShortcutIntent(@NonNull String shortcutName, @NonNull String action,
                                      @NonNull Icon icon, @Nullable String data) {
        return buildShortcutIntent(shortcutName, action, icon, data, true);
    }

    /**
     * Create return intent for shortcut request invoked using startActivityForResult()
     *
     * @param shortcutName name of shortcut to be displayed
     * @param action       intent action which is fired upon shortcut onClick
     * @param icon         {@link android.graphics.drawable.Icon} shortcut image to be displayed
     * @param data         String which is provided with intent upon shortcut onClick
     * @param enabled      boolean state (enabled/disabled)
     * @return {@link android.content.Intent}
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    @NonNull
    public Intent buildShortcutIntent(@NonNull String shortcutName, @NonNull String action,
                                      @NonNull Icon icon, @Nullable String data,
                                      boolean enabled) {
        Intent returnIntent = new Intent();
        returnIntent.putExtra(INTENT_EXTRA_SHORTCUT_NAME, shortcutName);
        returnIntent.putExtra(INTENT_EXTRA_SHORTCUT_ICON, icon);
        returnIntent.putExtra(INTENT_EXTRA_SHORTCUT_DATA, data);
        returnIntent.putExtra(INTENT_EXTRA_SHORTCUT_ACTION, action);
        returnIntent.putExtra(INTENT_EXTRA_SHORTCUT_ENABLED, enabled);
        return returnIntent;
    }

    /**
     * Retrieve data extra from intent
     * {@link SupportMethod} id = {@link SupportMethod#HOME_GET_SHORTCUT_DATA}
     *
     * @param intent {@link android.content.Intent}
     * @return enclosed data string.
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    @Nullable
    public String getShortcutData(Intent intent) {
        String result = null;

        if (intent != null && intent.getExtras() != null) {
            result = intent.getExtras().getString(INTENT_EXTRA_SHORTCUT_DATA);
        }
        return result;
    }

    /**
     * Retrieve shortcut unique string ID extra from intent
     * {@link SupportMethod} id = {@link SupportMethod#HOME_GET_SHORTCUT_STRING_ID}
     *
     * @param intent {@link android.content.Intent}
     * @return unique shortcut string ID.
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Nullable
    @Deprecated
    public String getShortcutStringId(Intent intent) {
        String result = null;

        if (intent != null && intent.getExtras() != null) {
            result = intent.getExtras().getString(INTENT_EXTRA_SHORTCUT_STRING_ID);
        }
        return result;
    }

    /**
     * Remove shortcuts from Launcher
     * {@link SupportMethod} id = {@link SupportMethod#HOME_REMOVE_SHORTCUT_BULK}
     *
     * @param shortcutIds - ArrayList of unique string IDs for shortcuts
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public void removeShortcutsBulk(ArrayList<String> shortcutIds) {
        Intent intent = new Intent(INTENT_ACTION_REMOVE_SHORTCUTS_BULK);
        intent.putStringArrayListExtra(INTENT_EXTRA_SHORTCUT_STRING_IDS, shortcutIds);
        mContext.sendBroadcast(intent);
    }

    /**
     * Remove shortcut from Launcher
     * {@link SupportMethod} id = {@link SupportMethod#HOME_REMOVE_SHORTCUT}
     *
     * @param shortcutId - unique string Id for shortcut
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public void removeShortcut(String shortcutId) {
        Intent intent = new Intent(INTENT_ACTION_REMOVE_SHORTCUT);
        intent.putExtra(INTENT_EXTRA_SHORTCUT_STRING_ID, shortcutId);
        mContext.sendBroadcast(intent);
    }

    /**
     * Update existing shortcut
     * {@link SupportMethod} id = {@link SupportMethod#HOME_UPDATE_SHORTCUT}
     *
     * @param shortcutId   - unique string Id for shortcut
     * @param shortcutName name of shortcut to be displayed
     * @param action       intent action which is fired upon shortcut onClick
     * @param icon         {@link android.graphics.drawable.Icon} shortcut image to be displayed
     * @param data         String which is provided with intent upon shortcut onClick
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public void updateShortcut(@NonNull String shortcutId, @Nullable String shortcutName,
                               @Nullable String action, @Nullable String data,
                               @Nullable Icon icon) {

        Intent intent = new Intent(INTENT_ACTION_UPDATE_SHORTCUT);
        intent.putExtra(INTENT_EXTRA_SHORTCUT_STRING_ID, shortcutId);
        intent.putExtra(INTENT_EXTRA_SHORTCUT_NAME, shortcutName);
        intent.putExtra(INTENT_EXTRA_SHORTCUT_ACTION, action);
        intent.putExtra(INTENT_EXTRA_SHORTCUT_DATA, data);
        intent.putExtra(INTENT_EXTRA_SHORTCUT_ICON, icon);
        mContext.sendBroadcast(intent);
    }

    /**
     * Enable\disable shortcut in Launcher
     * {@link SupportMethod} id = {@link SupportMethod#HOME_TOGGLE_SHORTCUT_AVAILABILITY}
     *
     * @param shortcutId - unique string Id for shortcut
     * @param enabled    - boolean state (enabled/disabled)
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public void toggleShortcutAvailability(String shortcutId, boolean enabled) {
        Intent intent = new Intent(INTENT_ACTION_TOGGLE_SHORTCUT_AVAILABILITY);
        intent.putExtra(INTENT_EXTRA_SHORTCUT_STRING_ID, shortcutId);
        intent.putExtra(INTENT_EXTRA_SHORTCUT_ENABLED, enabled);
        mContext.sendBroadcast(intent);
    }

    /**
     * {@link SupportMethod} id = {@link SupportMethod#HOME_SUBSCRIBE_ON_SHORTCUT_REMOVED}
     *
     * @deprecated Is not used due a new shortcut mechanism.
     */
    @Deprecated
    public void subscribeOnShortcutRemoved(OnShortcutRemovedListenter l) {
        if (!mIsOnShortcutRemovedListenerRegistered) {
            mContext.registerReceiver(mOnShortcutRemovedBroadcastReceiver,
                    new IntentFilter(INTENT_ACTION_ON_REMOVED_SHORTCUT));
            mIsOnShortcutRemovedListenerRegistered = true;
        }
        mShortcutRemovedListeners.add(l);
    }

    /**
     * Register a callback to be invoked when a set of visible widgets is changed.
     * {@link SupportMethod} id = {@link SupportMethod#HOME_SUBSCRIBE_ON_VISIBLE_WIDGETS_CHANGED}
     *
     * @param l The callback that will be invoked.
     */
    public void subscribeOnVisibleWidgetsChanged(OnVisibleWidgetsChangedListener l) {
        mOnVisibleWidgetsChangedListeners.add(l);
        queryVisibleWidgetsAndNotifyListeners();
    }

    /**
     * Unregister a callback for visible widget changes.
     * {@link SupportMethod} id = {@link SupportMethod#HOME_UNSUBSCRIBE_ON_VISIBLE_WIDGETS_CHANGED}
     *
     * @param l The callback that will be unregistered.
     */
    public void unsubscribeOnVisibleWidgetsChanged(OnVisibleWidgetsChangedListener l) {
        mOnVisibleWidgetsChangedListeners.remove(l);
    }

    private void registerOnVisibleWidgetsChanged() {
        SLog.d(TAG, "mOnVisibleWidgetsChangedContentObserver=" + mOnVisibleWidgetsChangedContentObserver);
        if (mOnVisibleWidgetsChangedContentObserver == null) {
            mOnVisibleWidgetsChangedContentObserver =
                    new ContentObserver(new Handler(Looper.getMainLooper())) {
                        @Override
                        public void onChange(boolean selfChange) {
                            super.onChange(selfChange);
                            queryVisibleWidgetsAndNotifyListeners();
                        }
                    };
            mContext.getContentResolver().registerContentObserver(URI_QUERY_VISIBLE_WIDGETS,
                    true, mOnVisibleWidgetsChangedContentObserver);
        }
    }

    private void unregisterOnVisibleWidgetsChanged() {
        SLog.d(TAG, "unregisterOnVisibleWidgetsChanged() = " + mOnVisibleWidgetsChangedContentObserver);
        if (mOnVisibleWidgetsChangedContentObserver != null) {
            mContext.getContentResolver()
                    .unregisterContentObserver(mOnVisibleWidgetsChangedContentObserver);
            mOnVisibleWidgetsChangedContentObserver = null;
        }
    }

    private void queryVisibleWidgetsAndNotifyListeners() {
        try (Cursor c = mContext.getContentResolver()
                .query(URI_QUERY_VISIBLE_WIDGETS, null, null, null)) {
            if (c != null) {
                List<String> results = new ArrayList<>();
                if (c.moveToFirst()) {
                    results.add(c.getString(0));
                    while (c.moveToNext()) {
                        results.add(c.getString(0));
                    }
                }
                //notify subscribers
                synchronized (mOnVisibleWidgetsChangedListeners) {
                    for (OnVisibleWidgetsChangedListener l : mOnVisibleWidgetsChangedListeners) {
                        if (l != null) {
                            l.onChanged(results);
                        }
                    }
                }
            }
        }
    }

    private void notifyOnCallFailureListeners(SupportMethod method) {
        synchronized (mOnCallFailureListeners) {
            mOnCallFailureListeners.forEach(
                    onCallFailureListener -> onCallFailureListener.onCallFailure(method));
        }
    }

    public interface OnShortcutRemovedListenter {
        void onRemoved(String shortcutId);
    }

    public interface OnVisibleWidgetsChangedListener {
        void onChanged(List<String> visibleWidgets);
    }

    public interface OnInitializedListener {
        void onReady(HomeSupport homeSupport);
    }
}
