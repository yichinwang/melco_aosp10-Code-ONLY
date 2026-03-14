/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.userdatamanagerlib;

import android.os.RemoteException;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IUserDataManager;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFcaUserDataService;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public final class UserDataManager implements IUserDataManager {

    private IFcaUserDataService mUserDataService;

    private final Set<FCAIUserDataCallback> mFcaUserDataCallbacks = new HashSet<>();

    private final IFCAIUserDataCallback mFcaUserDataCallback_aidl =
            new IFCAIUserDataCallback.Stub() {

        @Override
        public void onProjectionStatusChange(boolean isProjectionActive) {
            for (FCAIUserDataCallback cb : mFcaUserDataCallbacks) {
                cb.onProjectionStatusChange(isProjectionActive);
            }
        }

        @Override
        public void onPowerPlugLoadChange(String plugID, float loadValue) {
            for (FCAIUserDataCallback cb : mFcaUserDataCallbacks) {
                cb.onPowerPlugLoadChange(plugID, loadValue);
            }
        }

        @Override
        public void onUSBPortUsageChange(String usbID, int usage_ordinal) {
            try {
                USBPortUsage usage = USBPortUsage.values()[usage_ordinal];

                // do not notify client if invalid ordinal value has been obtained
                for (FCAIUserDataCallback cb : mFcaUserDataCallbacks) {
                    cb.onUSBPortUsageChange(usbID, usage);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }

        @Override
        public void onBTDeviceStatusChange(String deviceID, int btProfile_oridnal, boolean isConnected) {
            try {
                BTProfile btProfile = BTProfile.values()[btProfile_oridnal];

                for (FCAIUserDataCallback cb : mFcaUserDataCallbacks) {
                    cb.onBTDeviceStatusChange(deviceID, btProfile, isConnected);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }

        @Override
        public void onPhoneCallStatusChange(String deviceID, int phoneCallStatus_ordinal) {
            try {
                PhoneCallStatus phoneCallStatus = PhoneCallStatus.values()[phoneCallStatus_ordinal];

                for (FCAIUserDataCallback cb : mFcaUserDataCallbacks) {
                    cb.onPhoneCallStatusChange(deviceID, phoneCallStatus);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }
    };

    public UserDataManager(IFcaUserDataService serviceConnection) {
        mUserDataService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    public boolean getProjectionStatus() throws PropertyNotSupported {

        try {
            return mUserDataService.getProjectionStatus();
        } catch (RemoteException e) {
            return false;
        }
    }

    public HashMap<String,Float> getUSBPowerLoadStatus() throws PropertyNotSupported {

        try {
            // AIDL always utilizes HashMap, so we can just cast and do not create shallow copy
            return (HashMap) mUserDataService.getUSBPowerLoadStatus();
        } catch (RemoteException e) {
            // return empty Map if error occurs
            return new HashMap<String, Float>();
        }
    }

    public HashMap<String, USBPortUsage> getUSBPortUsage() throws PropertyNotSupported {

        try {
            // AIDL always utilizes HashMap, so we can just cast and do not create shallow copy
            return convertOrdinalMapToEnum(
                    (HashMap) mUserDataService.getUSBPortUsage(),
                    USBPortUsage.class,
                    null);
        } catch (RemoteException e) {
            return new HashMap<String, USBPortUsage>();
        }
    }

    public HashMap<String, BTProfile> getConnectedDevices() throws PropertyNotSupported {

        try {
            return convertOrdinalMapToEnum(
                    (HashMap) mUserDataService.getConnectedDevices(),
                    BTProfile.class,
                    null);
        } catch (RemoteException e) {
            return new HashMap<String, BTProfile>();
        }
    }

    public HashMap<String, PhoneCallStatus> getDevicePhoneCallStatus() throws PropertyNotSupported {

        try {
            return convertOrdinalMapToEnum(
                    (HashMap) mUserDataService.getDevicePhoneCallStatus(),
                    PhoneCallStatus.class,
                    null);
        } catch (RemoteException e) {
            return new HashMap<String, PhoneCallStatus>();
        }
    }

    @Override
    public boolean registerUserDataCallback(FCAIUserDataCallback callback) throws PropertyNotSupported {

        if (callback == null) {
            return false;
        }

        boolean isAidlCallbackRegistered = true;
        boolean isFcaCallbackRegistered = true;

        try {
            // Even if mFcaUserDataCallback_aidl has already been registered earlier, service will not
            // take any additional actions and will return "true" status
            isAidlCallbackRegistered = mUserDataService.registerUserDataCallback(mFcaUserDataCallback_aidl);

            // add new fca callback only when aidl callback has been registered successfully
            // and this fcaCallback is not contained in the Set
            if (isAidlCallbackRegistered && !(mFcaUserDataCallbacks.contains(callback))) {
                isFcaCallbackRegistered = mFcaUserDataCallbacks.add(callback);
            }
        } catch (RemoteException ex) {
            isAidlCallbackRegistered = false;
        }

        return isFcaCallbackRegistered && isAidlCallbackRegistered;
    }

    @Override
    public boolean unregisterUserDataCallback(FCAIUserDataCallback callback) {

        if (callback == null) {
            return false;
        }

        boolean isFcaCallbackStored = true;
        boolean isAidlCallbackRemoved = true;

        isFcaCallbackStored = mFcaUserDataCallbacks.contains(callback);

        try {
            // unregister aidl callback only if the last fca callback has been detected
            if (isFcaCallbackStored && (mFcaUserDataCallbacks.size() == 1)) {
                isAidlCallbackRemoved = mUserDataService.unregisterUserDataCallback(mFcaUserDataCallback_aidl);
            }
        } catch (RemoteException ex) {
            isAidlCallbackRemoved = false;
        }

        // remove fca callback only if it is contained in the Set and removal
        // of the aidl callback was successfull (or not needed)
        if (isFcaCallbackStored && isAidlCallbackRemoved) {
            mFcaUserDataCallbacks.remove(callback);
        }

        return isFcaCallbackStored && isAidlCallbackRemoved;
    }

    private static <T extends Enum<T>> HashMap<String, Enum<T>> convertOrdinalMapToEnum(
            HashMap<String, Integer> ordinalMap, Class<T> enumType,
            HashMap<String, Enum<T>> defVal) {

        HashMap<String, Enum<T>> res = new HashMap<>();

        try {
            if (USBPortUsage.class.isAssignableFrom(enumType)) {
                for (HashMap.Entry<String, Integer> entry : ordinalMap.entrySet()) {
                    res.put(entry.getKey(),
                    enumType.cast(USBPortUsage.values()[entry.getValue()]));
                }
            } else if (BTProfile.class.isAssignableFrom(enumType)) {
                for (HashMap.Entry<String, Integer> entry : ordinalMap.entrySet()) {
                    res.put(entry.getKey(),
                    enumType.cast(BTProfile.values()[entry.getValue()]));
                }
            } else if (PhoneCallStatus.class.isAssignableFrom(enumType)) {
                for (HashMap.Entry<String, Integer> entry : ordinalMap.entrySet()) {
                    res.put(entry.getKey(),
                    enumType.cast(PhoneCallStatus.values()[entry.getValue()]));
                }
            } else {
                res = defVal;
            }
        } catch (IndexOutOfBoundsException e) {
            res = defVal;
        }

        return res;
    }
}
