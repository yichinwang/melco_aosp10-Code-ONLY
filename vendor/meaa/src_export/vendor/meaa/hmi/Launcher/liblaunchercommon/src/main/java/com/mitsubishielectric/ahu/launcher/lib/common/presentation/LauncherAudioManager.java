/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Launcher AudioManager wraps AudioMod Manager and
 * encapsulates interaction with it.
 */
public final class LauncherAudioManager {
    private static final String TAG = LauncherAudioManager.class.getSimpleName();
    private static LauncherAudioManager sInstance;
    private AudioModeManager sAudioModeManager;
    private AtomicBoolean mIsTouchBeepEnabled = new AtomicBoolean(true);

    private LauncherAudioManager() { }

    public synchronized static LauncherAudioManager getInstance() {
        if (sInstance == null) {
            sInstance = new LauncherAudioManager();
        }
        return sInstance;
    }

    public void init(AudioModeManager audioModeManager) {
        sAudioModeManager = audioModeManager;
        GLog.d(TAG, "init: " + audioModeManager);
    }

    public void playRejectionTone() {
        if (sAudioModeManager != null) {
            GLog.d(TAG, "play rejection tone. mIsTouchBeepEnabled:" + mIsTouchBeepEnabled.get());
            if (mIsTouchBeepEnabled.get()) {
                sAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
            }
        }
    }

    public void playRejectionToneForced() {
        if (sAudioModeManager != null) {
            GLog.d(TAG, "play rejection tone forced");
            sAudioModeManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        }
    }

    public void setTouchBeepEnabled(boolean isEnabled) {
        mIsTouchBeepEnabled.set(isEnabled);
    }
}
