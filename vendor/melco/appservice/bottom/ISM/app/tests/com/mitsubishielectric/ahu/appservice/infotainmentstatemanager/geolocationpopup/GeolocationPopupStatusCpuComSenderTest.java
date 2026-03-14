/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.GeolocationPopupStatusCommand;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class GeolocationPopupStatusCpuComSenderTest {

    private ICpuCommandFactory mCpuCommandFactoryMock = mock(ICpuCommandFactory.class);
    private ICpuComSender mCpuComSenderMock = mock(ICpuComSender.class);

    GeolocationPopupStatusCpuComSender mGeolocationPopupStatusSender;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test(expected = NullPointerException.class)
    public void createSenderWithNullFactory() {
        mGeolocationPopupStatusSender =
                new GeolocationPopupStatusCpuComSender(null, mCpuComSenderMock);
    }

    @Test(expected = NullPointerException.class)
    public void createSenderWithNullAdapter() {
        mGeolocationPopupStatusSender =
                new GeolocationPopupStatusCpuComSender(mCpuCommandFactoryMock, null);
    }

    @Test
    public void onGeolocationPopupStatusChanged() {
        mGeolocationPopupStatusSender =
                new GeolocationPopupStatusCpuComSender(mCpuCommandFactoryMock, mCpuComSenderMock);
        CpuCommand mCpuCommand = new GeolocationPopupStatusCommand(EGeolocationPopupStatus.SHOW);
        when(mCpuCommandFactoryMock.createGeolocationPopupStatusCommand(
                        EGeolocationPopupStatus.SHOW))
                .thenReturn(mCpuCommand);

        mGeolocationPopupStatusSender.onGeolocationPopupStatusChanged(EGeolocationPopupStatus.SHOW);

        verify(mCpuCommandFactoryMock, times(1))
                .createGeolocationPopupStatusCommand(EGeolocationPopupStatus.SHOW);
        verify(mCpuComSenderMock, times(1)).sendCommand(mCpuCommand);
    }
}
