/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge;

import com.mitsubishielectric.ahu.appservice.tbm.EConciergeStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AtlMiConciergeReceiverTest {
    @Mock
    private IConciergeProcessor mockConciergeProcessor;

    @Mock
    private ICpuCommandValidator mockCpuCommandValidator;

    @InjectMocks
    private AtlMiConciergeReceiver conciergeReceiver;

    @Test(expected=IllegalStateException.class)
    public void noConfigForParameter() {
        CpuCommand cpuCommand = createCpuCommand((byte)0x00);

        conciergeReceiver.onCpuCommand(cpuCommand);
    }

    private CpuCommand createCpuCommand(byte value) {
        final int cmd = 0x40;
        final int cmdType = 0x82;
        final int position = 3;

        CpuCommand command = new CpuCommand(cmd, cmdType, new byte[position + 1]);
        command.data[position] = value;

        return command;
    }
}
