package com.mitsubishielectric.ahu.efw.cms;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;

import junit.framework.TestCase;

public class WirelessModeInfoTest extends TestCase {

    public static final int ENABLED = 0xFF;
    public static final int PERMISSIONS = 0xAA;

    public void testReplaceBtInfo() {
        WirelessModeInfo info = new WirelessModeInfo();
        WirelessModeInfo btInfo = new WirelessModeInfo();;
        btInfo.setEnabled(ENABLED);
        btInfo.setPermissions(PERMISSIONS);
        info.replaceBtInfo(btInfo);

        assertEquals(ENABLED, info.getEnabled());
        assertEquals(PERMISSIONS, info.getPermissions());
    }

    public void testReplaceWifiInfo() {
        WirelessModeInfo info = new WirelessModeInfo();
        WirelessModeInfo wifiInfo = new WirelessModeInfo();;
        wifiInfo.setEnabled(ENABLED);
        wifiInfo.setPermissions(PERMISSIONS);
        info.replaceWifiInfo(wifiInfo);

        assertEquals(ENABLED, info.getEnabled());
        assertEquals(PERMISSIONS, info.getPermissions());
    }

    public void testWriteToParcel() {
        WirelessModeInfo info = new WirelessModeInfo();
        Parcel parcel = new Parcel();
        info.setEnabled(ENABLED);
        info.setPermissions(PERMISSIONS);
        info.writeToParcel(parcel, 0);

        WirelessModeInfo restoredInfo = WirelessModeInfo.CREATOR.createFromParcel(parcel);

        assertNotNull(restoredInfo);
        assertEquals(ENABLED, restoredInfo.getEnabled());
        assertEquals(PERMISSIONS, restoredInfo.getPermissions());
        assertEquals(0, restoredInfo.describeContents());
    }

    public void testCreateParcelArray() {
        WirelessModeInfo[] modes = WirelessModeInfo.CREATOR.newArray(5);
        assertEquals(5, modes.length);
    }
}
