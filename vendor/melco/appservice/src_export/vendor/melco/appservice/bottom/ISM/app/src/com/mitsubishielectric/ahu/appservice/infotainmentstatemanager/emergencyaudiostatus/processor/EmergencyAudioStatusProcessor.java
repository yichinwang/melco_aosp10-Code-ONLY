/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EASP_NEW_A_CALL_INFO_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EASP_NEW_EMERGENCY_AUDIO_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EASP_NEW_E_CALL_INFO_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IEmergencyAudioStatusNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Processes notifications on Emergency Audio Status and calls listeners which implement
 * IEmergencyAudioStatusProcessorListener interface. Implements
 * IEmergencyAudioStatusNotificationProcessor.
 */
public final class EmergencyAudioStatusProcessor
        implements IEmergencyAudioStatusNotificationProcessor {
    private final List<IEmergencyAudioStatusProcessorListener> mListeners = new ArrayList<>();
    private EECallStatus mLastECallStatus = EECallStatus.OFF;
    private EACallStatus mLastACallStatus = EACallStatus.OFF;

    public void addListener(IEmergencyAudioStatusProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "EmergencyAudioStatusProcessor(): IEmergencyAudioStatusProcessorListener is NULL"));
    }

    @Override
    public synchronized void onECallStatusNotification(EECallStatus status) {
        MLog.i(ISM_FUNCTION_ID, EASP_NEW_E_CALL_INFO_STATUS, status.toString());
        mLastECallStatus = status;
        handleEmergencyAudioStatus();
    }

    @Override
    public synchronized void onACallStatusNotification(EACallStatus status) {
        MLog.i(ISM_FUNCTION_ID, EASP_NEW_A_CALL_INFO_STATUS, status.toString());
        mLastACallStatus = status;
        handleEmergencyAudioStatus();
    }

    private void handleEmergencyAudioStatus() {
        if (mLastECallStatus == EECallStatus.PRIVATE_ON || mLastACallStatus == EACallStatus.ON) {
            notifyListeners(EmergencyAudioStatus.ON);
        } else {
            notifyListeners(EmergencyAudioStatus.OFF);
        }
    }

    private void notifyListeners(EmergencyAudioStatus status) {
        MLog.i(ISM_FUNCTION_ID, EASP_NEW_EMERGENCY_AUDIO_STATUS, status.toString());

        for (IEmergencyAudioStatusProcessorListener listener : mListeners) {
            listener.onStateChanged(status);
        }
    }
}
