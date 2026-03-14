/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateRequestResult;

/** IUpdateRequestChecker an interface to check FOTA update request preconditions */
public interface IUpdateRequestChecker {
    /**
     * Check if FOTA update is available
     *
     * @param path path to update files
     * @return NO_ERROR if FOTA update is possible, ENDPOINT_DISCONNECTED if USB interface is
     *     disconnected, APP_ERROR if other error occurs
     */
    EUpdateRequestResult checkUpdateRequest(String path);
}
