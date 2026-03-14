/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail;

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
public class PNetGpsFailReceiverTest {

    @Mock
    private IGpsFailProcessor mGpsFailProcessor;

    private PNetGpsFailReceiver mGpsFailReceiver;

    @Before
    public void setUp() {
        mGpsFailReceiver = new PNetGpsFailReceiver(mGpsFailProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mGpsFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mGpsFailProcessor);
    }

    @Test
    public void testOnCpuCommandGpsFailDefault() {
        byte[] data = new byte[] {0, 0, -1, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mGpsFailReceiver.onCpuCommand(command);
        Mockito.verify(mGpsFailProcessor, Mockito.times(1))
                .onGpsFail(EFailStatus.DEFAULT);
    }

    @Test
    public void testOnCpuCommandGpsFailNotPresent() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mGpsFailReceiver.onCpuCommand(command);
        Mockito.verify(mGpsFailProcessor, Mockito.times(1))
                .onGpsFail(EFailStatus.FAIL_STATUS_NOT_PRESENT);
    }

    @Test
    public void testOnCpuCommandGpsFailPresent() {
        byte[] data = new byte[] {0, 0, 1, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mGpsFailReceiver.onCpuCommand(command);
        Mockito.verify(mGpsFailProcessor, Mockito.times(1))
                .onGpsFail(EFailStatus.FAIL_STATUS_PRESENT);
    }

    @Test
    public void testOnCpuCommandInvalidGpsFailData() {
        byte[] data = new byte[] {0, 0, 2, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mGpsFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mGpsFailProcessor);
    }
}
