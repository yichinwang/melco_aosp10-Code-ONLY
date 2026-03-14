package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.subscription;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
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
public class AvailabilityStateSubscriptionTest {
    @Mock private RemoteCallbackList<IAvailabilityChangeListener> mRemoteCallbackListMock;

    private AvailabilityStateSubscription uut;

    private final ArrayList<IAvailabilityChangeListener> mAvailabilityChangeListenerMockList =
            new ArrayList<>(
                    Arrays.asList(
                            mock(IAvailabilityChangeListener.class),
                            mock(IAvailabilityChangeListener.class)));

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        uut = new AvailabilityStateSubscription(mRemoteCallbackListMock);

        setUpRemoteCallbackListMock();
    }

    void setUpRemoteCallbackListMock() {
        doAnswer(
                        (Answer<IAvailabilityChangeListener>)
                                invocation -> {
                                    int index = (int) invocation.getArgument(0);
                                    return mAvailabilityChangeListenerMockList.get(index);
                                })
                .when(mRemoteCallbackListMock)
                .getBroadcastItem(anyInt());

        when(mRemoteCallbackListMock.beginBroadcast())
                .thenReturn(mAvailabilityChangeListenerMockList.size());
    }

    @Test
    public void onStateChanged() throws RemoteException {
        registerListeners();

        // when
        for (EAvailabilityType givenType : EAvailabilityType.values()) {
            final boolean givenState = true;
            uut.onStateChanged(givenType, givenState);

            // then
            for (IAvailabilityChangeListener listenerMock : mAvailabilityChangeListenerMockList) {
                verify(listenerMock).onAvailabilityChange(givenType, givenState);
            }
            verify(mRemoteCallbackListMock).beginBroadcast();
            verify(mRemoteCallbackListMock).finishBroadcast();
            clearInvocations(mRemoteCallbackListMock);
        }
    }

    @Test
    public void onStateChanged_RemoteException() throws RemoteException {
        for (IAvailabilityChangeListener listenerMock : mAvailabilityChangeListenerMockList) {
            doThrow(RemoteException.class)
                    .when(listenerMock)
                    .onAvailabilityChange(any(), anyBoolean());
            uut.subscribeAvailability(listenerMock);
        }

        // when
        for (EAvailabilityType givenType : EAvailabilityType.values()) {
            final boolean givenState = true;
            uut.onStateChanged(givenType, givenState);

            // then
            verify(mRemoteCallbackListMock).beginBroadcast();
            verify(mRemoteCallbackListMock).finishBroadcast();
            clearInvocations(mRemoteCallbackListMock);
        }
    }

    @Test
    public void onStateChanged_genericException() throws RemoteException {
        for (IAvailabilityChangeListener listenerMock : mAvailabilityChangeListenerMockList) {
            willAnswer(
                            invocation -> {
                                throw new Exception("Message");
                            })
                    .given(listenerMock)
                    .onAvailabilityChange(any(), anyBoolean());

            uut.subscribeAvailability(listenerMock);
        }

        // when
        for (EAvailabilityType givenType : EAvailabilityType.values()) {
            final boolean givenState = true;
            try {
                uut.onStateChanged(givenType, givenState);
            } catch (Exception e) {
            }

            // then
            verify(mRemoteCallbackListMock).beginBroadcast();
            verify(mRemoteCallbackListMock).finishBroadcast();
            clearInvocations(mRemoteCallbackListMock);
        }
    }

    void registerListeners() {
        for (IAvailabilityChangeListener listenerMock : mAvailabilityChangeListenerMockList) {
            uut.subscribeAvailability(listenerMock);
        }
    }

    @Test
    public void subscribeAvailability() throws RemoteException {
        reset(mRemoteCallbackListMock);

        final boolean givenState = false;
        uut.onStateChanged(EAvailabilityType.BtWifiOnOff, givenState);
        uut.onStateChanged(EAvailabilityType.ScreenOnOff, givenState);
        uut.onStateChanged(EAvailabilityType.UserOnOff, givenState);

        // when
        for (IAvailabilityChangeListener listenerMock : mAvailabilityChangeListenerMockList) {
            uut.subscribeAvailability(listenerMock);

            // then
            verify(listenerMock).onAvailabilityChange(EAvailabilityType.BtWifiOnOff, givenState);
            verify(listenerMock).onAvailabilityChange(EAvailabilityType.ScreenOnOff, givenState);
            verify(listenerMock).onAvailabilityChange(EAvailabilityType.UserOnOff, givenState);
        }
    }

    @Test
    public void subscribeAvailabilityNew() throws RemoteException {
        reset(mRemoteCallbackListMock);

        final boolean givenState = false;
        uut.onStateChanged(EAvailabilityType.BtWifiOnOff, givenState);
        uut.onStateChanged(EAvailabilityType.ScreenOnOff, givenState);
        uut.onStateChanged(EAvailabilityType.UserOnOff, givenState);

        // when
        for (IAvailabilityChangeListener listenerMock : mAvailabilityChangeListenerMockList) {
            uut.subscribeAvailabilityWoNotification(listenerMock);

            // then
            verify(listenerMock, never())
                    .onAvailabilityChange(EAvailabilityType.BtWifiOnOff, givenState);
            verify(listenerMock, never())
                    .onAvailabilityChange(EAvailabilityType.ScreenOnOff, givenState);
            verify(listenerMock, never())
                    .onAvailabilityChange(EAvailabilityType.UserOnOff, givenState);
        }
    }

    @Test
    public void subscribeAvailability_nullListener() {
        // when
        uut.subscribeAvailability(null);

        // then
        verifyNoMoreInteractions(mRemoteCallbackListMock);
    }

    @Test
    public void subscribeAvailabilityNew_nullListener() {
        // when
        uut.subscribeAvailabilityWoNotification(null);

        // then
        verifyNoMoreInteractions(mRemoteCallbackListMock);
    }

    @Test
    public void unsubscribeAvailability() {
        registerListeners();

        // when
        for (IAvailabilityChangeListener listenerMock : mAvailabilityChangeListenerMockList) {
            uut.unsubscribeAvailability(listenerMock);

            // then
            verify(mRemoteCallbackListMock).unregister(listenerMock);
        }
    }

    @Test
    public void unsubscribeAvailability_nullListener() {
        registerListeners();
        clearInvocations(mRemoteCallbackListMock);

        // when
        uut.unsubscribeAvailability(null);

        // then
        verifyZeroInteractions(mRemoteCallbackListMock);
    }

    @Test
    public void getAvailability_nullLastAvailability() {
        for (EAvailabilityType givenType : EAvailabilityType.values()) {
            // when
            EAvailabilityState actual = uut.getAvailability(givenType);

            // then
            assertEquals(actual, EAvailabilityState.UNKNOWN);
        }
    }

    @Test
    public void getAvailability_falseLastAvailability() {
        final boolean givenState = false;
        uut.onStateChanged(EAvailabilityType.BtWifiOnOff, givenState);
        uut.onStateChanged(EAvailabilityType.ScreenOnOff, givenState);
        uut.onStateChanged(EAvailabilityType.UserOnOff, givenState);

        List<EAvailabilityType> givenTypesList =
                Arrays.asList(
                        EAvailabilityType.BtWifiOnOff,
                        EAvailabilityType.ScreenOnOff,
                        EAvailabilityType.UserOnOff);
        for (EAvailabilityType givenType : givenTypesList) {
            // when
            EAvailabilityState actual = uut.getAvailability(givenType);

            // then
            assertEquals(actual, EAvailabilityState.UNAVAILABLE);
        }
    }

    @Test
    public void getAvailability_trueLastAvailability() {
        final boolean givenState = true;
        uut.onStateChanged(EAvailabilityType.BtWifiOnOff, givenState);
        uut.onStateChanged(EAvailabilityType.ScreenOnOff, givenState);
        uut.onStateChanged(EAvailabilityType.UserOnOff, givenState);

        List<EAvailabilityType> givenTypesList =
                Arrays.asList(
                        EAvailabilityType.BtWifiOnOff,
                        EAvailabilityType.ScreenOnOff,
                        EAvailabilityType.UserOnOff);
        for (EAvailabilityType givenType : givenTypesList) {
            // when
            EAvailabilityState actual = uut.getAvailability(givenType);

            // then
            assertEquals(actual, EAvailabilityState.AVAILABLE);
        }
    }
}
