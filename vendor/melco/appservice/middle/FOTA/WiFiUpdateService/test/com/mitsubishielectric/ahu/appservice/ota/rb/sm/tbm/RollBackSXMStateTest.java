/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.ELockFile;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateArbiter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.BrickCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.FOTAErrorStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.PrefsPersister;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({MelcoPL.class, WhatsNew.class, ELockFile.class})
public class RollBackSXMStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private BrickCounter mockBrickCounter;
    @Mock private InstallRetryCounter mockInstallRetryCounter;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private IUpdater mockIUpdater;
    @Mock private FOTAErrorStore mockFOTAErrorStore;
    @Mock private WhatsNew mockWhatsNew;
    @Mock private PrefsPersister mockPrefsPersister;
    @Mock private UpdateStateManager mockUpdateStateManager;
    @Mock private LogdogAdapter mockLogdogAdapter;
    @Mock private WiFiClientManager mockWiFiClientManager;
    @Mock private UpdateArbiter mockUpdateArbiter;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private WifiIsmAdapter mockWifiIsmAdapter;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private PowerLossResumeCounter mockPowerLossResumeCounter;

    private RollBackSXMState mRollBackSXMState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.mockStatic(ELockFile.class);
        when(mockOuterFacade.getBrickCounter()).thenReturn(mockBrickCounter);
        when(mockOuterFacade.getInstallRetryCounter()).thenReturn(mockInstallRetryCounter);
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        when(mockOuterFacade.getVCPUUpdater()).thenReturn(mockIUpdater);
        when(mockOuterFacade.getFOTAErrorStore()).thenReturn(mockFOTAErrorStore);
        when(mockOuterFacade.getVCPUUpdater()).thenReturn(mockIUpdater);
        when(mockOuterFacade.getWhatsNew()).thenReturn(mockWhatsNew);
        when(mockOuterFacade.getPrefsPersister()).thenReturn(mockPrefsPersister);
        when(mockOuterFacade.getUpdateStateManager()).thenReturn(mockUpdateStateManager);
        when(mockOuterFacade.getLogdogAdapter()).thenReturn(mockLogdogAdapter);
        when(mockOuterFacade.getWiFiClientManager()).thenReturn(mockWiFiClientManager);
        when(mockOuterFacade.getUpdateArbiter()).thenReturn(mockUpdateArbiter);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockWifiIsmAdapter);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getPowerLossResumeCounter()).thenReturn(mockPowerLossResumeCounter);

        mRollBackSXMState = new RollBackSXMState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        assertTrue(mRollBackSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ROLL_BACK_START() {
        assertTrue(mRollBackSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ROLL_BACK_START)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ROLL_BACK_COMPLETED() {
        assertTrue(mRollBackSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ROLL_BACK_COMPLETED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ROLL_BACK_FAILED() {
        assertTrue(mRollBackSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ROLL_BACK_FAILED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SXM_ROLLBACK_STATE_STUCKED() {
        assertTrue(mRollBackSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_SXM_ROLLBACK_STATE_STUCKED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mRollBackSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED() {
        assertTrue(mRollBackSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_CONNECTED() {
        when(mockFOTAErrorStore.isErrorStored()).thenReturn(true);
        assertTrue(mRollBackSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED)));
    }

    @Test
    public void enter(){
        mRollBackSXMState.enter();
        verify(mockStateMachine).sendSMMessageDelayed(SMMessage.SM_MESSAGE_SXM_ROLLBACK_STATE_STUCKED,
                FOTAStateMachine.ROLLBACK_STATE_STUCK_TIMEOUT_MSEC);
    }

    @Test
    public void exit(){
        mRollBackSXMState.exit();
        verify(mockStateMachine).removeSMMessages(SMMessage.SM_MESSAGE_SXM_ROLLBACK_STATE_STUCKED);
    }
}
