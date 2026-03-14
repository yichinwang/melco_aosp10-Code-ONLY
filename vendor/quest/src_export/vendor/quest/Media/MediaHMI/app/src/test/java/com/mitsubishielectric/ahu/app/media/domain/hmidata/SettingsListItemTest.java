/**
 * @file       SettingsListItemTest.java
 * @brief      This file contains implementation of SettingsListItemTest class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * @brief This class contains implementation of for SettingsListItemTest class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SettingsListItem.class})

public class SettingsListItemTest {
    /**
     * Variable to store mock object of MediaHmiData
     */
    SettingsListItem mSettingsListItem;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mSettingsListItem =new SettingsListItem(1,1);
    }

    /**
    * @breif Method to test setListItemId method.
    */
    @Test
    public void setListItemId() {
        int itemId = Constants.DEFAULT_INT_VALUE_ONE;
        mSettingsListItem.setListItemId(itemId);
        assertEquals(itemId, mSettingsListItem.getListItemId());
    }

    /**
    * @breif Method to test setListItemState method.
    */
    @Test
    public void setListItemState() {
        int itemState = Constants.DEFAULT_INT_VALUE_ONE;
        mSettingsListItem.setListItemState(itemState);
        assertEquals(itemState, mSettingsListItem.getListItemState());
    }

    /**
    * @breif Method to test setListItemName method.
    */
    @Test
    public void setListItemName() {
        String listItemName = "listItemName";
        mSettingsListItem.setListItemName(listItemName);
        assertEquals(listItemName, mSettingsListItem.getListItemName());
    }
}