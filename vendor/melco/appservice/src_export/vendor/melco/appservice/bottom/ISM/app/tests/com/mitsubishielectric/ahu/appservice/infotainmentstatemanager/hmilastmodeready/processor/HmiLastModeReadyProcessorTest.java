/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({HmiLastModeReadyProcessor.class, MLog.class})
public class HmiLastModeReadyProcessorTest {
    @Mock private IHmiLastModeReadyProcessorListener mLastModeListenerMock;
    private List<IHmiLastModeReadyProcessorListener> mListeners;
    private HmiLastModeReadyProcessor mProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mListeners = new ArrayList<>();
        mListeners.add(mLastModeListenerMock);
        mProcessor = new HmiLastModeReadyProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listOfListenersContainsNull() {
        mListeners.add(null);
        mListeners.add(mLastModeListenerMock);
        mProcessor = new HmiLastModeReadyProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listOfListenersIsNull() {
        mProcessor = new HmiLastModeReadyProcessor(null);
    }

    @Test
    public void onReadyToDisplayFullHmiAndNormalAppServicesStarted() {
        mProcessor.readyToDisplayFullHmi();
        mProcessor.onNormalAppServicesStarted();
        verify(mLastModeListenerMock).onHmiLastModeReady();
    }

    @Test
    public void onNormalAppServicesStartedAndReadyToDisplayFullHmi() {
        mProcessor.onNormalAppServicesStarted();
        mProcessor.readyToDisplayFullHmi();
        verify(mLastModeListenerMock).onHmiLastModeReady();
    }

    @Test
    public void onReadyToDisplayFullHmi() {
        mProcessor.readyToDisplayFullHmi();
        verifyZeroInteractions(mLastModeListenerMock);
    }

    @Test
    public void onNormalAppServicesStarted() {
        mProcessor.onNormalAppServicesStarted();
        verifyZeroInteractions(mLastModeListenerMock);
    }

    @Test
    public void notifyLastModeReadyException() {
        doThrow(new RuntimeException("Error")).when(mLastModeListenerMock).onHmiLastModeReady();
        mProcessor.onNormalAppServicesStarted();
        mProcessor.readyToDisplayFullHmi();
        verify(mLastModeListenerMock).onHmiLastModeReady();
    }
}
