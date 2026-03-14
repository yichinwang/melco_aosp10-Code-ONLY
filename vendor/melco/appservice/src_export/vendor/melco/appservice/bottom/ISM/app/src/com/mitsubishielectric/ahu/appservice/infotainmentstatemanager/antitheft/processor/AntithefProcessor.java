/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.AP_ANTITHEFT_AUDIO_SETTINGS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.AP_SYSTEM_STATE_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAudioModeNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/** Interact with IAudioModeProcessorListener for change audio state depending on AntitheftState */
public final class AntithefProcessor
        implements IAntitheftProcessorListener, ISystemStateProcessorListener {
    private final IAudioModeNotificationProcessor mAudioModeNotificationProcessor;
    private final IAntitheftHMI mAntitheftHMI;
    private ESystemState mESystemState = ESystemState.UNKNOWN;

    public AntithefProcessor(
            IAudioModeNotificationProcessor audioModeNotificationProcessor,
            IAntitheftHMI antitheftHMI) {
        if (null == audioModeNotificationProcessor) {
            throw new IllegalArgumentException(
                    "AntithefProcessor. IAudioModeProcessorListener " + "argument is NULL");
        }
        if (null == antitheftHMI) {
            throw new IllegalArgumentException("AntithefProcessor. IAntitheftHMI argument is NULL");
        }
        mAudioModeNotificationProcessor = audioModeNotificationProcessor;
        mAntitheftHMI = antitheftHMI;
    }

    /**
     * onStateChanged performs corresponding actions when system state changes.
     *
     * @param systemState : new system state.
     */
    @Override
    public void onStateChanged(ESystemState systemState) {
        if (null != systemState) {
            setSystemState(systemState);
        } else {
            MLog.w(ISM_FUNCTION_ID, AP_SYSTEM_STATE_NULL);
        }
    }

    /**
     * Transmit AntitheftState
     *
     * @param antitheftState AntitheftState (false - OFF; true - ON)
     */
    @Override
    public void onAntitheftStateChanged(boolean antitheftState) {
        if (antitheftState) { // antitheftState is ON
            AntitheftStateON();
        } else { // antitheftState is OFF
            AntitheftStateOFF();
        }
    }

    private void AntitheftStateON() {
        final ESystemState currentSystemState = getSystemState();
        switch (currentSystemState) {
            case FULL: // fall through
            case TIMED:
                mAudioModeNotificationProcessor.onAudioModeNotification(EAudioMode.OnExEnt);
                break;
            default:
                mAudioModeNotificationProcessor.onAudioModeNotification(EAudioMode.Off);
                break;
        }
        mAntitheftHMI.showAntitheftHMI();
        MLog.i(ISM_FUNCTION_ID, AP_ANTITHEFT_AUDIO_SETTINGS, "ON");
    }

    private void AntitheftStateOFF() {
        final ESystemState currentSystemState = getSystemState();
        switch (currentSystemState) {
            case FULL: // fall through
            case TIMED:
                mAudioModeNotificationProcessor.onAudioModeNotification(EAudioMode.On);
                break;
            default:
                mAudioModeNotificationProcessor.onAudioModeNotification(EAudioMode.Off);
                break;
        }
        MLog.i(ISM_FUNCTION_ID, AP_ANTITHEFT_AUDIO_SETTINGS, "OFF");
    }

    private synchronized void setSystemState(ESystemState state) {
        mESystemState = state;
    }

    private synchronized ESystemState getSystemState() {
        return mESystemState;
    }
}
