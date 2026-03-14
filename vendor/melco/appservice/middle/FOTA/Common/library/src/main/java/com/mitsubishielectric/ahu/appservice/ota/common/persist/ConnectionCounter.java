/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.annotation.NonNull;

/**
 * ConnectionCounter stores number of connection failures.
 */
public class ConnectionCounter extends PersistentCounter {
    private static final String CONNECTION_COUNTER_KEY = "connection_count";
    public static final int CONNECTION_INITIAL_VALUE = 0;
    public static final int CONNECTION_MAX_VALUE = 7;

    public ConnectionCounter(@NonNull PersistentStore persistentStore) {
        super(persistentStore, CONNECTION_COUNTER_KEY, CONNECTION_INITIAL_VALUE);
    }
}
