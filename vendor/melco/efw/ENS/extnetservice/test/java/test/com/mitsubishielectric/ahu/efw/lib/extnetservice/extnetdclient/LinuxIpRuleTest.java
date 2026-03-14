package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;

import android.os.Parcel;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.TestUtils;
import java.net.Inet6Address;
import java.net.InetAddress;
import libcore.net.InetAddressUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(InetAddressUtils.class)
public class LinuxIpRuleTest {

    @Test
    public void testValidateRouteTableNameFail() {
        // incorrect table name
        checkIllegalArgumentException("", "192.168.0.1", "table");

        // incorrect table name
        checkIllegalArgumentException("", "192.168.0.1", "my_table");

        // incorrect table number, supported [1,255]
        checkIllegalArgumentException("", "192.168.0.1", "0");

        // incorrect table number, supported [1,255]
        checkIllegalArgumentException("", "192.168.0.1", "256");
    }

    @Test
    public void testValidateIpAddressFail() {
        PowerMockito.mockStatic(InetAddressUtils.class);
        try {
            PowerMockito.when(InetAddressUtils.parseNumericAddress(anyString()))
                    .thenReturn(InetAddress.getByName("192.168.0.1"))
                    .thenReturn(InetAddress.getByName("2001:db8:0:1:1:1:1:1"));
        } catch (Exception ex) {
        }
        // incorrect ipv4 mask
        checkIllegalArgumentException("", "192.168.0.1/32", "");

        // incorrect ipv6 mask
        checkIllegalArgumentException("", "2001:db8:0:1:1:1:1:1/128", "");
    }

    @Test
    public void testValidateInputParamsFail() {
        // At least output device or destination IP address shall be supplied
        checkIllegalArgumentException("", "", "");

        // At least output device or destination IP address shall be supplied
        checkIllegalArgumentException("", "", "local");
    }

    private void checkIllegalArgumentException(String oif, String ipPrefix, String table) {
        try {
            new LinuxIpRule(oif, ipPrefix, table);
            fail();
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }

    @Test
    public void testValidateRouteTableNamePass() {
        // Check local table
        LinuxIpRule rule = new LinuxIpRule("eth0", "", "local");
        assertEquals("0 rule add oif eth0 table local", rule.toString());

        // Check main table
        rule = new LinuxIpRule("eth0", "", "main");
        assertEquals("0 rule add oif eth0 table main", rule.toString());

        // Check table with number
        rule = new LinuxIpRule("eth0", "", "75");
        assertEquals("0 rule add oif eth0 table 75", rule.toString());
    }

    @Test
    public void testValidateIpAddressPass() {

        PowerMockito.mockStatic(InetAddressUtils.class);
        try {
            InetAddress adresses[] =
                    new InetAddress[] {
                        InetAddress.getByName("192.168.0.1"),
                        Inet6Address.getByName("2001:db8:0:1:1:1:1:1")
                    };
            PowerMockito.when(InetAddressUtils.parseNumericAddress(anyString()))
                    .thenReturn(adresses[0]) // resutl for NetUtils.validateIpAddress(ipPrefix) call
                    .thenReturn(adresses[0]) // result for NetUtils.isIpv6(mIpPrefix) call
                    .thenReturn(adresses[1]);

        } catch (Exception ex) {
        }
        // Check IPv4 address
        LinuxIpRule rule = new LinuxIpRule("", "192.168.0.1", "");
        assertEquals("0 rule add to 192.168.0.1", rule.toString());

        // Check IPv6 address
        rule = new LinuxIpRule("", "2001:db8:0:1:1:1:1:1", "");
        assertEquals("0 -6 rule add to 2001:db8:0:1:1:1:1:1", rule.toString());
    }

    @Test
    public void testValidateInputParamsPass() {
        // Only outgoing interface is set
        LinuxIpRule rule = new LinuxIpRule("eth0", "", "");
        assertEquals("0 rule add oif eth0", rule.toString());

        // Outgoing interface and routing table are set
        rule = new LinuxIpRule("eth0", "", "main");
        assertEquals("0 rule add oif eth0 table main", rule.toString());

        // Only ip address is set
        rule = new LinuxIpRule("", "192.168.0.1", "");
        assertEquals("0 rule add to 192.168.0.1", rule.toString());

        // Ip address and routing table are set
        rule = new LinuxIpRule("", "192.168.0.1", "local");
        assertEquals("0 rule add to 192.168.0.1 table local", rule.toString());

        // Outgoing interface and ip address are set
        rule = new LinuxIpRule("wlan0", "192.168.0.1", "");
        assertEquals("0 rule add oif wlan0 to 192.168.0.1", rule.toString());

        // All the input parameters are set
        rule = new LinuxIpRule("wlan0", "192.168.0.1", "100");
        assertEquals("0 rule add oif wlan0 to 192.168.0.1 table 100", rule.toString());

        PowerMockito.mockStatic(InetAddressUtils.class);
        try {
            PowerMockito.when(InetAddressUtils.parseNumericAddress(anyString()))
                    .thenReturn(Inet6Address.getByName("fe80::"));

        } catch (Exception ex) {
        }

        // All the input parameters are set
        rule = new LinuxIpRule("wlan0", "fe80::/64", "main");
        assertEquals("0 -6 rule add oif wlan0 to fe80::/64 table main", rule.toString());
    }

    @Test
    public void testGetters() {
        String outputInterface = "eth0";
        String ipPrefix = "192.168.0.1";
        String table = "local";
        LinuxIpRule rule = new LinuxIpRule(outputInterface, ipPrefix, table);

        assertEquals(outputInterface, rule.getOutputInterface());
        assertEquals(ipPrefix, rule.getDestinationIpPrefix());
        assertEquals(table, rule.getLookupTable());
    }

    @Test
    public void testToCommand() {
        LinuxIpRule rule = new LinuxIpRule("wlan1", "192.168.0.1", "main");
        assertEquals("0 rule add oif wlan1 to 192.168.0.1 table main", rule.toCommand(true));

        rule = new LinuxIpRule("wlan1", "192.168.0.1", "main");
        assertEquals("0 rule delete oif wlan1 to 192.168.0.1 table main", rule.toCommand(false));
    }

    @Test
    public void testDescribeContents() {
        LinuxIpRule rule = new LinuxIpRule("eth0", "192.168.0.1", "main");
        assertEquals(0, rule.describeContents());
    }

    @Test
    public void testWriteToParcel() {
        LinuxIpRule rule = new LinuxIpRule("wlan0", "192.168.0.1", "main");
        Parcel parcel = TestUtils.createParcel();

        rule.writeToParcel(parcel, anyInt());
        parcel.setDataPosition(0);
        assertEquals("wlan0", parcel.readString());
        assertEquals("192.168.0.1", parcel.readString());
        assertEquals("main", parcel.readString());
    }

    @Test
    public void testCreateFromParcel() {
        Parcel parcel = mock(Parcel.class);

        LinuxIpRule rule = LinuxIpRule.CREATOR.createFromParcel(parcel);
        assertEquals("0 rule add", rule.toString());
        LinuxIpRule ruleArr[] = LinuxIpRule.CREATOR.newArray(10);
        for (LinuxIpRule r : ruleArr) {
            assertEquals("0 rule add", rule.toString());
        }
    }
}
