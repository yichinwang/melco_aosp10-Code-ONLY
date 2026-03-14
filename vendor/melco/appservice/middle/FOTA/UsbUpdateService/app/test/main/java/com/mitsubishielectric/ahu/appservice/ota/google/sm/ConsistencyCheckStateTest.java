/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;


import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateArbiter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.PackageVersion;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ConsistencyCheckStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private UpdateArbiter mockUpdateArbiter;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private VersionStore mockVersionStore;
    @Mock private ConsistencyChecker mockConsistencyChecker;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;

    private ConsistencyCheckState mConsistencyCheckState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(mockOuterFacade.getUpdateArbiter()).thenReturn(mockUpdateArbiter);
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        when(mockOuterFacade.getVersionStore()).thenReturn(mockVersionStore);
        when(mockOuterFacade.getConsistencyChecker()).thenReturn(mockConsistencyChecker);
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);

        mConsistencyCheckState = new ConsistencyCheckState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_UPDATE_ONGOING_on_enter() {
        mConsistencyCheckState.enter();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_CONNECTED() {
        assertTrue(
                mConsistencyCheckState.processMessage(
                        getMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED)));
        verify(mockConsistencyChecker).checkLastVersionFilesPresent();
    }

    @Test
    public void processMessage_SM_MESSAGE_SW_CONSISTENCY_FILES_PRESENT() {
        assertTrue(
                mConsistencyCheckState.processMessage(
                        getMessage(SMMessage.SM_MESSAGE_SW_CONSISTENCY_FILES_PRESENT)));
        verify(mockConsistencyChecker).checkSwMcpuConsistency();
    }

    @Test
    public void processMessage_SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_PASSED() {
        assertTrue(
                mConsistencyCheckState.processMessage(
                        getMessage(SMMessage.SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_PASSED)));
        verify(mockConsistencyChecker).checkSwVcpuConsistency();
    }

    @Test
    public void processMessage_SM_MESSAGE_SW_CONSISTENCY_FILES_NOT_PRESENT() {
        assertTrue(
                mConsistencyCheckState.processMessage(
                        getMessage(SMMessage.SM_MESSAGE_SW_CONSISTENCY_FILES_NOT_PRESENT)));
        verify(mockStateMachine).transitionTo(WhatsNewState.class);
    }

    @Test
    public void processMessage_SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_PASSED() {
        PackageVersion expectedPackageVersion = mock(PackageVersion.class);
        when(mockVersionStore.restorePackageVersion()).thenReturn(expectedPackageVersion);
        assertTrue(
                mConsistencyCheckState.processMessage(
                        getMessage(SMMessage.SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_PASSED)));
        verify(mockVersionStore).clear();
        verify(mockStateMachine).transitionTo(WhatsNewState.class);
        verify(mockPackageInfoHelper).updatePackageVersion(expectedPackageVersion);
    }

    @Test
    public void processMessage_SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_FAILED() {
        assertTrue(
                mConsistencyCheckState.processMessage(
                        getMessage(SMMessage.SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_FAILED)));
        verify(mockStateMachine).errorMessageToHMI(Error.ERROR_SW_CONSISTENCY_CHECK);
    }

    @Test
    public void processMessage_SM_MESSAGE_SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED() {
        assertTrue(
                mConsistencyCheckState.processMessage(
                        getMessage(SMMessage.SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED)));
        verify(mockStateMachine).errorMessageToHMI(Error.ERROR_SW_CONSISTENCY_CHECK);
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(
                mConsistencyCheckState.processMessage(
                        getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED)));
    }
}
