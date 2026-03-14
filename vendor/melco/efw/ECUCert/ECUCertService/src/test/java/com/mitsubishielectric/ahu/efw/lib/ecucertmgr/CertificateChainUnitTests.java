/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.ecucertmgr;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.os.Parcel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Parcel.class})
public class CertificateChainUnitTests {
    private CertificateChain mCertificateChain;

    @Before
    public void init() {
        mCertificateChain = new CertificateChain();
    }

    @Test
    public void getData() {
        assertNotEquals(null, mCertificateChain.getData());
    }

    @Test
    public void describeContents() {
        assertEquals(0, mCertificateChain.describeContents());
    }

    @Test
    public void writeToParcel() {
        Parcel mParcel = mock(Parcel.class);
        int flags = 0;
        mCertificateChain.writeToParcel(mParcel, flags);
    }

    @Test
    public void createFromParcel() {
        Parcel mParcel = mock(Parcel.class);
        assertNotEquals(null, CertificateChain.CREATOR.createFromParcel(mParcel));
    }

    @Test
    public void newArray() {
        Parcel mParcel = mock(Parcel.class);
        assertEquals(1, CertificateChain.CREATOR.newArray(1).length);
    }
}
