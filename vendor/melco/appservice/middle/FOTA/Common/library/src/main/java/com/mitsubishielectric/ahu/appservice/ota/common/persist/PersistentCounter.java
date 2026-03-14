/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

/**
 * Base class for persistent counters.
 */
public class PersistentCounter {
    private final IPersistentStore mPersistentStore;
    private final String mPersistentKey;
    private final int mInitialValue;

    protected PersistentCounter(IPersistentStore persistentStore, String key, int initialValue) {
        mPersistentStore = persistentStore;
        mPersistentKey = key;
        mInitialValue = initialValue;
    }

    public void addCount() {
        mPersistentStore.writeInt(mPersistentKey, getCount() + 1);
    }

    public int getCount() {
        return mPersistentStore.readInt(mPersistentKey, mInitialValue);
    }

    public void resetCount() {
        mPersistentStore.writeInt(mPersistentKey, mInitialValue);
    }
}
