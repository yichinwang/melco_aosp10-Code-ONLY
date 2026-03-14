/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui.privacy;

import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.os.UserHandle;

import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.hmi.support.common.SLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISystemBarsController;
import com.mitsubishielectric.ahu.hmi.support.systemui.IPrivacyCallback;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISecondaryUserServiceProvider;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISystemUserServiceCallback;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public final class PrivacyManager {

    private static final String TAG = PrivacyManager.class.getSimpleName();

    private static final String SYSTEM_UI_PACKAGE_NAME = "com.android.systemui";
    private static final String SYSTEM_BARS_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.support.SystemBarsService";
    private static final String SECONDARY_USER_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.support.SecondaryUserServiceProvider";

    private final Set<PrivacyListener> mListeners = Collections.synchronizedSet(new HashSet<>());
    private ISecondaryUserServiceProvider mSecondaryUserServiceProvider;
    private ISystemBarsController mService;
    private IPrivacyCallback mCallback;

    private Context mContext;
    private final Set<OnInitializedListener> mOnInitializedListeners =
            Collections.synchronizedSet(new HashSet<>());
    private ServiceConnection mConnection;

    private static class InstanceHolder {
        static final PrivacyManager sInstance = new PrivacyManager();
    }

    private PrivacyManager() {
    }

    public static void getInstance(OnInitializedListener onReady) {
        String logString = String.format(Locale.US, "getInstance(%s)",
                onReady);
        SLog.d(TAG, logString);

        InstanceHolder.sInstance.mOnInitializedListeners.add(onReady);
        if (InstanceHolder.sInstance.isServiceReady()) {
            onReady.onReady(InstanceHolder.sInstance);
        }
    }

    public static void init(Context context) {
        InstanceHolder.sInstance.mContext = context;
        InstanceHolder.sInstance.init();
    }

    private void retrieveSystemUserBarsService() {
        String logString = String.format(Locale.US, "retrieveSystemUserBarsService(); this = %s",
                this);
        SLog.d(TAG, logString);

        final ISystemUserServiceCallback serviceCallBack = new ISystemUserServiceCallback.Stub() {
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
            mSecondaryUserServiceProvider.bindSystemUserService(serviceCallBack,
                    new ComponentName(SYSTEM_UI_PACKAGE_NAME, SYSTEM_BARS_SERVICE_CLASS_NAME));
        } catch (RemoteException e) {
            SLog.w(TAG, "Can't get service:");
        }
    }

    private void init() {
        SLog.initLogdog(Logger.MEAA_APP_HMI_FUNCTION_ID);
        String logString = String.format(Locale.US, "init(); this = %s",
                this);
        SLog.d(TAG, logString);

        mConnection = new ServiceConnection() {
            public void onServiceConnected(ComponentName className,
                                           IBinder service) {
                SLog.i(TAG, "onServiceConnected: " + className);
                if (className.getClassName().equals(SYSTEM_BARS_SERVICE_CLASS_NAME)) {
                    serviceReady(service);
                } else if (className.getClassName().equals(SECONDARY_USER_SERVICE_CLASS_NAME)) {
                    mSecondaryUserServiceProvider = ISecondaryUserServiceProvider.Stub.asInterface(service);
                    retrieveSystemUserBarsService();
                } else {
                    //no-op
                }
            }

            public void onServiceDisconnected(ComponentName className) {
                SLog.i(TAG, "onServiceDisconnected: " + className);
                mService = null;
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
    }

    private boolean isServiceReady() {
        boolean result = mService != null;
        String logString = String.format(Locale.US, "isSupportReady() => %b; this = %s",
                result, this);
        SLog.d(TAG, logString);

        return result;
    }

    private void bind(Context context, ComponentName componentName, int flags) {
        String logString = String.format(Locale.US, "bind(%s, %s, %d); this = %s",
                context, componentName, flags, this);
        SLog.d(TAG, logString);

        Intent intent = new Intent();
        intent.setComponent(componentName);
        context.bindService(intent, mConnection, flags);
    }

    private void serviceReady(IBinder service) {
        String logString = String.format(Locale.US, "serviceReady(%s); this = %s",
                service, this);
        SLog.d(TAG, logString);

        mService = ISystemBarsController.Stub.asInterface(service);
        mCallback = new IPrivacyCallback.Stub() {
            @Override
            public void onStateChanged(int displayStatus, int extInfo) {
                SLog.i(TAG, "onStateChanged displayStatus=" + displayStatus +
                        ",extInfo=" + extInfo +
                        ",this=" + PrivacyManager.this);
                notifyAboutChanges(displayStatus, extInfo);
            }
        };
        try {
            mService.registerPrivacyCallback(mCallback);
        } catch (RemoteException e) {
            SLog.w(TAG, "registerPrivacyCallback failed");
        }
        notifyIsInitialized();
    }

    private void notifyIsInitialized() {
        String logString = String.format(Locale.US, "notifyIsInitialized(); this = %s",
                this);
        SLog.d(TAG, logString);

        synchronized (mOnInitializedListeners) {
            logString = String.format(Locale.US, "mOnInitializedListeners size = %d; this = %s",
                    mOnInitializedListeners.size(), this);
            SLog.d(TAG, logString);

            Iterator<OnInitializedListener> i = mOnInitializedListeners.iterator(); // Must be in the synchronized block
            while (i.hasNext()) {
                OnInitializedListener l = i.next();
                logString = String.format(Locale.US, "notify listener = %s",
                        l);
                SLog.d(TAG, logString);
                l.onReady(InstanceHolder.sInstance);
            }
            mOnInitializedListeners.clear();
        }
    }

    private static boolean isSystemUser() {
        boolean result = UserHandle.myUserId() == UserHandle.SYSTEM.getIdentifier();

        String logString = String.format(Locale.US, "isSystemUser() => %b",
                result);
        SLog.d(TAG, logString);

        return result;
    }

    /**
     * Request to show the popup
     * Without specified type will be used initial
     * {@link com.mitsubishielectric.ahu.hmi.support.systemui.privacy.EPrivacyPopupType#SOS_FOR_332}
     * @param mode boolean value. true - ON, false - OFF
     * @deprecated use {@link #showPopupWithType(EPrivacyPopupType, boolean)} instead.
     */
    @Deprecated
    public final void showPopup(boolean mode) {
        SLog.i(TAG, "showPopup() WITHOUT specified type. Set default type = SOS_FOR_332, mode = " + mode
                + ", mService = " + mService
                + ", this = " + this);
        try {
            mService.showPrivacyPopupWithType(EPrivacyPopupType.SOS_FOR_332_VALUE, mode);
        } catch (RemoteException e) {
            SLog.w(TAG, "showPopup failed");
        }
    }

    /**
     * Request to show the popup
     *
     * @param type EPrivacyPopupType value. Matches with FSS type value as follows:
     *                              NOT_DISPLAY = 0
     *                              SOS_FOR_332 = 1
     *                              SOS = 2
     *                              SOS_WITH_HELP = 3
     * @param mode boolean value. true - ON, false - OFF
     */
    public final void showPopupWithType(EPrivacyPopupType type, boolean mode) {
        SLog.i(TAG, "showPopup: type = " + type.name() + ", mode = " + mode
                + ", mService = " + mService
                + ", this = " + this);
        try {
            mService.showPrivacyPopupWithType(type.value(), mode);
        } catch (RemoteException e) {
            SLog.w(TAG, "showPopup failed");
        }
    }

    /**
     * Request to cancel the popup.
     * The popup will be hidden if its is shown
     */
    public final void cancelPopup() {
        SLog.i(TAG, "cancelPopup" + ",mService= " + mService);
        try {
            mService.cancelPrivacyPopup();
        } catch (RemoteException e) {
            SLog.w(TAG, "cancelPopup failed");
        }
    }

    /**
     * Add a listener to receive popup change events
     *
     * @param listener {@link PrivacyListener}
     */
    public final void addListener(PrivacyListener listener) {
        boolean status = mListeners.add(listener);
        SLog.i(TAG, "addListener" + listener
                + ", status=" + status
                + ", this=" + this);
    }

    /**
     * Remove a listener
     *
     * @param listener {@link PrivacyListener}
     */
    public final void removeListener(PrivacyListener listener) {
        boolean status = mListeners.remove(listener);
        SLog.i(TAG, "removeListener" + listener
                + ", status=" + status
                + ", this=" + this);
    }

    private void notifyAboutChanges(int displayStatus, int extInfo) {
        SLog.i(TAG, "notifyAboutChanges" + ", this=" + this);
        if (mListeners.isEmpty()) {
            SLog.i(TAG, "ignored, no listeners, this= " + this);
            return;
        }

        synchronized (mListeners) {
            SLog.i(TAG, "notifyAboutChanges displayStatus=" + displayStatus +
                    ",extInfo=" + extInfo +
                    ",mListeners=" + mListeners.size() +
                    ",this=" + PrivacyManager.this);
            Iterator<PrivacyListener> i = mListeners.iterator(); // Must be in the synchronized block
            while (i.hasNext()) {
                i.next().onStateChanged(displayStatus, extInfo);
            }
        }
    }

    public interface OnInitializedListener {
        void onReady(PrivacyManager privacyManager);
    }
}
