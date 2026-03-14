/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;

public class WirelessContext implements IWirelessContext {
    private EFotaUpdateState mFotaUpdateState = EFotaUpdateState.UNKNOWN;

    @Override
    public void setFotaUpdateState(EFotaUpdateState state) {
        mFotaUpdateState = state;
    }

    @Override
    public EFotaUpdateState getFotaUpdateState() {
        return mFotaUpdateState;
    }
}
