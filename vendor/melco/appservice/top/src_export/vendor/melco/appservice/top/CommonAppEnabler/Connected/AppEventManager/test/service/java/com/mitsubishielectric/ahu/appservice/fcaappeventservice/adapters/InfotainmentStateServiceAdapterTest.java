/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaappeventservice.adapters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.fcaappeventservice.adapters.InfotainmentStateServiceAdapter;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({InfotainmentStateServiceAdapter.class, IInfotainmentStateManagerService.class,
        ISystemStateListener.class, FirmwareEventsManager.class})
public class InfotainmentStateServiceAdapterTest {

    @Mock IInfotainmentStateManagerService mIInfotainmentStateManagerServiceMock;
    @Mock FirmwareEventsManager mFirmwareEventsManagerMock;

    @Captor ArgumentCaptor<ISystemStateListener> mISystemStateListenerCaptor;

    private static InfotainmentStateServiceAdapter mInfotainmentStateServiceAdapter;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ISystemStateListener.Stub.class));

        mInfotainmentStateServiceAdapter = InfotainmentStateServiceAdapter.getInstance();
    }

    private void verifyInitUninitConnection(int numInvokeSubscribe, int numInvokeUnsubscribe,
            IInfotainmentStateManagerService correctServiceBinder) throws Exception{
        verify(mIInfotainmentStateManagerServiceMock, times(numInvokeSubscribe)).
                subscribeSystemState(any());
        verify(mIInfotainmentStateManagerServiceMock, times(numInvokeUnsubscribe)).
                unsubscribeSystemState(any());

        assertEquals(Whitebox.getInternalState(
                mInfotainmentStateServiceAdapter, "mISMSrvBinder"), correctServiceBinder);
    }

    @Test
    public void REF_13958_UT_001_getInstanceTest() {
        assertNotNull(mInfotainmentStateServiceAdapter);
    }

    @Test
    public void REF_13958_UT_002_initializeConnection() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                (IInfotainmentStateManagerService)null);

        assertTrue(mInfotainmentStateServiceAdapter.initializeConnection(
                mIInfotainmentStateManagerServiceMock));

        verifyInitUninitConnection(1, 0, mIInfotainmentStateManagerServiceMock);
    }

    @Test
    public void REF_13958_UT_003_initializeConnectionThrowRemoteException() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                (IInfotainmentStateManagerService)null);

        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock)
                .subscribeSystemState(any());
        assertFalse(mInfotainmentStateServiceAdapter.initializeConnection(
                mIInfotainmentStateManagerServiceMock));

        // shouldn't we be nulling all previously initialized data when catching exception?
        verifyInitUninitConnection(1, 0, mIInfotainmentStateManagerServiceMock);
    }

    @Test
    public void REF_13958_UT_004_initializeConnectionAlreadyInitAdapter() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                mIInfotainmentStateManagerServiceMock);

        assertTrue(mInfotainmentStateServiceAdapter.initializeConnection(
                mIInfotainmentStateManagerServiceMock));

        verifyInitUninitConnection(1, 1, mIInfotainmentStateManagerServiceMock);
    }

    @Test
    public void REF_13958_UT_005_terminateConnection() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                mIInfotainmentStateManagerServiceMock);

        assertTrue(mInfotainmentStateServiceAdapter.terminateConnection());

        verifyInitUninitConnection(0, 1, null);
    }

    @Test
    public void REF_13958_UT_006_terminateConnectionWhenAdapterAlreadyTerminate() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                (IInfotainmentStateManagerService)null);

        assertTrue(mInfotainmentStateServiceAdapter.terminateConnection());

        verifyInitUninitConnection(0, 0, null);
    }

    @Test
    public void REF_13958_UT_007_terminateConnectionThrowRemoteException() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                mIInfotainmentStateManagerServiceMock);

        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock)
                .unsubscribeSystemState(any());

        assertTrue(mInfotainmentStateServiceAdapter.terminateConnection());

        verifyInitUninitConnection(0, 1, null);
    }

    @Test
    public void REF_13958_UT_008_isAdapterInitializedTrue() {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                mIInfotainmentStateManagerServiceMock);

        assertTrue(mInfotainmentStateServiceAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_13958_UT_009_isAdapterInitializedFalse() {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                (IInfotainmentStateManagerService)null);

        assertFalse(mInfotainmentStateServiceAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_13958_UT_010_isIgnitionStatusOnFULL() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                mIInfotainmentStateManagerServiceMock);

        when(mIInfotainmentStateManagerServiceMock.getSystemState()).thenReturn(ESystemState.FULL);

        assertTrue(mInfotainmentStateServiceAdapter.isIgnitionStatusOn());
    }

    @Test
    public void REF_13958_UT_011_isIgnitionStatusOnIDLE() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                mIInfotainmentStateManagerServiceMock);

        when(mIInfotainmentStateManagerServiceMock.getSystemState()).thenReturn(ESystemState.IDLE);

        assertTrue(mInfotainmentStateServiceAdapter.isIgnitionStatusOn());
    }

    @Test
    public void REF_13958_UT_012_isIgnitionStatusOnBENCH() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                mIInfotainmentStateManagerServiceMock);

        when(mIInfotainmentStateManagerServiceMock.getSystemState()).thenReturn(ESystemState.BENCH);

        assertTrue(mInfotainmentStateServiceAdapter.isIgnitionStatusOn());
    }

    @Test
    public void REF_13958_UT_013_isIgnitionStatusOnOther() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                mIInfotainmentStateManagerServiceMock);

        when(mIInfotainmentStateManagerServiceMock.getSystemState()).thenReturn(
                ESystemState.UNKNOWN);

        assertFalse(mInfotainmentStateServiceAdapter.isIgnitionStatusOn());
    }

    @Test
    public void REF_13958_UT_014_isIgnitionStatusOnAdapterUninit() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                (IInfotainmentStateManagerService)null);

        assertFalse(mInfotainmentStateServiceAdapter.isIgnitionStatusOn());

        verify(mIInfotainmentStateManagerServiceMock, never()).getSystemState();
    }

    @Test
    public void REF_13958_UT_015_isIgnitionStatusOnAdapterThrowException() throws Exception {
        Whitebox.setInternalState(mInfotainmentStateServiceAdapter, "mISMSrvBinder",
                mIInfotainmentStateManagerServiceMock);

        doThrow(RemoteException.class).when(mIInfotainmentStateManagerServiceMock).getSystemState();

        assertFalse(mInfotainmentStateServiceAdapter.isIgnitionStatusOn());

        verify(mIInfotainmentStateManagerServiceMock, times(1)).getSystemState();
    }

    @Test
    public void REF_13958_UT_016_onSystemStateChange() throws Exception {
        mInfotainmentStateServiceAdapter.initializeConnection(
                mIInfotainmentStateManagerServiceMock);
        verify(mIInfotainmentStateManagerServiceMock).subscribeSystemState(
                mISystemStateListenerCaptor.capture());
        ISystemStateListener listener = mISystemStateListenerCaptor.getValue();

        mockStatic(FirmwareEventsManager.class);
        when(FirmwareEventsManager.getInstance()).thenReturn(mFirmwareEventsManagerMock);

        listener.onSystemStateChange(ESystemState.FULL);

        verify(mFirmwareEventsManagerMock).updateIgnitionStatusProperty(true);
    }
}
