/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_SIZE;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class InfotainmentStateReceiverTest {
    @Mock private IInfotainmentStateProcessor mProcessorMock;

    private InfotainmentStateReceiver receiver;

    @Before
    public void setUp() throws Exception {
        receiver = new InfotainmentStateReceiver(mProcessorMock);
    }

    @Test
    public void checkAllStates() throws InvalidObjectException {
        CpuCommand cpuCommand = new CpuCommand();

        Map<Integer, EISState> byteToState = new HashMap<>();
        byteToState.put(InterCpuMessageIndexes.ABNORMAL_INDEX, EISState.Abnormal);
        byteToState.put(InterCpuMessageIndexes.LOAD_SHED_INDEX, EISState.LoadShed);

        for (Integer idx : byteToState.keySet()) {
            cpuCommand.data = new byte[INTERACTION_STATUS_DATA_SIZE];
            cpuCommand.data[idx] = 1;
            cpuCommand.data[0] = 1;

            receiver.notify(cpuCommand);

            List<EISState> states = new ArrayList<>();
            states.add(EISState.Default);
            states.add(byteToState.get(idx));
            verify(mProcessorMock, times(1)).onInfotainmentState(states);
        }
    }

    @Test
    public void checkRearCameraStateIgnored() throws InvalidObjectException {
        CpuCommand cpuCommand = new CpuCommand();

        cpuCommand.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        cpuCommand.data[InterCpuMessageIndexes.REAR_CAMERA_INDEX] = 1;
        cpuCommand.data[0] = 1;

        receiver.notify(cpuCommand);

        List<EISState> states = new ArrayList<>();
        states.add(EISState.Default);
        verify(mProcessorMock, times(1)).onInfotainmentState(states);

        states.add(EISState.CameraRear);
        verify(mProcessorMock, times(0)).onInfotainmentState(states);
    }

    @Test
    public void checkEmergencyStateIgnored() throws InvalidObjectException {
        CpuCommand cpuCommand = new CpuCommand();

        cpuCommand.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        cpuCommand.data[InterCpuMessageIndexes.EMERGENCY_INDEX] = 1;
        cpuCommand.data[0] = 1;

        receiver.notify(cpuCommand);

        List<EISState> states = new ArrayList<>();
        states.add(EISState.Default);
        verify(mProcessorMock, times(1)).onInfotainmentState(states);

        states.add(EISState.Emergency);
        verify(mProcessorMock, times(0)).onInfotainmentState(states);
    }

    @Test
    public void checkAntitheftStateIgnored() throws InvalidObjectException {
        CpuCommand cpuCommand = new CpuCommand();

        cpuCommand.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        cpuCommand.data[InterCpuMessageIndexes.ANTI_THEFT_INDEX] = 1;
        cpuCommand.data[0] = 1;

        receiver.notify(cpuCommand);

        List<EISState> states = new ArrayList<>();
        states.add(EISState.Default);
        verify(mProcessorMock, times(1)).onInfotainmentState(states);

        states.add(EISState.AntiTheft);
        verify(mProcessorMock, times(0)).onInfotainmentState(states);
    }

    @Test
    public void notificationNormalTest() throws InvalidObjectException {
        CpuCommand cpuCmdAbnormal = new CpuCommand();
        CpuCommand cpuCmdDefault = new CpuCommand();

        byte abnormalCmdData[] = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte defaultCmdData[] = new byte[INTERACTION_STATUS_DATA_SIZE];

        defaultCmdData[0] = 1;
        abnormalCmdData[0] = 1;

        abnormalCmdData[5] = 1; // ABNORMAL STATE

        cpuCmdAbnormal.data = abnormalCmdData;
        cpuCmdDefault.data = defaultCmdData;

        receiver.notify(cpuCmdDefault);
        receiver.notify(cpuCmdAbnormal);
        receiver.notify(cpuCmdDefault);
        receiver.notify(cpuCmdAbnormal);

        List<EISState> abnormalStates = new ArrayList<>();
        abnormalStates.add(EISState.Default);
        abnormalStates.add(EISState.Abnormal);

        List<EISState> defaultStates = new ArrayList<>();
        defaultStates.add(EISState.Default);

        verify(mProcessorMock, times(2)).onInfotainmentState(abnormalStates);
        verify(mProcessorMock, times(2)).onInfotainmentState(defaultStates);
    }

    @Test(expected = InvalidObjectException.class)
    public void getDataState_InvalidObjectException() throws InvalidObjectException {
        byte[] givenInvalidData = new byte[InterCpuMessageIndexes.ABNORMAL_INDEX + 1];
        givenInvalidData[InterCpuMessageIndexes.ABNORMAL_INDEX] = 100; // out of data range

        receiver.notifyProcessor(givenInvalidData);
    }
}
