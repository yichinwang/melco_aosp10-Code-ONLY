/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.utils;

import android.annotation.SuppressLint;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class OperationsQueue {
    /**
     * The single threaded executor to run all operations in a queue.
     */
    private final ExecutorService mQueue;

    private OperationsQueue() {
        mQueue = Executors.newSingleThreadExecutor();
    }

    public static OperationsQueue getInstance() {
        return InstanceHolder.sInstance;
    }

    public ExecutorService getQueueExecutor() {
        return mQueue;
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final OperationsQueue sInstance = new OperationsQueue();
    }
}
