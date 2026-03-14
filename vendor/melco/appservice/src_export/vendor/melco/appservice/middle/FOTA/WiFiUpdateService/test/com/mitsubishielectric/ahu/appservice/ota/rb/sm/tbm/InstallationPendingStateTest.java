/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PostponeCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.OutsideRTCListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.InteractiveClock;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.InteractiveClockManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.PersistUpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.UpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.GregorianCalendar;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL", "android.os.Bundle"})
@PrepareForTest({MelcoPL.class, WhatsNew.class, Bundle.class})
public class InstallationPendingStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private IHMINotifier mockIHMINotifier;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private PostponeCounter mockPostponeCounter;
    @Mock private UpdateScheduler mockUpdateScheduler;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private PersistUpdateScheduler mockPersistUpdateScheduler;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private OutsideRTCListener mockOutsideRTCListener;

    private InstallationPendingState mInstallationPendingState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, Bundle bundle) {
        Message msg = Message.obtain(mock(Handler.class), message.val);
        msg.setData(bundle);
        return msg;
    }

    private Message getMessage(SMMessage message, Object obj) {
        return Message.obtain(mock(Handler.class), message.val, obj);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(mockOuterFacade.getUpdateScheduler()).thenReturn(mockUpdateScheduler);
        when(mockOuterFacade.getPostponeCounter()).thenReturn(mockPostponeCounter);
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockIHMINotifier);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getPersistUpdateScheduler()).thenReturn(mockPersistUpdateScheduler);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getOutsideRTCListener()).thenReturn(mockOutsideRTCListener);

        mInstallationPendingState = new InstallationPendingState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_ACCEPTED() {
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_ACCEPTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_CANCELED() {
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_CANCELED)));
    }

   @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED() {
        Bundle mockBundle = PowerMockito.mock(Bundle.class);
        when(mockBundle.getSerializable(anyString())).thenReturn(new GregorianCalendar());
        CpuCommand command = new CpuCommand();
        byte[] bytes = {0x07, 0x14, 0x0b, 0x09, 0x15, 0x27, 0x00, 0x05};
        command.data = bytes;
        when(mockOuterFacade.getOutsideRTCListener().getCurrentRTCTime()).thenReturn(command);
       InteractiveClockManager mockInteractiveClockManager = mock(InteractiveClockManager.class);
       when(mockOuterFacade.getInteractiveClockManager()).thenReturn(mockInteractiveClockManager);
       when(mockInteractiveClockManager.getCurrentTime(any(GregorianCalendar.class))).thenReturn(mock(InteractiveClock.class));
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED, mockBundle)));
    }

    @Test
    public void processMessage_SM_MESSAGE_DRIVER_DOOR_OPEN() {
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_DRIVER_DOOR_OPEN)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT() {
        when(mockPostponeCounter.getCount()).thenReturn(19);
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT_Second_Condition_False() {
        when(mockPostponeCounter.getCount()).thenReturn(21);
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_INST_ERROR_UI() {
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI() {
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED() {
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED() {
        assertTrue(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mInstallationPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR)));
    }

    @Test
    public void enter() {
        mInstallationPendingState.enter();
        verify(mockOuterFacade.getArbitrationController()).startFotaSystemUpdate();
    }

    @Test
    public void exit() {
        mInstallationPendingState.exit();
    }
}
