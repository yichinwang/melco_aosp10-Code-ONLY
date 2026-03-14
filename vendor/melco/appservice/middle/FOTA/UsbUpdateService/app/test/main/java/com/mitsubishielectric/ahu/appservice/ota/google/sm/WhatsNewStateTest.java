/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Message;
import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

public class WhatsNewStateTest {
    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private WhatsNew mockWhatsNew;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;

    private WhatsNewState mWhatsNewState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(Mockito.mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(mockOuterFacade.getWhatsNew()).thenReturn(mockWhatsNew);
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);

        mWhatsNewState = new WhatsNewState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FINISHED_on_enter() {
        mWhatsNewState.enter();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FINISHED);
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE() {
        assertTrue(mWhatsNewState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mWhatsNewState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_PROGRESS)));
    }

    @Test
    public void enter(){
        when(mockOuterFacade.getWhatsNew()).thenReturn(mockWhatsNew);
        mWhatsNewState.enter();
        verify(mockWhatsNew).read();
    }
}
