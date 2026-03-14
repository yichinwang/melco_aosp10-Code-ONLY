/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Parcel;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class KeyMasterWrapperAlgorithmTest {
    KeyMasterWrapperAlgorithm mKeyMasterWrapperAlgorithm;

    @Test
    public void describeContents() {
        mKeyMasterWrapperAlgorithm = KeyMasterWrapperAlgorithm.AES;
        assertEquals(mKeyMasterWrapperAlgorithm.describeContents(), 0);
    }

    @Test
    public void writeToParcel() {
        Parcel mParcel = mock(Parcel.class);
        mKeyMasterWrapperAlgorithm = KeyMasterWrapperAlgorithm.AES;
        mKeyMasterWrapperAlgorithm.writeToParcel(mParcel, 0);
    }

    @Test
    public void createFromParcel() {
        Parcel mParcel = mock(Parcel.class);
        mKeyMasterWrapperAlgorithm = KeyMasterWrapperAlgorithm.CREATOR.createFromParcel(mParcel);
        assertNotEquals(mKeyMasterWrapperAlgorithm, null);
    }

    @Test
    public void newArray() {
        KeyMasterWrapperAlgorithm[] mKeyMasterWrapperAlgorithmArray =
                KeyMasterWrapperAlgorithm.CREATOR.newArray(3);
        assertEquals(mKeyMasterWrapperAlgorithmArray.length, 3);
    }
}
