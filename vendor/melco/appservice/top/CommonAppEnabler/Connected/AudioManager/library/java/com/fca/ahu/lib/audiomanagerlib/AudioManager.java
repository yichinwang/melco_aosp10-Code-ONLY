/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.audiomanagerlib;

import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaAudioService;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;

import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;

import com.fca.uconnect.managers.IAudioManager;
import com.fca.uconnect.PropertyNotSupported;

import android.os.RemoteException;

import java.util.HashSet;
import java.util.Set;

public final class AudioManager implements IAudioManager {

    private IFcaAudioService mAudioService;

    private final Set<FcaIAudioCallback> mFcaIAudioCallbackList = new HashSet<>();

    private final IFcaIAudioCallback mFcaIAudioCallback =
            new IFcaIAudioCallback.Stub() {

        @Override
        public void onAudioSourceChange(String currentAudioSourceName) {
            for (FcaIAudioCallback cb : mFcaIAudioCallbackList) {
                cb.onAudioSourceChange(currentAudioSourceName);
            }
        }

        @Override
        public void onRightAudioChanneldBLevelChange(double dbLevel) {
        }

        @Override
        public void onLeftAudioChanneldBlevelChange(double dbLevel) {
        }

        @Override
        public void onConnectedAudioSourcesChanged(String[] disconnectedAudioSources) {
            for (FcaIAudioCallback cb : mFcaIAudioCallbackList) {
                cb.onConnectedAudioSourcesChanged(disconnectedAudioSources);
            }
        }

        @Override
        public void onAudioPlaybackStatusChange(ParcelAudioPlaybackInfo audioPlaybackInfo) {
            for (FcaIAudioCallback cb : mFcaIAudioCallbackList) {
                cb.onAudioPlaybackStatusChange(audioPlaybackInfo);
            }
        }

        @Override
        public void onAudioSettingsChange(ParcelAudioSettings audioSettings) {
            for (FcaIAudioCallback cb : mFcaIAudioCallbackList) {
                cb.onAudioSettingsChange(audioSettings);
            }
        }

        @Override
        public void onRadioDataStationChange(ParcelRadioDataSystem rds) {
            for (FcaIAudioCallback cb : mFcaIAudioCallbackList) {
                cb.onRadioDataStationChange(rds);
            }
        }
    };

    public AudioManager(IFcaAudioService serviceConnection) {
        mAudioService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public AudioPlaybackInfo getAudioPlaybackStatus() throws PropertyNotSupported {
        try {
            return mAudioService.getAudioPlaybackStatus();
        } catch (RemoteException ex) {
            return new ParcelAudioPlaybackInfo();
        }
    }

    @Override
    public AudioSettings getCurrentAudioSettings() throws PropertyNotSupported {
        try {
            return mAudioService.getCurrentAudioSettings();
        } catch (RemoteException ex) {
            return null;
        }
    }

    @Override
    public double getMindBValue() throws PropertyNotSupported {
        try {
            mAudioService.getMindBValue();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public double getMaxdBValue() throws PropertyNotSupported {
        try {
            mAudioService.getMaxdBValue();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public double getLeftAudioChanneldBLevel() throws PropertyNotSupported {
        try {
            mAudioService.getLeftAudioChanneldBLevel();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public RadioDataSystem getCurrentRadioDataStation() throws PropertyNotSupported {
        try {
            return mAudioService.getCurrentRadioDataStation();
        } catch (RemoteException ex) {
            return null;
        }
    }

    @Override
    public double getRightAudioChanneldBLevel() throws PropertyNotSupported {
        try {
            mAudioService.getRightAudioChanneldBLevel();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public void release() throws PropertyNotSupported {
        try {
            mAudioService.release();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int setEnabled(boolean enabled) throws PropertyNotSupported {
        try {
            mAudioService.setEnabled(enabled);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean getEnabled() throws PropertyNotSupported {
        try {
            mAudioService.getEnabled();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int[] getCaptureSizeRange() throws PropertyNotSupported {
        try {
            mAudioService.getCaptureSizeRange();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int getMaxCaptureRate() throws PropertyNotSupported {
        try {
            mAudioService.getMaxCaptureRate();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int setCaptureSize(int size) throws IllegalStateException, PropertyNotSupported {
        try {
            mAudioService.setCaptureSize(size);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int getCaptureSize() throws PropertyNotSupported {
        try {
            mAudioService.getCaptureSize();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public int getSamplingRate() throws PropertyNotSupported {
        try {
            mAudioService.getSamplingRate();
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public String[] getConnectedAudioSources() throws PropertyNotSupported {
        try {
            return mAudioService.getConnectedAudioSources();
        } catch (RemoteException ex) {
            return new String[0];
        }
    }

    @Override
    public String getCurrentConnectedAudioSource() throws PropertyNotSupported {
        try {
            return mAudioService.getCurrentConnectedAudioSource();
        } catch (RemoteException ex) {
            return null;
        }
    }

    @Override
    public void setConnectedAudioSource(String audioSourceName)
            throws IllegalArgumentException, PropertyNotSupported {
        try {
            mAudioService.setConnectedAudioSource(audioSourceName);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean registerAudioCallback(FcaIAudioCallback callBack) throws PropertyNotSupported {
        if (callBack == null) {
            return false;
        }

        boolean isAidlCallbackRegistered = true;
        boolean isFcaCallbackRegistered = true;

        try {
            // Even if mFcaIAudioCallback has already been registered earlier, service will not
            // take any additional actions and will return "true" status
            isAidlCallbackRegistered = mAudioService.registerAudioCallback(mFcaIAudioCallback);

            // add new fca callback only when aidl callback has been registered successfully
            // and this fcaCallback is not contained in the Set
            if (isAidlCallbackRegistered && !(mFcaIAudioCallbackList.contains(callBack))) {
                isFcaCallbackRegistered = mFcaIAudioCallbackList.add(callBack);
            }
        } catch (RemoteException ex) {
            isAidlCallbackRegistered = false;
        }

        return isFcaCallbackRegistered && isAidlCallbackRegistered;
    }

    @Override
    public boolean unregisterAudioCallback(FcaIAudioCallback callBack)
            throws PropertyNotSupported {

        if (callBack == null) {
            return false;
        }

        boolean isFcaCallbackStored = true;
        boolean isAidlCallbackRemoved = true;

        isFcaCallbackStored = mFcaIAudioCallbackList.contains(callBack);

        try {
            // unregister aidl callback only if the last fca callback has been detected
            if (isFcaCallbackStored && (mFcaIAudioCallbackList.size() == 1)) {
                isAidlCallbackRemoved = mAudioService.unregisterAudioCallback(mFcaIAudioCallback);
            }
        } catch (RemoteException ex) {
            isAidlCallbackRemoved = false;
        }

        // remove fca callback only if it is contained in the Set and removal
        // of the aidl callback was successfull (or not needed)
        if (isFcaCallbackStored && isAidlCallbackRemoved) {
            mFcaIAudioCallbackList.remove(callBack);
        }

        return isFcaCallbackStored && isAidlCallbackRemoved;
    }

    @Override
    public boolean registerDataCaptureCallback(FCAIDataCaptureCallback callBack, int rate)
           throws IllegalArgumentException, PropertyNotSupported {
        try {
            mAudioService.registerDataCaptureCallback(null, rate);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }

    @Override
    public boolean unregisterDataCaptureCallback(FCAIDataCaptureCallback callBack)
            throws PropertyNotSupported {
        try {
            mAudioService.unregisterDataCaptureCallback(null);
        } catch (RemoteException ex) {

        }
        throw new PropertyNotSupported();
    }
}
