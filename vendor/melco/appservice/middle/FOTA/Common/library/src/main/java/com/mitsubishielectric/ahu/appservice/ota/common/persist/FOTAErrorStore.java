/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;

/**
 * Persistable storage for the last FOTA update error
 */
public class FOTAErrorStore {
    private static final int NO_ERROR = Error.ERROR_OK;
    private final String FOTA_ERROR_STORE_KEY = "fota_error_code";
    private IPersistentStore mPersistentStore;

    public FOTAErrorStore(@NonNull IPersistentStore persistentStore) {
        mPersistentStore = persistentStore;
    }

    public void save(int code) {
        mPersistentStore.writeInt(FOTA_ERROR_STORE_KEY, code);
    }

    public int get() {
        return mPersistentStore.readInt(FOTA_ERROR_STORE_KEY, NO_ERROR);
    }

    public void clear() {
        mPersistentStore.remove(FOTA_ERROR_STORE_KEY);
    }

    public boolean isErrorStored() {
        return get() != NO_ERROR;
    }
}
