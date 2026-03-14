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
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import static org.mockito.Matchers.anyString;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateArbiter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.NetworkSelectionManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ReportTimeoutHandler;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

@RunWith(PowerMockRunner.class)
@PrepareForTest({WhatsNew.class})
public class UpdateFinishedStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private UpdateStateManager mockUpdateStateManager;
    @Mock private WiFiClientManager mockWiFiClientManager;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private WhatsNew mockWhatsNew;
    @Mock private ReportTimeoutHandler mockReportTimeoutHandler;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private UpdateArbiter mockUpdateArbiter;
    @Mock private NetworkSelectionManager mockNetworkSelectionManager;
    @Mock private WifiConfig mockWifiConfig;

    private UpdateFinishedState mUpdateFinishedState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, Object obj) {
        return Message.obtain(mock(Handler.class), message.val, obj);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        when(mockOuterFacade.getReportTimeoutHandler()).thenReturn(mockReportTimeoutHandler);
        when(mockOuterFacade.getWiFiClientManager()).thenReturn(mockWiFiClientManager);
        when(mockOuterFacade.getUpdateStateManager()).thenReturn(mockUpdateStateManager);
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        when(mockOuterFacade.getWhatsNew()).thenReturn(mockWhatsNew);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getUpdateArbiter()).thenReturn(mockUpdateArbiter);
        when(mockOuterFacade.getNetworkSelectionManager()).thenReturn(mockNetworkSelectionManager);

        mUpdateFinishedState = new UpdateFinishedState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_REBOOT_RESPONSE() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_REBOOT_RESPONSE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_UPDATE_COMPLETE_RESPONSE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        doNothing().when(mockStateMachine).showWhatsNew(anyString());
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_INSTALL_DONE() {
        final String inputWhatsNew = "";
        when(mockWhatsNew.read()).thenReturn(inputWhatsNew);
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INSTALL_DONE, mock(Object.class))));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_FINAL_DP_RESULT_UI() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_FINAL_DP_RESULT_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_FINAL_DP_RESULT_UI_isSilesnt_and_whatsnew_is_not_null() {
        when(mockUpdateStateManager.isSilentUpdate()).thenReturn(true);
        when(mockWhatsNew.read()).thenReturn("");
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_FINAL_DP_RESULT_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SILENT_UPDATE_WHATS_NEW_IS_NOT_PROCESSED_BY_USER() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SILENT_UPDATE_WHATS_NEW_IS_NOT_PROCESSED_BY_USER)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI() {
        assertTrue(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mUpdateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_INSTALLATION_RESCHEDULED)));
    }

    @Test
    public void enter() {
        mUpdateFinishedState.enter();
    }
}
