/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import java.util.HashMap;
import java.util.Map;

/** EpmsStateFactory - contains map of creators for EpmsStateMachine's states. */
public final class EpmsStateFactory implements IEpmsStateFactory {
    private final Map<Class<? extends IEpmsState>, IStateCreator> mCreatorMap = new HashMap<>();

    @Override
    public IEpmsState getState(
            Class<? extends IEpmsState> stateClass, IEpmsStateMachine stateMachine) {
        if (!mCreatorMap.containsKey(stateClass)) {
            throw new IllegalArgumentException(
                    "No creator for state " + stateClass.getSimpleName());
        }

        return mCreatorMap.get(stateClass).create(stateMachine);
    }

    public void addCreator(Class<? extends IEpmsState> stateClass, IStateCreator stateCreator) {
        mCreatorMap.put(stateClass, stateCreator);
    }
}
