/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection;

import com.mitsubishielectric.ahu.appservice.tbm.ENetConnectionStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class NetConnectionProcessorTest {
    @Mock
    private INetConnectionProcessorListener mListenerMock1;
    @Mock
    private INetConnectionProcessorListener mListenerMock2;
    @Mock
    private INetConnectionProcessorListener mListenerMock3;

    private NetConnectionProcessor uut;

    @Before
    public void setup() {
        uut = new NetConnectionProcessor();
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock2);
    }

    @Test
    public void SubscribersTest() {
        uut.subscribe(mListenerMock1);
        uut.subscribe(mListenerMock2);

        verify(mListenerMock1, times(1)).
                onNetConnectionChanged(ENetConnectionStatus.NETCONN_STATUS_DEFAULT);
        verify(mListenerMock2, times(1)).
                onNetConnectionChanged(ENetConnectionStatus.NETCONN_STATUS_DEFAULT);

        uut.onNetConnection(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_ONGOING);
        uut.onNetConnection(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_ONGOING);

        uut.subscribe(mListenerMock3);

        uut.onNetConnection(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_FAILED);

        verify(mListenerMock1, times(1)).
                onNetConnectionChanged(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_ONGOING);
        verify(mListenerMock1, times(1)).
                onNetConnectionChanged(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_FAILED);

        verify(mListenerMock2, times(1)).
                onNetConnectionChanged(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_ONGOING);
        verify(mListenerMock2, times(1)).
                onNetConnectionChanged(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_FAILED);

        verify(mListenerMock3, times(1)).
                onNetConnectionChanged(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_ONGOING);
        verify(mListenerMock3, times(1)).
                onNetConnectionChanged(ENetConnectionStatus.NETCONN_STATUS_CONNECTION_FAILED);
    }
}