/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.OTT_ALREADY_STARTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.OTT_CANCELING_TIMER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.OTT_STARTING_TIMER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.OTT_TIMER_EXPIRED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.OTT_TIMER_NOT_STARTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

public final class OneTimeTimer implements IOneTimeTimer {
    private final int TIMER_ID = this.hashCode();

    private Runnable mFinishHandler;

    private long mTimerPeriod;
    private TimeUnit mTimeUnit;

    private final ScheduledThreadPoolExecutor mExecutor;
    private ScheduledFuture mFuture;

    public OneTimeTimer(ScheduledThreadPoolExecutor executor) {
        mExecutor = Objects.requireNonNull(executor, "ScheduledThreadPoolExecutor is null");
    }

    public OneTimeTimer execute(Runnable finishHandler) {
        mFinishHandler = Objects.requireNonNull(finishHandler, "FinishHandler is null");
        return this;
    }

    public OneTimeTimer after(long period, TimeUnit timeUnit) {
        mTimerPeriod = period;
        mTimeUnit = timeUnit;
        return this;
    }

    @Override
    public void start() {
        if(mFuture == null) {
            MLog.i(TBM_FUNCTION_ID, OTT_STARTING_TIMER,
                    TIMER_ID, (int)mTimerPeriod, mTimeUnit.toString());

            mFuture = mExecutor.schedule(this::finishHandlerWrapper, mTimerPeriod, mTimeUnit);
        } else {
            MLog.w(TBM_FUNCTION_ID, OTT_ALREADY_STARTED, TIMER_ID);
        }
    }

    @Override
    public void cancel() {
        if(mFuture != null) {
            MLog.i(TBM_FUNCTION_ID, OTT_CANCELING_TIMER, TIMER_ID);
            mFuture.cancel(false);
            mFuture = null;
        } else {
            MLog.w(TBM_FUNCTION_ID, OTT_TIMER_NOT_STARTED, TIMER_ID);
        }
    }

    private void finishHandlerWrapper() {
        MLog.i(TBM_FUNCTION_ID, OTT_TIMER_EXPIRED, TIMER_ID);
        mFinishHandler.run();
        mFuture = null;
    }
}
