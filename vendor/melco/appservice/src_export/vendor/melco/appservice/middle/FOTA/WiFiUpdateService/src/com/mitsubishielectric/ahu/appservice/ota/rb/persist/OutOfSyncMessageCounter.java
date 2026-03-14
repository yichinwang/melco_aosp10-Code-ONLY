/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.persist;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;

public class OutOfSyncMessageCounter extends PersistentCounter {
    public static final int OUT_OF_SYNC_UNEXPECTED_MESSAGE_VALUE = 0;
    public static final int OUT_OF_SYNC_UNEXPECTED_MESSAGE_MAX_VALUE = 5;
    private static final String MESSAGE_COUNTER_KEY = "out_of_sync_unexpected_message_counter";

    public OutOfSyncMessageCounter(PersistentStore persistentStore) {
        super(persistentStore, MESSAGE_COUNTER_KEY, OUT_OF_SYNC_UNEXPECTED_MESSAGE_VALUE);
    }

    public boolean isAcceptable() {
        return getCount() < OUT_OF_SYNC_UNEXPECTED_MESSAGE_MAX_VALUE;
    }
}
