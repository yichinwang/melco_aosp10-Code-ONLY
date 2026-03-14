/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.annotation.NonNull;

/**
 * Update sync retry counter
 * Saves number of A/B sync fails via {@link SharedPersistentStore}.
 * <p>
 * Rules:
 * - Sync counter initial value is 0.
 * - On every update success, retry sync counter shall be set to 0.
 * - On every A/B sync success, retry sync counter shall be set to 0.
 * - If an A/B sync failed, the retry sync counter is incremented.
 */
public class UpdateSyncRetryCounter extends PersistentCounter {
    private static final String UPDATE_SYNC_ATTEMPTS_KEY = "update_sync_retry";
    private static final int SYNC_ATTEMPTS_INITIAL_VALUE = 0;
    private static final int SYNC_ATTEMPTS_MAX_VALUE = 3;


    public UpdateSyncRetryCounter(@NonNull IPersistentStore sharedPersistentStore) {
        super(sharedPersistentStore, UPDATE_SYNC_ATTEMPTS_KEY, SYNC_ATTEMPTS_INITIAL_VALUE);
    }

    public void addRetry() {
        addCount();
    }

    public boolean isSyncRetryReachedMaxValue() {
        return getCount() > SYNC_ATTEMPTS_MAX_VALUE;
    }
}
