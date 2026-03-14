/**
 * @file       BrowseCategoryInfoTest.java
 * @brief      This file contains implementation of BrowseCategoryInfoTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */
package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keyboard.MediaSmartKeyboardManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static junit.framework.Assert.assertNotNull;
import static junit.framework.TestCase.assertEquals;

/**
 * @brief This class contains impilmetationof for BrowseCategoryInfoTest class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({BrowseCategoryInfo.class})

public class BrowseCategoryInfoTest {

    /**
    * Variable to store the object of BrowseCategoryInfo.
    */
    @InjectMocks
    BrowseCategoryInfo mBrowseCategoryInfo;

    /**
    * Variable to store the object of BrowseContext.
    */
    @Mock
    BrowseContext mBrowseContext;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     *  * @breif Method to test isBackTrackNeeded method in {@link BrowseCategoryInfo}
     */
    @Test
    public void test_init(){
        BrowseContext browseContext = new BrowseContext();
        browseContext.setCategoryType(Constants.BrowseCategory.BROWSE_FOLDER);
        browseContext.setItemId(String.valueOf(MediaConstants.ITEM_INVALID));
        browseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
        BrowseCategoryInfo browseCategoryInfo = new BrowseCategoryInfo(browseContext);
        browseCategoryInfo.setBrowseTitle("itemName");
        mBrowseCategoryInfo =  new BrowseCategoryInfo(mBrowseCategoryInfo);
    }

    /**
     *  * @breif Method to test isBackTrackNeeded method in {@link BrowseCategoryInfo}
     */
    @Test
    public void test_isBackTrackNeeded(){
        mBrowseCategoryInfo.setIsBackTrackNeeded(true);
        Assert.assertEquals(true,mBrowseCategoryInfo.isBackTrackNeeded());
    }

    /**
     *  * @breif Method to test setIsBackTrackNeeded method in {@link BrowseCategoryInfo}
     */
    @Test
    public void test_setIsBackTrackNeeded(){
        mBrowseCategoryInfo.setIsBackTrackNeeded(true);
        Assert.assertEquals(true,mBrowseCategoryInfo.isBackTrackNeeded());
    }

    /**
    * @breif Method to test getBrowseContext method in {@link BrowseCategoryInfo}
    */
    @Test
    public void getBrowseContext() {
        assertEquals(mBrowseCategoryInfo.getBrowseContext(), mBrowseContext);
    }
    /**
    * @breif Method to test browseCategoryInfo method in {@link BrowseCategoryInfo}
    */
    @Test
    public void browseCategoryInfo() {
        mBrowseCategoryInfo.setBrowseContext(mBrowseContext);
        assertEquals(mBrowseCategoryInfo.getBrowseContext(), mBrowseContext);
    }

    /**
    * @breif Method to test getBrowseLevel method in {@link BrowseCategoryInfo}
    */
    @Test
    public void getBrowseLevel() {
        int browseBtaLevel = Constants.BrowseCategory.BROWSE_BTA_LEVEL;
        mBrowseCategoryInfo.setBrowseLevel(browseBtaLevel);
        assertEquals(mBrowseCategoryInfo.getBrowseLevel(), browseBtaLevel);
    }

    /**
    * @breif Method to test getBrowseTitle method in {@link BrowseCategoryInfo}
    */
    @Test
    public void getBrowseTitle() {
        String browseTitle = "BrowseTitle";
        mBrowseCategoryInfo.setBrowseTitle(browseTitle);
        assertEquals(mBrowseCategoryInfo.getBrowseTitle(), browseTitle);
    }

    /**
    * @breif Method to test getSearchString method in {@link BrowseCategoryInfo}
    */
    @Test
    public void getSearchString() {
        String searchString = "searchString";
        mBrowseCategoryInfo.setSearchString(searchString);
        assertEquals(mBrowseCategoryInfo.getSearchString(), searchString);
    }

    /**
    * @breif Method to test getLastScrollPosition method in {@link BrowseCategoryInfo}
    */
    @Test
    public void getLastScrollPosition() {
        int defaultIntValueOne = Constants.DEFAULT_INT_VALUE_ONE;
        mBrowseCategoryInfo.setLastScrollPosition(defaultIntValueOne);
        assertEquals(mBrowseCategoryInfo.getLastScrollPosition(), defaultIntValueOne);
    }

    /**
    * @breif Method to test test_toString method in {@link BrowseCategoryInfo}
    */
    @Test
    public void testToString() {
        assertNotNull(mBrowseCategoryInfo.toString());
    }
}