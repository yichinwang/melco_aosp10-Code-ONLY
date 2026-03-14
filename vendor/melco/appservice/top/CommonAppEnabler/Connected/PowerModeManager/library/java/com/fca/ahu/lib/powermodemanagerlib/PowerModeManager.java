/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.powermodemanagerlib;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFCAPowerStateCallback;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFcaPowerModeService;
import com.fca.uconnect.managers.IPowerModeManager;

import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.HashSet;

public final class PowerModeManager implements IPowerModeManager {
    private final String mTAG = "PowerModeManager";

    private final IFcaPowerModeService mService;

    // private final Set<FCAPowerStateCallback> mFCAPowerStateCallbackList = new HashSet<>();
    private FCAPowerStateCallback secondAppCallback;

    private final IFCAPowerStateCallback mFCAPowerStateCallback = new IFCAPowerStateCallback.Stub() {
        @Override
        public void onStateChange(int state) {
            if (secondAppCallback != null) {
                secondAppCallback.onStateChange(state);

                if (state == IPowerModeManager.STATE_PREPARE_SHUTDOWN ||
                    state == IPowerModeManager.STATE_PREPARE_SUSPEND) {
                    callbackProcessed();
                }
            }
        }
    };

    private void callbackProcessed() {
        try {
            mService.cancelTimer();
        } catch(RemoteException e) {
            //TODO: Handle exception properly
        }
    }

    public PowerModeManager(IFcaPowerModeService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public boolean setPopupState(int popupTypeID, int popupState) {
        try {
            return mService.setPopupState(popupTypeID, popupState);
        } catch (RemoteException e){
            return false;
        }
    }

    @Override
    public boolean registerPowerStateChange(FCAPowerStateCallback callBack) {
        try {
            if (callBack == null) {
                return false;
            }

            if (secondAppCallback == callBack) {
                return false;
            }

            secondAppCallback = callBack;

            return mService.registerPowerStateChange(mFCAPowerStateCallback);
        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public boolean unregisterPowerStateChange(FCAPowerStateCallback callBack) {
        try {
            if (callBack == null) {
                return false;
            }

            if (secondAppCallback == null) {
                return false;
            }

            secondAppCallback = null;

            return mService.unregisterPowerStateChange(mFCAPowerStateCallback);
        } catch (RemoteException e) {
            return false;
        }
    }
}
