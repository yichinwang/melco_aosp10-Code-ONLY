package com.mitsubishielectric.ahu.efw.cms.statemachine;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeferActionConsumerEnum.REVERT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeferActionConsumerEnum.RUN;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.DEFER_ACTION_CONSUMER;

import android.os.Message;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;

public class DeferActionConsumer implements ActionConsumer {
    private static final LogdogCMS mLog = new LogdogCMSImpl(DEFER_ACTION_CONSUMER);
    private final ActionConsumer mDeferAction;

    public DeferActionConsumer(@NonNull ActionConsumer deferAction) {
        mDeferAction = deferAction;
    }

    @Override
    public boolean run(@NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
        // Defer action should be called only during rollback
        mLog.m(RUN);
        return true;
    }

    @Override
    public boolean revert(@NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
        mLog.m(REVERT);
        return mDeferAction.run(actionProvider, msg);
    }
}
