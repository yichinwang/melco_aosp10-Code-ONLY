/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Created by artur.menchenko@globallogic.com on 13/05/20.
 */
public class AntiTheftStateObserver {

    private static final String TAG = AntiTheftStateObserver.class.getSimpleName();
    private PlatformServicesManager mPlatformServicesManager;
    private final Set<AntiTheftStateListener> mSubscribers = Collections.synchronizedSet(new HashSet<>());
    private State mCurrentState;
    private IInfotainmentStateManagerService mIsmService;
    private final ISStateChangeListener mSStateModeListener = new ISStateChangeListener.Stub() {
        public void onISStateChange(EISState state) {
            new Handler(Looper.getMainLooper()).post(() -> processEIState(state));
        }
    };

    private AntiTheftStateObserver() {
    }

    public static AntiTheftStateObserver getInstance() {
        return AntiTheftStateObserver.LazyHolder.INSTANCE;
    }

    public void init(PlatformServicesManager platformServicesManager) {
        GLog.d(TAG, "init()");
        mPlatformServicesManager = platformServicesManager;
        subscribeISMService();
    }


    private void subscribeISMService() {
        mCurrentState = State.NONE;
        mPlatformServicesManager.subscribeISMService(binder -> {
            GLog.d(TAG, "subscribeISMService binder = " + binder);
            if (binder != null) {
                mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                try {
                    mIsmService.subscribeSMState(mSStateModeListener);
                    processEIState(mIsmService.getSMState());
                } catch (RemoteException | SecurityException e) {
                    GLog.w(TAG, "Unable to subscribe mSStateModeListener");
                }
            }
        });
    }

    private void processEIState(EISState state) {
        GLog.d(TAG, "mSStateModeListener = " + state + " mCurrentState:" + mCurrentState);
        if (state == EISState.AntiTheft || (mCurrentState == State.ANTI_THEFT_ENABLE
                && state == EISState.Emergency)) {
            onAntiTheftStateEnable();
        } else {
            onAntiTheftStateDisable();
        }
    }

    public void onAntiTheftStateEnable() {
        GLog.d(TAG, "onAntiTheftStateEnable; state:" + mCurrentState);
        mCurrentState = State.ANTI_THEFT_ENABLE;
        notifySubscribers(true);
    }

    public void onAntiTheftStateDisable() {
        GLog.d(TAG, "onAntiTheftStateDisable; state:" + mCurrentState);
        if (mCurrentState == State.ANTI_THEFT_DISABLE) {
            return;
        }
        mCurrentState = State.ANTI_THEFT_DISABLE;
        notifySubscribers(false);
    }

    public void subscribeAntiTheftStateListener(AntiTheftStateListener listener) {
        mSubscribers.add(listener);
    }

    public void unsubscribeAntiTheftStateListener(AntiTheftStateListener listener) {
        mSubscribers.remove(listener);
    }

    private void notifySubscribers(boolean isAntiTheftEnabled) {
        mSubscribers.forEach(subscriber -> subscriber.onAntiTheftStateUpdate(isAntiTheftEnabled));
    }

    public boolean isReloadedAntiTheft() {
        try {
            processEIState(mIsmService.getSMState());
            notifySubscribers(mCurrentState.equals(State.ANTI_THEFT_ENABLE));
            return mCurrentState.equals(State.ANTI_THEFT_ENABLE);
        } catch (RemoteException | SecurityException e) {
            GLog.w(TAG, "Unable to reloadState()");
        }
        return false;
    }

    private enum State {
        NONE,
        ANTI_THEFT_ENABLE,
        ANTI_THEFT_DISABLE
    }

    public interface AntiTheftStateListener {
        void onAntiTheftStateUpdate(boolean isAntiTheftEnabled);
    }

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final AntiTheftStateObserver INSTANCE = new AntiTheftStateObserver();
    }
}
