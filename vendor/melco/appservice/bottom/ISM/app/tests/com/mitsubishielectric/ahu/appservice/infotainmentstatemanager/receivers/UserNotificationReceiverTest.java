/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.USER_ON;
import static junit.framework.Assert.assertTrue;
import static junit.framework.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IUserNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class UserNotificationReceiverTest {
    @Mock private IUserNotificationProcessor mProcessorMock;

    @Test
    public void notificationNormalTest() throws InvalidObjectException {
        UserNotificationReceiver receiver = new UserNotificationReceiver(mProcessorMock);

        CpuCommand cpuCmdUserOff = new CpuCommand();
        CpuCommand cpuCmdUserOn = new CpuCommand();

        byte[] userOffCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] userOnCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];

        userOffCmdData[0] = USER_OFF;
        userOnCmdData[0] = 1; // USER ON

        cpuCmdUserOff.data = userOffCmdData;
        cpuCmdUserOn.data = userOnCmdData;

        receiver.notify(cpuCmdUserOff);
        receiver.notify(cpuCmdUserOff);
        receiver.notify(cpuCmdUserOn);
        receiver.notify(cpuCmdUserOn);
        receiver.notify(cpuCmdUserOff);

        verify(mProcessorMock, times(3)).onUserNotification(false);
        verify(mProcessorMock, times(2)).onUserNotification(true);
    }

    @Test
    public void notificationInvalidDataTest() throws InvalidObjectException {
        UserNotificationReceiver receiver = new UserNotificationReceiver(mProcessorMock);

        CpuCommand cpuCmdUserOn = new CpuCommand();
        CpuCommand cpuCmdInvalidData = new CpuCommand();
        CpuCommand cpuCmdInvalidDataLen = new CpuCommand();
        CpuCommand cpuCmdNullData = new CpuCommand();

        byte[] userOnCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] invalidCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] invalidDataLen = new byte[20];

        userOnCmdData[0] = USER_ON;
        invalidCmdData[0] = -1; // INVALID

        cpuCmdUserOn.data = userOnCmdData;
        cpuCmdInvalidData.data = invalidCmdData;
        cpuCmdInvalidDataLen.data = invalidDataLen;
        cpuCmdNullData.data = null;

        receiver.notify(cpuCmdUserOn);
        receiver.notify(cpuCmdUserOn);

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

        receiver.notify(cpuCmdUserOn);

        verify(mProcessorMock, times(3)).onUserNotification(true);
    }
}
