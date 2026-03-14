/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHSS_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is intended to convert V-CPU command parameter "signal strength" into TBM
 * Service's internal format. This class is for Atlantis High CAN architecture.
 */
public final class AtlHiSignalStrengthReceiver implements ICpuNotificationReceiver {
    private final static int SIGNAL_STRENGTH_POSITION = 27;
    private final ICpuCommandValidator mValidator;
    private final ISignalStrengthProcessor mListener;

    public AtlHiSignalStrengthReceiver(ISignalStrengthProcessor listener, ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM." + this.getClass().getSimpleName()
                                           + " " + ISignalStrengthProcessorListener.class.getSimpleName()
                                           + " argument is null");
        mValidator = Objects.requireNonNull(validator, "TBM." + this.getClass().getSimpleName()
                                            + " " + ICpuCommandValidator.class.getSimpleName()
                                            + " argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            final int signalStrength = command.data[SIGNAL_STRENGTH_POSITION];
            mListener.onSignalStrength(ESignalStrength.fromInt(signalStrength));
        } else {
            MLog.w(TBM_FUNCTION_ID, AHSS_INVALID_COMMAND);
        }
    }
}