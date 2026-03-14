/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;

public final class TimerController implements ICommonAppEnablerTimerStartTrigger,
        ICallActionTimerStartTrigger,
        ITimerCancelTrigger {

    private OneTimeTimer mProvisioningTrueTimer;
    private OneTimeTimer mCallActionStartTimer;
    private OneTimeTimer mCallActionCancelTimer;
    private OneTimeTimer mCallActionDialingTimer;
    private OneTimeTimer mCallActionTerminateTimer;
    private OneTimeTimer mCallActionMakeTimer;

    public TimerController(ScheduledThreadPoolExecutor executor,
                           SendSnaAction sendSnaAction,
                           TimerProperties provisioningTrueTimer,
                           TimerProperties callActionStartTimer,
                           TimerProperties callActionCancelTimer,
                           TimerProperties callActionDialingTimer,
                           TimerProperties callActionTerminateTimer,
                           TimerProperties callActionMakeTimer) {

        Objects.requireNonNull(executor, "ScheduledThreadPoolExecutor is null");
        Objects.requireNonNull(sendSnaAction, "SendSnaAction is null");

        if (provisioningTrueTimer != null) {
            mProvisioningTrueTimer = new OneTimeTimer(executor)
                    .execute(sendSnaAction)
                    .after(provisioningTrueTimer.period(), provisioningTrueTimer.timeUnit());
        }

        if (callActionStartTimer != null) {
            mCallActionStartTimer = new OneTimeTimer(executor)
                    .execute(sendSnaAction)
                    .after(callActionStartTimer.period(), callActionStartTimer.timeUnit());
        }

        if (callActionCancelTimer != null) {
            mCallActionCancelTimer = new OneTimeTimer(executor)
                    .execute(sendSnaAction)
                    .after(callActionCancelTimer.period(), callActionCancelTimer.timeUnit());
        }

        if (callActionDialingTimer != null) {
            mCallActionDialingTimer = new OneTimeTimer(executor)
                    .execute(sendSnaAction)
                    .after(callActionDialingTimer.period(), callActionDialingTimer.timeUnit());
        }

        if (callActionTerminateTimer != null) {
            mCallActionTerminateTimer = new OneTimeTimer(executor)
                    .execute(sendSnaAction)
                    .after(callActionTerminateTimer.period(), callActionTerminateTimer.timeUnit());
        }

        if (callActionMakeTimer != null) {
            mCallActionMakeTimer = new OneTimeTimer(executor)
                    .execute(sendSnaAction)
                    .after(callActionMakeTimer.period(), callActionMakeTimer.timeUnit());
        }
    }

    // Start triggers are following
    @Override
    public void onProvisioningTrue() {
        if (mCallActionMakeTimer != null) {
            mCallActionMakeTimer.cancel();
        }

        if (mProvisioningTrueTimer != null) {
            mProvisioningTrueTimer.start();
        }
    }

    @Override
    public void onCallActionDialing() {
        if (mCallActionDialingTimer != null) {
            mCallActionDialingTimer.start();
        }
    }

    @Override
    public void onCallActionMake() {
        if (mCallActionMakeTimer != null) {
            mCallActionMakeTimer.start();
        }
    }

    @Override
    public void onCallActionStart() {
        if (mCallActionStartTimer != null) {
            mCallActionStartTimer.start();
        }
    }

    @Override
    public void onCallActionCancel() {
        if (mCallActionCancelTimer != null) {
            mCallActionCancelTimer.start();
        }
    }

    @Override
    public void onCallActionTerminate() {
        if (mCallActionTerminateTimer != null) {
            mCallActionTerminateTimer.start();
        }
    }

    // Cancel triggers are following
    @Override
    public void onCallStatusLoading() {
        if (mProvisioningTrueTimer != null) {
            mProvisioningTrueTimer.cancel();
        }
    }

    @Override
    public void onCallStatusDialing() {
        if (mCallActionStartTimer != null) {
            mCallActionStartTimer.cancel();
        }
    }

    @Override
    public void onCallStatusEnded() {
        if (mCallActionCancelTimer != null) {
            mCallActionCancelTimer.cancel();
        }
    }

    @Override
    public void onCallStatusEstablished() {
        if (mCallActionDialingTimer != null) {
            mCallActionDialingTimer.cancel();
        }
    }

    @Override
    public void onCallStatusIdle() {
        if (mCallActionTerminateTimer != null) {
            mCallActionTerminateTimer.cancel();
        }
    }
}
