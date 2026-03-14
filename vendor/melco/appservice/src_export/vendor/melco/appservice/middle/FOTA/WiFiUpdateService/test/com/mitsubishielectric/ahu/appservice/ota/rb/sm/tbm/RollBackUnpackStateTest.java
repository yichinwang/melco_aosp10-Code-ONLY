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
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateArbiter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.FOTAErrorStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({MelcoPL.class})
public class RollBackUnpackStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private WiFiClientManager mockWiFiClientManager;
    @Mock private FOTAErrorStore mockFOTAErrorStore;
    @Mock private UpdateArbiter mockUpdateArbiter;
    @Mock private LogdogAdapter mockLogdogAdapter;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private VersionStore mockVersionStore;
    @Mock private WifiIsmAdapter mockWifiIsmAdapter;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private PowerLossResumeCounter mockPowerLossResumeCounter;

    private  RollBackUnpackState mRollBackUnpackState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        when(mockOuterFacade.getUpdateArbiter()).thenReturn(mockUpdateArbiter);
        when(mockOuterFacade.getWiFiClientManager()).thenReturn(mockWiFiClientManager);
        when(mockOuterFacade.getFOTAErrorStore()).thenReturn(mockFOTAErrorStore);
        when(mockOuterFacade.getLogdogAdapter()).thenReturn(mockLogdogAdapter);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockWifiIsmAdapter);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getPowerLossResumeCounter()).thenReturn(mockPowerLossResumeCounter);

        mRollBackUnpackState = new  RollBackUnpackState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        assertTrue(mRollBackUnpackState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ROLL_BACK_START() throws Exception {
        PowerMockito.mockStatic(MelcoPL.class);
        assertTrue(mRollBackUnpackState.processMessage(getMessage(SMMessage.SM_MESSAGE_ROLL_BACK_START)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ROLL_BACK_COMPLETED() {
        assertTrue(mRollBackUnpackState.processMessage(getMessage(SMMessage.SM_MESSAGE_ROLL_BACK_COMPLETED)));

    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_CONNECTED() {
        when(mockFOTAErrorStore.isErrorStored()).thenReturn(true);
        assertTrue(mRollBackUnpackState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED)));

    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED() {
        assertTrue(mRollBackUnpackState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_UNPACK_ROLLBACK_STATE_STUCKED() {
        assertTrue(mRollBackUnpackState.processMessage(getMessage(SMMessage.SM_MESSAGE_UNPACK_ROLLBACK_STATE_STUCKED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mRollBackUnpackState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED)));
    }

    @Test
    public void enter(){
        mRollBackUnpackState.enter();
      verify(mockStateMachine).sendSMMessageDelayed(SMMessage.SM_MESSAGE_UNPACK_ROLLBACK_STATE_STUCKED,
              FOTAStateMachine.ROLLBACK_STATE_STUCK_TIMEOUT_MSEC);
    }

    @Test
    public void exit(){
        mRollBackUnpackState.exit();
        verify(mockStateMachine).removeSMMessages(SMMessage.SM_MESSAGE_UNPACK_ROLLBACK_STATE_STUCKED);
    }
}
