package com.mitsubishielectric.ahu.efw.cms.mocks;


import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class LockableUsbModeCallback extends IUsbModeCallback.Stub {
    public static final UsbModeResponse TIMEOUT_RESULT =
            new UsbModeResponse(Constants.INVALID_DEVICE_ID);

    private final Semaphore mSemaphore = new Semaphore(1);
    private UsbModeResponse mUsbModeResponse;

    public LockableUsbModeCallback() {
        acquire();
    }

    @Override
    public void onFinish(UsbModeResponse usbModeResponse) {
        mUsbModeResponse = usbModeResponse;
        mSemaphore.release();
    }

    /**
     * @param mills is a timeout value in milliseconds to wait for result.
     * @return UsbModeResponse with {@link Constants#INVALID_DEVICE_ID} in case if
     *         {@link #onFinish(UsbModeResponse)} was not called before timeout.
     */
    public UsbModeResponse getResult(int mills) {
        try {
            if (!mSemaphore.tryAcquire(mills, TimeUnit.MILLISECONDS)) {
                mUsbModeResponse = TIMEOUT_RESULT;
            }
        } catch (InterruptedException e) {
            mUsbModeResponse = TIMEOUT_RESULT;
            Thread.currentThread().interrupt();
        }
        return mUsbModeResponse;
    }

    /**
     * {@link #acquire()} must be called before {@link #onFinish(UsbModeResponse)} will be
     * called.
     */
    private void acquire() {
        try {
            mSemaphore.acquire();
        } catch (InterruptedException e) {
            mUsbModeResponse = TIMEOUT_RESULT;
            Thread.currentThread().interrupt();
        }
    }
}
