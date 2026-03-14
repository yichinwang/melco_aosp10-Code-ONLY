/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class SystemFailProcessorTest {
    @Mock
    private ISystemFailProcessorListener mListenerMock1;
    @Mock
    private ISystemFailProcessorListener mListenerMock2;
    @Mock
    private ISystemFailProcessorListener mListenerMock3;

    private SystemFailProcessor uut;

    @Before
    public void setup() {
        uut = new SystemFailProcessor();
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock2);
    }

    @Test
    public void SubscribersTest() {
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock2);

        verify(mListenerMock1, times(1)).onSystemFailChanged(EFailStatus.DEFAULT);
        verify(mListenerMock2, times(1)).onSystemFailChanged(EFailStatus.DEFAULT);

        uut.onSystemFail(EFailStatus.FAIL_STATUS_PRESENT);
        uut.onSystemFail(EFailStatus.FAIL_STATUS_PRESENT);

        verify(mListenerMock1, times(1)).onSystemFailChanged(EFailStatus.FAIL_STATUS_PRESENT);
        verify(mListenerMock2, times(1)).onSystemFailChanged(EFailStatus.FAIL_STATUS_PRESENT);

        uut.subscribe(mListenerMock3);

        uut.onSystemFail(EFailStatus.FAIL_STATUS_NOT_PRESENT);

        verify(mListenerMock1, times(1)).onSystemFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);

        verify(mListenerMock2, times(1)).onSystemFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);

        verify(mListenerMock3, times(1)).onSystemFailChanged(EFailStatus.FAIL_STATUS_NOT_PRESENT);
    }
}