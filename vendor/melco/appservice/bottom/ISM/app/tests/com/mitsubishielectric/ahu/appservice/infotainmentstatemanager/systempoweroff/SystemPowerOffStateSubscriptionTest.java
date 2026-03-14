package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemPowerOffStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.processor.ISystemStateTransitionBlockProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription.ISystemPowerOffStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription.SystemPowerOffStateSubscription;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class SystemPowerOffStateSubscriptionTest {

    @Mock RemoteCallbackList<ISystemPowerOffStateListener> mockCallbackList;

    @Mock ISystemPowerOffStateListener mockListenerA;

    ISystemPowerOffStateSubscription mSystemPowerOffStateSubscription;

    @Before
    public void setup() {
        mockStatic(MLog.class);
        mSystemPowerOffStateSubscription = new SystemPowerOffStateSubscription(mockCallbackList);
    }

    @Test(expected = NullPointerException.class)
    public void remoteCallbackListNull() {
        // Act
        mSystemPowerOffStateSubscription = new SystemPowerOffStateSubscription(null);
    }

    @Test
    public void subscribeListener() throws RemoteException {
        // Act
        mSystemPowerOffStateSubscription.subscribeSystemPowerOffState(mockListenerA);

        // Assert
        verify(mockCallbackList, times(1)).register(mockListenerA);
    }

    @Test
    public void subscribeNewStateListener() throws RemoteException {
        // Act
        mSystemPowerOffStateSubscription.subscribeSystemPowerOffStateWoNotification(mockListenerA);

        // Assert
        verify(mockCallbackList, times(1)).register(mockListenerA);
    }

    @Test
    public void subscribeNullListener() {
        // Act
        mSystemPowerOffStateSubscription.subscribeSystemPowerOffState(null);
        mSystemPowerOffStateSubscription.subscribeSystemPowerOffStateWoNotification(null);

        // Assert
        verify(mockCallbackList, times(0)).register(any());
    }

    @Test
    public void unsubscribeListener() {
        // Act
        mSystemPowerOffStateSubscription.unsubscribeSystemPowerOffState(mockListenerA);

        // Assert
        verify(mockCallbackList, times(1)).unregister(mockListenerA);
    }

    @Test
    public void unsubscribeNullListener() {
        // Act
        mSystemPowerOffStateSubscription.unsubscribeSystemPowerOffState(null);

        // Assert
        verify(mockCallbackList, times(0)).unregister(any());
    }

    @Test
    public void onSystemStateTransitionBlockedZeroSubscribers() {
        // Arrange
        when(mockCallbackList.beginBroadcast()).thenReturn(0);

        // Act
        ((ISystemStateTransitionBlockProcessorListener) mSystemPowerOffStateSubscription)
                .onSystemStateTransitionBlocked(ESystemState.FULL);

        // Assert
        verify(mockCallbackList, times(0)).getBroadcastItem(anyInt());
    }

    @Test
    public void onSystemStateTransitionBlockedFullState() throws RemoteException {
        // Arrange
        final int subscribersCount = 1;
        when(mockCallbackList.beginBroadcast()).thenReturn(subscribersCount);
        when(mockCallbackList.getBroadcastItem(anyInt())).thenReturn(mockListenerA);

        // Act
        ((ISystemStateTransitionBlockProcessorListener) mSystemPowerOffStateSubscription)
                .onSystemStateTransitionBlocked(ESystemState.FULL);

        // Assert
        verify(mockListenerA, times(subscribersCount))
                .onSystemPowerOffStateChange(ESystemPowerOffState.BLOCKED);
    }

    @Test
    public void onSystemStateTransitionBlockedTimedState() throws RemoteException {
        // Arrange
        final int subscribersCount = 1;
        when(mockCallbackList.beginBroadcast()).thenReturn(subscribersCount);
        when(mockCallbackList.getBroadcastItem(anyInt())).thenReturn(mockListenerA);

        // Act
        ((ISystemStateTransitionBlockProcessorListener) mSystemPowerOffStateSubscription)
                .onSystemStateTransitionBlocked(ESystemState.TIMED);

        // Assert
        verify(mockListenerA, times(subscribersCount))
                .onSystemPowerOffStateChange(ESystemPowerOffState.NOT_BLOCKED);
    }

    @Test
    public void onSystemStateTransitionBlockedOtherStates() throws RemoteException {
        // Arrange
        final int subscribersCount = 1;
        when(mockCallbackList.beginBroadcast()).thenReturn(subscribersCount);
        when(mockCallbackList.getBroadcastItem(anyInt())).thenReturn(mockListenerA);

        final List<ESystemState> states = new ArrayList<>(Arrays.asList(ESystemState.values()));
        states.remove(ESystemState.FULL);
        states.remove(ESystemState.TIMED);

        // Act
        for (ESystemState systemState : states) {
            ((ISystemStateTransitionBlockProcessorListener) mSystemPowerOffStateSubscription)
                    .onSystemStateTransitionBlocked(systemState);
        }

        // Assert
        verify(mockListenerA, times(0)).onSystemPowerOffStateChange(any());
    }

    @Test
    public void onSystemStateTransitionBlockedManySubscribers() throws RemoteException {
        doThrow(new RemoteException("Some Err Msg"))
                .when(mockListenerA)
                .onSystemPowerOffStateChange(any(ESystemPowerOffState.class));
        // Arrange
        final int subscribersCount = 100;
        when(mockCallbackList.beginBroadcast()).thenReturn(subscribersCount);
        when(mockCallbackList.getBroadcastItem(anyInt())).thenReturn(mockListenerA);

        // Act
        ((ISystemStateTransitionBlockProcessorListener) mSystemPowerOffStateSubscription)
                .onSystemStateTransitionBlocked(ESystemState.TIMED);

        // Assert
        verify(mockListenerA, times(subscribersCount))
                .onSystemPowerOffStateChange(ESystemPowerOffState.NOT_BLOCKED);
    }
}
