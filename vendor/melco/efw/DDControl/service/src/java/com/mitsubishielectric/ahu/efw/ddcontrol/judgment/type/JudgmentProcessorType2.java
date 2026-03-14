/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType2Config;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import java.util.Objects;

/**
 * JudgmentProcessorType2 class represent logic for judgment Type 2
 *
 * <p>Type 2: When the parking state described in Type 1 and the state in which the vehicle speed is
 * less than A or equal to A (the vehicle speed <= A) continues for B seconds, the restriction is
 * canceled. In addition, we restrict when the same condition is not satisfied.
 */
public final class JudgmentProcessorType2 extends AbstractJudgmentProcessor {

    private int mMaxSpeedThreshold;
    private int mMinTimeThreshold;
    private EParkingState mLastParkingState = EParkingState.PARKING_STATE_ON;
    private long mTimeStampSpeedIsLowerThanMax = Long.MIN_VALUE;
    private long mLastTimeStamp = 0;
    private int mLastSpeed = 0;

    public JudgmentProcessorType2(JudgmentType2Config config) {
        super(EJudgmentType.Type2);
        Objects.requireNonNull(config, "DDC. JudgmentProcessorType2: JudgmentType2Config is NULL.");
        mMaxSpeedThreshold = config.getMaximumSpeedThreshold();
        mMinTimeThreshold = config.getMinTimeThreshold();
    }

    @Override
    public ERestrictionState processSpeedChange(int speed) {
        mLastSpeed = speed;
        if (speed > mMaxSpeedThreshold) {
            mTimeStampSpeedIsLowerThanMax = mLastTimeStamp;
        }
        return getRestrictionResult(speed, mLastParkingState, mLastTimeStamp);
    }

    @Override
    public ERestrictionState processParkingStateChange(EParkingState parkingState) {
        mLastParkingState = parkingState;
        return getRestrictionResult(mLastSpeed, parkingState, mLastTimeStamp);
    }

    @Override
    public ERestrictionState processTimerTickChange(long timeStamp) {
        mLastTimeStamp = timeStamp;
        if (mLastSpeed > mMaxSpeedThreshold) {
            mTimeStampSpeedIsLowerThanMax = timeStamp;
        }
        return getRestrictionResult(mLastSpeed, mLastParkingState, timeStamp);
    }

    private ERestrictionState getRestrictionResult(
            int speed, EParkingState parkingState, long timeStamp) {
        // DDC should not restrict operation when it receives SPEED_UNKNOWN_VALUE
        if (mLastSpeed == SPEED_UNKNOWN_VALUE) {
            return ERestrictionState.NOT_RESTRICTED;
        }

        if (parkingState == EParkingState.PARKING_STATE_OFF) {
            return ERestrictionState.RESTRICTED;
        }
        if (speed > mMaxSpeedThreshold) {
            return ERestrictionState.RESTRICTED;
        }
        if (getIntervalInSeconds(mTimeStampSpeedIsLowerThanMax, timeStamp) < mMinTimeThreshold) {
            return ERestrictionState.RESTRICTED;
        }
        return ERestrictionState.NOT_RESTRICTED;
    }

    private int getIntervalInSeconds(long firstTimeStamp, long secondTimeStamp) {
        return (int) ((secondTimeStamp - firstTimeStamp) / 1000);
    }
}
