/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFLinkListener.ON_ADD_MONITORING_TARGET;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFLinkListener.ON_ADD_UNKNOWN_INTERFACE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFLinkListener.ON_REMOVE_LINK_MONITORING_TARGET;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.NativeIFLinkListener.ON_REMOVE_UNKNOWN_INTERFACE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;

import android.annotation.NonNull;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.LinkEventListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import java.util.Collections;
import java.util.List;

/** Class used for listen for native interface. */
public final class NativeIFLinkListener extends LinkEventListenerAdapter {

    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger(NativeIFLinkListener.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    private final ChainHolder mChainHolder;
    private final NativeIFPlugin mPlugin;
    private final ExtNetworkControllerManager mController =
            ExtNetworkControllerManager.getInstance();

    public NativeIFLinkListener(@NonNull ChainHolder chainHolder, @NonNull NativeIFPlugin plugin) {
        mChainHolder = chainHolder;
        mPlugin = plugin;
    }

    @Override
    public void onAddMonitoringTarget(ParcelUuid uuid) {
        mLogger.d("-> onAddMonitoringTarget( ParcelUuid = " + shortenUuid(uuid) + " )");
        mLogWrapper.d(ON_ADD_MONITORING_TARGET).add(uuid).write();
        List<Entity> links = Collections.emptyList();
        try {
            links =
                    mController
                            .getService()
                            .getEntitiesByQuery(new EntityQuery().isLink().eqId(uuid));
        } catch (RemoteException e) {
            mLogger.d("-> onAddMonitoringTarget. remote exception: " + e.getMessage());
        }

        if (links.isEmpty()) {
            mPlugin.registerPostponedChains();
        } else {
            mLogger.d(
                    "-> onAddMonitoringTarget. entity is still registered. something gone horribly wrong");
        }
    }
    /**
     * Add unknown interface eventAdd unknown interface event
     *
     * @param ifname interface name
     */
    @Override
    public void onAddUnknownInterface(String ifname) {
        mLogger.d("-> onAddUnknownInterface( ifname = " + ifname + " )");
        mLogWrapper.d(ON_ADD_UNKNOWN_INTERFACE).add(ifname).write();
        mPlugin.registerPostponedChains();
    }

    /**
     * Remove monitoring target event
     *
     * @param uuid UUID of the monitoring target
     */
    @Override
    public void onRemoveLinkMonitoringTarget(ParcelUuid uuid) {
        mLogger.d("-> onRemoveLinkMonitoringTarget( " + shortenUuid(uuid) + " )");
        mLogWrapper.d(ON_REMOVE_LINK_MONITORING_TARGET).add(uuid).write();

        mPlugin.removeEntity(uuid);
    }

    @Override
    public void onRemoveUnknownInterface(String ifname) {
        mLogger.d("-> onRemoveUnknownInterface( " + ifname + " )");
        mLogWrapper.d(ON_REMOVE_UNKNOWN_INTERFACE).add(ifname).write();
        List<Entity> links = Collections.emptyList();
        try {
            links =
                    mController
                            .getService()
                            .getEntitiesByQuery(
                                    new EntityQuery().isLink().matchExtraData(IFNAME, ifname));
        } catch (RemoteException e) {
            mLogger.d("-> onRemoveUnknownInterface. remote exception: " + e.getMessage());
        }
        if (!links.isEmpty()) {
            ParcelUuid uuid = links.get(0).getId();
            mLogger.d("-> onRemoveUnknownInterface. link found: " + shortenUuid(uuid));
            mPlugin.removeEntity(links.get(0).getId());
        } else {
            mLogger.d("-> onRemoveUnknownInterface. Entity for " + ifname + " is not registered");
        }
    }
}
