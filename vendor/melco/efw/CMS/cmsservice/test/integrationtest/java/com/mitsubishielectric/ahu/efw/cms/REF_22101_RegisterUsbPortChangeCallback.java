/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

import org.mockito.Mockito;

public class REF_22101_RegisterUsbPortChangeCallback extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private IUsbPortChangeCallback mCallback;

    @Override
    protected void setUp() {
        super.setUp();
        mCallback = Mockito.mock(IUsbPortChangeCallback.class);
        mCmsBinder = getCmsBinder();
    }

    public void testRegisterUsbPortChangeCallback() {
        assertTrue(mCmsBinder.registerUsbPortChangeCallback(mCallback));
    }

    public void testRegisterTheSameCallbacks() {
        assertTrue(mCmsBinder.registerUsbPortChangeCallback(mCallback));
        assertTrue(mCmsBinder.registerUsbPortChangeCallback(mCallback));
    }

    public void testRegisterManyUsbPortChangeCallbacks() {
        for (int i = 0; i < 20; i++) {
            assertTrue(mCmsBinder.registerUsbPortChangeCallback(generateUsbPortChangeCallback()));
        }
    }

    public void testRegisterNullUsbPortChangeCallback() {
        assertFalse(mCmsBinder.registerUsbPortChangeCallback(null));
    }

    private IUsbPortChangeCallback generateUsbPortChangeCallback() {
        return Mockito.mock(IUsbPortChangeCallback.class);
    }
}
