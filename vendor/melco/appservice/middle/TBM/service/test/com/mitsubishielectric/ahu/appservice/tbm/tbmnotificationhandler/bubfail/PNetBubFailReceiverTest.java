/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetBubFailReceiverTest {

    @Mock
    private IBubFailProcessor mBubFailProcessor;

    private PNetBubFailReceiver mBubFailReceiver;

    @Before
    public void setUp() {
        mBubFailReceiver = new PNetBubFailReceiver(mBubFailProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mBubFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mBubFailProcessor);
    }

    @Test
    public void testOnCpuCommandBubFailDefault() {
        byte[] data = new byte[] {-1, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mBubFailReceiver.onCpuCommand(command);
        Mockito.verify(mBubFailProcessor, Mockito.times(1))
                .onBubFail(EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT);
    }

    @Test
    public void testOnCpuCommandBubFailNotPresent() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mBubFailReceiver.onCpuCommand(command);
        Mockito.verify(mBubFailProcessor, Mockito.times(1))
                .onBubFail(EBUBFailStatus.BUB_FAIL_STATUS_NO_FAIL);
    }

    @Test
    public void testOnCpuCommandBubMaintenanceFailPresent() {
        byte[] data = new byte[] {1, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mBubFailReceiver.onCpuCommand(command);
        Mockito.verify(mBubFailProcessor, Mockito.times(1))
                .onBubFail(EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL);
    }

    @Test
    public void testOnCpuCommandBubDownFailPresent() {
        byte[] data = new byte[] {2, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mBubFailReceiver.onCpuCommand(command);
        Mockito.verify(mBubFailProcessor, Mockito.times(1))
                .onBubFail(EBUBFailStatus.BUB_FAIL_STATUS_DOWN_FAIL);
    }

    @Test
    public void testOnCpuCommandInvalidBubFailData() {
        byte[] data = new byte[] {3, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mBubFailReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mBubFailProcessor);
    }
}
