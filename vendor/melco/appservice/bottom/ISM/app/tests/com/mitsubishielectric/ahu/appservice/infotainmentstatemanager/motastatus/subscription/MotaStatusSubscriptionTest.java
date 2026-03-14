/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IMotaUpdateStatusListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class MotaStatusSubscriptionTest {
    @Mock private RemoteCallbackList<IMotaUpdateStatusListener> mRemoteCallbackListMock;

    private MotaStatusSubscription uut;

    private final List<IMotaUpdateStatusListener> mListenersMocks =
            Arrays.asList(
                    mock(IMotaUpdateStatusListener.class), mock(IMotaUpdateStatusListener.class));

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(mListenersMocks.size());
        // return mocked listener related on passed argument in getBroadcastItem()
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt()))
                .thenAnswer(
                        (Answer<IMotaUpdateStatusListener>)
                                invocation -> {
                                    Object[] args = invocation.getArguments();
                                    return mListenersMocks.get((int) args[0]);
                                });

        uut = new MotaStatusSubscription(mRemoteCallbackListMock);
    }

    @Test(expected = NullPointerException.class)
    public void MotaStatusProcessorTest_nullArg() {
        new MotaStatusSubscription(null);
    }

    @Test
    public void onMotaStatusNotification() throws RemoteException {
        int invocationIncrement = 1;
        for (EMotaUpdateStatus givenStatus : EMotaUpdateStatus.values()) {
            // when
            uut.onMotaStatusChanged(givenStatus);

            // then
            assertEquals(givenStatus, uut.getMotaLastStatus());

            // notifyAllListeners verify
            verify(mRemoteCallbackListMock, times(invocationIncrement)).beginBroadcast();
            verify(mRemoteCallbackListMock, times(invocationIncrement)).finishBroadcast();
            ++invocationIncrement;

            // notifyListener verify
            for (IMotaUpdateStatusListener listenerMock : mListenersMocks) {
                verify(listenerMock).onMotaStatusChanged(givenStatus);
            }
        }
    }

    @Test
    public void onMotaStatusNotification_RemoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mListenersMocks.get(0)).onMotaStatusChanged(any());

        onMotaStatusNotification();
    }

    @Test
    public void subscribeMotaStatus() throws RemoteException {
        // given
        final IMotaUpdateStatusListener givenListenerMock = mock(IMotaUpdateStatusListener.class);

        // when
        uut.subscribeMotaStatus(givenListenerMock);

        // then
        verify(mRemoteCallbackListMock).register(givenListenerMock);
        verify(givenListenerMock).onMotaStatusChanged(EMotaUpdateStatus.NOT_AVAILABLE);
    }

    @Test
    public void subscribeMotaNewStatus() {
        // given
        final IMotaUpdateStatusListener givenListenerMock = mock(IMotaUpdateStatusListener.class);

        // when
        uut.subscribeMotaStatusWoNotification(givenListenerMock);

        // then
        verify(mRemoteCallbackListMock).register(givenListenerMock);
    }

    @Test
    public void subscribeMotaStatus_nullArg() {
        // when
        uut.subscribeMotaStatus(null);

        // then
        verifyZeroInteractions(mRemoteCallbackListMock);
    }

    @Test
    public void subscribeMotaNewStatus_nullArg() {
        // when
        uut.subscribeMotaStatusWoNotification(null);

        // then
        verifyZeroInteractions(mRemoteCallbackListMock);
    }

    @Test
    public void unsubscribeMotaStatus() {
        // given
        final IMotaUpdateStatusListener givenListenerMock = mock(IMotaUpdateStatusListener.class);

        // when
        uut.unsubscribeMotaStatus(givenListenerMock);

        // then
        verify(mRemoteCallbackListMock).unregister(givenListenerMock);
    }

    @Test
    public void unsubscribeMotaStatus_nullArg() {
        // when
        uut.unsubscribeMotaStatus(null);

        // then
        verifyZeroInteractions(mRemoteCallbackListMock);
    }

    @Test
    public void getMotaLastStatus() {
        // assert default value
        assertEquals(EMotaUpdateStatus.NOT_AVAILABLE, uut.getMotaLastStatus());
    }
}
