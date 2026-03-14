/**
 * @file BrowseFilterTest.java
 * @brief This file contains the Junit test cases for BrowseFilter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anu V Nair
 */

package com.mitsubishielectric.ahu.lib.mediacommoninterface.browse;

import android.os.Parcel;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
public class BrowseFilterTest {

    /**
     * Member variable for keeping the instance of BrowseFilter
     */
    private BrowseFilter mBrowseFilter;

    /**
     * Variable for holding mock instance of Parcel.
     */
    @Mock
    private Parcel mParcel;

    /**
     * Variable for holding mock instance of BrowseContext.
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * @brief Method for set up testing
     */
    @Before
    public void setup() {
        mBrowseFilter = new BrowseFilter(mBrowseContext, 1, 5);
    }

    /**
     * @brief Method for testing writing to mParcel.
     */
    @Test
    public void test_writeToParcel() {
        mBrowseFilter.writeToParcel(mParcel, 1);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).writeParcelable(mBrowseContext, 1);
    }

    /**
     * @brief Method for testing describe content
     */
    @Test
    public void test_describeContents() {
        int result = mBrowseFilter.describeContents();
        assertEquals(0, result);
    }

    /**
     * @brief Method for testing reading from mParcel.
     */
    @Test
    public void test_readFromParcel() {
        mBrowseFilter.readFromParcel(mParcel);
        Mockito.verify(mParcel, Mockito.atLeastOnce()).readParcelable(
                BrowseContext.class.getClassLoader());
    }

    /**
     * @brief Method for get browse context
     */
    @Test
    public void test_getBrowseContext() {
        BrowseContext browseContext = mBrowseFilter.getBrowseContext();
        assertEquals(mBrowseContext, browseContext);
    }

    /**
     * @brief Method for set browse context
     */
    @Test
    public void test_setBrowseContext() {
        mBrowseFilter.setBrowseContext(mBrowseContext);
        assertEquals(mBrowseContext, mBrowseFilter.getBrowseContext());
    }

    /**
     * @brief Method for get start index
     */
    @Test
    public void test_getStartIndex() {
        int result = mBrowseFilter.getStartIndex();
        assertEquals(1, result);
    }

    /**
     * @brief Method for set start index
     */
    @Test
    public void test_setStartIndex() {
        mBrowseFilter.setStartIndex(6);
        assertEquals(6, mBrowseFilter.getStartIndex());
    }

    /**
     * @brief Method for get list type
     */
    @Test
    public void test_getItemCount() {
        int result = mBrowseFilter.getItemCount();
        assertEquals(5, result);
    }

    /**
     * @brief Method for set list type
     */
    @Test
    public void test_setItemCount() {
        mBrowseFilter.setItemCount(7);
        assertEquals(7, mBrowseFilter.getItemCount());
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mBrowseFilter = null;
    }
}
