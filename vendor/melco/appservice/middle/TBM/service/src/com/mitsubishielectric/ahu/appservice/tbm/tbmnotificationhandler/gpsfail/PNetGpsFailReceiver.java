/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.BaseFailStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;

public final class PNetGpsFailReceiver extends BaseFailStatusReceiver {

    private static final int GPS_FAIL_DATA_INDEX = 2;

    private final IGpsFailProcessor mGpsFailProcessor;

    public PNetGpsFailReceiver(IGpsFailProcessor listener, ICpuCommandValidator validator) {
        super(validator);
        mGpsFailProcessor = listener;
        mDataOffset = GPS_FAIL_DATA_INDEX;
    }

    @Override
    protected void notifyFailProcessor(EFailStatus failStatus) {
        mGpsFailProcessor.onGpsFail(failStatus);
    }
}
