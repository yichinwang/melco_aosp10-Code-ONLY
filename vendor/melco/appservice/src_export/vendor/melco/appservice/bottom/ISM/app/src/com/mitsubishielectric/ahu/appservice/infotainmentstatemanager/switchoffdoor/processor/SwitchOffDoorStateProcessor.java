/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.switchoffdoor.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SODS_NOTIF_STATE_OK;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffDoorMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISwitchOffDoorStateProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** This class starts notification process for door state change and issues VCPU commands upon it */
public final class SwitchOffDoorStateProcessor implements ISwitchOffDoorStateProcessor {
    private final ICpuComSender mcpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;
    private final List<ISwitchOffDoorStateProcessorListener> mCallStateListeners =
            new ArrayList<>();

    public SwitchOffDoorStateProcessor(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        if (null == cpuComSender) {
            throw new IllegalArgumentException(
                    "SwitchOffDoorStateProcessor. " + "ICpuComSender argument is NULL");
        }
        if (null == cpuCommandFactory) {
            throw new IllegalArgumentException(
                    "SwitchOffDoorStateProcessor. " + "ICpuCommandFactory argument is NULL");
        }
        this.mcpuComSender = cpuComSender;
        this.mCpuCommandFactory = cpuCommandFactory;
    }

    public void addListener(ISwitchOffDoorStateProcessorListener listener) {
        mCallStateListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "SwitchOffDoorStateProcessor(): "
                                + "ISwitchOffDoorStateProcessorListener is NULL."));
    }

    /**
     * Notify listeners about state change
     *
     * @param callState state that changed to
     */
    @Override
    public void onSwitchOffDoorStateNotification(ESwitchOffDoorMode callState) {
        if (ESwitchOffDoorMode.UNKNOWN == callState) {
            throw new IllegalArgumentException(
                    "onSwitchOffDoorStateNotification. You "
                            + "can't change state to ESwitchOffDoorMode.UNKNOWN");
        }
        for (ISwitchOffDoorStateProcessorListener listener : mCallStateListeners) {
            listener.onSwitchOffDoorStateChanged(callState);
        }
        mcpuComSender.sendCommand(mCpuCommandFactory.createSwitchDoorCommand(callState));
        MLog.i(ISM_FUNCTION_ID, SODS_NOTIF_STATE_OK, callState.toString());
    }
}
