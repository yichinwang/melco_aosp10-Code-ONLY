/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;

public interface IFotaUpdateStateProcessor {

    void onFotaUpdateStateNotification(EFotaUpdateState state);
}
