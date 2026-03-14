/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CPUS_REGISTER_LISTENERS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CPUS_SEND_INT_CMD_VCPU;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CPUS_UNREGISTER_LISTENERS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class CpuCommSubscription {

    private final ICpuComSubscription mCpuComSubscription;
    private final ICpuComSender mCpuComSender;
    private final CpuCommandAbstractHandler mCommandHandler;
    private final ICpuCommandFactory mCpuCommandFactory;

    public CpuCommSubscription(
            CpuCommandAbstractHandler listener,
            ICpuComSubscription cpuComSubscription,
            ICpuComSender cpuComSender,
            ICpuCommandFactory cpuCommandFactory) {
        mCommandHandler = listener;
        mCpuComSubscription = cpuComSubscription;
        mCpuComSender = cpuComSender;
        mCpuCommandFactory = cpuCommandFactory;
    }

    public void sendInteractionRequest() {
        MLog.i(ISM_FUNCTION_ID, CPUS_SEND_INT_CMD_VCPU);

        CpuCommand cpuCmd = mCpuCommandFactory.createInteractionRequestCommand();

        mCpuComSender.sendCommand(cpuCmd);
    }

    public void registerListeners() {
        MLog.i(ISM_FUNCTION_ID, CPUS_REGISTER_LISTENERS);
        mCpuComSubscription.subscribeListenerCommandList(
                mCommandHandler.getSubscriptionList(), mCommandHandler);
    }

    public void registerCommands() {
        for (CpuCommand command : mCommandHandler.getRequestList()) {
            mCpuComSender.sendCommand(command);
        }
    }

    public void unregisterCpuCommandCallbacks() {
        MLog.i(ISM_FUNCTION_ID, CPUS_UNREGISTER_LISTENERS);
        for (CpuCommand cpuCommand : mCommandHandler.getSubscriptionList()) {
            mCpuComSubscription.unsubscribeListener(cpuCommand, mCommandHandler);
        }
    }

    public void registerErrorListener() {
        mCpuComSubscription.subscribeErrorListener();
    }

    public void unregisterErrorListener() {
        mCpuComSubscription.unsubscribeErrorListener();
    }
}
