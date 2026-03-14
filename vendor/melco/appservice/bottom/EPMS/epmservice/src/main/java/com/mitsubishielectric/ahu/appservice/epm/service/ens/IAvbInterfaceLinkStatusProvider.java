/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

/** IAvbInterfaceConnectionStatusProvider interface to provide eAVB interface connection status */
public interface IAvbInterfaceLinkStatusProvider {
    /**
     * Check if eAVB interface is connected
     *
     * @return true if eAVB interface is connected
     */
    boolean isEavbInterfaceConnected();
}
