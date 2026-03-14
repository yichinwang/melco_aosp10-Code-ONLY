/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.ERROR_CALLING_REMOTE_LISTENER;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({JudgmentSubscription.class, RemoteCallbackList.class})
public class JudgmentSubscriptionTest {
    private static final int NUMBER_OF_GIVEN_CALLBACKS = 10;

    @Mock ConcurrentHashMap<EJudgmentType, RemoteCallbackList<IJudgmentListener>> mSubscriptionMock;
    @Mock RemoteCallbackList mRemoteCallbackListMock;
    @Mock IJudgmentListener mIJudgmentListenerMock;

    JudgmentSubscription uut;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        PowerMockito.whenNew(ConcurrentHashMap.class)
                .withAnyArguments()
                .thenReturn(mSubscriptionMock);

        uut = new JudgmentSubscription();
    }

    @Test
    public void JudgmentSubscription() {}

    @Test
    @SuppressWarnings("unchecked")
    public void subscribe() {
        for (EJudgmentType givenEJudgmentType : EJudgmentType.values()) {
            when(mSubscriptionMock.get(givenEJudgmentType)).thenReturn(mRemoteCallbackListMock);

            uut.subscribe(givenEJudgmentType, mIJudgmentListenerMock);

            verify(mSubscriptionMock, times(1)).get(givenEJudgmentType);
        }
        verify(mRemoteCallbackListMock, times(EJudgmentType.values().length))
                .register(mIJudgmentListenerMock);
        verifyNoMoreInteractions(mIJudgmentListenerMock, mRemoteCallbackListMock);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void subscribe_nullRemoteCallbackList() throws Exception {
        PowerMockito.whenNew(RemoteCallbackList.class)
                .withNoArguments()
                .thenReturn(mRemoteCallbackListMock);

        for (EJudgmentType givenEJudgmentType : EJudgmentType.values()) {
            when(mSubscriptionMock.get(givenEJudgmentType)).thenReturn(null);

            uut.subscribe(givenEJudgmentType, mIJudgmentListenerMock);

            verify(mSubscriptionMock, times(1)).put(givenEJudgmentType, mRemoteCallbackListMock);
        }
        verify(mRemoteCallbackListMock, times(EJudgmentType.values().length))
                .register(mIJudgmentListenerMock);
        verifyNoMoreInteractions(mIJudgmentListenerMock, mRemoteCallbackListMock);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void unsubscribe() {
        for (EJudgmentType givenEJudgmentType : EJudgmentType.values()) {
            when(mSubscriptionMock.get(givenEJudgmentType)).thenReturn(mRemoteCallbackListMock);

            uut.unsubscribe(givenEJudgmentType, mIJudgmentListenerMock);
        }
        verify(mRemoteCallbackListMock, times(EJudgmentType.values().length))
                .unregister(mIJudgmentListenerMock);
        verifyNoMoreInteractions(mIJudgmentListenerMock, mRemoteCallbackListMock);
    }

    @Test
    public void unsubscribe_nullRemoteCallbackList() {
        for (EJudgmentType givenEJudgmentType : EJudgmentType.values()) {
            when(mSubscriptionMock.get(givenEJudgmentType)).thenReturn(null);

            uut.unsubscribe(givenEJudgmentType, mIJudgmentListenerMock);
        }
        verifyZeroInteractions(mIJudgmentListenerMock, mRemoteCallbackListMock);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void onStateChanged_nullRemoteCallbackList() {
        for (EJudgmentType givenEJudgmentType : EJudgmentType.values()) {

            when(mSubscriptionMock.get(givenEJudgmentType)).thenReturn(null);

            for (ERestrictionState givenERestrictionState : ERestrictionState.values()) {

                uut.onStateChanged(givenEJudgmentType, givenERestrictionState);

                verify(mSubscriptionMock, atMost(ERestrictionState.values().length))
                        .get(givenEJudgmentType);
            }
        }
        verifyNoMoreInteractions(mSubscriptionMock);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void onStateChanged() throws RemoteException {
        final int givenEnumInvocation =
                EJudgmentType.values().length * ERestrictionState.values().length;
        IJudgmentListener givenIJudgListenerMock = mock(IJudgmentListener.class);

        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(NUMBER_OF_GIVEN_CALLBACKS);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).thenReturn(givenIJudgListenerMock);

        for (EJudgmentType givenEJudgmentType : EJudgmentType.values()) {

            when(mSubscriptionMock.get(givenEJudgmentType)).thenReturn(mRemoteCallbackListMock);

            for (ERestrictionState givenERestrictionState : ERestrictionState.values()) {

                uut.onStateChanged(givenEJudgmentType, givenERestrictionState);

                verify(mSubscriptionMock, atMost(ERestrictionState.values().length))
                        .get(givenEJudgmentType);
                verify(
                                givenIJudgListenerMock,
                                atMost(givenEnumInvocation * NUMBER_OF_GIVEN_CALLBACKS))
                        .onStateChanged(givenEJudgmentType, givenERestrictionState);
            }
        }
        verify(mRemoteCallbackListMock, times(givenEnumInvocation)).beginBroadcast();
        verify(mRemoteCallbackListMock, times(givenEnumInvocation * NUMBER_OF_GIVEN_CALLBACKS))
                .getBroadcastItem(anyInt());
        verify(mRemoteCallbackListMock, times(givenEnumInvocation)).finishBroadcast();
        verifyNoMoreInteractions(mSubscriptionMock, mRemoteCallbackListMock);
    }

    @Test
    public void notifyListenerExceptionTest() throws RemoteException {
        final EJudgmentType judgmentType = EJudgmentType.Type1;
        final ERestrictionState restrictionState = ERestrictionState.NOT_RESTRICTED;

        final RemoteCallbackList<IJudgmentListener> mockCallbackList =
                mock(RemoteCallbackList.class);
        final Map<EJudgmentType, RemoteCallbackList<IJudgmentListener>> subscription =
                new HashMap<>();
        subscription.put(judgmentType, mockCallbackList);
        when(mockCallbackList.beginBroadcast()).thenReturn(1);

        final IJudgmentListener mockListener = mock(IJudgmentListener.class);
        final RemoteException re = new RemoteException("message");
        doThrow(re).when(mockListener).onStateChanged(judgmentType, restrictionState);
        when(mockCallbackList.getBroadcastItem(0)).thenReturn(mockListener);

        Whitebox.setInternalState(uut, "mSubscription", subscription);

        PowerMockito.mockStatic(MLog.class);
        uut.onStateChanged(judgmentType, restrictionState);
        PowerMockito.verifyStatic(MLog.class);
        MLog.w(DDC_SRV_FUNCTION_ID, ERROR_CALLING_REMOTE_LISTENER, re.getMessage());
    }

    @Test
    public void subscribe_unsubscribe_synchronization_test() throws RemoteException {
        IJudgmentListener givenIJudgListenerMock = mock(IJudgmentListener.class);
        Thread state_change_thread =
                new Thread(
                        () -> {
                            uut.onStateChanged(EJudgmentType.Type1, ERestrictionState.RESTRICTED);
                        });
        Answer<RemoteCallbackList<IJudgmentListener>> outside_call =
                (Answer<RemoteCallbackList<IJudgmentListener>>)
                        invocation -> {
                            state_change_thread.start();
                            TimeUnit.MILLISECONDS.sleep(10);
                            return mRemoteCallbackListMock;
                        };
        when(mSubscriptionMock.get(any(EJudgmentType.class)))
                .thenAnswer(outside_call)
                .thenReturn(mRemoteCallbackListMock);

        uut.unsubscribe(EJudgmentType.Type1, givenIJudgListenerMock);

        try {
            state_change_thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        InOrder orderVerifier = Mockito.inOrder(mRemoteCallbackListMock);
        orderVerifier.verify(mRemoteCallbackListMock).unregister(givenIJudgListenerMock);
        orderVerifier.verify(mRemoteCallbackListMock).beginBroadcast();
    }
}
