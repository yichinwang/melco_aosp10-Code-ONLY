/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import junit.framework.TestCase;

public class CarplayModeListenerTest extends TestCase {

    private static final int TIMEOUT = 100;
    private CmsSocketMessage mMessage;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mMessage = new CmsSocketMessage(CmsMsgType.REQUEST_USB_CARPLAY_MODE);
    }

    public void testGetResultTimeout() {
        CarplayModeListener listener = new CarplayModeListener();
        assertFalse(listener.getResult(TIMEOUT));
    }

    public void testGetResultNoPayload() {
        CarplayModeListener listener = new CarplayModeListener();
        listener.handleMessage(mMessage);
        assertFalse(listener.getResult(TIMEOUT));
    }

    public void testGetResultTrue() {
        CarplayModeListener listener = new CarplayModeListener();
        mMessage.setPayload(new byte[]{0x01});
        listener.handleMessage(mMessage);
        assertTrue(listener.getResult(TIMEOUT));
    }

    public void testGetResultFalse() {
        CarplayModeListener listener = new CarplayModeListener();
        mMessage.setPayload(new byte[]{0x00});
        listener.handleMessage(mMessage);
        assertFalse(listener.getResult(TIMEOUT));
    }
}
