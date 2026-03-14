/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Message;
import android.os.Handler;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.ConditionChecker;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.DoorStateHandler;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.PersistUpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

import org.mockito.Mockito;

public class PostponedStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private UpdateStateManager mockUpdateStateManager;
    @Mock private ConditionChecker mockConditionChecker;
    @Mock private IHMINotifier mockIHMINotifier;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private ISMAdapter mockIsmAdapter;
    @Mock private DoorStateHandler mockDoorStateHandler;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private PersistUpdateScheduler mockPersistUpdateScheduler;
    @Mock private BatteryHelper mockBatteryHelper;

    private PostponedState mPostponedState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(Mockito.mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(mockOuterFacade.getConditionChecker()).thenReturn(mockConditionChecker);
        Mockito.when(mockOuterFacade.getUpdateStateManager()).thenReturn(mockUpdateStateManager);
        Mockito.when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        Mockito.when(mockOuterFacade.getIsmAdapter()).thenReturn(mockIsmAdapter);
        Mockito.when(mockOuterFacade.getHMINotifier()).thenReturn(mockIHMINotifier);
        when(mockOuterFacade.getDoorStateHandler()).thenReturn(mockDoorStateHandler);
        when(mockOuterFacade.getPersistUpdateScheduler()).thenReturn(mockPersistUpdateScheduler);
        when(mockOuterFacade.getBatteryHelper()).thenReturn(mockBatteryHelper);

        mPostponedState = new PostponedState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER() {
        Mockito.when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        Mockito.when(mockUpdateStateManager.isSilentUpdate()).thenReturn(true);
        when((mockDoorStateHandler.isDoorOpen())).thenReturn(false);
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_Second_Condition_False(){
        Mockito.when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        Mockito.when(mockUpdateStateManager.isSilentUpdate()).thenReturn(false);
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_First_Condition_False() {
        Mockito.when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(false);
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED() {
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_INST_ERROR_UI() {
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI() {
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED() {
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        assertTrue(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mPostponedState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR)));
    }
}
