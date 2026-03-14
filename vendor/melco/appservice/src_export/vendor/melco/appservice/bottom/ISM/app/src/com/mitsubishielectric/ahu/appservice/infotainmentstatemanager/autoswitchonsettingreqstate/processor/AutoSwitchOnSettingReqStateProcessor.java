/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.autoswitchonsettingreqstate.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASOSR_NOTIF_STATE_OK;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAutoSwitchOnSettingReqStateProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * This class starts notification process for AutoSwitchOnSettingReqStateProcessor change and issues
 * VCPU commands upon it
 */
public final class AutoSwitchOnSettingReqStateProcessor
        implements IAutoSwitchOnSettingReqStateProcessor {
    private final ICpuComSender mcpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;
    private final List<IAutoSwitchOnSettingReqStateProcessorListener> mCallStateListeners =
            new ArrayList<>();

    public AutoSwitchOnSettingReqStateProcessor(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        if (null == cpuComSender) {
            throw new IllegalArgumentException(
                    "AutoSwitchOnSettingReqStateProcessor. " + "ICpuComSender argument is NULL");
        }
        if (null == cpuCommandFactory) {
            throw new IllegalArgumentException(
                    "AutoSwitchOnSettingReqStateProcessor. "
                            + "ICpuCommandFactory argument is NULL");
        }
        this.mcpuComSender = cpuComSender;
        this.mCpuCommandFactory = cpuCommandFactory;
    }

    public void addListener(IAutoSwitchOnSettingReqStateProcessorListener listener) {
        mCallStateListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "AutoSwitchOnSettingReqStateProcessor(): "
                                + "IAutoSwitchOnSettingReqStateProcessorListener is NULL."));
    }

    /**
     * Notify listeners about state change
     *
     * @param callState state that changed to
     */
    @Override
    public void onAutoSwitchOnSettingReqStateNotification(EAutoSwitchOnMode callState) {
        if (EAutoSwitchOnMode.UNKNOWN == callState) {
            throw new IllegalArgumentException(
                    "onAutoSwitchOnSettingReqStateNotification. You "
                            + "can't change state to EAutoSwitchOnMode.UNKNOWN");
        }
        for (IAutoSwitchOnSettingReqStateProcessorListener listener : mCallStateListeners) {
            listener.onAutoSwitchOnSettingReqStateChanged(callState);
        }
        mcpuComSender.sendCommand(mCpuCommandFactory.createAutoSwitchOnCommand(callState));
        MLog.i(ISM_FUNCTION_ID, ASOSR_NOTIF_STATE_OK, callState.toString());
    }
}
