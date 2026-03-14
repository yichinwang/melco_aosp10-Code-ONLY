/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest;

/**
 * Interface for receiving audio requests from V-CPU during ECall
 */
public interface IAudioRequestProcessorListener {
    /**
     * Audio request event
     * @param active whether request is active or not
     */
    public void onAudioRequest(boolean active);
}
