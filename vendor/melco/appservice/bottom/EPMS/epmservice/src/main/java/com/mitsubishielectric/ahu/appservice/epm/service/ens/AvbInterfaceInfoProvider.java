/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.TAG_EPMS_AVBINTERFACEINFOPROVIDER;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IUsbInterfaceEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import java.util.Objects;
import java.util.Optional;

public final class AvbInterfaceInfoProvider
        implements IAvbInterfaceLinkStatusProvider,
                IAvbInterfaceNameProvider,
                IAvbInterfaceUuidProvider,
                IUsbInterfaceEventListener {
    private final IAvbInterfaceEntityProvider mAvbInterfaceEntityProvider;
    private Boolean mEavbInterfaceState = null;

    public AvbInterfaceInfoProvider(IAvbInterfaceEntityProvider avbInterfaceEntityProvider) {
        mAvbInterfaceEntityProvider =
                Objects.requireNonNull(
                        avbInterfaceEntityProvider,
                        TAG_EPMS_AVBINTERFACEINFOPROVIDER + "AvbInterfaceEntityProvider is NULL.");
    }

    @Override
    public synchronized void onUsbConnected() {
        mEavbInterfaceState = true;
    }

    @Override
    public synchronized void onUsbDisconnected() {
        mEavbInterfaceState = false;
    }

    /**
     * Get current available state of LAN9360 interface.
     *
     * @return <code>true</code> if entity is available. Otherwise - <code>false</code>
     */
    @Override
    public synchronized boolean isEavbInterfaceConnected() {
        if (mEavbInterfaceState == null || mEavbInterfaceState) {
            return mAvbInterfaceEntityProvider
                    .getEavbEntity()
                    .map(Entity::isAvailable)
                    .orElse(false);
        }
        return false;
    }

    /**
     * Return name of available LAN9360 interface
     *
     * @return {@link Optional} interface name.
     */
    @Override
    public Optional<String> getEavbInterfaceName() {
        return mAvbInterfaceEntityProvider
                .getEavbEntity()
                .map(entity -> entity.getExtraData(Constants.ExtraData.IFNAME));
    }

    /**
     * Get current available UUID of LAN9360 interface even no one is connected.
     *
     * @return {@link Optional} UUID of LAN9360 interface.
     */
    @Override
    public Optional<ParcelUuid> getEavbUuid() {
        return mAvbInterfaceEntityProvider.getEavbEntity().map(Entity::getId);
    }
}
