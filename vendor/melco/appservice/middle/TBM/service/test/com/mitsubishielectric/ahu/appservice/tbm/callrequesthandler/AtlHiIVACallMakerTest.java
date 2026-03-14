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
public final class AtlHiIVACallMakerTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;

    private AtlHiIVACallMaker mAtlHiIVACallMaker;

    @Before
    public void setUp() {
        mAtlHiIVACallMaker = new AtlHiIVACallMaker(mIpcManagerAdapterMock);
    }

    @Test
    public void testIVACallMakerRequest() throws RemoteException {
        mAtlHiIVACallMaker.makeIVACall();

        verify(mIpcManagerAdapterMock, times(1))
                .notifyCallStatus(ECallRequest.CALL_REQUEST_IVA_CALL, ECallAction.INIZIATE);
    }

    @Test
    public void testIVACallMakerSuccess() throws RemoteException {
        assertTrue(mAtlHiIVACallMaker.makeIVACall());
    }

    @Test
    public void testIVACallMakerRemoteException() throws RemoteException {
        doThrow(new RemoteException("Fail to notify IPC Manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));

        assertFalse(mAtlHiIVACallMaker.makeIVACall());
    }

    @Test
    public void testIVACallMakerIllegalArgumentException()
            throws RemoteException, IllegalArgumentException {
        doThrow(new IllegalArgumentException("Fail to notify IPC Manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));
        assertFalse(mAtlHiIVACallMaker.makeIVACall());
    }

    @Test(expected = NullPointerException.class)
    public void testNullArgument() {
        mAtlHiIVACallMaker = new AtlHiIVACallMaker(null);
    }
}
