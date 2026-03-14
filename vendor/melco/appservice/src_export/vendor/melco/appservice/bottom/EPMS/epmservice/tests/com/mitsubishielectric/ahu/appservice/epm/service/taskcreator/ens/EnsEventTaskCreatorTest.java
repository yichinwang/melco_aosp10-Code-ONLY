/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.EEnsEvent;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IUsbConnectionTimeoutListener;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IUsbInterfaceEventListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({UsbConnectionNotificationTask.class, EnsEventTaskCreator.class})
public class EnsEventTaskCreatorTest {
    @Mock private IUsbInterfaceEventListener mUsbInterfaceEventListenerMock;

    @Mock private IUsbConnectionTimeoutListener mUsbConnectionTimeoutListenerMock;

    @Mock private UsbConnectionNotificationTask mUsbConnectionNotificationTaskMock;

    @Mock private UsbConnectionTimeoutNotificationTask mUsbConnectionTimeoutNotificationTaskMock;

    @InjectMocks private EnsEventTaskCreator mEnsEventTaskCreator;

    @Test(expected = NullPointerException.class)
    public void constructorUsbInterfaceEventListenerIsNull() {
        mEnsEventTaskCreator = new EnsEventTaskCreator(null, null);
    }

    @Test
    public void createUsbConnectionNotificationTask() throws Exception {
        final EEnsEvent event = EEnsEvent.USB_CONNECTED;
        whenNew(UsbConnectionNotificationTask.class)
                .withArguments(mUsbInterfaceEventListenerMock, event)
                .thenReturn(mUsbConnectionNotificationTaskMock);

        assertEquals(
                mUsbConnectionNotificationTaskMock,
                mEnsEventTaskCreator.createUsbConnectionNotificationTask(event));
    }

    @Test
    public void createUsbConnectionTimeoutNotificationTask() throws Exception {
        whenNew(UsbConnectionTimeoutNotificationTask.class)
                .withArguments(mUsbConnectionTimeoutListenerMock)
                .thenReturn(mUsbConnectionTimeoutNotificationTaskMock);

        assertEquals(
                mUsbConnectionTimeoutNotificationTaskMock,
                mEnsEventTaskCreator.createUsbConnectionTimeoutNotificationTask());
    }
}
