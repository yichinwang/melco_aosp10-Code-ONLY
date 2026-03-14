/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFotaUpdateStateListener;

public interface IFotaUpdateStateAccess {

    EFotaUpdateState getFotaUpdateState();

    void subscribeFotaUpdateState(IFotaUpdateStateListener iFotaUpdateStateListener);

    void subscribeFotaUpdateStateWoNotification(IFotaUpdateStateListener iFotaUpdateStateListener);

    void unsubscribeFotaUpdateState(IFotaUpdateStateListener iFotaUpdateStateListener);
}
