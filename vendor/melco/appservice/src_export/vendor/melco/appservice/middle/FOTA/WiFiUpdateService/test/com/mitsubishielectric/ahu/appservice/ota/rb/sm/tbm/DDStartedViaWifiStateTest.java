/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.DownloadFailedClock;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.ConditionChecker;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.DoorStateHandler;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DLNDFailure;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.InsConfirmUi;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({
        MelcoPL.class,
})
public class DDStartedViaWifiStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private UpdateStateManager mockUpdateStateManager;
    @Mock private WiFiClientManager mockWiFiClientManager;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private DownloadFailedClock mockDownloadFailedClock;
    @Mock private ConditionChecker mockConditionChecker;
    @Mock private IHMINotifier mockHmiNotifier;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private WhatsNew mockWhatsNew;
    @Mock private InsConfirmUi mockInsConfirmUi;
    @Mock private WifiIsmAdapter mockIsmAdapter;
    @Mock private DoorStateHandler mockDoorStateHandler;
    @Mock private DLNDFailure mocB2dDnldFailure;
    @Mock private BatteryHelper mockBatteryHelper;
    @Mock private WiFiClientHelper mockWiFiClientHelper;

    private DDStartedViaWifiState mDDStartedState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, Object obj) {
        return Message.obtain(mock(Handler.class), message.val, obj);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);

        when(mockOuterFacade.getUpdateStateManager()).thenReturn(mockUpdateStateManager);
        when(mockOuterFacade.getWiFiClientManager()).thenReturn(mockWiFiClientManager);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getDownloadFailedClock()).thenReturn(mockDownloadFailedClock);
        when(mockOuterFacade.getConditionChecker()).thenReturn(mockConditionChecker);
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockHmiNotifier);
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getDoorStateHandler()).thenReturn(mockDoorStateHandler);
        when(mockOuterFacade.getBatteryHelper()).thenReturn(mockBatteryHelper);
        when(mockOuterFacade.getWhatsNew()).thenReturn(mockWhatsNew);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockIsmAdapter);

        mDDStartedState = new DDStartedViaWifiState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_DEFFER_SYSTEM_STATE_TIMED_EXIT() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_DEFFER_SYSTEM_STATE_TIMED_EXIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER() {
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_isDoNotShowAgainEnabled_isWifiConfigNeeded() {
        when((mockWifiConfig.isDoNotShowAgainEnabled())).thenReturn(true);
        when(mockWiFiClientHelper.isWifiConfigNeeded()).thenReturn(true);
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_isDoorOpen() {
        when((mockDoorStateHandler.isDoorOpen())).thenReturn(true);
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_conditionIsNotMet() {
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(false);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_isDoNotShowAgainEnabled_isWifiConfigNotNeeded() {
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        when((mockWifiConfig.isDoNotShowAgainEnabled())).thenReturn(true);
        when(mockWiFiClientHelper.isWifiConfigNeeded()).thenReturn(false);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_isWifiConfigNeeded() {
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        when(mockWiFiClientHelper.isWifiConfigNeeded()).thenReturn(true);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_isConfigPopupDisabled() {
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        when((mockWifiConfig.isConfigPopupDisabled())).thenReturn(true);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER_isWifiConfigNotNeeded() {
        when(mockConditionChecker.isCurrentIgnCycleMetBatteryConditions()).thenReturn(true);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DNLD_FAILURE() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, mocB2dDnldFailure)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DNLD_FAILURE_isTimePassed() {
        mocB2dDnldFailure.mWillRetry = 0;
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, mocB2dDnldFailure)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DNLD_FAILURE_else_clause() {
        mocB2dDnldFailure.mWillRetry = 2;
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, mocB2dDnldFailure)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_NOTIFY_DL_UI() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_NOTIFY_DL_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED_isTimePassed() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_DEFFER_FOTA_UPDATE_STATE_NOT_AVAILABLE() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_DEFFER_FOTA_UPDATE_STATE_NOT_AVAILABLE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_DEFFER_SYSTEM_STATE_STANDBY_EXIT() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_DEFFER_SYSTEM_STATE_STANDBY_EXIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_INST_ERROR_UI() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI() {
        assertFalse(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI, "test")));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI_switchWifiToHostModeRequired() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_DEFFER_SYSTEM_STATE_TIMED_EXIT)));
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI, "test")));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI() {
        Message message = getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI);
        message.obj = mockInsConfirmUi;
        mockInsConfirmUi.mDpDescription = "test";
        assertTrue(mDDStartedState.processMessage(message));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_ABORTED_UI)));
    }

    @Test
    public void enter() {
        mDDStartedState.enter();
        //verify(mockDownloadFailedClock).startClockIfNotStarted();
    }

    @Test
    public void exit() {
        mDDStartedState.exit();
    }
}
