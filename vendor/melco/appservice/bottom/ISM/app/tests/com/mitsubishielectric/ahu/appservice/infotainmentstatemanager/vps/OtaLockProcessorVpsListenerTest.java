/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.storage.IOtaLockConfigProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IOtaLockConfigStateProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class OtaLockProcessorVpsListenerTest {
    @Mock private IOtaLockConfigStateProcessor mMockOtaLockStateProcessor;

    @Mock private IOtaLockConfigProvider mMockOtaLockConfigProvider;

    private OtaLockProcessorVpsListener mOtaLockProcessorVpsListener;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mOtaLockProcessorVpsListener =
                new OtaLockProcessorVpsListener(
                        mMockOtaLockStateProcessor, mMockOtaLockConfigProvider);
    }

    @Test(expected = NullPointerException.class)
    public void nullPointerConfigStateProcessor() {
        mOtaLockProcessorVpsListener =
                new OtaLockProcessorVpsListener(null, mMockOtaLockConfigProvider);
    }

    @Test(expected = NullPointerException.class)
    public void nullPointerConfigProvider() {
        mOtaLockProcessorVpsListener =
                new OtaLockProcessorVpsListener(mMockOtaLockStateProcessor, null);
    }

    @Test
    public void notifyOtaLockOn() {
        when(mMockOtaLockConfigProvider.loadOtaLockState()).thenReturn(EOtaLockState.ON);
        mOtaLockProcessorVpsListener.onAppStart();
        verify(mMockOtaLockStateProcessor, times(1))
                .onOtaLockConfigProviderNotification(EOtaLockState.ON);
    }

    @Test
    public void notNotifyOtaLockOff() {
        when(mMockOtaLockConfigProvider.loadOtaLockState()).thenReturn(EOtaLockState.OFF);
        mOtaLockProcessorVpsListener.onAppStart();
        verify(mMockOtaLockStateProcessor, times(0))
                .onOtaLockConfigProviderNotification(EOtaLockState.OFF);
    }

    @Test
    public void onAppRestart() {
        mOtaLockProcessorVpsListener.onAppRestart();
        verifyZeroInteractions(mMockOtaLockConfigProvider);
        verifyZeroInteractions(mMockOtaLockStateProcessor);
    }

    @Test
    public void onAppStop() {
        mOtaLockProcessorVpsListener.onAppStop();
        verifyZeroInteractions(mMockOtaLockConfigProvider);
        verifyZeroInteractions(mMockOtaLockStateProcessor);
    }

    @Test
    public void onAppResume() {
        mOtaLockProcessorVpsListener.onAppResume();
        verifyZeroInteractions(mMockOtaLockConfigProvider);
        verifyZeroInteractions(mMockOtaLockStateProcessor);
    }
}
