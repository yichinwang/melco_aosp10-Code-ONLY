/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IInteractionStatusSubscriber;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class CpuComResubscribeManagerTest {

    private CpuCommSubscription mCpuCommSubscriptionMock = mock(CpuCommSubscription.class);
    private IInteractionStatusSubscriber mInteractionStatusSubscriberMock =
            mock(IInteractionStatusSubscriber.class);

    private final CpuComResubscribeManager mCpuComResubscribeManager;

    public CpuComResubscribeManagerTest() {
        mockStatic(MLog.class);
        mCpuComResubscribeManager =
                new CpuComResubscribeManager(
                        mCpuCommSubscriptionMock, mInteractionStatusSubscriberMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullCpuCommSubscription() {
        new CpuComResubscribeManager(null, mInteractionStatusSubscriberMock);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullIInteractionStatusSubscriber() {
        new CpuComResubscribeManager(mCpuCommSubscriptionMock, null);
    }

    @Test
    public void cpuComRestart() {
        mCpuComResubscribeManager.onFwServiceRestarted(CPU_COM_SERVICE, null);

        verify(mCpuCommSubscriptionMock, times(1)).registerListeners();
        verify(mCpuCommSubscriptionMock, times(1)).registerErrorListener();
        verify(mInteractionStatusSubscriberMock, times(1)).subscribeInteractionStatusNotification();
        verify(mCpuCommSubscriptionMock, times(1)).registerCommands();

        verifyNoMoreInteractions(mCpuCommSubscriptionMock);
    }

    @Test
    public void cpuComRestartSeveralTimes() {
        mCpuComResubscribeManager.onFwServiceRestarted(CPU_COM_SERVICE, null);
        mCpuComResubscribeManager.onFwServiceRestarted(CPU_COM_SERVICE, null);
        mCpuComResubscribeManager.onFwServiceRestarted(CPU_COM_SERVICE, null);

        verify(mCpuCommSubscriptionMock, times(3)).registerListeners();
        verify(mCpuCommSubscriptionMock, times(3)).registerErrorListener();
        verify(mInteractionStatusSubscriberMock, times(3)).subscribeInteractionStatusNotification();
        verify(mCpuCommSubscriptionMock, times(3)).registerCommands();

        verifyNoMoreInteractions(mCpuCommSubscriptionMock);
    }

    @Test
    public void callOnFwServiceRestartedNotForCpuCom() {
        mCpuComResubscribeManager.onFwServiceRestarted("SomeAnotherService", null);

        verifyZeroInteractions(mCpuCommSubscriptionMock, mInteractionStatusSubscriberMock);
    }

    @Test
    public void callOnFwServiceRestartedNotForCpuComSeveralTimes() {
        mCpuComResubscribeManager.onFwServiceRestarted("SomeAnotherService", null);
        mCpuComResubscribeManager.onFwServiceRestarted("SomeAnotherService", null);
        mCpuComResubscribeManager.onFwServiceRestarted("SomeAnotherService", null);

        verifyZeroInteractions(mCpuCommSubscriptionMock, mInteractionStatusSubscriberMock);
    }
}
