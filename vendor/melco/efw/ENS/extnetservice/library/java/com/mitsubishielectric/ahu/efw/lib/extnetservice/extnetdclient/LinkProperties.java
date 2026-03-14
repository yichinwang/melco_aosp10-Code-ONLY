/*
* Copyright (C) 2010 The Android Open Source Project
*
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*
*      http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.

* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import android.net.IpPrefix;
import android.net.LinkAddress;
import android.net.RouteInfo;
import android.os.Parcel;
import android.os.Parcelable;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import java.net.InetAddress;
import java.util.Collection;
import java.util.List;

public class LinkProperties implements Parcelable {

    public enum RouteType {
        UNICAST(android.net.RouteInfo.RTN_UNICAST),
        UNREACHABLE(android.net.RouteInfo.RTN_UNREACHABLE),
        THROW(android.net.RouteInfo.RTN_THROW);

        private int prop;

        RouteType(int p) {
            prop = p;
        }

        public int getInt() {
            return prop;
        }
    }

    public static final int INVALID_NETID = -1;

    private static final Logger mLog =
            new Logger(LinkProperties.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    private int mNetId;
    private int mInnerFlags;
    private android.net.LinkProperties mLinkProperties;

    private static final int AUTO_CONFIGURATION_FLAG = 0x1;
    private static final int AVAILABLE_FLAG = 0x2;

    public LinkProperties() {
        mNetId = INVALID_NETID;
        mLinkProperties = new android.net.LinkProperties();
    }

    public LinkProperties(LinkProperties src) {
        mInnerFlags = src.mInnerFlags;
        mNetId = src.mNetId;
        mLinkProperties = new android.net.LinkProperties(src.mLinkProperties);
    }

    public LinkProperties(android.net.LinkProperties src) {
        this();
        mLinkProperties = src;
    }

    private LinkProperties(Parcel in) {
        mInnerFlags = in.readInt();
        mNetId = in.readInt();
        mLinkProperties = android.net.LinkProperties.CREATOR.createFromParcel(in);
        mLog.d("new from parcel: " + this.toString());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        mLog.d("writeToParcel:" + this.toString());
        dest.writeInt(mInnerFlags);
        dest.writeInt(mNetId);
        mLinkProperties.writeToParcel(dest, flags);
    }

    public String toString() {
        // TODO FIXME temporary disabled due to migration on new platform
        //        return "[" + Integer.toHexString(mInnerFlags) + ", " + mNetId + "," +
        // mLinkProperties + "]";
        return "[" + Integer.toHexString(mInnerFlags) + ", " + mNetId + "]";
    }

    public void setAvailable(boolean available) {
        if (available) {
            mInnerFlags |= AVAILABLE_FLAG;
        } else {
            mInnerFlags &= ~AVAILABLE_FLAG;
        }
    }

    public boolean isAvailable() {
        return (mInnerFlags & AVAILABLE_FLAG) != 0;
    }

    public void setAutoConfiguration(boolean auto) {
        if (auto) {
            mInnerFlags |= AUTO_CONFIGURATION_FLAG;
        } else {
            mInnerFlags &= ~AUTO_CONFIGURATION_FLAG;
        }
    }

    public boolean getAutoConfiguration() {
        return (mInnerFlags & AUTO_CONFIGURATION_FLAG) != 0;
    }

    /**
     * Sets the android net id for this link.
     *
     * @param id net id for this link.
     */
    public void setNetID(int id) {
        mNetId = id;
    }

    public int getNetID() {
        return mNetId;
    }

    /**
     * Sets the interface name for this link. All {@link RouteInfo} already set for this will have
     * their interface changed to match this new value.
     *
     * @param iface The name of the network interface used for this link.
     */
    public void setInterfaceName(String iface) {
        mLinkProperties.setInterfaceName(iface);
    }

    /**
     * Gets the interface name for this link. May be {@code null} if not set.
     *
     * @return The interface name set for this link or {@code null}
     */
    public String getInterfaceName() {
        return mLinkProperties.getInterfaceName();
    }

    /**
     * Adds a {@link LinkAddress} to this {@code LinkProperties} if a {@link LinkAddress} of the
     * same address/prefix does not already exist. If it does exist it is replaced.
     *
     * @param address The {@code LinkAddress} to add.
     * @return true if {@code address} was added or updated, false otherwise.
     */
    public boolean addLinkAddress(LinkAddress address) {
        return mLinkProperties.addLinkAddress(address);
    }

    /**
     * Removes a {@link LinkAddress} from this {@code LinkProperties}. Specifically, matches and
     * {@link LinkAddress} with the same address and prefix.
     *
     * @param address A {@link LinkAddress} specifying the address to remove.
     * @return true if the address was removed, false if it did not exist.
     */
    public boolean removeLinkAddress(LinkAddress address) {
        return mLinkProperties.removeLinkAddress(address);
    }

    /**
     * Returns all the {@link LinkAddress} on this link. Typically a link will have one IPv4 address
     * and one or more IPv6 addresses.
     *
     * @return An unmodifiable {@link List} of {@link LinkAddress} for this link
     */
    public List<LinkAddress> getLinkAddresses() {
        return mLinkProperties.getLinkAddresses();
    }

    /**
     * Replaces the {@link LinkAddress} in this {@code LinkProperties} with the given {@link
     * Collection} of {@link LinkAddress}.
     *
     * @param addresses The {@link Collection} of {@link LinkAddress} to set in this object.
     */
    public void setLinkAddresses(Collection<LinkAddress> addresses) {
        mLinkProperties.setLinkAddresses(addresses);
    }

    /**
     * Adds the given {@link InetAddress} to the list of DNS servers, if not present.
     *
     * @param dnsServer The {@link InetAddress} to add to the list of DNS servers.
     * @return true if the DNS server was added, false if it was already present.
     */
    public boolean addDnsServer(InetAddress dnsServer) {
        return mLinkProperties.addDnsServer(dnsServer);
    }

    /**
     * Removes the given {@link InetAddress} from the list of DNS servers.
     *
     * @param dnsServer The {@link InetAddress} to remove from the list of DNS servers.
     * @return true if the DNS server was removed, false if it did not exist
     */
    public boolean removeDnsServer(InetAddress dnsServer) {
        return mLinkProperties.removeDnsServer(dnsServer);
    }

    /**
     * Replaces the DNS servers in this {@code LinkProperties} with the given {@link Collection} of
     * {@link InetAddress} objects.
     *
     * @param dnsServers The {@link Collection} of DNS servers to set in this object.
     */
    public void setDnsServers(Collection<InetAddress> dnsServers) {
        mLinkProperties.setDnsServers(dnsServers);
    }

    /**
     * Returns all the {@link InetAddress} for DNS servers on this link.
     *
     * @return An unmodifiable {@link List} of {@link InetAddress} for DNS servers on this link.
     */
    public List<InetAddress> getDnsServers() {
        return mLinkProperties.getDnsServers();
    }

    public void setDomains(String domains) {
        mLinkProperties.setDomains(domains);
    }

    public String getDomains() {
        return mLinkProperties.getDomains();
    }

    /**
     * Adds route to the specified interface
     *
     * @param ipPrefix - where to set the route, may have IP only (e.g ""0.0.0.0"") or IP+prefix
     *     (e.g. ""192.168.111.0/24"")
     * @param gateway - specified gateway for the route
     * @param iface - specified interface for the route
     * @param type - is a route type, defined by enum
     * @return {@code false} if the route was already present, {@code true} if it was added.
     */
    public static RouteInfo newRouteInfo(
            String ipPrefix, InetAddress gateway, String iface, RouteType type) {
        IpPrefix prefix = new IpPrefix(ipPrefix);
        int typeInt = type.getInt();
        return new RouteInfo(prefix, gateway, iface, typeInt);
    }

    public boolean addRoute(String ipPrefix, InetAddress gateway, String iface, RouteType type) {
        RouteInfo route = newRouteInfo(ipPrefix, gateway, iface, type);
        return mLinkProperties.addRoute(route);
    }

    /**
     * Adds a {@link RouteInfo} to this {@code LinkProperties}, if not present. If the {@link
     * RouteInfo} had an interface name set and that differs from the interface set for this {@code
     * LinkProperties} an {@link IllegalArgumentException} will be thrown. The proper course is to
     * add either un-named or properly named {@link RouteInfo}.
     *
     * @param r A {@link RouteInfo} to add to this object.
     * @return {@code false} if the route was already present, {@code true} if it was added.
     */
    public boolean addRoute(RouteInfo r) {
        return mLinkProperties.addRoute(r);
    }

    /**
     * Removes a {@link RouteInfo} from this {@code LinkProperties}, if present. The route must
     * specify an interface and the interface must match the interface of this {@code
     * LinkProperties}, or it will not be removed.
     *
     * @param r A {@link RouteInfo} to remove from this object.
     * @return {@code true} if the route was removed, {@code false} if it was not present.
     */
    public boolean removeRoute(RouteInfo r) {
        return mLinkProperties.removeRoute(r);
    }

    /** Removes all existing routes from this object */
    public void clearRoutes() {
        boolean result = true;
        while (!getRoutes().isEmpty() && result) {
            RouteInfo r = mLinkProperties.getRoutes().get(0);
            result = removeRoute(r);
            mLog.d("Removing route: " + r + " Result: " + result);
        }
    }

    /**
     * Adds the given {@link InetAddress} to the list of DNS servers, if not present.
     *
     * @param dnsServer The {@link InetAddress} to add to the list of DNS servers.
     * @return true if the DNS server was added, false if it was already present.
     */
    public boolean addDns(InetAddress dnsServer) {
        return mLinkProperties.addDnsServer(dnsServer);
    }

    /**
     * Returns all the {@link RouteInfo} set on this link.
     *
     * @return An unmodifiable {@link List} of {@link RouteInfo} for this link.
     */
    public List<RouteInfo> getRoutes() {
        return mLinkProperties.getRoutes();
    }

    /**
     * Returns android.net.LinkProperties
     *
     * @return {@link android.net.LinkProperties} AOSP's LinkProperties instance
     */
    public android.net.LinkProperties getSystemRepresentation() {
        return mLinkProperties;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<LinkProperties> CREATOR =
            new Parcelable.Creator<LinkProperties>() {
                public LinkProperties createFromParcel(Parcel in) {
                    return new LinkProperties(in);
                }

                public LinkProperties[] newArray(int size) {
                    return new LinkProperties[size];
                }
            };
}
