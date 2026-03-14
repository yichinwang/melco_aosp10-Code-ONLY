/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;

public interface IFotaUpdateStateProcessorListener {

    void onFotaUpdateStateChanged(EFotaUpdateState state);
}
