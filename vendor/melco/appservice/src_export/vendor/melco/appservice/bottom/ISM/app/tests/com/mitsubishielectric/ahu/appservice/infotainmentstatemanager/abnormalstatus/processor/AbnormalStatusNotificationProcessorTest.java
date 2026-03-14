/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.abnormalstatus.processor;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AbnormalStatusNotificationProcessorTest {
    @Mock IAbnormalStatusNotificationProcessorListener mListenerMock;

    AbnormalStatusNotificationProcessor uut;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);
        uut = new AbnormalStatusNotificationProcessor();
        uut.addListener(mListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void addListener() {
        uut.addListener(null);
    }

    @Test
    public void changeStatusTest() {
        uut.onAbnormalStatus(true, EAbnormalStatusReason.UnderVoltage1);
        uut.onAbnormalStatus(true, EAbnormalStatusReason.UnderVoltage1);
        uut.onAbnormalStatus(true, EAbnormalStatusReason.UnderVoltage2);
        uut.onAbnormalStatus(true, EAbnormalStatusReason.UnderVoltage1);
        uut.onAbnormalStatus(true, EAbnormalStatusReason.UnderVoltage1);
        uut.onAbnormalStatus(false, EAbnormalStatusReason.UnderVoltage1);

        verify(mListenerMock, times(2))
                .onAbnormalStatusChanged(true, EAbnormalStatusReason.UnderVoltage1);
        verify(mListenerMock, times(1))
                .onAbnormalStatusChanged(true, EAbnormalStatusReason.UnderVoltage2);
        verify(mListenerMock, times(1))
                .onAbnormalStatusChanged(false, EAbnormalStatusReason.UnderVoltage1);
    }
}
