/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;

import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentType7Config;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import java.util.Objects;

/**
 * JudgmentProcessorType7 class
 *
 * <p>When the non-parking state described in Type 1 and the vehicle speed is greater than F or
 * equal to F (the vehicle speed >= F), the operation is restricted. When the parking state
 * described in Type 1 or the vehicle speed is less than G (the vehicle speed < G), the restriction
 * is canceled.
 */
public final class JudgmentProcessorType7 extends AbstractJudgmentProcessor {
    private int mLastSpeed = 0;
    private EParkingState mLastParkingState = EParkingState.PARKING_STATE_ON;
    private final int mRestrictionMaxSpeed;
    private final int mRestrictionCancellationSpeed;

    public JudgmentProcessorType7(JudgmentType7Config config) {
        super(EJudgmentType.Type7);

        Objects.requireNonNull(
                config, "DDC.DDC.JudgmentProcessorType7: " + "JudgmentType7Config is NULL");

        mRestrictionMaxSpeed = config.getRestrictionMaxSpeed();
        mRestrictionCancellationSpeed = config.getRestrictionCancellationSpeed();
    }

    @Override
    public ERestrictionState processSpeedChange(int speed) {
        mLastSpeed = speed;

        return judge();
    }

    @Override
    public ERestrictionState processParkingStateChange(EParkingState parkingState) {
        mLastParkingState = parkingState;

        return judge();
    }

    private ERestrictionState judge() {
        if (judgeByParkingState(mLastParkingState) == ERestrictionState.NOT_RESTRICTED) {
            setRestrictionState(ERestrictionState.NOT_RESTRICTED);

        } else {
            setRestrictionState(judgeBySpeed(mLastSpeed));
        }

        return getLastRestrictionState();
    }

    private ERestrictionState judgeByParkingState(EParkingState parkingState) {
        if (parkingState == EParkingState.PARKING_STATE_ON) {
            return ERestrictionState.NOT_RESTRICTED;
        } else if (parkingState == EParkingState.PARKING_STATE_OFF) {
            return ERestrictionState.RESTRICTED;
        } else {
            return getLastRestrictionState();
        }
    }

    private ERestrictionState judgeBySpeed(int speed) {
        if (speed == SPEED_UNKNOWN_VALUE) {
            return ERestrictionState.NOT_RESTRICTED;
        }

        if (speed >= mRestrictionMaxSpeed) {
            return ERestrictionState.RESTRICTED;
        }

        if (speed < mRestrictionCancellationSpeed) {
            return ERestrictionState.NOT_RESTRICTED;
        }

        return getLastRestrictionState();
    }
}
