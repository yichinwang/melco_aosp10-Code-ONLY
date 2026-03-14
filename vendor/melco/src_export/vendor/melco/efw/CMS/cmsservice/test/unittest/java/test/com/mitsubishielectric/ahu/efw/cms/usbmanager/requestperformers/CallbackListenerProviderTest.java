/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class CallbackListenerProviderTest {

    private CallbackListenerProvider mCallbackListenerProvider;

    @Before
    public void setUp() throws Exception {
        mCallbackListenerProvider = new CallbackListenerProvider();
    }

    @Test
    public void provideAttachListener() {
        IBlockingUsbAttachListener listener = mCallbackListenerProvider.provideAttachListener();
        assertEquals(BlockingUsbAttachListener.class, listener.getClass());

        IBlockingUsbAttachListener newListener = mCallbackListenerProvider.provideAttachListener();
        assertNotSame(listener, newListener);
    }

    @Test
    public void provideDetachListener() {
        IBlockingUsbDetachListener listener = mCallbackListenerProvider.provideDetachListener();
        assertEquals(BlockingUsbDetachListener.class, listener.getClass());

        IBlockingUsbDetachListener newListener = mCallbackListenerProvider.provideDetachListener();
        assertNotSame(listener, newListener);
    }
}
