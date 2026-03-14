/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.support.annotation.NonNull;

/**
 * This class saves 'what's new' as  {@link PersistentStore}
 */
public class WhatsNew {
    private static final String WHATS_NEW_KEY = "whats_new_information";
    private PersistentStore mPersistentStore;

    public WhatsNew(@NonNull PersistentStore persistentStore) {
        mPersistentStore = persistentStore;
    }

    /**
     * Writes {@link WhatsNew} information to {@link PersistentStore} with key: {@value WHATS_NEW_KEY}
     *
     * @param text is an 'what's new' data to be saved
     */
    public void write(String text) {
        mPersistentStore.writeString(WHATS_NEW_KEY, text);
    }

    /**
     * Reads {@link WhatsNew} information from {@link PersistentStore} with key: {@value WHATS_NEW_KEY}
     *
     * @return saved 'what's new' data from {@link PersistentStore} or null
     */
    public String read() {
        return mPersistentStore.readString(WHATS_NEW_KEY, null);
    }

    /**
     * Removes {@link WhatsNew} information from {@link PersistentStore}
     */
    public void remove() {
        mPersistentStore.remove(WHATS_NEW_KEY);
    }
}
