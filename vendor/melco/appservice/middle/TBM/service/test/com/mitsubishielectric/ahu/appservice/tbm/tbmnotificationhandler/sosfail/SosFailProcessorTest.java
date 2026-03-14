/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class SosFailProcessorTest {
    @Mock
    private ISosFailProcessorListener mListenerMock1;
    @Mock
    private ISosFailProcessorListener mListenerMock2;

    private SosFailProcessor mSosFailProcessor;

    @Before
    public void setUp() {
        mSosFailProcessor = new SosFailProcessor();
    }

    @Test
    public void twoSubscribersTest() {
        mSosFailProcessor.subscribe(mListenerMock1);
        mSosFailProcessor.subscribe(mListenerMock2);

        mSosFailProcessor.onSosFail(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        mSosFailProcessor.onSosFail(EFailStatus.FAIL_STATUS_PRESENT);
        mSosFailProcessor.onSosFail(EFailStatus.FAIL_STATUS_PRESENT);

        verify(mListenerMock1, times(1)).onSosFailChanged(EFailStatus.DEFAULT);
        verify(mListenerMock1, times(1)).onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        verify(mListenerMock1, times(1)).onSosFailChanged(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mListenerMock2, times(1)).onSosFailChanged(EFailStatus.DEFAULT);
        verify(mListenerMock2, times(1)).onSosFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
        verify(mListenerMock2, times(1)).onSosFailChanged(EFailStatus.FAIL_STATUS_PRESENT);
    }

    @Test(expected = NullPointerException.class)
    public void subscribeWithNull() {
        mSosFailProcessor.subscribe(null);
    }

    @Test
    public void alreadySubscribedListener() {
        mSosFailProcessor.subscribe(mListenerMock1);
        mSosFailProcessor.subscribe(mListenerMock1);
        verify(mListenerMock1, times(1)).onSosFailChanged(EFailStatus.DEFAULT);
    }
}