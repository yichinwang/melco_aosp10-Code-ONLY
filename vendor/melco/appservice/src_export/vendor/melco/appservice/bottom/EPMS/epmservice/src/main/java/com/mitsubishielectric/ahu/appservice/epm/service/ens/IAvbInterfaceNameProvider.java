/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import java.util.Optional;

/** IAvbInterfaceNameProvider interface to provide eAVB interface name */
public interface IAvbInterfaceNameProvider {
    /**
     * Get eAVB interface name
     *
     * @return interface name
     */
    Optional<String> getEavbInterfaceName();
}
