/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.ammsamplehmi.presentation.audiomodehmi;

public interface AudioModeHmiContract {

    /**
     * Media player status
     */
    enum MediaControl {
      PLAY,
      PAUSE,
      STOP
    };

    interface View<T extends Presenter> {
        void setPresenter(T presenter);
        boolean isActive();

        void setPlayButton(final MediaControl control);
        void setResultTextView(final String result);
    }

    interface Presenter {
        void playPauseAudio(MediaControl control);
        void interruptAudio(boolean interrupt);
        void changeMediaSource(boolean isUseExternalMedia);
        void getAudioAttribute();
        void onVolumeChange(int volume);
    }
}
