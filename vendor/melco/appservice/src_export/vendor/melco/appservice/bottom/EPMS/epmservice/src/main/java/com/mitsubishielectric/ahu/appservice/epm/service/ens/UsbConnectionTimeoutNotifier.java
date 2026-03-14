/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens.IEnsEventTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.timer.ITimerEventListener;
import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * Submits a UsbConnectionTimeoutNotificationTask to a task executor once received onTimeout event.
 */
public class UsbConnectionTimeoutNotifier implements ITimerEventListener {
    private final IEnsEventTaskCreator mEnsEventTaskCreator;
    private final Executor mExecutor;

    public UsbConnectionTimeoutNotifier(
            IEnsEventTaskCreator ensEventTaskCreator, Executor executor) {
        mEnsEventTaskCreator =
                Objects.requireNonNull(
                        ensEventTaskCreator,
                        "EPMS. UsbConnectionTimeoutNotifier: EnsEventTaskCreator must not be null");
        mExecutor =
                Objects.requireNonNull(
                        executor, "EPMS. UsbConnectionTimeoutNotifier: Executor must not be null");
    }

    @Override
    public void onTimeout() {
        mExecutor.execute(mEnsEventTaskCreator.createUsbConnectionTimeoutNotificationTask());
    }
}
