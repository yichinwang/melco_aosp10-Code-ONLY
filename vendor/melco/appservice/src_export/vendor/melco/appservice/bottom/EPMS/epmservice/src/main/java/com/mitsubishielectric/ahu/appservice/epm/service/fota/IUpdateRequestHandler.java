/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;

/** IUpdateRequestHandler an interface to handle FW & CFG update request */
public interface IUpdateRequestHandler {
    EUpdateRequestResult update(String path, IUpdateResultCallback callback);
}
