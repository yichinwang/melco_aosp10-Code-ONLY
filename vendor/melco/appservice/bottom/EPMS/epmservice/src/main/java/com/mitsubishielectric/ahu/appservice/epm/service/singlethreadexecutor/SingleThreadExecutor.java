/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.singlethreadexecutor;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMS_STE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.logException;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * An extension of ThreadPoolExecutor which is supposed to log all possible exceptions which may
 * happen while executing some simple task.
 */
public final class SingleThreadExecutor extends ThreadPoolExecutor {
    public SingleThreadExecutor() {
        super(1, 1, 1, TimeUnit.SECONDS, new LinkedBlockingQueue<>(Integer.MAX_VALUE));
    }

    @Override
    protected void afterExecute(Runnable r, Throwable t) {
        super.afterExecute(r, t);

        if (t != null) {
            logException(EPMS_STE_EXCEPTION, t);
        }
    }
}
