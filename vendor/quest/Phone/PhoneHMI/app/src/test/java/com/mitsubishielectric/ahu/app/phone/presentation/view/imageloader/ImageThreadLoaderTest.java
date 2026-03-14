/**
 * @file      ImageThreadLoaderTest.java
 * @brief     Test class for ImageThreadLoader
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */
package com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader;

import android.graphics.Bitmap;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.mockito.Mockito.mock;

/**
 * Test class for ImageThreadLoader
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
class ImageThreadLoaderTest {

    /**
     * @brief Instance of ImageThreadLoader
     */
    private ImageThreadLoader mImageThreadLoaderUnderTest;

    /**
     * Setting up the ImageThreadLoader instance
     */
    @Before
    void setUp() {
        mImageThreadLoaderUnderTest = ImageThreadLoader.getInstance();
    }

    /**
     * Method to clear tasks
     */
    @Test
    void testClearTasks() {
        mImageThreadLoaderUnderTest.clearTasks(true);
    }

    /**
     * Method to clear image caches
     */
    @Test
    void testClearImageCache() {
        mImageThreadLoaderUnderTest.clearImageCache();
    }

    /**
     * Method to reset image loader
     */
    @Test
    void testResetImageLoader() {
        mImageThreadLoaderUnderTest.resetImageLoader();
    }

    /**
     * Method to load image
     */
    @Test
    void testLoadImage() {
        final ImageLoadedListener mockListener = mock(ImageLoadedListener.class);
        mImageThreadLoaderUnderTest.loadImage(0, 0, mockListener);
    }

    /**
     * Method to get instance of ImageThreadLoader
     */
    @Test
    void testGetInstance() {
        final ImageThreadLoader result = ImageThreadLoader.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * Method to get cached contact image
     */
    @Test
    void testGetBitmap() {
        Bitmap contactImage = mImageThreadLoaderUnderTest.getBitmap(1);
        Assert.assertNotNull(contactImage);
    }
}
