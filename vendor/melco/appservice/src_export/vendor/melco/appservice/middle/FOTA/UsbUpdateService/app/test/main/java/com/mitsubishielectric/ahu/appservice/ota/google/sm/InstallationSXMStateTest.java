/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.ELockFile;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateSyncLock;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.sxm.SiriusXMUpdater;
import com.mitsubishielectric.ahu.appservice.ota.google.arbiter.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.google.hmi.UsbHmINotifier;
import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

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
public class InstallationSXMStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private InstallRetryCounter mockInstallRetryCounter;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private PackageVersionInfo mockPackageVersionInfo;
    @Mock private VCPUVersion mockVCPUVersion;
    @Mock private LogdogAdapter mockLogdogAdapter;
    @Mock private UsbHmINotifier mockIHMINotifier;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private ConditionChecker mockConditionChecker;
    @Mock private SiriusXMUpdater mockSiriusXMUpdater;
    @Mock private VersionStore mockVersionStore;
    @Mock private WhatsNew mockWhatsNew;
    @Mock private UpdateSyncLock mockUpdateSyncLock;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;

    private InstallationSXMState mInstallingSXMState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, int arg1, int arg2) {
        return Message.obtain(mock(Handler.class), message.val, arg1, arg2);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);
        PowerMockito.mockStatic(ELockFile.class);
        when(mockOuterFacade.getLogdogAdapter()).thenReturn(mockLogdogAdapter);
        when(mockOuterFacade.getHMINotifier()).thenReturn(mockIHMINotifier);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getConditionChecker()).thenReturn(mockConditionChecker);
        when(mockOuterFacade.getSiriusXMUpdater()).thenReturn(mockSiriusXMUpdater);
        when(mockOuterFacade.getWhatsNew()).thenReturn(mockWhatsNew);
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        when(mockOuterFacade.getVersionStore()).thenReturn(mockVersionStore);
        when(mockOuterFacade.getUpdateSyncLock()).thenReturn(mockUpdateSyncLock);
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);

        mInstallingSXMState = new InstallationSXMState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void enter() {
        mInstallingSXMState.enter();
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_ONGOING_on_enter() {
        mInstallingSXMState.enter();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_ONGOING);
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_PROGRESS() {
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_PROGRESS,1,1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_PROGRESS_ecu_type_mcpu() {
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_PROGRESS,0,1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_ERROR() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_ERROR, 1, 1)));
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FAILED_DURING_INSTALL_on_SM_MESSAGE_ECU_UPDATE_ERROR() throws Exception {
        processMessage_SM_MESSAGE_ECU_UPDATE_ERROR();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_DURING_INSTALL);
    }

    @Test
    public void processMessage_SM_MESSAGE_VCPU_UNPACKED() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_VCPU_IS_UNPACKED, 1, 1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_VCPU_NOT_UNPACKED() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_VCPU_IS_NOT_UNPACKED, 1, 1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_ERROR_second_condition_false() {
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_ERROR, 1, 2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_ERROR_first_condition_false() {
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_ERROR, 0, 1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_1() {
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_COMPLETED, 1, 1)));

    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_2() {
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_COMPLETED, 1, 2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_3() {
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_COMPLETED, 1, 3)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_final() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_COMPLETED, 1, Integer.MAX_VALUE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_final_autolog() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        PowerMockito.when(MelcoPL.getAutoLogAfterUpdateSuccess()).thenReturn(true);
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_COMPLETED, 1, Integer.MAX_VALUE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_Not_Handled() {
        assertTrue(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_SXM_COMPLETED, 1, 0)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mInstallingSXMState.processMessage(getMessage(SMMessage.SM_MESSAGE_AUTO_UPDATE_ENABLED_PROGRESS_DELAYED)));
    }

    @Test
    public void exit() {
        mInstallingSXMState.exit();
    }
}
