/*
* COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

package com.fca.uconnectservice.connections.ism;

import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_OFF;
import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_ON;
import static com.fca.uconnect.managers.IVariantInfo.VALUE_STATE_SNA;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest.NO_WAIT;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest.WAIT_REQUIRED;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest(
        fullyQualifiedNames = {
            "com.fca.uconnectservice.connections.ism.InfortaimentStateManager*"
        },
        value = {
            ApplicationManager.class,
            Binder.class,
            ConnectivityManager.class,
            TbmControllerManager.class,
            NetworkCapabilities.class,
            SuspendToRamController.class,
            VarianInfoManager.class
        })
@SuppressStaticInitializationFor({
        "com.fca.uconnectservice.suspendtoram.SuspendToRamController",
        "com.fca.uconnectservice.connections.variantinfo.VarianInfoManager",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.net.ConnectivityManager"})
@RunWith(PowerMockRunner.class)
public class InfortaimentStateManagerTest {

    @Mock private IInfotainmentStateManagerService mServiceMock;

    @Mock private Context mContextMock;

    @Mock private VarianInfoManager mViManagerMock;

    @Mock private SuspendToRamController mStrControllerMock;

    @Mock private ConnectivityManager mConnectivityManagerMock;

    @Mock private ISystemStateListener mSystemStateListenerMock;

    @Mock private ApplicationManager mApplicationManagerMock;

    @Mock private TbmControllerManager mTbmManagerMock;

    private InfortaimentStateManager mManager;

    private IECallStatusListener mECallStatusListener;

    @Before
    public void before() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(SuspendToRamController.class);
        mockStatic(MLog.class);
        mockStatic(ApplicationManager.class);
        mockStatic(VarianInfoManager.class);

        when(SuspendToRamController.getInstance()).thenReturn(mStrControllerMock);
        when(mStrControllerMock.getSystemStateListener()).thenReturn(mSystemStateListenerMock);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);
        when(mContextMock.getSystemService(Context.CONNECTIVITY_SERVICE))
                .thenReturn(mConnectivityManagerMock);
        when(VarianInfoManager.getInstance()).thenReturn(mViManagerMock);
        whenNew(TbmControllerManager.class).withNoArguments().thenReturn(mTbmManagerMock);

        mManager = new InfortaimentStateManager();
        mManager.setService(mServiceMock);

        /*
         * Obtain the mECallStatusListener (it is a private field of InfortaimentStateManager);
         * InfortaimentStateManager passes it to IInfotainmentStateManagerService during
         * the subscribeECallStatus() call.
         */
        doAnswer(inv -> {
            mECallStatusListener = inv.getArgument(0, IECallStatusListener.class);
            return (Void) null;
        }).when(mServiceMock).subscribeECallStatus(any());
        mManager.subscribeECallStatus();
    }

    @Test
    public void REF_30791_UT_001_sendShutDownRequestOn_suspended_sdtr_is_not_allowed()
            throws RemoteException {
        when(mStrControllerMock.isRestoreMustBeInterrupted()).thenReturn(true);
        setupShutDownTimerRequestAllowed(false);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_002_sendShutDownRequestOn_not_suspended_sdtr_is_not_allowed()
            throws RemoteException {
        when(mStrControllerMock.isRestoreMustBeInterrupted()).thenReturn(false);
        setupShutDownTimerRequestAllowed(false);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_003_sendShutDownRequestOn_suspended_sdtr_is_allowed()
            throws RemoteException {
        when(mStrControllerMock.isRestoreMustBeInterrupted()).thenReturn(true);
        setupShutDownTimerRequestAllowed(true);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_004_sendShutDownRequestOn_not_suspended_sdtr_is_allowed()
            throws RemoteException {
        when(mStrControllerMock.isRestoreMustBeInterrupted()).thenReturn(false);
        setupShutDownTimerRequestAllowed(true);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock).shutDownTimerRequestChanged(WAIT_REQUIRED);
    }

    @Test
    public void REF_30791_UT_005_sendShutDownRequestOff_sdtr_is_allowed() throws RemoteException {
        setupShutDownTimerRequestAllowed(true);

        mManager.sendShutDownRequestOff(mContextMock);

        verify(mServiceMock).shutDownTimerRequestChanged(NO_WAIT);
    }

    @Test
    public void REF_30791_UT_006_sendShutDownRequestOff_sdtr_is_not_allowed()
            throws RemoteException {
        setupShutDownTimerRequestAllowed(false);

        mManager.sendShutDownRequestOff(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_007_subscribeECallStatus() {
        // Should be set to not-null value as a result of the subscribeECallStatus call.
        mECallStatusListener = null;

        mManager.subscribeECallStatus();

        assertNotNull(mECallStatusListener);
    }

    @Test
    public void REF_30791_UT_008_subscribeECallStatus_nulled_service() {
        /*
         * Should not be set to not-null value as the subscribeECallStatus call is expected to be
         * skipped due to nulled sirvice.
         */
        mECallStatusListener = null;
        mManager.setService(null);

        mManager.subscribeECallStatus();

        assertNull(mECallStatusListener);
    }

    @Test
    public void REF_30791_UT_009_subscribeECallStatus_remoteException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceMock).subscribeECallStatus(mECallStatusListener);

        mManager.subscribeECallStatus();

        // If we got here, then the verification is OK as no RemoteException was on this level.
    }

    @Test
    public void REF_30791_UT_0010_unsubscribeECallStatus() throws RemoteException {
        mManager.unsubscribeECallStatus();

        verify(mServiceMock).unsubscribeECallStatus(mECallStatusListener);
    }

    @Test
    public void REF_30791_UT_011_unsubscribeECallStatus_nulled_service() throws RemoteException {
        mManager.setService(null);

        mManager.unsubscribeECallStatus();

        verify(mServiceMock, never()).unsubscribeECallStatus(mECallStatusListener);
    }

    @Test
    public void REF_30791_UT_012_unsubscribeECallStatus_remoteException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceMock).unsubscribeECallStatus(mECallStatusListener);

        mManager.unsubscribeECallStatus();

        // If we got here, then the verification is OK as no RemoteException was on this level.
    }

    @Test
    public void REF_30791_UT_013_subscribeSystemStatusChange() throws RemoteException {
        mManager.subscribeSystemStatusChange();

        verify(mServiceMock).subscribeSystemState(mSystemStateListenerMock);
    }

    @Test
    public void REF_30791_UT_014_subscribeSystemStatusChange_nulled_service()
            throws RemoteException {
        mManager.setService(null);

        mManager.subscribeSystemStatusChange();

        verify(mServiceMock, never()).subscribeSystemState(mSystemStateListenerMock);
    }

    @Test
    public void REF_30791_UT_015_subscribeSystemStatusChange_remoteException()
            throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceMock).subscribeSystemState(mSystemStateListenerMock);

        mManager.subscribeSystemStatusChange();

        // If we got here, then the verification is OK as no RemoteException was on this level.
    }

    @Test
    public void REF_30791_UT_016_unsubscribeSystemStatusChange() throws RemoteException {
        mManager.unsubscribeSystemStatusChange();

        verify(mServiceMock).unsubscribeSystemState(mSystemStateListenerMock);
    }

    @Test
    public void REF_30791_UT_017_unsubscribeSystemStatusChange_nulled_service()
            throws RemoteException {
        mManager.setService(null);

        mManager.unsubscribeSystemStatusChange();

        verify(mServiceMock, never()).unsubscribeSystemState(mSystemStateListenerMock);
    }

    @Test
    public void REF_30791_UT_018_unsubscribeSystemStatusChange_remoteException()
            throws RemoteException {
        doThrow(RemoteException.class)
                .when(mServiceMock).unsubscribeSystemState(mSystemStateListenerMock);

        mManager.unsubscribeSystemStatusChange();

        // If we got here, then the verification is OK as no RemoteException was on this level.
    }

    @Test
    public void REF_30791_UT_019_onECallStatusChanged_ismCall_on_tbmCall_false()
            throws RemoteException {
        when(mTbmManagerMock.getEcallStatusFromTbm()).thenReturn(false);

        mECallStatusListener.onECallStatusChanged(EECallStatus.LEGISLATIVE_ON);

        verify(mApplicationManagerMock).setECALL_ACTIVE(true);
    }

    @Test
    public void REF_30791_UT_020_onECallStatusChanged_ismCall_on_tbmCall_true()
            throws RemoteException {
        when(mTbmManagerMock.getEcallStatusFromTbm()).thenReturn(true);

        mECallStatusListener.onECallStatusChanged(EECallStatus.LEGISLATIVE_ON);

        verify(mApplicationManagerMock).setECALL_ACTIVE(true);
    }

    @Test
    public void REF_30791_UT_021_onECallStatusChanged_ismCall_off_tbmCall_false()
            throws RemoteException {
        when(mTbmManagerMock.getEcallStatusFromTbm()).thenReturn(false);

        mECallStatusListener.onECallStatusChanged(EECallStatus.OFF);

        verify(mApplicationManagerMock).setECALL_ACTIVE(false);
    }

    @Test
    public void REF_30791_UT_022_onECallStatusChanged_ismCall_off_tbmCall_true()
            throws RemoteException {
        when(mTbmManagerMock.getEcallStatusFromTbm()).thenReturn(true);

        mECallStatusListener.onECallStatusChanged(EECallStatus.OFF);

        verify(mApplicationManagerMock).setECALL_ACTIVE(true);
    }

    @Test
    public void REF_30791_UT_023_onECallStatusChanged_ismCall_null_tbmCall_false()
            throws RemoteException {
        when(mTbmManagerMock.getEcallStatusFromTbm()).thenReturn(false);

        mECallStatusListener.onECallStatusChanged(null);

        verifyNoInteractions(mApplicationManagerMock);
    }

    @Test
    public void REF_30791_UT_024_onECallStatusChanged_ismCall_null_tbmCall_true()
            throws RemoteException {
        when(mTbmManagerMock.getEcallStatusFromTbm()).thenReturn(true);

        mECallStatusListener.onECallStatusChanged(null);

        verifyNoInteractions(mApplicationManagerMock);
    }

    @Test
    public void REF_30791_UT_025_onECallStatusChanged_ismCall_unsupported_enum_tbmCall_false()
            throws RemoteException {
        when(mTbmManagerMock.getEcallStatusFromTbm()).thenReturn(false);

        mECallStatusListener.onECallStatusChanged(EECallStatus.PRIVATE_ON);

        verifyNoInteractions(mApplicationManagerMock);
    }

    @Test
    public void REF_30791_UT_026_onECallStatusChanged_ismCall_unsupported_enum_tbmCall_true()
            throws RemoteException {
        when(mTbmManagerMock.getEcallStatusFromTbm()).thenReturn(true);

        mECallStatusListener.onECallStatusChanged(EECallStatus.PRIVATE_ON);

        verifyNoInteractions(mApplicationManagerMock);
    }

    @Test
    public void REF_30791_UT_027_isECallFromIsm() throws RemoteException {
        setSECallStatusFromIsmTo(true);

        assertTrue(mManager.isECallFromIsm());

        setSECallStatusFromIsmTo(false);

        assertFalse(mManager.isECallFromIsm());
    }

    @Test
    public void REF_30791_UT_028_sendShutDownRequest_on() throws RemoteException {
        setupShutDownTimerRequestAllowed(true);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock).shutDownTimerRequestChanged(WAIT_REQUIRED);
    }

    @Test
    public void REF_30791_UT_029_sendShutDownRequest_off_nulled_service() throws RemoteException {
        setupShutDownTimerRequestAllowed(true);
        mManager.setService(null);

        mManager.sendShutDownRequestOff(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_030_sendShutDownRequest_on_nulled_service() throws RemoteException {
        setupShutDownTimerRequestAllowed(true);
        mManager.setService(null);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_031_sendShutDownRequest_off_remoteException() throws RemoteException {
        setupShutDownTimerRequestAllowed(true);
        doThrow(RemoteException.class).when(mServiceMock).shutDownTimerRequestChanged(NO_WAIT);

        mManager.sendShutDownRequestOff(mContextMock);

        // If we got here, then the verification is OK as no RemoteException was on this level.
    }

    @Test
    public void REF_30791_UT_032_sendShutDownRequest_on_remoteException() throws RemoteException {
        setupShutDownTimerRequestAllowed(true);
        doThrow(RemoteException.class)
                .when(mServiceMock).shutDownTimerRequestChanged(WAIT_REQUIRED);

        mManager.sendShutDownRequestOn(mContextMock);

        // If we got here, then the verification is OK as no RemoteException was on this level.
    }

    @Test
    public void REF_30791_UT_033_sendShutDownRequest_tbm_false_tbmNet_false()
            throws RemoteException {
        setupTbmPresence(false);
        setupTbmNetworkAvailable(false);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_034_sendShutDownRequest_tbm_true_tbmNet_false()
            throws RemoteException {
        setupTbmPresence(true);
        setupTbmNetworkAvailable(false);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_035_sendShutDownRequest_tbm_false_tbmNet_true()
            throws RemoteException {
        setupTbmPresence(false);
        setupTbmNetworkAvailable(true);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_036_sendShutDownRequest_tbm_not_on_values()
            throws RemoteException {
        int[] notOnValues = new int[] {
                VALUE_STATE_OFF, VALUE_STATE_SNA, Integer.MIN_VALUE, Integer.MAX_VALUE,
                42, 124, 16384, -78459,
        };
        setupTbmNetworkAvailable(true);

        for (int v : notOnValues) {
            when(mViManagerMock.getTBMPresent()).thenReturn(v);
            mManager.sendShutDownRequestOn(mContextMock);
        }

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_037_isTbmNetworkAvailable_nulled_connectivityManager()
            throws RemoteException {
        setupTbmPresence(true);
        when(mContextMock.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(null);

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_038_isTbmNetworkAvailable_no_networks_at_all() throws RemoteException {
        setupTbmPresence(true);
        when(mConnectivityManagerMock.getAllNetworks()).thenReturn(new Network[] {});

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_039_isTbmNetworkAvailable_no_acceptable_network()
            throws RemoteException {
        setupTbmPresence(true);
        Network onlyTcu = mockNetwork(true, false, false);
        Network onlyInternet = mockNetwork(false, true, false);
        when(mConnectivityManagerMock.getAllNetworks()).thenReturn(new Network[] {
                onlyTcu, onlyInternet,
        });

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_040_isTbmNetworkAvailable_acceptable_not_available()
            throws RemoteException {
        setupTbmPresence(true);
        Network notAvailable = mockNetwork(true, true, false);
        when(mConnectivityManagerMock.getAllNetworks()).thenReturn(new Network[] {notAvailable});

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_041_isTbmNetworkAvailable_acceptable_and_available()
            throws RemoteException {
        setupTbmPresence(true);
        Network good = mockNetwork(true, true, true);
        when(mConnectivityManagerMock.getAllNetworks()).thenReturn(new Network[] {good});

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock).shutDownTimerRequestChanged(any());
    }

    @Test
    public void REF_30791_UT_042_isTbmNetworkAvailable_nulled_net_info() throws RemoteException {
        setupTbmPresence(true);
        Network noNetInfo = mock(Network.class);
        NetworkCapabilities netCap = mock(NetworkCapabilities.class);
        when(mConnectivityManagerMock.getNetworkCapabilities(noNetInfo)).thenReturn(netCap);
        when(netCap.hasCapability(NetworkCapabilities.NET_CAPABILITY_TCU)).thenReturn(true);
        when(netCap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)).thenReturn(true);
        when(mConnectivityManagerMock.getNetworkInfo(noNetInfo)).thenReturn(null);
        when(mConnectivityManagerMock.getAllNetworks()).thenReturn(new Network[] {noNetInfo});

        mManager.sendShutDownRequestOn(mContextMock);

        verify(mServiceMock, never()).shutDownTimerRequestChanged(any());
    }

    private void setupTbmNetworkAvailable(boolean available) {
        Network network = mockNetwork(available, available, available);
        when(mConnectivityManagerMock.getAllNetworks()).thenReturn(new Network[] {network});
    }

    private Network mockNetwork(boolean tcu, boolean internet, boolean isAvailable) {
        Network network = mock(Network.class);
        NetworkCapabilities netCap = mock(NetworkCapabilities.class);
        NetworkInfo netInfo = mock(NetworkInfo.class);
        when(mConnectivityManagerMock.getNetworkCapabilities(network)).thenReturn(netCap);
        when(netCap.hasCapability(NetworkCapabilities.NET_CAPABILITY_TCU)).thenReturn(tcu);
        when(netCap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
                .thenReturn(internet);
        when(mConnectivityManagerMock.getNetworkInfo(network)).thenReturn(netInfo);
        when(netInfo.isAvailable()).thenReturn(isAvailable);
        return network;
    }

    private void setupTbmPresence(boolean present) {
        int tbmPresentValue = present ? VALUE_STATE_ON : VALUE_STATE_OFF;
        when(mViManagerMock.getTBMPresent()).thenReturn(tbmPresentValue);
    }

    private void setupShutDownTimerRequestAllowed(boolean allowed) {
        setupTbmNetworkAvailable(allowed);
        setupTbmPresence(allowed);
    }

    private void setSECallStatusFromIsmTo(boolean isOn) throws RemoteException {
        when(mTbmManagerMock.getEcallStatusFromTbm()).thenReturn(false);
        mECallStatusListener.onECallStatusChanged(
                isOn ? EECallStatus.LEGISLATIVE_ON : EECallStatus.OFF);
    }

}
