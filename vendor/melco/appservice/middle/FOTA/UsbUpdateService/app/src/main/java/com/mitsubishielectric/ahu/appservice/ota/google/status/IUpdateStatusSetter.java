/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.status;

public interface IUpdateStatusSetter {
    void setStatus(UPDATE_STATUS status);
    void setABSyncStatus(boolean inProgress);
}
