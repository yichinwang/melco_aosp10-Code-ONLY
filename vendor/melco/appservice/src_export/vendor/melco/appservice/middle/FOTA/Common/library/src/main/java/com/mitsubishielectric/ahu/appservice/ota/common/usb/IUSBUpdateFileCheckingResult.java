/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.usb;

public interface IUSBUpdateFileCheckingResult {
    void onUpdateFileResolved(String pathToUpdateFile);
}
