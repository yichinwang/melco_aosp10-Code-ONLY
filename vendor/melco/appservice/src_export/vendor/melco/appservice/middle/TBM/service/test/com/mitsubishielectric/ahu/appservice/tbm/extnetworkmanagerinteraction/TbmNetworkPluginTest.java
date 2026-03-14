/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static junit.framework.Assert.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public final class TbmNetworkPluginTest {
    @Mock
    private IPluginRegisteredNotifier mNotifier;

    @Mock
    private IExtNetworkControllerBinder mBinder;

    private TbmNetworkPlugin mPlugin;

    @Before
    public void setUp() {
        mPlugin = new TbmNetworkPlugin(mNotifier);
    }

    @Test
    public void testRegistration() {
        mPlugin.onRegister(mBinder);
        verify(mNotifier, times(1)).onPluginRegistered();
    }

    @Test
    public void testBinder() {
        mPlugin.onRegister(mBinder);
        final IExtNetworkControllerBinder binder = mPlugin.getBinder();
        assertNotNull(binder);
        assertEquals(binder, mBinder);
    }
}
