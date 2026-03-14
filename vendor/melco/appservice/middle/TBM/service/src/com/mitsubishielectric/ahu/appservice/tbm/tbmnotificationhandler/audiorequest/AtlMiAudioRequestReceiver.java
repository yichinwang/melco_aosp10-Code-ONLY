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

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMARR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Implementation of AudioRequestReceiver for AltMi architecture.
 * Command is: STATUS_TBM.AudioRequest (0 = Not_Active, 1 = Active)
 *
 * Cmd = 40h SubCMD = 81h (please refer to STATUS_TBM message)
 * Bit number is 1 (if starting counting from 1)
 */
public final class AtlMiAudioRequestReceiver implements ICpuNotificationReceiver {
    private final static int AUDIO_REQUEST_POSITION = 0;
    private final ICpuCommandValidator mValidator;
    private final IAudioRequestProcessor mListener;

    public AtlMiAudioRequestReceiver(IAudioRequestProcessor listener, ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM.AtlMiAudioRequestReceiver " +
                                           "IAudioRequestProcessor argument can't be null");
        mValidator = Objects.requireNonNull(validator, "TBM.AtlMiAudioRequestReceiver " +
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
            MLog.w(TBM_FUNCTION_ID, AMARR_INVALID_COMMAND);
        }
    }
}
