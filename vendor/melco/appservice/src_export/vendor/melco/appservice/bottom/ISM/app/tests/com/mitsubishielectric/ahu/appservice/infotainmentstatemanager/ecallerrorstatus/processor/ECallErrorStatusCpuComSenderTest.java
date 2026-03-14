/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ECallErrorStatusCpuComSenderTest {
    private ECallErrorStatusCpuComSender mECallErrorStatusCpuComSender;

    @Mock private ICpuComSender mMockCpuComSender;

    @Mock private ICpuCommandFactory mMockCpuCommandFactory;

    @Before
    public void createECallErrorStatusCpuComSender() {
        mockStatic(MLog.class);
        mECallErrorStatusCpuComSender =
                new ECallErrorStatusCpuComSender(mMockCpuComSender, mMockCpuCommandFactory);
    }

    /**
     * verifies that the function createECallErrorStatusCommand() of the interface
     * ICpuCommandFactory can be called.
     */
    @Test
    public void createECallErrorStatusCommandCallTest() {
        EECallErrorStatus status = EECallErrorStatus.ON;
        mECallErrorStatusCpuComSender.onECallErrorStatusChanged(status);
        verify(mMockCpuCommandFactory, times(1)).createECallErrorStatusCommand(status);
    }
}
