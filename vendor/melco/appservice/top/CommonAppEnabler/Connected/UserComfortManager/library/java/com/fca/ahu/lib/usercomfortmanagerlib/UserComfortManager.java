/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.usercomfortmanagerlib;

import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFcaUserComfortService;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.ParcelCurrentMassageStatus;
import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.IFCAIUserComfortCallback;

import com.fca.uconnect.managers.IUserComfortManager;
import com.fca.uconnect.managers.IUserComfortManager.CurrentMassageStatus;
import com.fca.uconnect.PropertyNotSupported;

import android.os.RemoteException;

import java.lang.ArrayIndexOutOfBoundsException;
import java.util.HashSet;
import java.util.Set;

public final class UserComfortManager implements IUserComfortManager {

    private IFcaUserComfortService mUserComfortService;

    private final Set<FCAIUserComfortCallback> mFcaUserComfortCallbacks = new HashSet<>();

    private final IFCAIUserComfortCallback mFcaUserComfortCallback_aidl =
            new IFCAIUserComfortCallback.Stub() {

        @Override
        public void onLumbarInOutRequestChange(boolean isDriver, int lumbarInOutStatus_ordinal) {
            try {
                LumbarInOutStatus lumbarInOutStatus = LumbarInOutStatus.values()[lumbarInOutStatus_ordinal];

                // do not notify client if invalid ordinal value has been obtained
                for (FCAIUserComfortCallback cb : mFcaUserComfortCallbacks) {
                    cb.onLumbarInOutRequestChange(isDriver, lumbarInOutStatus);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }

        @Override
        public void onLumbarUpDownRequestChange(boolean isDriver, int lumbarUpDownStatus_ordinal) {
            try {
                LumbarUpDownStatus lumbarUpDownStatus = LumbarUpDownStatus.values()[lumbarUpDownStatus_ordinal];

                for (FCAIUserComfortCallback cb : mFcaUserComfortCallbacks) {
                    cb.onLumbarUpDownRequestChange(isDriver, lumbarUpDownStatus);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }

        @Override
        public void onBolsterBackRequestChange(boolean isDriver, int bolsterBackStatus_ordinal) {
            try {
                BolsterBackStatus bolsterBackStatus = BolsterBackStatus.values()[bolsterBackStatus_ordinal];

                for (FCAIUserComfortCallback cb : mFcaUserComfortCallbacks) {
                    cb.onBolsterBackRequestChange(isDriver, bolsterBackStatus);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }

        @Override
        public void onBolsterThighRequestChange(boolean isDriver, int bolsterThighStatus_ordinal) {
            try {
                BolsterThighStatus bolsterThighStatus = BolsterThighStatus.values()[bolsterThighStatus_ordinal];

                for (FCAIUserComfortCallback cb : mFcaUserComfortCallbacks) {
                    cb.onBolsterThighRequestChange(isDriver, bolsterThighStatus);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }

        @Override
        public void onMassageRequestChange(boolean isDriver, int massageControlStatus_ordinal,
                int massageType_ordinal, int massageIntensity_ordinal, int massageControl_ordinal) {

            try {
                MassageControlStatus massageControlStatus = MassageControlStatus.values()[massageControlStatus_ordinal];
                MassageType massageType = MassageType.values()[massageType_ordinal];
                MassageIntensity massageIntensity = MassageIntensity.values()[massageIntensity_ordinal];
                MassageControl massageControl = MassageControl.values()[massageControl_ordinal];

                for (FCAIUserComfortCallback cb : mFcaUserComfortCallbacks) {
                    cb.onMassageRequestChange(isDriver, massageControlStatus, massageType,
                            massageIntensity, massageControl);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }
    };

    public UserComfortManager(IFcaUserComfortService serviceConnection) {
        mUserComfortService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public LumbarInOutStatus getLumbarInOutRequestStatus(boolean isDriver) throws PropertyNotSupported {

        LumbarInOutStatus res;

        try {
            res = LumbarInOutStatus.values()[mUserComfortService.getLumbarInOutRequestStatus(isDriver)];
        } catch (Exception e) {

        }

        throw new PropertyNotSupported();
    }

    @Override
    public LumbarUpDownStatus getLumbarUpDownRequestStatus(boolean isDriver) throws PropertyNotSupported {

        LumbarUpDownStatus res;

        try {
            res = LumbarUpDownStatus.values()[mUserComfortService.getLumbarUpDownRequestStatus(isDriver)];
        } catch (Exception e) {

        }

        throw new PropertyNotSupported();
    }

    @Override
    public BolsterBackStatus getBolsterBackRequestStatus(boolean isDriver) throws PropertyNotSupported {

        BolsterBackStatus res;

        try {
            res = BolsterBackStatus.values()[mUserComfortService.getBolsterBackRequestStatus(isDriver)];
        } catch (Exception e) {

        }

        throw new PropertyNotSupported();
    }

    @Override
    public BolsterThighStatus getBolsterThighRequestStatus(boolean isDriver) throws PropertyNotSupported {

        BolsterThighStatus res;

        try {
            res = BolsterThighStatus.values()[mUserComfortService.getBolsterThighRequestStatus(isDriver)];
        } catch (Exception e) {

        }

        throw new PropertyNotSupported();
    }

    @Override
    public CurrentMassageStatus getMassageStatus(boolean isDriver, MassageControl massageControl) throws PropertyNotSupported {

        CurrentMassageStatus res;

        try {
            if (massageControl != null) {
                res = mUserComfortService.getMassageStatus(isDriver, massageControl.ordinal());
            }
        } catch (Exception e) {

        }

        throw new PropertyNotSupported();
    }

    @Override
    public boolean registerUserComfortCallback(FCAIUserComfortCallback callback) throws PropertyNotSupported {

        if (callback == null) {
            throw new PropertyNotSupported();
        }

        boolean isAidlCallbackRegistered = true;
        boolean isFcaCallbackRegistered = true;

        try {
            // Register aidl callback only when the number of registered fca callback is changed from 0 to 1
            if (mFcaUserComfortCallbacks.isEmpty()) {
                isAidlCallbackRegistered = mUserComfortService.registerUserComfortCallback(mFcaUserComfortCallback_aidl);
            }
        } catch (RemoteException ex) {
            isAidlCallbackRegistered = false;
        }

        // add new fca callback only when aidl callback has been registered successfully
        if (isAidlCallbackRegistered) {
            isFcaCallbackRegistered = mFcaUserComfortCallbacks.add(callback);
        }

        throw new PropertyNotSupported();
    }

    @Override
    public boolean unregisterUserComfortCallback(FCAIUserComfortCallback callback) {

        if (callback == null) {
            return false;
        }

        boolean isFcaCallbackStored = true;
        boolean isAidlCallbackRemoved = true;

        isFcaCallbackStored = mFcaUserComfortCallbacks.contains(callback);

        try {
            // unregister aidl callback only if the last fca callback has been detected
            if (isFcaCallbackStored && (mFcaUserComfortCallbacks.size() == 1)) {
                isAidlCallbackRemoved = mUserComfortService.unregisterUserComfortCallback(mFcaUserComfortCallback_aidl);
            }
        } catch (RemoteException ex) {
            isAidlCallbackRemoved = false;
        }

        // remove fca callback only if it is contained in the Set and removal of the aidl callback was successfull (or not needed)
        if (isFcaCallbackStored && isAidlCallbackRemoved) {
            mFcaUserComfortCallbacks.remove(callback);
        }

        return isFcaCallbackStored && isAidlCallbackRemoved;
    }
}
