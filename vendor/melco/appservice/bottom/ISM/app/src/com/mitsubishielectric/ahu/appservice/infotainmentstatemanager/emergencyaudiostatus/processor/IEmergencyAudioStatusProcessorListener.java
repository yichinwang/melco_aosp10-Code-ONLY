/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;

/**
 * This interface is responsible for notification internal listeners about Emergency Audio Status
 * changes
 */
public interface IEmergencyAudioStatusProcessorListener {
    /**
     * onStateChanged() allows to notify status to internal listeners
     *
     * @param status EmergencyAudioStatus
     */
    void onStateChanged(EmergencyAudioStatus status);
}
