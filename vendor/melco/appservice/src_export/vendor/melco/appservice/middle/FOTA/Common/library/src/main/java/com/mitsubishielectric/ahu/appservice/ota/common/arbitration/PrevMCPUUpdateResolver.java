/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.arbitration;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.IPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.SharedPersistentStore;

public class PrevMCPUUpdateResolver {
    private final static String LAST_MCPU_UPDATE_KEY = "last_mcpu_update";
    private final static String MCPU_UPDATED_BY_FOTA = "fota";
    private final static String MCPU_UPDATED_BY_USB  = "usb";

    private IPersistentStore mSharedPersistentStore;

    public PrevMCPUUpdateResolver() {
        mSharedPersistentStore = SharedPersistentStore.getInstance();
    }

    public void setPrevMcpuUpdatedByFOTA() {
        mSharedPersistentStore.writeString(LAST_MCPU_UPDATE_KEY, MCPU_UPDATED_BY_FOTA);
    }

    public void setPrevMCPUUpdatedByUSB() {
        mSharedPersistentStore.writeString(LAST_MCPU_UPDATE_KEY, MCPU_UPDATED_BY_USB);
    }

    public boolean isPrevMCPUUpdatedByFOTA() {
        boolean result = MCPU_UPDATED_BY_FOTA.equals(mSharedPersistentStore.readString(LAST_MCPU_UPDATE_KEY, ""));
        CommonLog.d(LibOtaCommonLog.LogID.UPDATE_SYNC_LOCK_GENERAL, "isPrevMCPUUpdatedByFOTA: " + result);
        return result;
    }

    public boolean isPrevMCPUUpdatedByUSB() {
        boolean result = MCPU_UPDATED_BY_USB.equals(mSharedPersistentStore.readString(LAST_MCPU_UPDATE_KEY, MCPU_UPDATED_BY_USB));
        CommonLog.d(LibOtaCommonLog.LogID.UPDATE_SYNC_LOCK_GENERAL, "isPrevMCPUUpdatedByUSB: " + result);
        return result;
    }
}
