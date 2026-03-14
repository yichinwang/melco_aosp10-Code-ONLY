package com.mitsubishielectric.ahu.efw.cms.mocks;

import static org.mockito.Mockito.spy;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.cms.statemachine.DeferredActionsHandler;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;

public class CmsStateMachineImpl implements IStateMachine {

    private DeferredActionsHandler mDeferredActionsHandler = spy(new DeferredActionsHandler());

    @Override
    public void requestAction(int deviceId, @NonNull TransitionEvent evt,
            IConnectionManagementServiceCallback callback) {

    }

    @NonNull
    @Override
    public DeferredActionsHandler getDeferredHandler() {
        return mDeferredActionsHandler;
    }
}
