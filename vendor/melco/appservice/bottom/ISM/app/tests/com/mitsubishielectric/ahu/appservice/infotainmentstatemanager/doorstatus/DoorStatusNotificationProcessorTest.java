/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class DoorStatusNotificationProcessorTest {
    private final IDoorStatusNotificationProcessorListener mListenerMock1 =
            mock(IDoorStatusNotificationProcessorListener.class);
    private final IDoorStatusNotificationProcessorListener mListenerMock2 =
            mock(IDoorStatusNotificationProcessorListener.class);

    private DoorStatusNotificationProcessor mProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mProcessor =
                new DoorStatusNotificationProcessor(Arrays.asList(mListenerMock1, mListenerMock2));
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullListeners() {
        new DoorStatusNotificationProcessor(null);
    }

    @Test
    public void verifyDriverDoorStatusClosed() {
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.CLOSED);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void verifyDriverDoorStatusClosedSeveralTimes() {
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.CLOSED);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.CLOSED);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.CLOSED);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void verifyDriverDoorStatusOpen() {
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.OPEN);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void verifyDriverDoorStatusOpenSeveralTimes() {
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.OPEN);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.OPEN);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.OPEN);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void verifyDriverDoorStatusDefault() {
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.DEFAULT);

        verify(mListenerMock1, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);
        verify(mListenerMock2, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void verifyDriverDoorStatusDefaultSeveralTimes() {
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.DEFAULT);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.DEFAULT);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.DEFAULT);

        verify(mListenerMock1, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);
        verify(mListenerMock2, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void verifyDriverDoorStatusChangeFromClosedToOpen() {
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.CLOSED);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.OPEN);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void verifyDriverDoorStatusChangeFromClosedToDefault() {
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.CLOSED);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.DEFAULT);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void subscribeAndVerifyDriverDoorStatusClosed() {
        final IDoorStatusNotificationProcessorListener listenerMock =
                mock(IDoorStatusNotificationProcessorListener.class);

        mProcessor.subscribe(listenerMock);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.CLOSED);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(listenerMock, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
        verifyNoMoreInteractions(listenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void subscribeNullListenerAndVerifyDriverDoorStatus() {
        mProcessor.subscribe(null);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.DEFAULT);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
    }

    @Test
    public void subscribeSeveralTimesAndVerifyDriverDoorStatusClosed() {
        final IDoorStatusNotificationProcessorListener listenerMock =
                mock(IDoorStatusNotificationProcessorListener.class);

        mProcessor.subscribe(listenerMock);
        mProcessor.subscribe(listenerMock);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.CLOSED);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);
        verify(listenerMock, times(1)).onDoorStatusChanged(EDriverDoorStatus.CLOSED);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
        verifyNoMoreInteractions(listenerMock);
    }

    @Test
    public void subscribeAndVerifyDriverDoorStatusOpen() {
        final IDoorStatusNotificationProcessorListener listenerMock =
                mock(IDoorStatusNotificationProcessorListener.class);

        mProcessor.subscribe(listenerMock);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.OPEN);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);
        verify(listenerMock, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
        verifyNoMoreInteractions(listenerMock);
    }

    @Test
    public void subscribeSeveralTimesAndVerifyDriverDoorStatusOpen() {
        final IDoorStatusNotificationProcessorListener listenerMock =
                mock(IDoorStatusNotificationProcessorListener.class);

        mProcessor.subscribe(listenerMock);
        mProcessor.subscribe(listenerMock);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.OPEN);

        verify(mListenerMock1, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);
        verify(mListenerMock2, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);
        verify(listenerMock, times(1)).onDoorStatusChanged(EDriverDoorStatus.OPEN);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
        verifyNoMoreInteractions(listenerMock);
    }

    @Test
    public void subscribeAndVerifyDriverDoorStatusDefault() {
        final IDoorStatusNotificationProcessorListener listenerMock =
                mock(IDoorStatusNotificationProcessorListener.class);

        mProcessor.subscribe(listenerMock);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.DEFAULT);

        verify(mListenerMock1, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);
        verify(mListenerMock2, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);
        verify(listenerMock, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
        verifyNoMoreInteractions(listenerMock);
    }

    @Test
    public void subscribeSeveralTimesAndVerifyDriverDoorStatusDefault() {
        final IDoorStatusNotificationProcessorListener listenerMock =
                mock(IDoorStatusNotificationProcessorListener.class);

        mProcessor.subscribe(listenerMock);
        mProcessor.subscribe(listenerMock);
        mProcessor.onDoorStatusNotification(EDriverDoorStatus.DEFAULT);

        verify(mListenerMock1, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);
        verify(mListenerMock2, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);
        verify(listenerMock, times(0)).onDoorStatusChanged(EDriverDoorStatus.DEFAULT);

        verifyNoMoreInteractions(mListenerMock1);
        verifyNoMoreInteractions(mListenerMock2);
        verifyNoMoreInteractions(listenerMock);
    }
}
