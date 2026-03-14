/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.arbitration;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.io.File;
import java.io.IOException;

public enum ELockFile {
    USB_UPDATE_LOCK("/data/vendor/ota/wifiupdateservice/update.lock"), // TODO: UpdateArbiter should be replaced
    VCPU_RECOVERY_LOCK("/data/vendor/ota/wifiupdateservice/vcpu_recovery.lock");

    private final File mFile;

    ELockFile(String filePath) {
        mFile = new File(filePath);
    }

    public void lock() {
        try {
            mFile.createNewFile();
        } catch (IOException e) {
            CommonLog.w(LibOtaCommonLog.LogID.LF_CREATE_NEW_FILE_EXCEPTION, e.toString());
        }
    }

    public void release() {
        if (isLocked()) {
            if (!mFile.delete()) {
                CommonLog.w(LibOtaCommonLog.LogID.LF_DELETE_FILE_ERROR, mFile.getAbsolutePath());
            }
        }
    }

    public boolean isLocked() {
        return mFile.exists();
    }

}
