/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.SmActionProvider;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class ConditionalActionConsumerTest extends BaseLogCompareTest {

    private SmActionProvider mSmActionProvider;

    public void testConditionalActionConsumerRunReturnsFalse() {
        DeviceInformation info = getService().createDevice();
        String capability2 = TransitionDeviceCapability.findByOrdinal(9).getRepresentation();
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability2));

        ActionConsumer actionConsumer = new ConditionalActionConsumer(
                TransitionAction.ACT_ACTIVE_CAP.getActionConsumer(9),
                TransitionAction.ACT_DISACTIVE_CAP.getActionConsumer(9),
                TransitionAction.ACT_DISACTIVE_CAP.getActionConsumer(9));

        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability2));
        assertFalse(actionConsumer.run(mSmActionProvider, createMessage(-1)));
    }

    public void testConditionalActionConsumerRunIfUnlessActionIsNull() {
        DeviceInformation info = getService().createDevice();
        String capability2 = TransitionDeviceCapability.findByOrdinal(9).getRepresentation();
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability2));

        ActionConsumer actionConsumer = new ConditionalActionConsumer(
                TransitionAction.ACT_ACTIVE_CAP.getActionConsumer(9),
                TransitionAction.ACT_DISACTIVE_CAP.getActionConsumer(9),
                null);

        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability2));
        assertTrue(actionConsumer.run(mSmActionProvider, createMessage(-1)));
    }

    public void testConditionalActionConsumerRevertReturnTrue() {
        DeviceInformation info = getService().createDevice();
        String capability1 = TransitionDeviceCapability.findByOrdinal(9).getRepresentation();
        String capability2 = TransitionDeviceCapability.findByOrdinal(1).getRepresentation();
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability1));
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability2));

        ActionConsumer actionConsumer = new ConditionalActionConsumer(
                TransitionAction.ACT_ACTIVE_CAP.getActionConsumer(9),
                TransitionAction.ACT_DISACTIVE_CAP.getActionConsumer(9),
                TransitionAction.ACT_DISACTIVE_CAP.getActionConsumer(1));

        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability1));
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability2));
        assertTrue(actionConsumer.run(mSmActionProvider, createMessage(info.getId())));
        assertTrue(actionConsumer.revert(mSmActionProvider, createMessage(info.getId())));
    }

    public void testConditionalActionConsumerRevertReturnFalse() {
        DeviceInformation info = getService().createDevice();
        String capability1 = TransitionDeviceCapability.findByOrdinal(9).getRepresentation();
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability1));

        ActionConsumer actionConsumer = new ConditionalActionConsumer(
                TransitionAction.ACT_ACTIVE_CAP.getActionConsumer(9),
                TransitionAction.ACT_DISACTIVE_CAP.getActionConsumer(9),
                TransitionAction.ACT_DISACTIVE_CAP.getActionConsumer(9));

        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability1));
        assertFalse(actionConsumer.revert(mSmActionProvider, createMessage(-1)));
    }

    public void testConditionalActionConsumerRevertIfUnlessActionIsNull() {
        DeviceInformation info = getService().createDevice();
        String capability2 = TransitionDeviceCapability.findByOrdinal(9).getRepresentation();
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability2));

        ActionConsumer actionConsumer = new ConditionalActionConsumer(
                TransitionAction.ACT_ACTIVE_CAP.getActionConsumer(9),
                TransitionAction.ACT_DISACTIVE_CAP.getActionConsumer(9),
                null);

        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(capability2));
        assertTrue(actionConsumer.revert(mSmActionProvider, createMessage(-1)));
    }

    @NonNull
    private Message createMessage(int arg1) {
        Message message = new Message();
        message.arg1 = arg1;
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
