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

public class REF_10124_StartAssistCallTest extends CallSendCmdEnvironment {

    @Override
    public void setExternalInteractions() throws RemoteException {
        super.setExternalInteractions();

        doAnswer(mDefaultVcByteAnswer).when(mVehicleConfigServiceReader).getByte(
                eq(PNET_ACALL_BUTTON_CONFIG_KEY),
                any(VCByte.class));
    }

    @Test
    public void testStartACall() throws RemoteException {
        // ATL_MID
        waitNotifyStartComplete();
        assertTrue(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));
        mCallRequest = null;
        assertTrue(getTbmService().startAssistCall());
        assertNotNull(mCallRequest);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x02, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x02, 0x02, 0x0}, mCallRequest.data);

        // ATL_HIGH
        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        assertTrue(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));
        clearInvocations(mTelematicRequestInterface);
        assertTrue(getTbmService().startAssistCall());
        verify(mTelematicRequestInterface).setStatus(
                CALL_ACTION, ECallAction.START.ordinal());
        verify(mTelematicRequestInterface).setStatus(
                CALL_REQUEST, ECallRequest.CALL_REQUEST_B_CALL.ordinal());

        // PNET
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        assertTrue(getTbmService().makeAssistCall(ECallType.TYPE_CALL_ASSIST));
        mCallRequest = null;
        assertTrue(getTbmService().startAssistCall());
        assertNotNull(mCallRequest);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x0D, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x04, 0x00, 0x00, 0x00}, mCallRequest.data);
    }
}
