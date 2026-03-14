/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;

public interface IAudioModeSubscription {
    /**
     * subscribe given listener for Audio Mode updates and notify current Audio mode
     *
     * @param listener listener containing callback
     */
    void subscribeAudioMode(IAudioModeChangeListener listener);

    /**
     * subscribe given listener for Audio Mode updates without notifying current Audio mode
     *
     * @param listener listener containing callback
     */
    void subscribeAudioModeWoNotification(IAudioModeChangeListener listener);

    /**
     * unsubscribe given listener for Audio Mode updates
     *
     * @param listener listener containing callback
     */
    void unsubscribeAudioMode(IAudioModeChangeListener listener);

    /**
     * Returns current Audio mode state
     *
     * @return EAudioMode
     */
    EAudioMode getAudioMode();
}
