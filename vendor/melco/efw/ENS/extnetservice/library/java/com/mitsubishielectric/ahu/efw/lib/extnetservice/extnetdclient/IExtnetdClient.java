/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import android.support.annotation.NonNull;
import android.support.annotation.RequiresPermission;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import java.util.List;
import java.util.Map;

public interface IExtnetdClient {

    /**
     * Adds route to the specified interface
     *
     * @param route - LinuxRoute structure with route data
     * @param callback is callback for processing result of operation
     */
    void addRoute(LinuxRoute route, IResultCallback callback);

    /**
     * Remove network route. Opposite method for #addRoute
     *
     * @param route - LinuxRoute structure with route data
     * @param callback is callback for processing result of operation
     */
    void removeRoute(LinuxRoute route, IResultCallback callback);

    /**
     * Add a new routing policy rule
     *
     * @param rule structure representing Ip rule parameters
     * @param callback is callback for processing result of operation
     */
    void addIpRule(LinuxIpRule rule, IResultCallback callback);

    /**
     * Delete routing policy rule. Opposite method for #addIpRule
     *
     * @param rule structure representing Ip rule parameters
     * @param callback is callback for processing result of operation
     */
    void removeIpRule(LinuxIpRule rule, IResultCallback callback);

    /**
     * Creates new VLAN interface
     *
     * @param iface - physical inteface that will be used for VLAN
     * @param vlanId - ID for the VLAN interface
     * @param callback - callback for processing the result of operation
     */
    void addVlan(String iface, int vlanId, IResultCallback callback);

    /**
     * Request for add iptables rule
     *
     * @param rule - is a rule for the iptables, defined by NetFilterCommand class
     * @param callback - callback for processing the result of operation
     */
    void addIpFilter(NetFilterCommand rule, IResultCallback callback);

    /**
     * Request for remove iptables rule
     *
     * @param rule - is a rule for the iptables, defined by NetFilterCommand class
     * @param callback - callback for processing the result of operation
     */
    void removeIpFilter(NetFilterCommand rule, IResultCallback callback);

    /**
     * Returns detailed information of all available networks
     *
     * @return - list with detailed info
     */
    List<NetworkDeviceInformation> getAllNetworkDeviceInformation();

    /**
     * Returns detailed information for the specified network interface
     *
     * @param iface - specified interface name
     * @return detailed info about specified interface
     */
    NetworkDeviceInformation getNetworkDeviceInformation(String iface);

    /**
     * Returns all network interfaces
     *
     * @return - map of available interfaces and their status, true - if link up, false - if link
     *     down
     */
    Map<String, Boolean> getNetworkInterfaces();

    /**
     * Removes VLAN interface
     *
     * @param iface - specified VLAN interface
     * @param callback - callback for processing the result of operation
     */
    void removeVlan(String iface, IResultCallback callback);

    /**
     * Set link properties for the specified interface (encapsulated to LinkProperties)
     *
     * @param props - new link properties
     * @return resultCode - operation result code
     */
    void setLinkProperties(LinkProperties props, IResultCallback callback);

    /**
     * Get link properties of the specified interface
     *
     * @param iface - specified interface
     * @param callback - functional interface which receives LinkProperties instance
     * @return resultCode - operation result code
     */
    int getLinkProperties(String iface, ILinkPropertiesCallback callback);

    /**
     * Set interface status to up/down
     *
     * @param iface is an interface name
     * @param status is an interface status
     * @param callback is a callback to process result of operation
     */
    void setInterfaceStatus(String iface, boolean status, IResultCallback callback);

    /**
     * Add ppp connection
     *
     * @param pppConnectionCommand configuration for staring ppp connection
     * @param callback is a callback method to process result of operation
     */
    @RequiresPermission(Constants.MELCO_ENS_PPP_CONTROL)
    void addPpp(PppConnectionCommand pppConnectionCommand, IResultCallback callback);

    /**
     * Remove ppp connection. This is opposite method for #addPpp
     *
     * @param pppId is an id of ppp connection
     * @param callback is a callback to process result of operation
     */
    @RequiresPermission(Constants.MELCO_ENS_PPP_CONTROL)
    void removePpp(int pppId, IResultCallback callback);

    /**
     * Sets/clears particular serial modem control flag.
     *
     * @param ttyPath is a path to serial modem device
     * @param flagName is a target modem control flag to change
     * @param flagValue is a representation of modem control flag operation. In case of 'true'
     *     related flag will be set. In case of 'false' flag will be cleared.
     * @param callback is a callback to process result of operation
     */
    void changeModemControlFlag(
            String ttyPath, String flagName, boolean flagValue, IResultCallback callback);

    /**
     * Gets serial modem control flags.
     *
     * @param ttyPath is a path to serial modem device
     * @param callback is a callback to process result of operation. ioctl execution result (flags
     *     values) will be passed by this callback.
     */
    void getModemControlFlags(String ttyPath, IResultCallback callback);

    /**
     * Add a new ARP table entry
     *
     * @param arpEntry structure representing ARP table entry
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback parameter is null
     */
    void addArpEntry(ArpEntry arpEntry, IResultCallback callback);

    /**
     * Delete existing ARP table entry. Opposite method for #addArpEntry
     *
     * @param arpEntry structure representing ARP table entry
     * @param callback is callback for processing result of operation
     * @throws IllegalArgumentException if callback parameter is null
     * @see #addArpEntry
     */
    void removeArpEntry(ArpEntry arpEntry, IResultCallback callback);

    /**
     * Sets mac address of network interface
     *
     * @param iface is a target network interface
     * @param mac is a mac address value
     * @param callback is a callback to process result of operation.
     */
    void setMacAddress(
            @NonNull String iface, @NonNull String mac, @NonNull IResultCallback callback);

    /**
     * Sets mtu of network interface
     *
     * @param iface is a target network interface
     * @param mtu is a mtu value
     * @param callback is a callback to process result of operation.
     */
    void setMtu(@NonNull String iface, int mtu, @NonNull IResultCallback callback);
}
