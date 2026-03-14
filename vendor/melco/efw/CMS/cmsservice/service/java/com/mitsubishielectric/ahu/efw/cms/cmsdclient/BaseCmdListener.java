/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/** Base abstract class for command response listeners. */
public abstract class BaseCmdListener implements ICmsdSocketListener {

    /** Synchronization semaphore. */
    private final Semaphore mSemaphore;

    /** Received socket message. */
    private CmsSocketMessage mReceivedMessage;

    /** Creates new semaphore and acquires it. */
    // there is no another way to achieve needed functionality
    @SuppressWarnings("squid:S899")
    public BaseCmdListener() {
        mSemaphore = new Semaphore(1);
        mSemaphore.tryAcquire();
    }

    /** {@link ICmsdSocketListener#handleMessage(CmsSocketMessage)} */
    @Override
    public void handleMessage(@NonNull CmsSocketMessage receivedMessage) {
        mReceivedMessage = receivedMessage;
        mSemaphore.release();
    }

    /**
     * Waits message handling for passed timeout.
     *
     * @param timeout - time of response waiting in milliseconds
     * @return raw byte[] socket message payload
     */
    @NonNull
    protected byte[] getRawMessage(int timeout) {
        byte[] payload = new byte[0];
        try {
            if (mSemaphore.tryAcquire(timeout, TimeUnit.MILLISECONDS) && mReceivedMessage != null) {
                payload = mReceivedMessage.getPayload();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return payload;
    }
}
