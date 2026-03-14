/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail;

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
public class PNetSosFailReceiverTest {

    @Mock
    private ISosFailProcessor mSosFailProcessor;

    private PNetSosFailReceiver mSosFailReceiver;

    @Before
    public void setUp() {
        mSosFailReceiver = new PNetSosFailReceiver(mSosFailProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mSosFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mSosFailProcessor);
    }

    @Test
    public void testOnCpuCommandSosFailNotPresent() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mSosFailReceiver.onCpuCommand(command);
        Mockito.verify(mSosFailProcessor, Mockito.times(1))
                .onSosFail(EFailStatus.FAIL_STATUS_NOT_PRESENT);
    }

    @Test
    public void testOnCpuCommandSosFailPresent() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 1, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mSosFailReceiver.onCpuCommand(command);
        Mockito.verify(mSosFailProcessor, Mockito.times(1))
                .onSosFail(EFailStatus.FAIL_STATUS_PRESENT);
    }

    @Test
    public void testOnCpuCommandInvalidSosFailData() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 2, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mSosFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mSosFailProcessor);
    }
}
