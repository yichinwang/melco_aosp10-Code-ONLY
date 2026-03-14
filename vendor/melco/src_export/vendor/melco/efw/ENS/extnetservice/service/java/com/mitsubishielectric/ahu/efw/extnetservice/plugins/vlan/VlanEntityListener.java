/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanEntityListener.ON_ADD;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanEntityListener.ON_REMOVE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.VLAN_IFNAME;

import android.annotation.NonNull;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.EntityEventListenerAdapter;

public class VlanEntityListener extends EntityEventListenerAdapter {

    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger(VlanEntityListener.class.getSimpleName(), Constants.PumlTags.TAG_SERVICE);
    private final ExtNetworkManager mManager = ExtNetworkManager.getInstance();
    private VlanPlugin mVlanPlugin;

    public VlanEntityListener(@NonNull VlanPlugin vlanPlugin) {
        mVlanPlugin = vlanPlugin;
    }

    @Override
    public void onAdd(ParcelUuid parcelUuid) {
        mLogger.d("onAdd()");
        mLogWrapper.d(ON_ADD).add(parcelUuid).write();
        processEvent(parcelUuid, true);
    }

    @Override
    public void onRemove(ParcelUuid parcelUuid) {
        mLogger.d("onRemove()");
        mLogWrapper.d(ON_REMOVE).add(parcelUuid).write();
        processEvent(parcelUuid, false);
    }

    private void processEvent(ParcelUuid parcelUuid, boolean addFlag) {
        Entity link = mManager.getEntity(parcelUuid);
        if (link != null) {
            boolean hasIfname = link.hasExtraData(VLAN_IFNAME);
            if (addFlag ^ hasIfname) {
                if (addFlag) {
                    mVlanPlugin.addVlanByEntity(link);
                } else {
                    mVlanPlugin.removeVlanByEntity(link);
                }
            }
        } else {
            mLogger.d("Can't find link in entityManager with uuid:" + parcelUuid);
        }
    }
}
