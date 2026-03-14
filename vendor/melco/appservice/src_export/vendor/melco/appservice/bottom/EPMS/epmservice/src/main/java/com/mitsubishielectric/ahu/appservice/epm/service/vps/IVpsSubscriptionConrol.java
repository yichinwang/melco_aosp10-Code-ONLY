/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vps;

/** IVpsSubscriptionControl - is an interface to control subscriptions to VPS. */
public interface IVpsSubscriptionConrol {
    /** subscribeVpsListener - subscribe IVehiclePowerServiceListener to VPS. */
    void subscribeVpsListener();

    /** unsubscribeVpsListener - subscribe IVehiclePowerServiceListener from VPS. */
    void unsubscribeVpsListener();
}
