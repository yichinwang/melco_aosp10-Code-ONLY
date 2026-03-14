/*
 * COPYRIGHT (c) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.utils;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.REQUEST_QUEUE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.RequestQueueEnum.ADD;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.RequestQueueEnum.GET_CURRENT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.RequestQueueEnum.GET_CURRENT_UNSAFE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.RequestQueueEnum.PROCESS_REQUEST_IF_NOT_BUSY;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import java.util.LinkedList;

/** Manages requests */
public class RequestQueue<T extends IRequestQueueItem> {

    private static final LogdogCMS mLog = new LogdogCMSImpl(REQUEST_QUEUE);
    /** Queue for the requests */
    private final LinkedList<T> mQueue = new LinkedList<>();

    private final Object mBusyObject = new Object();
    private final RequestFinisher mRequestFinisher = new RequestFinisher();
    /** Flag is true if request is in process */
    private boolean mBusy = false;

    /**
     * Adds new {@link T} to the queue
     *
     * @param request request to add
     */
    public void add(@NonNull T request) {
        mLog.m(ADD, request);
        synchronized (mQueue) {
            mQueue.add(request);
        }
    }

    /**
     * Gets first element from the queue. Thread-unsafe operation
     *
     * @return {@link T} if it exist, otherwise - null.
     */
    @Nullable
    public T getCurrentUnsafe() {
        mLog.m(GET_CURRENT_UNSAFE);
        T result = null;

        if (!mQueue.isEmpty()) {
            result = mQueue.getFirst();
        }

        mLog.i(GET_CURRENT_UNSAFE, result);
        return result;
    }

    /**
     * Gets first element from the queue.
     *
     * @return {@link T} if it exist, otherwise - null.
     */
    @Nullable
    public T getCurrent() {
        mLog.m(GET_CURRENT);
        T result = null;

        synchronized (mQueue) {
            if (!mQueue.isEmpty()) {
                result = mQueue.getFirst();
            }
        }

        mLog.i(GET_CURRENT, result);
        return result;
    }

    /** Runs next request from the queue if queue is not empty and not busy. */
    public void processRequestIfNotBusy() {
        mLog.m(PROCESS_REQUEST_IF_NOT_BUSY);

        synchronized (mBusyObject) {
            if (!mBusy) {
                T request = getCurrent();
                if (request != null) {
                    mBusy = true;
                    request.processRequest(mRequestFinisher);
                }
            }
        }
    }

    private final class RequestFinisher extends IConnectionManagementServiceCallback.Stub {

        @Override
        public void onFinish(int response) {
            synchronized (mQueue) {
                mQueue.removeFirst().onFinish(response);
            }
            T request = getCurrent();
            if (request != null) {
                request.processRequest(this);
            } else {
                synchronized (mBusyObject) {
                    mBusy = false;
                }
            }
        }
    }
}
