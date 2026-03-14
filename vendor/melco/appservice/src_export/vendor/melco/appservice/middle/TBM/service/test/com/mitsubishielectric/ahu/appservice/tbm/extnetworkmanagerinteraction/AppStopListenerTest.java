/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppStopListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public final class AppStopListenerTest {
    private IAppStopListener mListener;

    @Mock
    private ITbmEntityController mController;

    @Mock
    private INetworkBindingProcessor mNetworkBindingProcessor;

    @Before
    public void setUp() {
        mListener = new AppStopListener(mController, mNetworkBindingProcessor);
    }

    @Test
    public void testAppStarted() {
        mListener.onAppStop();
        verify(mController, times(1)).setEntityAvailable(false);
    }
}