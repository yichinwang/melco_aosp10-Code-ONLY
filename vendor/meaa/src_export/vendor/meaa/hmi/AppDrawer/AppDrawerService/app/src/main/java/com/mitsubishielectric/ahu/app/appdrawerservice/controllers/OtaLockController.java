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
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class OtaLockController {

    public static final String TAG = OtaLockController.class.getSimpleName();
    private State mCurrentState;
    private IInfotainmentStateManagerService mIsmService;
    private final PlatformServicesManager mPlatformServicesManager;
    private final ISStateChangeListener mSStateModeListener = new ISStateChangeListener.Stub() {
        public void onISStateChange(EISState state) {
            new Handler(Looper.getMainLooper()).post(() -> processEIState(state));
        }
    };

    public OtaLockController(PlatformServicesManager platformServicesManager) {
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
        if (state == EISState.OtaLock) {
            lockOtaApplications();
        } else {
            unlockOtaApplications();
        }
    }

    public void reloadState() {
        try {
            processEIState(mIsmService.getSMState());
        } catch (RemoteException | SecurityException e) {
            GLog.w(TAG, "Unable to reloadState()");
        }
    }

    public void lockOtaApplications() {
        GLog.d(TAG, "lockOtaApplications() " + mCurrentState);
        mCurrentState = State.OTA_LOCK_ENABLE;
        AppDrawerApplicationsManager.getInstance().disableApplicationsByOta();
    }

    public void unlockOtaApplications() {
        GLog.d(TAG, "unlockOtaApplications() " + mCurrentState);
        if (mCurrentState == State.OTA_LOCK_DISABLE) {
            return;
        }
        mCurrentState = State.OTA_LOCK_DISABLE;
        AppDrawerApplicationsManager.getInstance().enableApplicationsByOta();
    }

    private enum State {
        NONE,
        OTA_LOCK_ENABLE,
        OTA_LOCK_DISABLE
    }
}
