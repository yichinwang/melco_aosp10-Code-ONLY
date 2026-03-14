package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ICS_PERSISTENT_STORAGE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.storage.IIgnitionCountStorage;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.exceptions.PersistentStorageException;
import java.util.Objects;

public class IgnitionCountStorage implements IIgnitionCountStorage {
    private static final String IGNITION_COUNT_KEY = "IGNITION_COUNT";
    private static final int IGNITION_COUNT_INITIAL_VALUE = 0;

    private final IPersistentStorage mPersistentStorage;

    public IgnitionCountStorage(IPersistentStorage persistentStorage) {
        mPersistentStorage = Objects.requireNonNull(persistentStorage, "persistentStorage is null");
    }

    @Override
    public int readIgnitionCount() {
        int count = IGNITION_COUNT_INITIAL_VALUE;
        try {
            count = mPersistentStorage.getInt(IGNITION_COUNT_KEY, IGNITION_COUNT_INITIAL_VALUE);
        } catch (PersistentStorageException e) {
            logException(ICS_PERSISTENT_STORAGE_EXCEPTION, e);
        }

        return count;
    }

    @Override
    public void writeIgnitionCount(int count) {
        try {
            mPersistentStorage.putInt(IGNITION_COUNT_KEY, count);
        } catch (PersistentStorageException e) {
            logException(ICS_PERSISTENT_STORAGE_EXCEPTION, e);
        }
    }
}
