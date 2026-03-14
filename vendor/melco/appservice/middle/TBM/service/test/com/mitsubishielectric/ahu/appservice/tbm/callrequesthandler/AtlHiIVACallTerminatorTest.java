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
public final class AtlHiIVACallTerminatorTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;

    private AtlHiIVACallTerminator mAtlHiIVACallTerminator;

    @Before
    public void setUp() {
        mAtlHiIVACallTerminator = new AtlHiIVACallTerminator(mIpcManagerAdapterMock);
    }

    @Test
    public void testIVACallCallRequest() throws RemoteException {
        mAtlHiIVACallTerminator.terminateIVACall();

        verify(mIpcManagerAdapterMock, times(1))
                .notifyCallStatus(ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.TERMINATE);
    }

    @Test
    public void testIVACallTerminationSuccess() {
        assertTrue(mAtlHiIVACallTerminator.terminateIVACall());
    }

    @Test
    public void testIVACallTerminationRemoteException() throws RemoteException {
        doThrow(new RemoteException("Fail to notify IPC Manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));

        assertFalse(mAtlHiIVACallTerminator.terminateIVACall());
    }

    @Test
    public void testIVACallTerminationIllegalException()
            throws RemoteException, IllegalArgumentException {
        doThrow(new IllegalArgumentException("Fail to notify IPC Manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));

        assertFalse(mAtlHiIVACallTerminator.terminateIVACall());
    }

    @Test(expected = NullPointerException.class)
    public void testNullArgument() {
        mAtlHiIVACallTerminator = new AtlHiIVACallTerminator(null);
    }
}
