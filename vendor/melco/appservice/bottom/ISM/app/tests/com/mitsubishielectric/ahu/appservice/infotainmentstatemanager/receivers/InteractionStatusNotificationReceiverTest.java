package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_SIZE;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IInteractionStatusNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class InteractionStatusNotificationReceiverTest {
    @Mock private IInteractionStatusNotificationListener mProcessorMock;
    private InteractionStatusNotificationReceiver mReceiver;

    @Before
    public void setUp() {
        mReceiver = new InteractionStatusNotificationReceiver(mProcessorMock);
    }

    @Test(expected = NullPointerException.class)
    public void processorIsNull() {
        mReceiver = new InteractionStatusNotificationReceiver(null);
    }

    @Test
    public void notifyInteractionStatusNotification() throws InvalidObjectException {
        CpuCommand command = new CpuCommand();
        command.data = new byte[INTERACTION_STATUS_DATA_SIZE];
        mReceiver.notify(command);
        verify(mProcessorMock).onInteractionStatusNotification();
    }
}
