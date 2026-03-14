/**
 * @file BrowseItemTest.java
 * @brief This file contains the Junit test cases for BrowseItem class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anu V Nair
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.browse;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;

@RunWith(MockitoJUnitRunner.class)
public class BrowseItemTest {

    /**
     * Member variable for keeping the instance of BrowseItem
     */
    private BrowseItem mBrowseItem;

    /**
     * Variable for holding mock instance of parcel
     */
    @Mock
    Parcel mParcel;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setup() {
        mBrowseItem = new BrowseItem("1", "item", 3);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mBrowseItem.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(anyInt());
    }

    /**
     * @brief Method for testing describe content
     */
    @Test
    public void test_describeContents() {
        int result = mBrowseItem.describeContents();
        assertEquals(0, result);
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        mBrowseItem.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readString();
    }

    /**
     * @brief Method for get browse item id
     */
    @Test
    public void test_getId() {
        String result = mBrowseItem.getId();
        assertEquals("1", result);
    }

    /**
     * @brief Method for set browse item id
     */
    @Test
    public void test_setId() {
        mBrowseItem.setId("5");
        assertEquals("5", mBrowseItem.getId());
    }

    /**
     * @brief Method for get browse item name
     */
    @Test
    public void test_getItemName() {
        String result = mBrowseItem.getItemName();
        assertEquals("item", result);
    }

    /**
     * @brief Method for set browse item name
     */
    @Test
    public void test_setItemName() {
        mBrowseItem.setItemName("browseItem");
        assertEquals("browseItem", mBrowseItem.getItemName());
    }

    /**
     * @brief Method for get browse item type
     */
    @Test
    public void test_getItemType() {
        int result = mBrowseItem.getItemType();
        assertEquals(3, result);
    }

    /**
     * @brief Method for set browse item type
     */
    @Test
    public void test_setItemType() {
        mBrowseItem.setItemType(7);
        assertEquals(7, mBrowseItem.getItemType());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBrowseItem = null;
    }
}
