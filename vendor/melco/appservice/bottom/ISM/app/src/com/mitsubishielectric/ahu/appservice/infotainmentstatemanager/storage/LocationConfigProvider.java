package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LCP_PERSIST_STORAGE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LCP_READ_LOCATION_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LCP_SAVE_LOCATION_STATUS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.ELocationState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.storage.ILocationConfigProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.exceptions.PersistentStorageException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** Maps location state to int-representation, saves it to persistent storage and vice versa. */
public final class LocationConfigProvider implements ILocationConfigProvider {

    private static final String LOCATION_STATE_KEY = "LOCATION_STATE";
    private final IPersistentStorage mPersistentStorage;

    public LocationConfigProvider(IPersistentStorage persistentStorage) {
        mPersistentStorage = Objects.requireNonNull(persistentStorage, "persistentStorage is null");
    }

    @Override
    public ELocationState loadLocationState() {
        ELocationState locationState = ELocationState.UNDEFINED;

        try {
            final int locationStateVal = mPersistentStorage.getInt(LOCATION_STATE_KEY, -1);

            switch (locationStateVal) {
                case 0:
                    locationState = ELocationState.DISABLED;
                    break;
                case 1:
                    locationState = ELocationState.ENABLED;
                    break;
                default:
                    break;
            }
        } catch (PersistentStorageException e) {
            logException(LCP_PERSIST_STORAGE_EXCEPTION, e);
        }
        MLog.i(ISM_FUNCTION_ID, LCP_READ_LOCATION_STATUS, locationState.toString());

        return locationState;
    }

    @Override
    public void saveLocationState(ELocationState state) {
        if (state == null || state == ELocationState.UNDEFINED) {
            throw new IllegalArgumentException("Only ENABLED and DISABLED values are allowed");
        }

        MLog.i(ISM_FUNCTION_ID, LCP_SAVE_LOCATION_STATUS, state.toString());
        int locationStateVal = state == ELocationState.ENABLED ? 1 : 0;

        try {
            mPersistentStorage.putInt(LOCATION_STATE_KEY, locationStateVal);
        } catch (PersistentStorageException e) {
            logException(LCP_PERSIST_STORAGE_EXCEPTION, e);
        }
    }
}
