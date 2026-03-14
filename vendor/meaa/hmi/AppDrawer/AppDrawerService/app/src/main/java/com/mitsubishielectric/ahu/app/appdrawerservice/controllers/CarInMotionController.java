/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice.controllers;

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
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 * Updated by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class CarInMotionController {
    private static final String TAG = CarInMotionController.class.getSimpleName();
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mDDCCallback;

    private List<CarInMotionListener> mExternalListeners;
    private CarInMotionListener mListener;

    private boolean mIsCarInMotion;
    private DdControlServiceManager mDdControlServiceManager;
    private IJudgmentListener mCarInMotionStateChangeListener;

    private CarInMotionController() {
        mExternalListeners = new CopyOnWriteArrayList<>();
    }

    public static CarInMotionController getInstance() {
        return InstanceHolder.sInstance;
    }

    public void init(PlatformServicesManager platformServicesManager) {
        GLog.d(TAG, "init: " + this);
        if (mDdControlServiceManager == null) {
            initDdControlServiceManager(platformServicesManager);
        }
    }

    private void initDdControlServiceManager(PlatformServicesManager platformServicesManager) {
        GLog.d(TAG, "initDdControlServiceManager()");
        initCarInMotionListener();

        mPlatformServicesManager = platformServicesManager;
        trySubscribe(mPlatformServicesManager);
    }

    private void initCarInMotionListener() {
        GLog.i(TAG, "initCarInMotionListener()");
        if (mCarInMotionStateChangeListener != null) {
            GLog.i(TAG, "mCarInMotionStateChangeListener != null => return");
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
            GLog.d(TAG, msg);
            for (CarInMotionListener listener : mExternalListeners) {
                listener.onStateChanged(isCarInMotion);
            }
        };
    }

    private void trySubscribe(PlatformServicesManager platformServicesManager) {
        GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager");
        platformServicesManager.subscribeDriverDistractionControlService(mDDCCallback = binder -> {
            if (binder != null) {
                tryInit(binder);
            } else {
                GLog.d(TAG, "binder == null, repeat attempt");
                trySubscribe(platformServicesManager);
            }
            mPlatformServicesManager.unsubscribe(mDDCCallback);
            mDDCCallback = null;
        });
    }

    private void tryInit(IBinder binder) {
        GLog.d(TAG, "tryInit(): binder = " + binder);

        DdControlServiceManager.setBinder(binder);
        mDdControlServiceManager = DdControlServiceManager.getInstance();
        subscribeInternalListener();
    }

    private void subscribeInternalListener() {
        GLog.d(TAG, "subscribeInternalListener()");
        EJudgmentType judgmentType = JudgementTypeUtil.chooseJudgmentType();
        try {
            mDdControlServiceManager.subscribe(judgmentType, mCarInMotionStateChangeListener);
            mListener.onStateChanged(mDdControlServiceManager.getJudgmentState(judgmentType) ==
                    ERestrictionState.RESTRICTED);
            GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager: success");
        } catch (RemoteException e) {
            GLog.d(TAG, "Failed to subscribe to DdControlServiceManager");
        }
    }

    private void unsubscribeStateChanges() {
        GLog.d(TAG, "unsubscribeStateChanges()");
        if (mDdControlServiceManager == null || mCarInMotionStateChangeListener == null) {
            GLog.d(TAG, "mDdControlServiceManager == null || mCarInMotionStateChangeListener == null => return");
            return;
        }
        EJudgmentType judgmentType = JudgementTypeUtil.chooseJudgmentType();
        try {
            mDdControlServiceManager.unsubscribe(judgmentType, mCarInMotionStateChangeListener);
            GLog.d(TAG, "Unsubscribe from DdControlServiceManager: success");
        } catch (RemoteException e) {
            GLog.d(TAG, "Failed to unsubscribe from DdControlServiceManager");
        }
    }

    public void add(CarInMotionListener listener) {
        GLog.d(TAG, "add: listener" + listener);
        if (listener != null) {
            listener.onStateChanged(mIsCarInMotion);
            mExternalListeners.add(listener);
        }
    }

    public void remove(CarInMotionListener listener) {
        GLog.d(TAG, "remove: listener" + listener);
        if (listener != null) {
            mExternalListeners.remove(listener);
        }
    }

    public void destroy() {
        GLog.d(TAG, "destroy()");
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

    public interface CarInMotionListener {
        void onStateChanged(boolean isCarInMotion);
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final CarInMotionController sInstance = new CarInMotionController();
    }

    private static class RemoteCarInMotionListener extends IJudgmentListener.Stub {

        private final WeakReference<CarInMotionListener> mOnStateChangeListener;

        public RemoteCarInMotionListener(CarInMotionListener onStateChangeListener) {
            mOnStateChangeListener = new WeakReference<>(onStateChangeListener);
        }

        @Override
        public void onStateChanged(EJudgmentType eJudgmentType, ERestrictionState eRestrictionState) throws RemoteException {
            GLog.d(TAG, "DDC onStateChanged()");
            CarInMotionListener onStateChangeListener = mOnStateChangeListener.get();
            if (onStateChangeListener != null) {
                boolean isCarInMotion = eRestrictionState == ERestrictionState.RESTRICTED;
                GLog.d(TAG, "DDC onStatusChanged:" + isCarInMotion);
                onStateChangeListener.onStateChanged(isCarInMotion);
            } else {
                GLog.w(TAG, "DDC onStatusChanged; listener == null");
            }
        }
    }
}
