/**
 * @file       PartitionListItemTest.java
 * @brief      This file contains implementation of PartitionListItemTest class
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
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * @brief This class contains implementation of for PartitionListItemTest class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PartitionListItem.class})

public class PartitionListItemTest {

    /**
    * Variable to store the object of PartitionListItem.
    */
    PartitionListItem mPartitionListItem;

    @Before
    public void setup() throws Exception {
        mPartitionListItem = new PartitionListItem(1);
    }

    /**
    * @breif Method to test setListItemId method in {@link PartitionListItem}
    */
    @Test
    public void setListItemId() {
        int defaultIntValueOne = Constants.DEFAULT_INT_VALUE_ONE;
        mPartitionListItem.setListItemId(defaultIntValueOne);
        assertEquals(mPartitionListItem.getListItemId(), defaultIntValueOne);
    }

    /**
    * @breif Method to test getListItemName method in {@link PartitionListItem}
    */
    @Test
    public void getListItemName() {
        String listItemName = "ListItemName";
        mPartitionListItem.setListItemName(listItemName);
        assertEquals(listItemName, mPartitionListItem.getListItemName());
    }

}