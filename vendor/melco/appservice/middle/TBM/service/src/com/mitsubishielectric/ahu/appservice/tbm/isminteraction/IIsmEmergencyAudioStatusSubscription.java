/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IEmergencyAudioStatusListener;

public interface IIsmEmergencyAudioStatusSubscription {

    void subscribeEmergencyAudioStatus(IEmergencyAudioStatusListener listener);

    void unsubscribeEmergencyAudioStatus(IEmergencyAudioStatusListener listener);
}
