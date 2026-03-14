/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PNET_LTE_STATUS_VALIDATION_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.Utils;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class PNetLteStatusReceiver implements ICpuNotificationReceiver {

    private static final int LTE_STATUS_DATA_INDEX = 3;
    private static final ELTEStatus[] PNET_LTE_STATUSES = new ELTEStatus[] {
            ELTEStatus.STATE_LTE_NONE,
            ELTEStatus.STATE_LTE_4G,
            ELTEStatus.STATE_LTE_H_PLUS,
            ELTEStatus.STATE_LTE_H_PLUS,
            ELTEStatus.STATE_LTE_3G,
            ELTEStatus.STATE_LTE_E,
            ELTEStatus.STATE_LTE_2G
    };

    private final ILteStatusProcessor mLteStatusProcessor;
    private final ICpuCommandValidator mValidator;

    public PNetLteStatusReceiver(ILteStatusProcessor listener, ICpuCommandValidator validator) {
        mLteStatusProcessor = listener;
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            byte lteStatusValue = command.data[LTE_STATUS_DATA_INDEX];
            if (Utils.matchesArrayBounds(PNET_LTE_STATUSES, lteStatusValue)) {
                ELTEStatus lteStatus = PNET_LTE_STATUSES[lteStatusValue];
                mLteStatusProcessor.onLteStatus(lteStatus);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, PNET_LTE_STATUS_VALIDATION_ERROR);
        }
    }
}
