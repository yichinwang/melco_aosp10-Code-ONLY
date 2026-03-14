package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.exceptions.PersistentStorageException;

/** Represents interface for persistent storing key-value pairs */
public interface IPersistentStorage {

    /**
     * Save integer value in persistent storage
     *
     * @param key
     * @param value
     * @throws PersistentStorageException
     */
    void putInt(String key, int value);

    /**
     * Read integer value from persistent storage
     *
     * @param key
     * @param defValue
     * @return - value from persistent storage, if not present returns defValue
     * @throws PersistentStorageException
     */
    int getInt(String key, int defValue);
}
