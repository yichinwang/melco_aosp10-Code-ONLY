/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;

/** IWirelessContext - is an interface to a storage of FotaUpdate state */
public interface IWirelessContext {

    /**
     * set FotaUpdate state
     *
     * @param state - FotaUpdate state to be set
     */
    void setFotaUpdateState(EFotaUpdateState state);

    /**
     * get current FotaUpdate state
     *
     * @return FotaUpdate state
     */
    EFotaUpdateState getFotaUpdateState();
}
