/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_SIZE;
import static junit.framework.Assert.assertTrue;
import static junit.framework.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IBtAndWifiNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class BtAndWifiNotificationReceiverTest {
    @Mock private IBtAndWifiNotificationProcessor mProcessorMock;

    @Test
    public void notificationNormalTest() throws InvalidObjectException {
        BtAndWifiNotificationReceiver receiver = new BtAndWifiNotificationReceiver(mProcessorMock);

        CpuCommand cpuCmdInactive = new CpuCommand();
        CpuCommand cpuCmdActive = new CpuCommand();

        byte[] inactiveCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] activeCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];

        inactiveCmdData[13] = 0; // INACTIVE
        activeCmdData[13] = 1; // ACTIVE

        cpuCmdInactive.data = inactiveCmdData;
        cpuCmdActive.data = activeCmdData;

        receiver.notify(cpuCmdInactive);
        receiver.notify(cpuCmdInactive);
        receiver.notify(cpuCmdActive);
        receiver.notify(cpuCmdActive);
        receiver.notify(cpuCmdInactive);

        verify(mProcessorMock, times(3)).onBtAndWifiNotification(false);
        verify(mProcessorMock, times(2)).onBtAndWifiNotification(true);
    }

    @Test
    public void notificationInvalidDataTest() throws InvalidObjectException {
        BtAndWifiNotificationReceiver receiver = new BtAndWifiNotificationReceiver(mProcessorMock);

        CpuCommand cpuCmdActive = new CpuCommand();
        CpuCommand cpuCmdInvalidData = new CpuCommand();
        CpuCommand cpuCmdInvalidDataLen = new CpuCommand();
        CpuCommand cpuCmdNullData = new CpuCommand();

        byte[] activeCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] invalidCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] invalidDataLen = new byte[20];

        activeCmdData[13] = 1; // ACTIVE
        invalidCmdData[13] = -1; // INVALID

        cpuCmdActive.data = activeCmdData;
        cpuCmdInvalidData.data = invalidCmdData;
        cpuCmdInvalidDataLen.data = invalidDataLen;
        cpuCmdNullData.data = null;

        receiver.notify(cpuCmdActive);
        receiver.notify(cpuCmdActive);

        try {
            receiver.notify(cpuCmdInvalidData);
            fail();
        } catch (Exception e) {
            assertTrue(e instanceof InvalidObjectException);
        }

        try {
            receiver.notify(cpuCmdInvalidDataLen);
            fail();
        } catch (Exception e) {
            assertTrue(e instanceof InvalidObjectException);
        }

        try {
            receiver.notify(cpuCmdNullData);
            fail();
        } catch (Exception e) {
            assertTrue(e instanceof InvalidObjectException);
        }

        receiver.notify(cpuCmdActive);

        verify(mProcessorMock, times(3)).onBtAndWifiNotification(true);
    }
}
