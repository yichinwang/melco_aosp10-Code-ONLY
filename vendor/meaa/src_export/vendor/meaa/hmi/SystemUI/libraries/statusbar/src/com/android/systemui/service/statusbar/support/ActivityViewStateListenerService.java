/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.support;

import android.app.Service;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.IBinder;
import android.os.RemoteException;

import com.android.systemui.SystemUIApplication;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.IActivityViewStateListener;

import java.util.Locale;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 */
final public class ActivityViewStateListenerService extends Service {

    private static final String TAG = ActivityViewStateListenerService.class.getSimpleName();
    private static final long MAX_ACTIVITY_VIEW_INIT_WAIT_TIME_MS = 1000;

    private MeaaSystemBars mMeaaSystemBars;

    @Override
    public void onCreate() {
        GLog.d(TAG, "onCreate: ");
        super.onCreate();
    }

    @Override
    public IBinder onBind(Intent intent) {
        GLog.d(TAG, "onBind: " + intent);
        return binder;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        GLog.d(TAG, "onConfigurationChanged: ");
        super.onConfigurationChanged(newConfig);
    }

    private final ActivityViewStateListenerStub binder = new ActivityViewStateListenerStub();

    private boolean ensureSystemBarsReady() {
        if (mMeaaSystemBars == null) {
            GLog.d(TAG, "ensureSystemBarsReady: mMeaaSystemBars = null. Try to retrieve it");
            mMeaaSystemBars = ((SystemUIApplication) getApplication())
                    .getComponent(MeaaSystemBars.class);
        }
        return mMeaaSystemBars != null;
    }

    private class ActivityViewStateListenerStub extends IActivityViewStateListener.Stub {

        @Override
        public boolean onActivityViewStarted(String appPackageName) throws RemoteException {
            GLog.d(TAG, "ActivityViewStateListenerStub: onActivityViewStarted");
            boolean isReady = ensureSystemBarsReady();
            if (!isReady) {
                GLog.d(TAG, "onActivityViewStarted: rejected, mMeaaSystemBars = null");
                return false;
            }
            mMeaaSystemBars.startIgnoringApplicationsFor(MAX_ACTIVITY_VIEW_INIT_WAIT_TIME_MS);
            String lastClickedAppPackageName = mMeaaSystemBars.getLastClickedAppPackageName();
            if (lastClickedAppPackageName != null) {
                return !lastClickedAppPackageName.equals(appPackageName);
            } else {
                return false;
            }
        }

        @Override
        public void onActivityViewInitialized() throws RemoteException {
            GLog.d(TAG, "ActivityViewStateListenerStub: onActivityViewInitialized");
            boolean isReady = ensureSystemBarsReady();
            if (isReady) {
                mMeaaSystemBars.stopIgnoringApplications();
            } else {
                GLog.d(TAG, "onActivityViewInitialized: rejected, mMeaaSystemBars = null");
            }
        }
     }
}
