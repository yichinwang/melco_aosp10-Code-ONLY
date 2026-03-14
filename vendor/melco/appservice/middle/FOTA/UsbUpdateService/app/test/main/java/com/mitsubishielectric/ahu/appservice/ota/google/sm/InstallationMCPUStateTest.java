/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Message;
import android.os.Handler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.*;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.MCPUUpdaterGoogle;
import com.mitsubishielectric.ahu.appservice.ota.google.arbiter.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.google.hmi.UsbHmINotifier;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL")
@PrepareForTest({MelcoPL.class})
public class InstallationMCPUStateTest {
    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private OuterFacade.Initializer mockInitializer;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private LogdogAdapter mockLogdogAdapter;
    @Mock private MCPUUpdaterGoogle mockIUpdater;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private PackageVersionInfo mockPackageVersionInfo;
    @Mock private VersionStore mockVersionStore;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;

    private InstallationMCPUState installationMCPUState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);
        when(mockOuterFacade.getMCPUUpdater()).thenReturn(mockIUpdater);
        when(mockOuterFacade.getInitializer()).thenReturn(mockInitializer);
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        when(mockOuterFacade.getVersionStore()).thenReturn(mockVersionStore);
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);

        installationMCPUState = new InstallationMCPUState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_ONGOING_on_enter() {
        installationMCPUState.enter();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_MCPU_PROGRESS() {
        when(mockOuterFacade.getHMINotifier()).thenReturn(mock(UsbHmINotifier.class));
        doNothing().when(mock(UsbHmINotifier.class)).progressMessageToHMI(anyInt(), anyInt(), anyInt());
        assertTrue(installationMCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_PROGRESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_MCPU_ERROR() {
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getLogdogAdapter()).thenReturn(mockLogdogAdapter);
        assertTrue(installationMCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_ERROR)));
        verify(mockStateMachine).transitionTo(UpdateFinishedState.class);
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_ECU_UPDATE_MCPU_ERROR() throws Exception {
        processMessage_SM_MESSAGE_ECU_UPDATE_MCPU_ERROR();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED() {
        mockPackageVersionInfo.isSXMUpdatePresent = true;
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockOuterFacade.getConditionChecker()).thenReturn(mock(ConditionChecker.class));
        assertTrue(installationMCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED_else_clause() {
        when(mockOuterFacade.getConditionChecker()).thenReturn(mock(ConditionChecker.class));
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        assertTrue(installationMCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED_isSxmPresent() {
        mockPackageVersionInfo.isSXMUpdatePresent = true;
        when(mockOuterFacade.getConditionChecker()).thenReturn(mock(ConditionChecker.class));
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        assertTrue(installationMCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_MCPU_COMPLETED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_MCPU_SYNC_FINISHED() {
        assertTrue(installationMCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_MCPU_UPDATE_AB_SYNC_FINISHED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_VCPU_IS_UNPACKED() {
        assertTrue(installationMCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_VCPU_IS_UNPACKED)));
        verify(mockStateMachine).transitionTo(InstallationVCPUState.class);
    }

    @Test
    public void processMessage_SM_MESSAGE_VCPU_IS_NOT_UNPACKED() {
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        assertTrue(installationMCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_VCPU_IS_NOT_UNPACKED)));
        verify(mockStateMachine).transitionTo(UpdateFinishedState.class);
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(installationMCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED)));
    }

    @Test
    public void  enter(){
        installationMCPUState.enter();
        verify(mockIUpdater).startUpdate(any());
    }
}
