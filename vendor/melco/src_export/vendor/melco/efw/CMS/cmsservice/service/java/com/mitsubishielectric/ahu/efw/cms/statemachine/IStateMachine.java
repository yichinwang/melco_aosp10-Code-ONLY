/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

/** Interface for ConnectionManager's StateMachine component */
public interface IStateMachine {

    /**
     * Request action via state transition table. Each device is already in some state. So here
     * should be passed event and callback to get result of the operation. requestAction is an
     * asynchronous operation so result will be returned via {@link
     * IConnectionManagementServiceCallback#onFinish(int)}
     *
     * @param deviceId is a device id in device manager
     * @param evt is a {@link TransitionEvent}
     * @param callback to return result of the operation.
     */
    void requestAction(
            int deviceId,
            @NonNull TransitionEvent evt,
            @Nullable IConnectionManagementServiceCallback callback);

    @NonNull
    DeferredActionsHandler getDeferredHandler();
}
