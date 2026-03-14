/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType3Config;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import java.util.Objects;

/**
 * JudgmentProcessorType3 class
 *
 * <p>When the vehicle speed exceeds is greater than 0 (the vehicle speed > 0), the operation is
 * restricted, and thereafter, when the vehicle speed becomes is equal 0 (the vehicle speed = 0) for
 * C seconds, the restriction is canceled. DDControlService gets the value and unit of C from
 * VehicleConfigService.
 */
public final class JudgmentProcessorType3 extends AbstractJudgmentProcessor {
    private int mLastSpeed;
    private final long mMinTimeThresholdSeconds;
    private long mLastNinZeroTimeStamp;

    public JudgmentProcessorType3(JudgmentType3Config config) {
        super(EJudgmentType.Type3);
        Objects.requireNonNull(config, "DDC.JudgmentProcessorType3: JudgmentType3Config is NULL.");
        mMinTimeThresholdSeconds = config.getMinTimeThreshold();
    }

    @Override
    public ERestrictionState processSpeedChange(int speed) {
        mLastSpeed = speed;

        if (0 < mLastSpeed) {
            setRestrictionState(ERestrictionState.RESTRICTED);
        }

        // If speed is unknown ddc should not restrict operation.
        if (mLastSpeed == SPEED_UNKNOWN_VALUE) {
            setRestrictionState(ERestrictionState.NOT_RESTRICTED);
        }

        return getLastRestrictionState();
    }

    @Override
    public ERestrictionState processTimerTickChange(long timeStamp) {
        if (0 == mLastSpeed) {

            int intervalInSeconds = getIntervalInSeconds(mLastNinZeroTimeStamp, timeStamp);

            if (mMinTimeThresholdSeconds <= intervalInSeconds) {
                setRestrictionState(ERestrictionState.NOT_RESTRICTED);
            }

        } else {
            mLastNinZeroTimeStamp = timeStamp;
        }
        return getLastRestrictionState();
    }

    private int getIntervalInSeconds(long firstTimeStamp, long secondTimeStamp) {
        return (int) ((secondTimeStamp - firstTimeStamp) / 1000);
    }
}
