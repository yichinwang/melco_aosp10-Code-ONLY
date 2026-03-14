/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaIAudioCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;

/**
* Audio callbacks.
*/
public interface IFcaIAudioCallback extends IInterface {

    /**
     * Update the actual decibel value applied on the audio signal played on right audio channel.
     * This is the dB applied by the platform on the actual audio signal from the source, based on
     * user selected Volume level, Balance level and source gain matching value per the selected
     * audio source by user.
     *
     * @param db level applied on the audio signal played on right audio channel.
     */
    void onRightAudioChanneldBLevelChange(double dbLevel) throws RemoteException;

    /**
     * Update the actual decibel value applied on the audio signal played on left  audio channel.
     * This is the dB level applied by the platform on the actual audio signal from the source, based on
     * user selected Volume level, Balance level and source gain matching value per the selected
     * audio source by user.
     *
     * @param db level applied on the audio signal played on left audio channel.
     */
    void onLeftAudioChanneldBlevelChange(double dbLevel) throws RemoteException;

    /**
     * Audio source change callback.
     *
     * @param currentAudioSourceName reflects the name of the audio source changed to.
     */
    void onAudioSourceChange(String currentAudioSourceName) throws RemoteException;

    /**
     * Notification that a connected audio source was disconnected so an app can
     * remove the disconnected device from user selection.
     *
     * @param disconnected audio sources
     */
    void onConnectedAudioSourcesChanged(String[] disconnectedAudioSources) throws RemoteException;

    /**
     * Audio Playback status change
     *
     * @param AudioPlaybackInfo for current audio source.
     */
    void onAudioPlaybackStatusChange(ParcelAudioPlaybackInfo audioPlaybackInfo) throws RemoteException;

    /**
     * Audio Settings change.
     *
     * An audio settings change is only sent if all of the settings in AudioSettings
     * have not changed in 2 seconds.
     *
     * @param AudioSettings currently set.
     */
    void onAudioSettingsChange(ParcelAudioSettings audioSettings) throws RemoteException;

    /**
     * Radio station change
     *
     * @param rds a RadioDataSystem object
     */
    void onRadioDataStationChange(ParcelRadioDataSystem rds) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaIAudioCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
