/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.content.Intent;
import android.hardware.boot.V1_0.IBootControl;
import android.os.Message;
import android.os.Handler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.mockito.expectation.PowerMockitoStubber;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateStatus;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.ELockFile;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.BrickCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.FOTAErrorStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater;
import com.mitsubishielectric.ahu.appservice.ota.google.arbiter.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;
import com.mitsubishielectric.ahu.appservice.ota.google.usb.UpdateSettings;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL","com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater", "android.hardware.boot.V1_0.IBootControl"})
@PrepareForTest({MelcoPL.class, WhatsNew.class, UpdateSettings.class, BootControl.class, IBootControl.class, InstallationVCPUState.class})
public class InstallationVCPUStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private BrickCounter mockBrickCounter;
    @Mock private LogdogAdapter mockLogdogAdapter;
    @Mock private VCPUUpdater mockVcpuUpdater;
    @Mock private WhatsNew mockWhatsNew;
    @Mock private InstallRetryCounter mockInstallRetryCounter;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private PackageVersionInfo mockPackageVersionInfo;
    @Mock private VCPUVersion mockVCPUVersion;
    @Mock private BootControl mockBootControl;
    @Mock private VersionStore mockVersionStore;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;

    private InstallationVCPUState installationVCPUState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, Object obj, int arg1 ,int arg2) {
        return Message.obtain(mock(Handler.class), message.val, arg1, arg2, obj);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.mockStatic(UpdateSettings.class);
        PowerMockito.mockStatic(BootControl.class);
        PowerMockito.mockStatic(IBootControl.class);
        when(mockOuterFacade.getVCPUUpdater()).thenReturn(mockVcpuUpdater);
        when(mockOuterFacade.getBrickCounter()).thenReturn(mockBrickCounter);
        when(mockOuterFacade.getWhatsNew()).thenReturn(mockWhatsNew);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        when(mockOuterFacade.getLogdogAdapter()).thenReturn(mockLogdogAdapter);
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        when(mockOuterFacade.getVersionStore()).thenReturn(mockVersionStore);
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);
        PowerMockito.when(UpdateSettings.getUseLDT()).thenReturn(false);

        installationVCPUState = new InstallationVCPUState( mockStateMachine, mockOuterFacade);
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_ONGOING_on_enter() {
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        installationVCPUState.enter();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_VCPU_PROGRESS() {
        assertTrue(installationVCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_PROGRESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_VCPU_ERROR_is_Revert_boot_on_error_true() throws Exception {
        mockStateMachine.mIsRevertBootOnError = true;
        PowerMockito.whenNew(BootControl.class).withAnyArguments().thenReturn(mockBootControl);
        PowerMockito.when(mockBootControl.getCurrentSlot()).thenReturn(-1);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        doNothing().when(mockArbiterServiceController).installationFinished();
        when(mockOuterFacade.getBrickCounter()).thenReturn(mockBrickCounter);
        PowerMockito.doNothing().when(MelcoPL.class, "setUpdateStatus", any(UpdateStatus.class));
        when(mockOuterFacade.getLogdogAdapter()).thenReturn(mockLogdogAdapter);
        assertTrue(installationVCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_ERROR)));
    }

    @Test
    public void testStateEnter_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_ECU_UPDATE_VCPU_ERROR_1() throws Exception {
        processMessage_SM_MESSAGE_ECU_UPDATE_VCPU_ERROR_is_Revert_boot_on_error_true();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_VCPU_ERROR_is_Revert_boot_on_error_false() throws Exception {
        assertFalse(mockStateMachine.mIsRevertBootOnError);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        doNothing().when(mockArbiterServiceController).installationFinished();
        when(mockOuterFacade.getBrickCounter()).thenReturn(mockBrickCounter);
        PowerMockito.doNothing().when(MelcoPL.class, "setUpdateStatus", any(UpdateStatus.class));
        when(mockOuterFacade.getLogdogAdapter()).thenReturn(mockLogdogAdapter);
        assertTrue(installationVCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_ERROR)));
    }

    @Test
    public void testStateEnter_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_ECU_UPDATE_VCPU_ERROR_2() throws Exception {
        processMessage_SM_MESSAGE_ECU_UPDATE_VCPU_ERROR_is_Revert_boot_on_error_false();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED() {
        assertFalse(installationVCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED_UPDATE_COMPLETE_PHASE_2() {
        assertTrue(installationVCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED, "result", 1, 0x01)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED_UPDATE_COMPLETE_PHASE_3() {
        assertFalse(installationVCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED, "result", 1, 0x03)));
    }


    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_PHASE_FINAL(){
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        assertTrue(installationVCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED,"result", 1, Integer.MAX_VALUE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_PHASE_FINAL_AUTOLOG() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        PowerMockito.when(UpdateSettings.getAutoLogAfterUpdateSuccess()).thenReturn(true);
        assertTrue(installationVCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_VCPU_COMPLETED,"result", 1, Integer.MAX_VALUE)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(installationVCPUState.processMessage(getMessage(SMMessage.SM_MESSAGE_PACKAGE_UNPACK_ERROR)));
    }

    @Test
    public void enter(){
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        installationVCPUState.enter();
        verify(mockVcpuUpdater).startUpdate(any(), eq(false));
    }
}
