/**
 * @file        ControlTypeTest.java
 * Class used to test media controlType.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertArrayEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * Class used to test media controlType.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore("jdk.internal.reflect.*")
@PrepareForTest({Parcel.class})
public class ControlTypeTest {
    /**
     * Variable to store the object of Parcel.
     */
    private Parcel mParcel;

    private ControlType mControlType;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        mControlType = ControlType.LOOP;
        PowerMockito.mockStatic(Parcel.class);
        mParcel = PowerMockito.mock(Parcel.class);
    }

    /**
     * Method to test describe contents.
     */
    @Test
    public void test_describeContents() {
        int result = mControlType.describeContents();
        assertEquals(0, result);
    }

    /**
     * Method to test write to parcel.
     */
    @Test
    public void test_writeToParcel() {
        mControlType.writeToParcel(mParcel, 0);
        verify(mParcel).writeString(anyString());
    }

    /**
     * Method to test values ControlType.
     */
    @Test
    public void test_values() {
        ControlType[] result = ControlType.values();
        assertArrayEquals(new ControlType[]{ControlType.PLAY_PAUSE,
            ControlType.NEXT, ControlType.PREVIOUS,
            ControlType.SHUFFLE, ControlType.LOOP,
            ControlType.THUMBS_UP, ControlType.THUMBS_DOWN,
            ControlType.PROGRESS_BAR}, result);
    }

    /**
     * Method to test value of ControlType.
     */
    @Test
    public void test_valueOf() {
        ControlType result = ControlType.valueOf("PLAY_PAUSE");
        assertEquals(ControlType.PLAY_PAUSE, result);
    }

    /**
     * Method to test createFromParcel.
     */
    @Test
    public void test_createFromParcel() {
        Parcel mock = mock(Parcel.class);
        when(mock.readString()).thenReturn("THUMBS_UP");
        ControlType controlType = ControlType.CREATOR.createFromParcel(mock);
        assertEquals(controlType, ControlType.THUMBS_UP);
    }

    /**
     * Method to test newArray.
     */
    @Test
    public void test_newArray() {
        ControlType[] controlTypes = ControlType.CREATOR.newArray(1);
        assertNotNull(controlTypes);
    }
}