/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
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
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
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
import org.powermock.reflect.Whitebox;
import org.xmlpull.v1.XmlPullParserException;

import java.util.Arrays;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({
    MelcoPL.class,
})
public class DPDownloadingViaTBMStateTest {
    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private TBMFreeUpdateTrigger mockTbmFreeUpdateTrigger;
    @Mock private UpdateStateManager moockUpdateStateManager;
    @Mock private DownloadFailedClock mockDownloadFailedClock;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private WhatsNew mockWhatsNew;
    @Mock private ReleaseNotesXMLParser mockReleaseNotesXMLParser;
    @Mock private ReleaseNotes mockReleaseNotes;
    @Mock private NetworkSelectionManager mockNetworkSelectionManager;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private DownloadRetryCounter mockDownloadRetryCounter;

    private DPDownloadingViaTBMState mDPDownloadingState;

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

        when(mockOuterFacade.getTBMFreeUpdateTrigger()).thenReturn(mockTbmFreeUpdateTrigger);
        when(mockOuterFacade.getUpdateStateManager()).thenReturn(moockUpdateStateManager);
        when(mockOuterFacade.getDownloadFailedClock()).thenReturn(mockDownloadFailedClock);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getWhatsNew()).thenReturn(mockWhatsNew);
        when(mockOuterFacade.getReleaseNotesXMLParser()).thenReturn(mockReleaseNotesXMLParser);
        when(mockOuterFacade.getNetworkSelectionManager()).thenReturn(mockNetworkSelectionManager);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getDownloadRetryCounter()).thenReturn(mockDownloadRetryCounter);

        mDPDownloadingState = new DPDownloadingViaTBMState (mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_7_DAYS_FOR_DOWNLOADING_VIA_WIFI_PASSED() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_7_DAYS_FOR_DOWNLOADING_VIA_WIFI_PASSED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI_UsbSystemUpdateStarted() {
        when(mockArbiterServiceController.isUsbSystemUpdateStarted()).thenReturn(true);
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON)));
        verify(mockDownloadRetryCounter).resetCount();
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_STANDBY_ENTER() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_STANDBY_ENTER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_INIT() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_INIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DNLD_FAILURE() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, mock(DLNDFailure.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_PROGRESS() {
        when(mockArbiterServiceController.isUsbSystemUpdateStarted()).thenReturn(true);
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_PROGRESS_else() {
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI() {
        InsConfirmUi insConfirmUi = mock(InsConfirmUi.class);
        Whitebox.setInternalState(insConfirmUi, "mDpDescription", "");
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI, insConfirmUi)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE() {
        when(mockArbiterServiceController.isUsbSystemUpdateStarted()).thenReturn(true);
        assertTrue(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE, mock(Object.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE_else() {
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
    public void processMessage_NOT_HANDLED() {
        assertFalse(mDPDownloadingState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS)));
    }
}
