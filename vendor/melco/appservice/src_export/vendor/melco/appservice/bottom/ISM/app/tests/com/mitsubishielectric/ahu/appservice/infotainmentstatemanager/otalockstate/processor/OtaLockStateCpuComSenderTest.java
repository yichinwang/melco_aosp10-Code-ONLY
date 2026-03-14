/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class OtaLockStateCpuComSenderTest {
    @Mock private ICpuComSender mMockCpuComSender;

    @Mock private ICpuCommandFactory mMockCpuCommandFactory;

    @Test(expected = NullPointerException.class)
    public void cpuComSenderIsNull() {
        new OtaLockStateCpuComSender(null, mMockCpuCommandFactory);
    }

    @Test(expected = NullPointerException.class)
    public void cpuComFactoryIsNull() {
        new OtaLockStateCpuComSender(mMockCpuComSender, null);
    }
}
