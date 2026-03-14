/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.UserHandle;

import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.hmi.support.common.SLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISecondaryUserServiceProvider;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISystemUserServiceCallback;

import java.util.Arrays;


/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */

final public class ActivityViewStateInformationManager {
    private static final String TAG = ActivityViewStateInformationManager.class.getSimpleName();

    private static final String SYSTEM_UI_PACKAGE_NAME = "com.android.systemui";
    private static final String ACTIVITY_VIEW_STATE_LISTENER_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.support.ActivityViewStateListenerService";
    private static final String SECONDARY_USER_SERVICE_CLASS_NAME =
            "com.android.systemui.service.statusbar.support.SecondaryUserServiceProvider";

    private IActivityViewStateListener mService;
    private ISecondaryUserServiceProvider mSecondaryUserServiceProvider;
    private ServiceConnection mConnection;
    private Context mContext;

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final ActivityViewStateInformationManager INSTANCE = new ActivityViewStateInformationManager();
    }

    private ActivityViewStateInformationManager() {

    }

    public static ActivityViewStateInformationManager getInstance() {
        return LazyHolder.INSTANCE;
    }

    private void bind(Context context, ComponentName componentName) {
        Intent intent = new Intent();
        intent.setComponent(componentName);
        context.bindService(intent, mConnection, Context.BIND_AUTO_CREATE);
    }

    public void init(Context context) {
        synchronized (ActivityViewStateInformationManager.class) {
            if (mContext == null) {
                mContext = context;
                SLog.initLogdog(Logger.MEAA_APP_HMI_FUNCTION_ID);
                initConnectionListener();

                final String serviceName = isSystemUser() ? ACTIVITY_VIEW_STATE_LISTENER_SERVICE_CLASS_NAME :
                        SECONDARY_USER_SERVICE_CLASS_NAME;
                bind(mContext, new ComponentName(SYSTEM_UI_PACKAGE_NAME, serviceName));
                SLog.i(TAG, "init(): context = " + mContext);
            }
        }
    }

    private static boolean isSystemUser() {
        return UserHandle.myUserId() == UserHandle.SYSTEM.getIdentifier();
    }

    private void initConnectionListener() {
        mConnection = new ServiceConnection() {
            public void onServiceConnected(ComponentName className,
                                           IBinder service) {
                SLog.i(TAG, "onServiceConnected: " + className);
                if (className.getClassName().equals(ACTIVITY_VIEW_STATE_LISTENER_SERVICE_CLASS_NAME)) {
                    serviceReady(service);
                } else if (className.getClassName().equals(SECONDARY_USER_SERVICE_CLASS_NAME)) {
                    mSecondaryUserServiceProvider = ISecondaryUserServiceProvider.Stub.asInterface(service);
                    retrieveSystemActivityViewStateListenerService();
                } else {
                    //no-op, required by SonarCuber
                }
            }

            public void onServiceDisconnected(ComponentName className) {
                SLog.i(TAG, "onServiceDisconnected: " + className);
                mService = null;
            }
        };
    }

    private void serviceReady(IBinder service) {
        SLog.i(TAG, "serviceReady " + service);
        mService = IActivityViewStateListener.Stub.asInterface(service);
    }

    private void retrieveSystemActivityViewStateListenerService() {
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
                    new ComponentName(SYSTEM_UI_PACKAGE_NAME, ACTIVITY_VIEW_STATE_LISTENER_SERVICE_CLASS_NAME));
        } catch (RemoteException e) {
            SLog.w(TAG, "Can't get service: " + e.getMessage());
        }
    }

    public boolean onActivityViewStarted() {
        boolean isApplicationChanged = false;
        String appPackageName = mContext.getPackageName();
        try {
            SLog.d(TAG, "onActivityViewStarted: mService=" + mService);
            if (mService != null) {
                isApplicationChanged = mService.onActivityViewStarted(appPackageName);
            }
        } catch (RemoteException e) {
            SLog.w(TAG, "onActivityViewStarted: error " + e.getMessage());
        }

        return isApplicationChanged;
    }

    public void onActivityViewInitialized() {
        try {
            SLog.d(TAG, "onActivityViewInitialized: mService=" + mService);
            if (mService != null) {
                mService.onActivityViewInitialized();
            }
        } catch (RemoteException e) {
            SLog.w(TAG, "onActivityViewInitialized: error " + e.getMessage());
        }
    }
}
