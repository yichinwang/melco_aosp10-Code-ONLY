package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;

import java.net.InetAddress;
import java.net.UnknownHostException;
import junit.framework.TestCase;
import libcore.net.InetAddressUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(InetAddressUtils.class)
public class NetUtilsTest extends TestCase {

    @Test
    public void testValidateIpAddressPass() {
        String ipAddress = NetUtils.validateIpAddress("");
        assertEquals("", ipAddress);

        ipAddress = NetUtils.validateIpAddress("192.168.1.0");
        assertEquals("192.168.1.0", ipAddress);

        ipAddress = NetUtils.validateIpAddress("192.168.1.0/8");
        assertEquals("192.168.1.0/8", ipAddress);

        ipAddress = NetUtils.validateIpAddress("172.16.180.22");
        assertEquals("172.16.180.22", ipAddress);

        ipAddress = NetUtils.validateIpAddress("172.16.180.22/24");
        assertEquals("172.16.180.22/24", ipAddress);

        ipAddress = NetUtils.validateIpAddress("67E5:9C54:1:1:0:1280:97AF:1");
        assertEquals("67E5:9C54:1:1:0:1280:97AF:1", ipAddress);

        ipAddress = NetUtils.validateIpAddress("67E5:9C54:1:1:0:1280:97AF:1/64");
        assertEquals("67E5:9C54:1:1:0:1280:97AF:1/64", ipAddress);
    }

    @Test
    public void testValidateIpAddressFail() {
        Exception exception = null;

        PowerMockito.mockStatic(InetAddressUtils.class);
        try {

            PowerMockito.when(InetAddressUtils.parseNumericAddress(anyString()))
                    .thenReturn(InetAddress.getByName("192.168.0.1"))
                    .thenReturn(InetAddress.getByName("67E5:9C54:1:1:0:1280:97AF:1"));
        } catch (UnknownHostException ex) {
        }

        exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> {
                            NetUtils.validateIpAddress("192.168.1.1/32");
                        });
        assertTrue(exception.getMessage().contains("Prefix incorrect"));

        exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> {
                            NetUtils.validateIpAddress("67E5:9C54:1:1:0:1280:97AF:1/128");
                        });
        assertTrue(exception.getMessage().contains("Prefix incorrect"));
    }

    @Test
    public void testValidateRoutingTableNamePass() {
        String table = NetUtils.validateRoutingTableName("");
        assertEquals("", table);

        table = NetUtils.validateRoutingTableName("local");
        assertEquals("local", table);

        table = NetUtils.validateRoutingTableName("main");
        assertEquals("main", table);

        table = NetUtils.validateRoutingTableName("default");
        assertEquals("default", table);

        table = NetUtils.validateRoutingTableName("1");
        assertEquals("1", table);

        table = NetUtils.validateRoutingTableName("255");
        assertEquals("255", table);
    }

    @Test
    public void testValidateRoutingTableNameFail() {
        Exception exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> {
                            NetUtils.validateRoutingTableName("0");
                        });
        assertTrue(exception.getMessage().contains("wrong table number"));

        exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> {
                            NetUtils.validateRoutingTableName("256");
                        });
        assertTrue(exception.getMessage().contains("wrong table number"));

        exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> {
                            NetUtils.validateRoutingTableName("local1");
                        });
        assertTrue(exception.getMessage().contains("wrong table name"));

        exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> {
                            NetUtils.validateRoutingTableName("table");
                        });
        assertTrue(exception.getMessage().contains("wrong table name"));
    }

    @Test
    public void testIsIpv6Fail() {

        boolean isIpV6;

        isIpV6 = NetUtils.isIpv6("172.24.175.300/24");
        assertFalse(isIpV6);

        isIpV6 = NetUtils.isIpv6("192.168.256.1");
        assertFalse(isIpV6);

        isIpV6 = NetUtils.isIpv6("fe805::/64");
        assertFalse(isIpV6);

        isIpV6 = NetUtils.isIpv6("fe805::FFFFF");
        assertFalse(isIpV6);
    }
}
