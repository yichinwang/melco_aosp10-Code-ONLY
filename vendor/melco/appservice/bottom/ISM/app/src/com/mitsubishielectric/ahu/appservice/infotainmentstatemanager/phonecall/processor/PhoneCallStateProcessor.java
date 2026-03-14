/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PCSP_NOTIF_STATE_OK;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IPhoneCallStateProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class notifies V-CPU about phone call state change */
public class PhoneCallStateProcessor implements IPhoneCallStateProcessor {
    private ICpuComSender mCpuComSender;
    private ICpuCommandFactory mCpuCommandFactory;

    public PhoneCallStateProcessor(
            ICpuComSender cpuComSender, ICpuCommandFactory cpuCommandFactory) {
        mCpuComSender = Objects.requireNonNull(cpuComSender, "CpuComSender is null");
        mCpuCommandFactory = Objects.requireNonNull(cpuCommandFactory, "CpuCommandFactory is null");
    }

    @Override
    public void onPhoneCallStateNotification(EPhoneCallState callState) {
        mCpuComSender.sendCommand(mCpuCommandFactory.createPhoneCallStateCommand(callState));
        MLog.i(ISM_FUNCTION_ID, PCSP_NOTIF_STATE_OK, callState.toString());
    }
}
