/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.voicerecognitionmanagerlib;

import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IVoiceRecognitionService;
import com.mitsubishielectric.ahu.appservice.fcavoicerecognitionserviceinterface.IFCAIVoiceRecognitionCallback;

import com.fca.uconnect.managers.IVoiceRecognitionManager;
import com.fca.uconnect.PropertyNotSupported;

import android.os.RemoteException;

import java.lang.ArrayIndexOutOfBoundsException;
import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.stream.IntStream;

public final class VoiceRecognitionManager implements IVoiceRecognitionManager {

    private IVoiceRecognitionService mVoiceRecognitionService;

    private final Set<FCAIVoiceRecognitionCallback> mFcaVoiceRecognitionCallbacks = new HashSet<>();

    private final IFCAIVoiceRecognitionCallback mFcaVoiceRecognitionCallback_aidl =
            new IFCAIVoiceRecognitionCallback.Stub() {

        @Override
        public void onTTSMessageReceived() {
            for (FCAIVoiceRecognitionCallback cb : mFcaVoiceRecognitionCallbacks) {
                cb.onTTSMessageReceived();
            }
        }

        @Override
        public void onTTSMessageInitiated() {
            for (FCAIVoiceRecognitionCallback cb : mFcaVoiceRecognitionCallbacks) {
                cb.onTTSMessageInitiated();
            }
        }

        public void onVRCommandUsage(int category_ordinal, String cmd, long ts_request,
                boolean successful, long ts_completion, boolean passengerRequest,
                boolean isDialog) {
            try {
                Category category = Category.values()[category_ordinal];

                // do not notify client if invalid ordinal value has been obtained
                for (FCAIVoiceRecognitionCallback cb : mFcaVoiceRecognitionCallbacks) {
                    cb.onVRCommandUsage(category, cmd, ts_request, successful,
                            ts_completion, passengerRequest, isDialog);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }

        public void onTTSPlaybackUnrecognized(byte[] audio, long ts_request, String TTS) {
            for (FCAIVoiceRecognitionCallback cb : mFcaVoiceRecognitionCallbacks) {
                Byte[] boxed_audio = IntStream.range(0, audio.length)
                        .mapToObj(i -> audio[i])
                        .toArray(Byte[]::new);
                cb.onTTSPlaybackUnrecognized(boxed_audio, ts_request, TTS);
            }
        }

        public void onCancelCommand(int category_ordinal, String cmd, long ts) {
            try {
                Category category = Category.values()[category_ordinal];

                for (FCAIVoiceRecognitionCallback cb : mFcaVoiceRecognitionCallbacks) {
                    cb.onCancelCommand(category, cmd, ts);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }

        public void onVRStatusChange(boolean isActive) {
            for (FCAIVoiceRecognitionCallback cb : mFcaVoiceRecognitionCallbacks) {
                cb.onVRStatusChange(isActive);
            }
        }

        public void onExtDeviceVRStatusChange(String deviceID, int status_ordinal) {
            try {
                VRSessionStatus status = VRSessionStatus.values()[status_ordinal];

                for (FCAIVoiceRecognitionCallback cb : mFcaVoiceRecognitionCallbacks) {
                    cb.onExtDeviceVRStatusChange(deviceID, status);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }

        public void onOnBoardVRStatusChange(int status_ordinal) {
            try {
                VRSessionStatus status = VRSessionStatus.values()[status_ordinal];

                for (FCAIVoiceRecognitionCallback cb : mFcaVoiceRecognitionCallbacks) {
                    cb.onOnBoardVRStatusChange(status);
                }
            } catch (ArrayIndexOutOfBoundsException e) {

            }
        }
    };

    public VoiceRecognitionManager(IVoiceRecognitionService serviceConnection) {
        mVoiceRecognitionService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public long getNumTTSMessageReceived() throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();

        try {
            return mVoiceRecognitionService.getNumTTSMessageReceived();
        } catch (RemoteException e) {
            return 0;
        }
    }

    @Override
    public long getTTSMessageInitiated() throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();

        try {
            return mVoiceRecognitionService.getTTSMessageInitiated();
        } catch (RemoteException e) {
            return 0;
        }
    }

    @Override
    public boolean getVRStatus() throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();

        try {
            return mVoiceRecognitionService.getVRStatus();
        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public HashMap<String,VRSessionStatus> getExtDeviceVRStatus() throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();

        try {
            // AIDL always utilizes HashMap, so we can just cast and do not create shallow copy
            return convertOrdinalMapToEnum(
                    (HashMap) mVoiceRecognitionService.getExtDeviceVRStatus(),
                    VRSessionStatus.class,
                    null);
        } catch (RemoteException e) {
            return null;
        }
    }

    @Override
    public VRSessionStatus getOnBoardVRStatus() throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();

        try {
            return VRSessionStatus.values()[mVoiceRecognitionService.getOnBoardVRStatus()];
        } catch (RemoteException|ArrayIndexOutOfBoundsException e) {
            return null;
        }
    }

    @Override
    public boolean registerVoiceRecognitionCallback(FCAIVoiceRecognitionCallback callback) throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();

        if (callback == null) {
            return false;
        }

        boolean isAidlCallbackRegistered = true;
        boolean isFcaCallbackRegistered = true;

        try {
            // Register aidl callback only when the number of registered fca callback is changed from 0 to 1
            if (mFcaVoiceRecognitionCallbacks.isEmpty()) {
                isAidlCallbackRegistered = mVoiceRecognitionService.registerVoiceRecognitionCallback(mFcaVoiceRecognitionCallback_aidl);
            }

            // add new fca callback only when aidl callback has been registered successfully
            if (isAidlCallbackRegistered) {
                isFcaCallbackRegistered = mFcaVoiceRecognitionCallbacks.add(callback);
            }
        } catch (RemoteException ex) {
            isAidlCallbackRegistered = false;
        }

        return isFcaCallbackRegistered && isAidlCallbackRegistered;
    }

    @Override
    public boolean unregisterVoiceRecognitionCallback(FCAIVoiceRecognitionCallback callback) {
        // TODO: Remove when business logic is implemented
        if (true) return false;

        if (callback == null) {
            return false;
        }

        boolean isFcaCallbackStored = true;
        boolean isAidlCallbackRemoved = true;

        isFcaCallbackStored = mFcaVoiceRecognitionCallbacks.contains(callback);

        try {
            // unregister aidl callback only if the last fca callback has been detected
            if (isFcaCallbackStored && mFcaVoiceRecognitionCallbacks.size() == 1) {
                isAidlCallbackRemoved = mVoiceRecognitionService.unregisterVoiceRecognitionCallback(mFcaVoiceRecognitionCallback_aidl);
            }
        } catch (RemoteException ex) {
            isAidlCallbackRemoved = false;
        }

        // remove fca callback only if it is contained in the Set and removal
        // of the aidl callback was successfull (or not needed)
        if (isFcaCallbackStored && isAidlCallbackRemoved) {
            mFcaVoiceRecognitionCallbacks.remove(callback);
        }

        return isFcaCallbackStored && isAidlCallbackRemoved;
    }

    private static <T extends Enum<T>> HashMap<String, Enum<T>> convertOrdinalMapToEnum(
            HashMap<String, Integer> ordinalMap, Class<T> enumType,
            HashMap<String, Enum<T>> defVal) {

        HashMap<String, Enum<T>> res = new HashMap<>();

        try {
            if (VRSessionStatus.class.isAssignableFrom(enumType)) {
                for (HashMap.Entry<String, Integer> entry : ordinalMap.entrySet()) {
                    res.put(entry.getKey(),
                    enumType.cast(VRSessionStatus.values()[entry.getValue()]));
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
