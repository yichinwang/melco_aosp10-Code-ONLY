/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;
import android.os.Message;
import android.os.Handler;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

import static org.mockito.Mockito.*;

public class EcuHWSyncStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private WifiConfig mockWifiConfig;

    private EcuHWSyncState mEcuHWSyncState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        mEcuHWSyncState = new EcuHWSyncState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SYNC_ECU_HW_REQUEST() {
        assertTrue(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SYNC_ECU_HW_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_HW_SYNC_INV_DONE() {
        assertTrue(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_HW_SYNC_INV_DONE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI() {
        assertTrue(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED() {
        assertTrue(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI() {
        assertTrue(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        assertTrue(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mEcuHWSyncState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR)));
    }

    @Test
    public void enter() {
        mEcuHWSyncState.enter();
        verify(mockSmmAdapter).sendEventToSmm("D2B_ECU_STARTED");
    }
}
