/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */


package com.mitsubishielectric.ahu.efw.cms.common.wireless;

import junit.framework.TestCase;

public class SwitchRequestTest extends TestCase {

    private final ISwitchCallback mSwitchCallback = status -> {
    };
    private SwitchRequest mSwitchRequest;

    @Override
    public void setUp() throws Exception {
        super.setUp();
        mSwitchRequest = new SwitchRequest(mSwitchCallback, true);
    }

    public void testSwitchRequestIsEnable() {
        assertTrue(mSwitchRequest.isEnable());
    }

    public void testSwitchRequestGetCallback() {
        assertSame(mSwitchCallback, mSwitchRequest.getCallback());
    }

    public void testSwitchRequestIsPerformed() {
        assertFalse(mSwitchRequest.isPerformed());
        mSwitchRequest.performed();
        assertTrue(mSwitchRequest.isPerformed());
    }

    public void testSwitchRequestToString() {
        assertNotNull(mSwitchRequest.toString());
    }

}
