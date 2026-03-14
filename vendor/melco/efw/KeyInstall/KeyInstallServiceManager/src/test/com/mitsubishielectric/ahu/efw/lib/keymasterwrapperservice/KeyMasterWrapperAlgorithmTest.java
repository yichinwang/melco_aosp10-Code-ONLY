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
public class KeyMasterWrapperAlgorithmTest {

    private KeyMasterWrapperAlgorithm keyMasterWrapperAlgorithm;

    @Test
    public void createFromParcelNormalFlow() {
        Parcel in = mock(Parcel.class);
        keyMasterWrapperAlgorithm = KeyMasterWrapperAlgorithm.CREATOR.createFromParcel(in);
        assertThat(keyMasterWrapperAlgorithm, is(IsNull.notNullValue()));
    }

    @Test
    public void newArrayNormalFlow() {
        KeyMasterWrapperAlgorithm[] keyMasterWrapperAlgorithms =
                KeyMasterWrapperAlgorithm.CREATOR.newArray(1);
        assertThat(keyMasterWrapperAlgorithms, is(IsNull.notNullValue()));
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void writeToParcelNormalFlow() {
        final int flags = 0;
        Parcel in = mock(Parcel.class);
        keyMasterWrapperAlgorithm = KeyMasterWrapperAlgorithm.CREATOR.createFromParcel(in);
        keyMasterWrapperAlgorithm.writeToParcel(in, flags);
    }

    @Test
    public void describeContentsNormalFlow() {
        Parcel in = mock(Parcel.class);
        keyMasterWrapperAlgorithm = KeyMasterWrapperAlgorithm.CREATOR.createFromParcel(in);
        assertEquals(0, keyMasterWrapperAlgorithm.describeContents());
    }
}
