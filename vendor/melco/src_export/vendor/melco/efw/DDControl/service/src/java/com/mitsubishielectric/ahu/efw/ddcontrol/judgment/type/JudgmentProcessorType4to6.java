/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType4to6Config;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import java.util.Objects;

/**
 * JudgmentProcessorType4to6 class represent logic for judgment Type 4, Type 5 and Type 6
 *
 * <p>When the vehicle speed is greater than D or equal to D (the vehicle speed >= D), the operation
 * is restricted, and thereafter, when the vehicle speed is less (the vehicle speed < E), the
 * restriction is canceled.
 */
public class JudgmentProcessorType4to6 extends AbstractJudgmentProcessor {
    private final int mRestrictionMaxSpeed;
    private final int mRestrictionCancellationSpeed;

    public JudgmentProcessorType4to6(EJudgmentType mType, JudgmentType4to6Config config) {
        super(
                Objects.requireNonNull(
                        mType, "DDC. JudgmentProcessorType4to6: EJudgmentType is " + "NULL."));

        Objects.requireNonNull(
                config, "DDC. JudgmentProcessorType4to6: JudgmentType4to6Config" + " is NULL");

        mRestrictionMaxSpeed = config.getRestrictionMaxSpeed();
        mRestrictionCancellationSpeed = config.getRestrictionCancellationSpeed();
    }

    @Override
    public ERestrictionState processSpeedChange(int speed) {
        // If speed is unknown ddc should not restrict operation.
        if (speed == SPEED_UNKNOWN_VALUE) {
            setRestrictionState(ERestrictionState.NOT_RESTRICTED);
            return getLastRestrictionState();
        }

        if (speed > mRestrictionMaxSpeed) {
            setRestrictionState(ERestrictionState.RESTRICTED);
        }
        if (speed <= mRestrictionCancellationSpeed) {
            setRestrictionState(ERestrictionState.NOT_RESTRICTED);
        }

        return getLastRestrictionState();
    }
}
