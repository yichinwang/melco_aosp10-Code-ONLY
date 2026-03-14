/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.ecucertmgr;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Parcel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Parcel.class})
public class CSRTypeUnitTests {
    private CSRType mCSRTypeUnitTests;

    @Before
    public void init() {
        mCSRTypeUnitTests = CSRType.DER;
    }

    @Test
    public void describeContents() {
        assertEquals(0, mCSRTypeUnitTests.describeContents());
    }

    @Test
    public void writeToParcel() {
        Parcel mParcel = mock(Parcel.class);
        int flags = 0;
        mCSRTypeUnitTests.writeToParcel(mParcel, flags);
    }

    @Test
    public void createFromParcel() {
        Parcel mParcel = mock(Parcel.class);
        CSRType.CREATOR.createFromParcel(mParcel);
    }

    @Test
    public void newArray() {
        assertEquals(1, CSRType.CREATOR.newArray(1).length);
    }
}
