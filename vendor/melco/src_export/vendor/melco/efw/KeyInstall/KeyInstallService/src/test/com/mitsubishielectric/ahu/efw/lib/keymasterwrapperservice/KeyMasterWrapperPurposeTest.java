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
public class KeyMasterWrapperPurposeTest {
    KeyMasterWrapperPurpose mKeyMasterWrapperPurpose;

    @Test
    public void describeContents() {
        mKeyMasterWrapperPurpose = KeyMasterWrapperPurpose.DECRYPT;
        assertEquals(mKeyMasterWrapperPurpose.describeContents(), 0);
    }

    @Test
    public void writeToParcel() {
        Parcel mParcel = mock(Parcel.class);
        mKeyMasterWrapperPurpose = KeyMasterWrapperPurpose.DECRYPT;
        mKeyMasterWrapperPurpose.writeToParcel(mParcel, 0);
    }

    @Test
    public void createFromParcel() {
        Parcel mParcel = mock(Parcel.class);
        mKeyMasterWrapperPurpose = KeyMasterWrapperPurpose.CREATOR.createFromParcel(mParcel);
        assertNotEquals(mKeyMasterWrapperPurpose, null);
    }

    @Test
    public void newArray() {
        KeyMasterWrapperPurpose[] mKeyMasterWrapperPurposeArray =
                KeyMasterWrapperPurpose.CREATOR.newArray(3);
        assertEquals(mKeyMasterWrapperPurposeArray.length, 3);
    }
}
