/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.statemachine;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

import org.junit.Test;
import org.mockito.Mockito;

public class GenericFsmControllerTest {

    private static final int SOME_INT = 10;

    @Test
    public void stateSwitchPerformed() {
        GenericFsmController controller = getController(true);

        assertTrue(controller.handleEvent(SOME_INT));
    }

    @Test
    public void stateSwitchNotPerformed() {
        GenericFsmController controller = getController(false);

        assertFalse(controller.handleEvent(SOME_INT));
    }

    private GenericFsmController getController(boolean switchable) {
        IState state = Mockito.mock(IState.class);
        Mockito.when(state.handleEvent(anyInt(), any(IFsmContext.class),
                any(GenericFsmController.class))).thenReturn(new FsmResponse(state, switchable));

        IFsmContext context = Mockito.mock(IFsmContext.class);
        return new GenericFsmController(state, context);
    }
}