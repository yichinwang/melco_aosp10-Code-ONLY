/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.EEndPointStatus;

/** IEndPointStatusHolder is an interface to a storage of EndPoint status */
public interface IEndPointStatusHolder {
    /**
     * set End Point status
     *
     * @param status - {@link EStartupResult}
     */
    void setEndPointStatus(EStartupResult status);

    /**
     * get current End Point status
     *
     * @return End Point status
     */
    EEndPointStatus getEndPointStatus();
}
