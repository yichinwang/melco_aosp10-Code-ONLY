/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol.IAudioModeManagerController;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.OneTimeTimer;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;


@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"com.mitsubishielectric.ahu.efw.lib.common.MLog", })
@PrepareForTest({OneTimeTimer.class, CallStateCollector.class, ScheduledThreadPoolExecutor.class})
public class CallStateSubscriptionTest {

    private RemoteCallbackList<IFcaCallStateChange> mCbListMock = mock(RemoteCallbackList.class);

    private IFcaCallStateChange mListenerMock = mock(IFcaCallStateChange.class);

    private ScheduledThreadPoolExecutor mExecutorMock = mock(ScheduledThreadPoolExecutor.class);

    private CallStateCollector mCallStateCollectorMock = mock(CallStateCollector.class);

    private OneTimeTimer mTimerMock = mock(OneTimeTimer.class);
    private ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);

    private long mTimeout = 0L;

    private CallStateSubscription uut;


    public CallStateSubscriptionTest () throws Exception {

        PowerMockito.whenNew(CallStateCollector.class).withAnyArguments().thenReturn(mCallStateCollectorMock);

        when(mTimerMock.execute(any())).thenReturn(mTimerMock);
        when(mTimerMock.after(mTimeout, TimeUnit.MILLISECONDS)).thenReturn(mTimerMock);

        uut = new CallStateSubscription(mCbListMock, mTimerMock, mTimeout, TimeUnit.MILLISECONDS);

        verify(mTimerMock, times(1)).execute(runnableCaptor.capture());
    }

    @Test(expected = NullPointerException.class)
    public void callbackListNullTest() {
        new CallStateSubscription(null, mTimerMock, mTimeout, TimeUnit.MILLISECONDS);
    }

    @Test
    public void subscribeTest() {
        uut.subscribe(mListenerMock);
        verify(mCbListMock, times(1)).register(mListenerMock);
    }

    @Test
    public void subscribeNullTest() {
        uut.subscribe(null);
        verifyZeroInteractions(mCbListMock);
    }

    @Test
    public void unsusubscriptionbscribeTest() {
        uut.unsubscribe(mListenerMock);
        verify(mCbListMock, times(1)).unregister(mListenerMock);
    }

    @Test
    public void unsubscribeNullTest() {
        uut.unsubscribe(null);
        verifyZeroInteractions(mCbListMock);
    }

    @Test
    public void genericNotificationTest() throws RemoteException {
        final ECallType callType = ECallType.TYPE_CALL_NO_CALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_ATTEMPT_FAIL;

        when(mCbListMock.beginBroadcast()).thenReturn(1);
        when(mCbListMock.getBroadcastItem(0)).thenReturn(mListenerMock);

        uut.onCallStateChanged(callType, callStatus);

        verify(mCbListMock, times(1)).beginBroadcast();
        verify(mCbListMock, times(1)).finishBroadcast();
        verify(mListenerMock, times(1)).onCallStateChanged(callType, callStatus);
    }

    @Test
    public void listenerThrowsExceptionTest() throws RemoteException {
        final ECallType callType = ECallType.TYPE_CALL_NO_CALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_ATTEMPT_FAIL;

        when(mCbListMock.beginBroadcast()).thenReturn(1);
        when(mCbListMock.getBroadcastItem(0)).thenReturn(mListenerMock);

        doThrow(new RemoteException("test")).when(mListenerMock).onCallStateChanged(
                callType, callStatus);

        uut.onCallStateChanged(callType, callStatus);

        verify(mCbListMock, times(1)).beginBroadcast();
        verify(mCbListMock, times(1)).finishBroadcast();
        verify(mListenerMock, times(1)).onCallStateChanged(callType, callStatus);
    }

    @Test
    public void getCallStatus() {
        ECallStatus givenCallStatus = ECallStatus.STATE_CALL_CALL_ESTABLISHED;

        uut.onCallStateChanged(ECallType.TYPE_CALL_ACNCALL, givenCallStatus);

        Assert.assertEquals(givenCallStatus, uut.getCallStatus());
    }

    @Test
    public void getCallType() {
        ECallType givenCallType = ECallType.TYPE_CALL_ACNCALL;

        uut.onCallStateChanged(givenCallType, ECallStatus.STATE_CALL_CALL_ESTABLISHED);

        Assert.assertEquals(givenCallType, uut.getCallType());
    }

    @Test
    public void onCallStateChanged_withDelayedType() throws RemoteException {
        final ECallType callType1 = ECallType.TYPE_CALL_SNA;
        final ECallStatus callStatus1 = ECallStatus.STATE_CALL_ATTEMPT_FAIL;

        final ECallType callType2 = ECallType.TYPE_CALL_NO_CALL;
        final ECallStatus callStatus2 = ECallStatus.STATE_CALL_ATTEMPT_FAIL;

        when(mCallStateCollectorMock.getWaitList()).thenReturn(Arrays.asList(
                new CallStateData(callType1, callStatus1),
                new CallStateData(callType2, callStatus2)));

        when(mCallStateCollectorMock.finished()).thenReturn(false).thenReturn(true);
        when(mCbListMock.beginBroadcast()).thenReturn(1);
        when(mCbListMock.getBroadcastItem(0)).thenReturn(mListenerMock);


        uut.onCallStateChanged(callType1, callStatus1);
        uut.onCallStateChanged(callType2, callStatus2);

        verify(mListenerMock, times(1)).onCallStateChanged(callType2, callStatus2);
    }

    @Test
    public void onCallStateChanged_withDelayedStatus() throws RemoteException {
        final ECallType callType1 = ECallType.TYPE_CALL_NO_CALL;
        final ECallStatus callStatus1 = ECallStatus.STATE_CALL_SNA;

        final ECallType callType2 = ECallType.TYPE_CALL_NO_CALL;
        final ECallStatus callStatus2 = ECallStatus.STATE_CALL_ATTEMPT_FAIL;

        when(mCallStateCollectorMock.getWaitList()).thenReturn(Arrays.asList(
                new CallStateData(callType1, callStatus1),
                new CallStateData(callType2, callStatus2)));

        when(mCallStateCollectorMock.finished()).thenReturn(false).thenReturn(true);
        when(mCbListMock.beginBroadcast()).thenReturn(1);
        when(mCbListMock.getBroadcastItem(0)).thenReturn(mListenerMock);


        uut.onCallStateChanged(callType1, callStatus1);
        uut.onCallStateChanged(callType2, callStatus2);

        verify(mListenerMock, times(1)).onCallStateChanged(callType2, callStatus2);
    }

    @Test
    public void onCallStateChanged_withSeveralMsgsInWaitList() throws RemoteException {
        final ECallType callType1 = ECallType.TYPE_CALL_NO_CALL;
        final ECallStatus callStatus1 = ECallStatus.STATE_CALL_SNA;

        final ECallType callType2 = ECallType.TYPE_CALL_ASSIST_1;
        final ECallStatus callStatus2 = ECallStatus.STATE_CALL_ATTEMPT_FAIL;

        when(mCallStateCollectorMock.getWaitList()).thenReturn(Arrays.asList(
                new CallStateData(callType1, callStatus1),
                new CallStateData(callType2, callStatus2)));

        when(mCallStateCollectorMock.finished()).thenReturn(false).thenReturn(true);
        when(mCbListMock.beginBroadcast()).thenReturn(1);
        when(mCbListMock.getBroadcastItem(0)).thenReturn(mListenerMock);


        uut.onCallStateChanged(callType1, callStatus1);
        uut.onCallStateChanged(callType2, callStatus2);

        verify(mListenerMock, times(1)).onCallStateChanged(callType1, callStatus1);
        verify(mListenerMock, times(1)).onCallStateChanged(callType2, callStatus2);
    }

    @Test
    public void onCallStateChanged_withTimeout() throws RemoteException {
        final ECallType callType = ECallType.TYPE_CALL_NO_CALL;
        final ECallStatus callStatus = ECallStatus.STATE_CALL_SNA;

        when(mCallStateCollectorMock.getWaitList()).thenReturn(Collections.singletonList(
                new CallStateData(callType, callStatus)));

        when(mCallStateCollectorMock.finished()).thenReturn(false);
        when(mCbListMock.beginBroadcast()).thenReturn(1);
        when(mCbListMock.getBroadcastItem(0)).thenReturn(mListenerMock);

        IAudioModeManagerController ammNotificator = mock(IAudioModeManagerController.class);
        uut.subscribeAmmNotificator(null);
        uut.subscribeAmmNotificator(ammNotificator);

        uut.onCallStateChanged(callType, callStatus);
        verifyZeroInteractions(mListenerMock);

        runnableCaptor.getValue().run();

        verify(mListenerMock, times(1)).onCallStateChanged(callType, callStatus);
        verify(ammNotificator, times(1)).onCallStateChanged(callType, callStatus);
    }

    @Test
    public void onCallStateChanged_withEmptyWaitList() throws RemoteException {
        when(mCallStateCollectorMock.getWaitList()).thenReturn(Collections.emptyList());

        when(mCallStateCollectorMock.finished()).thenReturn(false);
        when(mCbListMock.beginBroadcast()).thenReturn(1);
        when(mCbListMock.getBroadcastItem(0)).thenReturn(mListenerMock);

        runnableCaptor.getValue().run();

        verifyZeroInteractions(mListenerMock);
    }
}
