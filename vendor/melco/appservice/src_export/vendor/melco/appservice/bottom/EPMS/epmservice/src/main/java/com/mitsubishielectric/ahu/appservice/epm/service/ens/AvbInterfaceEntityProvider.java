/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.AIEP_ENS_RETURN_NO_AVB_ENTITY;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.AIEP_EXTNETWORKMANAGER_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.TAG_EPMS_AVBINTERFACEENTITYPROVIDER;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;
import java.util.Optional;

/**
 * AvbDeviceInfoProvider class provide interface name, status and UUID for eAVB LAN9360 device
 * connection.
 */
public final class AvbInterfaceEntityProvider implements IAvbInterfaceEntityProvider {
    private final IExtNetworkServiceBinder mExtNetworkManager;
    private final EntityQuery mEntityQuery;

    public AvbInterfaceEntityProvider(
            IExtNetworkServiceBinder extNetworkService, EntityQuery entityQuery) {
        mExtNetworkManager =
                Objects.requireNonNull(
                        extNetworkService,
                        TAG_EPMS_AVBINTERFACEENTITYPROVIDER + "ExtNetworkManager is NULL.");
        mEntityQuery =
                Objects.requireNonNull(
                        entityQuery, TAG_EPMS_AVBINTERFACEENTITYPROVIDER + "EntityQuery is NULL.");
    }

    @Override
    public Optional<Entity> getEavbEntity() {
        Optional<Entity> resultEntity = Optional.empty();

        try {
            resultEntity = mExtNetworkManager.getEntitiesByQuery(mEntityQuery).stream().findFirst();
            if (!resultEntity.isPresent()) {
                MLog.w(EPMS_FUNCTION_ID, AIEP_ENS_RETURN_NO_AVB_ENTITY);
            }
        } catch (RemoteException e) {
            logException(AIEP_EXTNETWORKMANAGER_EXCEPTION, e);
        }

        return resultEntity;
    }
}
