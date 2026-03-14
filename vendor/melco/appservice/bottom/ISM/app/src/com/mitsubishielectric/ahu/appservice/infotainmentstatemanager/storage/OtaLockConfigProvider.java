package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLCP_PERSIST_STORAGE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.OLCP_PERSIST_STORAGE_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.storage.IOtaLockConfigProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.exceptions.PersistentStorageException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Maps OTA lock state to byte-representation, saves it to abstract storage and vice versa. */
public final class OtaLockConfigProvider implements IOtaLockConfigProvider {

    private static final String OTA_LOCK_STATE_KEY = "OTA_LOCK_STATE";
    private static final int OTA_LOCK_ON = 1;
    private static final int OTA_LOCK_OFF = 0;
    private static final int DEFAULT_VALUE = -1;

    private final IPersistentStorage mPersistentStorage;

    public OtaLockConfigProvider(IPersistentStorage persistentStorage) {
        mPersistentStorage = Objects.requireNonNull(persistentStorage, "persistentStorage is null");
    }

    @Override
    public EOtaLockState loadOtaLockState() {
        EOtaLockState otaLockState = EOtaLockState.OFF;

        try {
            final int otaLockStateVal =
                    mPersistentStorage.getInt(OTA_LOCK_STATE_KEY, DEFAULT_VALUE);

            switch (otaLockStateVal) {
                case OTA_LOCK_OFF:
                    otaLockState = EOtaLockState.OFF;
                    break;
                case OTA_LOCK_ON:
                    otaLockState = EOtaLockState.ON;
                    break;
                default:
                    MLog.i(ISM_FUNCTION_ID, OLCP_PERSIST_STORAGE_FAIL);
                    break;
            }
        } catch (PersistentStorageException e) {
            logException(OLCP_PERSIST_STORAGE_EXCEPTION, e);
        }

        return otaLockState;
    }

    @Override
    public void saveOtaLockState(EOtaLockState state) {
        if (state == null) {
            throw new IllegalArgumentException("Only ON and OFF values are allowed");
        }

        byte otaLockStateVal;
        if (state == EOtaLockState.ON) {
            otaLockStateVal = OTA_LOCK_ON;
        } else {
            otaLockStateVal = OTA_LOCK_OFF;
        }

        try {
            mPersistentStorage.putInt(OTA_LOCK_STATE_KEY, otaLockStateVal);
        } catch (PersistentStorageException e) {
            logException(OLCP_PERSIST_STORAGE_EXCEPTION, e);
        }
    }
}
