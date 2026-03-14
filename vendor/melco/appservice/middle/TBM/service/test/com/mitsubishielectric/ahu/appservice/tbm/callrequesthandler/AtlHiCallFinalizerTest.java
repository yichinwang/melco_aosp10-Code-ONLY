/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiCallFinalizerTest {

    @Test
    public void testOnCallEnded() throws RemoteException {
        IIpcManagerAdapter ipcManagerAdapter = Mockito.mock(IIpcManagerAdapter.class);
        AtlHiCallFinalizer callFinalizer = new AtlHiCallFinalizer(ipcManagerAdapter);
        callFinalizer.onCallEnded();
        Mockito.verify(ipcManagerAdapter, Mockito.times(2))
                .notifyCallStatus(ECallRequest.CALL_REQUEST_NO_CALL, ECallAction.NO_ACTION);
    }
}
