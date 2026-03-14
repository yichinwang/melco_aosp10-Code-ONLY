/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IEmergencyAudioStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceInformationCallback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class REF_10069_10070_AudioInterruptionManagementTest extends TbmEnvironment {

    private static final String PNET_USB_CONNECTION_KEY = "PNET_PROXI_USB_CONNECTION_PRESENCE";
    private static final int E_CALL_SOURCE = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL;
    private static final int A_CALL_SOURCE = AudioSourceIdConstants.AUDIOSOURCE_ID_INF_RCALL;

    private static final byte NOT_ACTIVE_AUDIO_REQUEST = 0;
    private static final byte ACTIVE_AUDIO_REQUEST = 1;
    private static final byte NO_CALL_TYPE = 0;
    private static final byte E_CALL_TYPE_ATLANTIS = 1;
    private static final byte E_CALL_TYPE_POWERNET = 3;
    private static final byte A_CALL_TYPE_ATLANTIS = 3;
    private static final byte A_CALL_TYPE_POWERNET = 1;
    private static final byte DIALING_CALL_STATE = 2;
    private static final byte IDLE_CALL_STATE = 1;

    private IEmergencyAudioStatusListener mEmergencyAudioStatusListener;

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        setUpNotificationHandler();

        Mockito.doAnswer(invocation -> {
            ISystemStateListener systemStateListener = invocation.getArgument(0);
            systemStateListener.onSystemStateChange(ESystemState.FULL);
            return null;
        }).when(mIsmService).subscribeSystemState(any(ISystemStateListener.class));

        Mockito.doAnswer(invocation -> {
            mEmergencyAudioStatusListener = invocation.getArgument(0);
            return null;
        }).when(mIsmService).subscribeEmergencyAudioStatus(
                any(IEmergencyAudioStatusListener.class));
    }

    @Test
    public void testAudioInterruptionManagement() throws RemoteException {
        // [AtlMid][E-Call]: Start Interrupt
        waitNotifyStartComplete();
        byte[] cmdPayload = new byte[17];
        cmdPayload[0] = ACTIVE_AUDIO_REQUEST;
        cmdPayload[2] = DIALING_CALL_STATE;
        cmdPayload[3] = E_CALL_TYPE_ATLANTIS;
        CpuCommand command = new CpuCommand(0x40, 0x81, cmdPayload);
        notifyAudioInterruptEvent(Collections.singletonList(command), true);
        Mockito.verify(mAudioModeService).startInterrupt(
                eq(E_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [AtlMid][E-Call]: Stop Interrupt
        cmdPayload[0] = NOT_ACTIVE_AUDIO_REQUEST;
        cmdPayload[2] = IDLE_CALL_STATE;
        cmdPayload[3] = NO_CALL_TYPE;
        command = new CpuCommand(0x40, 0x81, cmdPayload);
        notifyAudioInterruptEvent(Collections.singletonList(command), false);
        Mockito.verify(mAudioModeService).stopInterrupt(
                eq(E_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [AtlMid][A-Call]: Start Interrupt
        cmdPayload[0] = ACTIVE_AUDIO_REQUEST;
        cmdPayload[2] = DIALING_CALL_STATE;
        cmdPayload[3] = A_CALL_TYPE_ATLANTIS;
        command = new CpuCommand(0x40, 0x81, cmdPayload);
        notifyAudioInterruptEvent(Collections.singletonList(command), true);
        Mockito.verify(mAudioModeService).startInterrupt(
                eq(A_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [AtlMid][A-Call]: Stop Interrupt
        cmdPayload[0] = NOT_ACTIVE_AUDIO_REQUEST;
        cmdPayload[2] = IDLE_CALL_STATE;
        cmdPayload[3] = NO_CALL_TYPE;
        command = new CpuCommand(0x40, 0x81, cmdPayload);
        notifyAudioInterruptEvent(Collections.singletonList(command), false);
        Mockito.verify(mAudioModeService).stopInterrupt(
                eq(A_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [AtlHigh][E-Call]: Start Interrupt
        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        byte[] tbmScheduleWlPayload = new byte[33];
        tbmScheduleWlPayload[1] = DIALING_CALL_STATE;
        tbmScheduleWlPayload[2] = E_CALL_TYPE_ATLANTIS;
        byte[] tbmFdPayload = new byte[29];
        tbmFdPayload[26] = ACTIVE_AUDIO_REQUEST;
        CpuCommand tbmScheduleWlCmd = new CpuCommand(0x40, 0x82, tbmScheduleWlPayload);
        CpuCommand tbmFdCmd = new CpuCommand(0x40, 0x83, tbmFdPayload);
        notifyAudioInterruptEvent(Arrays.asList(tbmScheduleWlCmd, tbmFdCmd), true);
        Mockito.verify(mAudioModeService, Mockito.times(2)).startInterrupt(
                eq(E_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [AtlHigh][E-Call]: Stop Interrupt
        tbmScheduleWlPayload[1] = IDLE_CALL_STATE;
        tbmScheduleWlPayload[2] = NO_CALL_TYPE;
        tbmFdPayload[26] = NOT_ACTIVE_AUDIO_REQUEST;
        tbmScheduleWlCmd = new CpuCommand(0x40, 0x82, tbmScheduleWlPayload);
        tbmFdCmd = new CpuCommand(0x40, 0x83, tbmFdPayload);
        notifyAudioInterruptEvent(Arrays.asList(tbmScheduleWlCmd, tbmFdCmd), false);
        Mockito.verify(mAudioModeService, Mockito.times(2)).stopInterrupt(
                eq(E_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [AtlHigh][A-Call]: Start Interrupt
        tbmScheduleWlPayload[1] = DIALING_CALL_STATE;
        tbmScheduleWlPayload[2] = A_CALL_TYPE_ATLANTIS;
        tbmFdPayload[26] = ACTIVE_AUDIO_REQUEST;
        tbmScheduleWlCmd = new CpuCommand(0x40, 0x82, tbmScheduleWlPayload);
        tbmFdCmd = new CpuCommand(0x40, 0x83, tbmFdPayload);
        notifyAudioInterruptEvent(Arrays.asList(tbmScheduleWlCmd, tbmFdCmd), true);
        Mockito.verify(mAudioModeService, Mockito.times(2)).startInterrupt(
                eq(A_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [AtlHigh][A-Call]: Stop Interrupt
        tbmScheduleWlPayload[1] = IDLE_CALL_STATE;
        tbmScheduleWlPayload[2] = NO_CALL_TYPE;
        tbmFdPayload[26] = NOT_ACTIVE_AUDIO_REQUEST;
        tbmScheduleWlCmd = new CpuCommand(0x40, 0x82, tbmScheduleWlPayload);
        tbmFdCmd = new CpuCommand(0x40, 0x83, tbmFdPayload);
        notifyAudioInterruptEvent(Arrays.asList(tbmScheduleWlCmd, tbmFdCmd), false);
        Mockito.verify(mAudioModeService, Mockito.times(2)).stopInterrupt(
                eq(A_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [PNet][E-Call]: Start Interrupt
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        byte[] globConPayload = new byte[10];
        globConPayload[1] = E_CALL_TYPE_POWERNET;
        byte[] globCon2Payload = new byte[4];
        globCon2Payload[0] = DIALING_CALL_STATE;
        globCon2Payload[2] = ACTIVE_AUDIO_REQUEST;
        CpuCommand globConCmd = new CpuCommand(0x40, 0x94, globConPayload);
        CpuCommand globCon2Cmd = new CpuCommand(0x40, 0x95, globCon2Payload);
        notifyAudioInterruptEvent(Arrays.asList(globConCmd, globCon2Cmd), true);
        Mockito.verify(mAudioModeService, Mockito.times(3)).startInterrupt(
                eq(E_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [PNet][E-Call]: Stop Interrupt
        globConPayload[1] = NO_CALL_TYPE;
        globCon2Payload[0] = IDLE_CALL_STATE;
        globCon2Payload[2] = NOT_ACTIVE_AUDIO_REQUEST;
        globConCmd = new CpuCommand(0x40, 0x94, globConPayload);
        globCon2Cmd = new CpuCommand(0x40, 0x95, globCon2Payload);
        notifyAudioInterruptEvent(Arrays.asList(globConCmd, globCon2Cmd), false);
        Mockito.verify(mAudioModeService, Mockito.times(3)).stopInterrupt(
                eq(E_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [PNet][A-Call]: Start Interrupt
        globConPayload[1] = A_CALL_TYPE_POWERNET;
        globCon2Payload[0] = DIALING_CALL_STATE;
        globCon2Payload[2] = ACTIVE_AUDIO_REQUEST;
        globConCmd = new CpuCommand(0x40, 0x94, globConPayload);
        globCon2Cmd = new CpuCommand(0x40, 0x95, globCon2Payload);
        notifyAudioInterruptEvent(Arrays.asList(globConCmd, globCon2Cmd), true);
        Mockito.verify(mAudioModeService, Mockito.times(3)).startInterrupt(
                eq(A_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());

        // [PNet][A-Call]: Stop Interrupt
        globConPayload[1] = NO_CALL_TYPE;
        globCon2Payload[0] = IDLE_CALL_STATE;
        globCon2Payload[2] = NOT_ACTIVE_AUDIO_REQUEST;
        globConCmd = new CpuCommand(0x40, 0x94, globConPayload);
        globCon2Cmd = new CpuCommand(0x40, 0x95, globCon2Payload);
        notifyAudioInterruptEvent(Arrays.asList(globConCmd, globCon2Cmd), false);
        Mockito.verify(mAudioModeService, Mockito.times(3)).stopInterrupt(
                eq(A_CALL_SOURCE), any(IAudioModeServiceInformationCallback.class), anyString());
    }

    @Override
    public void setVehicle(EArchitectureType architecture, EVehicleModel vehicle) {
        try {
            setVehicleParameters(architecture, vehicle);
            if (architecture == EArchitectureType.PNET) {
                Mockito.doAnswer(invocation -> {
                    VCByte vcByte = invocation.getArgument(1);
                    vcByte.value = 1;
                    return null;
                }).when(mVehicleConfigServiceReader).getByte(
                        eq(PNET_USB_CONNECTION_KEY), any(VCByte.class));
            }
        } catch (RemoteException e) {
            Assert.fail();
        }
    }

    private void notifyAudioInterruptEvent(List<CpuCommand> commands, boolean isStart)
            throws RemoteException {
        for (CpuCommand command : commands) {
            mTbmNotificationHandler.onReceiveCmd(command);
        }
        EmergencyAudioStatus emergencyAudioStatus = isStart
                ? EmergencyAudioStatus.ON
                : EmergencyAudioStatus.OFF;
        mEmergencyAudioStatusListener.onEmergencyAudioStatusChanged(emergencyAudioStatus);
    }
}
