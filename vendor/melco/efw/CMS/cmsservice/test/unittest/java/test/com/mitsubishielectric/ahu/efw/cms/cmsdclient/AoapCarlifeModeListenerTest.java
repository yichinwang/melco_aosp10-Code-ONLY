/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import junit.framework.TestCase;

public class AoapCarlifeModeListenerTest extends TestCase {

    private static final int TIMEOUT = 100;
    private CmsSocketMessage mMessage;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mMessage = new CmsSocketMessage(CmsMsgType.REQUEST_USB_AOAP_CARLIFE_MODE);
    }

    public void testGetResultTimeout() {
        AoapCarlifeModeListener listener = new AoapCarlifeModeListener();
        assertFalse(listener.getResult(TIMEOUT));
    }

    public void testGetResultNoPayload() {
        AoapCarlifeModeListener listener = new AoapCarlifeModeListener();
        listener.handleMessage(mMessage);
        assertFalse(listener.getResult(TIMEOUT));
    }

    public void testGetResultTrue() {
        AoapCarlifeModeListener listener = new AoapCarlifeModeListener();
        mMessage.setPayload(new byte[]{0x01});
        listener.handleMessage(mMessage);
        assertTrue(listener.getResult(TIMEOUT));
    }

    public void testGetResultFalse() {
        AoapCarlifeModeListener listener = new AoapCarlifeModeListener();
        mMessage.setPayload(new byte[]{0x00});
        listener.handleMessage(mMessage);
        assertFalse(listener.getResult(TIMEOUT));
    }
}
