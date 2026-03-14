/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.model;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Looper;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.app.appdrawerservice.AppDrawerApplicationsManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnAllApplicationChangeListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class AllApplicationsObserver {
    private static final String TAG = AllApplicationsObserver.class.getSimpleName();

    private IOnAllApplicationsChangeListener mOnAppChangeListener;
    private final Handler mH = new Handler(Looper.getMainLooper());
    private final List<R1LApplication> mApps = new ArrayList<>();

    private final Set<Callback> mSubscribers =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private final VehiclePowerServiceManagerHelper.VehiclePowerServiceListener mVehiclePowerServiceListener =
            new VehiclePowerServiceManagerHelper.VehiclePowerServiceListener() {
                @Override
                public void notifyVPMState(VehiclePowerServiceManagerHelper.VehiclePowerServiceState state) {
                    GLog.d(TAG, "state = " + state);
                    switch (state) {
                        case VPM_ON_APP_STOP:
                            unsubscribeApplicationChangeListener();
                            break;
                        case VPM_ON_APP_START:
                        case VPM_ON_APP_RESUME:
                        case VPM_ON_APP_RESTART:
                            subscribeApplicationChangeListener();
                            break;
                        default:
                            break;
                    }
                }
            };
    private BiConsumer<List<R1LApplication>, String> mOnAllAppChangeRemoteListener;


    public static AllApplicationsObserver getInstance() {
        return AllApplicationsObserver.InstanceHolder.sInstance;
    }

    public void init() {
        GLog.d(TAG, "init()");

        VehiclePowerServiceManagerHelper.getInstance()
                .unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
        VehiclePowerServiceManagerHelper.getInstance()
                .subscribeVehiclePowerService(mVehiclePowerServiceListener);
    }

    public void destroy() {
        GLog.d(TAG, "destroy()");

        mSubscribers.clear();
        unsubscribeApplicationChangeListener();
        VehiclePowerServiceManagerHelper.getInstance()
                .unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
        mOnAllAppChangeRemoteListener = null;
        mOnAppChangeListener = null;
    }

    public void subscribeUpdate(Callback callback) {
        GLog.d(TAG, "subscribeUpdate()");
        synchronized (mSubscribers) {
            mSubscribers.add(callback);
        }
        callback.onInstalledApplicationListUpdated(mApps, isDataInitialized());
    }

    public void unsubscribeUpdate(Callback callback) {
        GLog.d(TAG, "unsubscribeUpdate()");
        synchronized (mSubscribers) {
            mSubscribers.remove(callback);
        }
    }

    public List<R1LApplication> getAllApps() {
        GLog.d(TAG, "getAllApps()");
        List<R1LApplication> appsCopies = new ArrayList<>(mApps.size());
        for (R1LApplication app : mApps) {
            appsCopies.add(R1LApplication.copy(app));
            appsCopies.add(app);
        }
        return appsCopies;
    }

    private void notifyUpdated(List<R1LApplication> newList) {
        GLog.d(TAG, "notify Installed R1LApplication list was updated() " + mSubscribers.size());

        if (newList != null) {
            mApps.clear();
            mApps.addAll(newList);
        }

        synchronized (mSubscribers) {
            mSubscribers.forEach(callback ->
                    callback.onInstalledApplicationListUpdated(mApps, isDataInitialized()));
        }
    }

    private boolean isDataInitialized() {
        return AppDrawerApplicationsManager.getInstance().isDataInitialized();
    }

    private void subscribeApplicationChangeListener() {
        unsubscribeApplicationChangeListener();
        GLog.d(TAG, "subscribeApplicationChangeListener()");

        mOnAllAppChangeRemoteListener = (applications, lastModifiedItem) -> mH.post(() -> {
            GLog.v(TAG, "onAllApplicationListChanged: " + applications);
            notifyUpdated(applications);
        });
        mOnAppChangeListener = new RemoteOnAllApplicationChangeListener(
                mOnAllAppChangeRemoteListener);
        AppDrawerApplicationsManager.getInstance()
                .subscribeOnAllApplicationsChanged(mOnAppChangeListener);
    }

    private void unsubscribeApplicationChangeListener() {
        GLog.d(TAG, "unsubscribeApplicationChangeListener()");
        AppDrawerApplicationsManager.getInstance()
                .unsubscribeOnAllApplicationsChanged(mOnAppChangeListener);
    }

    /**
     * Callback for listening to changes in observer
     */
    interface Callback {
        void onInstalledApplicationListUpdated(List<R1LApplication> applications,
                                               boolean isDataInitialized);
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final AllApplicationsObserver sInstance = new AllApplicationsObserver();
    }
}
