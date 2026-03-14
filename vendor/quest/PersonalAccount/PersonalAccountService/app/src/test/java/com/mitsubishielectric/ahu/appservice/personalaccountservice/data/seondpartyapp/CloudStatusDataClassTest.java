/**
 * @file PersonalAccountServiceTest.java
 * @brief test case for PersonalAccountServiceCallback.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shimly Ramesh.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.seondpartyapp;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class CloudStatusDataClassTest {

    /**
     * @brief Test case to setChangeStatus
     */
    @Test
    public void test_setChangeStatus() {

        CloudStatusDataClass cloudStatusDataClass = new CloudStatusDataClass();
        cloudStatusDataClass.setChangeStatus(DATA_VALUE_ONE);
        int id = cloudStatusDataClass.getChangeStatus();
        Assert.assertSame(DATA_VALUE_ONE, id);

    }

    /**
     * @brief Test case to setStatus
     */
    @Test
    public void test_setStatus() {
        CloudStatusDataClass cloudStatusDataClass = new CloudStatusDataClass();
        cloudStatusDataClass.setStatus(false);
        boolean status = cloudStatusDataClass.isStatus();
        Assert.assertSame(false, status);
    }
}
