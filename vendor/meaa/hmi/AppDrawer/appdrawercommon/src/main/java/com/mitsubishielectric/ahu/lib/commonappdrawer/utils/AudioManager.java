/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.utils;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */
public class AudioManager {
    private static final AudioManager ourInstance = new AudioManager();
    private static final String TAG = AudioManager.class.getSimpleName();
    private AudioModeManager mAudioModeManager;
    private AtomicBoolean mIsTouchBeepEnabled = new AtomicBoolean(true);

    public static AudioManager getInstance() {
        return ourInstance;
    }

    public void init(AudioModeManager instance) {
        mAudioModeManager = instance;
    }

    public void playRejectionToneForced(String caller) {
        GLog.d(TAG, "playRejectionToneForced() called from " + caller);
        mAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
    }

    public void playRejectionTone(String caller) {
        GLog.d(TAG, "playRejectionTone() called from " + caller + "mIsTouchBeepEnabled:"
                + mIsTouchBeepEnabled.get());
        if (mIsTouchBeepEnabled.get()) {
            mAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        }
    }

    public void playConfirmationTone(String caller) {
        GLog.d(TAG, "playConfirmationTone() called from " + caller + "mIsTouchBeepEnabled:"
                + mIsTouchBeepEnabled.get());
        if (mIsTouchBeepEnabled.get()) {
            mAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_1);
        }
    }

    public void setTouchBeepEnabled(boolean isEnabled) {
        mIsTouchBeepEnabled.set(isEnabled);
    }
}