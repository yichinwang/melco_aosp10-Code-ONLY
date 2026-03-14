/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ACallStatusCpuComSenderTest {
    @Mock private ICpuComSender mMockCpuComSender;

    @Mock private ICpuCommandFactory mMockCpuCommandFactory;

    @Test(expected = NullPointerException.class)
    public void cpuComSenderIsNull() {
        new ACallStatusCpuComSender(null, mMockCpuCommandFactory);
    }

    @Test(expected = NullPointerException.class)
    public void cpuComFactoryIsNull() {
        new ACallStatusCpuComSender(mMockCpuComSender, null);
    }
}
