/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient;

import java.net.NetworkInterface;
import java.net.SocketException;

public final class NetworkInterfaceProvider {
    public NetworkInterface getByName(String name) throws SocketException {
        return NetworkInterface.getByName(name);
    }
}
