/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ShutdownCancelCompletionCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ShutdownCancelCompletionVpsListenerTest {

    private ShutdownCancelCompletionVpsListener mShutdownCancelCompletionVpsListener;

    @Mock ICpuComSender mCpuComSenderMock;

    @Mock ICpuCommandFactory mCpuCommandFactoryMock;

    @Before
    public void initializeShutdownCancelCompletionTest() {
        mockStatic(MLog.class);

        mShutdownCancelCompletionVpsListener =
                new ShutdownCancelCompletionVpsListener(mCpuComSenderMock, mCpuCommandFactoryMock);
    }

    /**
     * Verifies that the function onAppRestart calls the function
     * createShutdownCancelCompletionCommand() from the interface ICpuCommandFactory.
     */
    @Test
    public void createShutdownCancelCompletionCommandCall() {
        // Action
        mShutdownCancelCompletionVpsListener.onAppRestart();

        // Verification
        verify(mCpuCommandFactoryMock, times(1)).createShutdownCancelCompletionCommand();
    }

    /**
     * Verifies that the function onAppRestart calls the function sendCommand() from the interface
     * ICpuComSender.
     */
    @Test
    public void sendCommandCall() {
        // Arrangements
        when(mCpuCommandFactoryMock.createShutdownCancelCompletionCommand())
                .thenReturn(new ShutdownCancelCompletionCommand());

        // Action
        mShutdownCancelCompletionVpsListener.onAppRestart();

        // Verification
        verify(mCpuComSenderMock, times(1)).sendCommand(any(ShutdownCancelCompletionCommand.class));
    }

    @Test
    public void onAppStart() {
        mShutdownCancelCompletionVpsListener.onAppStart();
    }

    @Test
    public void onAppStop() {
        mShutdownCancelCompletionVpsListener.onAppStop();
    }

    @Test
    public void onAppResume() {
        mShutdownCancelCompletionVpsListener.onAppResume();
    }
}
