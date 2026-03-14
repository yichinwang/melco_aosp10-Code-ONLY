/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.arbitration;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.IPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.SharedPersistentStore;

public class UpdateSyncLock {
    private final static String UPDATE_SUC_KEY = "update_sync_lock";

    private IPersistentStore mSharedPersistentStore;

    public UpdateSyncLock() {
        mSharedPersistentStore = SharedPersistentStore.getInstance();
    }

    public boolean isUpdateSyncLocked() {
        boolean result = mSharedPersistentStore.readBoolean(UPDATE_SUC_KEY, false);
        CommonLog.d(LibOtaCommonLog.LogID.UPDATE_SYNC_LOCK_GENERAL, "Update sync lock value: " + result);
        return result;
    }

    public void lockUpdateSync() {
        CommonLog.d(LibOtaCommonLog.LogID.UPDATE_SYNC_LOCK_GENERAL, "lockUpdateSync()");
        mSharedPersistentStore.writeBoolean(UPDATE_SUC_KEY, true);
    }

    public void unlockUpdateSync() {
        CommonLog.d(LibOtaCommonLog.LogID.UPDATE_SYNC_LOCK_GENERAL, "unlockUpdateSync()");
        mSharedPersistentStore.writeBoolean(UPDATE_SUC_KEY, false);
    }
}
