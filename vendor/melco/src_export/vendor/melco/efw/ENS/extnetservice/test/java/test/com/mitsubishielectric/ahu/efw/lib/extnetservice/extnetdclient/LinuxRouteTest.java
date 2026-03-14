package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;

import android.os.Parcel;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.TestUtils;
import org.junit.Test;

public class LinuxRouteTest {

    @Test
    public void testValidateIpAddressFail() {
        // ipv4 wrong mask. route.toString() should return same values as in normal case due to
        // exception
        checkIllegalArgumentException("192.168.0.1/64", "", "");

        // ipv6 bad mask. route.toString() should return same values as in normal case due to
        // exception
        checkIllegalArgumentException("2001:db8:abcd:0012::0/129", "", "");

        // ipv4 wrong gateway
        checkIllegalArgumentException("192.168.0.1/24", "192.168.0.1/64", "");

        // ipv6 wrong gateway
        checkIllegalArgumentException("2001:db8:abcd:0012::0/64", "2001:db8:abcd:0012/129", "");

        // ipv4 wrong src
        checkIllegalArgumentException("192.168.0.1/24", "192.168.0.1", "192.166.0.1/60");

        // ipv6 wrong src
        checkIllegalArgumentException(
                "2001:db8:abcd:0012::0/64", "2001:db8:abcd:0012::0", "2001:db8:abcd:0012::0/129");
    }

    private void checkIllegalArgumentException(String ipPrefix, String gateway, String src) {
        try {
            new LinuxRoute(ipPrefix, gateway, "nonnull", "", "", "", src);
            fail();
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }

    @Test
    public void testValidateIpAddressPass() {
        // ipv4 normal case
        LinuxRoute route = new LinuxRoute("192.168.0.1/24", "", "nonnull", "", "", "", "");

        assertEquals("0 route add 192.168.0.1/24 dev nonnull", route.toString());

        // ipv6 normal case
        route = new LinuxRoute("2001:db8:abcd:0012::0/64", "", "nonnull", "", "", "", "");
        assertEquals("0 -6 route add 2001:db8:abcd:0012::0/64 dev nonnull", route.toString());
    }

    @Test
    public void testLogStart() {
        // gateway is available and scope is empty
        LinuxRoute route =
                new LinuxRoute("192.168.0.1/24", "192.168.0.1", "nonnull", "", "", "", "");
        assertEquals("0 route add 192.168.0.1/24 dev nonnull via 192.168.0.1", route.toString());

        // gateway and scope are available. route.toString() should return same values as in
        // first case due to exception
        try {
            route =
                    new LinuxRoute(
                            "192.168.0.1/24", "192.168.0.1", "nonnull", "", "testScope", "", "");
        } catch (IllegalArgumentException e) {

        }
        assertEquals("0 route add 192.168.0.1/24 dev nonnull via 192.168.0.1", route.toString());
    }

    @Test
    public void testToString() {
        LinuxRoute route = new LinuxRoute("192.168.0.1/24", "192.168.0.1", "", "", "", "", "");
        assertEquals("0 route add 192.168.0.1/24 via 192.168.0.1", route.toString());
    }

    @Test
    public void testDescribeContents() {
        LinuxRoute route = new LinuxRoute("192.168.0.1/24", "", "nonnull", "", "", "", "");
        assertEquals(0, route.describeContents());
    }

    @Test
    public void testWriteToParcel() {
        LinuxRoute route =
                new LinuxRoute(
                        "192.168.0.2/24",
                        "192.168.0.1",
                        "nonnull",
                        "proto",
                        "global",
                        "table",
                        "192.168.0.13");

        Parcel parcel = TestUtils.createParcel();

        route.writeToParcel(parcel, anyInt());
        parcel.setDataPosition(0);
        assertEquals("192.168.0.2/24", parcel.readString());
        assertEquals("192.168.0.1", parcel.readString());
        assertEquals("nonnull", parcel.readString());
        assertEquals("proto", parcel.readString());
        assertEquals("global", parcel.readString());
        assertEquals("table", parcel.readString());
        assertEquals("192.168.0.13", parcel.readString());
    }

    @Test
    public void testCreateFromParcel() {
        Parcel parcel = mock(Parcel.class);

        LinuxRoute route = LinuxRoute.CREATOR.createFromParcel(parcel);
        assertEquals("0 route add default", route.toString());
        LinuxRoute routeArr[] = LinuxRoute.CREATOR.newArray(10);
        for (int i = 0; i < routeArr.length; i++) {
            assertEquals("0 route add default", route.toString());
        }
    }
}
