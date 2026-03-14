package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IPhoneCallStateNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;

public class PhoneCallNotificationReceiverTest {
    private IPhoneCallStateNotificationProcessor mockProcessor =
            mock(IPhoneCallStateNotificationProcessor.class);
    private PhoneCallNotificationReceiver phoneCallNotificationReceiver;

    @Before
    public void setUp() throws Exception {
        phoneCallNotificationReceiver = new PhoneCallNotificationReceiver(mockProcessor);
    }

    @Test
    public void checkNotActive() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[3];
        data[0] = 1;
        data[1] = 0;
        data[2] = 0;
        command.data = data;
        phoneCallNotificationReceiver.notify(command);
        verify(mockProcessor, times(1)).onPhoneCallStateNotification(EPhoneCallState.NOT_ACTIVE);
    }

    @Test
    public void checkActive() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[3];
        data[0] = 1;
        data[1] = 0;
        data[2] = 1;
        command.data = data;
        phoneCallNotificationReceiver.notify(command);
        verify(mockProcessor, times(1)).onPhoneCallStateNotification(EPhoneCallState.ACTIVE);
    }

    @Test(expected = InvalidObjectException.class)
    public void checkDataIsNull() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = null;
        phoneCallNotificationReceiver.notify(command);
        verify(mockProcessor, times(0)).onPhoneCallStateNotification(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void checkInvalidDataLength() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[4];
        data[0] = 1;
        data[1] = 0;
        data[2] = 0;
        command.data = data;
        phoneCallNotificationReceiver.notify(command);
        verify(mockProcessor, times(0)).onPhoneCallStateNotification(any());
    }

    @Test
    public void checkInvalidInfoType() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[3];
        data[0] = 0;
        data[1] = 0;
        data[2] = 1;
        command.data = data;
        phoneCallNotificationReceiver.notify(command);
        verify(mockProcessor, times(0)).onPhoneCallStateNotification(any());
    }

    @Test(expected = InvalidObjectException.class)
    public void checkInvalidData() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        byte[] data = new byte[3];
        data[0] = 1;
        data[1] = 1;
        data[2] = 0;
        command.data = data;
        phoneCallNotificationReceiver.notify(command);
        verify(mockProcessor, times(0)).onPhoneCallStateNotification(any());
    }
}
