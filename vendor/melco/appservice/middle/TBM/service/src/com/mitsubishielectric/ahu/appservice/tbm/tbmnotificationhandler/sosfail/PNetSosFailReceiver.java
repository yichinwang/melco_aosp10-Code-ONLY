/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.BaseFailStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;

public final class PNetSosFailReceiver extends BaseFailStatusReceiver {

    private static final int SOS_FAIL_DATA_INDEX = 5;

    private final ISosFailProcessor mSosFailProcessor;

    public PNetSosFailReceiver(ISosFailProcessor listener, ICpuCommandValidator validator) {
        super(validator);
        mSosFailProcessor = listener;
        mDataOffset = SOS_FAIL_DATA_INDEX;
    }

    @Override
    protected void notifyFailProcessor(EFailStatus failStatus) {
        mSosFailProcessor.onSosFail(failStatus);
    }
}
