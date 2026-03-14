/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetWiFiStatusReceiverTest {

    @Mock
    private IWiFiStatusProcessor mWiFiStatusProcessor;

    private PNetWiFiStatusReceiver mWiFiStatusReceiver;

    @Before
    public void setUp() {
        mWiFiStatusReceiver = new PNetWiFiStatusReceiver(mWiFiStatusProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mWiFiStatusReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mWiFiStatusProcessor);
    }

    @Test
    public void testOnCpuCommandWifiOn() {
        byte[] data = new byte[] {0, 0, 0, 1};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mWiFiStatusReceiver.onCpuCommand(command);
        Mockito.verify(mWiFiStatusProcessor, Mockito.times(1))
                .onWiFiStatus(EWifiStatus.WIFI_STS_ON);
    }

    @Test
    public void testOnCpuCommandWifiOff() {
        byte[] data = new byte[] {0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mWiFiStatusReceiver.onCpuCommand(command);
        Mockito.verify(mWiFiStatusProcessor, Mockito.times(1))
                .onWiFiStatus(EWifiStatus.WIFI_STS_OFF);
    }

    @Test
    public void testOnCpuCommandWifiSna() {
        byte[] data = new byte[] {0, 0, 0, 3};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mWiFiStatusReceiver.onCpuCommand(command);
        Mockito.verify(mWiFiStatusProcessor, Mockito.times(1))
                .onWiFiStatus(EWifiStatus.WIFI_STS_SNA);
    }

    @Test
    public void testOnCpuCommandInvalidWifiStsData() {
        byte[] data = new byte[] {0, 0, 0, 2};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mWiFiStatusReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mWiFiStatusProcessor);
    }
}
