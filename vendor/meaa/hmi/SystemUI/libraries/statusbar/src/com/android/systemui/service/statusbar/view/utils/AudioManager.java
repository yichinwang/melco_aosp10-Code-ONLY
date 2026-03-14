/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.view.utils;


import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AudioManager implements
        AudioModeManager.OnConfirmationToneStateListener,
        AudioModeManager.OnAudioSourceStateListener,
        AudioModeManager.OnAlertStateListener {

    private static final AudioManager ourInstance = new AudioManager();
    private static final String TAG = AudioManager.class.getSimpleName();
    private AudioModeManager mAudioModeManager;

    private Set<Integer> mConfirmationTones = new ConcurrentSkipListSet<>();
    private AtomicBoolean mNoConfirmationTone = new AtomicBoolean(true);
    private AtomicBoolean mNoAlertTone = new AtomicBoolean(true);
    private AtomicBoolean mNoHighPrioritySource = new AtomicBoolean(true);
    private AtomicBoolean mIsTouchBeepEnabled = new AtomicBoolean(true);

    public static AudioManager getInstance() {
        return ourInstance;
    }

    public void init(AudioModeManager instance) {
        GLog.d(TAG, "AudioManager init:");
        mAudioModeManager = instance;
        mAudioModeManager.registerConfirmationToneEventCallback(this);
        mAudioModeManager.registerAlertEventCallback(this);
        mAudioModeManager.registerOnAudioSourceStateListener(this);

    }

    public void destroy() {
        mAudioModeManager.unregisterConfirmationToneEventCallback(this);
        mAudioModeManager.unregisterAlertEventCallback(this);
        mAudioModeManager.unregisterOnAudioSourceStateListener(this);
    }

    public void playRejectionTone() {
        GLog.d(TAG, "playRejectionTone() called. mIsTouchBeepEnabled:" + mIsTouchBeepEnabled.get());
        if (mIsTouchBeepEnabled.get()) {
            playTone(AudioModeManager.CONFIRMATION_TONE_2);
        }
    }

    public void playRejectionToneForced() {
        GLog.d(TAG, "playRejectionToneForced() called ");
        playTone(AudioModeManager.CONFIRMATION_TONE_2);
    }

    public void playConfirmationTone() {
        GLog.d(TAG, "playConfirmationTone() called. mIsTouchBeepEnabled:" + mIsTouchBeepEnabled.get());
        if (mIsTouchBeepEnabled.get()) {
            playTone(AudioModeManager.CONFIRMATION_TONE_1);
        }
    }

    public void playNotificationTone() {
        GLog.d(TAG, "playNotificationTone() called ");
        playTone(AudioModeManager.CONFIRMATION_TONE_5);
    }

    public void setTouchBeepEnabled(boolean isEnabled) {
        mIsTouchBeepEnabled.set(isEnabled);
    }

    private void playTone(int tone) {
        GLog.d(TAG, "playTone(" + tone + ") called ");
        mConfirmationTones.add(tone);
        playNext();
    }

    private void playNext() {
        if (!canPlay()) {
            return;
        }
        GLog.d(TAG, "playNext() called:  mConfirmationTones = " + mConfirmationTones);
        Iterator<Integer> iter = mConfirmationTones.iterator();
        Integer nextTone = null;
        if (iter.hasNext()) {
            nextTone = iter.next();
            iter.remove();
        }
        if (nextTone != null) {
            mNoConfirmationTone.set(false);
            GLog.d(TAG, "playNext() nextTone: = " + nextTone);
            mAudioModeManager.playConfirmationTone(nextTone);
        }
    }

    @Override
    public void onConfirmationToneChanged(int confirmationToneState) {
        GLog.d(TAG, "onConfirmationToneChanged: " + confirmationToneState);
        boolean noTone = confirmationToneState == AudioModeManager.SYSSOUND_DEACTIVE;
        mNoConfirmationTone.set(noTone);
        playNext();
    }

    @Override
    public void onAudioSourceStateChanged(List<AudioModeManager.AudioSourceStateInfo> list) {
        GLog.d(TAG, "OnAudioSourceStateListener.onAudioSourceStateChanged");
        list.forEach(assi ->
                GLog.d(TAG,
                        "   assi: audioSourceId = " + assi.audioSourceId +
                                " audioSourceState = " + assi.audioSourceState +
                                " audioSourceType = " + assi.audioSourceType +
                                " reason = " + assi.reason +
                                " priorityType = " + assi.priorityType +
                                " isTA = " + assi.isTA

                ));

        mNoHighPrioritySource.set(list
                .stream()
                .noneMatch(info -> info.priorityType < AudioModeManager.PRIORITY_TYPE_ENTERTAINMENT
                        && info.audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY)
        );

        playNext();
    }

    @Override
    public void onAlertChanged(int alertToneState) {
        GLog.d(TAG, "OnAlertStateListener.onAlertChanged: alertToneState = " + alertToneState);
        boolean noTone = alertToneState == AudioModeManager.SYSSOUND_DEACTIVE;
        mNoAlertTone.set(noTone);
        playNext();
    }

    private boolean canPlay() {
        GLog.d(TAG, "canPlay()"
                + " mNoConfirmationTone: " + mNoConfirmationTone.get()
                + " mNoAlertTone: " + mNoAlertTone.get()
                + " mNoHighPrioritySource: " + mNoHighPrioritySource.get());
        return mNoConfirmationTone.get() && mNoHighPrioritySource.get() && mNoAlertTone.get();
    }


}