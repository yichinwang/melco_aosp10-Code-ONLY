/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.RADIO_OFF_DELAY_MAX_VALUE;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.processor.IRadioOffDelayProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RadioOffDelayReceiverTest {
    @Mock private IRadioOffDelayProcessor mProcessorMock;
    private RadioOffDelayReceiver mReceiver;

    @Before
    public void setUp() {
        mReceiver = new RadioOffDelayReceiver(mProcessorMock);
    }

    @Test(expected = NullPointerException.class)
    public void processorIsNull() {
        mReceiver = new RadioOffDelayReceiver(null);
    }

    @Test
    public void notifyRadioOffDelayValidValue() throws InvalidObjectException {
        final int receivedValue = RADIO_OFF_DELAY_MAX_VALUE;

        CpuCommand command = new CpuCommand();
        command.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        command.data[InterCpuMessageIndexes.PWR_ACC_DELAY_ACT_HIGH_INDEX] =
                (byte) (receivedValue >> 8);
        command.data[InterCpuMessageIndexes.PWR_ACC_DELAY_ACT_LOW_INDEX] = (byte) receivedValue;
        mReceiver.notify(command);
        verify(mProcessorMock, times(1)).onRadioOffDelayNotification(receivedValue);
    }

    @Test(expected = InvalidObjectException.class)
    public void notifyRadioOffDelayInvalidValue() throws InvalidObjectException {
        final int receivedValue = RADIO_OFF_DELAY_MAX_VALUE + 1;

        CpuCommand command = new CpuCommand();
        command.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        command.data[InterCpuMessageIndexes.PWR_ACC_DELAY_ACT_HIGH_INDEX] =
                (byte) (receivedValue >> 8);
        command.data[InterCpuMessageIndexes.PWR_ACC_DELAY_ACT_LOW_INDEX] = (byte) receivedValue;
        mReceiver.notify(command);
        verifyZeroInteractions(mProcessorMock);
    }

    @Test(expected = InvalidObjectException.class)
    public void commandDataIsNull() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = null;
        mReceiver.notify(command);
        verifyZeroInteractions(mProcessorMock);
    }

    @Test(expected = InvalidObjectException.class)
    public void invalidCommandDataLength() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[INTERACTION_STATUS_DATA_SIZE + 1];
        command.data[InterCpuMessageIndexes.PWR_ACC_DELAY_ACT_HIGH_INDEX] = 1;
        mReceiver.notify(command);
        verifyZeroInteractions(mProcessorMock);
    }
}
