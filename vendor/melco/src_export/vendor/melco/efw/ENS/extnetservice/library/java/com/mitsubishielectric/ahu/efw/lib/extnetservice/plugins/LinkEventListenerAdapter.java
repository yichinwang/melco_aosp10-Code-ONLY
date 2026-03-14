package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins;

import android.net.LinkAddress;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;

/**
 * Default listener for Plugins. It is used when plugin does not need to register any listeners.
 * Should be base for all custom LinkEventListener's.
 */
public class LinkEventListenerAdapter extends ILinkEventListener.Stub {

    /**
     * Add monitoring target event
     *
     * @param uuid - UUID of the monitoring target
     */
    @Override
    public void onAddMonitoringTarget(ParcelUuid uuid) {
        // It's default implementation of method onAddMonitoringTarget.
        // Must be redefined if needed.
    }

    /**
     * Add unknown interface eventAdd unknown interface event
     *
     * @param ifname interface name
     */
    @Override
    public void onAddUnknownInterface(String ifname) {
        // It's default implementation of method onAddUnknownInterface.
        // Must be redefined if needed.
    }

    /**
     * Link state changed event
     *
     * @param ifname interface name
     * @param isUp if true - link is up, otherwise - link is down
     */
    @Override
    public void onChangeLinkStateUnknownInterface(String ifname, boolean isUp) {
        // It's default implementation of method onChangeLinkState.
        // Must be redefined if needed.
    }

    /**
     * IP address added event
     *
     * @param ifname interface name
     * @param addr link address
     */
    @Override
    public void onIpAddrAttachUnknownInterface(String ifname, LinkAddress addr) {
        // It's default implementation of method onIpAddrAttach.
        // Must be redefined if needed.
    }

    /**
     * IP address removed event
     *
     * @param ifname interface name
     * @param addr link address
     */
    @Override
    public void onIpAddrDetachUnknownInterface(String ifname, LinkAddress addr) {
        // It's default implementation of method onIpAddrDetach.
        // Must be redefined if needed.
    }

    /**
     * Link state changed event
     *
     * @param uuid UUID of the link
     * @param isUp if true - link is up, otherwise - link is down
     */
    @Override
    public void onChangeLinkState(ParcelUuid uuid, boolean isUp) {
        // It's default implementation of method onChangeLinkState.
        // Must be redefined if needed.
    }

    /**
     * IP address added event
     *
     * @param uuid UUID of the link
     * @param addr link address
     */
    @Override
    public void onIpAddrAttach(ParcelUuid uuid, LinkAddress addr) {
        // It's default implementation of method onIpAddrAttach.
        // Must be redefined if needed.
    }

    /**
     * IP address removed event
     *
     * @param uuid UUID of the link
     * @param addr link address
     */
    @Override
    public void onIpAddrDetach(ParcelUuid uuid, LinkAddress addr) {
        // It's default implementation of method onIpAddrDetach.
        // Must be redefined if needed.
    }

    /**
     * Remove monitoring target event
     *
     * @param uuid UUID of the monitoring target
     */
    @Override
    public void onRemoveLinkMonitoringTarget(ParcelUuid uuid) {
        // It's default implementation of method onRemoveLinkMonitoringTarget.
        // Must be redefined if needed.
    }

    /**
     * Remove unknown interface event
     *
     * @param ifname interface name
     */
    @Override
    public void onRemoveUnknownInterface(String ifname) {
        // It's default implementation of method onRemoveUnknownInterface. Must be redefined if
        // needed.
    }
}
