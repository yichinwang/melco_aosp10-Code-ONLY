/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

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
 * Test for {@link WiFiFailProcessor} class
 */
@RunWith(MockitoJUnitRunner.class)
public class WiFiFailProcessorTest {

    @Mock
    private IWiFiFailProcessorListener mListener;

    private WiFiFailProcessor mProcessor;

    @Before
    public void setUp() {
        mProcessor = new WiFiFailProcessor();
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
        EFailStatus status = EFailStatus.FAIL_STATUS_PRESENT;
        mProcessor.onWiFiFail(status);

        /*
         * Checks
         */
        verify(mListener, times(1)).onWiFiFailChanged(status);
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
        mProcessor.onWiFiFail(null);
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
        EFailStatus status = EFailStatus.FAIL_STATUS_PRESENT;
        mProcessor.onWiFiFail(status);
        mProcessor.onWiFiFail(status);

        /*
         * Checks
         */
        verify(mListener, times(1)).onWiFiFailChanged(status);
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
        verify(mListener, times(1)).onWiFiFailChanged(EFailStatus.DEFAULT);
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
        verify(mListener, times(1)).onWiFiFailChanged(EFailStatus.DEFAULT);
    }

    @Test (expected = NullPointerException.class)
    public void subscribeWithNullPtr() {
        mProcessor.subscribe(null);
    }

}