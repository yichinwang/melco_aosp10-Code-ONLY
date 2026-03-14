/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest;

/**
 * This interface is intended to be used for receiving audio requests for ECall from V-CPU
 */
public interface IAudioRequestProcessor {
    /**
     * An event for audio request
     * @param active
     */
    void onAudioRequest(boolean active);
}
