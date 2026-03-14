/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNonNull;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.content.Context;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import java.util.List;
import java.util.Map;

/** IExtNetworkServiceBinder implementation for ExtNetworkService */
public class ExtNetworkServiceBinder extends IExtNetworkServiceBinder.Stub {

    private final LinkMonitor mMonitor;
    private final EntityManager mEntityManager;
    private final ExtNetworkService mService;
    private final IExtnetdClient mClient;
    private final Context mContext;

    /**
     * ExtNetworkServiceBinder constructor
     *
     * @param monitor LinkMonitor instance
     * @param entityManager EntityManager instance
     * @param service ExtNetworkService instance
     * @param client IExtnetdClient interface
     */
    public ExtNetworkServiceBinder(
            @NonNull LinkMonitor monitor,
            @NonNull EntityManager entityManager,
            @NonNull ExtNetworkService service,
            @NonNull IExtnetdClient client,
            @NonNull Context context) {
        mMonitor = monitor;
        mEntityManager = entityManager;
        mService = service;
        mClient = client;
        mContext = context;
    }

    @Override
    public List<Entity> getEntitiesByQuery(@Nullable EntityQuery entityQuery) {
        enforceEnsAccessPermission("getEntitiesByQuery()");
        return mEntityManager.getEntitiesByQuery(entityQuery);
    }

    @Override
    public Entity getEntity(@NonNull ParcelUuid parcelUuid) {
        enforceEnsAccessPermission("getEntity()");
        Entity result = null;
        if (isNonNull(parcelUuid)) {
            List<Entity> entities =
                    mEntityManager.getEntitiesByQuery(new EntityQuery().eqId(parcelUuid));
            if (!entities.isEmpty()) {
                result = entities.iterator().next();
            }
        }
        return result;
    }

    @Override
    public List<Entity> getLowerEntities(@NonNull ParcelUuid parcelUuid) {
        enforceEnsAccessPermission("getLowerEntities()");
        return mEntityManager.getLowerEntities(parcelUuid);
    }

    @Override
    @NonNull
    public List<NetworkDeviceInformation> getAllNetworksDeviceInformation() {
        enforceEnsAccessPermission("getAllNetworksDeviceInformation()");
        return mClient.getAllNetworkDeviceInformation();
    }

    @Override
    @NonNull
    public NetworkDeviceInformation getNetworkDeviceInformation(@NonNull String ifname) {
        enforceEnsAccessPermission("getNetworkDeviceInformation()");
        return mClient.getNetworkDeviceInformation(ifname);
    }

    @Override
    @NonNull
    public List<Entity> getUpperEntities(@NonNull ParcelUuid parcelUuid) {
        enforceEnsAccessPermission("getUpperEntities()");
        return mEntityManager.getUpperEntities(parcelUuid);
    }

    @Override
    @NonNull
    public int registerEntityEventListener(
            @NonNull IEntityEventListener listener, @Nullable EntityQuery filter) {
        enforceEnsAccessPermission("registerEntityEventListener()");
        ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
        if (isNonNull(listener)) {
            result = mEntityManager.registerListener(listener, filter);
        }
        return result.getCode();
    }

    @Override
    public int registerLinkEventListener(
            @NonNull ILinkEventListener iLinkEventListener, @NonNull EntityQuery entityQuery) {
        enforceEnsAccessPermission("registerLinkEventListener()");
        return mMonitor.registerLinkEventListener(iLinkEventListener, entityQuery);
    }

    @Override
    public int registerPlugin(IExtNetworkPlugin iExtNetworkPlugin) {
        enforceEnsControlPermission("registerPlugin()");
        return mService.registerPlugin(iExtNetworkPlugin);
    }

    @Override
    public int unregisterEntityEventListener(IEntityEventListener listener) {
        enforceEnsAccessPermission("unregisterEntityEventListener()");
        ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
        if (listener != null) {
            result = mEntityManager.unregisterListener(listener);
        }
        return result.getCode();
    }

    @Override
    public int unregisterLinkEventListener(@NonNull ILinkEventListener iLinkEventListener) {
        enforceEnsAccessPermission("unregisterLinkEventListener()");
        return mMonitor.unregisterLinkEventListener(iLinkEventListener);
    }

    @Override
    public int updateEntityEventFilter(IEntityEventListener listener, EntityQuery filter) {
        enforceEnsAccessPermission("updateEntityEventFilter()");
        ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
        if (listener != null) {
            result = mEntityManager.updateListener(listener, filter);
        }
        return result.getCode();
    }

    @Override
    public int getLinkProperties(String iface, ILinkPropertiesCallback iLinkPropertiesCallback) {
        enforceEnsAccessPermission("getLinkProperties");
        return mClient.getLinkProperties(iface, iLinkPropertiesCallback);
    }

    @Override
    public Map<String, Boolean> getNetworkInterfaces() {
        enforceEnsAccessPermission("getNetworkInterfaces()");
        return mClient.getNetworkInterfaces();
    }

    private void enforceEnsAccessPermission(String caller) {
        mContext.enforceCallingOrSelfPermission(Constants.MELCO_ENS_ACCESS, caller);
    }

    private void enforceEnsControlPermission(String caller) {
        mContext.enforceCallingOrSelfPermission(Constants.MELCO_ENS_CONTROL, caller);
    }
}
