/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient;

import static org.junit.Assert.assertNull;

import java.net.SocketException;
import org.junit.Test;

public class NetworkInterfaceProviderTest {
    private static final String IFNAME = "ifname";

    @Test
    public void testGetNetworkInterface() throws SocketException {
        NetworkInterfaceProvider provider = new NetworkInterfaceProvider();
        assertNull(null, provider.getByName(IFNAME));
    }
}
