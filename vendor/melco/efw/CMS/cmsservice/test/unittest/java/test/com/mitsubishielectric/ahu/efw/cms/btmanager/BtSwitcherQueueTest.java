/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_ERROR;

import static org.junit.Assert.assertEquals;

import android.os.Handler;

import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.ISwitchCallback;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.ISwitchPerformer;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;

import org.junit.Before;
import org.junit.Test;

public class BtSwitcherQueueTest {

    private SwitcherQueue mQueue;

    @Before
    public void setUp() {
        ISwitchPerformer performer = new TestPerformer();
        Handler handler = new Handler();
        mQueue = new SwitcherQueue(performer, handler);
    }

    @Test
    public void testSwitchAdapterEnabled() {
        TestCallback cb = new TestCallback();
        mQueue.notifyStateChanged(AdapterState.DISABLED);
        mQueue.switchAdapter(cb, true);
        mQueue.notifyStateChanged(AdapterState.ENABLING);
        mQueue.notifyStateChanged(AdapterState.ENABLED);
        assertEquals(SWITCH_STATE_ENABLED, cb.getState());
        assertEquals(AdapterState.ENABLED, mQueue.getState());
    }

    @Test
    public void testSwitchAdapterDisabled() {
        TestCallback cb = new TestCallback();
        mQueue.notifyStateChanged(AdapterState.ENABLED);
        mQueue.switchAdapter(cb, false);
        mQueue.notifyStateChanged(AdapterState.DISABLING);
        mQueue.notifyStateChanged(AdapterState.DISABLED);
        assertEquals(SWITCH_STATE_DISABLED, cb.getState());
        assertEquals(AdapterState.DISABLED, mQueue.getState());
    }

    @Test
    public void testSwitchAdapterErrorCaseFromDisabledState() {
        TestCallback cb = new TestCallback();
        mQueue.notifyStateChanged(AdapterState.DISABLED);
        mQueue.switchAdapter(cb, true);
        mQueue.notifyStateChanged(AdapterState.ENABLING);
        mQueue.notifyStateChanged(AdapterState.DISABLED);
        assertEquals(SWITCH_STATE_ERROR, cb.getState());
    }

    @Test
    public void testSwitchAdapterErrorCaseFromEnabledState() {
        TestCallback cb = new TestCallback();
        mQueue.notifyStateChanged(AdapterState.ENABLED);
        mQueue.switchAdapter(cb, false);
        mQueue.notifyStateChanged(AdapterState.DISABLING);
        mQueue.notifyStateChanged(AdapterState.ENABLED);
        assertEquals(SWITCH_STATE_ERROR, cb.getState());
    }

    @Test
    public void testErrorFromSwitchToEnabledState() {
        ISwitchPerformer performer = new ErrorTestPerformer();
        Handler handler = new Handler();
        mQueue = new SwitcherQueue(performer, handler);
        TestCallback cb = new TestCallback();
        mQueue.notifyStateChanged(AdapterState.ENABLED);
        mQueue.switchAdapter(cb, false);
        mQueue.notifyStateChanged(AdapterState.DISABLING);
        mQueue.notifyStateChanged(AdapterState.ENABLED);
        assertEquals(SWITCH_STATE_ERROR, cb.getState());
    }

    private static class TestPerformer implements ISwitchPerformer {
        @Override
        public boolean doSwitch(boolean action) {
            return true;
        }

        @Override
        public AdapterState getState() {
            return null;
        }


    }

    private static class ErrorTestPerformer implements ISwitchPerformer {
        @Override
        public boolean doSwitch(boolean action) {
            return false;
        }

        @Override
        public AdapterState getState() {
            return null;
        }
    }

    private static class TestCallback implements ISwitchCallback {
        private int mState = -1;

        @Override
        public void onFinish(int status) {
            mState = status;
        }

        public int getState() {
            return mState;
        }
    }
}
