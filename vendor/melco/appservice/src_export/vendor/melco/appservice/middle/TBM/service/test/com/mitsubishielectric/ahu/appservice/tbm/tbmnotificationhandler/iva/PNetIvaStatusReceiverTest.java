/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetIvaStatusReceiverTest {

    @Mock
    private IIvaStatusProcessor mIvaStatusProcessor;

    private PNetIvaStatusReceiver mIvaStatusReceiver;

    @Before
    public void setUp() {
        mIvaStatusReceiver = new PNetIvaStatusReceiver(mIvaStatusProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mIvaStatusReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mIvaStatusProcessor);
    }

    @Test
    public void testOnCpuCommandIvaActive() {
        byte[] data = new byte[] {0, 1, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mIvaStatusReceiver.onCpuCommand(command);
        Mockito.verify(mIvaStatusProcessor, Mockito.times(1))
                .onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
    }

    @Test
    public void testOnCpuCommandIvaInactive() {
        byte[] data = new byte[] {0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mIvaStatusReceiver.onCpuCommand(command);
        Mockito.verify(mIvaStatusProcessor, Mockito.times(1))
                .onIvaStatusChanged(ECallType.TYPE_CALL_NO_CALL);
    }

    @Test
    public void testOnCpuCommandInvalidIvaData() {
        byte[] data = new byte[] {0, 2, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mIvaStatusReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mIvaStatusProcessor);
    }
}
