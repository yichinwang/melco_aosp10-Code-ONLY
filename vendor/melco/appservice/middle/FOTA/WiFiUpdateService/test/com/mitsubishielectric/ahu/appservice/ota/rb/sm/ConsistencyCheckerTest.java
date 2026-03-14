/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Handler.class, FOTAStateMachine.class})
public class ConsistencyCheckerTest {
    @Mock private FOTAStateMachine mockFotaStateMachine;
    @Mock private VersionStore mockVersionStore;
    @Mock private VcpuInfoManager mockVcpuInfoManager;
    private ConsistencyChecker mConsistencyChecker;

    @Before
    public void setUp() {
        mConsistencyChecker = new ConsistencyChecker(mockFotaStateMachine, mockVersionStore, mockVcpuInfoManager);
    }

    @Test
    public void checkVcpuMode() {
        mConsistencyChecker.checkVcpuMode();
    }

    @Test
    public void checkLastVersionFilesPresent_allFilesNotPresent() {
        when(mockVersionStore.isSWVersionStored(anyObject())).thenReturn(false);
        when(mockVersionStore.isPackageVersionStored()).thenReturn(false);
        mConsistencyChecker.checkLastVersionFilesPresent();
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_SW_CONSISTENCY_FILES_NOT_PRESENT);
    }

    @Test
    public void checkLastVersionFilesPresent_allFilesArePresent() {
        when(mockVersionStore.isSWVersionStored(anyObject())).thenReturn(true);
        when(mockVersionStore.isPackageVersionStored()).thenReturn(true);
        mConsistencyChecker.checkLastVersionFilesPresent();
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_SW_CONSISTENCY_FILES_PRESENT);
    }

    @Test
    public void checkSwMcpuConsistency_isValidSWVersionFilesTRUE() {
        when(mockVersionStore.isValidSWVersionFiles(anyObject())).thenReturn(true);
        mConsistencyChecker.checkSwMcpuConsistency();
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_PASSED);
    }

    @Test
    public void checkSwMcpuConsistency_isValidSWVersionFilesFALSE() {
        when(mockVersionStore.isValidSWVersionFiles(anyObject())).thenReturn(false);
        mConsistencyChecker.checkSwMcpuConsistency();
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_SW_MCPU_CONSISTENCY_CHECK_FAILED);
    }

    @Test
    public void checkSwVcpuConsistency() {
        mConsistencyChecker.checkSwVcpuConsistency();
    }

    @Test
    public void onVersionResolved_validActualVcpuVersion_validSWVersionFiles() {
        VCPUVersion version = mock(VCPUVersion.class);
        when(version.compareTo(anyObject())).thenReturn(0);
        when(mockVersionStore.isValidSWVersionFiles(anyObject())).thenReturn(true);
        mConsistencyChecker.onVersionResolved(version);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_PASSED);
    }

    @Test
    public void onVersionResolved_validActualVcpuVersion_notValidSWVersionFiles() {
        VCPUVersion version = mock(VCPUVersion.class);
        when(version.compareTo(anyObject())).thenReturn(0);
        when(mockVersionStore.isValidSWVersionFiles(anyObject())).thenReturn(false);
        mConsistencyChecker.onVersionResolved(version);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED);
    }

    @Test
    public void onVersionResolved_notValidActualVcpuVersion_validSWVersionFiles() {
        VCPUVersion version = mock(VCPUVersion.class);
        when(version.compareTo(anyObject())).thenReturn(1);
        when(mockVersionStore.isValidSWVersionFiles(anyObject())).thenReturn(true);
        mConsistencyChecker.onVersionResolved(version);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED);
    }

    @Test
    public void onVersionResolved_notValidActualVcpuVersion_notValidSWVersionFiles() {
        VCPUVersion version = mock(VCPUVersion.class);
        when(version.compareTo(anyObject())).thenReturn(1);
        when(mockVersionStore.isValidSWVersionFiles(anyObject())).thenReturn(false);
        mConsistencyChecker.onVersionResolved(version);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_SW_VCPU_CONSISTENCY_CHECK_FAILED);
    }

    @Test
    public void onVCPUModeResolved_VCPU_ACTIVATION_TYPE_OFFICIAL() {
        int mode = VcpuInfoManager.VCPU_ACTIVATION_TYPE_OFFICIAL;
        mConsistencyChecker.onVCPUModeResolved(mode);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_VCPU_IN_OFFICIAL_MODE);
    }

    @Test
    public void onVCPUModeResolved_VCPU_ACTIVATION_TYPE__other() {
        int mode = VcpuInfoManager.VCPU_ACTIVATION_TYPE_UNKNOWN;
        mConsistencyChecker.onVCPUModeResolved(mode);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_VCPU_IN_PBL_MODE);
    }
}
