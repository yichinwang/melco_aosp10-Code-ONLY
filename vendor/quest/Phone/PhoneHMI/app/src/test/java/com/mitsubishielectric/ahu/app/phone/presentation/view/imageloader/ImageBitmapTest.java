/**
 * @file      ImageBitmapTest.java
 * @brief     Test class for ImageBitmapTest
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */
package com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader;

import android.graphics.Bitmap;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * @brief This class is a test class used for ImageBitmap.
 */
@RunWith(PowerMockRunner.class)
public class ImageBitmapTest {

    /**
     * Instance of Image Bitmap
     */
    private ImageBitmap mImageBitmapItem;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.openMocks(this);
        mImageBitmapItem = new ImageBitmap(null);
    }

    /**
     * @brief Method used for test getImageBitmap
     */
    @Test
    public void testGetImageBitmap() throws Exception {
        Bitmap result = mImageBitmapItem.getImageBitmap();
        assertNull(result);
    }
}





