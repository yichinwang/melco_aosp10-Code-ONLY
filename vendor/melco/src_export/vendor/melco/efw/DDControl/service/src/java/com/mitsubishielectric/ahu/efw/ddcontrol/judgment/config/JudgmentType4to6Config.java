/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config;

/**
 * JudgmentType4to6Config.
 *
 * <p>Java class which represent encapsulated configuration data of Type4, Type5, Type6 judgment
 */
public final class JudgmentType4to6Config {

    private final int mRestrictionCancellationSpeed;
    private final int mRestrictionMaxSpeed;

    /** @return value that represent speed when judgment rule is off */
    public int getRestrictionCancellationSpeed() {
        return mRestrictionCancellationSpeed;
    }

    /** @return value that represent speed when judgment rule is on */
    public int getRestrictionMaxSpeed() {
        return mRestrictionMaxSpeed;
    }

    public JudgmentType4to6Config(int cancellationSpeed, int maxSpeed) {
        mRestrictionCancellationSpeed = cancellationSpeed;
        mRestrictionMaxSpeed = maxSpeed;
    }
}
