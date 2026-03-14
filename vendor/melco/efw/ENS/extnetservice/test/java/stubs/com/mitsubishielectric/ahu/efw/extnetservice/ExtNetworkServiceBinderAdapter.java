package com.mitsubishielectric.ahu.efw.extnetservice;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ExtNetworkServiceBinderAdapter extends IExtNetworkServiceBinder.Stub {

    @Override
    public List<Entity> getEntitiesByQuery(EntityQuery entityQuery) {
        return Collections.emptyList();
    }

    @Override
    public Entity getEntity(ParcelUuid parcelUuid) {
        return null;
    }

    @Override
    public List<Entity> getLowerEntities(ParcelUuid parcelUuid) {
        return Collections.emptyList();
    }

    @Override
    public List<NetworkDeviceInformation> getAllNetworksDeviceInformation() {
        return Collections.emptyList();
    }

    @Override
    public NetworkDeviceInformation getNetworkDeviceInformation(String ifname) {
        return null;
    }

    @Override
    public List<Entity> getUpperEntities(ParcelUuid parcelUuid) {
        return Collections.emptyList();
    }

    @Override
    public int registerEntityEventListener(
            IEntityEventListener iEntityEventListener, EntityQuery entityQuery) {
        return 0;
    }

    @Override
    public int registerLinkEventListener(
            ILinkEventListener iLinkEventListener, EntityQuery entityQuery) {
        return 0;
    }

    @Override
    public int registerPlugin(IExtNetworkPlugin iExtNetworkPlugin) {
        return 0;
    }

    @Override
    public int unregisterEntityEventListener(IEntityEventListener iEntityEventListener) {
        return 0;
    }

    @Override
    public int unregisterLinkEventListener(ILinkEventListener iLinkEventListener) {
        return 0;
    }

    @Override
    public int updateEntityEventFilter(
            IEntityEventListener iEntityEventListener, EntityQuery entityQuery) {
        return 0;
    }

    @Override
    public int getLinkProperties(String s, ILinkPropertiesCallback iLinkPropertiesCallback) {
        return 0;
    }

    @Override
    public Map getNetworkInterfaces() {
        return Collections.emptyMap();
    }
}
