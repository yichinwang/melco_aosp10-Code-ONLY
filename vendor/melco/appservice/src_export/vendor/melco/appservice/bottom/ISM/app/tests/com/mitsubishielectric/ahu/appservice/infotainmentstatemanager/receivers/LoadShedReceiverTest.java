package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.LOAD_SHED_INVALID_DATA;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.LOAD_SHED_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.LOAD_SHED_ON;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InterCpuMessageIndexes;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ILoadShedNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LoadShedReceiverTest {
    @Mock private ILoadShedNotificationProcessor mMockProcessor;
    private LoadShedReceiver mReceiver;

    @Before
    public void setUp() {
        mReceiver = new LoadShedReceiver(mMockProcessor);
    }

    @Test(expected = NullPointerException.class)
    public void processorIsNull() {
        mReceiver = new LoadShedReceiver(null);
    }

    @Test
    public void notifyLoadShedTrue() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        command.data[InterCpuMessageIndexes.LOAD_SHED_INDEX] = LOAD_SHED_ON;
        mReceiver.notify(command);
        verify(mMockProcessor, times(1)).onLoadShedNotification(true);
    }

    @Test
    public void notifyLoadShedFalse() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        command.data[InterCpuMessageIndexes.LOAD_SHED_INDEX] = LOAD_SHED_OFF;
        mReceiver.notify(command);
        verify(mMockProcessor, times(1)).onLoadShedNotification(false);
    }

    @Test(expected = InvalidObjectException.class)
    public void commandDataIsNull() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = null;
        mReceiver.notify(command);
        verifyZeroInteractions(mMockProcessor);
    }

    @Test(expected = InvalidObjectException.class)
    public void invalidCommandDataLength() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[INTERACTION_STATUS_DATA_SIZE + 1];
        command.data[InterCpuMessageIndexes.LOAD_SHED_INDEX] = LOAD_SHED_ON;
        mReceiver.notify(command);
        verifyZeroInteractions(mMockProcessor);
    }

    @Test(expected = InvalidObjectException.class)
    public void invalidLoadShedData() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        command.data[InterCpuMessageIndexes.LOAD_SHED_INDEX] = LOAD_SHED_INVALID_DATA;
        mReceiver.notify(command);
        verifyZeroInteractions(mMockProcessor);
    }
}
