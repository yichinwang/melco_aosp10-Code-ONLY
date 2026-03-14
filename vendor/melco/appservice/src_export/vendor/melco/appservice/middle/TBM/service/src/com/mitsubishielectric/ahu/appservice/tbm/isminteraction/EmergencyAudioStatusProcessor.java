/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.EASP_EMERGENCY_AUDIO_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IEmergencyAudioStatusListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;

public final class EmergencyAudioStatusProcessor extends IEmergencyAudioStatusListener.Stub {

    private final List<IEmergencyAudioStatusProcessorListener> mListeners;
    private EmergencyAudioStatus mEmergencyAudioStatus;

    public EmergencyAudioStatusProcessor(List<IEmergencyAudioStatusProcessorListener> listeners) {
        mListeners = new ArrayList<>(listeners);
    }

    @Override
    public void onEmergencyAudioStatusChanged(EmergencyAudioStatus emergencyAudioStatus) {
        if (emergencyAudioStatus != mEmergencyAudioStatus) {
            MLog.i(TBM_FUNCTION_ID, EASP_EMERGENCY_AUDIO_STATUS, emergencyAudioStatus.toString());
            mEmergencyAudioStatus = emergencyAudioStatus;
            for (IEmergencyAudioStatusProcessorListener listener : mListeners) {
                listener.onEmergencyAudioStatusChanged(emergencyAudioStatus);
            }
        }
    }
}
