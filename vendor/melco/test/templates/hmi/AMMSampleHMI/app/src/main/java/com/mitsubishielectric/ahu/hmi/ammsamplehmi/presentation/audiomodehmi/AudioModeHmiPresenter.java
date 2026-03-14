/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.audiomodehmi;

import android.media.AudioAttributes;
import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.ammsampleappmanager.AmmSampleAppManager;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerialExt;

public class AudioModeHmiPresenter implements AudioModeHmiContract.Presenter {

    private static final String TAG = "SampleHMI:FirstHmiPresenter";
    private static final String RESPONSE_VALUE = "Response_Value";
    private static final int MEDIA_VOL_GROUP = 0;
    private final AudioModeHmiContract.View mTasksView;
    // BuffId values is needed to apply permission from MELCO.
    private static final int SAMPLE_BUFFER_ID = 1000;
    AmmSampleAppManager mAmmSampleAppManager = AmmSampleAppManager.getInstance();
    private boolean mPlayStatus = false;
    private boolean mUseExternalMedia = false;

    /**
     * Constructor.
     *
     * @param tasksView instance of View
     */
    public AudioModeHmiPresenter(AudioModeHmiContract.View tasksView) {
        mTasksView = tasksView;
        mTasksView.setPresenter(this);
    }

    /**
     * Presenter API to call audio mode manager start/stop.
     *
     * @param control control parameter to play/pause/stop
     */
    @Override
    public void playPauseAudio(AudioModeHmiContract.MediaControl control) {
        try {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "playPauseAudio():" + control.toString());
            if (control == AudioModeHmiContract.MediaControl.PLAY) {
                if (!mPlayStatus) {
                    mAmmSampleAppManager.playAudio();
                    mPlayStatus = true;
                    control = AudioModeHmiContract.MediaControl.PAUSE;
                } else {
                    mAmmSampleAppManager.pauseAudio();
                    mPlayStatus = false;
                    control = AudioModeHmiContract.MediaControl.PLAY;
                }
            } else {
                mAmmSampleAppManager.stopAudio();
                mPlayStatus = false;
                control = AudioModeHmiContract.MediaControl.STOP;
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in playPauseAudio()");
        }

        if (mTasksView.isActive()) {
            mTasksView.setPlayButton(control);
        }
    }

    /**
     * Audiomode manager interrupt.
     *
     * @param interrupt start or stop interrupt.
     */
    @Override
    public void interruptAudio(boolean interrupt) {
        try {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "interruptAudio():" + interrupt);
            if (interrupt) {
                mAmmSampleAppManager.startInterrupt();
            } else {
                mAmmSampleAppManager.stopInterrupt();
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in interruptAudio()");
        }
    }

    /**
     * @param isUseExternalMedia
     */
    @Override
    public void changeMediaSource(boolean isUseExternalMedia) {
        try {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "changeMediaSource():" + isUseExternalMedia);
            if (mUseExternalMedia != isUseExternalMedia) {
                mUseExternalMedia = isUseExternalMedia;
                mAmmSampleAppManager.changeMediaSource(isUseExternalMedia);
                if (mTasksView.isActive()) {
                    mTasksView.setPlayButton(AudioModeHmiContract.MediaControl.STOP);
                }
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in interruptAudio()");
        }
    }

    /**
     * Get Audio mode manager attributes from service.
     */
    @Override
    public void getAudioAttribute() {
        try {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "getAudioAttribute():");
            Bundle audioAttributes = new Bundle();
            String result = null;
            mAmmSampleAppManager.getAudioAttributes(audioAttributes);
            AudioAttributes audio = audioAttributes.getParcelable(RESPONSE_VALUE);
            if (audio != null) {
                result = "Content Type: " + audio.getContentType()
                        + "Flags: " + audio.getFlags()
                        + "Usage: " + audio.getUsage()
                        + "Volume Control Stream: : " + audio.getVolumeControlStream();
            } else {
                result = "Some issue in getting Audio Attributes";
            }

            if (mTasksView.isActive()) {
                mTasksView.setResultTextView(result);
            }
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in getAudioAttribute()");
        }
    }

    /**
     * Change media volume.
     *
     * @param volume volume level
     */
    @Override
    public void onVolumeChange(int volume) {
        try {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "onVolumeChange():" + volume);
            mAmmSampleAppManager.requestChangeVolume(MEDIA_VOL_GROUP, volume);
        } catch (RemoteException e) {
            LogdogSerialExt.d(SAMPLE_BUFFER_ID, TAG, "RemoteException in onVolumeChange()");
        }
    }
}
