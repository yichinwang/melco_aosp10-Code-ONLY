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

public class REF_10123_CancelAssistCallTest extends AssistCancelTerminateEnvironment {

    @Test
    public void testCancelACall() throws RemoteException {
        atlMidTest(true, false);
        atlHiTest(true);
        pNetTest(true);
        atlMidTest(false, true);
        atlHiTest(false);
        pNetTest(false);
    }

    private void atlMidTest(boolean call, boolean restart) throws RemoteException {
        if (restart) {
            restartTbmService(() -> setAtlMidEnvironment(call));
        } else {
            setAtlMidEnvironment(call);
        }
        waitNotifyStartComplete();
        mCallRequest = null;
        assertTrue(getTbmService().cancelAssistCall());

        assertNotNull(mCallRequest);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x02, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x02, 0x03, 0x00}, mCallRequest.data);

    }

    private void atlHiTest(boolean call) throws RemoteException {
        restartTbmService(() -> setAtlHighEnvironment(call));
        waitNotifyStartComplete();
        clearInvocations(mTelematicRequestInterface);
        assertTrue(getTbmService().cancelAssistCall());

        verify(mTelematicRequestInterface).setStatus(
                CALL_ACTION, ECallAction.CANCEL.ordinal());
        verify(mTelematicRequestInterface).setStatus(
                CALL_REQUEST, ECallRequest.CALL_REQUEST_B_CALL.ordinal());

    }

    private void pNetTest(boolean call) throws RemoteException {
        restartTbmService(() -> setPNetEnvironment(call));
        waitNotifyStartComplete();
        mCallRequest = null;
        assertTrue(getTbmService().cancelAssistCall());

        assertNotNull(mCallRequest);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x0D, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x00, 0x01, 0x00, 0x00}, mCallRequest.data);
    }
}
