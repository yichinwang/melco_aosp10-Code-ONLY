/**
 * @file        CarPlayConnectionStateTest.java
 * Class used to test car play connection state.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * Class used to test car play connection state.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore("jdk.internal.reflect.*")
@PrepareForTest({Parcel.class})
public class CarPlayConnectionStateTest {

    /**
     * Variable to store the object of CarPlayConnectionState.
     */
    CarPlayConnectionState mCarPlayConnectionState;

    /**
     * Variable to store the object of Parcel.
     */
    private Parcel mParcel;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        mCarPlayConnectionState = CarPlayConnectionState.CONNECTED;
        PowerMockito.mockStatic(Parcel.class);
        mParcel = PowerMockito.mock(Parcel.class);
    }

    /**
     * Method to test describe contents.
     */
    @Test
    public void test_describeContents() {
        int result = mCarPlayConnectionState.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test write to parcel.
     */
    @Test
    public void test_writeToParcel() {
        mCarPlayConnectionState.writeToParcel(mParcel, 0);
        verify(mParcel).writeString(anyString());
    }

    /**
     * Method to test values CarPlayConnectionState.
     */
    @Test
    public void test_values() {
        CarPlayConnectionState[] result = CarPlayConnectionState.values();
        Assert.assertArrayEquals(new CarPlayConnectionState[]{
            CarPlayConnectionState.CONNECTED, CarPlayConnectionState.DISCONNECTED},
                result);
    }

    /**
     * Method to test value of CarPlayConnectionState.
     */
    @Test
    public void test_valueOf() {
        CarPlayConnectionState result = CarPlayConnectionState.valueOf("CONNECTED");
        Assert.assertEquals(CarPlayConnectionState.CONNECTED, result);
    }

    /**
     * Method to test createFromParcel.
     */
    @Test
    public void test_createFromParcel() {
        Parcel mock = mock(Parcel.class);
        when(mock.readString()).thenReturn("CONNECTED");
        CarPlayConnectionState state = CarPlayConnectionState.CREATOR.createFromParcel(mock);
        assertEquals(state, CarPlayConnectionState.CONNECTED);
    }

    /**
     * Method to test newArray.
     */
    @Test
    public void test_newArray() {
        CarPlayConnectionState[] states = CarPlayConnectionState.CREATOR.newArray(1);
        assertNotNull(states);
    }
}