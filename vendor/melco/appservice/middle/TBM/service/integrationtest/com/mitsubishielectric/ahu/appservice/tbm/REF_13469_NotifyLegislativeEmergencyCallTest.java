/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.ECallEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Test;

public class REF_13469_NotifyLegislativeEmergencyCallTest extends ECallEnvironment {

    @Override
    public void setExternalInteractions() throws Exception {
        super.setExternalInteractions();

        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);
        setUpNotificationHandler();
    }

    @Test
    public void testNotifyLegislativeECall() throws RemoteException {
        waitNotifyStartComplete();
        testAtlMi();

        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        testAtlHi();
    }

    private void testAtlMi() throws RemoteException {
        ITbmService tbmService = getTbmService();

        CpuCommand command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[3] = 0; // CallType = No_Call
        command.data[2] = 1; // CallSts = Idle
        mTbmNotificationHandler.onReceiveCmd(command);

        ISosCallStateChange listener = mock(ISosCallStateChange.class);
        tbmService.registerSOSCallChange(listener);

        command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[12] = 2; // SOSCallType = Manual_SOS_call
        command.data[11] = 6; // SOSCallStatus = Incoming_SOS_Call
        mTbmNotificationHandler.onReceiveCmd(command);

        verify(listener).onSosCallStatusChanged(
                SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL,
                SOSCallStatus.STATE_SOSCALL_INCOMING_SOS_CALL);
        assertEquals(SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL, tbmService.getSOSCallType());
        assertEquals(SOSCallStatus.STATE_SOSCALL_INCOMING_SOS_CALL, tbmService.getSOSCallStatus());
    }

    private void testAtlHi() throws RemoteException {
        ITbmService tbmService = getTbmService();

        CpuCommand command = new CpuCommand(0x40, 0x82, new byte[33]);
        command.data[1] = 1; // CallSts = Idle
        command.data[2] = 0; // CallType = No_Call
        mTbmNotificationHandler.onReceiveCmd(command);

        ISosCallStateChange listener = mock(ISosCallStateChange.class);
        tbmService.registerSOSCallChange(listener);

        command = new CpuCommand(0x40, 0x89, new byte[2]);
        command.data[1] = 2; // SOSCallType = Manual_SOS_call
        mTbmNotificationHandler.onReceiveCmd(command);

        verify(listener).onSosCallStatusChanged(
                SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL,
                SOSCallStatus.STATE_SOSCALL_SNA);
        assertEquals(SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL, tbmService.getSOSCallType());
        assertEquals(SOSCallStatus.STATE_SOSCALL_SNA, tbmService.getSOSCallStatus());
    }
}
