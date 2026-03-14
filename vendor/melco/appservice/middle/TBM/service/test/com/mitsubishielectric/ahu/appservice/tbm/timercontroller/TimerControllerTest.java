/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import static org.mockito.Mockito.times;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@RunWith(MockitoJUnitRunner.class)
public class TimerControllerTest {

    @Mock
    private ICallStateProcessor mCallStateProcessor;
    private TimerController mTimerController;

    @Before
    public void setUp() {
        TimerProperties provisioningTrueTimer = new TimerProperties(50, TimeUnit.MILLISECONDS);
        TimerProperties callActionStartTimer = new TimerProperties(50, TimeUnit.MILLISECONDS);
        TimerProperties callActionCancelTimer = new TimerProperties(50, TimeUnit.MILLISECONDS);
        TimerProperties callActionDialingTimer = new TimerProperties(50, TimeUnit.MILLISECONDS);
        TimerProperties callActionTerminateTimer = new TimerProperties(50, TimeUnit.MILLISECONDS);
        TimerProperties callActionMakeTimer = new TimerProperties(50, TimeUnit.MILLISECONDS);

        mTimerController = new TimerController(
                new ScheduledThreadPoolExecutor(6),
                new SendSnaAction(mCallStateProcessor),
                provisioningTrueTimer, callActionStartTimer, callActionCancelTimer,
                callActionDialingTimer, callActionTerminateTimer, callActionMakeTimer);
    }

    @Test
    public void testNullTimersCase() {
        mTimerController = new TimerController(new ScheduledThreadPoolExecutor(6),
                new SendSnaAction(mCallStateProcessor), null, null, null, null, null, null);
        mTimerController.onProvisioningTrue();
        mTimerController.onCallActionDialing();
        mTimerController.onCallActionMake();
        mTimerController.onCallActionStart();
        mTimerController.onCallActionCancel();
        mTimerController.onCallActionTerminate();
        mTimerController.onCallStatusLoading();
        mTimerController.onCallStatusDialing();
        mTimerController.onCallStatusEnded();
        mTimerController.onCallStatusEstablished();
        mTimerController.onCallStatusIdle();
        Mockito.verifyZeroInteractions(mCallStateProcessor);
    }

    @Test
    public void testActionDialing() throws InterruptedException {
        mTimerController.onCallActionDialing();
        Thread.sleep(100);
        Mockito.verify(mCallStateProcessor, times(1))
                .onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_SNA);

        mTimerController.onCallActionDialing();
        mTimerController.onCallStatusEstablished();
        Mockito.verifyNoMoreInteractions(mCallStateProcessor);
    }

    @Test
    public void testActionMake() throws InterruptedException {
        mTimerController.onCallActionMake();
        Thread.sleep(100);
        Mockito.verify(mCallStateProcessor, times(1))
                .onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_SNA);

        mTimerController.onCallActionMake();
        mTimerController.onProvisioningTrue();
        mTimerController.onCallStatusLoading();
        Mockito.verifyNoMoreInteractions(mCallStateProcessor);
    }

    @Test
    public void testActionStart() throws InterruptedException {
        mTimerController.onCallActionStart();
        Thread.sleep(100);
        Mockito.verify(mCallStateProcessor, times(1))
                .onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_SNA);

        mTimerController.onCallActionStart();
        mTimerController.onCallStatusDialing();
        Mockito.verifyNoMoreInteractions(mCallStateProcessor);
    }

    @Test
    public void testActionCancel() throws InterruptedException {
        mTimerController.onCallActionCancel();
        Thread.sleep(100);
        Mockito.verify(mCallStateProcessor, times(1))
                .onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_SNA);

        mTimerController.onCallActionStart();
        mTimerController.onCallStatusEnded();
        Mockito.verifyNoMoreInteractions(mCallStateProcessor);
    }

    @Test
    public void testActionTerminate() throws InterruptedException {
        mTimerController.onCallActionTerminate();
        Thread.sleep(100);
        Mockito.verify(mCallStateProcessor, times(1))
                .onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_SNA);

        mTimerController.onCallActionTerminate();
        mTimerController.onCallStatusIdle();
        Mockito.verifyNoMoreInteractions(mCallStateProcessor);
    }
}
