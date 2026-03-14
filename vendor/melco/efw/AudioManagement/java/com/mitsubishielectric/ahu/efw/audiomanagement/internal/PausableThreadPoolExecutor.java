/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * An extension of a {@link ThreadPoolExecutor} that is able to pause execution of the tasks in its
 * queue.
 */
public final class PausableThreadPoolExecutor extends ThreadPoolExecutor {
    private volatile boolean isPaused = false;
    private volatile boolean isClearing = false;
    private ReentrantLock pauseLock = new ReentrantLock();
    private Condition unpaused = pauseLock.newCondition();
    private ReentrantLock clearLock = new ReentrantLock();
    private Condition clearing = clearLock.newCondition();
    private AtomicInteger pausedThreadCounter = new AtomicInteger(0);

    public PausableThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime,
            TimeUnit unit,
            BlockingQueue<Runnable> workQueue) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue);
    }

    public static PausableThreadPoolExecutor newThreadPoolExecutor(int threads) {
        return new PausableThreadPoolExecutor(threads, threads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<Runnable>());
    }

    @Override
    protected void beforeExecute(Thread t, Runnable r) {
        super.beforeExecute(t, r);

        pauseLock.lock();
        boolean isNewComer = true;
        try {
            while (isPaused) {
                if (isClearing) {
                    t.interrupt();
                    break;
                }
                if (isNewComer) {
                    isNewComer = false;
                    pausedThreadCounter.getAndIncrement();
                }
                unpaused.await();
            }
        } catch (InterruptedException ie) {
            t.interrupt();
        } finally {
            if (!isNewComer) {
                pausedThreadCounter.getAndDecrement();
            }
            pauseLock.unlock();
        }
        if (isClearing) {
            clearLock.lock();
            try {
                clearing.signalAll();
            } finally {
                clearLock.unlock();
            }
        }
    }

    public void pause() {
        pauseLock.lock();
        try {
            isPaused = true;
        } finally {
            pauseLock.unlock();
        }
    }

    public void resume() {
        pauseLock.lock();
        try {
            isPaused = false;
            unpaused.signalAll();
        } finally {
            pauseLock.unlock();
        }
    }

    public void clear() {
        List<Runnable> list = new ArrayList<Runnable>();
        getQueue().drainTo(list);
        if (isPaused) {
            pauseLock.lock();
            try {
                isClearing = true;
                unpaused.signalAll();
            } finally {
                pauseLock.unlock();
            }
            clearLock.lock();
            try {
                while (!pausedThreadCounter.compareAndSet(0, 0)) {
                    clearing.await();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                list = new ArrayList<Runnable>();
                getQueue().drainTo(list);
                isClearing = false;
                clearLock.unlock();
            }
        }
    }
}
