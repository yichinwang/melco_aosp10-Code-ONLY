/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ShutDownTimerRequestStatusProcessorTest {
    @Mock private IShutDownTimerRequestStatusProcessorListener mMockListener1;

    @Mock private IShutDownTimerRequestStatusProcessorListener mMockListener2;

    private List<IShutDownTimerRequestStatusProcessorListener> mListeners;

    private ShutDownTimerRequestStatusProcessor mShutDownTimerRequestStatusProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mShutDownTimerRequestStatusProcessor = new ShutDownTimerRequestStatusProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mShutDownTimerRequestStatusProcessor = new ShutDownTimerRequestStatusProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mShutDownTimerRequestStatusProcessor = new ShutDownTimerRequestStatusProcessor(null);
    }

    @Test
    public void onESecondAppPopupStatusNotificationError() {
        EShutDownTimerRequest state = EShutDownTimerRequest.WAIT_REQUIRED;
        doThrow(new RuntimeException("Error!"))
                .when(mMockListener1)
                .onShutDownTimerRequestStatusChanged(state);
        mShutDownTimerRequestStatusProcessor.onShutDownTimerRequestStatusNotification(state);
        verify(mMockListener1, times(1)).onShutDownTimerRequestStatusChanged(state);
        verify(mMockListener2, times(1)).onShutDownTimerRequestStatusChanged(state);
    }

    @Test
    public void onESecondAppPopupStatusNotification() {
        EShutDownTimerRequest state = EShutDownTimerRequest.WAIT_REQUIRED;
        mShutDownTimerRequestStatusProcessor.onShutDownTimerRequestStatusNotification(state);
        verify(mMockListener1, times(1)).onShutDownTimerRequestStatusChanged(state);
        verify(mMockListener2, times(1)).onShutDownTimerRequestStatusChanged(state);
    }

    @Test
    public void onESecondAppPopupStatusInactiveNotification() {
        EShutDownTimerRequest state = EShutDownTimerRequest.NO_WAIT;
        mShutDownTimerRequestStatusProcessor.onShutDownTimerRequestStatusNotification(state);
        verify(mMockListener1, times(0)).onShutDownTimerRequestStatusChanged(state);
        verify(mMockListener2, times(0)).onShutDownTimerRequestStatusChanged(state);
    }

    @Test
    public void onAppStop() {
        final EShutDownTimerRequest stateWaitRequired = EShutDownTimerRequest.WAIT_REQUIRED;
        final EShutDownTimerRequest stateNoWait = EShutDownTimerRequest.NO_WAIT;

        mShutDownTimerRequestStatusProcessor.onShutDownTimerRequestStatusNotification(
                stateWaitRequired);
        mShutDownTimerRequestStatusProcessor.onAppStop();

        verify(mMockListener1).onShutDownTimerRequestStatusChanged(stateWaitRequired);
        verify(mMockListener2).onShutDownTimerRequestStatusChanged(stateWaitRequired);
        verify(mMockListener1).onShutDownTimerRequestStatusChanged(stateNoWait);
        verify(mMockListener2).onShutDownTimerRequestStatusChanged(stateNoWait);
    }

    @Test
    public void onAppStart() {
        mShutDownTimerRequestStatusProcessor.onAppStart();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppRestart() {
        mShutDownTimerRequestStatusProcessor.onAppRestart();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }

    @Test
    public void onAppResume() {
        mShutDownTimerRequestStatusProcessor.onAppResume();

        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }
}
