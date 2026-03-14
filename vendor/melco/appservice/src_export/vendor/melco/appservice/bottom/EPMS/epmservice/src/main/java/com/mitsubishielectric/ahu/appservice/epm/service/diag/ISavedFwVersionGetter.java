/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.diag;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;

/** Defines interface for accessing saved firmware version */
public interface ISavedFwVersionGetter {

    /**
     * Get saved firmware version
     *
     * @return saved firmware version
     */
    FwVersion getFwVersion();
}
