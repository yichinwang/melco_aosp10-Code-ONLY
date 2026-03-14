/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public final class AtlHiIVACallStarterTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;

    private AtlHiIVACallStarter mAtlHiIVACallStarter;

    @Before
    public void setUp() {
        mAtlHiIVACallStarter = new AtlHiIVACallStarter(mIpcManagerAdapterMock);
    }

    @Test
    public void testIVACallStarterRequest() throws RemoteException {
        mAtlHiIVACallStarter.startIVACall();

        verify(mIpcManagerAdapterMock, times(1))
                .notifyCallStatus(ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.START);
    }

    @Test
    public void testIVACallStarterSuccess() throws RemoteException {
        assertTrue(mAtlHiIVACallStarter.startIVACall());
    }

    @Test
    public void testIVACallStartedRemoteException() throws RemoteException {
        doThrow(new RemoteException("Fail to notify IPC Manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));

        assertFalse(mAtlHiIVACallStarter.startIVACall());
    }

    @Test
    public void testIVACallStartedIllegalArgumentException()
            throws RemoteException, IllegalArgumentException {
        doThrow(new IllegalArgumentException("Fail to notify IPC Manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));

        assertFalse(mAtlHiIVACallStarter.startIVACall());
    }

    @Test(expected = NullPointerException.class)
    public void testNullArgument() {
        mAtlHiIVACallStarter = new AtlHiIVACallStarter(null);
    }
}
