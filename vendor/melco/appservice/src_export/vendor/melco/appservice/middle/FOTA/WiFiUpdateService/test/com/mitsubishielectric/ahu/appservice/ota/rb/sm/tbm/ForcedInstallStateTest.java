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
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.ConditionChecker;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.OutsideRTCListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.InteractiveClock;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.InteractiveClockManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.PersistUpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.UpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.AbstractState;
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
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL", "android.os.Bundle", "android.util.ArrayMap", "android.os.BaseBundle"/*, "android.content.Intent"*/})
@PrepareForTest({MelcoPL.class, WhatsNew.class, Bundle.class})
public class ForcedInstallStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private IHMINotifier mockIHMINotifier;
    @Mock private UpdateScheduler mockUpdateScheduler;
    @Mock private PostponeCounter mockPostponeCounter;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private PersistUpdateScheduler mockPersistUpdateScheduler;
    @Mock private ArbiterServiceController mockArbitrationController;
    @Mock private OutsideRTCListener mockOutsideRTCListener;
    @Mock private ConditionChecker mockConditionChecker;
    @Mock private BatteryHelper mockBatteryHelper;
    @Mock private AbstractState mockAbstractState;

    private ForcedInstallState mForcedInstallState;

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
        when(mockOuterFacade.getPersistUpdateScheduler()).thenReturn(mockPersistUpdateScheduler);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbitrationController);
        when(mockOuterFacade.getOutsideRTCListener()).thenReturn(mockOutsideRTCListener);
        when(mockOuterFacade.getConditionChecker()).thenReturn(mockConditionChecker);
        when(mockOuterFacade.getBatteryHelper()).thenReturn(mockBatteryHelper);

        mForcedInstallState = new ForcedInstallState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void enter() {
        mForcedInstallState.enter();
    }

    @Test
    public void exit() {
        mForcedInstallState.exit();
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED_true() {
        Bundle mockBundle = PowerMockito.mock(Bundle.class);
        when(mockBundle.getSerializable(anyString())).thenReturn(new GregorianCalendar());
        CpuCommand command = new CpuCommand();
        byte[] bytes = {0x07, 0x14, 0x0b, 0x09, 0x15, 0x27, 0x00, 0x02};
        command.data = bytes;
        when(mockOuterFacade.getOutsideRTCListener().getCurrentRTCTime()).thenReturn(command);
        InteractiveClockManager mockInteractiveClockManager = mock(InteractiveClockManager.class);
        when(mockOuterFacade.getInteractiveClockManager()).thenReturn(mockInteractiveClockManager);
        when(mockInteractiveClockManager.getCurrentTime(any(GregorianCalendar.class))).thenReturn(mock(InteractiveClock.class));
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED, mockBundle)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED_false() {
        Bundle mockBundle = PowerMockito.mock(Bundle.class);
        when(mockBundle.getSerializable(anyString())).thenReturn(new GregorianCalendar());
        CpuCommand command = new CpuCommand();
        byte[] bytes = {0x07, 0x14, 0x0b, 0x09, 0x15, 0x27, 0x00, 0x05};
        command.data = bytes;
        when(mockOuterFacade.getOutsideRTCListener().getCurrentRTCTime()).thenReturn(command);
        InteractiveClockManager mockInteractiveClockManager = mock(InteractiveClockManager.class);
        when(mockOuterFacade.getInteractiveClockManager()).thenReturn(mockInteractiveClockManager);
        when(mockInteractiveClockManager.getCurrentTime(any(GregorianCalendar.class))).thenReturn(mock(InteractiveClock.class));
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED, mockBundle)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_ConditionTrue() {
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_ConditionFalse() {
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(false);
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED() {
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI() {
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED() {
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SM_MESSAGE_B2D_DL_INST_ERROR_UI() {
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED() {
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        assertTrue(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_OPERATION_SUSPENDED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mForcedInstallState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED)));
    }
}
