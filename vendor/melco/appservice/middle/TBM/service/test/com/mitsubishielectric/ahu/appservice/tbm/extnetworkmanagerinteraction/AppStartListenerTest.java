/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public final class AppStartListenerTest {

    private AppStartListener mListener;

    @Mock
    private IExtNetworkManagerNotificator mNotificator;

    @Before
    public void setUp() {
        mListener = new AppStartListener(mNotificator);
    }

    @Test
    public void testAppStarted() {
        mListener.onAppStart();
        mListener.onAppRestart();
        mListener.onAppResume();
        verify(mNotificator, times(1)).registerPlugin();
    }
}
