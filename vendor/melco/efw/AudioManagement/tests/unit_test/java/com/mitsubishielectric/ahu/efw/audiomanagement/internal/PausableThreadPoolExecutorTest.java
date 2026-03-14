/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.internal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

@RunWith(PowerMockRunner.class)
public class PausableThreadPoolExecutorTest {
    private final int SLEEP_TIME = 150;
    private PausableThreadPoolExecutor mExecutor;
    private Runnable mRunnable = new Runnable() {
        @Override
        public void run() {
            mCounter.incrementAndGet();
        }
    };
    private AtomicInteger mCounter = new AtomicInteger();

    @Before
    public void setUp() {
        mExecutor = PausableThreadPoolExecutor.newThreadPoolExecutor(3);
    }

    @After
    public void tearDown() {
        mExecutor.shutdownNow();
    }

    @Test
    public void newThreadPoolExecutor() {
        assertEquals(3, mExecutor.getCorePoolSize());
        assertEquals(3, mExecutor.getMaximumPoolSize());
        assertEquals(0, mExecutor.getKeepAliveTime(TimeUnit.MILLISECONDS));
        assertTrue(mExecutor.getQueue() instanceof LinkedBlockingQueue);
    }

    @Test
    public void beforeExecute() throws InterruptedException {
        mCounter.set(0);

        // 'while' branch 1
        mExecutor.resume();
        mExecutor.execute(mRunnable);
        Thread.sleep(SLEEP_TIME);
        assertEquals(1, mCounter.get());

        // 'while' branch 1
        mExecutor.pause();
        mExecutor.execute(mRunnable);
        Thread.sleep(SLEEP_TIME);
        assertEquals(1, mCounter.get());
        mExecutor.resume();
        Thread.sleep(SLEEP_TIME);
        assertEquals(2, mCounter.get());
    }

    @Test
    public void beforeExecute_interrupt() throws InterruptedException {
        mCounter.set(0);
        mExecutor.pause();
        mExecutor.execute(mRunnable);

        Thread.sleep(SLEEP_TIME);
        assertEquals(0, mCounter.get());

        mExecutor.shutdownNow();
        Thread.sleep(200);
        assertEquals(1, mCounter.get());
    }

    @Test
    public void pause() {
    }

    @Test
    public void resume() {
    }

    @Test
    public void clear() {
        mExecutor.pause();
        // 3 tasks run immediately (and paused on 3 threads in the pool)
        mExecutor.execute(mRunnable);
        mExecutor.execute(mRunnable);
        mExecutor.execute(mRunnable);
        // 1 task is added to queue
        mExecutor.execute(mRunnable);
        try {
            Thread.sleep(SLEEP_TIME);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        assertEquals(1, mExecutor.getQueue().size());

        mExecutor.clear();
        assertEquals(0, mExecutor.getQueue().size());
    }

    @Test
    public void MRL_33439_UT_001_clearInterrupted() throws InterruptedException {
        mExecutor.pause();
        mExecutor.execute(mRunnable);
        Thread.sleep(SLEEP_TIME);
        Thread.currentThread().interrupt();
        mExecutor.clear();
        assertTrue(Thread.interrupted());
        assertEquals(0, mExecutor.getQueue().size());
    }

    @Test
    public void MRL_33439_UT_002_clearingWithoutPause() {
        final int ONE_SECOND = 1000;
        for (int i = 0; i < 4; i++) {
            mExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(ONE_SECOND);
                    } catch (InterruptedException e) {

                    }
                }
            });
        }
        try {
            Thread.sleep(SLEEP_TIME);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        assertEquals(3, mExecutor.getActiveCount());
        assertEquals(1, mExecutor.getQueue().size());
        mExecutor.clear();
        assertEquals(3, mExecutor.getActiveCount());
        assertEquals(0, mExecutor.getQueue().size());
    }

    @Test
    public void MRL_33439_UT_030_test_spuriousWakeup() throws InterruptedException {
        mCounter.set(0);
        ReentrantLock pauseLock = new ReentrantLock();
        Condition unpaused = pauseLock.newCondition();
        Whitebox.setInternalState(mExecutor, "pauseLock", pauseLock);
        Whitebox.setInternalState(mExecutor, "unpaused", unpaused);
        Whitebox.setInternalState(mExecutor, "pausedThreadCounter", mCounter);
        mExecutor.pause();
        mExecutor.execute(mRunnable);
        Thread.sleep(SLEEP_TIME);
        pauseLock.lock();
        try {
            unpaused.signalAll();
        } finally {
            pauseLock.unlock();
        }
        assertEquals(1, mCounter.get());
        mExecutor.resume();
    }
}
