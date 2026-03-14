/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.os.Message;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;

public class ConditionalActionConsumer implements ActionConsumer {

    private final ActionConsumer mCondition;
    private final ActionConsumer mIfAction;
    private final ActionConsumer mUnlessAction;
    private boolean mConditionResult;

    public ConditionalActionConsumer(
            @NonNull ActionConsumer cond,
            @NonNull ActionConsumer ifAction,
            @Nullable ActionConsumer unlessAction) {
        mCondition = cond;
        mIfAction = ifAction;
        mUnlessAction = unlessAction;
    }

    @Override
    public boolean run(@NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
        boolean result = true;
        mConditionResult = mCondition.run(actionProvider, msg);
        if (mConditionResult) {
            result = mIfAction.run(actionProvider, msg);
        } else {
            if (mUnlessAction != null) {
                result = mUnlessAction.run(actionProvider, msg);
            }
        }
        return result;
    }

    @Override
    public boolean revert(@NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
        boolean result = true;
        if (mConditionResult) {
            result = mIfAction.revert(actionProvider, msg);
        } else {
            if (mUnlessAction != null) {
                result = mUnlessAction.revert(actionProvider, msg);
            }
        }
        return result;
    }
}
