/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.lockoutlib;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutService;
import com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface.IFcaLockoutCallback;

import com.fca.uconnect.managers.ILockoutManager;
import com.fca.uconnect.PropertyNotSupported;

import java.util.Set;
import java.util.HashSet;

public final class LockoutManager implements ILockoutManager {

    private final IFcaLockoutService mService;

    private final Set<FcaLockoutCallback> mFCALockoutCallbackList = new HashSet<>();

    private final IFcaLockoutCallback mIFcaLockoutCallback = new IFcaLockoutCallback.Stub() {

        @Override
        public void onLockoutStateChange(boolean state) {
            for (FcaLockoutCallback callback : mFCALockoutCallbackList) {
                callback.onLockoutStateChange(state);
            }
        }
    };

    public LockoutManager(IFcaLockoutService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public boolean getLockoutState() throws PropertyNotSupported {
        boolean result;
        try {
            result = mService.getLockoutState();
        } catch (RemoteException e) {
            result = false;
        }
        return result;
    }

    @Override
    public void registerLockoutListener(FcaLockoutCallback callBack){
        if (callBack == null) {
            return;
        }

        try {
            if (mFCALockoutCallbackList.isEmpty()) {
                mService.registerLockoutListener(mIFcaLockoutCallback);
            }
            mFCALockoutCallbackList.add(callBack);

        } catch (RemoteException e) {
        }
    }

    @Override
    public void unregisterLockoutListener(FcaLockoutCallback callBack){
        try {
            if (callBack != null) {
                if (mFCALockoutCallbackList.remove(callBack) && mFCALockoutCallbackList.isEmpty()) {
                    mService.unregisterLockoutListener(mIFcaLockoutCallback);
                }
            }
        } catch (RemoteException e) {
        }
    }

}
