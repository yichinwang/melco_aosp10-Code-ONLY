/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IArchitectureProvider;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.TbmNotificationHandler;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.WiFiSsidGettingRequest;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CpuComInteractionTest {

    @Test
    public void testCpuComInteraction() {
        IArchitectureProvider architectureProvider = Mockito.mock(IArchitectureProvider.class);
        Mockito.when(architectureProvider.getArchitecture()).thenReturn(EArchitectureType.ATL_MI);
        TbmNotificationHandler handler = new TbmNotificationHandler(architectureProvider);

        CpuComManager manager = Mockito.mock(CpuComManager.class);
        CpuComInteraction cpuComInteraction = new CpuComInteraction(
                manager, handler.getCpuReceivers());
        Assert.assertNotNull(cpuComInteraction.getCpuComSender());
        Assert.assertNotNull(cpuComInteraction.getCpuComSubscription());

        cpuComInteraction.onFwServiceRestarted(Const.CMS_SERVICE, Mockito.mock(IBinder.class));
        Mockito.verifyZeroInteractions(manager);

        cpuComInteraction.onAppStart();
        cpuComInteraction.onAppStart();
        Mockito.verify(manager, Mockito.times(1))
                .sendCmd(Mockito.eq(new CpuCommand(0x40, 0x01, null)));
        Mockito.verify(manager, Mockito.times(1))
                .sendCmd(Mockito.eq(WiFiSsidGettingRequest.getWiFiSSIDGetCommand()));

        cpuComInteraction.onFwServiceRestarted(Const.CMS_SERVICE, Mockito.mock(IBinder.class));
        cpuComInteraction.onFwServiceRestarted(Const.CPU_COM_SERVICE, Mockito.mock(IBinder.class));
        Mockito.verify(manager, Mockito.times(2))
                .subscribeListCB(Mockito.anyList(), Mockito.any(ICpuComServiceListener.class));

        ICpuComSender sender = cpuComInteraction.getCpuComSender();
        CpuCommand command = new CpuCommand();
        cpuComInteraction.onAppStop();
        sender.sendCommand(command);
        Mockito.verifyNoMoreInteractions(manager);

        cpuComInteraction.onAppResume();
        sender.sendCommand(command);
        Mockito.verify(manager, Mockito.times(1)).sendCmd(command);
    }

    @Test
    public void testOnAppResumeRequestsSending() {
        IArchitectureProvider architectureProvider = Mockito.mock(IArchitectureProvider.class);
        Mockito.when(architectureProvider.getArchitecture()).thenReturn(EArchitectureType.ATL_MI);
        TbmNotificationHandler handler = new TbmNotificationHandler(architectureProvider);

        CpuComManager manager = Mockito.mock(CpuComManager.class);
        CpuComInteraction cpuComInteraction = new CpuComInteraction(
                manager, handler.getCpuReceivers());
        Assert.assertNotNull(cpuComInteraction.getCpuComSender());
        Assert.assertNotNull(cpuComInteraction.getCpuComSubscription());

        cpuComInteraction.onAppResume();
        Mockito.verify(manager, Mockito.times(1))
                .subscribeListCB(Mockito.anyList(), Mockito.any(ICpuComServiceListener.class));
        Mockito.verify(manager, Mockito.times(1))
                .sendCmd(Mockito.eq(new CpuCommand(0x40, 0x01, null)));
        Mockito.verify(manager, Mockito.times(1))
                .sendCmd(Mockito.eq(WiFiSsidGettingRequest.getWiFiSSIDGetCommand()));
    }
}
