/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by stepan.tarasenko@globallogic.com on 08/04/21.
 */
public class AppDrawerServiceManager {
    public static final String TAG = AppDrawerServiceManager.class.getSimpleName();
    private static final String APP_DRAWER_SERVICE_PACKAGE
            = "com.mitsubishielectric.ahu.app.appdrawerservice";
    private static final String APP_DRAWER_SERVICE_CLASS
            = "com.mitsubishielectric.ahu.app.appdrawerservice.AppDrawerService";
    private Set<OnAppDrawerServiceReadyListener> mAppDrawerServiceListeners =
            Collections.synchronizedSet(new HashSet<>());
    private AtomicBoolean mIsAppDrawerServiceReady = new AtomicBoolean(false);
    private IAppDrawerService mAppDrawerService;
    private Context mContext;

    private AppDrawerServiceManager() {
    }

    public static AppDrawerServiceManager getInstance() {
        return InstanceHolder.sInstance;
    }

    public void addOnAppDrawerServiceReadyListener(OnAppDrawerServiceReadyListener listener) {
        mAppDrawerServiceListeners.add(listener);
        if (mIsAppDrawerServiceReady.get()) {
            if (listener == null) {
                GLog.d(TAG, "listener was cleared, skip onReady");
                return;
            }
            listener.onReady(mAppDrawerService);
        }
    }

    public void removeOnAppDrawerServiceReadyListener(OnAppDrawerServiceReadyListener listener) {
        GLog.d(TAG, "removeOnAppDrawerServiceReadyListener: listener = " + listener);
        if (listener != null) {
            mAppDrawerServiceListeners.remove(listener);
        }
    }

    public void init(Context context) {
        mContext = context;
        subscribeAppDrawerService();
    }

    private ServiceConnection mAppStsManagerConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName className, IBinder service) {//NOSONAR
            GLog.d(TAG, "Service has successfully connected ");
            mAppDrawerService = IAppDrawerService.Stub.asInterface(service);
            mIsAppDrawerServiceReady.set(true);
            mAppDrawerServiceListeners.forEach(onReadyListener ->
                    onReadyListener.onReady(mAppDrawerService)
            );
        }

        public void onServiceDisconnected(ComponentName className) {//NOSONAR
            GLog.d(TAG, "Service has unexpectedly disconnected");
            mIsAppDrawerServiceReady.set(false);
            mAppDrawerService = null;
        }

        @Override
        public void onBindingDied(ComponentName name) {
            GLog.d(TAG, "Service binding died.");
            mIsAppDrawerServiceReady.set(false);
            subscribeAppDrawerService();
        }
    };

    private void subscribeAppDrawerService() {
        GLog.d(TAG, "Subscribing AppDrawerService. mContext: " + mContext);
        if (mContext != null) {
            Intent bindIntent = new Intent();
            bindIntent.setAction(Constants.INTENT_EXTRA_APP_DRAWER_SERVICE_CALL);
            bindIntent.setClassName(APP_DRAWER_SERVICE_PACKAGE, APP_DRAWER_SERVICE_CLASS);
            boolean serviceStatus = mContext.bindService(bindIntent, mAppStsManagerConnection,
                    Context.BIND_AUTO_CREATE);
            if (!serviceStatus) {
                GLog.d(TAG, "subscribeAppDrawerService service status: " + serviceStatus);
            }
        }
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final AppDrawerServiceManager sInstance = new AppDrawerServiceManager();
    }

    public interface OnAppDrawerServiceReadyListener {
        void onReady(IAppDrawerService appDrawerService);
    }
}
