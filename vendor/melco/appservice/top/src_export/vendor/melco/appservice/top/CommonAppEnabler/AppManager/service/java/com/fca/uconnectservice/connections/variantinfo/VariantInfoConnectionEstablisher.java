/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections.variantinfo;

import com.fca.uconnect.managers.IVariantInfo;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.Objects;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Serves for establishing connection with the VariantInfoService.
 * The connection is considered established
 * if the correct TBMPresent value was received or
 * maximum count of retries was reached.
 * Valid TBMPresent value is all that is not equal to
 * {@link com.fca.uconnect.managers.IVariantInfo#IVariantInfo.VALUE_STATE_SNA}
 */
public class VariantInfoConnectionEstablisher {

    /** Maximum count of repeats to establish the connection. */
    private static final int MAX_REPEATS = 30;

    /** An interval between repeats in milliseconds. */
    private static final long REPEAT_ITERVAL_MS = 1000;

    /** An executor for performing repeats. */
    private ScheduledThreadPoolExecutor mRepeater;

    /** A handler for executor's task. */
    private ScheduledFuture<?> mRepeaterTaskHandler;

    /** An object for access the VarionInfoService. */
    private VarianInfoManager mManager = VarianInfoManager.getInstance();

    /** An actual count of repeats. */
    private int mRepeatsCount = 0;

    private volatile boolean mStopRequested;

    /** A task that will be scheduled by the repeater. */
    private Runnable mRepeaterTask = new Runnable() {

        /**
         * Finalizes an execution of the repeater task.
         * Saves incoming tbmPresentValue, sets VariantInfo connection
         * state to true, and calls {@link com.fca.uconnectservice.connections.AppManagerLoader#launch}
         * @param tbmPresentValue TBMPresent value to be saved in VariantInfoManager.
         */
        private void finish(int tbmPresentValue) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_VI_FINISH);
            mRepeaterTaskHandler.cancel(true);
            mRepeater.shutdown();
            mManager.setCachedTBMPresent(tbmPresentValue);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_VI_FINISH_TBM_PRESENT_VAL,
                    tbmPresentValue);
            AppManagerLoader.getInstance().launch();
        }

        /**
         * The main repeater's function.
         * Obtains the value of TBMPresent and if it is valid,
         * then calls {@link #finish(int)}.
         * Calls {@link #finish(int)} if maximum repeats count
         * was reached.
         */
        @Override
        public void run() {
            if (mStopRequested) {
                mStopRequested = false;
                mRepeaterTaskHandler.cancel(true);
                mRepeater.shutdown();
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_VI_STOPPED);
                return;
            }

            int tbmPresent = mManager.getTBMPresentAvoidingCache();
            if (tbmPresent == IVariantInfo.VALUE_STATE_SNA) {
                mRepeatsCount++;
                if (mRepeatsCount == MAX_REPEATS) {
                    MLog.i(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_VI_MAX_REPEATS);
                    finish(tbmPresent);
                }
            } else {
                finish(tbmPresent);
            }
        }

    };

    /**
     * Schedules the repeater whith initial delay of {@link #REPEAT_ITERVAL_MS}
     * and interval delay of {@link #REPEAT_ITERVAL_MS}.
     */
    void start() {
        MLog.i(AppManagerServiceLog.FUNC_ID,
                AppManagerServiceLog.LOG_ID_VI_START);
        mRepeater = new ScheduledThreadPoolExecutor(1);
        mRepeaterTaskHandler =
                mRepeater.scheduleWithFixedDelay(mRepeaterTask,
                        REPEAT_ITERVAL_MS, REPEAT_ITERVAL_MS,
                        TimeUnit.MILLISECONDS);
    }

    /**
     * Stops the execution of the repeater's task
     * without finalizing it (see finsh() in {@link #mRepeaterTask}).
     * Blocks the execution if {@link #run()} was called before.
     */
    void stop() {
        if (mRepeater != null) {
            mStopRequested = true;
            try {
                mRepeater.awaitTermination(REPEAT_ITERVAL_MS * 2, TimeUnit.MILLISECONDS);
                mRepeater = null;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_VI_AWAIT_INTERRUPTED,
                        Objects.toString(e.getMessage()));
            }
        }
    }

}
