/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.manager;

import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.UpdateType;

public class UpdateStateManager {
    private final static String UPDATE_SUCCESSFUL_KEY = "update_state_update_successful";
    private final static String DOWNLOAD_PAUSED_KEY = "update_state_is_paused";
    private final static String UPDATE_TYPE_KEY = "update_state_type";
    private final static String DP_FILE_SIZE_KEY = "update_state_dp_file_size";
    private final static String INSTALLATION_TIME_KEY = "installation_time";
    private final static String PACKAGE_NAME_KEY = "package_name";
    private final static String SLOTS_SWAPPED_KEY = "slots_swaped";
    private final PersistentStore mPersistentStore;

    public UpdateStateManager(PersistentStore ps) {
        mPersistentStore = ps;
    }

    public void setUpdateSuccessful(boolean isSuccessful) {
        mPersistentStore.writeBoolean(UPDATE_SUCCESSFUL_KEY, isSuccessful);
    }

    public void setDownloadPaused(boolean isPaused) {
        mPersistentStore.writeBoolean(DOWNLOAD_PAUSED_KEY, isPaused);
    }

    public void setUpdateType(UpdateType type) {
        mPersistentStore.writeInt(UPDATE_TYPE_KEY, type.getValue());
    }

    public void setDpFileSize(int size) {
        mPersistentStore.writeInt(DP_FILE_SIZE_KEY, size);
    }

    public void setInstallationTime(int time) {
        mPersistentStore.writeInt(INSTALLATION_TIME_KEY, time);
    }

    public void setUpdatePackageName(String packageName) {
        mPersistentStore.writeString(PACKAGE_NAME_KEY, packageName);
    }

    public void setSlotsSwapped() {
        mPersistentStore.writeBoolean(SLOTS_SWAPPED_KEY, true);
    }

    public boolean isUpdateSuccessful() {
        return mPersistentStore.readBoolean(UPDATE_SUCCESSFUL_KEY, false);
    }

    public boolean isDownloadPaused() {
        return mPersistentStore.readBoolean(DOWNLOAD_PAUSED_KEY, false);
    }

    public boolean isSilentUpdate() {
        return getUpdateType() == UpdateType.SILENT;
    }

    public boolean isSlotsSwapped() {
        return mPersistentStore.readBoolean(SLOTS_SWAPPED_KEY, false);
    }

    public UpdateType getUpdateType() {
        return UpdateType.fromInteger(mPersistentStore.readInt(UPDATE_TYPE_KEY, UpdateType.UNKNOWN.getValue()));
    }

    public int getDpFileSize() {
        return mPersistentStore.readInt(DP_FILE_SIZE_KEY, 0);
    }

    public int getInstallationTime() {
        return mPersistentStore.readInt(INSTALLATION_TIME_KEY, 0);
    }

    public String getUpdatePackageName() {
        return mPersistentStore.readString(PACKAGE_NAME_KEY, "");
    }

    public void reset() {
        mPersistentStore.remove(UPDATE_SUCCESSFUL_KEY);
        mPersistentStore.remove(DOWNLOAD_PAUSED_KEY);
        mPersistentStore.remove(UPDATE_TYPE_KEY);
        mPersistentStore.remove(DP_FILE_SIZE_KEY);
        mPersistentStore.remove(INSTALLATION_TIME_KEY);
        mPersistentStore.remove(PACKAGE_NAME_KEY);
        mPersistentStore.remove(SLOTS_SWAPPED_KEY);
    }
}
