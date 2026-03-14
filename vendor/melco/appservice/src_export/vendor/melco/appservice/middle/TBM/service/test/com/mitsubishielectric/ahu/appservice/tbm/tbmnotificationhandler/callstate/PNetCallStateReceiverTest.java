/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_AUTO_BCALL_LOADING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_IDLE;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallStatus.STATE_CALL_LOADING;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ASSIST;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_ECALL;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_IVA;
import static com.mitsubishielectric.ahu.appservice.tbm.ECallType.TYPE_CALL_NO_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetCallStateReceiverTest {

    @Mock
    private ICallStateProcessor mCallStateProcessor;

    private PNetCallStateReceiver mCallStateReceiver;

    @Before
    public void setUp() {
        mCallStateReceiver = new PNetCallStateReceiver(mCallStateProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testInvalidCommandReceived() {
        byte[] data = new byte[] { 1 };
        CpuCommand wifiErrorCmd = new CpuCommand(0x40, 0x92, data);
        CpuCommand unsupportedCmd = new CpuCommand(0x40, 0x99, null);
        mCallStateReceiver.onCpuCommand(unsupportedCmd);
        mCallStateReceiver.onCpuCommand(wifiErrorCmd);
        Mockito.verifyZeroInteractions(mCallStateProcessor);
    }

    @Test
    public void testHandleCallStateUpdate() {
        byte[] callTypeData = new byte[] { 0, 1, 0, 0, 0, 0, 0, 0, 0, 0 };
        byte[] callStatusData = new byte[] { 9, 0, 0, 0 };
        CpuCommand callTypeCmd = new CpuCommand(0x40, 0x94, callTypeData);
        CpuCommand callStsCmd = new CpuCommand(0x40, 0x95, callStatusData);

        mCallStateReceiver.onCpuCommand(callStsCmd);
        Mockito.verifyZeroInteractions(mCallStateProcessor);
        mCallStateReceiver.onCpuCommand(callTypeCmd);
        Mockito.verify(mCallStateProcessor, Mockito.times(1))
                .onCallState(TYPE_CALL_ASSIST, STATE_CALL_LOADING);
        Mockito.verifyNoMoreInteractions(mCallStateProcessor);
    }

    @Test
    public void testHandleAutoAssistCallLoading() {
        byte[] callTypeData = new byte[] { 0, 6, 0, 0, 0, 0, 0, 0, 0, 0 };
        byte[] callStatusData = new byte[] { 9, 0, 0, 0 };
        CpuCommand callTypeCmd = new CpuCommand(0x40, 0x94, callTypeData);
        CpuCommand callStsCmd = new CpuCommand(0x40, 0x95, callStatusData);

        mCallStateReceiver.onCpuCommand(callStsCmd);
        Mockito.verifyZeroInteractions(mCallStateProcessor);
        mCallStateReceiver.onCpuCommand(callTypeCmd);
        Mockito.verify(mCallStateProcessor, Mockito.times(1))
                .onCallState(TYPE_CALL_ASSIST, STATE_CALL_AUTO_BCALL_LOADING);
        Mockito.verifyNoMoreInteractions(mCallStateProcessor);
    }

    @Test
    public void testHandleAutoAssistCallInappropriateState() {
        byte[] callTypeData = new byte[] { 0, 6, 0, 0, 0, 0, 0, 0, 0, 0 };
        byte[] callStatusData = new byte[] { 2, 0, 0, 0 };
        CpuCommand callTypeCmd = new CpuCommand(0x40, 0x94, callTypeData);
        CpuCommand callStsCmd = new CpuCommand(0x40, 0x95, callStatusData);

        mCallStateReceiver.onCpuCommand(callStsCmd);
        Mockito.verifyZeroInteractions(mCallStateProcessor);
        mCallStateReceiver.onCpuCommand(callTypeCmd);
        Mockito.verifyZeroInteractions(mCallStateProcessor);
    }

    @Test
    public void testHandleIvaCallDuringNoCall() {
        byte[] callTypeData = new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        byte[] callStatusData = new byte[] { 1, 0, 0, 0 };
        CpuCommand callTypeCmd = new CpuCommand(0x40, 0x94, callTypeData);
        CpuCommand callStsCmd = new CpuCommand(0x40, 0x95, callStatusData);
        mCallStateReceiver.onCpuCommand(callStsCmd);
        Mockito.verifyZeroInteractions(mCallStateProcessor);
        mCallStateReceiver.onCpuCommand(callTypeCmd);
        Mockito.verify(mCallStateProcessor, Mockito.times(1))
                .onCallState(TYPE_CALL_NO_CALL, STATE_CALL_IDLE);
        Mockito.verifyNoMoreInteractions(mCallStateProcessor);

        byte callStsLoading = 9;
        byte ivaActive = 1;
        callStatusData[0] = callStsLoading;
        callStatusData[1] = ivaActive;
        callStsCmd = new CpuCommand(0x40, 0x95, callStatusData);
        mCallStateReceiver.onCpuCommand(callStsCmd);
        Mockito.verify(mCallStateProcessor, Mockito.times(1))
                .onCallState(TYPE_CALL_NO_CALL, STATE_CALL_LOADING);
    }

    @Test
    public void testHandleIvaCallDuringECall() {
        byte[] callTypeData = new byte[] { 0, 3, 0, 0, 0, 0, 0, 0, 0, 0 };
        byte[] callStatusData = new byte[] { 1, 0, 0, 0 };
        CpuCommand callTypeCmd = new CpuCommand(0x40, 0x94, callTypeData);
        CpuCommand callStsCmd = new CpuCommand(0x40, 0x95, callStatusData);
        mCallStateReceiver.onCpuCommand(callStsCmd);
        Mockito.verifyZeroInteractions(mCallStateProcessor);
        mCallStateReceiver.onCpuCommand(callTypeCmd);
        Mockito.verifyZeroInteractions(mCallStateProcessor);

        byte callStsLoading = 9;
        byte ivaActive = 1;
        callStatusData[0] = callStsLoading;
        callStatusData[1] = ivaActive;
        callStsCmd = new CpuCommand(0x40, 0x95, callStatusData);
        mCallStateReceiver.onCpuCommand(callStsCmd);
        Mockito.verify(mCallStateProcessor, Mockito.times(1))
                .onCallState(TYPE_CALL_ECALL, STATE_CALL_LOADING);
    }
}
