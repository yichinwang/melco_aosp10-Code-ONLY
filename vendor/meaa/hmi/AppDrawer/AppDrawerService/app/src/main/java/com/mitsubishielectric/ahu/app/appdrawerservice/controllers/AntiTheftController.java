/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice.controllers;

import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.app.appdrawerservice.AppDrawerApplicationsManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;

/**
 * Created by sergii.muzychuk@globallogic.com on 25.06.20.
 */
public class AntiTheftController {

    private static final String TAG = AntiTheftController.class.getSimpleName();
    private final PlatformServicesManager mPlatformServicesManager;
    private State mCurrentState;
    private IInfotainmentStateManagerService mIsmService;
    private final ISStateChangeListener mSStateModeListener = new ISStateChangeListener.Stub() {
        public void onISStateChange(EISState state) {
            new Handler(Looper.getMainLooper()).post(() -> processEIState(state));
        }
    };

    public AntiTheftController(PlatformServicesManager platformServicesManager) {
        mCurrentState = State.NONE;
        mPlatformServicesManager = platformServicesManager;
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
        GLog.d(TAG, "mSStateModeListener = " + state);
        if (state == EISState.AntiTheft || (mCurrentState == State.ANTI_THEFT_ENABLE
                && state == EISState.ScreenOff)) {
            onAntiTheftStateEnable();
        } else {
            onAntiTheftStateDisable();
        }
    }

    public void onAntiTheftStateEnable() {
        GLog.d(TAG, "onAntiTheftStateEnable; state:" + mCurrentState);
        mCurrentState = State.ANTI_THEFT_ENABLE;
        AppDrawerApplicationsManager.getInstance().disableApplicationsByAntiTheft();
    }

    public void reloadState() {
        try {
            processEIState(mIsmService.getSMState());
        } catch (RemoteException | SecurityException e) {
            GLog.w(TAG, "Unable to reloadState()");
        }
    }

    public void onAntiTheftStateDisable() {
        GLog.d(TAG, "onAntiTheftStateDisable; state:" + mCurrentState);
        if (mCurrentState == State.ANTI_THEFT_DISABLE) {
            return;
        }
        mCurrentState = State.ANTI_THEFT_DISABLE;
        AppDrawerApplicationsManager.getInstance().enableApplicationsByAntiTheft();
    }

    private enum State {
        NONE,
        ANTI_THEFT_ENABLE,
        ANTI_THEFT_DISABLE
    }
}
