/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.AUDIO_EX_ENT;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.AUDIO_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.AUDIO_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAudioModeNotificationProcessor;
import java.io.InvalidObjectException;

public class AudioModeNotificationReceiver extends AbstractNotificationReceiver {
    private final IAudioModeNotificationProcessor mProcessor;

    public AudioModeNotificationReceiver(IAudioModeNotificationProcessor processor) {
        mProcessor = processor;
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        int value = data[InterCpuMessageIndexes.AUDIO_MODE_INDEX];
        EAudioMode audioMode;
        switch (value) {
            case AUDIO_OFF:
                audioMode = EAudioMode.Off;
                break;
            case AUDIO_EX_ENT:
                audioMode = EAudioMode.OnExEnt;
                break;
            case AUDIO_ON:
                audioMode = EAudioMode.On;
                break;
            default:
                throw new InvalidObjectException(
                        "ISM. AudioModeNotificationReceiver. "
                                + "Incorrect CPU command data: "
                                + value);
        }

        mProcessor.onAudioModeNotification(audioMode);
    }
}
