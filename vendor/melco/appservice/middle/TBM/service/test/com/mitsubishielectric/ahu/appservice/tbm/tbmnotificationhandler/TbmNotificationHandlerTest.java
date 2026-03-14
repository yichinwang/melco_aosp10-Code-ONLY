/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IArchitectureProvider;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.LinkedHashSet;

@RunWith(MockitoJUnitRunner.class)
public class TbmNotificationHandlerTest {

    private TbmNotificationHandler mNotificationHandler;

    @Before
    public void setUp() {
        IArchitectureProvider architectureProvider = Mockito.mock(IArchitectureProvider.class);
        Mockito.when(architectureProvider.getArchitecture()).thenReturn(EArchitectureType.ATL_MI);
        mNotificationHandler = new TbmNotificationHandler(architectureProvider);
    }

    @Test
    public void testCallStateNotification() {
        CpuCommand command = new CpuCommand(0x40, 0x81, null);
        HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> cpuReceivers =
                mNotificationHandler.getCpuReceivers();
        ICallStateProcessorListener listener = mock(ICallStateProcessorListener.class);
        mNotificationHandler.subscribeCallState(listener);
        LinkedHashSet<ICpuNotificationReceiver> receiver = cpuReceivers.get(command);
        receiver.forEach(r -> r.onCpuCommand(command));
        Mockito.verify(listener, times(1)).onCallStateChanged(
                ECallType.TYPE_CALL_SNA, ECallStatus.STATE_CALL_SNA);
    }

    @Test
    public void testSosCallTypeNotification() {
        CpuCommand command = new CpuCommand(0x40, 0x81, null);
        HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> cpuReceivers =
                mNotificationHandler.getCpuReceivers();
        ISosCallStateProcessorListener listener = mock(ISosCallStateProcessorListener.class);
        mNotificationHandler.subscribeSosCallState(listener);
        LinkedHashSet<ICpuNotificationReceiver> receiver = cpuReceivers.get(command);
        receiver.forEach(r -> r.onCpuCommand(command));
        Mockito.verify(listener, times(1)).onSosCallStateChanged(
                SOSCallType.TYPE_SOSCALL_SNA, SOSCallStatus.STATE_SOSCALL_SNA);
    }
}
