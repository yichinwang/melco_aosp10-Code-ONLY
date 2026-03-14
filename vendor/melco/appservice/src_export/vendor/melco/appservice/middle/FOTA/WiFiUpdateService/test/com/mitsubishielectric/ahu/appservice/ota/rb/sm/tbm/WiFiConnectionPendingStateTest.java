/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.ConnectionCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.NetworkSelectionManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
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
public class WiFiConnectionPendingStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private UpdateStateManager mockUpdateStateManager;
    @Mock private IHMINotifier mockIHMINotifier;
    @Mock private WiFiClientManager mockWiFiClientManager;
    @Mock private ConnectionCounter mockConnectionCounter;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private NetworkSelectionManager mockNetworkSelectionManager;
    @Mock private WifiConfig mockWifiConfig;

    private WiFiConnectionPendingState mWiFiConnectionPendingState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);

        when(mockOuterFacade.getUpdateStateManager()).thenReturn(mockUpdateStateManager);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getConnectionCounter()).thenReturn(mockConnectionCounter);
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockIHMINotifier);
        when(mockOuterFacade.getWiFiClientManager()).thenReturn(mockWiFiClientManager);
        when(mockOuterFacade.getNetworkSelectionManager()).thenReturn(mockNetworkSelectionManager);

        mWiFiConnectionPendingState = new WiFiConnectionPendingState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT() {
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SYSTEM_STATE_TIMED_EXIT)));
    }

    @Test
    public void processMessage_SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_CANCELLED(){
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_HMI_EVENT_WIFI_UPDATE_CONFIG_CANCELLED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_TIME_PASSED() {
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_ESTIMATED_WIFI_CONNECTION_TIME_PASSED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI(){
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED() {
        when(mockUpdateStateManager.isDownloadPaused()).thenReturn(true);
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED_False_Condition() {
        when(mockUpdateStateManager.isDownloadPaused()).thenReturn(false);
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_WIFI_CONNECTION_ESTABLISHED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC(){
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI(){
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI(){
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI)));
    }
    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_STARTED(){
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI(){
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST(){
        assertTrue(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }


    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mWiFiConnectionPendingState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR)));
    }

    @Test
    public void enter() {
        mWiFiConnectionPendingState.enter();
    }

    @Test
    public void exit() {
        mWiFiConnectionPendingState.exit();
    }
}
