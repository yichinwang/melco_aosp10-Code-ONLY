/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.verifyNoMoreInteractions;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.EEnsEvent;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IUsbInterfaceEventListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Runnable.class})
public class UsbConnectionNotificationTaskTest {
    @Mock private IUsbInterfaceEventListener mUsbInterfaceEventListenerMock;

    private UsbConnectionNotificationTask mUsbConnectionNotificationTask;

    @Test
    public void runUsbConnected() {
        final EEnsEvent event = EEnsEvent.USB_CONNECTED;
        mUsbConnectionNotificationTask =
                new UsbConnectionNotificationTask(mUsbInterfaceEventListenerMock, event);

        mUsbConnectionNotificationTask.run();

        verify(mUsbInterfaceEventListenerMock).onUsbConnected();
    }

    @Test
    public void runUsbDisconnected() {
        final EEnsEvent event = EEnsEvent.USB_DISCONNECTED;
        mUsbConnectionNotificationTask =
                new UsbConnectionNotificationTask(mUsbInterfaceEventListenerMock, event);

        mUsbConnectionNotificationTask.run();

        verify(mUsbInterfaceEventListenerMock).onUsbDisconnected();
    }

    @Test(expected = IllegalArgumentException.class)
    public void runAppNullEnsEvent() {
        mUsbConnectionNotificationTask =
                new UsbConnectionNotificationTask(mUsbInterfaceEventListenerMock, null);

        mUsbConnectionNotificationTask.run();
    }

    @Test
    public void runAppNullEnsEventListener() {
        final EEnsEvent event = EEnsEvent.USB_CONNECTED;
        mUsbConnectionNotificationTask = new UsbConnectionNotificationTask(null, event);

        mUsbConnectionNotificationTask.run();
        verifyNoMoreInteractions(mUsbInterfaceEventListenerMock);
    }
}
