/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice;

import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Parcel;
import org.hamcrest.core.IsNull;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class KeyMasterWrapperStateTest {
    private KeyMasterWrapperState keyMasterWrapperState;

    @Test
    public void keyMasterWrapperStateEmptyConstructorNormalFlow() {
        keyMasterWrapperState = new KeyMasterWrapperState();
    }

    @Test
    public void keyMasterWrapperStateNormalFlow() {
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = new byte[1];
        data[0] = 1;
        keyMasterWrapperState = new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
    }

    @Test
    public void keyMasterWrapperStateDataNullErrorFlow() {
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        keyMasterWrapperState = new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, null);
    }

    @Test
    public void getHandleNormalFlow() {
        long handle = 0;
        keyMasterWrapperState =
                new KeyMasterWrapperState(handle, KeyMasterWrapperReturnCode.OK, null);
        assertEquals(handle, keyMasterWrapperState.getHandle());
    }

    @Test
    public void getReturnCodeNormalFlow() {
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        keyMasterWrapperState = new KeyMasterWrapperState(0, keyMasterWrapperReturnCode, null);
        assertEquals(keyMasterWrapperReturnCode, keyMasterWrapperState.getReturnCode());
    }

    @Test
    public void getDataNormalFlow() {
        byte[] data = new byte[1];
        data[0] = 1;
        keyMasterWrapperState = new KeyMasterWrapperState(0, KeyMasterWrapperReturnCode.OK, data);
        assertArrayEquals(data, keyMasterWrapperState.getData());
    }

    @Test
    public void createFromParcelNormalFlow() {
        Parcel in = mock(Parcel.class);
        when(in.readLong()).thenReturn((long) 1);
        when(in.readInt()).thenReturn(1);
        when(in.readString()).thenReturn("OK");
        keyMasterWrapperState = keyMasterWrapperState.CREATOR.createFromParcel(in);
        assertEquals(KeyMasterWrapperReturnCode.OK, keyMasterWrapperState.getReturnCode());
    }

    @Test
    public void createFromParcelZeroLength() {
        Parcel in = mock(Parcel.class);
        when(in.readLong()).thenReturn((long) 1);
        when(in.readInt()).thenReturn(0);
        when(in.readString()).thenReturn("OK");
        keyMasterWrapperState = keyMasterWrapperState.CREATOR.createFromParcel(in);
        assertEquals(KeyMasterWrapperReturnCode.OK, keyMasterWrapperState.getReturnCode());
    }

    @Test
    public void describeContentsNormalFlow() {
        keyMasterWrapperState = new KeyMasterWrapperState();
        assertEquals(0, keyMasterWrapperState.describeContents());
    }

    @Test
    public void writeToParcelNormalFlow() {
        Parcel in = mock(Parcel.class);
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        byte[] data = new byte[1];
        data[0] = 1;
        keyMasterWrapperState = new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, data);
        keyMasterWrapperState.writeToParcel(in, 0);
        verify(in).writeLong(handle);
        verify(in).writeString(KeyMasterWrapperReturnCode.OK.toString());
        verify(in).writeInt(data.length);
    }

    @Test
    public void writeToParcelErrorFlow() {
        Parcel in = mock(Parcel.class);
        long handle = 0;
        KeyMasterWrapperReturnCode keyMasterWrapperReturnCode = KeyMasterWrapperReturnCode.OK;
        keyMasterWrapperState = new KeyMasterWrapperState(handle, keyMasterWrapperReturnCode, null);
        keyMasterWrapperState.writeToParcel(in, 0);
        verify(in).writeInt(0);
    }

    @Test
    public void newArrayNormalFlow() {
        KeyMasterWrapperState[] keyMasterWrapperStateMass =
                keyMasterWrapperState.CREATOR.newArray(1);
        assertThat(keyMasterWrapperStateMass, is(IsNull.notNullValue()));
    }
}
