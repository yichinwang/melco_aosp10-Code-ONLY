/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

public abstract class AbstractJudgmentProcessor implements JudgmentProcessorInterface {
    private final EJudgmentType mType;
    protected ERestrictionState mLastRestrictionState = ERestrictionState.NOT_RESTRICTED;

    protected AbstractJudgmentProcessor(EJudgmentType type) {
        mType = type;
    }

    protected ERestrictionState getLastRestrictionState() {
        return mLastRestrictionState;
    }

    protected void setRestrictionState(ERestrictionState restrictionState) {
        mLastRestrictionState = restrictionState;
    }

    @Override
    public EJudgmentType getJudgmentType() {
        return mType;
    }

    /**
     * Some Judgment types don't use current car speed for judging, but by design they must return
     * restriction state on this method call
     *
     * @param speed unused
     * @return last restriction state
     */
    @Override
    public ERestrictionState processSpeedChange(int speed) {
        return mLastRestrictionState;
    }

    /**
     * Some Judgment types don't use current parking state for judging, but by design they must
     * return restriction state on this method call
     *
     * @param parkingState unused
     * @return last restriction state
     */
    @Override
    public ERestrictionState processParkingStateChange(EParkingState parkingState) {
        return mLastRestrictionState;
    }

    /**
     * Some Judgment types don't use any time stamps for judging, but by design they must return
     * restriction state on this method call
     *
     * @param timeStamp unused
     * @return last restriction state
     */
    @Override
    public ERestrictionState processTimerTickChange(long timeStamp) {
        return mLastRestrictionState;
    }
}
