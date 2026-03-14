/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.os.Message;
import android.support.annotation.NonNull;

/** Runnable interface with one method which should be invoked for transition action. */
public interface ActionConsumer {

    /**
     * Action which should be performed.
     *
     * @param actionProvider is {@link ISmActionProvider} instance to manage device and use CMS
     *     binder.
     * @param msg is {@link Message} which contains parameters for actions like device id.
     */
    boolean run(@NonNull ISmActionProvider actionProvider, @NonNull Message msg);

    /**
     * Revert {@link #run(ISmActionProvider, Message)} action in case if run was unsuccessful.
     *
     * @param actionProvider is {@link ISmActionProvider} instance to manage devices and use CMS
     *     binder.
     * @param msg is {@link Message} which contains parameters for actions like device id.
     */
    default boolean revert(@NonNull ISmActionProvider actionProvider, @NonNull Message msg) {
        return true;
    }
}
