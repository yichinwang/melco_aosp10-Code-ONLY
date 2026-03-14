/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins;

import android.util.Pair;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Default plugin callback for asynchronous operations. Should be base class for custom callbacks
 */
public class PluginCallback extends IResultCallback.Stub {

    private static final Logger mLogger =
            new Logger(PluginCallback.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private Pair<Integer, String> mResult = new Pair<>(ResultCode.RC_ERROR.getCode(), null);
    private Semaphore mLock = new Semaphore(1);
    private AtomicBoolean mWasCalled = new AtomicBoolean();
    /** Create callback */
    public PluginCallback() {
        try {
            mLock.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            mLogger.e("can't create obj of ExtNetPluginCallback", e);
        }
    }

    /**
     * Callback for asynchronous operations. It's used only for notifying result of operation
     *
     * @param code is a result code of operation
     * @param message is a additional message to specify the result
     */
    @Override
    public void onFinish(int code, String message) {
        boolean wasCalled = mWasCalled.getAndSet(true);
        if (!wasCalled) {
            mResult = new Pair<>(code, message);
            mLock.release();
        } else {
            mLogger.e(
                    "Multiple calls of PluginCallback, existing result: "
                            + mResult.first
                            + " "
                            + mResult.second
                            + " attempt to override with: "
                            + code
                            + " "
                            + message);
        }
    }

    /**
     * Get only result Code
     *
     * @return result code {@link ResultCode}
     */
    public int getResultCode() {
        return getResult().first;
    }

    /**
     * Get only message
     *
     * @return message
     */
    public String getResultMessage() {
        return getResult().second;
    }

    private Pair<Integer, String> getResult() {
        synchronized (this) {
            try {
                if (!mLock.tryAcquire(1, 1000, TimeUnit.MILLISECONDS)) {
                    mResult = new Pair<>(ResultCode.RC_ERROR.getCode(), null);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                mResult = new Pair<>(ResultCode.NO_RESPONSE.getCode(), null);
            }
        }
        return mResult;
    }
}
