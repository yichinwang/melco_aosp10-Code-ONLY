/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.pwroffconfirm.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SPOP_ON_SYS_PWR_OFF_RES;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemPowerOffPopupProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SystemPowerOffPopupProcessor implements ISystemPowerOffPopupProcessor {

    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuCommandFactory;
    private final List<ISystemPowerOffPopupProcessorListener> mListeners = new ArrayList<>();

    public SystemPowerOffPopupProcessor(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        Objects.requireNonNull(
                cpuComSender, "ISM. SystemPowerOffPopupProcessor. " + "CpuComSender is null");
        Objects.requireNonNull(
                cpuCommandFactory,
                "ISM. SystemPowerOffPopupProcessor." + " CpuCommFactory is null");
        mCpuComSender = cpuComSender;
        mCpuCommandFactory = cpuCommandFactory;
    }

    public void addListener(ISystemPowerOffPopupProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "SystemPowerOffPopupProcessor(): "
                                + "ISystemPowerOffPopupProcessorListener is NULL."));
    }

    @Override
    public void onSystemPowerOffPopupResult(EPowerOffState powerOffState) {
        MLog.i(ISM_FUNCTION_ID, SPOP_ON_SYS_PWR_OFF_RES, powerOffState.toString());
        for (ISystemPowerOffPopupProcessorListener listener : mListeners) {
            listener.onSystemPowerOffPopupResultChanged(powerOffState);
        }
        mCpuComSender.sendCommand(mCpuCommandFactory.createPowerOffStateCommand(powerOffState));
    }
}
