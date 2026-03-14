/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetAudioRequestReceiverTest {

    @Mock
    private IAudioRequestProcessor mAudioRequestProcessor;

    private PNetAudioRequestReceiver mAudioRequestReceiver;

    @Before
    public void setUp() {
        mAudioRequestReceiver = new PNetAudioRequestReceiver(mAudioRequestProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testOnCpuCommandValidationFailed() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mAudioRequestReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mAudioRequestProcessor);
    }

    @Test
    public void testOnCpuCommandAudioRequestActive() {
        byte[] data = new byte[] {0, 0, 1, 0};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mAudioRequestReceiver.onCpuCommand(command);
        Mockito.verify(mAudioRequestProcessor, Mockito.times(1))
                .onAudioRequest(true);
    }

    @Test
    public void testOnCpuCommandAudioRequestInactive() {
        byte[] data = new byte[] {0, 0, 0, 0};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mAudioRequestReceiver.onCpuCommand(command);
        Mockito.verify(mAudioRequestProcessor, Mockito.times(1))
                .onAudioRequest(false);
    }

    @Test
    public void testOnCpuCommandInvalidAudioRequestData() {
        byte[] data = new byte[] {0, 0, 2, 0};
        CpuCommand command = new CpuCommand(0x40, 0x95, data);
        mAudioRequestReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mAudioRequestProcessor);
    }
}
