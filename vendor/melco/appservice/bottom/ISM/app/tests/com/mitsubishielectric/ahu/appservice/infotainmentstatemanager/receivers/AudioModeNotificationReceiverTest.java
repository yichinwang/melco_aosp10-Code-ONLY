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

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAudioModeNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AudioModeNotificationReceiverTest {
    @Mock private IAudioModeNotificationProcessor mProcessorMock;

    @Test
    public void notificationNormalTest() throws InvalidObjectException {
        AudioModeNotificationReceiver receiver = new AudioModeNotificationReceiver(mProcessorMock);

        CpuCommand cpuCmdAudioOff = new CpuCommand();
        CpuCommand cpuCmdAudioOn = new CpuCommand();
        CpuCommand cpuCmdAudioOnExEnt = new CpuCommand();

        byte[] audioOffCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] audioOnCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] audioOnExEntCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];

        audioOffCmdData[12] = 0; // OFF
        audioOnCmdData[12] = 2; // ON
        audioOnExEntCmdData[12] = 1; // ON ExEnt

        cpuCmdAudioOff.data = audioOffCmdData;
        cpuCmdAudioOn.data = audioOnCmdData;
        cpuCmdAudioOnExEnt.data = audioOnExEntCmdData;

        receiver.notify(cpuCmdAudioOff);
        receiver.notify(cpuCmdAudioOff);
        receiver.notify(cpuCmdAudioOn);
        receiver.notify(cpuCmdAudioOn);
        receiver.notify(cpuCmdAudioOff);
        receiver.notify(cpuCmdAudioOnExEnt);

        verify(mProcessorMock, times(3)).onAudioModeNotification(EAudioMode.Off);
        verify(mProcessorMock, times(2)).onAudioModeNotification(EAudioMode.On);
        verify(mProcessorMock, times(1)).onAudioModeNotification(EAudioMode.OnExEnt);
    }

    @Test
    public void notificationInvalidDataTest() throws InvalidObjectException {
        AudioModeNotificationReceiver receiver = new AudioModeNotificationReceiver(mProcessorMock);

        CpuCommand cpuCmdAudioOn = new CpuCommand();
        CpuCommand cpuCmdInvalidData = new CpuCommand();
        CpuCommand cpuCmdInvalidDataLen = new CpuCommand();
        CpuCommand cpuCmdNullData = new CpuCommand();

        byte[] audioOnCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] invalidCmdData = new byte[INTERACTION_STATUS_DATA_SIZE];
        byte[] invalidDataLen = new byte[20];

        audioOnCmdData[12] = 2; // ON
        invalidCmdData[12] = -10; // INVALID

        cpuCmdAudioOn.data = audioOnCmdData;
        cpuCmdInvalidData.data = invalidCmdData;
        cpuCmdInvalidDataLen.data = invalidDataLen;
        cpuCmdNullData.data = null;

        receiver.notify(cpuCmdAudioOn);
        receiver.notify(cpuCmdAudioOn);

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

        receiver.notify(cpuCmdAudioOn);

        verify(mProcessorMock, times(3)).onAudioModeNotification(EAudioMode.On);
    }
}
