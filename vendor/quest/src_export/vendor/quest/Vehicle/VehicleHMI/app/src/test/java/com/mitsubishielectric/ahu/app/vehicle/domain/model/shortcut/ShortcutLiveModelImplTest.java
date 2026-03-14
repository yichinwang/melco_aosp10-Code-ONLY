/**
 * @file       ShortcutLiveModelImplTest.java
 * @brief      This file contains test implementation of ShortcutLiveModelImpl class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut;

import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @brief Test for SharedPreferenceManager class.
 */
public class ShortcutLiveModelImplTest {

    /**
     * variable to store mock object of OnShortcutRemovedListenter.
     */
    @Mock
    HomeSupport.OnShortcutRemovedListenter mShortcutRemoveListener;

    /**
     * variable to store mock object of ShortcutLiveModelImpl.
     */
    @InjectMocks
    ShortcutLiveModelImpl mShortcutLiveModelImpl;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test notifyEvent() method.
     */
    @Test
    public void testNotifyEvent() throws Exception {
        mShortcutLiveModelImpl.notifyEvent(0, "data");
    }
}


