/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.MotaUpdateCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class MotaUpdateStatusSenderTest {

    private MotaUpdateStatusSender mMotaUpdateStatusSender;

    @Mock ICpuComSender mCpuComSenderMock;

    @Mock ICpuCommandFactory mCpuCommandFactoryMock;

    @Before
    public void initializeMotaUpdateStatusSenderTest() {
        mockStatic(MLog.class);
        mMotaUpdateStatusSender =
                new MotaUpdateStatusSender(mCpuComSenderMock, mCpuCommandFactoryMock);
    }

    /**
     * Verifies that the function onMotaStatusChanged() creates the command, calling the function
     * createMotaUpdateCommand() of the interface ICpuCommandFactory.
     */
    @Test
    public void createMotaUpdateCommandCallTest() {
        // Action
        mMotaUpdateStatusSender.onMotaStatusChanged(EMotaUpdateStatus.AVAILABLE);

        // Verification
        verify(mCpuCommandFactoryMock, times(1))
                .createMotaUpdateCommand(EMotaUpdateStatus.AVAILABLE);
    }

    /**
     * Verifies that the function onMotaStatusChanged() sends the command, calling the function
     * sendCommand of the interface ICpuComSender.
     */
    @Test
    public void sendCommandCallTest() {
        // Arrangements
        when(mCpuCommandFactoryMock.createMotaUpdateCommand(EMotaUpdateStatus.AVAILABLE))
                .thenReturn(new MotaUpdateCommand(EMotaUpdateStatus.AVAILABLE));

        // Action
        mMotaUpdateStatusSender.onMotaStatusChanged(EMotaUpdateStatus.AVAILABLE);

        // Verification
        verify(mCpuComSenderMock, times(1)).sendCommand(any(MotaUpdateCommand.class));
    }
}
