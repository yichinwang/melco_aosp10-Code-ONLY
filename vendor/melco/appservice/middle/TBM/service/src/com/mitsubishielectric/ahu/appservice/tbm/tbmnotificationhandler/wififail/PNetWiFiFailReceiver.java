/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.BaseFailStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;

public final class PNetWiFiFailReceiver extends BaseFailStatusReceiver {

    private static final int WIFI_FAIL_DATA_INDEX = 8;

    private final IWiFiFailProcessor mWiFiFailProcessor;

    public PNetWiFiFailReceiver(IWiFiFailProcessor listener, ICpuCommandValidator validator) {
        super(validator);
        mWiFiFailProcessor = listener;
        mDataOffset = WIFI_FAIL_DATA_INDEX;
    }

    @Override
    protected void notifyFailProcessor(EFailStatus failStatus) {
        mWiFiFailProcessor.onWiFiFail(failStatus);
    }
}
