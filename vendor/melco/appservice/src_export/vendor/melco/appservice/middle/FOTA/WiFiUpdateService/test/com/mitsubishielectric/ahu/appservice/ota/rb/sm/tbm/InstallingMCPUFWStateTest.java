/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateSyncLock;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.FOTAErrorStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.InstallRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.common.services.FeatureSet;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL"})
@PrepareForTest({MelcoPL.class, FeatureSet.class})
public class InstallingMCPUFWStateTest {
    @Mock private OuterFacade mockOuterFacade;
    @Mock private OuterFacade.Initializer mockInitializer;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private InstallRetryCounter mockInstallRetryCounter;
    @Mock private IUpdater mockIUpdater;
    @Mock private FOTAErrorStore mockFOTAErrorStore;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private PackageVersionInfo mockPackageVersionInfo;
    @Mock private FeatureSet mockFeatureSet;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private WifiIsmAdapter mockWifiIsmAdapter;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private PowerLossResumeCounter mockPowerLossResumeCounter;
    @Mock private UpdateSyncLock mockUpdateSyncLock;

    private InstallingMCPUFWState mInstallingMCPUFWState;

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
        PowerMockito.mockStatic(FeatureSet.class);
        when(mockOuterFacade.getInstallRetryCounter()).thenReturn(mockInstallRetryCounter);
        when(mockOuterFacade.getMCPUUpdater()).thenReturn(mockIUpdater);
        when(mockOuterFacade.getFOTAErrorStore()).thenReturn(mockFOTAErrorStore);
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        when(mockOuterFacade.getPackageInfoHelper().getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockOuterFacade.getInitializer()).thenReturn(mockInitializer);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockWifiIsmAdapter);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getPowerLossResumeCounter()).thenReturn(mockPowerLossResumeCounter);
        when(mockOuterFacade.getUpdateSyncLock()).thenReturn(mockUpdateSyncLock);

        mInstallingMCPUFWState = new InstallingMCPUFWState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST(){
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_SM_MESSAGE_ECU_UPDATE_START(){
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_START)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_PROGRESS(){
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS,0,2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_PROGRESS_ecu_type_vcpu(){
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS,1,2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_ERROR() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR,0,2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_ERROR_False_Condition() {
        when(mockInstallRetryCounter.getCount()).thenReturn(2);
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR,0,2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_ERROR_ecu_type_vcpu() {
        when(mockInstallRetryCounter.getCount()).thenReturn(0);
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR,1,2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_NO_SXM() {
        mockPackageVersionInfo.isSXMUpdatePresent = false;
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED,0,2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_SXM() {
        mockPackageVersionInfo.isSXMUpdatePresent = true;
        PowerMockito.when(FeatureSet.getInstance()).thenReturn(mockFeatureSet);
        PowerMockito.when(mockFeatureSet.isSXMPresent()).thenReturn(true);
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED,0,2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ECU_UPDATE_COMPLETED_ecu_type_vcpu() {
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED,1,2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESMED() {
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_CONNECTED() {
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_MCPU_INSTALLATION_STATE_STUCKED(){
        assertTrue(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_MCPU_INSTALLATION_STATE_STUCKED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mInstallingMCPUFWState.processMessage(getMessage(SMMessage.SM_MESSAGE_UNPACK_ERROR)));
    }

    @Test
    public void exit(){
        mInstallingMCPUFWState.exit();
        verify(mockStateMachine).removeSMMessages(SMMessage.SM_MESSAGE_MCPU_INSTALLATION_STATE_STUCKED);
    }

    @Test
    public void enter(){
        mInstallingMCPUFWState.enter();
        verify(mockStateMachine).sendSMMessageDelayed(SMMessage.SM_MESSAGE_MCPU_INSTALLATION_STATE_STUCKED,
                FOTAStateMachine.INSTALL_STATE_STUCK_TIMEOUT_MSEC);
    }
}
