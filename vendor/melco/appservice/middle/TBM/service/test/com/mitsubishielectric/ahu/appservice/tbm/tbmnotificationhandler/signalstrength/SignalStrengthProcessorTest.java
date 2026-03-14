/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class SignalStrengthProcessorTest {
    @Mock
    ISignalStrengthProcessorListener mListenerMock1;
    @Mock
    ISignalStrengthProcessorListener mListenerMock2;

    @Test
    public void oneSubscriberTest() {
        SignalStrengthProcessor uut = new SignalStrengthProcessor();
        uut.subscribe(mListenerMock1);
        uut.onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_0);
        uut.onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_0);
        verify(mListenerMock1, times(1)).onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA);
    }

    @Test
    public void twoSubscribersTest() {
        SignalStrengthProcessor uut = new SignalStrengthProcessor();
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock2);
        uut.onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_1);
        uut.onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_2);

        verify(mListenerMock1, times(1)).onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_1);
        verify(mListenerMock1, times(1)).onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_2);
        verify(mListenerMock1, times(1)).onSignalStrengthChanged(ESignalStrength.fromInt(10));

        verify(mListenerMock2, times(1)).onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_1);
        verify(mListenerMock2, times(1)).onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_2);
        verify(mListenerMock2, times(1)).onSignalStrengthChanged(ESignalStrength.fromInt(10));
    }

    @Test
    public void twoSameSubscribersTest() {
        SignalStrengthProcessor uut = new SignalStrengthProcessor();
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock1);
        uut.onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_1);

        verify(mListenerMock1, times(1)).onSignalStrengthChanged(ESignalStrength.SIGNAL_STRENGTH_LEVEL_1);
        verify(mListenerMock1, times(1)).onSignalStrengthChanged(ESignalStrength.fromInt(10));
    }

    /* Test to see if Processor would not fail if notified without subscribers */
    @Test
    public void noSubscribersTest() {
        SignalStrengthProcessor uut = new SignalStrengthProcessor();
        uut.onSignalStrength(ESignalStrength.SIGNAL_STRENGTH_LEVEL_0);
    }

}