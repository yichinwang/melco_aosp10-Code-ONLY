/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.DownloadFailedClock;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.UpdateType;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.NetworkSelectionManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.LogSnapshotMaxCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DLNDFailure;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DlConfirmUi;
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
import static org.mockito.Matchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({MelcoPL.class})
public class DDStartedViaTBMStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private UpdateStateManager mockUpdateStateManager;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private DownloadFailedClock mockDownloadFailedClock;
    @Mock private DlConfirmUi mockDlConfirmUi;
    @Mock private NetworkSelectionManager mockNetworkSelectionManager;
    @Mock private DLNDFailure mocB2dDnldFailure;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private LogSnapshotMaxCounter mockLogSnapshotMaxCounter;

    private DDStartedViaTBMState mDDStartedState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, Object obj) {
        return Message.obtain(mock(Handler.class), message.val, obj);
    }

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MelcoPL.class);
        MockitoAnnotations.initMocks(this);

        when(mockOuterFacade.getUpdateStateManager()).thenReturn(mockUpdateStateManager);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getDownloadFailedClock()).thenReturn(mockDownloadFailedClock);
        when(mockOuterFacade.getNetworkSelectionManager()).thenReturn(mockNetworkSelectionManager);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getLogSnapshotCounter()).thenReturn(mockLogSnapshotMaxCounter);
        mockDlConfirmUi.mDpDescription = "test";
        mDDStartedState = new DDStartedViaTBMState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void enter() {
        mDDStartedState.enter();
        verify(mockLogSnapshotMaxCounter).resetCount();
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_NOTIFY_DL_UI() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_NOTIFY_DL_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI() {
        PowerMockito.when(MelcoPL.isEnoughFreeSpaceAvailable()).thenReturn(true);
        PowerMockito.when(MelcoPL.isFOTAPackageSizeAcceptable(anyLong())).thenReturn(true);
        when(mockUpdateStateManager.isSilentUpdate()).thenReturn(true);
        when(mockDownloadFailedClock.isTimePassed("test")).thenReturn(true);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI, mockDlConfirmUi)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI_usbSystemUpdateStarted() {
        when(mockArbiterServiceController.isUsbSystemUpdateStarted()).thenReturn(true);
        PowerMockito.when(MelcoPL.isEnoughFreeSpaceAvailable()).thenReturn(true);
        PowerMockito.when(MelcoPL.isFOTAPackageSizeAcceptable(anyLong())).thenReturn(true);
        when(mockDownloadFailedClock.isTimePassed("test")).thenReturn(false);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI, mockDlConfirmUi)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI_timePassed() {
        PowerMockito.when(MelcoPL.isEnoughFreeSpaceAvailable()).thenReturn(true);
        PowerMockito.when(MelcoPL.isFOTAPackageSizeAcceptable(anyLong())).thenReturn(true);
        when(mockDownloadFailedClock.isTimePassed("test")).thenReturn(false);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI, mockDlConfirmUi)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCHMO_DL_CONFIRM_UI_isEnoughSpaceAvailable_False() {
        PowerMockito.when(MelcoPL.isEnoughFreeSpaceAvailable()).thenReturn(false);
        PowerMockito.when(MelcoPL.isFOTAPackageSizeAcceptable(anyLong())).thenReturn(true);
        when(mockUpdateStateManager.isSilentUpdate()).thenReturn(true);
        when(mockDownloadFailedClock.isTimePassed("test")).thenReturn(true);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI, mockDlConfirmUi)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCHMO_DL_CONFIRM_UI_isFOTAPackageSizeAcceptable_False() {
        PowerMockito.when(MelcoPL.isEnoughFreeSpaceAvailable()).thenReturn(true);
        PowerMockito.when(MelcoPL.isFOTAPackageSizeAcceptable(anyLong())).thenReturn(false);
        when(mockUpdateStateManager.isSilentUpdate()).thenReturn(true);
        when(mockDownloadFailedClock.isTimePassed("test")).thenReturn(true);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI, mockDlConfirmUi)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_INST_ERROR_UI() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DNLD_FAILURE() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, mocB2dDnldFailure)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED_update_type_is_unknown() {
        when(mockUpdateStateManager.getUpdateType()).thenReturn(UpdateType.UNKNOWN);
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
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
        assertTrue(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mDDStartedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_ABORTED_UI)));
    }
}
