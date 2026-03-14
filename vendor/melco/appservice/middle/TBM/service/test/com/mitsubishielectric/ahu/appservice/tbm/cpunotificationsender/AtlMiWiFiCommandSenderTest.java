/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public final class AtlMiWiFiCommandSenderTest {

    private final SetWiFiOnOffMiCommand mCmdOn = new SetWiFiOnOffMiCommand(true);
    private final SetWiFiOnOffMiCommand mCmdOff = new SetWiFiOnOffMiCommand(false);

    @Mock
    private ICpuComSender mCpuComSenderMock;

    private IWiFiCommandSender mWiFiCommandSender;

    @Before
    public void setUp() {
        mWiFiCommandSender = new AtlMiWiFiCommandSender(mCpuComSenderMock);
    }

    @Test(expected = NullPointerException.class)
    public void testNullPointerException() {
        new AtlMiWiFiCommandSender(null);
    }

    @Test
    public void testAtlMiSetOn() {
        mWiFiCommandSender.setWifiOnOff(true);
        verify(mCpuComSenderMock, times(1)).sendCommand(mCmdOn);
        verifyNoMoreInteractions(mCpuComSenderMock);
    }

    @Test
    public void testAtlMiSetOff() {
        mWiFiCommandSender.setWifiOnOff(false);
        verify(mCpuComSenderMock, times(1)).sendCommand(mCmdOff);
        verifyNoMoreInteractions(mCpuComSenderMock);
    }
}
