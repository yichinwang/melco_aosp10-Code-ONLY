/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.VATRS_NOT_SEND_ENG_MODE_REQUEST;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IBootDaemonStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IVcpuActivationTypeProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/** This class is responsible for sending V-CPU activation type request */
public final class VcpuActivationTypeRequestSender
        implements IBootDaemonStatusProcessorListener, IInteractionStatusNotificationListener {
    private final ICpuComSender mCpuComSender;
    private final ICpuCommandFactory mCpuComFactory;
    private final IVcpuActivationTypeProcessor mVcpuActivationTypeProcessor;
    private final AtomicBoolean mIsInteractionStatusNotificationReceived = new AtomicBoolean(false);

    public VcpuActivationTypeRequestSender(
            ICpuComSender cpuComSender,
            ICpuCommandFactory cpuComFactory,
            IVcpuActivationTypeProcessor vcpuActivationTypeProcessor) {
        mCpuComSender =
                Objects.requireNonNull(
                        cpuComSender,
                        "ISM. VcpuActivationTypeRequestSender: CpuComSender parameter is null");
        mCpuComFactory =
                Objects.requireNonNull(
                        cpuComFactory,
                        "ISM. VcpuActivationTypeRequestSender: CpuComFactory parameter is null");
        mVcpuActivationTypeProcessor =
                Objects.requireNonNull(
                        vcpuActivationTypeProcessor,
                        "ISM. VcpuActivationTypeRequestSender: IVcpuActivationTypeProcessor parameter is null");
    }

    @Override
    public void bootDaemonFinished(EScreenProgress screenProgress) {
        if (!mIsInteractionStatusNotificationReceived.get()) {
            mVcpuActivationTypeProcessor.allowVcpuActivationTypeNotification();
            CpuCommand cpuCmd = mCpuComFactory.createVcpuActivationTypeCommand();
            mCpuComSender.sendCommand(cpuCmd);
        } else {
            MLog.i(ISM_FUNCTION_ID, VATRS_NOT_SEND_ENG_MODE_REQUEST);
        }
    }

    @Override
    public void onInteractionStatusNotification() {
        mIsInteractionStatusNotificationReceived.set(true);
    }
}
