/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ARP_NEW_AUDIO_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ARP_SUBSCRIBE_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ARR_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Audio requests processor implementation. It's responsibility is to provide internal
 * subscription for audio requests from V-CPU
 */
public final class AudioRequestProcessor implements IAudioRequestProcessor {

    private List<IAudioRequestProcessorListener> mListeners = new ArrayList<>();
    private boolean mActive;

    @Override
    public void onAudioRequest(boolean active) {
        if (active != mActive) {
            MLog.i(TBM_FUNCTION_ID, ARP_NEW_AUDIO_REQUEST, Boolean.toString(active));
            for (IAudioRequestProcessorListener listener : mListeners) {
                listener.onAudioRequest(active);
            }
            mActive = active;
        }
    }

    /**
     * Subscribe to get notified when audio request happens
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(IAudioRequestProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM." + this.getClass().getSimpleName()
                               + ": callback provided in subscription method is null");
        MLog.i(TBM_FUNCTION_ID, ARP_SUBSCRIBE_LISTENER, listener.getClass().getSimpleName());
        if (!mListeners.contains(listener)) {
            mListeners.add(listener);
            listener.onAudioRequest(mActive);
        } else {
            MLog.w(TBM_FUNCTION_ID, ARR_CONTAINS_THIS_LISTENER);
        }
    }
}
