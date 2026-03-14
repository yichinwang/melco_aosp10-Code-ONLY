/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetLteStatusReceiverTest {

    @Mock
    private ILteStatusProcessor mLteStatusProcessor;

    private PNetLteStatusReceiver mLteStatusReceiver;

    @Before
    public void setUp() {
        mLteStatusReceiver = new PNetLteStatusReceiver(mLteStatusProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mLteStatusReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mLteStatusProcessor);
    }

    @Test
    public void testOnCpuCommandLteStateNoNetwork() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mLteStatusReceiver.onCpuCommand(command);
        Mockito.verify(mLteStatusProcessor, Mockito.times(1))
                .onLteStatus(ELTEStatus.STATE_LTE_NONE);
    }

    @Test
    public void testOnCpuCommandLteState4G() {
        byte[] data = new byte[] {0, 0, 0, 1, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mLteStatusReceiver.onCpuCommand(command);
        Mockito.verify(mLteStatusProcessor, Mockito.times(1))
                .onLteStatus(ELTEStatus.STATE_LTE_4G);
    }

    @Test
    public void testOnCpuCommandLteStateHPlus() {
        byte[] data = new byte[] {0, 0, 0, 2, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mLteStatusReceiver.onCpuCommand(command);
        Mockito.verify(mLteStatusProcessor, Mockito.times(1))
                .onLteStatus(ELTEStatus.STATE_LTE_H_PLUS);
    }

    @Test
    public void testOnCpuCommandLteState3G() {
        byte[] data = new byte[] {0, 0, 0, 4, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mLteStatusReceiver.onCpuCommand(command);
        Mockito.verify(mLteStatusProcessor, Mockito.times(1))
                .onLteStatus(ELTEStatus.STATE_LTE_3G);
    }

    @Test
    public void testOnCpuCommandLteStateE() {
        byte[] data = new byte[] {0, 0, 0, 5, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mLteStatusReceiver.onCpuCommand(command);
        Mockito.verify(mLteStatusProcessor, Mockito.times(1))
                .onLteStatus(ELTEStatus.STATE_LTE_E);
    }

    @Test
    public void testOnCpuCommandLteState2G() {
        byte[] data = new byte[] {0, 0, 0, 6, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mLteStatusReceiver.onCpuCommand(command);
        Mockito.verify(mLteStatusProcessor, Mockito.times(1))
                .onLteStatus(ELTEStatus.STATE_LTE_2G);
    }

    @Test
    public void testOnCpuCommandInvalidLteData() {
        byte[] data = new byte[] {0, 0, 0, 7, 0, 0, 0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mLteStatusReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mLteStatusProcessor);
    }
}
