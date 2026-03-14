/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config;

/**
 * JudgmentType2Config.
 *
 * <p>Java class which represent encapsulated configuration data of Type2 judgment
 */
public final class JudgmentType2Config {
    private int mMaximumSpeedThreshold;
    private int mMinTimeThreshold;

    public int getMaximumSpeedThreshold() {
        return mMaximumSpeedThreshold;
    }

    public int getMinTimeThreshold() {
        return mMinTimeThreshold;
    }

    public JudgmentType2Config(int MaximumSpeedThreshold, int MinTimeThreshold) {
        mMaximumSpeedThreshold = MaximumSpeedThreshold;
        mMinTimeThreshold = MinTimeThreshold;
    }
}
