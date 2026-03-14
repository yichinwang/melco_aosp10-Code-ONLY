/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.arbitration;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

import java.io.File;
import java.io.IOException;

public class UpdateArbiter {
    private final String USB_UPDATE_LOCK_FILE = "/data/vendor/ota/wifiupdateservice/update.lock";

    /**
     * If the next file exist "/data/vendor/ota/wifiupdateservice/update.lock",
     * USB update will be skipped if USB storage with update file detected
     *
     * @return USB lock status boolean
     */
    public boolean isFOTAUpdateLocked() {
        boolean result = new File(USB_UPDATE_LOCK_FILE).exists();
        CommonLog.w(LibOtaCommonLog.LogID.UA_MESSAGE_GENERAL, "isFOTAUpdateLocked: " + String.valueOf(result));
        return result;
    }

    /**
     * Create the next file "/data/vendor/ota/wifiupdateservice/update.lock",
     * which mean WiFi installation started
     */
    public void lockFOTAUpdate() {
        File file = new File(USB_UPDATE_LOCK_FILE);

        try {
            file.createNewFile();
            CommonLog.w(LibOtaCommonLog.LogID.UA_MESSAGE_GENERAL, "lockFOTAUpdate");
        } catch (IOException e) {
            CommonLog.w(LibOtaCommonLog.LogID.UA_CREATE_NEW_FILE_EXCEPTION, e.toString());
        }
    }

    /**
     * Remove the next file "/data/vendor/ota/wifiupdateservice/update.lock",
     * which mean WiFi installation finished
     */
    public void unlockFOTAUpdate() {
        File file = new File(USB_UPDATE_LOCK_FILE);

        if (file.exists()) {
            if (file.delete()) {
                CommonLog.w(LibOtaCommonLog.LogID.UA_MESSAGE_GENERAL, "unlockFOTAUpdate");
            } else {
                CommonLog.w(LibOtaCommonLog.LogID.UA_DELETE_FILE_ERROR);
            }
        }
    }

    /**
     * Remove the next file "/data/vendor/ota/wifiupdateservice/update.lock",
     * between WiFiUpdateService startup to avoid unexpected locking in unpredictable
     * WiFi installation scenario
     */
    public void resetFOTALockIfNeeded() {
        if (isFOTAUpdateLocked()) {
            unlockFOTAUpdate();
        }
    }
}
