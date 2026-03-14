/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import junit.framework.TestCase;

public class ApGetRssiCmdListenerTest extends TestCase {

    private ApGetRssiCmdListener mListener;
    private CmsSocketMessage mMessage;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mMessage = new CmsSocketMessage(CmsMsgType.GET_AP_RSSI_MSG);
        mListener = new ApGetRssiCmdListener();
    }

    public void testGetResultTimeout() {
        byte[] result = mListener.getResult(-5);
        assertEquals(0, result.length);
    }

    public void testGetResultNoPayload() {
        mListener.handleMessage(mMessage);
        byte[] result = mListener.getResult(-5);
        assertEquals(0, result.length);
    }

    public void testGetResultPayload() {
        byte[] payload = new byte[]{0x01, 0x02};
        mMessage.setPayload(payload);
        mListener.handleMessage(mMessage);
        byte[] result = mListener.getResult(100);
        assertEquals(payload, result);
    }

}
