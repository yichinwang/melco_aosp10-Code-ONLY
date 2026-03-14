/**
 * @file      MediaListItemTest.java
 * @brief     This file contains the Junit test cases for MediaListItem class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anu V Nair
 */
package com.mitsubishielectric.ahu.lib.mediaserviceinterface.usb;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

/**
 * @brief Class contains the JUnit test cases for MediaListItem class.
 * All the test cases for methods in the MediaListItem is included in this class.
 */
@RunWith(MockitoJUnitRunner.class)
public class MediaListItemTest {

    private MediaListItem mediaListItem;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup(){
        mediaListItem = new MediaListItem(1, "songpath");
    }

    /**
     * @brief Method to test getID method
     */
    @Test
    public void test_getId(){
        int result = mediaListItem.getId();
        assertEquals(1, result);
    }

    /**
     * @brief Method to test getFilePath method
     */
    @Test
    public void test_getCoverPath(){
        String result = mediaListItem.getFilePath();
        assertEquals("songpath", result);
    }

    /**
     * @brief Method to test  setId method
     */
    @Test
    public void test_setId(){
        mediaListItem.setId(3);
        assertEquals(3, mediaListItem.getId());
    }

    /**
     * @brief Method to test setCoverPath method
     */
    @Test
    public void test_setCoverPath(){
        mediaListItem.setFilePath("coverpath");
        assertEquals("coverpath", mediaListItem.getFilePath());
    }

    /**
     * @brief Method to test setCoverPath method on null value
     */
    @Test
    public void test_setCoverPathNull(){
        mediaListItem.setFilePath(null);
        Assert.assertNull(mediaListItem.getFilePath());
    }
}
