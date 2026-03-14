/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

/**
 * Interface for entity which should perform all interaction with AudioModeManager and AudioMicManager
 * during any call
 */
public interface IAudioModeManagerAdapter {
    /**
     * Request microphone for call
     */
    void requestMic(ECallType callType);

    /**
     * Release previously requested microphone
     */
    void releaseMic(ECallType callType);

    /**
     * Set default volume level [0..38]
     */
    void setDefaultVolume();

    /**
     * Restore volume level to the previous one
     */
    void restoreVolume();

    /**
     * Request audio routing for call
     * @param callType
     */
    void routeAudioForCall(ECallType callType);

    /**
     * Request to return audio routing to its previous state
     * @param callType
     */
    void unrouteAudioForCall(ECallType callType);

    /**
     * Start signal processing for Voice Call.
     */
    void startVoiceCallProcessing();

    /**
     * Set mode for AudioSignalProcessorService on call end
     */
    void stopSignalProcessing();
}
