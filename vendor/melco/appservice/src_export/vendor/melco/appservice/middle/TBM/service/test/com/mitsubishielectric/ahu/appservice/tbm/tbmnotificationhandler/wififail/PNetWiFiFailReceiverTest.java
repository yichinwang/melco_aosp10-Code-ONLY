/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetWiFiFailReceiverTest {

    @Mock
    private IWiFiFailProcessor mWiFiFailProcessor;

    private PNetWiFiFailReceiver mWiFiFailReceiver;

    @Before
    public void setUp() {
        mWiFiFailReceiver = new PNetWiFiFailReceiver(mWiFiFailProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mWiFiFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mWiFiFailProcessor);
    }

    @Test
    public void testOnCpuCommandWiFiFailNotPresent() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mWiFiFailReceiver.onCpuCommand(command);
        Mockito.verify(mWiFiFailProcessor, Mockito.times(1))
                .onWiFiFail(EFailStatus.FAIL_STATUS_NOT_PRESENT);
    }

    @Test
    public void testOnCpuCommandWiFiFailPresent() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 1, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mWiFiFailReceiver.onCpuCommand(command);
        Mockito.verify(mWiFiFailProcessor, Mockito.times(1))
                .onWiFiFail(EFailStatus.FAIL_STATUS_PRESENT);
    }

    @Test
    public void testOnCpuCommandInvalidWiFiFailData() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 2, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mWiFiFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mWiFiFailProcessor);
    }
}
