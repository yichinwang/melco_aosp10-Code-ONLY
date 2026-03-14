/**
 * @file        ImageTypeTest.java
 * class used to test image type for alexa adapter.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadaptermanager;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertArrayEquals;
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
 * class used to test image type for alexa adapter.
 */

@RunWith(PowerMockRunner.class)
@PowerMockIgnore("jdk.internal.reflect.*")
@PrepareForTest({Parcel.class})
public class ImageTypeTest {

    private ImageType mImageType;

    /**
     * Variable to store the object of Parcel.
     */
    private Parcel mParcel;

    /**
     * Method to setup each unit tests.
     */
    @Before
    public void setUp() {
        mImageType = ImageType.COVER_ART;
        PowerMockito.mockStatic(Parcel.class);
        mParcel = PowerMockito.mock(Parcel.class);
    }

    /**
     * Method to test describe contents.
     */
    @Test
    public void test_describeContents() {
        int result = mImageType.describeContents();
        assertEquals(0, result);
    }

    /**
     * Method to test write to parcel.
     */
    @Test
    public void test_writeToParcel() {
        mImageType.writeToParcel(mParcel, 0);
        verify(mParcel).writeString(mImageType.name());
    }

    /**
     * Method to test values image type.
     */
    @Test
    public void test_values() {
        ImageType[] result = ImageType.values();
        assertArrayEquals(new ImageType[]{ImageType.COVER_ART,
            ImageType.MSP_LOGO_DAY, ImageType.MSP_LOGO_NIGHT}, result);
    }

    /**
     * Method to test value of image type.
     */
    @Test
    public void test_valueOf() {
        ImageType result = ImageType.valueOf("COVER_ART");
        assertEquals(ImageType.COVER_ART, result);
    }


    /**
     * Method to test createFromParcel.
     */
    @Test
    public void test_createFromParcel() {
        Parcel mock = mock(Parcel.class);
        when(mock.readString()).thenReturn("COVER_ART");
        ImageType imageType = ImageType.CREATOR.createFromParcel(mock);
        assertEquals(imageType, ImageType.COVER_ART);
    }

    /**
     * Method to test newArray.
     */
    @Test
    public void test_newArray() {
        ImageType[] imageTypes = ImageType.CREATOR.newArray(1);
        assertNotNull(imageTypes);
    }
}