/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx;

import com.mitsubishielectric.ahu.appservice.tbm.EDataTXStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class DataTxProcessorTest {
    @Mock
    private IDataTxProcessorListener mListenerMock1;
    @Mock
    private IDataTxProcessorListener mListenerMock2;
    @Mock
    private IDataTxProcessorListener mListenerMock3;

    private DataTxProcessor uut;

    @Before
    public void setup() {
        uut = new DataTxProcessor();
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock2);
    }

    @Test
    public void SubscribersTest() {
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock2);

        uut.onDataTx(EDataTXStatus.DATATX_STATUS_ONGOING);
        uut.onDataTx(EDataTXStatus.DATATX_STATUS_ONGOING);

        verify(mListenerMock1, times(1)).onDataTxChanged(EDataTXStatus.DATATX_STATUS_ONGOING);
        verify(mListenerMock2, times(1)).onDataTxChanged(EDataTXStatus.DATATX_STATUS_ONGOING);

        uut.onDataTx(EDataTXStatus.DATATX_STATUS_FAIL);

        uut.subscribe(mListenerMock3);

        uut.onDataTx(EDataTXStatus.DATATX_STATUS_IDLE);

        verify(mListenerMock1, times(1)).onDataTxChanged(EDataTXStatus.DATATX_STATUS_IDLE);
        verify(mListenerMock1, times(1)).onDataTxChanged(EDataTXStatus.DATATX_STATUS_FAIL);

        verify(mListenerMock2, times(1)).onDataTxChanged(EDataTXStatus.DATATX_STATUS_IDLE);
        verify(mListenerMock2, times(1)).onDataTxChanged(EDataTXStatus.DATATX_STATUS_FAIL);

        verify(mListenerMock3, times(1)).onDataTxChanged(EDataTXStatus.DATATX_STATUS_FAIL);
        verify(mListenerMock3, times(1)).onDataTxChanged(EDataTXStatus.DATATX_STATUS_IDLE);
    }
}