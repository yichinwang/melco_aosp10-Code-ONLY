/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.saver;

import static com.fca.uconnectservice.connections.AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE;
import static com.fca.uconnectservice.log.Const.DELIMITER_TWO_COLONS;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;

import com.fca.uconnectservice.AppManagerConstants;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidValue;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Extends {@link com.fca.uconnectservice.saver.AppManagerSaverDelayed} to provide
 * the persistent storage to detect updates in system's configuratior after reboot.
 */
public final class ConfigurationSaver extends AppManagerSaverDelayed {
    private static final String CONFIGURATION_FILE = "CONFIGURATION";

    public ConfigurationSaver(@NonNull Context context) {
        super(context, CONFIGURATION_FILE);
    }

    /** Stores values of LIDs to the persistent cache. */
    public void saveLidValues(@Nullable List<LidValue> lids) {
        if (lids == null) {
            return;
        }

        for (LidValue lid : lids) {
            saveLidValue(lid);
        }
        apply();
    }

    /** Stores the status of TBM_PRESENCE to the persistent cache. */
    private void saveTbmPresence(int val) {
        saveInt(AppManagerConstants.TBM_PRESENT, val);
        apply();
    }

    /** Stores the status of CAN_ARCHI to the persistent cache. */
    private void saveCanArchi(@Nullable ECanArchi val) {
        if (val == null) {
            // Remove the entry to not miss any possible changes to the configuration in the future.
            removeValue(AppManagerConstants.CAN_ARCHI);
        } else {
            saveInt(AppManagerConstants.CAN_ARCHI, val.ordinal());
        }
        apply();
    }

    /** Retrieves the cached value of CAN_ARCHI. If no value is available, null is returned */
    @Nullable
    private ECanArchi getCachedCanArchi() {
        return convertOrdinalCanArchiToEnum(
                getInt(AppManagerConstants.CAN_ARCHI, PROPERTY_NOT_SUPPORTED_VALUE));
    }

    /**
     * Retrieves the cached value of TBM_PRESENCE. If no value is available,
     * then {@AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE} is returned.
     */
    @Nullable
    private int getCachedTbmPresence() {
        return getInt(AppManagerConstants.TBM_PRESENT, PROPERTY_NOT_SUPPORTED_VALUE);
    }

    /**
     * Returns an array of String containing names of the previously cached LIDs
     * The TBM_PRESENT and CAN_ARCHI are not treated as LIDs, so, they are excluded.
     */
    public String[] getAllCachedLidNames() {
        Set<String> nameSet = getAll().keySet();
        nameSet.remove(AppManagerConstants.TBM_PRESENT);
        nameSet.remove(AppManagerConstants.CAN_ARCHI);
        return nameSet.toArray(new String[nameSet.size()]);
    }

    /**
     * Checks whether the cached system's configuration has been updated since the last reboot.
     * Also, updates all the related caches with the actual values once their update is detected.
     */
    public boolean detectConfigurationUpdate() {
        boolean lidsChanged = detectLidsUpdate();
        boolean tbmChanged = detectTbmPresenceUpdate();
        boolean canArchiUpdated = detectCanArchiUpdate();
        boolean isConfigurationUpdated = lidsChanged || tbmChanged || canArchiUpdated;

        MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_CFGS_CONFIG_UPDATED,
                    Boolean.compare(isConfigurationUpdated, false),
                    Boolean.compare(lidsChanged, false),
                    Boolean.compare(tbmChanged, false),
                    Boolean.compare(canArchiUpdated, false));

        return isConfigurationUpdated;
    }

    /**
     * Removes all cached data from the persistent storage.
     */
    public void clearData() {
        clear();
        apply();
    }

    /**
     * Checks whether the cached TBM_PRESENT value has been updated.
     * Updates the TBM_PRESENT cache with the actual value in case of its change.
     */
    private boolean detectTbmPresenceUpdate() {
        boolean isTbmPresenceUpdated = false;

        final int cachedTbmPresence = getCachedTbmPresence();
        final int actualTbmPresence = VarianInfoManager.getInstance().getTBMPresent();

        if (cachedTbmPresence != actualTbmPresence) {
            isTbmPresenceUpdated = true;  // "true" is returned on first boot (cache is empty)
            // cache the actual value once the update or first boot (cache is empty) is detected
            saveTbmPresence(actualTbmPresence);

            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_CFGS_TBM_UPDATED, actualTbmPresence);
        }

        return isTbmPresenceUpdated;
    }

    /**
     * Checks whether the cached CAN_ARCHI value has been updated.
     * Updates the CAN_ARCHI cache with the actual value in case of its change.
     */
    private boolean detectCanArchiUpdate() {
        boolean isCanArchiUpdated = false;

        final ECanArchi cachedCanArchi = getCachedCanArchi();
        final CompletableResponse<ECanArchi> actualCanArchiResp =
                VehicleConfigManagerAdapter.getInstance().getCanArchi();
        final ECanArchi actualCanArchi = actualCanArchiResp.getNow();

        if (cachedCanArchi != actualCanArchi) {
            isCanArchiUpdated = true;  // "true" is returned on first boot (cache is empty)
            // cache the actual value once the update or first boot (cache is empty) is detected
            saveCanArchi(actualCanArchi);
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_CFGS_CAN_ARCHI_UPDATED,
                    Objects.toString(actualCanArchi));
        }

        return isCanArchiUpdated;
    }

    /**
     * Checks whether some cached LIDs have been updated.
     * Updates cache with the actual values in case the LID change is detected.
     */
    private boolean detectLidsUpdate() {
        String[] cachedLidNames = getAllCachedLidNames();
        if (cachedLidNames.length <= 0) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_CFGS_NO_LIDS_IN_CACHE);
            // "true" is returned on first boot
            return true;
        }

        List<LidValue> actualValuesOfCachedLids =
                new FcaCarServiceManager().getLidAsList(cachedLidNames);
        if (actualValuesOfCachedLids.isEmpty()) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_CFGS_NO_LIDS_FROM_CARSERVICE);
            /**
             * If, at the moment of this check, the FcaCarService is not yet ready and has not
             * provided to ConfigurationSaver valid data, it is considered as "configuration is
             * updated" in order to delegate the check of LIDs a bit later - to
             * the InstallConditions unit.
             */
            return true;
        }

        boolean res = false;

        // check for update of every cached LID (also, update caches with actual values)
        for (LidValue actualLid : actualValuesOfCachedLids) {
            // indicates whether update is detected during this iteration
            LidValue foundUpdatedLid = null;

            if (actualLid.getType() == LidValue.Type.VAL_INT) {
                int actual = actualLid.getValue().intValue();
                int cache = getInt(actualLid.getName(), PROPERTY_NOT_SUPPORTED_VALUE);

                if (actual != cache) {
                    foundUpdatedLid = actualLid;
                }
            } else if (actualLid.getType() == LidValue.Type.VAL_FLOAT) {
                float actual = actualLid.getValue().floatValue();
                float cache = getFloat(actualLid.getName(), Float.NaN);

                if (Float.compare(actual, cache) != 0) {
                    foundUpdatedLid = actualLid;
                }
            } else if (actualLid.getType() == LidValue.Type.VAL_LONG) {
                long actual = actualLid.getValue().longValue();
                long cache = getLong(actualLid.getName(), PROPERTY_NOT_SUPPORTED_VALUE);

                if (actual != cache) {
                    foundUpdatedLid = actualLid;
                }
            } else {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_CFGS_UNSUPPORTED_LID_TYPE,
                        actualLid.getName() +
                        DELIMITER_TWO_COLONS +
                        actualLid.getType().toString());
            }

            if (foundUpdatedLid != null) {
                res = true;
                saveLidValue(foundUpdatedLid);
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_CFGS_LID_UPDATED,
                        foundUpdatedLid.getName() +
                        DELIMITER_TWO_COLONS +
                        foundUpdatedLid.getValue().toString());
            }
        }

        if (res) {
            apply();
        }

        return res;
    }

    @Nullable
    private ECanArchi convertOrdinalCanArchiToEnum(int ordianl) {
        ECanArchi res = null;

        try {
            res = ECanArchi.values()[ordianl];
        } catch (IndexOutOfBoundsException e) {
            res = null;
        }

        return res;
    }

    private void saveLidValue(LidValue lid) {
        switch (lid.getType()) {
            case VAL_INT:
                saveInt(lid.getName(), lid.getValue().intValue());
                break;
            case VAL_FLOAT:
                saveFloat(lid.getName(), lid.getValue().floatValue());
                break;
            case VAL_LONG:
                saveLong(lid.getName(), lid.getValue().longValue());
                break;
            case VAL_UNDEFINED:
                // not a use-case, skip
                break;
            default:
                return;
        }
    }
}
