package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.os.Message;

import com.mitsubishielectric.ahu.efw.cms.statemachine.ActionConsumer;
import com.mitsubishielectric.ahu.efw.cms.statemachine.ISmActionProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StateTransitionTable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionAction;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionIfCondition;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.junit.Test;

public class StateTransitionTableTest extends BaseLogCompareTest {

    @Test
    public void testGetActionForUnsupportedStateOrEvent() {
        checkGetActionExpectedException(-1, TransitionEvent.EV_CONNECT_USB.ordinal());
        checkGetActionExpectedException(TransitionState.DISCONNECTED_ALL.ordinal(), -1);
        checkGetActionExpectedException(-1, -1);

        StateTransitionTable table = getContext().getTransitionTable();
        int evConnectUsb = TransitionEvent.EV_CONNECT_USB.ordinal();
        int eventIndex = table.getEventIndex(evConnectUsb);
        int stDiscAll = TransitionState.DISCONNECTED_ALL.ordinal();
        int stateIndex = table.getStateIndex(stDiscAll);

        int[][] old = table.getTable()[stateIndex][eventIndex];
        table.getTable()[stateIndex][eventIndex] = null;
        checkGetActionExpectedException(stDiscAll, evConnectUsb);
        table.getTable()[stateIndex][eventIndex] = old;
    }

    private void checkGetActionExpectedException(int state, int event) {
        boolean caught = false;
        try {
            getContext().getTransitionTable().getAction(state, event);
        } catch (RuntimeException e) {
            caught = true;
        }
        if (!caught) {
            fail("Exception is excepted");
        }
    }

    @Test
    public void testTableContainsAllPossibleStatesAndEvents() {
        StateTransitionTable table = getContext().getTransitionTable();

        for (TransitionState state: TransitionState.values()) {
            for (TransitionEvent event: TransitionEvent.values()) {
                ActionConsumer action = null;
                try {
                    action = table.getAction(state.ordinal(), event.ordinal());
                } catch (RuntimeException e) {
                    fail("Error is not expected during obtaining action from table for "
                            + "event: " + event + ", state: " + state);
                }
                assertNotNull("Action is not defined for " + "event: " + event + ", state: " + state,
                        action);
            }
        }
    }

    @Test
    public void testTransitionActions() {
        StateTransitionTable table = getContext().getTransitionTable();
        int evConnectUsb = TransitionEvent.EV_CONNECT_USB.ordinal();
        int eventIndex = table.getEventIndex(evConnectUsb);
        int stDiscAll = TransitionState.DISCONNECTED_ALL.ordinal();
        int stateIndex = table.getStateIndex(stDiscAll);
        int[][][] events = table.getTable()[stateIndex];
        // store table
        int[][] old = events[eventIndex];
        // replace table
        events[eventIndex] = new int[4][];
        int[][] cell = events[eventIndex];

        cell[0] = new int[4];
        cell[1] = new int[4];
        cell[2] = new int[4];
        cell[3] = new int[2];

        // if action
        initActIf(cell[0]);
        initActUnless(cell[1]);
        initDefer(cell[2]);
        initAction(cell[3], TransitionAction.ACT_NOP);

        DeviceInformation di = getService().createDevice();
        di.setCapability(DeviceInformation.DeviceCapability.CAP_USB_IPOD);
//        di.setCapability(DeviceInformation.DeviceCapability.CAP_MTP);

        ISmActionProvider actionProvider = mock(ISmActionProvider.class);
        when(actionProvider.nop(anyInt())).thenReturn(true);

        Message msg = Message.obtain();
        msg.obj = di;
        msg.arg1 = di.getId();

        ActionConsumer composite1 = table.getAction(stDiscAll, evConnectUsb);
        assertTrue(composite1.run(actionProvider, msg));
        assertTrue(composite1.revert(actionProvider, msg));

        initAction(cell[3], TransitionAction.ACT_FAIL);
        di.unsetCapability(DeviceInformation.DeviceCapability.CAP_USB_IPOD);
        di.setCapability(DeviceInformation.DeviceCapability.CAP_MTP);

        ActionConsumer composite2 = table.getAction(stDiscAll, evConnectUsb);
        assertFalse(composite2.run(actionProvider, msg));
        assertTrue(composite2.revert(actionProvider, msg));

        initAction(cell[3], TransitionAction.ACT_NOP);
        di.unsetCapability(DeviceInformation.DeviceCapability.CAP_USB_IPOD);
        di.setCapability(DeviceInformation.DeviceCapability.CAP_MTP);

        ActionConsumer composite3 = table.getAction(stDiscAll, evConnectUsb);
        assertTrue(composite3.run(actionProvider, msg));
        assertTrue(composite3.revert(actionProvider, msg));

        // restore table
        events[eventIndex] = old;
    }

    @Test
    public void testExceptionOnAction() {
        StateTransitionTable table = getContext().getTransitionTable();
        int evConnectUsb = TransitionEvent.EV_CONNECT_USB.ordinal();
        int eventIndex = table.getEventIndex(evConnectUsb);
        int stDiscAll = TransitionState.DISCONNECTED_ALL.ordinal();
        int stateIndex = table.getStateIndex(stDiscAll);
        int[][][] events = table.getTable()[stateIndex];
        // store table
        int[][] old = events[eventIndex];

        // replace table
        events[eventIndex] = new int[1][];
        int[][] cell = events[eventIndex];

        cell[0] = new int[4];

        // if action
        initAction(cell[0], TransitionAction.ACT_START_ANDROID_AUTO);

        DeviceInformation di = getService().createDevice();

        ISmActionProvider actionProvider = mock(ISmActionProvider.class);
        doThrow(new RuntimeException("Expected")).when(actionProvider).startAndroidAuto(anyInt());

        Message msg = Message.obtain();
        msg.obj = di;
        msg.arg1 = di.getId();

        ActionConsumer composite1 = table.getAction(stDiscAll, evConnectUsb);
        assertFalse(composite1.run(actionProvider, msg));


        actionProvider = mock(ISmActionProvider.class);
        when(actionProvider.startAndroidAuto(anyInt())).thenReturn(true);
        doThrow(new RuntimeException("Expected")).when(actionProvider).stopAndroidAuto(anyInt());

        ActionConsumer composite2 = table.getAction(stDiscAll, evConnectUsb);
        assertTrue(composite2.run(actionProvider, msg));
        assertFalse(composite2.revert(actionProvider, msg));

        //restore table
        events[eventIndex] = old;
    }

    private void initAction(int[] act, TransitionAction transitionAction) {
        act[0] = transitionAction.ordinal();
        act[1] = -1;
    }

    private void initDefer(int[] actDefer) {
        actDefer[0] = TransitionAction.ACT_DEFER.ordinal();
        actDefer[1] = -1;
        actDefer[2] = TransitionAction.ACT_NOP.ordinal();
        actDefer[3] = -1;
    }

    private void initActIf(int[] actIf) {
        actIf[0] = TransitionAction.ACT_IF.ordinal();
        actIf[1] = TransitionIfCondition.HAS_CAP_IPOD.ordinal();
        actIf[2] = TransitionAction.ACT_NOP.ordinal();
        actIf[3] = -1;
    }

    private void initActUnless(int[] actUnless) {
        actUnless[0] = TransitionAction.ACT_UNLESS.ordinal();
        actUnless[1] = TransitionIfCondition.HAS_CAP_MTP.ordinal();
        actUnless[2] = TransitionAction.ACT_NOP.ordinal();
        actUnless[3] = -1;
    }
}
