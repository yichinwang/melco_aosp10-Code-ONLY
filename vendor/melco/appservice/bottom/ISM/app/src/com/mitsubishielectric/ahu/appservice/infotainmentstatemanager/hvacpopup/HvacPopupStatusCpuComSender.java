/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HVAC_SENDER_RECEIVED_NEW_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class is responsible for sending notification to V-CPU about HVAC popup status changing */
public final class HvacPopupStatusCpuComSender implements IHvacPopupStatusProcessorListener {
    private final ICpuCommandFactory mCpuCommandFactory;
    private final ICpuComSender mCpuCommandSender;

    public HvacPopupStatusCpuComSender(ICpuCommandFactory factory, ICpuComSender sender) {
        mCpuCommandFactory =
                Objects.requireNonNull(
                        factory,
                        "ISM. "
                                + "HvacPopupStatusCpuComSender. ICpuCommandFactory should not be null.");
        mCpuCommandSender =
                Objects.requireNonNull(
                        sender,
                        "ISM. "
                                + "HvacPopupStatusCpuComSender. ICpuCommandSender should not be null.");
    }

    @Override
    public void hvacPopupStatusNotification(EHvacPopupStatus status) {
        MLog.i(ISM_FUNCTION_ID, HVAC_SENDER_RECEIVED_NEW_STATUS, status.toString());
        mCpuCommandSender.sendCommand(mCpuCommandFactory.createHvacPopupStatusCommand(status));
    }
}
