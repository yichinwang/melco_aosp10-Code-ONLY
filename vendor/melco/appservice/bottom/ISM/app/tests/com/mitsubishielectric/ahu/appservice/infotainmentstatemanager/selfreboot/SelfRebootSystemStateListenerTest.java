/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SelfRebootSystemStateListenerTest {
    @Mock private ISelfRebootProcessor mSelfRebootProcessorMock;

    @InjectMocks private SelfRebootSystemStateListener mSelfRebootSystemStateListener;

    @Test
    public void onStateChangedSuccess() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.STANDBY);
        verify(mSelfRebootProcessorMock).saveUptime();
    }

    @Test
    public void onStateChangedFailed() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.SLEEP);
        verify(mSelfRebootProcessorMock, times(0)).saveUptime();
    }

    @Test
    public void onStateChangedStateIsBENCH() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.BENCH);
        verify(mSelfRebootProcessorMock, times(0)).saveUptime();
    }

    @Test
    public void onStateChangedStateIsFULL() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.FULL);
        verify(mSelfRebootProcessorMock, times(0)).saveUptime();
    }

    @Test
    public void onStateChangedStateIsIDLE() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.IDLE);
        verify(mSelfRebootProcessorMock, times(0)).saveUptime();
    }

    @Test
    public void onStateChangedStateIsLOGISTIC_IDLE() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.LOGISTIC_IDLE);
        verify(mSelfRebootProcessorMock, times(0)).saveUptime();
    }

    @Test
    public void onStateChangedStateIsLOGISTIC_SLEEP() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.LOGISTIC_SLEEP);
        verify(mSelfRebootProcessorMock, times(0)).saveUptime();
    }

    @Test
    public void onStateChangedStateIsLOGISTIC_STANDBY() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.LOGISTIC_STANDBY);
        verify(mSelfRebootProcessorMock, times(0)).saveUptime();
    }

    @Test
    public void onStateChangedStateIsPARTIAL() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.PARTIAL);
        verify(mSelfRebootProcessorMock, times(0)).saveUptime();
    }

    @Test
    public void onStateChangedStateIsTIMED() {
        mSelfRebootSystemStateListener.onStateChanged(ESystemState.TIMED);
        verify(mSelfRebootProcessorMock, times(0)).saveUptime();
    }
}
