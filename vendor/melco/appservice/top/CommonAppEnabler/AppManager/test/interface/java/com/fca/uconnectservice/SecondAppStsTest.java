/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({Parcel.class})
@RunWith(PowerMockRunner.class)
public class SecondAppStsTest {

    private final static String PACKAGE_NAME = "package name";
    private final static int AVAILABLE = 1;
    private final static int UNAVAILABLE = 0;

    @Mock private Parcel mParcelMock;

    @Test
    public void REF_30707_UT_001_SecondAppSts_constructor() {
        SecondAppSts entry = new SecondAppSts(PACKAGE_NAME, true);

        assertEquals(entry.getPackageName(), PACKAGE_NAME);
        assertTrue(entry.getAvailability());
    }

    @Test
    public void REF_30707_UT_002_getPackageName() {
        assertEquals(new SecondAppSts(PACKAGE_NAME, true).getPackageName(), PACKAGE_NAME);
    }

    @Test
    public void REF_30707_UT_003_getAvailability_true() {
        assertTrue(new SecondAppSts(PACKAGE_NAME, true).getAvailability());
    }

    @Test
    public void REF_30707_UT_004_getAvailability_false() {
        assertFalse(new SecondAppSts(PACKAGE_NAME, false).getAvailability());
    }

    @Test
    public void REF_30707_UT_005_describeContents() {
        assertEquals(new SecondAppSts(PACKAGE_NAME, true).describeContents(), 0);
    }

    @Test
    public void REF_30707_UT_006_writeToParcel_available() {
        final int flag = 0;

        new SecondAppSts(PACKAGE_NAME, true).writeToParcel(mParcelMock, flag);

        verify(mParcelMock).writeString(PACKAGE_NAME);
        verify(mParcelMock).writeInt(AVAILABLE);
    }

    @Test
    public void REF_30707_UT_007_writeToParcel_unavailable() {
        final int flag = 0;

        new SecondAppSts(PACKAGE_NAME, false).writeToParcel(mParcelMock, flag);

        verify(mParcelMock).writeString(PACKAGE_NAME);
        verify(mParcelMock).writeInt(UNAVAILABLE);
    }

    @Test
    public void REF_30707_UT_008_CREATOR_createFromParcel_available() {
        setupParcelRead(PACKAGE_NAME, AVAILABLE);

        SecondAppSts entry = SecondAppSts.CREATOR.createFromParcel(mParcelMock);

        assertEquals(entry.getPackageName(), PACKAGE_NAME);
        assertTrue(entry.getAvailability());
    }

    @Test
    public void REF_30707_UT_009_CREATOR_createFromParcel_unavailable() {
        setupParcelRead(PACKAGE_NAME, UNAVAILABLE);

        SecondAppSts entry = SecondAppSts.CREATOR.createFromParcel(mParcelMock);

        assertEquals(entry.getPackageName(), PACKAGE_NAME);
        assertFalse(entry.getAvailability());
    }

    @Test
    public void REF_30707_UT_010_CREATOR_newArray() {
        final int sizeArr = 1;

        SecondAppSts[] entries = SecondAppSts.CREATOR.newArray(sizeArr);

        assertEquals(entries.length, sizeArr);
    }

    private void setupParcelRead(String packageName, int available) {
        when(mParcelMock.readString()).thenReturn(packageName);
        when(mParcelMock.readInt()).thenReturn(available);
    }
}
