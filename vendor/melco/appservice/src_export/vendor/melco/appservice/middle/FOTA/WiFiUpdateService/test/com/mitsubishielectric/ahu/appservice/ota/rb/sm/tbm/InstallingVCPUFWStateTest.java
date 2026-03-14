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
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateSyncLock;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.BrickCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.FOTAErrorStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.UpdateSyncRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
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
public class InstallingVCPUFWStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private BrickCounter mockBrickCounter;
    @Mock private InstallRetryCounter mockInstallRetryCounter;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private PackageVersionInfo mockPackageVersionInfo;
    @Mock private VCPUVersion mockVCPUVersion;
    @Mock private IUpdater mockIUpdater;
    @Mock private FOTAErrorStore mockFOTAErrorStore;
    @Mock private WhatsNew mockWhatsNew;
    @Mock private PrefsPersister mockPrefsPersister;
    @Mock private UpdateStateManager mockUpdateStateManager;
    @Mock private LogdogAdapter mockLogdogAdapter;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private WifiIsmAdapter mockWifiIsmAdapter;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private PowerLossResumeCounter mockPowerLossResumeCounter;
    @Mock private UpdateSyncRetryCounter mockUpdateSyncRetryCounter;
    @Mock private UpdateSyncLock mockUpdateSyncLock;

    private InstallingVCPUFWState mInstallingVCPUFWState;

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
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockWifiIsmAdapter);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getPowerLossResumeCounter()).thenReturn(mockPowerLossResumeCounter);
        when(mockOuterFacade.getUpdateSyncRetryCounter()).thenReturn(mockUpdateSyncRetryCounter);
        when(mockOuterFacade.getUpdateSyncLock()).thenReturn(mockUpdateSyncLock);

        mInstallingVCPUFWState = new InstallingVCPUFWState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST(){
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_START(){
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mock(VCPUVersion.class));
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_START)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_PROGRESS() {
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS,1,1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_PROGRESS_ecu_type_mcpu() {
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS,0,1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_ERROR() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR, 1, 1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_ERROR_second_condition_false() {
        when(mockInstallRetryCounter.getCount()).thenReturn(2);
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR, 1, 1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_ERROR_first_condition_false() {
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR, 0, 1)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_1() {
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED, 1, 1)));

    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_2() {
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED, 1, 2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_3() {
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED, 1, 3)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_final() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED, 1, Integer.MAX_VALUE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_phase_final_autolog() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mockVCPUVersion);
        PowerMockito.when(MelcoPL.getAutoLogAfterUpdateSuccess()).thenReturn(true);
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED, 1, Integer.MAX_VALUE)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_Not_Handled() {
        assertFalse(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED, 1, 0)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_CONNECTED() {
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED() {
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_VCPU_INSTALLATION_STATE_STUCKED() {
        assertTrue(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_VCPU_INSTALLATION_STATE_STUCKED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mInstallingVCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_UNPACK_ERROR)));
    }

    @Test
    public void enter() {
        mInstallingVCPUFWState.enter();
        verify(mockInstallRetryCounter).resetCount();
    }

    @Test
    public void exit() {
        mInstallingVCPUFWState.exit();
    }
}
