package com.mitsubishielectric.ahu.efw.cms.btmanager;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class LockableCallback extends IConnectionManagementServiceCallback.Stub {

    public static final int TIMEOUT_RESULT = 0xffff0000;

    private final Semaphore mSemaphore = new Semaphore(1);
    private int mResult = TIMEOUT_RESULT;

    public LockableCallback() {
        acquire();
    }

    @Override
    public void onFinish(int status) throws RemoteException {
        mResult = status;
        mSemaphore.release();
    }

    public int getResult(int timeoutInSeconds) {
        try {
            if (!mSemaphore.tryAcquire(timeoutInSeconds, TimeUnit.SECONDS)) {
                mResult = Constants.FAILURE_STATUS;
            }
        } catch (InterruptedException e) {
            mResult = Constants.FAILURE_STATUS;
            Thread.currentThread().interrupt();
        }
        return mResult;
    }

    private void acquire() {
        try {
            mSemaphore.acquire();
        } catch (InterruptedException e) {
            mResult = Constants.FAILURE_STATUS;
            Thread.currentThread().interrupt();
        }
    }
}
