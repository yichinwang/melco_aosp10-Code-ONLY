/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice;

import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Parcel;
import org.hamcrest.core.IsNull;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class KeyMasterWrapperPurposeTest {
    private KeyMasterWrapperPurpose keyMasterWrapperPurpose;

    @Test
    public void createFromParcelNormalFlow() {
        Parcel in = mock(Parcel.class);
        keyMasterWrapperPurpose = KeyMasterWrapperPurpose.CREATOR.createFromParcel(in);
        assertThat(keyMasterWrapperPurpose, is(IsNull.notNullValue()));
    }

    @Test
    public void newArrayNormalFlow() {
        KeyMasterWrapperPurpose[] keyMasterWrapperPurpose =
                KeyMasterWrapperPurpose.CREATOR.newArray(1);
        assertThat(keyMasterWrapperPurpose, is(IsNull.notNullValue()));
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void writeToParcelNormalFlow() {
        Parcel in = mock(Parcel.class);
        keyMasterWrapperPurpose = KeyMasterWrapperPurpose.CREATOR.createFromParcel(in);
        keyMasterWrapperPurpose.writeToParcel(in, 0);
    }

    @Test
    public void describeContentsNormalFlow() {
        Parcel in = mock(Parcel.class);
        keyMasterWrapperPurpose = KeyMasterWrapperPurpose.CREATOR.createFromParcel(in);
        assertEquals(0, keyMasterWrapperPurpose.describeContents());
    }
}
