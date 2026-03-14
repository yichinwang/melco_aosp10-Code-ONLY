/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.externalinputkeyservice;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Parcel;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class KeyPriorityPairTest {

    @Mock private Parcel mParcelMock;

    private KeyPriorityPair mKeyPriorityPair;

    @Before
    public void setUp() {
        mKeyPriorityPair = new KeyPriorityPair(0, 0);
    }

    @Test
    public void testGettersAndSetters() {
        mKeyPriorityPair.setKeyCode(0x1);
        mKeyPriorityPair.setKeyPrio(0x1);

        assertEquals(0x1, mKeyPriorityPair.getKeyCode());
        assertEquals(0x1, mKeyPriorityPair.getKeyPrio());
    }

    @Test
    public void createDefaultInstance() {
        new KeyPriorityPair();
    }

    @Test
    public void createInstanceWithParcel() {
        when(mParcelMock.readInt()).thenReturn(2);

        new KeyPriorityPair(mParcelMock);

        verify(mParcelMock, times(2)).readInt();
    }

    @Test
    public void writeToParcel() {
        mKeyPriorityPair.writeToParcel(mParcelMock, 0);

        verify(mParcelMock, times(2)).writeInt(anyInt());
    }

    @Test(expected = NullPointerException.class)
    public void writeToParcelWithNullParcel() {
        mKeyPriorityPair.writeToParcel(null, 0);
    }

    @Test
    public void describeContents() {
        assertEquals(0, mKeyPriorityPair.describeContents());
    }

    @Test
    public void createFromParcel() {
        KeyPriorityPair.CREATOR.createFromParcel(mParcelMock);

        verify(mParcelMock, times(2)).readInt();
    }

    @Test(expected = NullPointerException.class)
    public void createFromParcelWithNullParcel() {
        KeyPriorityPair.CREATOR.createFromParcel(null);
    }

    @Test
    public void newArray() {
        KeyPriorityPair[] keyPriorityPairs = KeyPriorityPair.CREATOR.newArray(10);
        assertNotNull(keyPriorityPairs);
        assertEquals(10, keyPriorityPairs.length);

        keyPriorityPairs = KeyPriorityPair.CREATOR.newArray(0);
        assertNotNull(keyPriorityPairs);
        assertEquals(0, keyPriorityPairs.length);
    }

    @Test
    public void testToString() {
        final String result = mKeyPriorityPair.toString();

        assertTrue(result.contains("mKeyCode"));
        assertTrue(result.contains("mKeyPrio"));
    }
}
