/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;

/** IFotaCallback is an interface for storing the callback value. */
public interface IFotaCallback {

    void registerCallback(IUpdateResultCallback callback);
}
