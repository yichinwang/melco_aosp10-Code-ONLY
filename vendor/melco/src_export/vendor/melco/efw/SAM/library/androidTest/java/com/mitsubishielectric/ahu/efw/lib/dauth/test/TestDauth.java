/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.dauth.test;

import static org.junit.Assert.assertTrue;

import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class TestDauth {
    private static final String TAG = "TestDauth";

    /** Make sure that AuthData installed before test. */
    @Test
    public void testDauthNormalFlow() {
        Notify notify = new Notify();
        Log.i(TAG, "Test start.");
        SecurityNotificationReceiver securityNotificationReceiver =
                new SecurityNotificationReceiver(notify);
        try {
            securityNotificationReceiver.start();
            Thread.sleep(10 * 1000);
            securityNotificationReceiver.stop();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        Log.i(TAG, "Test end.");
        assertTrue(notify.getState());
    }

    static class Notify implements ISecurityNotificationCallback {
        private boolean enabled = false;

        @Override
        public void onNotify(boolean enabled, long seqId) {
            if (enabled) {
                Log.i(TAG, "Enabled. SeqId = " + seqId);
                this.enabled = true;
            } else {
                Log.i(TAG, "Disabled. SeqId = " + seqId);
            }
        }

        public boolean getState() {
            return enabled;
        }
    }
}
