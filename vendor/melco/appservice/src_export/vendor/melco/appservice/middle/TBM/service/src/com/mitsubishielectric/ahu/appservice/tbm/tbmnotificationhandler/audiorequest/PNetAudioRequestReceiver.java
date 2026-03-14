/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PNET_AUDIO_REQUEST_VALIDATION_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class PNetAudioRequestReceiver implements ICpuNotificationReceiver {

    private static final byte AUDIO_OFF = 0;
    private static final byte AUDIO_ON = 1;
    private static final int AUDIO_REQUEST_DATA_INDEX = 2;

    private final IAudioRequestProcessor mAudioRequestProcessor;
    private final ICpuCommandValidator mValidator;

    public PNetAudioRequestReceiver(IAudioRequestProcessor listener,
            ICpuCommandValidator validator) {
        mAudioRequestProcessor = listener;
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            byte audioRequestValue = command.data[AUDIO_REQUEST_DATA_INDEX];
            switch (audioRequestValue) {
                case AUDIO_OFF:
                    mAudioRequestProcessor.onAudioRequest(false);
                    break;
                case AUDIO_ON:
                    mAudioRequestProcessor.onAudioRequest(true);
                    break;
                default:
                    break;
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, PNET_AUDIO_REQUEST_VALIDATION_ERROR);
        }
    }
}
