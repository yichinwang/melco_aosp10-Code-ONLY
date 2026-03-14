/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;

import android.os.Parcel;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.TestUtils;
import org.junit.Before;
import org.junit.Test;

public class ArpEntryTest {

    private static final String IP = "10.10.10.10";
    private static final String MAC = "aa:bb:cc:dd:ee:ff";
    private static final String DEVICE = "usb0";

    private ArpEntry mArpEntry;

    @Before
    public void setUp() throws Exception {
        mArpEntry = new ArpEntry();
    }

    @Test
    public void testValidate() {
        assertFalse(mArpEntry.validate());
        mArpEntry.setIp(IP);
        assertFalse(mArpEntry.validate());
        mArpEntry.setMac(MAC);
        assertFalse(mArpEntry.validate());
        mArpEntry.setDev(DEVICE);
        assertTrue(mArpEntry.validate());
    }

    @Test
    public void testGetIp() {
        mArpEntry.setIp(IP);
        assertEquals(IP, mArpEntry.getIp());
    }

    @Test
    public void testGetMac() {
        mArpEntry.setMac(MAC);
        assertEquals(MAC, mArpEntry.getMac());
    }

    @Test
    public void testGetDev() {
        mArpEntry.setDev(DEVICE);
        assertEquals(DEVICE, mArpEntry.getDev());
    }

    @Test
    public void testToCommandSuccess() {
        ArpEntry entry = new ArpEntry(IP, MAC, DEVICE);
        assertEquals(
                "0 neigh replace 10.10.10.10 lladdr aa:bb:cc:dd:ee:ff" + " dev usb0 nud permanent",
                entry.toCommand(true));

        assertEquals(
                "0 neigh del 10.10.10.10 lladdr aa:bb:cc:dd:ee:ff" + " dev usb0 nud permanent",
                entry.toCommand(false));
    }

    @Test
    public void testToCommandFail() {
        ArpEntry entry = new ArpEntry();
        assertEquals("", entry.toCommand(true));
    }

    @Test
    public void testDescribeContents() {
        assertEquals(0, mArpEntry.describeContents());
    }

    @Test
    public void testWriteToParcel() {
        Parcel parcel = TestUtils.createParcel();
        mArpEntry = new ArpEntry(IP, MAC, DEVICE);
        mArpEntry.writeToParcel(parcel, anyInt());
        parcel.setDataPosition(0);
        assertEquals(IP, parcel.readString());
        assertEquals(MAC, parcel.readString());
        assertEquals(DEVICE, parcel.readString());
    }

    @Test
    public void testCreateFromParcel() {
        Parcel parcel = mock(Parcel.class);

        ArpEntry entry = ArpEntry.CREATOR.createFromParcel(parcel);
        assertEquals("IP: null MAC: null Device: null", entry.toString());
        ArpEntry[] arpArr = ArpEntry.CREATOR.newArray(3);
        for (ArpEntry e : arpArr) {
            assertNull(e);
        }
    }
}
