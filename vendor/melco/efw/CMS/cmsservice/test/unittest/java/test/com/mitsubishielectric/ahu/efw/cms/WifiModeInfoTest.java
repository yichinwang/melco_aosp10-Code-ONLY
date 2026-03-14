/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.cms;

import static org.junit.Assert.assertEquals;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;

import org.junit.Before;
import org.junit.Test;

public class WifiModeInfoTest {

    WifiModeInfo mInfo;
    Parcel mParcel;
    WifiModeInfo mResultWireless;

    @Before
    public void setUp() {
        mInfo = new WifiModeInfo(WifiModeInfo.FLAG_BT,
                WifiModeInfo.FLAG_BT,
                WifiModeInfo.FLAG_BT,
                WifiModeInfo.FLAG_BT);
        mParcel = new Parcel();
        mParcel.writeParcelable(mInfo, 0);
        mResultWireless = mParcel.readParcelable(Thread.currentThread().getContextClassLoader());
    }

    @Test
    public void testSwitchWireless() {
        assertEquals(mInfo.getAdaptersMask(), mResultWireless.getAdaptersMask());
        assertEquals(mInfo.getAdaptersStates(), mResultWireless.getAdaptersStates());
        assertEquals(mInfo.getPermissionsStates(), mResultWireless.getPermissionsStates());
        assertEquals(mInfo.getPermissionsMask(), mResultWireless.getPermissionsMask());
    }

    @Test
    public void testSwitchWirelessReplaceAdapters() {
        WifiModeInfo replacedResult = mResultWireless.replaceAdapters(
                WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP);
        assertEquals(WifiModeInfo.FLAG_WIFI_AP, mResultWireless.getAdaptersMask());
        assertEquals(WifiModeInfo.FLAG_WIFI_AP, mResultWireless.getAdaptersStates());
        assertEquals(WifiModeInfo.FLAG_WIFI_AP, replacedResult.getAdaptersMask());
        assertEquals(WifiModeInfo.FLAG_WIFI_AP, replacedResult.getAdaptersStates());
    }

    @Test
    public void testZeroWirelessInfo() {
        WifiModeInfo toStringInfo = new WifiModeInfo(0, 0, 0, 0);
        String endString = "[pm: 0, ps: 0, am: 0, as: 0]";
        assertEquals(endString, toStringInfo.toString());
    }

    @Test
    public void testDescribeContents() {
        assertEquals(0, mResultWireless.describeContents());
    }

    @Test
    public void testNewArray() {
        WifiModeInfo.SwitchWirelessInfoCreator creator =
                new WifiModeInfo.SwitchWirelessInfoCreator();
        WifiModeInfo[] result = creator.newArray(2);
        assertEquals(2, result.length);
    }
}
