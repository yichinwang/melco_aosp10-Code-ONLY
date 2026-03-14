/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.common;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 05.05.20
 */

public class OperationsQueue {

    /**
     * The single threaded executor to run all operations in a queue.
     */
    private ExecutorService mQueue;

    public OperationsQueue() {
        mQueue = Executors.newSingleThreadExecutor();
    }

    public ExecutorService getQueueExecutor() {
        return mQueue;
    }
}
