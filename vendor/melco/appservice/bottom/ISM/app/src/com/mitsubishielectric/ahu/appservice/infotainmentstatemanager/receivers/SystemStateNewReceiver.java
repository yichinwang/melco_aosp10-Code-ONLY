/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ANR_USER_SYSTEM_MISMATCH;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateNewNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SystemStateNewReceiver extends AbstractNotificationReceiver {
    private static final List<ESystemState> USER_ON_SYSTEM_STATES =
            new ArrayList<>(
                    Arrays.asList(ESystemState.FULL, ESystemState.BENCH, ESystemState.TIMED));

    private final ISystemStateNewNotificationProcessor mProcessor;

    public SystemStateNewReceiver(ISystemStateNewNotificationProcessor processor) {
        mProcessor = processor;
    }

    @Override
    protected void notifyProcessor(byte[] data) throws InvalidObjectException {
        int value = data[InterCpuMessageIndexes.SYSTEM_STATE_INDEX];

        ESystemState state;

        try {
            state = ESystemState.fromInt(value);
        } catch (IllegalArgumentException e) {
            throw new InvalidObjectException(
                    "ISM. SystemStateNewReceiver. " + "Incorrect CPU command data: " + value);
        }

        validateUserStatus(state, data[InterCpuMessageIndexes.USER_MODE_INDEX]);
        mProcessor.onSystemStateNewNotification(state);
    }

    private void validateUserStatus(ESystemState systemState, int userStatus) {
        boolean userOn = userStatus == USER_ON;

        if (userOn != USER_ON_SYSTEM_STATES.contains(systemState)) {
            MLog.w(
                    ISM_FUNCTION_ID,
                    ANR_USER_SYSTEM_MISMATCH,
                    "User status: "
                            + Boolean.toString(userOn)
                            + ", system state: "
                            + systemState.toString());
        }
    }
}
