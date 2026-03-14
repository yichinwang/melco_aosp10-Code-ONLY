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

import static junit.framework.Assert.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public final class AtlHiECallCancellerTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;

    private AtlHiECallCanceller mAtlHiECallCanceller;

    @Before
    public void setUp() {
        mAtlHiECallCanceller = new AtlHiECallCanceller(mIpcManagerAdapterMock);
    }

    @Test
    public void testECallCancelingSuccess() throws RemoteException {
        assertTrue(mAtlHiECallCanceller.cancelECall());
        verify(mIpcManagerAdapterMock, times(1)).notifyCallStatus(ECallRequest.CALL_REQUEST_E_CALL,
               ECallAction.CANCEL);
    }

    @Test
    public void testECallCancelingFail() throws RemoteException {
            doThrow(new RemoteException("Fail to notify IPC manager"))
                    .when(mIpcManagerAdapterMock)
                    .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));
        assertFalse(mAtlHiECallCanceller.cancelECall());
    }

    @Test
    public void testIllegalStateException() throws RemoteException {
        doThrow(new IllegalStateException("Fail to notify IPC manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));
        assertFalse(mAtlHiECallCanceller.cancelECall());
    }

    @Test(expected = NullPointerException.class)
    public void testNullArguments() {
        mAtlHiECallCanceller = new AtlHiECallCanceller(null);
    }
}
