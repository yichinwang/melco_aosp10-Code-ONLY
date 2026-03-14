/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.annotation.NonNull;
import android.os.Message;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.SmActionProvider;

import java.util.ArrayList;
import java.util.List;

public class CompositeTransitionActionTest extends BaseLogCompareTest {

    private SmActionProvider mSmActionProvider;

    public void testCompositeTransitionActionRunReturnsFalse() {
        List<ActionConsumer> actions = new ArrayList<>();
        actions.add(TransitionAction.ACT_DISABLE_WIFI_CLIENT_MODE.getActionConsumer(0));
        actions.add(TransitionAction.ACT_NOP.getActionConsumer(0));
        CompositeTransitionAction compositeAction = new CompositeTransitionAction(actions);
        assertFalse(compositeAction.run(mSmActionProvider, createMessage()));
    }

    @NonNull
    private Message createMessage() {
        Message message = new Message();
        message.arg1 = 1;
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
