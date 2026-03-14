/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class PNetBubFailReceiver implements ICpuNotificationReceiver {

    private static final byte BUB_DEFAULT = -1;
    private static final byte BUB_NO_FAIL = 0;
    private static final byte BUB_MAINTENANCE_FAIL = 1;
    private static final byte BUB_DOWN_FAIL = 2;
    private static final int BUB_FAIL_DATA_INDEX = 0;

    private final IBubFailProcessor mBubFailProcessor;
    private final ICpuCommandValidator mValidator;

    public PNetBubFailReceiver(IBubFailProcessor listener, ICpuCommandValidator validator) {
        mBubFailProcessor = listener;
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            byte bubFailData = command.data[BUB_FAIL_DATA_INDEX];
            EBUBFailStatus bubFailStatus = null;
            switch (bubFailData) {
                case BUB_DEFAULT:
                    bubFailStatus = EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT;
                    break;
                case BUB_NO_FAIL:
                    bubFailStatus = EBUBFailStatus.BUB_FAIL_STATUS_NO_FAIL;
                    break;
                case BUB_MAINTENANCE_FAIL:
                    bubFailStatus = EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL;
                    break;
                case BUB_DOWN_FAIL:
                    bubFailStatus = EBUBFailStatus.BUB_FAIL_STATUS_DOWN_FAIL;
                    break;
                default:
                    break;
            }
            if (bubFailStatus != null) {
                mBubFailProcessor.onBubFail(bubFailStatus);
            }
        }
    }
}
