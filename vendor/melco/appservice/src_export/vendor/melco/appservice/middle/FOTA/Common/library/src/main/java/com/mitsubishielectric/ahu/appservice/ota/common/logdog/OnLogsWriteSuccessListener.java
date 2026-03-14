/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.logdog;

public interface OnLogsWriteSuccessListener {
    void onWriteSuccess(int backupId);
}
