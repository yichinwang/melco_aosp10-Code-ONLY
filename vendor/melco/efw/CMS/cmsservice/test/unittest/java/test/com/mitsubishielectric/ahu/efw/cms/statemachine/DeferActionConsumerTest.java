/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.DISABLE_HFP_DETECTION;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.SmActionProvider;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class DeferActionConsumerTest extends BaseLogCompareTest {

    private SmActionProvider mSmActionProvider;

    public void testDeferAction() {
        DeviceInformation device = getService().createDevice();
        ActionConsumer deferActionConsumer = new DeferActionConsumer(
                TransitionAction.ACT_DISABLE_HFP_DETECTION.getActionConsumer(0));

        deferActionConsumer.run(mSmActionProvider, createMessage());
        assertFalse(Boolean.parseBoolean(device.getExtraData(DISABLE_HFP_DETECTION)));

        deferActionConsumer.revert(mSmActionProvider, createMessage());
        assertTrue(Boolean.parseBoolean(device.getExtraData(DISABLE_HFP_DETECTION)));
    }

    @NonNull
    private Message createMessage() {
        Message message = new Message();
        message.arg1 = 0;
        return message;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mSmActionProvider = new SmActionProvider(getService(),
                getCallbackManager(),
                getContext());
    }
}
