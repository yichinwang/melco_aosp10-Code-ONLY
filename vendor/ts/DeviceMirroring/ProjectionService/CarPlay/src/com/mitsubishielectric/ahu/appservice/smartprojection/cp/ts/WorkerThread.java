package com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts;

import android.os.Looper;

/**
 * Class to create Worker Thread Looper for Msg Handlers.
 */
class WorkerThread implements Runnable {

    /**
     * object to lock worker thread.
     */
    private final Object mLock = new Object();

    /**
     * Looper object.
     */
    private Looper mLooper;

    WorkerThread(String name) {
        Thread threadTmp = new Thread(null, this, name);
        threadTmp.start();
        synchronized (mLock) {
            while (mLooper == null) {
                try {
                    mLock.wait();
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    Looper getLooper() {
        return mLooper;
    }

    public void run() {
        synchronized (mLock) {
            Looper.prepare();
            mLooper = Looper.myLooper();
            mLock.notifyAll();
        }
        Looper.loop();
    }

    void quit() {
        mLooper.quit();
    }
}

