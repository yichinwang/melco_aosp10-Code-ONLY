/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Test for {@link BubFailProcessor} class
 */
@RunWith(MockitoJUnitRunner.class)
public class BubFailProcessorTest {

    @Mock
    private IBubFailProcessorListener mListener;

    private BubFailProcessor mProcessor;

    @Before
    public void setUp() {
        mProcessor = new BubFailProcessor();
    }

    @Test
    public void onLteStatus() {
        /*
         * Before actions
         */
        mProcessor.subscribe(mListener);

        /*
         * Actions
         */
        EBUBFailStatus status = EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL;
        mProcessor.onBubFail(status);

        /*
         * Checks
         */
        verify(mListener, times(1)).onBubFailChange(status);
    }

    @Test (expected = NullPointerException.class)
    public void onLteStatusWithNullPtr() {
        /*
         * Before actions
         */
        mProcessor.subscribe(mListener);

        /*
         * Actions
         */
        mProcessor.onBubFail(null);
    }


    @Test
    public void onLteStatusWithSameStatusTwice() {
        /*
         * Before actions
         */
        mProcessor.subscribe(mListener);

        /*
         * Actions
         */
        EBUBFailStatus status = EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL;
        mProcessor.onBubFail(status);
        mProcessor.onBubFail(status);

        /*
         * Checks
         */
        verify(mListener, times(1)).onBubFailChange(status);
    }

    @Test
    public void subscribe() {
        /*
         * Actions
         */
        mProcessor.subscribe(mListener);


        /*
         * Checks
         */
        verify(mListener, times(1)).onBubFailChange(EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT);
    }

    @Test
    public void subscribeTwice() {
        /*
         * Actions
         */
        mProcessor.subscribe(mListener);
        mProcessor.subscribe(mListener);


        /*
         * Checks
         */
        verify(mListener, times(1)).onBubFailChange(EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT);
    }

    @Test (expected = NullPointerException.class)
    public void subscribeWithNullPtr() {
        mProcessor.subscribe(null);
    }

}