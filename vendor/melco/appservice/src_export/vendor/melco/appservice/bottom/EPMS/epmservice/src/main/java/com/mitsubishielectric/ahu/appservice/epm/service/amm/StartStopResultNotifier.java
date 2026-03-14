/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.SSRN_NOTIFY_START_STATUS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.SSRN_NOTIFY_STOP_STATUS;

import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm.IStartStopTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

/** StartStopStreamResultNotifier class for notifying AMM of results. */
public final class StartStopResultNotifier
        implements IStartStopStreamResultNotifier, IStreamStatusProvider {
    private final Executor mExecutor;
    private final IStartStopTaskCreator mStartStopTaskCreator;
    private AtomicBoolean mIsStreamStarted = new AtomicBoolean(false);

    public StartStopResultNotifier(Executor executor, IStartStopTaskCreator taskCreator) {
        mExecutor =
                Objects.requireNonNull(
                        executor, "EPMS. StartStopResultNotifier: executor should not be null");
        mStartStopTaskCreator =
                Objects.requireNonNull(
                        taskCreator,
                        "EPMS. StartStopResultNotifier: taskCreator should not be null");
    }

    @Override
    public boolean isStarted() {
        return mIsStreamStarted.get();
    }

    public void notifyStartResult(EStartStopStreamResult status) {
        MLog.i(EPMS_FUNCTION_ID, SSRN_NOTIFY_START_STATUS, status.toString());
        mIsStreamStarted.set(status == EStartStopStreamResult.NO_ERROR);
        notifyAmmResult(status);
    }

    public void notifyStopResult(EStartStopStreamResult status) {
        MLog.i(EPMS_FUNCTION_ID, SSRN_NOTIFY_STOP_STATUS, status.toString());
        mIsStreamStarted.set(status != EStartStopStreamResult.NO_ERROR);
        notifyAmmResult(status);
    }

    private void notifyAmmResult(EStartStopStreamResult status) {
        mExecutor.execute(mStartStopTaskCreator.create(status));
    }
}
