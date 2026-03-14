/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.UsbMapUpdateCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class UsbMapUpdateStatusSenderTest {

    private UsbMapUpdateStatusSender mUsbMapUpdateStatusSender;

    @Mock ICpuComSender mCpuComSenderMock;

    @Mock ICpuCommandFactory mCpuCommandFactoryMock;

    @Before
    public void initializeUsbMapUpdateStatusSenderTest() {
        mockStatic(MLog.class);
        mUsbMapUpdateStatusSender =
                new UsbMapUpdateStatusSender(mCpuComSenderMock, mCpuCommandFactoryMock);
    }

    /**
     * Verifies that the function onUsbMapRequestStatusChanged() creates the command, calling the
     * function createUsbMapUpdateCommand() of the interface ICpuCommandFactory.
     */
    @Test
    public void createUsbMapUpdateCommandCallTest() {
        // Action
        mUsbMapUpdateStatusSender.onUsbMapRequestStatusChanged(EUsbMapUpdate.AVAILABLE);

        // Verification
        verify(mCpuCommandFactoryMock, times(1)).createUsbMapUpdateCommand(EUsbMapUpdate.AVAILABLE);
    }

    /**
     * Verifies that the function onUsbMapRequestStatusChanged() sends the command, calling the
     * function sendCommand of the interface ICpuComSender.
     */
    @Test
    public void sendCommandCallTest() {
        // Arrangements
        when(mCpuCommandFactoryMock.createUsbMapUpdateCommand(EUsbMapUpdate.AVAILABLE))
                .thenReturn(new UsbMapUpdateCommand(EUsbMapUpdate.AVAILABLE));

        // Action
        mUsbMapUpdateStatusSender.onUsbMapRequestStatusChanged(EUsbMapUpdate.AVAILABLE);

        // Verification
        verify(mCpuComSenderMock, times(1)).sendCommand(any(UsbMapUpdateCommand.class));
    }
}
