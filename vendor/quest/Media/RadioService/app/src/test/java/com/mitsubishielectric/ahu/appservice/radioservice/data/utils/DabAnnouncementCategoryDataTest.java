/**
 * @file        DabAnnouncementCategoryDataTest.java
 * @brief       This file contains test methods to verify the implementation for storing Dab announcement category
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sanal Varghese
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.HashMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DabAnnouncementCategoryData.class,
        })
public class
DabAnnouncementCategoryDataTest {

    /**
     * Consrtant value to denote field announcemnt list.
     */
    public static final String FIELD_ANNOUNCEMENT_LIST = "mAnnouncementList";

    /**
     * Variable holding the mocked instace of  vDabAnnouncementCategoryData.
     */
    @InjectMocks
    private DabAnnouncementCategoryData mDabAnnouncementCategoryData;

    /**
     * Variable to store list of DabAnnouncementCategoryData.
     */
    private HashMap<Integer, Integer> mAnnouncementList;


    /**
     * @brief Method to initialize DabAnnouncementCategoryDataTest
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        mAnnouncementList = new HashMap<>();
        Whitebox.setInternalState(mDabAnnouncementCategoryData, FIELD_ANNOUNCEMENT_LIST, mAnnouncementList);
    }

    /**
     * @brief Method to test setRadioFrameworkInterfaceInstance .
     */
    @Test
    public void test_getInstance() {
        Assert.assertNotNull(DabAnnouncementCategoryData.getInstance());
    }

    /**
     * @brief Method to test default announcement .
     */
    @Test
    public void test_setDefault() {
       mDabAnnouncementCategoryData.setDefaultData();
    }

    /**
     * @brief Method to test announcement .
     */
    @Test
    public void test_getAnnouncements() {
        Assert.assertNotNull(mDabAnnouncementCategoryData.getmAnnouncementList());
    }

}
