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

import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.xmlpull.v1.XmlPullParserException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.ConnectionCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.DownloadFailedClock;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.DownloadRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.common.xml.ReleaseNote;
import com.mitsubishielectric.ahu.appservice.ota.common.xml.ReleaseNotes;
import com.mitsubishielectric.ahu.appservice.ota.common.xml.ReleaseNotesXMLParser;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.TBMFreeUpdateTrigger;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.NetworkSelectionManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.DLNDFailure;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.InsConfirmUi;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

import java.util.Arrays;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({
        MelcoPL.class,
})
public class DPDownloadingViaWifiStateTest {
    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private IHMINotifier mockIHMINotifier;
    @Mock private WiFiClientManager mockWiFiClientManager;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private DownloadRetryCounter mockDownloadRetryCounter;
    @Mock private ConnectionCounter mockConnectionCounter;
    @Mock private DownloadFailedClock mockDownloadFailedClock;
    @Mock private NetworkSelectionManager mockNetworkSelectionManager;
    @Mock private TBMFreeUpdateTrigger moockTbmFreeUpdateTrigger;
    @Mock private UpdateStateManager moockUpdateStateManager;
    @Mock private WhatsNew mockWhatsNew;
    @Mock private ReleaseNotesXMLParser mockReleaseNotesXMLParser;
    @Mock private ReleaseNotes mockReleaseNotes;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private DLNDFailure mockB2dDnldFailure;
    @Mock private WifiIsmAdapter mockISMAdapter;

    private DPDownloadingViaWifiState mDPDownloadingState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, Object obj) {
        return Message.obtain(mock(Handler.class), message.val, obj);
    }

    private Message getMessage(SMMessage message, int val1, int val2, Object obj) {
        return Message.obtain(mock(Handler.class), message.val, val1, val2, obj);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);

        when(mockOuterFacade.getTBMFreeUpdateTrigger()).thenReturn(moockTbmFreeUpdateTrigger);
        when(mockOuterFacade.getDownloadRetryCounter()).thenReturn(mockDownloadRetryCounter);
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockIHMINotifier);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getConnectionCounter()).thenReturn(mockConnectionCounter);
        when(mockOuterFacade.getWiFiClientManager()).thenReturn(mockWiFiClientManager);
        when(mockOuterFacade.getDownloadRetryCounter()).thenReturn(mockDownloadRetryCounter);
        when(mockOuterFacade.getDownloadFailedClock()).thenReturn(mockDownloadFailedClock);
        when(mockOuterFacade.getNetworkSelectionManager()).thenReturn(mockNetworkSelectionManager);
        when(mockOuterFacade.getUpdateStateManager()).thenReturn(moockUpdateStateManager);
        when(mockOuterFacade.getWhatsNew()).thenReturn(mockWhatsNew);
        when(mockOuterFacade.getReleaseNotesXMLParser()).thenReturn(mockReleaseNotesXMLParser);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockISMAdapter);

        mDPDownloadingState = new DPDownloadingViaWifiState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_INIT() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_INIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DNLD_FAILURE_retry_zero() {
        when(mockOuterFacade.getUpdateStateManager()).thenReturn(moockUpdateStateManager);
        mockB2dDnldFailure.mWillRetry = 0;
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, mockB2dDnldFailure)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DNLD_FAILURE_retry_non_zero() {
        when(mockOuterFacade.getUpdateStateManager()).thenReturn(moockUpdateStateManager);
        mockB2dDnldFailure.mWillRetry = 1;
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, mockB2dDnldFailure)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_CANCELLED() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_CANCELLED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED_SystemStateTimed() {
        when(mockISMAdapter.getSystemState()).thenReturn(ESystemState.TIMED);
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED_SystemStateOther() {
        when(mockISMAdapter.getSystemState()).thenReturn(ESystemState.SLEEP);
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TRANSITION_BLOCKED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_STANDBY_EXIT() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_STANDBY_EXIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_DOWNLOAD_TIME_PASSED() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_DOWNLOAD_TIME_PASSED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_DOWNLOAD_TIME_PASSED_is_data_received() {
        mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS));
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_DOWNLOAD_TIME_PASSED)));
    }


    @Test
    public void processMessage_SM_MESSAGE_DATA_RECEIVING_TIME_PASSED() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_DATA_RECEIVING_TIME_PASSED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_DATA_RECEIVING_TIME_PASSED_is_data_received() {
        mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS));
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_DATA_RECEIVING_TIME_PASSED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_DATA_RECEIVING_TIME_PASSED_over_5() {
        when(mockDownloadRetryCounter.getCount("Key")).thenReturn(5);
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_DATA_RECEIVING_TIME_PASSED, mock(Object.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_PROGRESS() {
        when(mockArbiterServiceController.isUsbSystemUpdateStarted()).thenReturn(true);
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_PROGRESS_else() {
        when(mockArbiterServiceController.isUsbSystemUpdateStarted()).thenReturn(false);
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI() {
        InsConfirmUi insConfirmUi = mock(InsConfirmUi.class);
        Whitebox.setInternalState(insConfirmUi, "mDpDescription", "");
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI, insConfirmUi)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE, mock(Object.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE_200() throws Exception {
        when(mockReleaseNotesXMLParser.parse(any())).thenReturn(mockReleaseNotes);
        when(mockReleaseNotes.getReleaseNotes()).thenReturn(Arrays.asList(mock(ReleaseNote.class)));
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE, 200, 0, mock(Object.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE_200_else() throws Exception {
        when(mockArbiterServiceController.isUsbSystemUpdateStarted()).thenReturn(true);
        when(mockReleaseNotesXMLParser.parse(any())).thenReturn(mockReleaseNotes);
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE, 200, 0, mock(Object.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE_200_with_XmlPullParserException() throws Exception {
        when(mockReleaseNotesXMLParser.parse(any())).thenThrow(new XmlPullParserException("Exception"));
        when(mockReleaseNotes.getReleaseNotes()).thenReturn(Arrays.asList(mock(ReleaseNote.class)));
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE, 200, 0, mock(Object.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC, mock(Object.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI, mock(Object.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST, mock(Object.class))));
    }

    @Test
    public void enter() {
        mDPDownloadingState.enter();
        verify(mockStateMachine).sendSMMessageDelayed(SMMessage.SM_MESSAGE_DATA_RECEIVING_TIME_PASSED, FOTAStateMachine.DATA_RECEIVING_TIME_PASSED_DELAY_MSEC);
    }

    @Test
    public void exit() {
        mDPDownloadingState.exit();
        verify(mockStateMachine).removeSMMessages(SMMessage.SM_MESSAGE_DATA_RECEIVING_TIME_PASSED);
        verify(mockStateMachine).removeSMMessages(SMMessage.SM_MESSAGE_DOWNLOAD_TIME_PASSED);
    }
}
