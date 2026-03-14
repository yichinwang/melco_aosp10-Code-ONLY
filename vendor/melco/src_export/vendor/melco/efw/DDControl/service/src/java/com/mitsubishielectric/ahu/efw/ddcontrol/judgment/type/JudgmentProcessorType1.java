/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

/**
 * JudgmentProcessorType1 class represent logic for judgment Type 1
 *
 * <p>Type 1: The operation is restricted in the non-parking state, and the restriction is released
 * in the case of the parking state.
 */
public class JudgmentProcessorType1 extends AbstractJudgmentProcessor {
    public JudgmentProcessorType1() {
        super(EJudgmentType.Type1);
    }

    @Override
    public ERestrictionState processParkingStateChange(EParkingState parkingState) {
        if (parkingState == EParkingState.PARKING_STATE_ON) {
            setRestrictionState(ERestrictionState.NOT_RESTRICTED);
        } else if (parkingState == EParkingState.PARKING_STATE_OFF) {
            setRestrictionState(ERestrictionState.RESTRICTED);
        }

        return getLastRestrictionState();
    }
}
