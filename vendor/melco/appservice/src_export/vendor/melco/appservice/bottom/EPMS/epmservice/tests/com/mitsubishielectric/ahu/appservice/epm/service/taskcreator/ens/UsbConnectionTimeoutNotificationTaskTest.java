/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.IUsbConnectionTimeoutListener;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class UsbConnectionTimeoutNotificationTaskTest {
    @Mock private IUsbConnectionTimeoutListener mUsbConnectionTimeoutListenerMock;

    @InjectMocks private UsbConnectionTimeoutNotificationTask mUsbConnectionTimeoutNotificationTask;

    @Test
    public void run() {
        mUsbConnectionTimeoutNotificationTask.run();
        verify(mUsbConnectionTimeoutListenerMock).onUsbConnectionTimeout();
    }
}
