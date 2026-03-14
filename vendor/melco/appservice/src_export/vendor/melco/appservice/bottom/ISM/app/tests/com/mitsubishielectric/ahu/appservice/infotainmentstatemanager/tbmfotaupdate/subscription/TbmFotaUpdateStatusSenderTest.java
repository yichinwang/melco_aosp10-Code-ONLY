/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.TbmFotaUpdateCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class TbmFotaUpdateStatusSenderTest {

    private TbmFotaUpdateStatusSender mTbmFotaUpdateStatusSender;

    @Mock ICpuComSender mCpuComSenderMock;

    @Mock ICpuCommandFactory mCpuCommandFactoryMock;

    @Before
    public void initializeTbmFotaUpdateStatusSenderTest() {
        mockStatic(MLog.class);
        mTbmFotaUpdateStatusSender =
                new TbmFotaUpdateStatusSender(mCpuComSenderMock, mCpuCommandFactoryMock);
    }

    /**
     * Verifies that the function onTbmFotaUpdateStatusNotification() creates the command, calling
     * the function createTbmFotaUpdateCommand() of the interface ICpuCommandFactory.
     */
    @Test
    public void createTbmFotaUpdateCommandCallTest() {
        // Action
        mTbmFotaUpdateStatusSender.onTbmFotaUpdateStatusNotification(
                ETbmFotaUpdateStatus.AVAILABLE);

        // Verification
        verify(mCpuCommandFactoryMock, times(1))
                .createTbmFotaUpdateCommand(ETbmFotaUpdateStatus.AVAILABLE);
    }

    /**
     * Verifies that the function onTbmFotaUpdateStatusNotification() sends the command, calling the
     * function sendCommand of the interface ICpuComSender.
     */
    @Test
    public void sendCommandCallTest() {
        // Arrangements
        when(mCpuCommandFactoryMock.createTbmFotaUpdateCommand(ETbmFotaUpdateStatus.AVAILABLE))
                .thenReturn(new TbmFotaUpdateCommand(ETbmFotaUpdateStatus.AVAILABLE));

        // Action
        mTbmFotaUpdateStatusSender.onTbmFotaUpdateStatusNotification(
                ETbmFotaUpdateStatus.AVAILABLE);

        // Verification
        verify(mCpuComSenderMock, times(1)).sendCommand(any(TbmFotaUpdateCommand.class));
    }
}
