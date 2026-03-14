/**
 * @file        BrowseListItemTest.java
 * @brief       This file contains test implementation of BrowseListItem class
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Prasant Pradhan
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import static junit.framework.Assert.assertEquals;

/**
 * @brief Test for BrowseListItemTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({BrowseListItem.class})


public class BrowseListItemTest {

    /**
     * Variable to store mock object of BrowseListItem
     */
    @InjectMocks
    BrowseListItem mBrowseListItem;

    /**
     * Variable to store invalid value
     */
    String INVALID_VALUE = "";

    /**
     * Variable to store id value
     */
    String ID_VALUE = "xyz";

    /**
     * Variable to store null value
     */
    String NULL_STRING = null;

    /**
     * Variable to store name
     */
    String STRING_NAME= "";

    /**
     * Variable to store false value
     */
    boolean NOT_ACTIVE= false;

    /**
     * Variable to store true value
     */
    boolean ACTIVE= true;

    /**
     * @throws Exception: Handle unhandled exception
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test test_getListItemId_negative() with return invalid id
     */
    @Test
    public void test_getListItemId_negative() {
        mBrowseListItem.setListItemId(INVALID_VALUE);
        assertEquals(INVALID_VALUE, mBrowseListItem.getListItemId());
    }

    /**
     * @brief Method to test getListItemId() with return id
     */
    @Test
    public void test_getListItemId() {
        mBrowseListItem.setListItemId(ID_VALUE);
        assertEquals(ID_VALUE, mBrowseListItem.getListItemId());
    }

    /**
     * @brief Method to test getListItemName() with return name
     */
    @Test
    public void test_getListItemName() {
        mBrowseListItem.setListItemName(STRING_NAME);
        assertEquals(STRING_NAME, mBrowseListItem.getListItemName());
    }

    /**
     * @brief Method to test getListItemName_invalid() with return null
     */
    @Test
    public void test_getListItemName_invalid() {
        mBrowseListItem.setListItemName(NULL_STRING);
        assertEquals(NULL_STRING, mBrowseListItem.getListItemName());
    }

     /**
     * @brief Method to test getListItemNextLevelIcon() with return negative icon
     */
    @Test
    public void test_getListItemNextLevelIcon_negative() {
        mBrowseListItem.setListItemNextLevelIcon(NOT_ACTIVE);
        assertEquals(NOT_ACTIVE, mBrowseListItem.getListItemNextLevelIcon());
    }

    /**
     * @brief Method to test getListItemNextLevelIcon() with return icon
     */
    @Test
    public void test_getListItemNextLevelIcon() {
        mBrowseListItem.setListItemNextLevelIcon(ACTIVE);
        assertEquals(ACTIVE, mBrowseListItem.getListItemNextLevelIcon());
    }

    /**
     * @brief Method to test getItemType()
     */
    @Test
    public void test_getItemType() {
        mBrowseListItem.getItemType();
        }

    /**
     * @brief Method to test setItemType()
     */
    @Test
    public void test_setItemType(){

        mBrowseListItem.setItemType(1);
        }

    /**
     * @brief Method to test getItemState()
     */
    @Test
    public void test_getItemState() {

        mBrowseListItem.getItemState();

        }

    /**
     * @brief Method to test setItemState()
     */
    @Test
    public void test_setItemState() {
        mBrowseListItem.setItemState(1);
    }

    @Test
    public void test_getIsAllSong() {
        mBrowseListItem.setIsAllSong(true);
        Assert.assertEquals(true, mBrowseListItem.getIsAllSong());
    }

    @Test
    public void test_setIsAllSong() {
        mBrowseListItem.setIsAllSong(true);
        Assert.assertEquals(true, mBrowseListItem.getIsAllSong());
    }

}