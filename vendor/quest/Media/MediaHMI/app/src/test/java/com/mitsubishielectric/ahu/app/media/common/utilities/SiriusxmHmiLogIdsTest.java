/**
 * @file       SiriusxmHmiLogIdsTest.java
 * @brief      This file contains test implementation of SiriusxmHmiLogIds class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Gokul
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertNotNull;

/**
 * @brief Class contains the JUnit test cases for SiriusxmHmiLogIdsTest class.
 * All the test cases for methods in the SiriusxmHmiLogIds is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmHmiLogIds.class})

public class SiriusxmHmiLogIdsTest {

    @Mock
    SiriusxmHmiLogIds mSiriusxmHmiLogIds;
    /**
     * @brief Method for set up testing
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_getSiriusxmHmiLogIds() {
        assertNotNull(mSiriusxmHmiLogIds);
    }
}
