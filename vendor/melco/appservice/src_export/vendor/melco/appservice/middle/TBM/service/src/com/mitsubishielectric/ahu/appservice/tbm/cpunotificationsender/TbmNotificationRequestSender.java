/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMTNRS_SENDTBMNOTIFICATIONREQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Interact with VCPU to notify about TbmNotificationRequest
 */
public final class TbmNotificationRequestSender implements ITbmNotificationRequestSender {
    private static final int TBM_STATUS_REQUEST_CMD = 0x40;
    private static final int TBM_STATUS_REQUEST_SUBCMD = 0x01;

    /*
     * External dependencies
     */
    private final ICpuComSender mCpuComSender;

    /**
     * @param cpuComSender - using for send CPU command. Should be NotNull
     */
    public TbmNotificationRequestSender(ICpuComSender cpuComSender) {
        mCpuComSender = Objects.requireNonNull(cpuComSender,
            "TBM.TbmNotificationRequestSender: External dependent ICpuNotificationReceiver is null");
    }

    /**
     * Send CPU command to VCPU
     */
    @Override
    public void sendTbmNotificationRequest() {
        MLog.i(TBM_FUNCTION_ID, TBMTNRS_SENDTBMNOTIFICATIONREQUEST);

        mCpuComSender.sendCommand(
                new CpuCommand(TBM_STATUS_REQUEST_CMD, TBM_STATUS_REQUEST_SUBCMD, null));
    }
}
