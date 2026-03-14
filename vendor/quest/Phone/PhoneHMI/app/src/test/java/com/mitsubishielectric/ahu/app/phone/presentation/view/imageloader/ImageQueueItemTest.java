/**
 * @file      ImageQueueItemTest.java
 * @brief     Test class for ImageQueueItem
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */
package com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * @brief This class is a test class used for ImageQueueItem.
 */
@RunWith(PowerMockRunner.class)
@Config(manifest = Config.NONE)
public class ImageQueueItemTest {

    /**
     * Instance of phoneData
     */
    @InjectMocks
    private ImageQueueItem imageQueueItem = new ImageQueueItem(0, 0, null);

    /**
     * Field stores contact Id
     */
    private int mContactId;

    /**
     * Field stores position of the contact entry
     */
    private int mPosition;

    /**
     * Field stores the ImageLoadedListener instance
     */
    private ImageLoadedListener mListener;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method used for test getContactId
     */
    @Test
    public void testGetContactId() throws Exception {
        int result = imageQueueItem.getContactId();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getPosition
     */
    @Test
    public void testGetPosition() throws Exception {
        int result = imageQueueItem.getPosition();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getListener
     */
    @Test
    public void testGetListener() throws Exception {
        ImageLoadedListener imageLoadedListener = imageQueueItem.getListener();
        assertNull(imageLoadedListener);
    }
}





