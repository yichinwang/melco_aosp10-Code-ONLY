/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.ecucertmgr;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Parcel;
import android.util.Pair;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Parcel.class})
public class DetailErrorCodeUnitTests {
    private DetailErrorCode mDetailErrorCode;

    @Before
    public void init() {
        mDetailErrorCode = DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS;
    }

    @Test
    public void describeContents() {
        assertEquals(0, mDetailErrorCode.describeContents());
    }

    @Test
    public void getErrorDescription() {
        Pair<String, String> mPair = new Pair<>("000", "Certificate Validation Success");
        assertEquals(
                mPair,
                mDetailErrorCode.getErrorDescription(
                        DetailErrorCode.CERTIFICATE_VALIDATION_SUCCESS));
    }

    @Test
    public void getErrorDescriptionNull() {
        Pair<String, String> mPair = new Pair<>("", "");
        assertEquals(mPair, mDetailErrorCode.getErrorDescription(null));
    }

    @Test
    public void fromInt() {
        assertEquals(mDetailErrorCode, DetailErrorCode.fromInt(0));
    }

    @Test
    public void fromIntNull() {
        DetailErrorCode result = DetailErrorCode.INTERNAL_ERROR;
        assertEquals(result, DetailErrorCode.fromInt(-1));
    }

    @Test
    public void writeToParcel() {
        Parcel mParcel = mock(Parcel.class);
        int flags = 0;
        mDetailErrorCode.writeToParcel(mParcel, flags);
    }

    @Test
    public void createFromParcel() {
        Parcel mParcel = mock(Parcel.class);
        DetailErrorCode.CREATOR.createFromParcel(mParcel);
    }

    @Test
    public void newArray() {
        assertEquals(1, DetailErrorCode.CREATOR.newArray(1).length);
    }
}
