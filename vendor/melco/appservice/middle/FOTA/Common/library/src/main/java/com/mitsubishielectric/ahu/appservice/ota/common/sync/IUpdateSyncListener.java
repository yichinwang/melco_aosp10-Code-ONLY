/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.sync;

public interface IUpdateSyncListener {
    void onSyncFinished(int status);
}
