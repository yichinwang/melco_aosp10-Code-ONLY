/**
 * @file       MediaProgressTest.java
 * @brief      This file contains test implementation of MediaProgress class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sangeetha Sadanandan
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import static junit.framework.Assert.assertEquals;

/**
 * @brief Test for MediaProgress class.
 */
@RunWith(MockitoJUnitRunner.class)
public class MediaProgressTest {

    /**
     * Variable to store object of MediaProgress
     */
    @Mock
    MediaProgress mMediaProgress;

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test getElapsedTime()
     */
    @Test
    public void test_getElapsedTime_value() {
        MediaProgress progress = new MediaProgress(10, 25);
        assertEquals(10, progress.getElapsedTime());
    }

    /**
     * @brief Method to test getTotalTime()
     */
    @Test
    public void test_getTotalTime_value() {
        MediaProgress progress = new MediaProgress(1, 25);
        assertEquals(25, progress.getTotalTime());
    }
}