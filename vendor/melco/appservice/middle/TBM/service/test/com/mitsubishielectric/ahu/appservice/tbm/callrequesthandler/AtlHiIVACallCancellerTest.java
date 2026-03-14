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
public final class AtlHiIVACallCancellerTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;

    private AtlHiIVACallCanceler mAtlHiIVACallCanceler;

    @Before
    public void setUp() {
        mAtlHiIVACallCanceler = new AtlHiIVACallCanceler(mIpcManagerAdapterMock);
    }

    @Test
    public void testIVACallCallRequest() throws RemoteException {
        mAtlHiIVACallCanceler.cancelIVACall();
        verify(mIpcManagerAdapterMock, times(1)).
                notifyCallStatus(ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.CANCEL);
    }

    @Test
    public void testIVACallCancelingSuccess() {
        assertTrue(mAtlHiIVACallCanceler.cancelIVACall());
    }

    @Test
    public void testIVaCallCancellingRemoteException() throws RemoteException {
        doThrow(new RemoteException("Fail to notify IPC manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));

        assertFalse(mAtlHiIVACallCanceler.cancelIVACall());
    }

    @Test
    public void testIVACallCancellingIllegalArgumentException()
            throws RemoteException, IllegalArgumentException {
        doThrow(new IllegalArgumentException("Fail to notify IPC manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));

        assertFalse(mAtlHiIVACallCanceler.cancelIVACall());
    }

    @Test(expected = NullPointerException.class)
    public void testNullArgument() {
        mAtlHiIVACallCanceler = new AtlHiIVACallCanceler(null);
    }
}
