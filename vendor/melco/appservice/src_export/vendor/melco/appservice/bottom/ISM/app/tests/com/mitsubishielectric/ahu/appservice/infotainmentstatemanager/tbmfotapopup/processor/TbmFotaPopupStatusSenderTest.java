/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class TbmFotaPopupStatusSenderTest {

    @Mock private ICpuComSender mCpuComSenderMock;

    @Mock private ICpuCommandFactory mCpuCommandFactoryMock;

    @Mock private CpuCommand mCommandMock;

    private TbmFotaPopupStatusSender mTbmFotaPopupStatusSender;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mTbmFotaPopupStatusSender =
                new TbmFotaPopupStatusSender(mCpuComSenderMock, mCpuCommandFactoryMock);
    }

    @Test(expected = NullPointerException.class)
    public void cpuComSenderIsNull() {
        mTbmFotaPopupStatusSender = new TbmFotaPopupStatusSender(null, mCpuCommandFactoryMock);
    }

    @Test(expected = NullPointerException.class)
    public void cpuComFactoryIsNull() {
        mTbmFotaPopupStatusSender = new TbmFotaPopupStatusSender(mCpuComSenderMock, null);
    }

    @Test
    public void sendTbmFotaPopupStatusShowCommandTest() {
        when(mCpuCommandFactoryMock.createTbmFotaPopupCommand(ETbmFotaPopupStatus.SHOW))
                .thenReturn(mCommandMock);

        mTbmFotaPopupStatusSender.onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.SHOW);
        verify(mCpuCommandFactoryMock, times(1))
                .createTbmFotaPopupCommand(ETbmFotaPopupStatus.SHOW);
        verify(mCpuComSenderMock, times(1)).sendCommand(mCommandMock);
    }

    @Test
    public void sendTbmFotaPopupStatusHideCommandTest() {
        when(mCpuCommandFactoryMock.createTbmFotaPopupCommand(ETbmFotaPopupStatus.HIDE))
                .thenReturn(mCommandMock);

        mTbmFotaPopupStatusSender.onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.HIDE);
        verify(mCpuCommandFactoryMock, times(1))
                .createTbmFotaPopupCommand(ETbmFotaPopupStatus.HIDE);
        verify(mCpuComSenderMock, times(1)).sendCommand(mCommandMock);
    }
}
