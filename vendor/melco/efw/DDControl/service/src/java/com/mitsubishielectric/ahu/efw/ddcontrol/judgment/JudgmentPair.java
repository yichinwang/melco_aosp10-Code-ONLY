/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger.IJudgmentDecisionLogger;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorInterface;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

public final class JudgmentPair {
    private final Judgment mJudgment;
    private final JudgmentProcessorInterface mProcessor;

    public JudgmentPair(
            JudgmentProcessorInterface processor,
            JudgmentSubscription listener,
            IJudgmentDecisionLogger judgmentDecisionLogger) {
        this.mProcessor = processor;
        this.mJudgment =
                new Judgment(listener, processor.getJudgmentType(), judgmentDecisionLogger);
    }

    public void processParkingState(EParkingState parkingState) {
        ERestrictionState state = mProcessor.processParkingStateChange(parkingState);
        mJudgment.updateState(state);
    }

    public void processSpeedChange(int speed) {
        ERestrictionState state = mProcessor.processSpeedChange(speed);
        mJudgment.updateState(state);
    }

    public void processTimerTick(long ticks) {
        ERestrictionState state = mProcessor.processTimerTickChange(ticks);
        mJudgment.updateState(state);
    }

    public void updateJudgmentState(ERestrictionState state) {
        mJudgment.updateState(state);
    }

    public ERestrictionState getJudgmentState() {
        return mJudgment.getState();
    }

    public void setJudgmentDisabled(boolean disable) {
        mJudgment.setDisabled(disable);
    }
}
