/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.ECallRequest.CALL_REQUEST_E_CALL;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_ACTION;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.Kind.CALL_REQUEST;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.ECallAction;
import com.mitsubishielectric.ahu.appservice.tbm.environment.assistcall.CallSendCmdEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;

public class REF_10230_10236_CancelPendingECallTest extends CallSendCmdEnvironment {
    private static final byte ATL_MI_CANCEL = 0x03;
    private static final byte ATL_MI_TERMINATE = 0x04;

    @Override
    public void setExternalInteractions() throws RemoteException {
        super.setExternalInteractions();
        setUpNotificationHandler();
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);
    }

    @Test
    public void testCancelTerminateECall() throws Exception {
        // First call for each architecture tests pending E-Call cancelling (REF-10236)
        // Second call tests E-Call termination (REF-10230)

        waitNotifyStartComplete();
        ITbmService service = getTbmService();
        testAtlMi(service::cancelECall, ATL_MI_CANCEL);
        testAtlMi(service::terminateECall, ATL_MI_TERMINATE);

        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        service = getTbmService();
        testAtlHi(service::cancelECall, ECallAction.CANCEL);
        testAtlHi(service::terminateECall, ECallAction.TERMINATE);

        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        service = getTbmService();
        testPNet(service::cancelECall);
        testPNet(service::terminateECall);
    }

    private void testAtlMi(ISupplier<Boolean> method, byte code) throws Exception {
        CpuCommand command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[3] = 0; // CallType = No_Call
        command.data[2] = 1; // CallSts = Idle
        mTbmNotificationHandler.onReceiveCmd(command);

        command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[3] = 1; // CallType = E_Call
        command.data[2] = 9; // CallSts = Loading
        mTbmNotificationHandler.onReceiveCmd(command);

        byte wifiReq = ServiceInfoDataStorage.getWifiReq();
        boolean result = method.run();

        assertTrue(result);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x02, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x01, code, wifiReq}, mCallRequest.data);
    }

    private void testAtlHi(ISupplier<Boolean> method, ECallAction action) throws Exception {
        clearInvocations(mTelematicRequestInterface);

        CpuCommand command = new CpuCommand(0x40, 0x82, new byte[33]);
        command.data[2] = 0; // CallType = No_call
        command.data[1] = 1; // CallSts = Idle
        mTbmNotificationHandler.onReceiveCmd(command);

        command = new CpuCommand(0x40, 0x82, new byte[33]);
        command.data[2] = 1; // CallType = E_Call
        command.data[1] = 9; // CallSts = Loading
        mTbmNotificationHandler.onReceiveCmd(command);

        boolean result = method.run();

        assertTrue(result);
        verify(mTelematicRequestInterface).setStatus(CALL_ACTION, action.ordinal());
        verify(mTelematicRequestInterface).setStatus(CALL_REQUEST, CALL_REQUEST_E_CALL.ordinal());
    }

    private void testPNet(ISupplier<Boolean> method) throws Exception {
        CpuCommand typeCmd = new CpuCommand(0x40, 0x94, new byte[10]);
        typeCmd.data[1] = 0; // Call_Type = No_Call
        CpuCommand statCmd = new CpuCommand(0x40, 0x95, new byte[4]);
        statCmd.data[0] = 1; // Call_Stat = Idle
        mTbmNotificationHandler.onReceiveCmd(typeCmd);
        mTbmNotificationHandler.onReceiveCmd(statCmd);

        typeCmd.data[1] = 3; // Call_Type = E_Call
        statCmd.data[0] = 9; // Call_Stat = Initiate
        mTbmNotificationHandler.onReceiveCmd(typeCmd);
        mTbmNotificationHandler.onReceiveCmd(statCmd);

        byte wifiReq = ServiceInfoDataStorage.getWifiReq();
        boolean result = method.run();

        assertTrue(result);
        assertEquals(0x40, mCallRequest.cmd);
        assertEquals(0x0D, mCallRequest.subCmd);
        assertArrayEquals(new byte[]{0x00, 0x01, 0x00, wifiReq}, mCallRequest.data);
    }
}
