/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.saver;

import android.content.Context;

import com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause;

public final class RestoreApplicationSaver extends AppManagerSaver {

    /**
     * The file where DRM hash is saved
     */
    private final static String FILE_DRM_SAVED = "DRM_PROPERTIES";

    /**
     * The attribute where DRM hash is saved
     */
    private final static String ATTRIBUTE_DRM_SAVED = "HASH";

    /**
     * The attribute where drm.properties hash is saved
     */
    private final static String ATTRIBUTE_DRM_PROPERTIES_SAVED = "PROPERTIES_HASH";

    /**
     * The attribute where the cause of the last restore is saved
     */
    private final static String ATTRIBUTE_RESTORE_CAUSE = "RESTORE_CAUSE";

    /**
     * An attribute the result of the system configuration update check associated with.
     */
    private final static String ATTRIBUTE_CONFIG_UPDATED_VALUE = "CONFIG_UPDATED_VALUE";

    /**
     * An attribute the result of the DRM update check associated with.
     */
    private final static String ATTRIBUTE_DRM_UPDATED_VALUE = "DRM_UPDATED_VALUE";

    public RestoreApplicationSaver(Context mContex){
        super(mContex, FILE_DRM_SAVED);
    }

    public void saveDrmHash(String hash) {
        saveString(ATTRIBUTE_DRM_SAVED, hash);
    }

    public String loadDrmHash() {
        return getString(ATTRIBUTE_DRM_SAVED, "");
    }

    public void saveDrmPropertiesHash(String hash) {
        saveString(ATTRIBUTE_DRM_PROPERTIES_SAVED, hash);
    }

    public String loadDrmPropertiesHash() {
        return getString(ATTRIBUTE_DRM_PROPERTIES_SAVED, "");
    }

    public void saveRestoreCause(ERestoreCause restoreCause) {
        saveInt(ATTRIBUTE_RESTORE_CAUSE, restoreCause.toValue());
    }

    public ERestoreCause getLastRestoreCause() {
        int raw = getInt(ATTRIBUTE_RESTORE_CAUSE,
                ERestoreCause.NONE.toValue());
        return ERestoreCause.fromValue(raw);
    }

    public void saveConfigUpdated(boolean updated) {
        saveBoolean(ATTRIBUTE_CONFIG_UPDATED_VALUE, updated);
    }

    public boolean getConfigUpdated() {
        return getBoolean(ATTRIBUTE_CONFIG_UPDATED_VALUE, false);
    }

    public void saveDrmUpdated(boolean updated) {
        saveBoolean(ATTRIBUTE_DRM_UPDATED_VALUE, updated);
    }

    public boolean getDrmUpdated() {
        return getBoolean(ATTRIBUTE_DRM_UPDATED_VALUE, false);
    }

    public void resetRestoreProcessingData() {
        saveConfigUpdated(false);
        saveDrmUpdated(false);
    }

}
