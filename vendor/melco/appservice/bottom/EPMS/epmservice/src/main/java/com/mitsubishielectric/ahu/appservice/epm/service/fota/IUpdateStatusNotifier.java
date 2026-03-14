/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;

/** IUpdateStatusNotifier is an interface for update notifying status. */
public interface IUpdateStatusNotifier {
    void notifyStatus(EUpdateStatus status);
}
