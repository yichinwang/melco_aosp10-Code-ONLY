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
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiAssistCallStarterTest {
    @Mock
    private IIpcManagerAdapter mIpcManagerAdapterMock;

    private AtlHiAssistCallStarter mAtlHiAssistCallStarter;

    @Before
    public void setUp() {
        mAtlHiAssistCallStarter = new AtlHiAssistCallStarter(mIpcManagerAdapterMock);
    }

    @Test(expected = NullPointerException.class)
    public void callRequestSenderIsNull() {
        mAtlHiAssistCallStarter = new AtlHiAssistCallStarter(null);
    }

    @Test
    public void testMakeACallSuccess() {
        ECallRequest callRequest = ECallRequest.CALL_REQUEST_B_CALL;
        assertTrue(mAtlHiAssistCallStarter.startAssistCall(callRequest));
    }

    @Test
    public void testRemoteException() throws RemoteException {
        doThrow(new RemoteException("Fail to notify IPC manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));
        assertFalse(mAtlHiAssistCallStarter.startAssistCall(ECallRequest.CALL_REQUEST_B_CALL));
    }

    @Test
    public void testIllegalStateException() throws RemoteException {
        doThrow(new IllegalStateException("Fail to notify IPC manager"))
                .when(mIpcManagerAdapterMock)
                .notifyCallStatus(any(ECallRequest.class), any(ECallAction.class));
        assertFalse(mAtlHiAssistCallStarter.startAssistCall(ECallRequest.CALL_REQUEST_B_CALL));
    }

}