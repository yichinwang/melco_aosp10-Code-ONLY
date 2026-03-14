/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.model;

import android.annotation.SuppressLint;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.JudgementTypeUtil;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 18.05.20
 */

public class CarInMotionManager {

    private static final String LOG_TAG = CarInMotionManager.class.getSimpleName();
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mDDCCallback;

    private List<Listener> mExternalListeners;
    private Listener mListener;

    private boolean mIsCarInMotion;
    private DdControlServiceManager mDdControlServiceManager;
    private IJudgmentListener mCarInMotionStateChangeListener;

    private CarInMotionManager() {
        mExternalListeners = new CopyOnWriteArrayList<>();
    }

    public static CarInMotionManager getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(PlatformServicesManager platformServicesManager) {
        GLog.d(LOG_TAG, "init: " + this);
        if (mDdControlServiceManager == null) {
            initDdControlServiceManager(platformServicesManager);
        }
    }

    private void initDdControlServiceManager(PlatformServicesManager platformServicesManager) {
        GLog.d(LOG_TAG, "initDdControlServiceManager()");
        initCarInMotionListener();

        mPlatformServicesManager = platformServicesManager;
        trySubscribe(mPlatformServicesManager);
    }

    private void initCarInMotionListener() {
        GLog.i(LOG_TAG, "initCarInMotionListener()");
        if (mCarInMotionStateChangeListener != null) {
            GLog.i(LOG_TAG, "mCarInMotionStateChangeListener != null => return");
            return;
        }
        initListener();
        mCarInMotionStateChangeListener = new RemoteCarInMotionListener(mListener);
    }

    private void initListener() {
        mListener = isCarInMotion -> {
            mIsCarInMotion = isCarInMotion;
            String msg = String.format(Locale.US,
                    "Notify onStatusChange listeners count(%d)", mExternalListeners.size());
            GLog.d(LOG_TAG, msg);
            for (Listener listener : mExternalListeners) {
                listener.onStateChanged(isCarInMotion);
            }
        };
    }

    private void trySubscribe(PlatformServicesManager platformServicesManager) {
        GLog.d(LOG_TAG, "Attempt to subscribe to DdControlServiceManager");
        mDDCCallback = binder -> {
            if (binder != null) {
                tryInit(binder);
            } else {
                GLog.d(LOG_TAG, "binder == null, repeat attempt");
                trySubscribe(platformServicesManager);
            }
            mPlatformServicesManager.unsubscribe(mDDCCallback);
            mDDCCallback = null;
        };
        platformServicesManager.subscribeDriverDistractionControlService(mDDCCallback);
    }

    private void tryInit(IBinder binder) {
        GLog.d(LOG_TAG, "tryInit(): binder = " + binder);

        DdControlServiceManager.setBinder(binder);
        mDdControlServiceManager = DdControlServiceManager.getInstance();
        subscribeInternalListener();
    }

    private void subscribeInternalListener() {
        GLog.d(LOG_TAG, "subscribeInternalListener()");
        EJudgmentType judgmentType = JudgementTypeUtil.chooseJudgmentType();
        try {
            mDdControlServiceManager.subscribe(judgmentType, mCarInMotionStateChangeListener);
            mListener.onStateChanged(mDdControlServiceManager.getJudgmentState(judgmentType) ==
                    ERestrictionState.RESTRICTED);
            GLog.d(LOG_TAG, "Attempt to subscribe to DdControlServiceManager: success");
        } catch (RemoteException e) {
            GLog.d(LOG_TAG, "Failed to subscribe to DdControlServiceManager");
        }
    }

    private void unsubscribeStateChanges() {
        GLog.d(LOG_TAG, "unsubscribeStateChanges()");
        if (mDdControlServiceManager == null || mCarInMotionStateChangeListener == null) {
            GLog.d(LOG_TAG, "mDdControlServiceManager == null || mCarInMotionStateChangeListener == null => return");
            return;
        }
        EJudgmentType judgmentType = JudgementTypeUtil.chooseJudgmentType();
        try {
            mDdControlServiceManager.unsubscribe(judgmentType, mCarInMotionStateChangeListener);
            GLog.d(LOG_TAG, "Unsubscribe from DdControlServiceManager: success");
        } catch (RemoteException e) {
            GLog.d(LOG_TAG, "Failed to unsubscribe from DdControlServiceManager");
        }
    }

    public void add(Listener listener) {
        GLog.d(LOG_TAG, "add: listener" + listener);
        if (listener != null) {
            listener.onStateChanged(mIsCarInMotion);
            mExternalListeners.add(listener);
        }
    }

    public void remove(Listener listener) {
        GLog.d(LOG_TAG, "remove: listener" + listener);
        if (listener != null) {
            mExternalListeners.remove(listener);
        }
    }

    public void destroy() {
        GLog.d(LOG_TAG, "destroy()");
        unsubscribeStateChanges();
        mDdControlServiceManager = null;
        mCarInMotionStateChangeListener = null;
        mListener = null;
        if (mExternalListeners != null) {
            mExternalListeners.clear();
        }
    }


    public boolean isCarInMotion() {
        return mIsCarInMotion;
    }

    public interface Listener {
        void onStateChanged(boolean isCarInMotion);
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final CarInMotionManager sInstance = new CarInMotionManager();
    }

    private static class RemoteCarInMotionListener extends IJudgmentListener.Stub {

        private final WeakReference<Listener> mOnStateChangeListener;

        public RemoteCarInMotionListener(Listener onStateChangeListener) {
            mOnStateChangeListener = new WeakReference<>(onStateChangeListener);
        }

        @Override
        public void onStateChanged(EJudgmentType eJudgmentType, ERestrictionState eRestrictionState) throws RemoteException {
            GLog.d(LOG_TAG, "DDC onStateChanged()");
            Listener onStateChangeListener = mOnStateChangeListener.get();
            if (onStateChangeListener != null) {
                boolean isCarInMotion = eRestrictionState == ERestrictionState.RESTRICTED;
                GLog.d(LOG_TAG, "DDC onStatusChanged:" + isCarInMotion);
                onStateChangeListener.onStateChanged(isCarInMotion);
            } else {
                GLog.w(LOG_TAG, "DDC onStatusChanged; listener == null");
            }
        }
    }
}
