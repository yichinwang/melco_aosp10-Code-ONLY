/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

/** IFotaUpdateEventListener an interface to notify FOTA uodate request */
public interface IFotaUpdateRequestListener {
    /**
     * Notifies FOTA update request
     *
     * @param path path to update files
     */
    void onFotaUpdate(String path);
}
