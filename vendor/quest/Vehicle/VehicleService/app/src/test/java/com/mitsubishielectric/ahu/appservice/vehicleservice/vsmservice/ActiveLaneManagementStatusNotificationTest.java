/**
 * @file       ActiveLaneManagementStatusNotificationTest.java
 * @brief      This file contains the Junit test cases for ActiveLaneManagementStatusNotification class.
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

import static org.powermock.api.support.membermodification.MemberModifier.suppress;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;


/**
 * Test for ActiveLaneManagementStatusNotification class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class})
public class ActiveLaneManagementStatusNotificationTest {

    /**
     * Instance of ActiveLaneManagementStatusNotification.
     */
    ActiveLaneManagementStatusNotification mActiveLaneManagementStatusNotification;

    /**
     * Instance of Parcel.
     */
    Parcel mParcel;

    /**
     * Method to be called before a test case.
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
    public void test_ActiveLaneManagementStatusNotification() {
        mActiveLaneManagementStatusNotification = new ActiveLaneManagementStatusNotification( );
        Assert.assertNotNull(mActiveLaneManagementStatusNotification);
    }

    /**
     * @brief Method to test constructor ActiveLaneManagementStatusNotification with parameter.
     */
    @Test(expected = Exception.class)
    public void test_ActiveLaneManagementStatusNotification_with_Parameter() throws Exception {
        mActiveLaneManagementStatusNotification = new ActiveLaneManagementStatusNotification(mParcel);
        Assert.assertNotNull(mActiveLaneManagementStatusNotification);
    }

}
