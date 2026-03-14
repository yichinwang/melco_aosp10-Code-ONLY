/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

/** ILinkStatusNotification - is an interface for processing of LinkStatus. */
public interface ILinkStatusNotification {
    public void notifyLinkStatus(boolean status);
}
