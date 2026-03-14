/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.mocks;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class TestCmsCallback extends IConnectionManagementServiceCallback.Stub {
    public static final int TIMEOUT_RESULT = 0xffff0000;

    private final Semaphore mSemaphore = new Semaphore(1);
    private final AtomicInteger mCalls = new AtomicInteger();
    private int mResult = TIMEOUT_RESULT;
    private List<Integer> mResults = new ArrayList<>();

    public TestCmsCallback(int expectedCalls) {
        acquire();
        mCalls.set(expectedCalls);
    }

    @Override
    public void onFinish(int status) {
        mResult = status;
        mResults.add(mResult);
        mCalls.decrementAndGet();
        if (mCalls.get() <= 0) {
            mSemaphore.release();
        }
    }

    public int getResult(int timeoutInMilliseconds) {
        try {
            if (!mSemaphore.tryAcquire(timeoutInMilliseconds, TimeUnit.MILLISECONDS)) {
                mResult = Constants.FAILURE_STATUS;
                mResults.clear();
                mResults.add(mResult);
            }
        } catch (InterruptedException e) {
            mResult = Constants.FAILURE_STATUS;
            mResults.add(mResult);
            Thread.currentThread().interrupt();
        }
        return mResult;
    }

    public List<Integer> getResults(int timeoutInMilliseconds) {
        try {
            if (!mSemaphore.tryAcquire(timeoutInMilliseconds, TimeUnit.MILLISECONDS)) {
                mResult = Constants.FAILURE_STATUS;
                mResults.clear();
                mResults.add(mResult);
            }
        } catch (InterruptedException e) {
            mResult = Constants.FAILURE_STATUS;
            mResults.add(mResult);
            Thread.currentThread().interrupt();
        }
        return mResults;
    }

    private void acquire() {
        try {
            mSemaphore.acquire();
        } catch (InterruptedException e) {
            mResult = Constants.FAILURE_STATUS;
            mResults.add(mResult);
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public String toString() {
        return "Lockable CMS Callback";
    }
}
