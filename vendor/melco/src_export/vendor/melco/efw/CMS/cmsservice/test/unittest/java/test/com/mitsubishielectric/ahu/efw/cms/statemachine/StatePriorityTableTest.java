/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.CONNECTED_USB;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_BT_PHONE;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_BT_PHONE_WITH_IPOD;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_BT_PHONE_WITH_USB;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_CARPLAY;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_IPOD;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_MTP;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class StatePriorityTableTest {
    static final TransitionState[][] mTransitionTable = {
            {CONNECTED_USB, STARTED_IPOD},
            {STARTED_CARPLAY, STARTED_BT_PHONE},
            {STARTED_BT_PHONE_WITH_USB, STARTED_BT_PHONE_WITH_IPOD},
    };

    static final List<TransitionState> mRowMap = Arrays.asList(CONNECTED_USB, STARTED_IPOD);
    static final List<TransitionState> mColumnMap = Arrays.asList(CONNECTED_USB, STARTED_MTP,
            STARTED_BT_PHONE_WITH_USB);

    @Test
    public void testGetPriorState() {
        StatePriorityTable table = new StatePriorityTable(mTransitionTable, mRowMap, mColumnMap);
        String result = table.getPriorState(CONNECTED_USB.name(), STARTED_MTP.name());
        Assert.assertEquals(STARTED_IPOD.name(), result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetPriorStateInvalidStates() {
        StatePriorityTable table = new StatePriorityTable(mTransitionTable, mRowMap, mColumnMap);
        table.getPriorState("", "");
    }

}
