/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.environment.assistcall;

import android.os.RemoteException;
import java.util.Arrays;
import java.util.Collections;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;

public abstract class AssistCancelTerminateEnvironment extends CallSendCmdEnvironment {
    @Override
    public void setExternalInteractions() throws RemoteException {
        super.setExternalInteractions();

        doAnswer(mDefaultVcByteAnswer).when(mVehicleConfigServiceReader).getByte(
                eq(PNET_ACALL_BUTTON_CONFIG_KEY),
                any(VCByte.class));
    }

    protected void setAtlMidEnvironment(boolean call) {
        setVehicle(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        byte[] cmdPayload = new byte[17];
        if (call) {
            cmdPayload[2] = 0x09; // CallSts = Loading
            cmdPayload[3] = 0x03; // CallType = ACall
        } else {
            cmdPayload[2] = 0x0A; // CallSts = Menu
            cmdPayload[3] = 0x00; // CallType = NoCall
        }
        CpuCommand command = new CpuCommand(0x40, 0x81, cmdPayload);
        setInterCpuNotification(Collections.singletonList(command));
    }

    protected void setAtlHighEnvironment(boolean call) {
        setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL);

        byte[] cmdPayload = new byte[33];
        if (call) {
            cmdPayload[1] = 0x09; // CallSts = Loading
            cmdPayload[2] = 0x03; // CallType = ACall
        } else {
            cmdPayload[1] = 0x0A; // CallSts = Menu
            cmdPayload[2] = 0x00; // CallType = NoCall
        }
        CpuCommand command = new CpuCommand(0x40, 0x82, cmdPayload);
        setInterCpuNotification(Collections.singletonList(command));
    }

    protected void setPNetEnvironment(boolean call) {
        setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22);

        byte[] typePayload = new byte[10];
        byte[] statPayload = new byte[4];
        if (call) {
            typePayload[1] = 0x01; // CallType = ACall
            statPayload[0] = 0x09; // Call_Stat = Initiate
        } else {
            typePayload[1] = 0x00; // CallTyoe = NoCall
            statPayload[0] = 0x0A; // Call_Stat = Menu
        }
        CpuCommand typeCommand = new CpuCommand(0x40, 0x94, typePayload);
        CpuCommand statCommand = new CpuCommand(0x40, 0x95, statPayload);
        setInterCpuNotification(Arrays.asList(typeCommand, statCommand));
    }
}
