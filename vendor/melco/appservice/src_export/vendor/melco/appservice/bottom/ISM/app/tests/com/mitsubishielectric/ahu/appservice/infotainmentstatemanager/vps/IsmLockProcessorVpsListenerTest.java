/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateServiceImpl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommSubscription;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class IsmLockProcessorVpsListenerTest {
    @Mock private CpuCommSubscription mCpuCommSubscriptionMock;

    @Mock private InfotainmentStateServiceImpl mIsmImplMock;
    private IsmLockProcessorVpsListener mIsmLockProcessorVpsListener;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mIsmLockProcessorVpsListener = new IsmLockProcessorVpsListener(mCpuCommSubscriptionMock);
        mIsmLockProcessorVpsListener.setIsmImpl(mIsmImplMock);
    }

    @Test(expected = NullPointerException.class)
    public void cpuCommSubscriptionIsNull() {
        mIsmLockProcessorVpsListener = new IsmLockProcessorVpsListener(null);
    }

    @Test(expected = NullPointerException.class)
    public void setmIsmImpl() {
        mIsmLockProcessorVpsListener = new IsmLockProcessorVpsListener(mCpuCommSubscriptionMock);
        mIsmLockProcessorVpsListener.onAppStop();
    }

    @Test
    public void onAppStart() {
        mIsmLockProcessorVpsListener.onAppStart();
        verifyZeroInteractions(mIsmImplMock);
        verifyZeroInteractions(mCpuCommSubscriptionMock);
    }

    @Test
    public void onAppRestart() {
        mIsmLockProcessorVpsListener.onAppRestart();
        verify(mIsmImplMock, times(1)).lockApiCalls(false);
        verify(mCpuCommSubscriptionMock, times(1)).registerListeners();
    }

    @Test
    public void onAppStop() {
        mIsmLockProcessorVpsListener.onAppStop();
        verify(mIsmImplMock, times(1)).lockApiCalls(true);
        verify(mCpuCommSubscriptionMock, times(1)).unregisterCpuCommandCallbacks();
    }

    @Test
    public void onAppResumeBeforeOnLkFinish() {
        mIsmLockProcessorVpsListener.onAppResume();
        verify(mIsmImplMock, times(1)).lockApiCalls(false);
        verify(mCpuCommSubscriptionMock, times(1)).registerListeners();
        verify(mCpuCommSubscriptionMock, times(1)).registerCommands();
        verify(mCpuCommSubscriptionMock, never()).sendInteractionRequest();
    }

    @Test
    public void onAppResumeAfterOnBootDaemonFinish() {
        mIsmLockProcessorVpsListener.bootDaemonFinished(EScreenProgress.BLACK_SCREEN);
        mIsmLockProcessorVpsListener.onAppResume();
        verify(mIsmImplMock, times(1)).lockApiCalls(false);
        verify(mCpuCommSubscriptionMock, times(1)).registerListeners();
        verify(mCpuCommSubscriptionMock, times(1)).registerCommands();
        verify(mCpuCommSubscriptionMock, times(1)).sendInteractionRequest();
    }
}
