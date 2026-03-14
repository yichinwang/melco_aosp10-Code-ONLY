/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.environment.assistcall.AssistCancelTerminateEnvironment;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_ACTION;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_REQUEST;

import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;

public class REF_10122_TerminateAssistCallTest extends AssistCancelTerminateEnvironment {

    @Test
    public void testTerminateACall() throws RemoteException {
        atlMidTest();
        atlHiTest();
        pNetTest();
    }

    private void atlMidTest() throws RemoteException {
        setAtlMidEnvironment(true);
        waitNotifyStartComplete();
        mCallRequest = null;
        assertTrue(getTbmService().terminateAssistCall());

        assertNotNull(mCallRequest);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x02, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x02, 0x04, 0x00}, mCallRequest.data);

    }

    private void atlHiTest() throws RemoteException {
        restartTbmService(() -> setAtlHighEnvironment(true));
        waitNotifyStartComplete();
        clearInvocations(mTelematicRequestInterface);
        assertTrue(getTbmService().terminateAssistCall());

        verify(mTelematicRequestInterface).setStatus(
                CALL_ACTION, ECallAction.TERMINATE.ordinal());
        verify(mTelematicRequestInterface).setStatus(
                CALL_REQUEST, ECallRequest.CALL_REQUEST_B_CALL.ordinal());

    }

    private void pNetTest() throws RemoteException {
        restartTbmService(() -> setPNetEnvironment(true));
        waitNotifyStartComplete();
        mCallRequest = null;
        assertTrue(getTbmService().terminateAssistCall());

        assertNotNull(mCallRequest);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x0D, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x00, 0x01, 0x00, 0x00}, mCallRequest.data);
    }

}
