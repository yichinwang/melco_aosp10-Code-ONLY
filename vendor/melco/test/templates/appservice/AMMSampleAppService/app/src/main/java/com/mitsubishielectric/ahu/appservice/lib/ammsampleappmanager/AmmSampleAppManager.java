/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.ammsampleappmanager;

import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ammsampleappservice.IAmmSampleAppService;
import com.mitsubishielectric.ahu.appservice.ammsampleappservice.IAudioResponseListener;

public class AmmSampleAppManager {

    private static final String TAG = "AmmSampleAppManager";
    private static AmmSampleAppManager sInstance;
    private static IAmmSampleAppService sService;

    /**
     * This function returns an instance of SampleAppManager class.
     *
     * @return Instance of SampleAppManager class.
     */
    public static synchronized AmmSampleAppManager getInstance() {
        if (sInstance == null) {
            sInstance = new AmmSampleAppManager();
        }

        return sInstance;
    }

    /**
     * This function sets IBinder of SampleAppService as interface.
     *
     * @param iBinder IBinder of SampleAppService.
     */
    public static void setBinder(IBinder iBinder) {
        if (iBinder == null) {
            throw new NullPointerException("binder is null.");
        }
        sService = IAmmSampleAppService.Stub.asInterface(iBinder);
    }

    /**
     * This API is for changing audio volume.
     *
     * @param volumeGroup volume group id(For eg: Media/Ringtoe etc).
     * @param volumeLevel value of volume.
     * @return void
     */
    public void requestChangeVolume(int volumeGroup, int volumeLevel) throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.changeVolume(volumeGroup, volumeLevel);
    }

    /**
     * This is AIDL interface for getting audio attributes.
     *
     * @param audioAttributes parcelable object of type AudioAttributes.
     * @return void
     */
    public void getAudioAttributes(Bundle audioAttributes) throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.getAudioAttributes(audioAttributes);
    }

    /**
     * This is AIDL interface for start interrupt.
     *
     * @return void
     */
    public void startInterrupt() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.startInterrupt();
    }

    /**
     * This is AIDL interface for stop interrupt.
     *
     * @return void
     */
    public void stopInterrupt() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.stopInterrupt();
    }

    /**
     * This is AIDL interface for playing entertainment audio.
     *
     * @return void
     */
    public void playAudio() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.playAudio();
    }

    /**
     * This is AIDL interface for pausing entertainment audio.
     *
     * @return void
     */
    public void pauseAudio() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.pauseAudio();
    }

    /**
     * This is AIDL interface for stopping entertainment audio.
     *
     * @return void
     */
    public void stopAudio() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.stopAudio();
    }

    /**
     * This is AIDL interface for stopping entertainment audio.
     *
     * @return void
     */
    public void changeMediaSource(boolean isUseExternalMedia) throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
//        Log.i("AmmSampleAppManager", "changeMediaSource() is called\n");
        sService.changeMediaSource(isUseExternalMedia);
    }

    /**
     * This is AIDL interface for set ASP source.
     *
     * @param sourceId selected source
     * @return int sample rate corresponding to source
     * @throws RemoteException
     */
    public int setSource(int sourceId) throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        return sService.setSource(sourceId);
    }

    /**
     * This is AIDL interface for setting MIC gain.
     *
     * @param micGain value
     * @return current micgain value after setting
     * @throws RemoteException
     */
    public int setMicGain(int micGain) throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        return sService.setSource(micGain);
    }

    /**
     * This is AIDL interface for mute/unmute MIC.
     *
     * @param listner which contains current mute status
     * @throws RemoteException
     */
    public void setMicMute(IAudioResponseListener listner) throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.setMicMute(listner);
    }

    /**
     * This is AIDL interface for configuration data of signal processing.
     *
     * @return void
     * @throws RemoteException
     */
    public void setConfigData() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.setConfigData();
    }

    /**
     * This is AIDL interface for enabling Audio signal processing.
     *
     * @return void
     */
    public void enableAsp() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.enable();
    }

    /**
     * This is AIDL interface for setting sampling rate for audio signal processing.
     *
     * @throws RemoteException
     */
    public void setMode() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.setMode();
    }

    /**
     * This is AIDL interface disable signal processing (pass-through mode)
     *
     * @return void
     * @throws RemoteException
     */
    public void disableAsp() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.disable();
    }

    /**
     * Start signal processing
     *
     * @throws RemoteException
     */
    public void startAsp(IAudioResponseListener listener) throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.startAsp(listener);
    }

    /**
     * Stop signal processing
     *
     * @throws RemoteException
     */
    public void stopAsp() throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }
        sService.stopAsp();
    }
}
