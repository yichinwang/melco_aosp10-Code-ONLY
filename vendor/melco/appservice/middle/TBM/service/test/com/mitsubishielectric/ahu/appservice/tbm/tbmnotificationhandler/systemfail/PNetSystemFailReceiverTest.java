/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail;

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
public class PNetSystemFailReceiverTest {

    @Mock
    private ISystemFailProcessor mSystemFailProcessor;

    private PNetSystemFailReceiver mSystemFailReceiver;

    @Before
    public void setUp() {
        mSystemFailReceiver = new PNetSystemFailReceiver(mSystemFailProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mSystemFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mSystemFailProcessor);
    }

    @Test
    public void testOnCpuCommandSystemFailNotPresent() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mSystemFailReceiver.onCpuCommand(command);
        Mockito.verify(mSystemFailProcessor, Mockito.times(1))
                .onSystemFail(EFailStatus.FAIL_STATUS_NOT_PRESENT);
    }

    @Test
    public void testOnCpuCommandSystemFailPresent() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 1, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mSystemFailReceiver.onCpuCommand(command);
        Mockito.verify(mSystemFailProcessor, Mockito.times(1))
                .onSystemFail(EFailStatus.FAIL_STATUS_PRESENT);
    }

    @Test
    public void testOnCpuCommandInvalidSystemFailData() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 2, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mSystemFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mSystemFailProcessor);
    }
}
