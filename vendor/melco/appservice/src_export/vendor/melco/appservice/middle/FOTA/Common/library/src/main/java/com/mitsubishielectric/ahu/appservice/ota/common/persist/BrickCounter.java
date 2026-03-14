/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.annotation.NonNull;

/**
 * Brick counter
 * Saves amount of VCPU fails as {@link SharedPreferences} permanently.
 * <p>
 * Rules:
 * - Brick counter initial value is 0.
 * - On every update success, brick counter shall be set to 0.
 * - If an installation fail during V-CPU installation, the brick counter is incremented.
 * - If an installation fail during M-CPU installation, the brick counter is NOT incremented.
 */
public class BrickCounter extends PersistentCounter {
    private static final String BRICK_COUNTER_KEY = "bricked_vcpu_count";
    public static final int BRICK_COUNTER_INITIAL_VALUE = 0;
    public static final int BRICK_COUNTER_MAX_VALUE = 1;

    public BrickCounter(@NonNull PersistentStore persistentStore) {
        super(persistentStore, BRICK_COUNTER_KEY, BRICK_COUNTER_INITIAL_VALUE);
    }

    public void addBrick() {
        super.addCount();
    }
}
