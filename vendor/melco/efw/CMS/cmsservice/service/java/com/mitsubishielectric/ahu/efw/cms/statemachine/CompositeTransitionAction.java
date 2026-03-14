/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.os.Message;
import android.support.annotation.NonNull;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/** Composite transition action to combine some ordered actions. */
public class CompositeTransitionAction implements ActionConsumer {

    /** List of transition actions. */
    private final List<ActionConsumer> mActions;

    private final LinkedList<ActionConsumer> mDoneActions;

    public CompositeTransitionAction(@NonNull List<ActionConsumer> actions) {
        mActions = new ArrayList<>(actions);
        mDoneActions = new LinkedList<>();
    }

    /**
     * Run action from list one by one. If one of actions returns <code>false</code> then execution
     * will be stopped with <code>false</code> result.
     *
     * @return <code>true</code> if all action will be done successfully.
     * @see {@link ActionConsumer#run(ISmActionProvider, Message)}
     */
    @Override
    public boolean run(@NonNull ISmActionProvider smDeviceManager, @NonNull Message msg) {
        boolean result = true;
        for (ActionConsumer action : mActions) {
            if (!action.run(smDeviceManager, msg)) {
                result = false;
                break;
            }
            mDoneActions.addFirst(action);
        }
        return result;
    }

    /**
     * Revert actions which were done in #run actions. If one of actions returns <code>false</code>
     * then execution won't be stopped.
     *
     * @return <code>true</code> if all action will be done successfully.
     * @see {@link ActionConsumer#run(ISmActionProvider, Message)}
     */
    @Override
    public boolean revert(@NonNull ISmActionProvider deviceManager, @NonNull Message msg) {
        boolean result = true;
        for (ActionConsumer action : mDoneActions) {
            if (!action.revert(deviceManager, msg)) {
                result = false;
            }
        }
        return result;
    }

    /** Unwrap composite action to simple action if list contains only one action. */
    @NonNull
    public ActionConsumer reduce() {
        return mActions.size() == 1 ? mActions.get(0) : this;
    }
}
