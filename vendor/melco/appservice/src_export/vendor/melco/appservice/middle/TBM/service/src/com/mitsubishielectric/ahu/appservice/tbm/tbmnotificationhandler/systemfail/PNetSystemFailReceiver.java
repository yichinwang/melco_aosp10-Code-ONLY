/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.BaseFailStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;

public final class PNetSystemFailReceiver extends BaseFailStatusReceiver {

    private static final int SYSTEM_FAIL_DATA_INDEX = 7;

    private final ISystemFailProcessor mSystemFailProcessor;

    public PNetSystemFailReceiver(ISystemFailProcessor listener, ICpuCommandValidator validator) {
        super(validator);
        mSystemFailProcessor = listener;
        mDataOffset = SYSTEM_FAIL_DATA_INDEX;
    }

    @Override
    protected void notifyFailProcessor(EFailStatus failStatus) {
        mSystemFailProcessor.onSystemFail(failStatus);
    }
}
