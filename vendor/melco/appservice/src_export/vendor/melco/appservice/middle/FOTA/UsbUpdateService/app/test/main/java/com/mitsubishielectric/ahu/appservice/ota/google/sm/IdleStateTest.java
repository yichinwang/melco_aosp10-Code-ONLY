/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Message;
import android.os.Handler;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

public class IdleStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;

    private IdleState mIdleState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(Mockito.mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, Object obj) {
        return Message.obtain(Mockito.mock(Handler.class), message.val, obj);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mIdleState = new IdleState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED() {
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SERVICE_ON_MEDIA_UNMOUNTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_PRECONDITION_CHECK_UPDATE_ALLOWED() {
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_PRECONDITION_CHECK_UPDATE_ALLOWED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED() {
        Mockito.when(mockOuterFacade.getConditionChecker()).thenReturn(Mockito.mock(ConditionChecker.class));
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SERVICE_ON_MEDIA_MOUNTED, "some string")));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_VCPU_IS_UNPACKED)));
    }
}
