/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.rb.net.NetworkSelectionManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.OutOfSyncMessageCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class IdleStateTest {
    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private NetworkSelectionManager mockNetworkSelectionManager;
    @Mock private OutOfSyncMessageCounter mockOutOfSyncMessageCounter;

    private IdleState mIdleState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getNetworkSelectionManager()).thenReturn(mockNetworkSelectionManager);
        when(mockOuterFacade.getOutOfSyncMessageCounter()).thenReturn(mockOutOfSyncMessageCounter);

        mIdleState = new IdleState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED() {
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
        verify(mockSmmAdapter).sendEventToSmm("D2B_CLIENT_STARTED");
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
        verify(mockStateMachine).transitionTo(DMStartedState.class);
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_ERROR_UI() {
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_ERROR_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
        verify(mockStateMachine).transitionTo(EcuHWSyncState.class);
    }

    @Test
    public void processMessage_SM_MESSAGE_SERVER_INITIATED_UPDATE() {
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_SERVER_INITIATED_UPDATE)));
        verify(mockStateMachine).transitionTo(DMStartedState.class);
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI() {
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        assertTrue(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mIdleState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR)));
    }

    @Test
    public void enter() {
        mIdleState.enter();
        verify(mockNetworkSelectionManager).selectTBMConnection();
    }
}
