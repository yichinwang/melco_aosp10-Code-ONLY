package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_MAX_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_MIN_SIZE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IRearCameraNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;

public class RearCameraStateReceiverTest {
    private IRearCameraNotificationProcessor mockProcessor =
            mock(IRearCameraNotificationProcessor.class);
    private RearCameraStateReceiver rearCameraStateReceiver;

    @Before
    public void setUp() throws Exception {
        rearCameraStateReceiver = new RearCameraStateReceiver(mockProcessor);
    }

    @Test
    public void checkDataMinSizeNotDisplayed() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[INTERACTION_STATUS_DATA_MIN_SIZE];
        data[6] = 0;
        command.data = data;
        rearCameraStateReceiver.notify(command);
        verify(mockProcessor, times(1))
                .onRearCameraStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
    }

    @Test
    public void checkDataMinSizeDisplayed() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[INTERACTION_STATUS_DATA_MIN_SIZE];
        data[6] = 1;
        command.data = data;
        rearCameraStateReceiver.notify(command);
        verify(mockProcessor, times(1))
                .onRearCameraStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
    }

    @Test
    public void checkDataMaxSizeNotDisplayed() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[INTERACTION_STATUS_DATA_MAX_SIZE];
        data[6] = 0;
        command.data = data;
        rearCameraStateReceiver.notify(command);
        verify(mockProcessor, times(1))
                .onRearCameraStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
    }

    @Test
    public void checkDataMaxSizeDisplayed() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[INTERACTION_STATUS_DATA_MAX_SIZE];
        data[6] = 1;
        command.data = data;
        rearCameraStateReceiver.notify(command);
        verify(mockProcessor, times(1))
                .onRearCameraStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
    }

    @Test(expected = InvalidObjectException.class)
    public void checkDataIsNull() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = null;
        rearCameraStateReceiver.notify(command);
        verify(mockProcessor, times(0)).onRearCameraStateChanged(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void checkInvalidDataLength() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[4];
        rearCameraStateReceiver.notify(command);
        verify(mockProcessor, times(0)).onRearCameraStateChanged(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void checkInvalidData() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[INTERACTION_STATUS_DATA_MAX_SIZE];
        data[6] = 3;
        command.data = data;
        rearCameraStateReceiver.notify(command);
        verify(mockProcessor, times(0)).onRearCameraStateChanged(any());
    }

    @Test(expected = NullPointerException.class)
    public void checkInvalidArgument() throws NullPointerException {
        rearCameraStateReceiver = new RearCameraStateReceiver(null);
    }
}
