/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.persist;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;

public class LogSnapshotMaxCounter extends PersistentCounter {
    public static final int INITIAL_VALUE = 0;
    public static final int MAX_VALUE = 3;
    private static final String SNAPSHOT_COUNTER_KEY = "log_snapshot_counter";

    public LogSnapshotMaxCounter(PersistentStore persistentStore) {
        super(persistentStore, SNAPSHOT_COUNTER_KEY, INITIAL_VALUE);
    }

    public boolean isAcceptable() {
        return getCount() < MAX_VALUE;
    }
}
