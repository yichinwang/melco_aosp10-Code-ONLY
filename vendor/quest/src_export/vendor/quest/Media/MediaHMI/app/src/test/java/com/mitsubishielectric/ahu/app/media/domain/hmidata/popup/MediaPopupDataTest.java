/**
 * @file       MediaPopupDataTest.java
 * @brief      This file contains test implementation of MediaPopupData class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Gokul
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.popup;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * @brief Test for MediaPopupDataTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MediaPopupData.class})

public class MediaPopupDataTest {

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_getInstance(){
        Assert.assertNotNull( new MediaPopupData());
    }
}
