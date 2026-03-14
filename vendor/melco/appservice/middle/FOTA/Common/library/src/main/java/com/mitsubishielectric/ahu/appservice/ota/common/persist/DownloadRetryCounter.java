/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

public class DownloadRetryCounter  {
    private final PersistentStore mPersistentStore;
    public static final int DOWNLOAD_RETRY_MAX_VALUE = 5;
    public static final int DOWNLOAD_RETRY_INITIAL_VALUE = 0;

    public DownloadRetryCounter(PersistentStore persistentStore) {
        mPersistentStore = persistentStore;
    }

    public void addCount(String key) {
        mPersistentStore.writeInt(key, getCount(key) + 1);
    }

    public int getCount(String key) {
        return mPersistentStore.readInt(key, DOWNLOAD_RETRY_INITIAL_VALUE);
    }

    public void resetCount(String key) {
        mPersistentStore.remove(key);
    }

    public void resetCount() {
        mPersistentStore.delete();
    }
}
