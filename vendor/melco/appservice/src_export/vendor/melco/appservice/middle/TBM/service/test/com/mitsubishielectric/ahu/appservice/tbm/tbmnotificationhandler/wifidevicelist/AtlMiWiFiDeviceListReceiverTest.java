/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class AtlMiWiFiDeviceListReceiverTest {

    @Mock
    private IWiFiDeviceListProcessor mWiFiDeviceListProcessor;

    @Mock
    private ICpuCommandValidator mCpuCommandValidator;

    private AtlMiWiFiDeviceListReceiver mReceiver;

    private final static int END_OF_LIST_FLAG = 0x06;
    private final static int EMPTY_LIST_FLAG = 0x07;

    @Before
    public void setUp() throws Exception {
        mReceiver = new AtlMiWiFiDeviceListReceiver(mWiFiDeviceListProcessor,
                mCpuCommandValidator);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNull0Arg() {
        new AtlMiWiFiDeviceListReceiver(null, mCpuCommandValidator);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNull1Arg() {
        new AtlMiWiFiDeviceListReceiver(mWiFiDeviceListProcessor, null);
    }

    @Test
    public void onCpuCommandWithInvalidCmd() {
        CpuCommand cpuCommand = new CpuCommand();
        when(mCpuCommandValidator.validate(any())).thenReturn(false);

        mReceiver.onCpuCommand(cpuCommand);

        verify(mCpuCommandValidator, times(1)).validate(cpuCommand);
        verifyNoMoreInteractions(mWiFiDeviceListProcessor);
    }

    @Test
    public void onEmptyList() {
        final CpuCommand[] cpuCommands = {
                new CpuCommand(0x00, 0x00, new byte[]{EMPTY_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, })
        };
        final String[] expectedString = new String[]{};

        when(mCpuCommandValidator.validate(any())).thenReturn(true);

        for (CpuCommand cpuCommand : cpuCommands) {
            mReceiver.onCpuCommand(cpuCommand);
        }

        verify(mCpuCommandValidator, times(cpuCommands.length)).validate(any());
        verify(mWiFiDeviceListProcessor, times(1)).onDeviceListNotification(expectedString);
    }

    @Test
    public void onCpuCommandWith2Names() {
        final CpuCommand[] cpuCommands = {
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '1', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{2, 'a', 'a','a','a','a','a','a','a',
                                                         'd', 'e', 'v', '-', '2', 0, 0, 0}),
                // emulate cyclic EOL
                new CpuCommand(0x00, 0x00, new byte[]{END_OF_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, }),
                new CpuCommand(0x00, 0x00, new byte[]{END_OF_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, }),
                new CpuCommand(0x00, 0x00, new byte[]{END_OF_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, }),
                new CpuCommand(0x00, 0x00, new byte[]{END_OF_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, }),
                new CpuCommand(0x00, 0x00, new byte[]{END_OF_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, })
        };
        final String[] expectedString = {
                "dev-1", "aaaaaaaadev-2"
        };

        when(mCpuCommandValidator.validate(any())).thenReturn(true);

        for (CpuCommand cpuCommand : cpuCommands) {
            mReceiver.onCpuCommand(cpuCommand);
        }

        verify(mCpuCommandValidator, times(cpuCommands.length)).validate(any());
        verify(mWiFiDeviceListProcessor, times(1)).onDeviceListNotification(expectedString);
        verifyNoMoreInteractions(mWiFiDeviceListProcessor);
    }

    @Test
    public void onCpuCommandWith2NamesWithoutStopWord() {
        final CpuCommand[] cpuCommands = {
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '1', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{2, 'a', 'a','a','a','a','a','a','a',
                        'd', 'e', 'v', '-', '2', 0, 0, 0}),
        };

        when(mCpuCommandValidator.validate(any())).thenReturn(true);

        for (CpuCommand cpuCommand : cpuCommands) {
            mReceiver.onCpuCommand(cpuCommand);
        }

        verify(mCpuCommandValidator, times(cpuCommands.length)).validate(any());
        verifyZeroInteractions(mWiFiDeviceListProcessor);
    }

    @Test
    public void onCpuCommandWith9Names() {
        final CpuCommand[] cpuCommands = {
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '1', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '2', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '3', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '4', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '5', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '6', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '7', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '8', 0, 0, 0}),
                new CpuCommand(0x00, 0x00, new byte[]{1, 'd', 'e', 'v', '-', '9', 0, 0, 0}),
                // emulate cyclic EOL
                new CpuCommand(0x00, 0x00, new byte[]{END_OF_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, }),
                new CpuCommand(0x00, 0x00, new byte[]{END_OF_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, }),
                new CpuCommand(0x00, 0x00, new byte[]{END_OF_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, }),
                new CpuCommand(0x00, 0x00, new byte[]{END_OF_LIST_FLAG, 0, 0, 0, 0, 0, 0, 0, 0, })
        };
        final String[] expectedString = {
                "dev-1", "dev-2", "dev-3", "dev-4", "dev-5", "dev-6", "dev-7", "dev-8", "dev-9",
        };

        when(mCpuCommandValidator.validate(any())).thenReturn(true);

        for (CpuCommand cpuCommand : cpuCommands) {
            mReceiver.onCpuCommand(cpuCommand);
        }

        verify(mCpuCommandValidator, times(cpuCommands.length)).validate(any());
        verify(mWiFiDeviceListProcessor, times(1)).onDeviceListNotification(expectedString);
        verifyNoMoreInteractions(mWiFiDeviceListProcessor);
    }
}
