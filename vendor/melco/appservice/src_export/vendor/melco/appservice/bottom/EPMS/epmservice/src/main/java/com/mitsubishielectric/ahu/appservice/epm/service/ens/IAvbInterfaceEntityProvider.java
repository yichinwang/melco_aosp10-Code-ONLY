/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import java.util.Optional;

/** IAvbInterfaceEntityProvider interface to eAVB interface {@link Entity} */
public interface IAvbInterfaceEntityProvider {
    /**
     * Get eAVB interface {@link Entity}
     *
     * @return interface name
     */
    Optional<Entity> getEavbEntity();
}
