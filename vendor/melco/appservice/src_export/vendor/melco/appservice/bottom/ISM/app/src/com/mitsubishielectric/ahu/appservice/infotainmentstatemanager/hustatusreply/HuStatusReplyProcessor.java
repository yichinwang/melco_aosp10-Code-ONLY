/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hustatusreply;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HU_STATUS_REPLY_INV_REASON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.HU_STATUS_REPLY_PROC_REASON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EResetReason;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.ILogSnapshotWriter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IHuStatusReplyProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

public final class HuStatusReplyProcessor implements IHuStatusReplyProcessor {
    private final ILogSnapshotWriter mSnapshotWriter;

    public HuStatusReplyProcessor(ILogSnapshotWriter snapshotWriter) {
        this.mSnapshotWriter =
                Objects.requireNonNull(snapshotWriter, "ILogSnapshotWriter " + "is null");
    }

    @Override
    public void processResetReason(EResetReason reason) {
        MLog.i(ISM_FUNCTION_ID, HU_STATUS_REPLY_PROC_REASON, reason.toString());
        try {
            switch (reason) {
                case VCPUReset:
                case HighVoltage:
                case LowVoltage:
                case MainSanity:
                case HUHighTemp:
                case Other:
                    mSnapshotWriter.doSnapshot(EResetReason.getSysTag(reason));
                    break;
            }
        } catch (IllegalArgumentException ex) {
            MLog.i(ISM_FUNCTION_ID, HU_STATUS_REPLY_INV_REASON, reason.toString());
        }
    }
}
