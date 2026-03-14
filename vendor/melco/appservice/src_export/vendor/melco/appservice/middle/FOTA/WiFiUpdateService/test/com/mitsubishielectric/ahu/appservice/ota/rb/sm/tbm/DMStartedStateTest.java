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
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;

import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.TBMFreeUpdateTrigger;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.OutOfSyncMessageCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

public class DMStartedStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private TBMFreeUpdateTrigger mockTBMFreeUpdateTrigger;
    @Mock private IHMINotifier mockIHMINotifier;
    @Mock private WiFiClientManager mockWiFiClientManager;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private OutOfSyncMessageCounter mockOutOfSyncMessageCounter;

    private DMStartedState mDMStartedState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        when(mockOuterFacade.getTBMFreeUpdateTrigger()).thenReturn(mockTBMFreeUpdateTrigger);
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockIHMINotifier);
        when(mockOuterFacade.getWiFiClientManager()).thenReturn(mockWiFiClientManager);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getOutOfSyncMessageCounter()).thenReturn(mockOutOfSyncMessageCounter);

        mDMStartedState = new DMStartedState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void enter() {
        mDMStartedState.enter();
        verify(mockOutOfSyncMessageCounter).resetCount();
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_ERROR_UI() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_ERROR_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_ABORTED_UI() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_ABORTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_COMPLETED_UI() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_COMPLETED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_FLOW_END_UI() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_FLOW_END_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_GET_NEXT_COMP_REQUEST() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_GET_NEXT_COMP_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_INIT_true() {
        when(mockArbiterServiceController.isUsbSystemUpdateStarted()).thenReturn(true);
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_INIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_INIT() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_INIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        assertTrue(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

        @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mDMStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_DEFFER_FOTA_UPDATE_STATE_NOT_AVAILABLE)));
    }
}
