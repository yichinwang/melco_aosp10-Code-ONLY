/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.diag;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;

/** Defines interface for saving current firmware version */
public interface ISavedFwVersionSetter {

    /**
     * Set firmware version
     *
     * @param fwVersion firmware version
     */
    void setFwVersion(FwVersion fwVersion);
}
