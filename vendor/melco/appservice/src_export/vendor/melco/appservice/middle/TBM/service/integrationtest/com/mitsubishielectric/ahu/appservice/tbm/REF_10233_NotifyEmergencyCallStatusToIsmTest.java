/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.ECallEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;

public class REF_10233_NotifyEmergencyCallStatusToIsmTest extends ECallEnvironment {

    @Override
    public void setExternalInteractions() throws Exception {
        super.setExternalInteractions();

        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);
        setUpNotificationHandler();
    }

    @Test
    public void testNotifyECallStatusToIsm() throws RemoteException {
        waitNotifyStartComplete();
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
        mTbmNotificationHandler.onReceiveCmd(command);
        clearInvocations(mIsmService);

        // PRIVATE_ON
        command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[2] = 4; // CallSts = Established
        command.data[3] = 1; // CallType = ECall
        mTbmNotificationHandler.onReceiveCmd(command);
        verify(mIsmService).eCallStatusChanged(EECallStatus.PRIVATE_ON);

        // OFF
        command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[2] = 1; // CallSts = Idle
        command.data[3] = 0; // CallType = No_Call
        mTbmNotificationHandler.onReceiveCmd(command);
        verify(mIsmService).eCallStatusChanged(EECallStatus.OFF);

        // LEGISLATIVE_ON
        command = new CpuCommand(0x40, 0x81, new byte[17]);
        command.data[12] = 2; // SOSCallType = Manual_SOS_call
        mTbmNotificationHandler.onReceiveCmd(command);
        verify(mIsmService).eCallStatusChanged(EECallStatus.LEGISLATIVE_ON);
    }

    private void testAtlHi() throws RemoteException {
        // PRIVATE_ON
        CpuCommand command = new CpuCommand(0x40, 0x82, new byte[33]);
        command.data[1] = 4; // CallSts = Established
        command.data[2] = 1; // CallType = ECall
        mTbmNotificationHandler.onReceiveCmd(command);
        verify(mIsmService).eCallStatusChanged(EECallStatus.PRIVATE_ON);

        // OFF
        command = new CpuCommand(0x40, 0x82, new byte[33]);
        command.data[1] = 1; // CallSts = Idle
        command.data[2] = 0; // CallType = No_Call
        mTbmNotificationHandler.onReceiveCmd(command);
        verify(mIsmService).eCallStatusChanged(EECallStatus.OFF);

        // LEGISLATIVE_ON
        command = new CpuCommand(0x40, 0x89, new byte[2]);
        command.data[1] = 2; // SOSCallType = Manual_SOS_call
        mTbmNotificationHandler.onReceiveCmd(command);
        verify(mIsmService).eCallStatusChanged(EECallStatus.LEGISLATIVE_ON);
    }

    private void testPNet() throws RemoteException {
        // PRIVATE_ON
        CpuCommand command = new CpuCommand(0x40, 0x94, new byte[10]);
        command.data[1] = 3; // Call_Type = ECall
        mTbmNotificationHandler.onReceiveCmd(command);

        command = new CpuCommand(0x40, 0x95, new byte[4]);
        command.data[0] = 9; // Call_Stat = Initiate
        mTbmNotificationHandler.onReceiveCmd(command);
        verify(mIsmService).eCallStatusChanged(EECallStatus.PRIVATE_ON);

        // OFF
        command = new CpuCommand(0x40, 0x94, new byte[10]);
        command.data[1] = 0; // Call_Type = No_Call
        mTbmNotificationHandler.onReceiveCmd(command);

        command = new CpuCommand(0x40, 0x95, new byte[4]);
        command.data[0] = 1; // Call_Stat = Idle
        mTbmNotificationHandler.onReceiveCmd(command);
        verify(mIsmService).eCallStatusChanged(EECallStatus.OFF);
    }
}
