/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;

public interface IAudioModeProcessorListener {
    void onStateChanged(EAudioMode mode);
}
