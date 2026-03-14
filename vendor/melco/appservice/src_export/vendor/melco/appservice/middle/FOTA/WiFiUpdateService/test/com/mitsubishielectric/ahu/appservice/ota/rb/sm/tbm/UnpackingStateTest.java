/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm.tbm;

import android.os.Bundle;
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

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.UpdateArbiter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.FOTAErrorStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PostponeCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WhatsNew;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.WifiConfig;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageInfoHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.MCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.ArbiterServiceController;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.WifiIsmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.unpack.Unpacker;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL",
        "android.os.Bundle", "android.util.ArrayMap",
        "android.os.BaseBundle"
})
@PrepareForTest({MelcoPL.class, WhatsNew.class, Bundle.class })
public class UnpackingStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private FOTAStateMachine mockStateMachine;
    @Mock private FOTAErrorStore mockFOTAErrorStore;
    @Mock private Unpacker mockUnpacker;
    @Mock private PackageInfoHelper mockPackageInfoHelper;
    @Mock private PostponeCounter mockPostponeCounter;
    @Mock private UpdateArbiter mockUpdateArbiter;
    @Mock private PackageVersionInfo mockPackageVersionInfo;
    @Mock private UpdateStateManager moockUpdateStateManager;
    @Mock private WifiConfig mockWifiConfig;
    @Mock private ArbiterServiceController mockArbiterServiceController;
    @Mock private WifiIsmAdapter mockWifiIsmAdapter;
    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private PowerLossResumeCounter mockPowerLossResumeCounter;
    @Mock private VersionStore mockVersionStore;

    private UnpackingState mUnpackingState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    private Message getMessage(SMMessage message, int arg1, int arg2) {
        return Message.obtain(mock(Handler.class), message.val, arg1, arg2);
    }

    private Message getMessage(SMMessage message, int arg1, int arg2, Bundle bundle) {
        Message msg = Message.obtain(mock(Handler.class), message.val, arg1, arg2);
        msg.setData(bundle);
        return msg;
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(MelcoPL.class);
        when(mockOuterFacade.getUnpacker()).thenReturn(mockUnpacker);
        when(mockOuterFacade.getFOTAErrorStore()).thenReturn(mockFOTAErrorStore);
        when(mockOuterFacade.getPackageInfoHelper()).thenReturn(mockPackageInfoHelper);
        when(mockOuterFacade.getPostponeCounter()).thenReturn(mockPostponeCounter);
        when(mockOuterFacade.getUpdateArbiter()).thenReturn(mockUpdateArbiter);
        when(mockOuterFacade.getUpdateStateManager()).thenReturn(moockUpdateStateManager);
        when(mockOuterFacade.getArbitrationController()).thenReturn(mockArbiterServiceController);
        when(mockOuterFacade.getIsmAdapter()).thenReturn(mockWifiIsmAdapter);
        when(mockOuterFacade.getSmmAdapter()).thenReturn(mockSmmAdapter);
        when(mockOuterFacade.getPowerLossResumeCounter()).thenReturn(mockPowerLossResumeCounter);
        when(mockOuterFacade.getVersionStore()).thenReturn(mockVersionStore);

        mUnpackingState = new UnpackingState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_super_call_true() {
        when(mockOuterFacade.getWifiConfig()).thenReturn(mockWifiConfig);
        assertTrue(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_SUBSCRIBE_SYSTEM_STATE_RETRY)));
    }

    @Test
    public void processMessage_SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST() {
        when(moockUpdateStateManager.getUpdatePackageName()).thenReturn("");
        assertTrue(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST)));
    }

    @Test
    public void processMessage_SM_MESSAGE_UNPACK_STARTED() {
        assertTrue(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_UNPACK_STARTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_UNPACK_ERROR() {
        assertTrue(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_UNPACK_ERROR,1,2)));
    }

    @Test
    public void processMessage_SM_MESSAGE_UNPACK_SUCCESS() {
        Bundle mockBundle = PowerMockito.mock(Bundle.class);
        when(mockBundle.getSerializable(anyString())).thenReturn(mockPackageVersionInfo);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageVersionInfo.getMcpuSoftware_PN_MCPU()).thenReturn(mock(MCPUVersion.class));
        when(mockPackageVersionInfo.getVcpuSoftware_PN_VCPU()).thenReturn(mock(VCPUVersion.class));
        assertTrue(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_UNPACK_SUCCESS,1,2, mockBundle)));
    }


    @Test
    public void processMessage_SM_MESSAGE_UNPACK_SUCCESS_isMcpuUnpacked() {
        Bundle mockBundle = PowerMockito.mock(Bundle.class);
        when(mockBundle.getSerializable(anyString())).thenReturn(mockPackageVersionInfo);
        when(mockPackageInfoHelper.getPackageInfo()).thenReturn(mockPackageVersionInfo);
        when(mockPackageInfoHelper.isMCPUunpacked()).thenReturn(true);
        assertTrue(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_UNPACK_SUCCESS,1,2, mockBundle)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_RESUMED() {
        assertTrue(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_RESUMED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_ISM_CONNECTED() {
        assertTrue(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_ISM_CONNECTED)));
    }

    @Test
    public void processMessage_SM_MESSAGE_UNPACK_STATE_STUCKED() {
        assertTrue(mUnpackingState.processMessage(getMessage(SMMessage.SM_MESSAGE_UNPACK_STATE_STUCKED)));
    }

    @Test
    public void enter() {
        mUnpackingState.enter();
        verify(mockPostponeCounter).resetCount();
        verify(mockUpdateArbiter).lockFOTAUpdate();
    }

    @Test
    public void exit(){
        mUnpackingState.exit();
        verify(mockStateMachine).removeSMMessages(SMMessage.SM_MESSAGE_UNPACK_STATE_STUCKED);
    }
}
