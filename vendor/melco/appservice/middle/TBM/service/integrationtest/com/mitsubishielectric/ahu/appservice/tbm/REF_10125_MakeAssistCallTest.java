/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.environment.assistcall.CallSendCmdEnvironment;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_ACTION;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_REQUEST;

import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

public class REF_10125_MakeAssistCallTest extends CallSendCmdEnvironment {

    private byte mPNetACallButton = 1;

    @Override
    public void setExternalInteractions() throws RemoteException {
        super.setExternalInteractions();

        doAnswer(invocation -> {
            VCByte vcByte = invocation.getArgument(1);
            vcByte.value = mPNetACallButton;
            return null;
        }).when(mVehicleConfigServiceReader).getByte(
                eq(PNET_ACALL_BUTTON_CONFIG_KEY),
                any(VCByte.class));
    }

    @Test
    public void testMakeACall() throws RemoteException {
        // ATL_MID
        waitNotifyStartComplete();
        mCallRequest = null;
        assertTrue(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));
        assertNotNull(mCallRequest);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x02, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x02, 0x01, 0x00}, mCallRequest.data);

        // ATL_HIGH
        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        clearInvocations(mTelematicRequestInterface);
        assertTrue(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));
        verify(mTelematicRequestInterface).setStatus(CALL_ACTION, ECallAction.INIZIATE.ordinal());
        verify(mTelematicRequestInterface).setStatus(
                CALL_REQUEST, ECallRequest.CALL_REQUEST_B_CALL.ordinal());

        // PNET
        // 1 or 3
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        mCallRequest = null;
        assertTrue(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));
        assertNotNull(mCallRequest);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x0D, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x02, 0x00, 0x00, 0x00}, mCallRequest.data);

        // 2 or 4
        mPNetACallButton = 2;
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        mCallRequest = null;
        assertTrue(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));
        assertNotNull(mCallRequest);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x0D, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x02, 0x00, 0x01, 0x00}, mCallRequest.data);
    }
}
