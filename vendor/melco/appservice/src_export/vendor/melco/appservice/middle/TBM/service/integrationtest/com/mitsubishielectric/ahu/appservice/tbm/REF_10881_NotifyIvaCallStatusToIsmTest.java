/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.listeners.CallStateListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Test;

public class REF_10881_NotifyIvaCallStatusToIsmTest extends TbmEnvironment {

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);
        setUpNotificationHandler();
    }

    @Test
    public void testNotifyIvaCallStatusToIsm() throws RemoteException {
        waitNotifyStartComplete();
        clearInvocations(mIsmService);
        testAtlMi();

        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        clearInvocations(mIsmService);
        testAtlHi();

        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        clearInvocations(mIsmService);
        testPNet();
    }

    private void testAtlMi() throws RemoteException {
        CpuCommand command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[3] = 0; // CallType = No_Call
        command.data[2] = 1; // CallSts = Idle
        mTbmNotificationHandler.onReceiveCmd(command);

        CallStateListener listener = new CallStateListener();
        getTbmService().registerCallChange(listener);

        command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[5] = 1; // IVA = Call
        command.data[2] = 9; // CallSts = Loading
        mTbmNotificationHandler.onReceiveCmd(command);

        verify(mIsmService).aCallStatusChanged(EACallStatus.ON);
        assertEquals(ECallType.TYPE_CALL_IVA, listener.getCallType());
        assertEquals(ECallStatus.STATE_CALL_LOADING, listener.getCallStatus());
    }

    private void testAtlHi() throws RemoteException {
        CpuCommand command = new CpuCommand(0x40, 0x82, new byte[33]);
        command.data[1] = 1; // CallSts = Idle
        command.data[2] = 0; // CallType = No_Call
        mTbmNotificationHandler.onReceiveCmd(command);

        CallStateListener listener = new CallStateListener();
        getTbmService().registerCallChange(listener);

        command = new CpuCommand(0x40, 0x89, new byte[2]);
        command.data[0] = 1; // IVA = Connected
        mTbmNotificationHandler.onReceiveCmd(command);

        command = new CpuCommand(0x40, 0x82, new byte[33]);
        command.data[1] = 9; // CallSts = Loading
        mTbmNotificationHandler.onReceiveCmd(command);

        verify(mIsmService).aCallStatusChanged(EACallStatus.ON);
        assertEquals(ECallType.TYPE_CALL_IVA, listener.getCallType());
        assertEquals(ECallStatus.STATE_CALL_LOADING, listener.getCallStatus());
    }

    private void testPNet() throws RemoteException {
        CpuCommand command = new CpuCommand(0x40, 0x94, new byte[10]);
        command.data[1] = 0; // Call_Type = No_Call
        mTbmNotificationHandler.onReceiveCmd(command);
        command = new CpuCommand(0x40, 0x95, new byte[4]);
        command.data[0] = 1; // Call_Stat = Idle
        mTbmNotificationHandler.onReceiveCmd(command);

        CallStateListener listener = new CallStateListener();
        getTbmService().registerCallChange(listener);

        command = new CpuCommand(0x40, 0x95, new byte[4]);
        command.data[1] = 1; // IVA = Call
        command.data[0] = 4; // Call_Stat = Call_Establish
        mTbmNotificationHandler.onReceiveCmd(command);

        verify(mIsmService).aCallStatusChanged(EACallStatus.ON);
        assertEquals(ECallType.TYPE_CALL_IVA, listener.getCallType());
        assertEquals(ECallStatus.STATE_CALL_CALL_ESTABLISHED, listener.getCallStatus());
    }
}
