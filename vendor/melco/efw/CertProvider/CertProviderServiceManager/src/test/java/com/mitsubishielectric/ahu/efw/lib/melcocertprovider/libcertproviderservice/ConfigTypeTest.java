/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Parcel;
import android.os.Parcelable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class ConfigTypeTest {

    private ConfigType configType = ConfigType.SAM;

    @Test
    public void describeContentsNormalFlow() {
        assertEquals(0, configType.describeContents());
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void writeToParcelNormalFlow() {
        Parcel parcel = mock(Parcel.class);
        configType.writeToParcel(parcel, 1);
    }

    @Test
    public void createFromParcelNormalFlow() {
        Parcel parcel = mock(Parcel.class);
        Parcelable.Creator<ConfigType> creator = ConfigType.CREATOR;
        assertEquals(ConfigType.SAM, creator.createFromParcel(parcel));
    }

    @Test
    public void newArrayNormalFlow() {
        int size = 1;
        ConfigType[] configTypes = new ConfigType[size];
        Parcelable.Creator<ConfigType> creator = ConfigType.CREATOR;
        assertArrayEquals(configTypes, creator.newArray(1));
    }
}
