/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package jp.co.omronsoft.openwnnko;

import android.content.Context;
import android.media.AudioManager;
import androidx.annotation.NonNull;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class SoundManager {

    // Align sound effect volume on music volume
    private static final float FX_VOLUME = -1.0f;

    private final SystemSettingsManager mSystemSettingsManager;
    private final SystemSettingsManager.TouchScreenBeepSettingsChangeListener mSilentModeListener;

    private boolean mSilentMode;
    private AudioManager mAudioManager;


    /**
     * Call destroy symmetrically to Constructor creation in order to release related resources
     */
    public SoundManager(@NonNull Context context) {
        mAudioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        mSilentModeListener = isTouchScreenBeepEnabled -> mSilentMode = !isTouchScreenBeepEnabled;
        mSystemSettingsManager = SystemSettingsManager.getInstance(context);
        mSystemSettingsManager.subscribeTouchScreenBeepSettingsChangeListener(mSilentModeListener);
    }

    /**
     * Call destroy symmetrically to Constructor creation in order to release related resources
     */
    public void destroy() {
        mSystemSettingsManager.unsubscribeTouchScreenBeepSettingsChangeListener(mSilentModeListener);
        mAudioManager = null;
    }


    public void playKeyDown() {
        if (mSilentMode) {
            return;
        }
        int sound = AudioManager.FX_KEYPRESS_STANDARD;
        mAudioManager.playSoundEffect(sound, FX_VOLUME);
    }

    public void playKeyError() {
        if (mSilentMode) {
            return;
        }
        int sound = AudioManager.FX_KEYPRESS_INVALID;
        mAudioManager.playSoundEffect(sound, FX_VOLUME);
    }
}
