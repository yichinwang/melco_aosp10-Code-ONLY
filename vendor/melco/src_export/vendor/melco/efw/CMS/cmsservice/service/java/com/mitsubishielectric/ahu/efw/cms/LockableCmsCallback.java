/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * This callback prevent hanging up if #onFinish action was not called during allowed time. Callback
 * should be acquired before #onFinish will be invoked.
 *
 * <p><code>
 * LockableCmsCallback cb = new LockableCmsCallback();
 *
 * new Thread(() -> {
 *  methodWithCallback(param1, param2, cb);
 * }).start();
 *
 * int result = cb.getResult(timeout);
 * </code>
 */
public class LockableCmsCallback extends IConnectionManagementServiceCallback.Stub {

    private static final LogCMS mLog = new LogCMS(LockableCmsCallback.class.getSimpleName());

    public static final int TIMEOUT_RESULT = 0xffff0000;

    private final Semaphore mSemaphore = new Semaphore(1);
    private int mResult = TIMEOUT_RESULT;

    public LockableCmsCallback() {
        acquire();
        mLog.d("semaphore down");
    }

    @Override
    public void onFinish(int status) {
        mResult = status;
        mSemaphore.release();
        mLog.d("semaphore released");
    }

    /**
     * @param timeout is a seconds value to wait result.
     * @return {@link Constants#FAILURE_STATUS} in case if {@link #onFinish(int)} was not called
     *     before timeout.
     */
    public int getResult(int timeoutInSeconds) {
        try {
            mLog.d("semaphore acquire");
            if (!mSemaphore.tryAcquire(timeoutInSeconds, TimeUnit.SECONDS)) {
                mResult = Constants.FAILURE_STATUS;
            }
        } catch (InterruptedException e) {
            mLog.d("semaphore timeout");
            mResult = Constants.FAILURE_STATUS;
            Thread.currentThread().interrupt();
        }
        return mResult;
    }

    /** {@link #acquire()} must be called before {@link #onFinish(int)} will be called. */
    private void acquire() {
        try {
            mSemaphore.acquire();
        } catch (InterruptedException e) {
            mResult = Constants.FAILURE_STATUS;
            Thread.currentThread().interrupt();
        }
    }

    @Override
    @NonNull
    public String toString() {
        return "Lockable CMS Callback";
    }
}
