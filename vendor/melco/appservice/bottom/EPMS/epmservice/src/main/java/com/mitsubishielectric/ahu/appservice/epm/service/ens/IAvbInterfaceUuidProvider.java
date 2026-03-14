/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import android.os.ParcelUuid;
import java.util.Optional;

/**
 * IUsbInterfaceUuidProvider interface provide {@link ParcelUuid} for eAVB usb device connection.
 */
public interface IAvbInterfaceUuidProvider {
    /**
     * Provide UUID for eAVB usb device connection.
     *
     * @return Optional {@link ParcelUuid} for eAVB usb device connection.
     */
    Optional<ParcelUuid> getEavbUuid();
}
