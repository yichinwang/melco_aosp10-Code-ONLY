/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Parcel;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class KeyMasterWrapperStateTest {
    KeyMasterWrapperState mKeyMasterWrapperState;

    @Before
    public void setUp() {
        mKeyMasterWrapperState = new KeyMasterWrapperState();
    }

    @Test
    public void describeContents() {
        mKeyMasterWrapperState = new KeyMasterWrapperState();
        assertEquals(0, mKeyMasterWrapperState.describeContents());
    }

    @Test
    public void KeyMasterWrapperStateNF() {
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = new byte[] {0x1, 0x2};
        mKeyMasterWrapperState =
                new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
        assertNotEquals(mKeyMasterWrapperState, null);
    }

    @Test
    public void KeyMasterWrapperStateDataNull() {
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = null;
        mKeyMasterWrapperState =
                new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
        assertNotEquals(mKeyMasterWrapperState, null);
    }

    @Test
    public void getData() {
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = new byte[] {0x1, 0x2};
        mKeyMasterWrapperState =
                new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
        assertNotEquals(mKeyMasterWrapperState, null);
        assertArrayEquals(mKeyMasterWrapperState.getData(), data);
    }

    @Test
    public void getHandle() {
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = new byte[] {0x1, 0x2};
        mKeyMasterWrapperState =
                new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
        assertNotEquals(mKeyMasterWrapperState, null);
        assertEquals(mKeyMasterWrapperState.getHandle(), handle);
    }

    @Test
    public void getReturnCode() {
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = new byte[] {0x1, 0x2};
        mKeyMasterWrapperState =
                new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
        assertNotEquals(mKeyMasterWrapperState, null);
        assertEquals(mKeyMasterWrapperState.getReturnCode(), keyMasterWrapperReturnCode);
    }

    @Test
    public void writeToParcelNF() {
        Parcel out = mock(Parcel.class);
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = new byte[] {0x1, 0x2};
        mKeyMasterWrapperState =
                new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
        assertNotEquals(mKeyMasterWrapperState, null);
        mKeyMasterWrapperState.writeToParcel(out, 0);
    }

    @Test
    public void writeToParcelDataNull() {
        Parcel out = mock(Parcel.class);
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = null;
        mKeyMasterWrapperState =
                new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
        assertNotEquals(mKeyMasterWrapperState, null);
        mKeyMasterWrapperState.writeToParcel(out, 0);
    }

    @Test
    public void createFromParcelLengthZero() {
        Parcel out = mock(Parcel.class);
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = new byte[] {0x1, 0x2};
        mKeyMasterWrapperState =
                new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
        assertNotEquals(mKeyMasterWrapperState, null);
        mKeyMasterWrapperState.writeToParcel(out, 0);
        when(out.readLong()).thenReturn(0L);
        when(out.readString()).thenReturn(KeyMasterWrapperReturnCode.OK.toString());
        when(out.readInt()).thenReturn(0);
        KeyMasterWrapperState result = KeyMasterWrapperState.CREATOR.createFromParcel(out);
        assertNotEquals(result, null);
    }

    @Test
    public void createFromParcelNF() {
        Parcel out = mock(Parcel.class);
        when(out.readLong()).thenReturn(0L);
        when(out.readString()).thenReturn(KeyMasterWrapperReturnCode.OK.toString());
        when(out.readInt()).thenReturn(1);
        KeyMasterWrapperState result = KeyMasterWrapperState.CREATOR.createFromParcel(out);
        assertNotEquals(result, null);
    }

    @Test
    public void newArray() {
        KeyMasterWrapperState result[] = KeyMasterWrapperState.CREATOR.newArray(3);
        assertEquals(result.length, 3);
    }
}
