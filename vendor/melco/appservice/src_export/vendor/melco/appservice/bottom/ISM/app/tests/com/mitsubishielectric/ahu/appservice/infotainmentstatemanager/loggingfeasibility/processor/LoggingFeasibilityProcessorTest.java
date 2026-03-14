/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ELoggingFeasibilityState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class LoggingFeasibilityProcessorTest {
    @Mock private ILoggingFeasibilityProcessorListener mListenerMock1;

    @Mock private ILoggingFeasibilityProcessorListener mListenerMock2;

    private List<ILoggingFeasibilityProcessorListener> mListeners;
    private LoggingFeasibilityProcessor mProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mListeners = new ArrayList<>();
        mListeners.add(mListenerMock1);
        mListeners.add(mListenerMock2);
        mProcessor = new LoggingFeasibilityProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listOfListenersIsNull() {
        mProcessor = new LoggingFeasibilityProcessor(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listOfListenersContainsNull() {
        mListeners.add(null);
        mProcessor = new LoggingFeasibilityProcessor(mListeners);
    }

    @Test
    public void onLoggingFeasibilityStateChanged() {
        ELoggingFeasibilityState state = ELoggingFeasibilityState.VALID;
        mProcessor.onLoggingFeasibilityStateChanged(state);
        verify(mListenerMock1, times(1)).onLoggingFeasibilityStateChanged(state);
        verify(mListenerMock2, times(1)).onLoggingFeasibilityStateChanged(state);
    }

    @Test
    public void onLoggingFeasibilityStateNotChanged() {
        ELoggingFeasibilityState state = ELoggingFeasibilityState.NOT_VALID;
        mProcessor.onLoggingFeasibilityStateChanged(state);
        verifyZeroInteractions(mListenerMock1);
        verifyZeroInteractions(mListenerMock2);
    }

    @Test
    public void onLoggingFeasibilityStateChangedError() {
        ELoggingFeasibilityState state = ELoggingFeasibilityState.VALID;
        doThrow(new RuntimeException("Error!"))
                .when(mListenerMock1)
                .onLoggingFeasibilityStateChanged(state);

        mProcessor.onLoggingFeasibilityStateChanged(state);
        verify(mListenerMock1, times(1)).onLoggingFeasibilityStateChanged(state);
        verify(mListenerMock2, times(1)).onLoggingFeasibilityStateChanged(state);
    }
}
