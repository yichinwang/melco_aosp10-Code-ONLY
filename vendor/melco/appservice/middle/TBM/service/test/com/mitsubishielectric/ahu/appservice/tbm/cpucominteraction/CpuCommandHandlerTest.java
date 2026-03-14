/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@RunWith(MockitoJUnitRunner.class)
public class CpuCommandHandlerTest {
    private CpuCommand buildCmd(int data) {
        return new CpuCommand(data, data, null);
    }

    @Mock
    private HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> mReceiversMock;

    @InjectMocks
    private CpuCommandHandler mCpuCommandHandler;

    @Mock
    private ICpuNotificationReceiver mICpuNotificationReceiver1;
    @Mock
    private ICpuNotificationReceiver mICpuNotificationReceiver2;
    @Mock
    private ICpuNotificationReceiver mICpuNotificationReceiver3;
    @Mock
    private ICpuNotificationReceiver mICpuNotificationReceiver4;
    @Mock
    private ICpuNotificationReceiver mICpuNotificationReceiver5;

    @Test (expected = NullPointerException.class)
    public void CpuCommandHandlerNullArg1() {
        // when
        new CpuCommandHandler(null);
    }

    @Test (expected = IllegalArgumentException.class)
    public void CpuCommandHandlerNullArg2() {
        // action
        when(mReceiversMock.containsKey(null)).thenReturn(true);

        // when
        new CpuCommandHandler(mReceiversMock);
    }

    @Test (expected = IllegalArgumentException.class)
    public void CpuCommandHandlerNullArg3() {
        // action
        when(mReceiversMock.containsValue(null)).thenReturn(true);

        // when
        new CpuCommandHandler(mReceiversMock);
    }

    @Test
    public void onReceiveCmdNullArg() throws RemoteException {
        // when
        mCpuCommandHandler.onReceiveCmd(null);
    }

    @Test
    public void getSubscriptionList() {
        // given
        Set<CpuCommand> givenKeySet = new HashSet<>(Arrays.asList(buildCmd(1),
                buildCmd(2)));

        // action
        when(mReceiversMock.keySet()).thenReturn(givenKeySet);

        // when/then
        Assert.assertEquals(Arrays.asList(buildCmd(1), buildCmd(2)),
                mCpuCommandHandler.getSubscriptionList());
    }

    @Test
    public void onReceiveCmd() {
        // given
        LinkedHashSet<ICpuNotificationReceiver> givenValueSetCpuCommand1 =
                new LinkedHashSet<>(Arrays.asList(mICpuNotificationReceiver1,
                        mICpuNotificationReceiver4));
        LinkedHashSet<ICpuNotificationReceiver> givenValueSetCpuCommand2 =
                new LinkedHashSet<>(Arrays.asList(mICpuNotificationReceiver3));

        // action
        when(mReceiversMock.get(buildCmd(1))).thenReturn(givenValueSetCpuCommand1);
        when(mReceiversMock.get(buildCmd(2))).thenReturn(givenValueSetCpuCommand2);

        // when
        mCpuCommandHandler.onReceiveCmd(buildCmd(1));
        mCpuCommandHandler.onReceiveCmd(buildCmd(2));

        // then
        verify(mICpuNotificationReceiver1, times(1)).onCpuCommand(buildCmd(1));
        verify(mICpuNotificationReceiver2, never()).onCpuCommand(buildCmd(1));
        verify(mICpuNotificationReceiver3, never()).onCpuCommand(buildCmd(1));
        verify(mICpuNotificationReceiver4, times(1)).onCpuCommand(buildCmd(1));
        verify(mICpuNotificationReceiver5, never()).onCpuCommand(buildCmd(1));

        verify(mICpuNotificationReceiver1, never()).onCpuCommand(buildCmd(2));
        verify(mICpuNotificationReceiver2, never()).onCpuCommand(buildCmd(2));
        verify(mICpuNotificationReceiver3, times(1)).onCpuCommand(buildCmd(2));
        verify(mICpuNotificationReceiver4, never()).onCpuCommand(buildCmd(2));
        verify(mICpuNotificationReceiver5, never()).onCpuCommand(buildCmd(2));
    }

    @Test
    public void onReceiveCmdWithIllegalArgumentException() {
        // given
        LinkedHashSet<ICpuNotificationReceiver> givenValueSetCpuCommand1 =
                new LinkedHashSet<>(Arrays.asList(mICpuNotificationReceiver1,
                        mICpuNotificationReceiver4));

        // action
        when(mReceiversMock.get(buildCmd(1))).thenReturn(givenValueSetCpuCommand1);

        doThrow(new IllegalArgumentException("error")).when(
                mICpuNotificationReceiver1).onCpuCommand(buildCmd(1));

        // when
        mCpuCommandHandler.onReceiveCmd(buildCmd(1));

        verify(mICpuNotificationReceiver1, times(1)).onCpuCommand(buildCmd(1));
        verifyZeroInteractions(mICpuNotificationReceiver4);
    }

    @Test
    public void testWifiSsidNotificationAtlMi() {
        ICpuNotificationReceiver receiver = mock(ICpuNotificationReceiver.class);
        CpuCommand emptySsidCommand = new CpuCommand(0x40, 0x84, null);
        CpuCommand firstSsidNotification = new CpuCommand(0x40, 0x84, new byte[] {1});
        CpuCommand secondSsidNotification = new CpuCommand(0x40, 0x84, new byte[] {2});
        HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> receivers = new HashMap<>();
        receivers.put(emptySsidCommand, new LinkedHashSet<>(Collections.singletonList(receiver)));
        mCpuCommandHandler = new CpuCommandHandler(receivers);

        mCpuCommandHandler.onReceiveCmd(firstSsidNotification);
        mCpuCommandHandler.onReceiveCmd(firstSsidNotification);
        mCpuCommandHandler.onReceiveCmd(secondSsidNotification);
        Mockito.verify(receiver, times(3)).onCpuCommand(emptySsidCommand);
    }

    @Test
    public void testWifiSsidNotificationAtlHi() {
        ICpuNotificationReceiver receiver = mock(ICpuNotificationReceiver.class);
        CpuCommand emptySsidCommand = new CpuCommand(0x40, 0x91, null);
        CpuCommand firstSsidNotification = new CpuCommand(0x40, 0x91, new byte[] {1});
        HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> receivers = new HashMap<>();
        receivers.put(emptySsidCommand, new LinkedHashSet<>(Collections.singletonList(receiver)));
        mCpuCommandHandler = new CpuCommandHandler(receivers);

        mCpuCommandHandler.onReceiveCmd(firstSsidNotification);
        mCpuCommandHandler.onReceiveCmd(firstSsidNotification);
        Mockito.verify(receiver, times(2)).onCpuCommand(emptySsidCommand);
    }

    @Test
    public void testWifiDeviceListNotificationAtlMi() {
        ICpuNotificationReceiver receiver = mock(ICpuNotificationReceiver.class);

        CpuCommand emptyDeviceListCommandAtlMi = new CpuCommand(0x40, 0x86, null);
        CpuCommand deviceListNotificationAtlMi = new CpuCommand(0x40, 0x86, new byte[] {1});

        CpuCommand emptyDeviceListCommandAtlHi = new CpuCommand(0x40, 0x93, null);
        CpuCommand deviceListNotificationAtlHi = new CpuCommand(0x40, 0x93, new byte[] {1});

        HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> receivers = new HashMap<>();
        receivers.put(emptyDeviceListCommandAtlMi,
                new LinkedHashSet<>(Collections.singletonList(receiver)));
        receivers.put(emptyDeviceListCommandAtlHi,
                new LinkedHashSet<>(Collections.singletonList(receiver)));
        mCpuCommandHandler = new CpuCommandHandler(receivers);

        mCpuCommandHandler.onReceiveCmd(deviceListNotificationAtlMi);
        mCpuCommandHandler.onReceiveCmd(deviceListNotificationAtlHi);
        Mockito.verify(receiver, times(1)).onCpuCommand(emptyDeviceListCommandAtlMi);
        Mockito.verify(receiver, times(1)).onCpuCommand(emptyDeviceListCommandAtlHi);
    }

    @Test
    public void testAtlHighUsbAudioNotification() {
        ICpuNotificationReceiver receiver = mock(ICpuNotificationReceiver.class);
        byte[] commandData = new byte[29];

        CpuCommand emptyUsbAudioCommand = new CpuCommand(0x40, 0x83, null);
        CpuCommand usbAudioNotification = new CpuCommand(0x40, 0x83, commandData);

        HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> receivers = new HashMap<>();
        receivers.put(emptyUsbAudioCommand,
                new LinkedHashSet<>(Collections.singletonList(receiver)));
        mCpuCommandHandler = new CpuCommandHandler(receivers);
        mCpuCommandHandler.onReceiveCmd(usbAudioNotification);
        commandData[26] = 1;
        mCpuCommandHandler.onReceiveCmd(usbAudioNotification);
        Mockito.verify(receiver, times(2)).onCpuCommand(emptyUsbAudioCommand);
    }
}
