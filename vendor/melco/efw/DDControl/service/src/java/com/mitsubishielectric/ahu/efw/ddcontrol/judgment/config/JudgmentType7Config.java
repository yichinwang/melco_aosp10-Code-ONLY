/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config;

/**
 * JudgmentType7onfig.
 *
 * <p>Java class which represent encapsulated configuration data of Type7 judgment
 */
public final class JudgmentType7Config {
    private final int mRestrictionCancellationSpeed;
    private final int mRestrictionMaxSpeed;

    public JudgmentType7Config(int cancellationSpeed, int maxSpeed) {
        mRestrictionCancellationSpeed = cancellationSpeed;
        mRestrictionMaxSpeed = maxSpeed;
    }

    /** @return value that represent speed when judgment rule is off */
    public int getRestrictionCancellationSpeed() {
        return mRestrictionCancellationSpeed;
    }

    /** @return value that represent speed when judgment rule is on */
    public int getRestrictionMaxSpeed() {
        return mRestrictionMaxSpeed;
    }
}
