/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus;

import static com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus.WIFI_STS_OFF;
import static com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus.WIFI_STS_ON;
import static com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus.WIFI_STS_SNA;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AltMiWiFiStatusReceiverTest {
    @Mock
    private ICpuCommandValidator mValidatorMock;
    @Mock
    private IWiFiStatusProcessor mListenerMock;

    @InjectMocks
    private AltMiWiFiStatusReceiver uut;

    @Test
    public void invalidCommandTest() {
        when(mValidatorMock.validate(null)).thenReturn(false);
        uut.onCpuCommand(null);
        verify(mListenerMock, times(0)).onWiFiStatus(any(EWifiStatus.class));
    }

    @Test
    public void normalCommandTest() {
        when(mValidatorMock.validate(any(CpuCommand.class))).thenReturn(true);

        uut.onCpuCommand(createCommand(0));
        uut.onCpuCommand(createCommand(1));
        uut.onCpuCommand(createCommand(0));
        uut.onCpuCommand(createCommand(1));
        uut.onCpuCommand(createCommand(3));

        verify(mListenerMock, times(2)).onWiFiStatus(WIFI_STS_ON);
        verify(mListenerMock, times(2)).onWiFiStatus(WIFI_STS_OFF);
        verify(mListenerMock, times(1)).onWiFiStatus(WIFI_STS_SNA);
    }

    private CpuCommand createCommand(int wiFiStatus) {
        final int cmd = 0x40;
        final int cmdType = 0x81;
        final int position = 16;

        CpuCommand command = new CpuCommand(cmd, cmdType, new byte[position + 1]);
        command.data[position] = (byte) wiFiStatus;

        return command;
    }
}