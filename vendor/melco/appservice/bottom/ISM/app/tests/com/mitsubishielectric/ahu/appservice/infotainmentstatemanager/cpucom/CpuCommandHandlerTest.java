/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.Binder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({Binder.class})
public class CpuCommandHandlerTest {
    private static final int sGivenCmdA = 0xAABB;
    private static final int sGivenCmdB = 0xCCDD;
    private static final CpuCommand sGivenCpuCommandA = createCpuCommand(sGivenCmdA);
    private static final CpuCommand sGivenCpuCommandB = createCpuCommand(sGivenCmdB);
    private static final List<CpuCommand> sGivenCpuCommandList =
            Arrays.asList(sGivenCpuCommandA, sGivenCpuCommandB);
    private CpuCommandHandler uut;

    private static CpuCommand createCpuCommand(int notificationOrRequestCmd) {
        return new CpuCommand(notificationOrRequestCmd >> 8, notificationOrRequestCmd & 0xFF, null);
    }

    @Mock private ICpuNotificationReceiver mGivenReceiverA1;
    @Mock private ICpuNotificationReceiver mGivenReceiverA2;
    @Mock private ICpuNotificationReceiver mGivenReceiverB1;
    @Mock private ICpuNotificationReceiver mGivenReceiverB2;

    @Before
    public void setUp() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));
        mockStatic(MLog.class);

        uut = new CpuCommandHandler();

        uut.registerReceiver(sGivenCmdA, sGivenCmdA, mGivenReceiverA1);
        uut.registerReceiver(sGivenCmdA, sGivenCmdA, mGivenReceiverA2);
        uut.registerReceiver(sGivenCmdB, sGivenCmdB, mGivenReceiverB1);
        uut.registerReceiver(sGivenCmdB, sGivenCmdB, mGivenReceiverB2);
    }

    @Test
    public void subscriptions() {
        assertEquals(sGivenCpuCommandList, uut.getSubscriptionList());
    }

    @Test
    public void requests() {
        assertEquals(sGivenCpuCommandList, uut.getRequestList());
    }

    @Test
    public void requests_zeroRequestCmd() {
        uut.registerReceiver(1, 0, null);

        assertEquals(sGivenCpuCommandList, uut.getRequestList());
    }

    @Test
    public void receiveCmd() throws RemoteException, InvalidObjectException {
        uut.onReceiveCmd(sGivenCpuCommandA);
        uut.onReceiveCmd(sGivenCpuCommandB);

        InOrder inOrder =
                Mockito.inOrder(
                        mGivenReceiverA1, mGivenReceiverA2, mGivenReceiverB1, mGivenReceiverB2);

        inOrder.verify(mGivenReceiverA1, times(1)).notify(sGivenCpuCommandA);
        inOrder.verify(mGivenReceiverA2, times(1)).notify(sGivenCpuCommandA);
        inOrder.verify(mGivenReceiverB1, times(1)).notify(sGivenCpuCommandB);
        inOrder.verify(mGivenReceiverB2, times(1)).notify(sGivenCpuCommandB);
    }

    @Test
    public void receiveCmd_withException() throws RemoteException, InvalidObjectException {
        // when some receiver throw exception, it shouldn't affect notifying another's
        doThrow(InvalidObjectException.class).when(mGivenReceiverA2).notify(any());
        doThrow(InvalidObjectException.class).when(mGivenReceiverB1).notify(any());

        uut.onReceiveCmd(sGivenCpuCommandA);
        uut.onReceiveCmd(sGivenCpuCommandB);

        InOrder inOrder =
                Mockito.inOrder(
                        mGivenReceiverA1, mGivenReceiverA2, mGivenReceiverB1, mGivenReceiverB2);

        inOrder.verify(mGivenReceiverA1, times(1)).notify(sGivenCpuCommandA);
        inOrder.verify(mGivenReceiverA2, times(1)).notify(sGivenCpuCommandA);
        inOrder.verify(mGivenReceiverB1, times(1)).notify(sGivenCpuCommandB);
        inOrder.verify(mGivenReceiverB2, times(1)).notify(sGivenCpuCommandB);
    }

    @Test
    public void receiveCmd_addNewReceiver() throws RemoteException, InvalidObjectException {
        uut.onReceiveCmd(sGivenCpuCommandA);
        uut.onReceiveCmd(sGivenCpuCommandB);

        // New receiver
        final ICpuNotificationReceiver givenReceiver_A3 = mock(ICpuNotificationReceiver.class);

        // Add receiver
        uut.registerReceiver(sGivenCmdA, sGivenCmdA, givenReceiver_A3);

        // Again receive related command
        uut.onReceiveCmd(sGivenCpuCommandA);

        verify(mGivenReceiverA1, times(2)).notify(sGivenCpuCommandA);
        verify(mGivenReceiverA2, times(2)).notify(sGivenCpuCommandA);
        verify(mGivenReceiverB1, times(1)).notify(sGivenCpuCommandB);
        verify(mGivenReceiverB2, times(1)).notify(sGivenCpuCommandB);
        verify(givenReceiver_A3, times(1)).notify(sGivenCpuCommandA);
    }

    @Test
    public void SubscriptionKey_equalsSameObj() throws Exception {
        Constructor<CpuCommandHandler.SubscriptionKey> subscriptionKeyConstructor =
                Whitebox.getConstructor(
                        CpuCommandHandler.SubscriptionKey.class, int.class, int.class);

        CpuCommandHandler.SubscriptionKey subKey1 = subscriptionKeyConstructor.newInstance(0, 0);
        CpuCommandHandler.SubscriptionKey subKey2 = subscriptionKeyConstructor.newInstance(0, 0);
        CpuCommandHandler.SubscriptionKey subKeyNull = null;
        Object obj = new Object();
        Object objNull = null;

        assertEquals(subKey1, subKey1);
        assertEquals(subKey1, subKey2);
        assertNotEquals(subKey1, subKeyNull);
        assertNotEquals(subKey1, obj);
        assertNotEquals(subKey1, objNull);
    }
}
