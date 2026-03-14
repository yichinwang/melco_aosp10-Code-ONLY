/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PostponeCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.PersistUpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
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
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({MelcoPL.class})
public class DPDownloadedStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private ArbiterServiceController mockArbitrationController;
    @Mock private IHMINotifier mockIHMINotifier;
    @Mock private PostponeCounter mockPostponeCounter;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private PersistUpdateScheduler mockPersistUpdateScheduler;
    @Mock private WifiIsmAdapter mockWifiIsmAdapter;

    private DPDownloadedState mDPDownloadedState;
    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(MelcoPL.class);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbitrationController);
        when(mockOuterFacade.getPostponeCounter()).thenReturn(mockPostponeCounter);
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockIHMINotifier);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getPersistUpdateScheduler()).thenReturn(mockPersistUpdateScheduler);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockWifiIsmAdapter);

        mDPDownloadedState = new DPDownloadedState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mock(WifiIsmAdapter.class));
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED() {
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED() {
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_GRANTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED() {
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_FINISHED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED() {
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_SYSTEM_UPDATE_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED() {
        when(mockPostponeCounter.getCount()).thenReturn(19);
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED_Second_Condition_False() {
        when(mockPostponeCounter.getCount()).thenReturn(21);
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_OTA_SYSTEM_INSTALLATION_ALLOWED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DL_INST_ERROR_UI() {
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_READY_TO_SYNC() {
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_DM_STARTED_UI() {
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        assertTrue(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mDPDownloadedState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS)));
    }

    @Test
    public void enter() {
        mDPDownloadedState.enter();
    }
}
