/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class PowerKeyPressEventProcessorTest {
    @Mock private IPowerKeyPressEventListener mListenerMock1;

    @Mock private IPowerKeyPressEventListener mListenerMock2;

    private List<IPowerKeyPressEventListener> mListeners;
    private PowerKeyPressEventProcessor mProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mListeners = new ArrayList<>();
        mListeners.add(mListenerMock1);
        mListeners.add(mListenerMock2);
        mProcessor = new PowerKeyPressEventProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listOfListenersIsNull() {
        mProcessor = new PowerKeyPressEventProcessor(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listOfListenersContainsNullObject() {
        mListeners.add(null);

        mProcessor = new PowerKeyPressEventProcessor(mListeners);

        verifyZeroInteractions(mListenerMock1);
        verifyZeroInteractions(mListenerMock2);
    }

    @Test
    public void onPowerKeyOnPressedEvent() {
        mProcessor.onPowerKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);

        verify(mListenerMock1).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
        verify(mListenerMock2).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
    }

    @Test
    public void onPowerKeyOnPressedEventSameLastEvent() {
        Whitebox.setInternalState(
                mProcessor, "mLastPowerOnKeyPressEvent", EPowerKeyOnPressEvent.PRESSED);
        mProcessor.onPowerKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);

        verify(mListenerMock1, times(0)).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
        verify(mListenerMock2, times(0)).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
    }

    @Test
    public void onPowerKeyOnReleasedEventSameLastEvent() {
        mProcessor.onPowerKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);

        verify(mListenerMock1, times(0)).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
        verify(mListenerMock2, times(0)).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
    }

    @Test
    public void onPowerKeyOnReleasedEvent() {
        Whitebox.setInternalState(
                mProcessor, "mLastPowerOnKeyPressEvent", EPowerKeyOnPressEvent.PRESSED);
        mProcessor.onPowerKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);

        verify(mListenerMock1).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
        verify(mListenerMock2).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
    }

    @Test
    public void onPowerKeyOnPressedEventException() {
        doThrow(new IndexOutOfBoundsException("Error mock1"))
                .when(mListenerMock1)
                .onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
        doThrow(new IndexOutOfBoundsException("Error mock2"))
                .when(mListenerMock2)
                .onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);

        mProcessor.onPowerKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);

        verify(mListenerMock1).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
        verify(mListenerMock2).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.PRESSED);
    }

    @Test
    public void onPowerKeyOnReleasedEventException() {
        Whitebox.setInternalState(
                mProcessor, "mLastPowerOnKeyPressEvent", EPowerKeyOnPressEvent.PRESSED);
        doThrow(new IndexOutOfBoundsException("Error mock1"))
                .when(mListenerMock1)
                .onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
        doThrow(new IndexOutOfBoundsException("Error mock2"))
                .when(mListenerMock2)
                .onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);

        mProcessor.onPowerKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);

        verify(mListenerMock1).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
        verify(mListenerMock2).onPowerOnKeyPressEvent(EPowerKeyOnPressEvent.RELEASED);
    }
}
