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

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.ConditionChecker;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.ConfirmScheduleUpdate;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.PersistUpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.UpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

import java.util.GregorianCalendar;

public class InstallationRescheduledStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private ConditionChecker mockConditionChecker;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private ArbiterServiceController mockArbitrationController;
    @Mock private UpdateScheduler mockUpdateScheduler;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private PersistUpdateScheduler mockPersistUpdateScheduler;
    @Mock private WifiIsmAdapter mockWifiIsmAdapter;
    @Mock private BatteryHelper mockBatteryHelper;

    private InstallationRescheduledState mInstallationRescheduledState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(mockOuterFacade.getConditionChecker()).thenReturn(mockConditionChecker);
        when(mockOuterFacade.getUpdateScheduler()).thenReturn(mockUpdateScheduler);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbitrationController);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getPersistUpdateScheduler()).thenReturn(mockPersistUpdateScheduler);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockWifiIsmAdapter);
        when(mockOuterFacade.getBatteryHelper()).thenReturn(mockBatteryHelper);

        mInstallationRescheduledState = new InstallationRescheduledState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED_TIME_HAS_PASSED() {
        when(mockOuterFacade.getUpdateScheduler()).thenReturn(mockUpdateScheduler);
        when(mockConditionChecker.isPreviousIgnCycleMetBatteryConditions()).thenReturn(true);
        when(mockUpdateScheduler.confirmScheduleUpdate()).thenReturn(ConfirmScheduleUpdate.TIME_HAS_PASSED);
        when(mockPersistUpdateScheduler.readTime()).thenReturn(new GregorianCalendar());
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED_TIME_HAS_NOT_SCHEDULED() {
        when(mockOuterFacade.getUpdateScheduler()).thenReturn(mockUpdateScheduler);
        when(mockConditionChecker.isPreviousIgnCycleMetBatteryConditions()).thenReturn(true);
        when(mockUpdateScheduler.confirmScheduleUpdate()).thenReturn(ConfirmScheduleUpdate.TIME_HAS_PASSED);
        when(mockUpdateScheduler.confirmScheduleUpdate()).thenReturn(ConfirmScheduleUpdate.TIME_HAS_NOT_SCHEDULED);
        when(mockPersistUpdateScheduler.readTime()).thenReturn(new GregorianCalendar());
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED_TIME_HAS_NOT_PASSED() {
        when(mockOuterFacade.getUpdateScheduler()).thenReturn(mockUpdateScheduler);
        when(mockUpdateScheduler.confirmScheduleUpdate()).thenReturn(ConfirmScheduleUpdate.TIME_HAS_NOT_PASSED);
        when(mockPersistUpdateScheduler.readTime()).thenReturn(new GregorianCalendar());
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_VCPU() {
        when(mockOuterFacade.getUpdateScheduler()).thenReturn(mockUpdateScheduler);
        when(mockConditionChecker.isPreviousIgnCycleMetBatteryConditions()).thenReturn(true);
        when(mockUpdateScheduler.confirmScheduleUpdate()).thenReturn(ConfirmScheduleUpdate.TIME_HAS_PASSED);
        when(mockPersistUpdateScheduler.readTime()).thenReturn(new GregorianCalendar());
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_INSTALLATION_RESCHEDULED_TIME_PASSED_VCPU)));
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED)));
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER() {
        when(mockConditionChecker.isPreviousIgnCycleMetBatteryConditions()).thenReturn(true);
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_condition_false() {
        when(mockOuterFacade.getConditionChecker()).thenReturn(mockConditionChecker);
        when(mockConditionChecker.isPreviousIgnCycleMetBatteryConditions()).thenReturn(false);
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_VPS_EVENT_APP_RESUME_time_has_passed() {
        when(mockOuterFacade.getUpdateScheduler()).thenReturn(mockUpdateScheduler);
        when(mockConditionChecker.isPreviousIgnCycleMetBatteryConditions()).thenReturn(true);
        when(mockUpdateScheduler.confirmScheduleUpdate()).thenReturn(ConfirmScheduleUpdate.TIME_HAS_PASSED);
        when(mockPersistUpdateScheduler.readTime()).thenReturn(new GregorianCalendar());
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_VPS_EVENT_APP_RESUME)));
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_VPS_EVENT_APP_RESUME_time_has_not_scheduled() {
        when(mockUpdateScheduler.confirmScheduleUpdate()).thenReturn(ConfirmScheduleUpdate.TIME_HAS_NOT_SCHEDULED);
        when(mockPersistUpdateScheduler.readTime()).thenReturn(new GregorianCalendar());
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_VPS_EVENT_APP_RESUME)));
    }

    @Test
    public void processMessage_SM_MESSAGE_VPS_EVENT_APP_RESUME_time_has_not_passed() {
        when(mockUpdateScheduler.confirmScheduleUpdate()).thenReturn(ConfirmScheduleUpdate.TIME_HAS_NOT_PASSED);
        when(mockPersistUpdateScheduler.readTime()).thenReturn(new GregorianCalendar());
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_VPS_EVENT_APP_RESUME)));
    }

    @Test
    public void processMessage_SM_MESSAGE_OUTSIDE_RTC_RESPONSE() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_OUTSIDE_RTC_RESPONSE)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_DEFFER_FOTA_UPDATE_STATE_NOT_AVAILABLE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_INST_ERROR_UI() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED() {
        assertTrue(mInstallationRescheduledState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void enter() {
        mInstallationRescheduledState.enter();
        verify(mockOuterFacade.getUpdateScheduler()).subscribeForExecuteScheduleUpdate();
    }

    @Test
    public void exit() {
        mInstallationRescheduledState.exit();
        verify(mockOuterFacade.getUpdateScheduler()).unSubscribeFromExecuteScheduleUpdate();
    }
}
