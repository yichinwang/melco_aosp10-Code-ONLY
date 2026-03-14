/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

import java.util.HashMap;
import java.util.Map;

/** IsmStateFactory - contains map of creators for IsmStateMachine's states. */
public class IsmStateFactory implements IIsmStateFactory {
    private final Map<Class<? extends IIsmFsmState>, IStateCreator> mCreatorMap = new HashMap<>();

    @Override
    public IIsmFsmState getState(
            Class<? extends IIsmFsmState> stateClass, IIsmStateMachine stateMachine) {
        if (!mCreatorMap.containsKey(stateClass)) {
            throw new IllegalArgumentException(
                    "ISM. IsmStateFactory. "
                            + "No creator for state : "
                            + stateClass.getSimpleName());
        }
        return mCreatorMap.get(stateClass).create(stateMachine);
    }

    public void addCreator(Class<? extends IIsmFsmState> stateClass, IStateCreator stateCreator) {
        mCreatorMap.put(stateClass, stateCreator);
    }
}
