/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge;

import com.mitsubishielectric.ahu.appservice.tbm.EConciergeStatus;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.internal.verification.VerificationModeFactory.times;

@RunWith(MockitoJUnitRunner.class)
public class ConciergeProcessorTest {
    @Mock
    IConciergeProcessorListener mockListener1;

    @Mock
    IConciergeProcessorListener mockListener2;

    @Mock
    IConciergeProcessorListener mockListener3;

    ConciergeProcessor conciergeProcessor = new ConciergeProcessor();

    @Test
    public void oneListener() {
        // arrange
        EConciergeStatus previousConciergeStatus = EConciergeStatus.CONCIERGE_STATUS_DISABLE;
        EConciergeStatus conciergeStatus = EConciergeStatus.CONCIERGE_STATUS_ENABLE;
        conciergeProcessor.onConcierge(previousConciergeStatus);

        // act
        conciergeProcessor.subscribe(mockListener1);
        conciergeProcessor.onConcierge(conciergeStatus);

        // assert
        InOrder orderVerifier = Mockito.inOrder(mockListener1);

        orderVerifier.verify(mockListener1, times(1))
                .onConciergeChanged(previousConciergeStatus);
        orderVerifier.verify(mockListener1, times(1))
                .onConciergeChanged(conciergeStatus);
    }

    @Test
    public void twoSameListener() {
        // arrange
        EConciergeStatus previousConciergeStatus = EConciergeStatus.CONCIERGE_STATUS_DISABLE;
        EConciergeStatus conciergeStatus = EConciergeStatus.CONCIERGE_STATUS_ENABLE;
        conciergeProcessor.onConcierge(previousConciergeStatus);

        // act
        conciergeProcessor.subscribe(mockListener1);
        conciergeProcessor.subscribe(mockListener1);
        conciergeProcessor.onConcierge(conciergeStatus);

        // assert
        InOrder orderVerifier = Mockito.inOrder(mockListener1);

        orderVerifier.verify(mockListener1, times(1))
                .onConciergeChanged(previousConciergeStatus);
        orderVerifier.verify(mockListener1, times(1))
                .onConciergeChanged(conciergeStatus);
    }

    @Test
    public void fewListeners() {
        // arrange
        EConciergeStatus previousConciergeStatus = EConciergeStatus.CONCIERGE_STATUS_DISABLE;
        EConciergeStatus conciergeStatus = EConciergeStatus.CONCIERGE_STATUS_ENABLE;
        conciergeProcessor.onConcierge(previousConciergeStatus);

        // act
        conciergeProcessor.subscribe(mockListener1);
        conciergeProcessor.subscribe(mockListener2);
        conciergeProcessor.subscribe(mockListener3);

        conciergeProcessor.onConcierge(conciergeStatus);
        conciergeProcessor.onConcierge(conciergeStatus);

        // assert
        InOrder orderVerifier = Mockito.inOrder(mockListener1, mockListener2, mockListener3);

        orderVerifier.verify(mockListener1, times(1))
                .onConciergeChanged(previousConciergeStatus);
        orderVerifier.verify(mockListener2, times(1))
                .onConciergeChanged(previousConciergeStatus);
        orderVerifier.verify(mockListener3, times(1))
                .onConciergeChanged(previousConciergeStatus);

        orderVerifier.verify(mockListener1, times(1))
                .onConciergeChanged(conciergeStatus);
        orderVerifier.verify(mockListener2, times(1))
                .onConciergeChanged(conciergeStatus);
        orderVerifier.verify(mockListener3, times(1))
                .onConciergeChanged(conciergeStatus);
    }


    /*
     * Verify that there are no exceptions in case of empty list of listeners.
     */
    @Test
    public void noListener() {
        conciergeProcessor.onConcierge(EConciergeStatus.CONCIERGE_STATUS_ENABLE);
    }
}
