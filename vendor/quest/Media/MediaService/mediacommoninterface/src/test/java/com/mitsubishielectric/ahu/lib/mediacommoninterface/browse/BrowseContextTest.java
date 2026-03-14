/**
 * @file BrowseContextTest.java
 * @brief This file contains the Junit test cases for BrowseContext class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anu V Nair
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.browse;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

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
public class BrowseContextTest {

    /**
     * Instance of BrowseContext
     */
    private BrowseContext mBrowseContext;

    /**
     * Member variable for storing Parcel.
     */
    @Mock
    Parcel mParcel;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setup() {
        mBrowseContext = new BrowseContext(1, "2", 3);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mBrowseContext.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeInt(anyInt());
    }

    /**
     * @brief Method for testing describe content
     */
    @Test
    public void test_describeContents() {
        int result = mBrowseContext.describeContents();
        assertEquals(0, result);
    }

    /**
     * @brief Method for testing reading from mParcel.git
     */
    @Test
    public void test_readFromParcel() {
        mBrowseContext.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readInt();
    }

    /**
     * @brief Method for get category type
     */
    @Test
    public void test_getCategoryType() {
        int result = mBrowseContext.getCategoryType();
        assertEquals(1, result);
    }

    /**
     * @brief Method for set category type
     */
    @Test
    public void test_setCategoryType() {
        mBrowseContext.setCategoryType(5);
        assertEquals(5, mBrowseContext.getCategoryType());
    }

    /**
     * @brief Method for get item id
     */
    @Test
    public void test_getItemId() {
        String result = mBrowseContext.getItemId();
        assertEquals("2", result);
    }

    /**
     * @brief Method for set item id
     */
    @Test
    public void test_setItemId() {
        mBrowseContext.setItemId("6");
        assertEquals("6", mBrowseContext.getItemId());
    }

    /**
     * @brief Method for get list type
     */
    @Test
    public void test_getListType() {
        int result = mBrowseContext.getListType();
        assertEquals(3, result);
    }

    /**
     * @brief Method for set list type
     */
    @Test
    public void test_setListType() {
        mBrowseContext.setListType(7);
        assertEquals(7, mBrowseContext.getListType());
    }

    /**
     * @brief Method to test getBrowsingType for forward browsing
     */
    @Test
    public void test_getBrowsingType_forward_browsing() {
        mBrowseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
        assertEquals(Constants.BrowsingType.FORWARD_BROWSING, mBrowseContext.getBrowsingType());
    }

    /**
     * @brief Method to test getBrowsingType for backward browsing
     */
    @Test
    public void test_getBrowsingType_backward_browsing() {
        mBrowseContext.setBrowsingType(Constants.BrowsingType.BACKWARD_BROWSING);
        assertEquals(Constants.BrowsingType.BACKWARD_BROWSING, mBrowseContext.getBrowsingType());
    }

    /**
     * @brief Method to test getBrowsingType for resubscribe browsing
     */
    @Test
    public void test_getBrowsingType_resubscribe_browsing() {
        mBrowseContext.setBrowsingType(Constants.BrowsingType.RESUBSCRIBE_BROWSE);
        assertEquals(Constants.BrowsingType.RESUBSCRIBE_BROWSE, mBrowseContext.getBrowsingType());
    }

    /**
     * @brief Method to test getMediaItemPosition
     */
    @Test
    public void test_getMediaItemPosition() {
        mBrowseContext.setMediaItemPosition(Constants.INDEX_ZERO);
        assertEquals(Constants.INDEX_ZERO, mBrowseContext.getMediaItemPosition());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBrowseContext = null;
    }
}
