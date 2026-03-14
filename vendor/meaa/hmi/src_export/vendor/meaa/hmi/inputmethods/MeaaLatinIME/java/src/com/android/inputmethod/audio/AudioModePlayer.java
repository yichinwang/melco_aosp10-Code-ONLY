/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.inputmethod.audio;

import android.content.Context;
import android.media.AudioManager;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class AudioModePlayer {
    private static final AudioModePlayer ourInstance = new AudioModePlayer();
    private AudioManager mAudioManager;
    private Context mContext;

    public static AudioModePlayer getInstance() {
        return ourInstance;
    }

    public void init(Context context) {
        mContext = context;
        if(mAudioManager == null) {
            mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        }
    }

    public void playRejectionTone() {
        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
    }
}
