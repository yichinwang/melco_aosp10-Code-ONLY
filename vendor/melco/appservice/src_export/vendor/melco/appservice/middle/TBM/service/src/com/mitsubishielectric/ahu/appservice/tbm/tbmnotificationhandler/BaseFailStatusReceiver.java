/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public abstract class BaseFailStatusReceiver implements ICpuNotificationReceiver {

    private static final byte FAIL_DEFAULT = -1;
    private static final byte FAIL_NOT_PRESENT = 0;
    private static final byte FAIL_PRESENT = 1;

    protected final ICpuCommandValidator mValidator;
    protected int mDataOffset;

    protected BaseFailStatusReceiver(ICpuCommandValidator validator) {
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            byte failData = command.data[mDataOffset];
            EFailStatus failStatus = null;
            switch (failData) {
                case FAIL_DEFAULT:
                    failStatus = EFailStatus.DEFAULT;
                    break;
                case FAIL_NOT_PRESENT:
                    failStatus = EFailStatus.FAIL_STATUS_NOT_PRESENT;
                    break;
                case FAIL_PRESENT:
                    failStatus = EFailStatus.FAIL_STATUS_PRESENT;
                    break;
                default:
                    break;
            }
            if (failStatus != null) {
                notifyFailProcessor(failStatus);
            }
        }
    }

    protected abstract void notifyFailProcessor(EFailStatus failStatus);
}
