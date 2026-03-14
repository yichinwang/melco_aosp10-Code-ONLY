/**
 * @file        MediaIpodDeviceTest.java
 * @brief       This file contains the Junit test cases for MediaIpodDeviceTest.java class.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Afzal
 */

package com.mitsubishielectric.ahu.lib.ipodserviceinterface;

import android.os.Parcelable;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for MediaIpodDevice class.
 * All the test cases for methods in the MediaIpodDevice is included in this class.
 */
public class MediaIpodDeviceTest {

    /**
     * Variable for holding the value of CREATOR.
     */
    @Mock
    Parcelable.Creator<MediaIpodDevice> CREATOR;

    /**
     * Variable for holding the value of MediaIpodDevice.
     */
    @InjectMocks
    MediaIpodDevice mediaIpodDevice;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Testcase for testDescribeContents method
     */
    @Test
    public void testDescribeContents() throws Exception {
        int result = mediaIpodDevice.describeContents();
        Assert.assertEquals(0, result);
    }
}