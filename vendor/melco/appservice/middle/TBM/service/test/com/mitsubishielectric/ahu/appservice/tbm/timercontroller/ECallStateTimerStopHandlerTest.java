/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"com.mitsubishielectric.ahu.efw.lib.common.MLog", })
@PrepareForTest({TimerController.class})
public class ECallStateTimerStopHandlerTest {
    @Mock
    private TimerController mTimerControllerMock;
    private ECallStateTimerStopHandler mTimerStartHandler;

    @Before
    public void setUp() {
        mTimerStartHandler = new ECallStateTimerStopHandler(mTimerControllerMock);
    }

    @Test(expected = NullPointerException.class)
    public void timerControllerIsNull() {
        mTimerStartHandler = new ECallStateTimerStopHandler(null);
    }

    @Test
    public void onCallStatusLoading() {
        mTimerStartHandler.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_LOADING);
        verify(mTimerControllerMock, times(1)).onCallStatusLoading();
    }

    @Test
    public void onCallStatusDialing() {
        mTimerStartHandler.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        verify(mTimerControllerMock, times(1)).onCallStatusDialing();
    }

    @Test
    public void onCallStatusCallEnded() {
        mTimerStartHandler.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ENDED);
        verify(mTimerControllerMock, times(1)).onCallStatusEnded();
    }

    @Test
    public void onCallStatusEstablished() {
        mTimerStartHandler.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_ESTABLISHED);
        verify(mTimerControllerMock, times(1)).onCallStatusEstablished();
    }

    @Test
    public void onCallStatusIdle() {
        mTimerStartHandler.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_IDLE);
        verify(mTimerControllerMock, times(1)).onCallStatusIdle();
    }

    @Test
    public void onCallStatusWrong() {
        mTimerStartHandler.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_CALL_FAIL);
        verifyZeroInteractions(mTimerControllerMock);
    }

    @Test
    public void onCallTypeWrong() {
        for (ECallType callType : ECallType.values()) {
            if (callType != ECallType.TYPE_CALL_ECALL) {
                mTimerStartHandler.onCallStateChanged(callType, ECallStatus.STATE_CALL_LOADING);
            }
        }
        verifyZeroInteractions(mTimerControllerMock);
    }
}