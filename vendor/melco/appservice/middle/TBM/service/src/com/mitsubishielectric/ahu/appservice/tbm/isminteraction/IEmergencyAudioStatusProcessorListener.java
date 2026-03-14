/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;

public interface IEmergencyAudioStatusProcessorListener {

    void onEmergencyAudioStatusChanged(EmergencyAudioStatus emergencyAudioStatus);
}
