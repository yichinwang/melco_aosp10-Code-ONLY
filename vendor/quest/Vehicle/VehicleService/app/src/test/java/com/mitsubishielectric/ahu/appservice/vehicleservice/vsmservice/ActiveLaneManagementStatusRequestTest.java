/**
 * @file       ActiveLaneManagementStatusRequestTest.java
 * @brief      This file contains the Junit test cases for ActiveLaneManagementStatusRequest class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for ActiveLaneManagementStatusRequest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class, Parcel.class})
public class ActiveLaneManagementStatusRequestTest {

    /**
     * Instance of ActiveLaneManagementStatusRequest.
     */
    ActiveLaneManagementStatusRequest mActiveLaneManagementStatusRequest;

    /**
     * Instance of Parcel.
     */
    Parcel mParcel;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        suppress(constructor(AbstractCommand.class, new Class[0]));
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test constructor ActiveLaneManagementStatusNotification.
     */
    @Test
    public void test_ActiveLaneManagementStatusRequest() {
        mActiveLaneManagementStatusRequest = new ActiveLaneManagementStatusRequest();
        Assert.assertNotNull(mActiveLaneManagementStatusRequest);
    }

    /**
     * @brief Method to test constructor ActiveLaneManagementStatusNotification with parameter.
     */
    @Test(expected = Exception.class)
    public void test_ActiveLaneManagementStatusNotification() throws Exception {
        mActiveLaneManagementStatusRequest = new ActiveLaneManagementStatusRequest(mParcel);
        Assert.assertNotNull(mActiveLaneManagementStatusRequest);
    }
}
