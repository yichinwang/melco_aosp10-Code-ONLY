/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;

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
 * Test for {@link LteStatusProcessor} class
 */
@RunWith(MockitoJUnitRunner.class)
public class LteStatusProcessorTest {

    @Mock
    private ILteStatusProcessorListener mListener;

    private LteStatusProcessor mProcessor;

    @Before
    public void setUp() {
        mProcessor = new LteStatusProcessor();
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
        ELTEStatus lteStatus = ELTEStatus.STATE_LTE_E;
        mProcessor.onLteStatus(lteStatus);

        /*
         * Checks
         */
        verify(mListener, times(1)).onLteStatusChanged(lteStatus);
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
        mProcessor.onLteStatus(null);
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
        ELTEStatus lteStatus = ELTEStatus.STATE_LTE_E;
        mProcessor.onLteStatus(lteStatus);
        mProcessor.onLteStatus(lteStatus);

        /*
         * Checks
         */
        verify(mListener, times(1)).onLteStatusChanged(lteStatus);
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
        verify(mListener, times(1)).onLteStatusChanged(ELTEStatus.STATE_LTE_UNKNOWN);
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
        verify(mListener, times(1)).onLteStatusChanged(ELTEStatus.STATE_LTE_UNKNOWN);
    }

    @Test (expected = NullPointerException.class)
    public void subscribeWithNullPtr() {
        mProcessor.subscribe(null);
    }
}