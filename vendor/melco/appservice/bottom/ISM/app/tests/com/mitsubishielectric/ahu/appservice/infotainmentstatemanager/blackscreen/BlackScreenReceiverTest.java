package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class BlackScreenReceiverTest {
    private List<IBlackScreenProcessor> mProcessors;
    private BlackScreenReceiver uut;
    @Mock IBlackScreenProcessor mProcessorMockA;
    @Mock IBlackScreenProcessor mProcessorMockB;

    @Before
    public void init() {
        mProcessors = new ArrayList<>();
        mProcessors.add(mProcessorMockA);
        mProcessors.add(mProcessorMockB);
        uut = new BlackScreenReceiver(mProcessors);
    }

    @Test
    public void onBlackScreenStateChangedTest() {
        uut.onBlackScreenStateChanged(true);
        uut.onBlackScreenStateChanged(false);
        verify(mProcessorMockA, times(1)).onBlackScreenStateChanged(true);
        verify(mProcessorMockA, times(1)).onBlackScreenStateChanged(false);
        verify(mProcessorMockB, times(1)).onBlackScreenStateChanged(true);
        verify(mProcessorMockB, times(1)).onBlackScreenStateChanged(false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenerContainsNullTest() {
        List<IBlackScreenProcessor> processors = new ArrayList<>();
        processors.add(mProcessorMockA);
        processors.add(null);
        BlackScreenReceiver failedBSReceiver = new BlackScreenReceiver(processors);
    }
}
