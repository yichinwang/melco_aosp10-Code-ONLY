/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetSignalStrengthReceiverTest {

    @Mock
    private ISignalStrengthProcessor mSignalStrengthProcessor;

    private PNetSignalStrengthReceiver mSignalStrengthReceiver;

    @Before
    public void setUp() {
        mSignalStrengthReceiver = new PNetSignalStrengthReceiver(mSignalStrengthProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mSignalStrengthReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mSignalStrengthProcessor);
    }

    @Test
    public void testOnCpuCommandSignalStrengthValid() {
        byte[] data = new byte[] {0, 0, 0, 0, 0, 0, 3, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x94, data);
        mSignalStrengthReceiver.onCpuCommand(command);
        Mockito.verify(mSignalStrengthProcessor, Mockito.times(1))
                .onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_3);
    }
}
