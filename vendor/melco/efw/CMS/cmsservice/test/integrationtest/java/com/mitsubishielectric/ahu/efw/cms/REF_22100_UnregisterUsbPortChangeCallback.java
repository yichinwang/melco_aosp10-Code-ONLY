/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class REF_22100_UnregisterUsbPortChangeCallback extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private IUsbPortChangeCallback mCallback;
    private List<IUsbPortChangeCallback> mIUsbPortChangeCallbackList;

    @Override
    protected void setUp() {
        super.setUp();
        mCallback = Mockito.mock(IUsbPortChangeCallback.class);
        mCmsBinder = getCmsBinder();
        mIUsbPortChangeCallbackList = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            mIUsbPortChangeCallbackList.add(generateUsbPortChangeCallback());
        }
    }

    public void testUnregisterUsbPortChangeCallback() {
        mCmsBinder.registerUsbPortChangeCallback(mCallback);
        assertTrue(mCmsBinder.unregisterUsbPortChangeCallback(mCallback));
    }

    public void testUnregisterTheSameCallbacks() {
        mCmsBinder.registerUsbPortChangeCallback(mCallback);
        mCmsBinder.registerUsbPortChangeCallback(mCallback);
        assertTrue(mCmsBinder.unregisterUsbPortChangeCallback(mCallback));
        assertTrue(mCmsBinder.unregisterUsbPortChangeCallback(mCallback));
    }

    public void testUnregisterManyUsbPortChangeCallbacks() {
        for (IUsbPortChangeCallback myCallback : mIUsbPortChangeCallbackList) {
            mCmsBinder.registerUsbPortChangeCallback(myCallback);
        }
        for (IUsbPortChangeCallback myCallback : mIUsbPortChangeCallbackList) {
            assertTrue(mCmsBinder.unregisterUsbPortChangeCallback(myCallback));
        }
    }

    public void testUnregisterNullUsbPortChangeCallback() {
        assertFalse(mCmsBinder.unregisterUsbPortChangeCallback(null));
    }

    public void testUnregisterNotRegisteredCallbackForEmptyList() {
        assertFalse(mCmsBinder.unregisterUsbPortChangeCallback(mCallback));
    }

    public void testUnregisterNotRegisteredCallbackForFullList() {
        for (IUsbPortChangeCallback myCallback : mIUsbPortChangeCallbackList) {
            mCmsBinder.registerUsbPortChangeCallback(myCallback);
        }
        assertFalse(mCmsBinder.unregisterUsbPortChangeCallback(mCallback));
    }

    private IUsbPortChangeCallback generateUsbPortChangeCallback() {
        return Mockito.mock(IUsbPortChangeCallback.class);
    }
}
