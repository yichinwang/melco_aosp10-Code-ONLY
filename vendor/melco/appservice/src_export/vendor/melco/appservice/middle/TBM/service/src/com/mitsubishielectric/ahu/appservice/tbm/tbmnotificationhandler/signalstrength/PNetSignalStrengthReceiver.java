/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PNET_SIGNAL_STRENGTH_VALIDATION_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class PNetSignalStrengthReceiver implements ICpuNotificationReceiver {

    private static final int SIGNAL_STRENGTH_DATA_INDEX = 6;

    private final ICpuCommandValidator mValidator;
    private final ISignalStrengthProcessor mSignalStrengthProcessor;

    public PNetSignalStrengthReceiver(ISignalStrengthProcessor listener,
            ICpuCommandValidator validator) {
        mSignalStrengthProcessor = listener;
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            int signalStrength = command.data[SIGNAL_STRENGTH_DATA_INDEX];
            mSignalStrengthProcessor.onSignalStrength(ESignalStrength.fromInt(signalStrength));
        } else {
            MLog.w(TBM_FUNCTION_ID, PNET_SIGNAL_STRENGTH_VALIDATION_ERROR);
        }
    }
}
