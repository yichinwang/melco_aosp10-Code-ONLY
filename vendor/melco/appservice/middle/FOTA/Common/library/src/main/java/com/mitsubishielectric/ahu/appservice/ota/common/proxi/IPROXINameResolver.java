/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.common.proxi;

public interface IPROXINameResolver {
    /**
     * Resolve proxi name for specific CAN architecture
     */
    default String resolveName(String proxiNameToResolve) {
        return proxiNameToResolve;
    }
}
