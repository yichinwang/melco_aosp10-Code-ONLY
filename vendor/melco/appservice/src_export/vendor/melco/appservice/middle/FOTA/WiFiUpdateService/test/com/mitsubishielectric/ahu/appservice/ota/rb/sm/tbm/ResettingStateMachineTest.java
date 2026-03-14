/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.ELockFile;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateArbiter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PostponeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.LogSnapshotMaxCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({MelcoPL.class, ELockFile.class})
public class ResettingStateMachineTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private UpdateArbiter mockUpdateArbiter;
    @Mock private PostponeCounter mockPostponeCounter;
    @Mock private UpdateStateManager mockPUpdateStateManager;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private LogSnapshotMaxCounter mockLogSnapshotMaxCounter;
    @Mock private InstallRetryCounter mockInstallRetryCounter;
    @Mock private PowerLossResumeCounter mockPowerLossResumeCounter;

    private ResettingStateMachine mResettingStateMachine;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.mockStatic(ELockFile.class);
        when(mockOuterFacade.getUpdateArbiter()).thenReturn(mockUpdateArbiter);
        when(mockOuterFacade.getPostponeCounter()).thenReturn(mockPostponeCounter);
        when(mockOuterFacade.getUpdateStateManager()).thenReturn(mockPUpdateStateManager);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getLogSnapshotCounter()).thenReturn(mockLogSnapshotMaxCounter);
        when(mockOuterFacade.getInstallRetryCounter()).thenReturn(mockInstallRetryCounter);
        when(mockOuterFacade.getPowerLossResumeCounter()).thenReturn(mockPowerLossResumeCounter);

        mResettingStateMachine = new ResettingStateMachine(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void enter() {
        mResettingStateMachine.enter();
    }

    @Test
    public void processMessage_HANDLED() {
        assertTrue(mResettingStateMachine.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED)));
    }
}
