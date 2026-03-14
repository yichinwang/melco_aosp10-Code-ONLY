package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff;

import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionBlockProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.processor.ISystemStateTransitionBlockProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.processor.SystemStateTransitionBlockProcessor;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SystemStateTransitionBlockProcessorTest {

    @Mock ISystemStateTransitionBlockProcessorListener mListener;

    List<ISystemStateTransitionBlockProcessorListener> mListeners;

    ISystemStateTransitionBlockProcessor mSystemStateTransitionBlockProcessor;

    @Before
    public void setup() {
        mListeners = new ArrayList<>();
        mSystemStateTransitionBlockProcessor = new SystemStateTransitionBlockProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void nullListenerList() {
        mSystemStateTransitionBlockProcessor = new SystemStateTransitionBlockProcessor(null);
    }

    @Test(expected = NullPointerException.class)
    public void listenerListContainsNull() {
        mListeners.add(null);
        mSystemStateTransitionBlockProcessor = new SystemStateTransitionBlockProcessor(mListeners);
    }

    @Test
    public void onSystemStateTransitionBlockedOneSubscriber() {
        ESystemState state = ESystemState.FULL;
        mListeners.add(mListener);

        mSystemStateTransitionBlockProcessor.onSystemStateTransitionBlocked(state);

        verify(mListener, times(1)).onSystemStateTransitionBlocked(state);
    }

    @Test
    public void onSystemStateTransitionBlockedManySubscribers() {
        final ESystemState state = ESystemState.FULL;

        final int subscribersCount = 100;

        for (int i = 0; i < subscribersCount; i++) {
            mListeners.add(mListener);
        }

        mSystemStateTransitionBlockProcessor.onSystemStateTransitionBlocked(state);

        verify(mListener, times(subscribersCount)).onSystemStateTransitionBlocked(state);
    }

    @Test
    public void onSystemStateTransitionBlockedNullSubscribers() {
        final ESystemState state = ESystemState.FULL;

        mListeners.add(mListener);
        mListeners.add(null);
        mListeners.add(mListener);
        mListeners.add(mListener);
        mListeners.add(null);
        mListeners.add(mListener);
        mListeners.add(null);
        mListeners.add(mListener);

        mSystemStateTransitionBlockProcessor.onSystemStateTransitionBlocked(state);

        verify(mListener, times(5)).onSystemStateTransitionBlocked(state);
    }
}
