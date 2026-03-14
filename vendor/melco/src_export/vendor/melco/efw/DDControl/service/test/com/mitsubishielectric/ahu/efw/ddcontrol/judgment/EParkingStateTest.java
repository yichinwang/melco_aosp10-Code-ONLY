/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.judgment;

import android.os.Parcel;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class EParkingStateTest {
    public EParkingState mParkingState = EParkingState.PARKING_STATE_OFF;

    @Test
    public void describeContentsCheckForZeroReturnTest() {
        Assert.assertEquals(mParkingState.describeContents(), 0);
    }

    @Test
    public void writeToParcelCheckWriteIntCalledTest() {
        final Parcel parcel = Mockito.mock(Parcel.class);
        Mockito.doNothing().when(parcel).writeInt(mParkingState.ordinal());

        mParkingState.writeToParcel(parcel, 0);
        Mockito.verify(parcel, Mockito.times(1)).writeInt(mParkingState.ordinal());
    }

    @Test
    public void CREATOR_createFromParcelCheckDeserializingCorrectTest() {
        final Parcel parcel = Mockito.mock(Parcel.class);
        Mockito.when(parcel.readInt()).thenReturn(0);
        final EParkingState parkingState = EParkingState.CREATOR.createFromParcel(parcel);
        Assert.assertEquals(parkingState, EParkingState.PARKING_STATE_ON);
    }

    @Test
    public void CREATOR_newArrayCheckArrayCreatingTest() {
        final int length = 2;
        final EParkingState arr[] = EParkingState.CREATOR.newArray(length);
        Assert.assertEquals(arr.length, length);
        Assert.assertArrayEquals(arr, new EParkingState[length]);
    }
}
