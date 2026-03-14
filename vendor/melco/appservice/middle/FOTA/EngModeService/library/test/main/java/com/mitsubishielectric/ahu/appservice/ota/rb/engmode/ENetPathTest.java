/*
 * COPYRIGHT (C) 2018,2019,2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.*;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.doNothing;

@RunWith(PowerMockRunner.class)
@PrepareForTest(Parcel.class)
public class ENetPathTest {
    Parcel mockParcel;
    ENetPath mENetPath;

    @Before
    public void setUp() throws Exception {
        mENetPath = ENetPath.WIFI;
    }

    @Test
    public void getValue() {
        int expectedInt = 2;
        assertEquals(expectedInt, mENetPath.getValue());
    }

    @Test
    public void fromInteger() {
        assertEquals(ENetPath.WIFI, ENetPath.fromInteger(2));
    }

    @Test
    public void describeContents() {
        assertEquals(0, mENetPath.describeContents());
    }

    @Test
    public void writeToParcel() {
        mockParcel = PowerMockito.mock(Parcel.class);
        doNothing().when(mockParcel).writeInt(anyInt());
        mENetPath.writeToParcel(mockParcel, ENetPath.WIFI.getValue());
        verify(mockParcel).writeInt(ENetPath.WIFI.getValue());
    }
}
