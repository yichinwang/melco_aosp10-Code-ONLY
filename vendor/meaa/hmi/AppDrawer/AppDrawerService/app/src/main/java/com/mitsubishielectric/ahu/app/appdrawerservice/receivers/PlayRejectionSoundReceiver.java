/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AudioManager;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public final class PlayRejectionSoundReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        AudioManager.getInstance().playRejectionTone(PlayRejectionSoundReceiver.class.getSimpleName());
    }
}
