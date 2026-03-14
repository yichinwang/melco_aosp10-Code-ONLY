/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_LINK_LISTENER_EVENT;

import android.annotation.NonNull;
import android.net.LinkAddress;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.LinkEventListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.DeviceMatcher;
import com.mitsubishielectric.ahu.efw.pppconservice.PppLogWrapper;
import java.util.concurrent.Semaphore;

public final class PppLinkListener extends LinkEventListenerAdapter {

    private final PppLogWrapper mLog = new PppLogWrapper();
    private final Semaphore mSemaphore;
    private final Entity mEntity;
    private final boolean mIsAvailable;

    private boolean mLinkUp;
    private boolean mIpAddressSetUp;

    PppLinkListener(@NonNull Entity entity, boolean isAvailable, @NonNull Semaphore semaphore) {
        mEntity = entity;
        mIsAvailable = isAvailable;
        mSemaphore = semaphore;
        mLinkUp = !isAvailable;
        mIpAddressSetUp = !isAvailable;
    }

    @Override
    public void onChangeLinkState(ParcelUuid parcelUuid, boolean isUp) {
        if (isExpectedUuid(parcelUuid)) {
            mLog.i(PPP_LINK_LISTENER_EVENT, "onChangeLinkState: " + parcelUuid + ", " + isUp);
            handleLinkStateUpdate(isUp);
        }
    }

    @Override
    public void onChangeLinkStateUnknownInterface(String ifname, boolean isUp) {
        NetworkDeviceInformation deviceInformation = DeviceMatcher.matchDevice(mEntity);
        if (isDeviceFound(deviceInformation, ifname) || isIfnameMatch(ifname)) {
            mLog.i(
                    PPP_LINK_LISTENER_EVENT,
                    "onChangeLinkStateUnknownInterface: " + ifname + ", " + isUp);
            handleLinkStateUpdate(isUp);
        }
    }

    @Override
    public void onIpAddrAttach(ParcelUuid parcelUuid, LinkAddress linkAddress) {
        if (isExpectedUuid(parcelUuid)) {
            mLog.i(PPP_LINK_LISTENER_EVENT, "onIpAddrAttach: " + parcelUuid);
            handleIpAddressUpdate(true);
        }
    }

    @Override
    public void onIpAddrAttachUnknownInterface(String ifname, LinkAddress linkAddress) {
        NetworkDeviceInformation deviceInformation = DeviceMatcher.matchDevice(mEntity);
        if (isDeviceFound(deviceInformation, ifname)) {
            mLog.i(PPP_LINK_LISTENER_EVENT, "onIpAddrAttachUnknownInterface: " + ifname);
            handleIpAddressUpdate(true);
        }
    }

    @Override
    public void onIpAddrDetach(ParcelUuid parcelUuid, LinkAddress linkAddress) {
        if (isExpectedUuid(parcelUuid)) {
            mLog.i(PPP_LINK_LISTENER_EVENT, "onIpAddrDetach: " + parcelUuid);
            handleIpAddressUpdate(false);
        }
    }

    @Override
    public void onIpAddrDetachUnknownInterface(String ifname, LinkAddress linkAddress) {
        if (isIfnameMatch(ifname)) {
            mLog.i(PPP_LINK_LISTENER_EVENT, "onIpAddrDetachUnknownInterface: " + ifname);
            handleIpAddressUpdate(false);
        }
    }

    @Override
    public void onRemoveLinkMonitoringTarget(ParcelUuid uuid) {
        if (isExpectedUuid(uuid)) {
            mLog.i(PPP_LINK_LISTENER_EVENT, "onRemoveLinkMonitoringTarget: " + uuid);
            notifyPppInterfaceRemoved();
        }
    }

    @Override
    public void onRemoveUnknownInterface(String ifname) {
        if (isIfnameMatch(ifname)) {
            mLog.i(PPP_LINK_LISTENER_EVENT, "onRemoveUnknownInterface: " + ifname);
            notifyPppInterfaceRemoved();
        }
    }

    private boolean isIfnameMatch(String ifname) {
        return ifname.equals(mEntity.getExtraData(Constants.ExtraData.IFNAME));
    }

    private boolean isDeviceFound(NetworkDeviceInformation deviceInformation, String ifname) {
        return deviceInformation != null && ifname.equals(deviceInformation.getIfname());
    }

    private boolean isExpectedUuid(ParcelUuid uuid) {
        return mEntity.getId().equals(uuid);
    }

    private void handleLinkStateUpdate(boolean isUp) {
        mLinkUp = isUp;
        notifyIfPppStateChanged();
    }

    private void handleIpAddressUpdate(boolean isAddressSet) {
        mIpAddressSetUp = isAddressSet;
        notifyIfPppStateChanged();
    }

    private void notifyPppInterfaceRemoved() {
        if (!mIsAvailable) {
            mLog.i(PPP_LINK_LISTENER_EVENT, "notifying PPP interface removed");
            mSemaphore.release();
        }
    }

    private void notifyIfPppStateChanged() {
        boolean expectedState = mIsAvailable;
        if (mLinkUp == expectedState && mIpAddressSetUp == expectedState) {
            mLog.i(PPP_LINK_LISTENER_EVENT, "notifying PPP state change: " + expectedState);
            mSemaphore.release();
        }
    }
}
