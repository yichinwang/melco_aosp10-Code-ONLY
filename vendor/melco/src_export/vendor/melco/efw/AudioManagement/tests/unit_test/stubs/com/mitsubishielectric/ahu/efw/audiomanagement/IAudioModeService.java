/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import android.os.IBinder;
import android.os.RemoteException;

import java.util.List;

public interface IAudioModeService extends android.os.IInterface {
    public void requestMuteState(
            com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void requestLastAudio(
            IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void requestChangeVolume(int volumeGroup, int volumeLevel)
            throws android.os.RemoteException;

    public void requestVolume(
            IAudioModeServiceVolumeInfoCallback callback)
            throws android.os.RemoteException;

    public void requestIgnoringVolumeChange(int mute, int volumeGroup,
            IAudioModeServiceIgnoringVolumeChangeCallback callback)
            throws android.os.RemoteException;

    public void registerOnVolumeChangeListenerCallback(
            IAudioModeServiceVolumeNotificationCallback callback)
            throws android.os.RemoteException;

    public void unregisterOnVolumeChangeListenerCallback(
            IAudioModeServiceVolumeNotificationCallback callback)
            throws android.os.RemoteException;

    public void registerOnEntertainmentMuteStateChangeCallback(
            com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void unregisterOnEntertainmentMuteStateChangeCallback(
            com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void requestChangeEntertainmentMute(int mute) throws android.os.RemoteException;

    public void requestAudioSetting(
            IAudioModeServiceAudioSettingsCallback callback)
            throws android.os.RemoteException;

    public void requestChangeAudioSetting(int setting, int value,
            IAudioModeServiceCallback callback)
            throws android.os.RemoteException;

    public void requestEntertainmentSourceChangeStart(int audioSourceId,
            com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceEntertainmentCallback
                    callback,
            java.lang.String clientId) throws android.os.RemoteException;

    public void requestTASourceChangeStart(int audioSourceId,
            com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceTACallback callback,
            java.lang.String clientId) throws android.os.RemoteException;

    public void requestTASourceChangeEnd(int audioSourceId,
            com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceTACallback callback,
            java.lang.String clientId) throws android.os.RemoteException;

    public void startInterrupt(int audioSourceId,
            com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback
                    callback,
            java.lang.String clientId) throws android.os.RemoteException;

    public void stopInterrupt(int audioSourceId,
            com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback
                    callback,
            java.lang.String clientId) throws android.os.RemoteException;

    public void cancelInterrupt(int priorityType) throws android.os.RemoteException;

    public void requestAudioModeState(
            com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void requestConfirmationPlayTone(int type) throws android.os.RemoteException;

    public void requestEntertainmentAndInformationAlertsPlay(int type)
            throws android.os.RemoteException;

    public void setArbitrationTableCondition(int currentType, int newType,
            int arbitrationCondition) throws android.os.RemoteException;

    public int getArbitrationTableCondition(int currentType, int newType)
            throws android.os.RemoteException;

    public void registerOnAudioSourceStateListenerCallback(
            IAudioModeServiceAudioSourceStateInfoCallback callback)
            throws android.os.RemoteException;

    public void unregisterOnAudioSourceStateListenerCallback(
            IAudioModeServiceAudioSourceStateInfoCallback callback)
            throws android.os.RemoteException;

    public List<AudioModeManager.AudioSourceStateInfo> getAudioSourceStateInfo()
            throws android.os.RemoteException;

    public void registerOnRingtoneMuteStateListenerCallback(
            IAudioModeServiceIntegerCallback callback) throws android.os.RemoteException;

    public void unregisterOnRingtoneMuteStateListenerCallback(
            IAudioModeServiceIntegerCallback callback) throws android.os.RemoteException;

    public void requestChangeRingtoneMute(int ringtoneMuteState) throws android.os.RemoteException;

    public void requestTACancel() throws android.os.RemoteException;

    public void registerOnSignalSourceNotification(IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void registerOnConfirmationToneNotification(IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void registerOnAlertNotification(IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void unregisterOnSignalSourceNotification(IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void unregisterOnConfirmationToneNotification(IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void unregisterOnAlertNotification(IAudioModeServiceIntegerCallback callback)
            throws android.os.RemoteException;

    public void requestForceSourceChangeStart(int audioSourceId,
            IAudioModeServiceEntertainmentCallback callback, String clientId)
            throws android.os.RemoteException;

    public void registerOnAudioModeServiceEndPointNotificationCallback(
            IAudioModeServiceEndPointNotificationCallback callback)
            throws android.os.RemoteException;

    public void unregisterOnAudioModeServiceEndPointNotificationCallback(
            IAudioModeServiceEndPointNotificationCallback callback)
            throws android.os.RemoteException;
    public void registerOnSurroundSoundAvailableListener(
            IAudioModeServiceIntegerCallback callback) throws RemoteException;

    public void unregisterOnSurroundSoundAvailableListener(
            IAudioModeServiceIntegerCallback callback) throws RemoteException;

    public void requestSurroundSoundAvailable(IAudioModeServiceIntegerCallback callback) throws
            RemoteException;

    public void registerOnAudioSettingsChangedListener(
            IAudioModeServiceAudioSettingsCallback callback) throws RemoteException;

    public void unregisterOnAudioSettingsChangedListener(
            IAudioModeServiceAudioSettingsCallback callback) throws RemoteException;

    public boolean isGen5FeaturesActive() throws RemoteException;

    public void setEndPointStreamChangeResult(int result) throws RemoteException;

    /**
     * Local-side IPC implementation stub class.
     */
    public static abstract class Stub extends android.os.Binder implements
            IAudioModeService {

        public static IAudioModeService asInterface(IBinder iBinder) {
            return null;
        }

        @Override
        public IBinder asBinder() {
            return this;
        }
    }
}
