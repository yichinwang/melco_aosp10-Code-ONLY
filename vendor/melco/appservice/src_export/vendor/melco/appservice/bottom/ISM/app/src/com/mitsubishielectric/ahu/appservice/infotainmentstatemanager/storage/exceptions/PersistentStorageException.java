package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.exceptions;

/**
 * Exception to be thrown when error occurs during reading from persistent storage or writing to it.
 * May wrap other exceptions caused by IO operations or class casting.
 */
public class PersistentStorageException extends RuntimeException {
    public PersistentStorageException() {
        super();
    }

    public PersistentStorageException(String message) {
        super(message);
    }

    public PersistentStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
