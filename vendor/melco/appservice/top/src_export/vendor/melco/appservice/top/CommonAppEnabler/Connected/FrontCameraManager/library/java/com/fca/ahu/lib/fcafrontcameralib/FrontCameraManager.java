/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcafrontcameralib;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaFrontCameraService;
import com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface.IFcaIFrontCameraFailCallback;

import com.fca.uconnect.managers.IFrontCameraManager;
import com.fca.uconnect.PropertyNotSupported;

import java.util.Set;
import java.util.HashSet;

public final class FrontCameraManager implements IFrontCameraManager {
    private final String mTAG = "FrontCameraManager";

    private final IFcaFrontCameraService mService;

    private final Set<FcaIFrontCameraFailCallback> mFcaIFrontCameraFailCallbackList =
            new HashSet<>();

    private boolean mFailCallbackRegistered;

    private final IFcaIFrontCameraFailCallback mFcaIFrontCameraFailCallback =
            new IFcaIFrontCameraFailCallback.Stub() {

        @Override
        public void onActivateFrontCameraFailed() {
            for (FcaIFrontCameraFailCallback cb : mFcaIFrontCameraFailCallbackList) {
                cb.onActivateFrontCameraFailed();
            }
        }

    };

    public FrontCameraManager(IFcaFrontCameraService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public boolean activateFrontCamera() {
        try {
            return mService.activateFrontCamera();
        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public boolean registerCameraChange(FcaIFrontCameraFailCallback callBack) {
        if (callBack == null) {
            return false;
        }

        if (!mFailCallbackRegistered) {
            try {
                mFailCallbackRegistered = mService.registerCameraChange(mFcaIFrontCameraFailCallback);
            } catch (RemoteException e) {

            }
        }

        if (mFailCallbackRegistered) {
            mFcaIFrontCameraFailCallbackList.add(callBack);
        }

        return mFailCallbackRegistered;
    }

    @Override
    public boolean unregisterCameraChange(FcaIFrontCameraFailCallback callBack) {
        if (callBack == null) {
            return false;
        }

        mFcaIFrontCameraFailCallbackList.remove(callBack);
        if (mFcaIFrontCameraFailCallbackList.isEmpty() && mFailCallbackRegistered) {
            try {
                if (mService.unregisterCameraChange(mFcaIFrontCameraFailCallback)) {
                    mFailCallbackRegistered = false;
                }
            } catch (RemoteException e) {

            }
        }
        return true;
    }
}
