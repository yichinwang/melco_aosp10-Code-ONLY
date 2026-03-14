/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.JUDGMENT_CHANGED_FOR;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger.IJudgmentDecisionLogger;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * Judgment.
 *
 * <p>Java class which provides access to judgment data through given listener
 */
public final class Judgment {
    private final JudgmentStateChangeListener mListener;
    private ERestrictionState mState = ERestrictionState.NOT_RESTRICTED;
    private final EJudgmentType mJudgmentType;
    private boolean mIsDisabled = false;
    private final IJudgmentDecisionLogger mJudgmentDecisionLogger;

    public Judgment(
            JudgmentStateChangeListener listener,
            EJudgmentType judgmentType,
            IJudgmentDecisionLogger judgmentDecisionLogger) {
        mListener =
                Objects.requireNonNull(
                        listener, "JudgmentStateChangeListener" + " parameter is null");
        mJudgmentType = Objects.requireNonNull(judgmentType, "EJudgmentType parameter is null");
        mJudgmentDecisionLogger =
                Objects.requireNonNull(
                        judgmentDecisionLogger, "IJudgmentDecisionLogger parameter is null");
    }

    /**
     * Provide state (restriction of one judgment type) from given listener
     *
     * @return enum - restricted and no restricted
     */
    public ERestrictionState getState() {
        if (mIsDisabled) {
            return ERestrictionState.NOT_RESTRICTED;
        } else {
            return mState;
        }
    }

    /**
     * Provides possibility of temporary disabling restrictions, while still saving restriction
     * value obtained during disable time
     *
     * @param isDisabled: toggles restriction disabled
     */
    public void setDisabled(boolean isDisabled) {
        if (isDisabled == mIsDisabled) {
            return;
        }
        mIsDisabled = isDisabled;

        if (isDisabled) {
            /*  If ddc disable request comes,
            we should notify all subscribers with restriction = NOT_RESTRICTED */
            if (!ERestrictionState.NOT_RESTRICTED.equals(mState)) {
                mListener.onStateChanged(mJudgmentType, ERestrictionState.NOT_RESTRICTED);
                mJudgmentDecisionLogger.onRestrictionChangeUponDisableChanged(
                        mJudgmentType, ERestrictionState.NOT_RESTRICTED, mIsDisabled);
            }
        } else {
            /*  After DDC restrictions where enabled DDC should notify subscribers if
            restriction is On */
            if (ERestrictionState.RESTRICTED.equals(mState)) {
                mListener.onStateChanged(mJudgmentType, ERestrictionState.RESTRICTED);
                mJudgmentDecisionLogger.onRestrictionChangeUponDisableChanged(
                        mJudgmentType, ERestrictionState.RESTRICTED, mIsDisabled);
            }
        }
    }

    /**
     * Update state to listener
     *
     * @param state - restriction state update. To be checked
     */
    public void updateState(ERestrictionState state) {
        if (state.equals(mState)) {
            return;
        }
        mState = state;
        if (!mIsDisabled) {
            MLog.i(
                    DDC_SRV_FUNCTION_ID,
                    JUDGMENT_CHANGED_FOR,
                    mJudgmentType.toString() + " to " + mState.toString());
            mJudgmentDecisionLogger.onRestrictionChanged(mJudgmentType, mState);
            mListener.onStateChanged(mJudgmentType, state);
        }
    }
}
