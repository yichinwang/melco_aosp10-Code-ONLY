/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class TbmNetworkBindingProcessorTest {

    private static final int CAP_INTERNET = 12;
    private static final int CAP_TCU = 61;

    @Mock
    private ConnectivityManager mConnectivityManager;

    private INetworkBindingProcessor mNetworkBindingProcessor;

    @Before
    public void setUp() {
        mNetworkBindingProcessor = new TbmNetworkBindingProcessor(mConnectivityManager);
    }

    @Test
    public void testBindNetworkSuccessfully() {
        Network tbmNetwork = Mockito.mock(Network.class);
        NetworkCapabilities capabilities = Mockito.mock(NetworkCapabilities.class);
        Mockito.when(mConnectivityManager.getAllNetworks())
                .thenReturn(new Network[] { tbmNetwork });
        Mockito.when(mConnectivityManager.getNetworkCapabilities(tbmNetwork))
                .thenReturn(capabilities);
        Mockito.when(mConnectivityManager.bindProcessToNetwork(tbmNetwork)).thenReturn(true);
        Mockito.when(capabilities.hasCapability(CAP_TCU)).thenReturn(true);
        Mockito.when(capabilities.hasCapability(CAP_INTERNET)).thenReturn(false);

        mNetworkBindingProcessor.updateBindingStatus(true);
        mNetworkBindingProcessor.updateBindingStatus(true);
        Mockito.verify(mConnectivityManager, Mockito.times(1)).bindProcessToNetwork(tbmNetwork);
    }

    @Test
    public void testBindNetworkWithTcuAndInternetCapabilities() {
        Network tbmNetwork = Mockito.mock(Network.class);
        NetworkCapabilities capabilities = Mockito.mock(NetworkCapabilities.class);
        Mockito.when(mConnectivityManager.getAllNetworks())
                .thenReturn(new Network[] { tbmNetwork });
        Mockito.when(mConnectivityManager.getNetworkCapabilities(tbmNetwork))
                .thenReturn(capabilities);
        Mockito.when(capabilities.hasCapability(CAP_TCU)).thenReturn(true);
        Mockito.when(capabilities.hasCapability(CAP_INTERNET)).thenReturn(true);

        mNetworkBindingProcessor.updateBindingStatus(true);
        Mockito.verify(mConnectivityManager, Mockito.times(0)).bindProcessToNetwork(tbmNetwork);
    }

    @Test
    public void testBindNetworkNoTbmCapabilities() {
        Network tbmNetwork = Mockito.mock(Network.class);
        NetworkCapabilities capabilities = Mockito.mock(NetworkCapabilities.class);
        Mockito.when(mConnectivityManager.getAllNetworks())
                .thenReturn(new Network[] { tbmNetwork });
        Mockito.when(mConnectivityManager.getNetworkCapabilities(tbmNetwork))
                .thenReturn(capabilities);
        Mockito.when(capabilities.hasCapability(Mockito.anyInt())).thenReturn(false);

        mNetworkBindingProcessor.updateBindingStatus(true);
        Mockito.verify(mConnectivityManager, Mockito.times(1)).getAllNetworks();
        Mockito.verify(mConnectivityManager, Mockito.times(0))
                .bindProcessToNetwork(Mockito.any());
    }

    @Test
    public void testBindNetworkConnectivityIsNull() {
        mNetworkBindingProcessor = new TbmNetworkBindingProcessor(null);
        mNetworkBindingProcessor.updateBindingStatus(true);
        Mockito.verifyZeroInteractions(mConnectivityManager);
    }

    @Test
    public void testBindNetworkNoTbmNetworks() {
        Mockito.when(mConnectivityManager.getAllNetworks()).thenReturn(new Network[0]);

        mNetworkBindingProcessor.updateBindingStatus(true);
        Mockito.verify(mConnectivityManager, Mockito.times(1)).getAllNetworks();
        Mockito.verifyNoMoreInteractions(mConnectivityManager);
    }

    @Test
    public void testUnbindNetwork() {
        mNetworkBindingProcessor.updateBindingStatus(false);
        Mockito.verify(mConnectivityManager, Mockito.times(1)).bindProcessToNetwork(null);
        Mockito.verifyNoMoreInteractions(mConnectivityManager);
    }
}
