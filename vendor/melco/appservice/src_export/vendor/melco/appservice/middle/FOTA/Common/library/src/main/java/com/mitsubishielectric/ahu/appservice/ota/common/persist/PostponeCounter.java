/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.annotation.NonNull;

/**
 * This class saves a number of postponed updates as private {@link PersistentStore}
 */
public class PostponeCounter extends PersistentCounter {
    private static final String POSTPONE_COUNTER_KEY = "postpone_count";
    public static final int POSTPONE_INITIAL_VALUE = 0;
    public static final int POSTPONE_MAX_VALUE = 20;

    public PostponeCounter(@NonNull PersistentStore persistentStore) {
        super(persistentStore, POSTPONE_COUNTER_KEY, POSTPONE_INITIAL_VALUE);
    }

    public void addPostpone() {
        super.addCount();
    }
}
