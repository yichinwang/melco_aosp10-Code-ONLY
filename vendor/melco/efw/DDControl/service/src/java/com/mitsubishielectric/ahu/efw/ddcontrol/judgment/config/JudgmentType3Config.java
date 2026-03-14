/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config;

/**
 * JudgmentType3Config.
 *
 * <p>Java class which represent encapsulated configuration data of Type3 judgment
 */
public final class JudgmentType3Config {
    private final int mMinTimeThreshold;

    public JudgmentType3Config(int minTimeThreshold) {
        mMinTimeThreshold = minTimeThreshold;
    }

    /**
     * @return the value that represents threshold time for speed which must be less or equal to the
     *     limit for release restriction for this time
     */
    public int getMinTimeThreshold() {
        return mMinTimeThreshold;
    }
}
