/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHARR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Implementation of AudioRequestReceiver for AltHi architecture.
 * Command is: TBM_FD_2.USB_Audio (0 = USB_Audio_Off, 1 = USB_Audio_On)
 *
 * Cmd = 40h SubCMD = 83h (please refer to TBM_FD_2 message)
 * Bit number is 27 (if starting counting from 1)
 */
public final class AtlHiAudioRequestReceiver implements ICpuNotificationReceiver {
    private final static int AUDIO_REQUEST_POSITION = 26;
    private final ICpuCommandValidator mValidator;
    private final IAudioRequestProcessor mListener;

    public AtlHiAudioRequestReceiver(IAudioRequestProcessor listener, ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM.AtlHiAudioRequestReceiver " +
                                           "IAudioRequestProcessor argument can't be null");
        mValidator = Objects.requireNonNull(validator, "TBM.AtlHiAudioRequestReceiver " +
                                            "ICpuCommandValidator argument can't be null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            final int bitValue = command.data[AUDIO_REQUEST_POSITION];
            boolean active = false;

            switch (bitValue) {
                case 0x0:
                    active = false;
                    break;
                case 0x1:
                    active = true;
                    break;
                default:
                    break;
            }

            mListener.onAudioRequest(active);
        } else {
            MLog.w(TBM_FUNCTION_ID, AHARR_INVALID_COMMAND);
        }
    }
}
