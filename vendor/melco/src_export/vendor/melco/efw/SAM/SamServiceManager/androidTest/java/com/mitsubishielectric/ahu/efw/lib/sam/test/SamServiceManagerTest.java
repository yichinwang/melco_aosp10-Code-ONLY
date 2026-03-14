/* COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.sam.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static android.support.test.InstrumentationRegistry.getInstrumentation;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.SAM_SERVICE;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.sam.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.sam.SecurityNotificationReceiver;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/*
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public final class SamServiceManagerTest {
    private static final String TAG = "SamServiceTest";

    private ServiceConnection mServiceConnection;
    private final Lock mLock = new ReentrantLock();
    private final Condition mConnected = mLock.newCondition();

    @Before
    public void setUp() throws Exception {
        connectToEsm();
    }

    @After
    public void tearDown() {
        getInstrumentation().getContext().unbindService(mServiceConnection);
    }

    class MyCbListener extends ISecurityNotificationCallback.Stub {
        private boolean called = false;

        @Override
        public void onNotify(boolean enabled, long seqId) {
            Log.d(TAG, "onNotify():" + enabled);
            this.called = true;
        }

        public boolean getState() {
            return called;
        }

        public void resetState() {
            called = false;
        }
    }

    @Test
    public void testNormalFlow() throws Exception {
        MyCbListener notify = new MyCbListener();
        SecurityNotificationReceiver mSam = SecurityNotificationReceiver.getInstance();
        mSam.start(notify);
        Thread.sleep(5 * 1000);
        mSam.stop();
        assertTrue(notify.getState());
    }

    @Test
    public void testTwoCallBacks() throws Exception {
        MyCbListener notify1 = new MyCbListener();
        MyCbListener notify2 = new MyCbListener();
        SecurityNotificationReceiver mSam = SecurityNotificationReceiver.getInstance();

        mSam.start(notify1);
        Thread.sleep(5 * 1000);
        mSam.stop();
        assertTrue(notify1.getState());
        notify1.resetState();

        mSam.start(notify2);
        Thread.sleep(5 * 1000);
        mSam.stop();
        assertFalse(notify1.getState());
        assertTrue(notify2.getState());
    }

    @Test(expected = IllegalStateException.class)
    public void testTwoStarts() throws Exception {
        MyCbListener notify = new MyCbListener();
        SecurityNotificationReceiver mSam = SecurityNotificationReceiver.getInstance();
        mSam.start(notify);
        mSam.start(notify);
    }

    @Test
    public void testNormalFlowMultitread() throws Exception {
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            int threadNum = i;
            threads.add(
                    new Thread(
                            () -> {
                                Log.d(TAG, "Thread " + threadNum + " started.");
                                MyCbListener notify = new MyCbListener();
                                try {
                                    SecurityNotificationReceiver mSam =
                                            SecurityNotificationReceiver.getInstance();
                                    mSam.start(notify);
                                    mSam.stop();
                                    assertTrue(notify.getState());
                                } catch (RemoteException e) {
                                    Log.w(TAG, "Exception: " + e, e);
                                    fail();
                                } catch (IllegalStateException e) {
                                    Log.d(TAG, "Illegal state: " + e, e);
                                    assertFalse(notify.getState());
                                }
                                Log.d(TAG, "Thread " + threadNum + " finished.");
                            }));
        }
        threads.forEach(Thread::start);
        for (Thread thread : threads) {
            thread.join();
        }
    }

    private void connectToEsm() throws Exception {
        mLock.lock();
        try {
            Intent intent = new Intent();
            intent.setClassName(ESM_PACKAGE, ESM_SERVICE);

            mServiceConnection =
                    new ServiceConnection() {
                        public void onServiceConnected(ComponentName name, IBinder binder) {
                            mLock.lock();
                            try {
                                if (binder != null) {
                                    ExtSrvManager.setBinder(binder);
                                    Log.i(TAG, "Connected to ESM");
                                    connectToSamService();
                                    mConnected.signal();
                                }
                            } finally {
                                mLock.unlock();
                            }
                        }

                        public void onServiceDisconnected(ComponentName name) {}
                    };
            getInstrumentation()
                    .getContext()
                    .bindService(intent, mServiceConnection, BIND_AUTO_CREATE);
            mConnected.await(1, TimeUnit.MINUTES);
        } finally {
            mLock.unlock();
        }
    }

    private void connectToSamService() {
        IBinder binder = ExtSrvManager.getInstance().getService(SAM_SERVICE);
        if (binder != null) {
            SecurityNotificationReceiver.setBinder(binder);
            Log.i(TAG, "Connected to SamService");
        } else {
            Log.e(TAG, "Could not connect to SamService");
        }
    }
}
